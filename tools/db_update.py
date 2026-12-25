#!/usr/bin/env python3
"""Controlled incremental database updates for OmniPath (v61 section 6D).

The shipped knowledge database is a schema-v11 SQLite file.  This module is
the publisher-side and reference applier for *delta packages* between two
such builds:

* a package is a deterministic ZIP containing ``manifest.json`` and
  ``delta.json``;
* the manifest pins the exact source build, target build, schema, monotonic
  pack sequence, payload SHA-256/size, operation count and a human-readable
  summary of the clinical entities whose information changed;
* the delta contains row upserts/deletes only for the allow-listed content
  tables in ``build_v11.DELTA_TABLES`` (never user-data tables);
* applying a package verifies it, works on a staging copy, checks SQLite
  integrity/foreign keys, then atomically swaps it into place while retaining
  ``<database>.previous`` for rollback;
* user data lives outside knowledge.db (paths.db and SharedPreferences), is
  never opened by this module, and can be hash-checked before/after apply.

Integrity is SHA-256 over the payload.  Authenticity therefore depends on
obtaining the manifest/package through a trusted channel (for example the
signed app release or a future HTTPS update manifest whose hash is pinned by
the app); this module deliberately does not invent a server, endpoint or
signing key.  See docs/DATABASE_UPDATES.md.
"""
import argparse
import base64
import hashlib
import json
import os
import shutil
import sqlite3
import sys
import tempfile
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from build_v11 import DELTA_TABLES  # noqa: E402

FORMAT_VERSION = 1
MANIFEST_NAME = 'manifest.json'
DELTA_NAME = 'delta.json'
# Clinical gate tables are never delta-updatable: a crafted package must not
# be able to promote doses/reviews to verified (Soi Fon QA HOLD, 2026-12-24).
# They change only via a full signed database/app release.
FORBIDDEN_TABLES = {'clinical_review', 'clinical_review_event', 'dose_validation'}
ALLOWED_TABLES = {table for table, _ in DELTA_TABLES} - FORBIDDEN_TABLES
MAX_PACKAGE_BYTES = 64 * 1024 * 1024
MAX_DELTA_BYTES = 64 * 1024 * 1024

# Tables whose changes are clinical information a user should be told about,
# mapped to the column that identifies the affected entity when one exists.
CLINICAL_TABLE_ENTITY_COLUMNS = {
    'k_entity': 'entity_id',
    'o_entity': 'entity_id',
    'k_section': 'entity_id',
    'o_section': 'entity_id',
    'section_pack': 'entity_id',
    'organism_doc': 'entity_id',
    'o_organism_doc': 'entity_id',
    'k_entity_facet': 'entity_id',
    'o_facet': 'entity_id',
    'assertion': 'subject_id',
    'clinical_review': 'entity_id',
    'care_path': 'condition_id',
    'path_node': 'condition_id',
    'path_node_dose': None,       # identified through its path node below
    'dose_validation': None,      # dose_key embeds the entity id
}


class UpdateError(RuntimeError):
    pass


def _canonical_json(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True,
                      separators=(',', ':')).encode('utf-8')


def _sha256_bytes(data):
    return hashlib.sha256(data).hexdigest()


def _sha256_file(path):
    h = hashlib.sha256()
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()


def _encode_value(value):
    if isinstance(value, bytes):
        return {'$blob': base64.b64encode(value).decode('ascii')}
    return value


def _decode_value(value):
    if isinstance(value, dict) and set(value) == {'$blob'}:
        return base64.b64decode(value['$blob'], validate=True)
    return value


def _row_hash(row):
    return _sha256_bytes(_canonical_json([_encode_value(v) for v in row]))


def _connect_ro(path):
    return sqlite3.connect('file:%s?mode=ro' % os.path.abspath(path), uri=True)


def _table_info(db, table):
    rows = list(db.execute('PRAGMA table_info(%s)' % table))
    if not rows:
        raise UpdateError('missing table: %s' % table)
    columns = [r[1] for r in rows]
    pk = [r[1] for r in sorted((r for r in rows if r[5] > 0), key=lambda r: r[5])]
    if not pk:
        raise UpdateError('table has no primary key: %s' % table)
    return columns, pk


def database_identity(path):
    """Return build/schema/sequence identity recorded inside a v11 database."""
    db = _connect_ro(path)
    try:
        meta = dict(db.execute('SELECT key, value FROM meta'))
        schema = db.execute('PRAGMA user_version').fetchone()[0]
        pack = db.execute(
            "SELECT pack_id, seq, content_hash FROM content_pack "
            "WHERE status='active' ORDER BY seq DESC LIMIT 1").fetchone()
    except sqlite3.Error as exc:
        raise UpdateError('cannot read database identity from %s: %s' % (path, exc))
    finally:
        db.close()
    if not meta.get('build_id'):
        raise UpdateError('database has no meta.build_id: %s' % path)
    return {
        'build_id': meta['build_id'],
        'schema_version': int(meta.get('schema') or schema),
        'seq': int(meta.get('build_seq') or (pack[1] if pack else 1)),
        'pack_id': pack[0] if pack else '',
        'content_hash': pack[2] if pack else '',
        'built': meta.get('built', ''),
    }


def _entity_names(db):
    try:
        return {row[0]: {'name': row[1], 'type': row[2]} for row in db.execute(
            'SELECT entity_id, canonical_name, type FROM k_entity')}
    except sqlite3.Error:
        return {}


def _changed_clinical_summary(old_db, new_db, operations):
    """Identify changed clinical entities clearly, without dumping content."""
    old_names = _entity_names(old_db)
    new_names = _entity_names(new_db)
    # path_node_dose rows point at a node; resolve that node to its condition.
    dose_node_condition = {}
    for db in (old_db, new_db):
        try:
            for dose_id, condition_id in db.execute(
                    'SELECT d.dose_id, n.condition_id FROM path_node_dose d '
                    'JOIN path_node n ON n.node_id = d.node_id'):
                dose_node_condition[str(dose_id)] = condition_id
        except sqlite3.Error:
            pass

    changed = {}
    table_counts = {}
    for op in operations:
        table = op['table']
        table_counts[table] = table_counts.get(table, 0) + 1
        if table not in CLINICAL_TABLE_ENTITY_COLUMNS:
            continue
        row = op.get('row') or op.get('key') or {}
        column = CLINICAL_TABLE_ENTITY_COLUMNS[table]
        entity_id = row.get(column) if column else None
        if table == 'path_node_dose':
            entity_id = dose_node_condition.get(str(row.get('dose_id')))
        elif table == 'dose_validation':
            # dose_key is built from the entity id plus dose coordinates.
            key = str(row.get('dose_key') or '')
            entity_id = key.split('|', 1)[0] if ':' in key.split('|', 1)[0] else None
        if not entity_id:
            continue
        entry = changed.setdefault(entity_id, {'entity_id': entity_id, 'changes': set()})
        entry['changes'].add(table)

    entities = []
    for entity_id in sorted(changed):
        info = new_names.get(entity_id) or old_names.get(entity_id) or {}
        entities.append({
            'entity_id': entity_id,
            'name': info.get('name', entity_id),
            'type': info.get('type', ''),
            'change_tables': sorted(changed[entity_id]['changes']),
            'removed': entity_id in old_names and entity_id not in new_names,
            'added': entity_id in new_names and entity_id not in old_names,
        })
    return {
        'changed_entity_count': len(entities),
        'changed_entities': entities,
        'operation_counts_by_table': dict(sorted(table_counts.items())),
    }


def build_delta(old_path, new_path):
    """Diff two v11 databases into (manifest_without_payload_hash, delta)."""
    old_id = database_identity(old_path)
    new_id = database_identity(new_path)
    if old_id['schema_version'] != new_id['schema_version']:
        raise UpdateError(
            'schema mismatch: %s -> %s; a full database/app update is required'
            % (old_id['schema_version'], new_id['schema_version']))
    if new_id['seq'] <= old_id['seq']:
        raise UpdateError(
            'target sequence %s is not newer than source sequence %s'
            % (new_id['seq'], old_id['seq']))

    old_db = _connect_ro(old_path)
    new_db = _connect_ro(new_path)
    operations = []
    try:
        for table, _order in DELTA_TABLES:
            if table in FORBIDDEN_TABLES:
                continue
            old_cols, pk = _table_info(old_db, table)
            new_cols, new_pk = _table_info(new_db, table)
            if old_cols != new_cols or pk != new_pk:
                raise UpdateError('table shape changed for %s; full update required' % table)
            cols_sql = ', '.join('"%s"' % c for c in new_cols)
            old_rows = {tuple(row[new_cols.index(c)] for c in pk): row
                        for row in old_db.execute('SELECT %s FROM "%s"' % (cols_sql, table))}
            new_rows = {tuple(row[new_cols.index(c)] for c in pk): row
                        for row in new_db.execute('SELECT %s FROM "%s"' % (cols_sql, table))}
            for key in sorted(new_rows, key=lambda k: [str(x) for x in k]):
                row = new_rows[key]
                if old_rows.get(key) != row:
                    operations.append({
                        'op': 'upsert', 'table': table,
                        'key': {c: _encode_value(row[new_cols.index(c)]) for c in pk},
                        'row': {c: _encode_value(v) for c, v in zip(new_cols, row)},
                        'row_hash': _row_hash(row),
                    })
            for key in sorted(old_rows, key=lambda k: [str(x) for x in k]):
                if key not in new_rows:
                    operations.append({
                        'op': 'delete', 'table': table,
                        'key': {c: _encode_value(v) for c, v in zip(pk, key)},
                        'row_hash': _row_hash(old_rows[key]),
                    })
        summary = _changed_clinical_summary(old_db, new_db, operations)
        pack_row = new_db.execute(
            "SELECT pack_id, schema_version, seq, pack_kind, parent_pack_id, "
            "content_hash, built_at, generator, status FROM content_pack "
            "WHERE status='active' ORDER BY seq DESC LIMIT 1").fetchone()
    finally:
        old_db.close()
        new_db.close()

    # Deletes after upserts would break FK order for replaced parents; the
    # applier runs with FK enforcement off inside one transaction and then
    # proves foreign_key_check, so operation order is not load-bearing.
    delta = {'format_version': FORMAT_VERSION, 'operations': operations}
    manifest = {
        'format_version': FORMAT_VERSION,
        'kind': 'omnipath-database-delta',
        'from_build_id': old_id['build_id'],
        'to_build_id': new_id['build_id'],
        'from_seq': old_id['seq'],
        'to_seq': new_id['seq'],
        'schema_version': new_id['schema_version'],
        'built': new_id['built'],
        'operation_count': len(operations),
        'clinical_changes': summary,
        'content_pack': ({
            'pack_id': pack_row[0], 'schema_version': pack_row[1], 'seq': pack_row[2],
            'pack_kind': 'delta', 'parent_pack_id': old_id['pack_id'] or pack_row[4],
            'content_hash': pack_row[5], 'built_at': pack_row[6],
            'generator': 'tools/db_update.py', 'status': 'active',
        } if pack_row else None),
    }
    return manifest, delta


def create_package(old_path, new_path, package_path):
    manifest, delta = build_delta(old_path, new_path)
    delta_bytes = _canonical_json(delta)
    manifest['payload'] = {
        'file': DELTA_NAME,
        'sha256': _sha256_bytes(delta_bytes),
        'size': len(delta_bytes),
    }
    manifest_bytes = _canonical_json(manifest)
    os.makedirs(os.path.dirname(os.path.abspath(package_path)), exist_ok=True)
    tmp = package_path + '.tmp'
    with zipfile.ZipFile(tmp, 'w', compression=zipfile.ZIP_DEFLATED) as z:
        for name, data in ((MANIFEST_NAME, manifest_bytes), (DELTA_NAME, delta_bytes)):
            info = zipfile.ZipInfo(name, date_time=(1980, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            z.writestr(info, data)
    os.replace(tmp, package_path)
    manifest['package_sha256'] = _sha256_file(package_path)
    manifest['package_size'] = os.path.getsize(package_path)
    if manifest['package_size'] > MAX_PACKAGE_BYTES:
        raise UpdateError('update package exceeds size cap')
    return manifest


def read_package(package_path):
    if os.path.getsize(package_path) > MAX_PACKAGE_BYTES:
        raise UpdateError('update package exceeds size cap')
    try:
        with zipfile.ZipFile(package_path) as z:
            names = z.namelist()
            if sorted(names) != sorted([MANIFEST_NAME, DELTA_NAME]):
                raise UpdateError('package must contain exactly manifest.json and delta.json')
            manifest_bytes = z.read(MANIFEST_NAME)
            delta_bytes = z.read(DELTA_NAME)
    except (OSError, zipfile.BadZipFile, KeyError) as exc:
        raise UpdateError('cannot read update package: %s' % exc)
    try:
        manifest = json.loads(manifest_bytes.decode('utf-8'))
        delta = json.loads(delta_bytes.decode('utf-8'))
    except (UnicodeDecodeError, ValueError) as exc:
        raise UpdateError('update package JSON is invalid: %s' % exc)
    verify_manifest_delta(manifest, delta, delta_bytes)
    return manifest, delta


def verify_manifest_delta(manifest, delta, delta_bytes=None):
    if manifest.get('format_version') != FORMAT_VERSION:
        raise UpdateError('unsupported update format_version')
    if manifest.get('kind') != 'omnipath-database-delta':
        raise UpdateError('not an OmniPath database delta package')
    if delta.get('format_version') != FORMAT_VERSION:
        raise UpdateError('unsupported delta format_version')
    operations = delta.get('operations')
    if not isinstance(operations, list):
        raise UpdateError('delta operations missing')
    if manifest.get('operation_count') != len(operations):
        raise UpdateError('operation count does not match manifest')
    payload = manifest.get('payload') or {}
    if payload.get('file') != DELTA_NAME:
        raise UpdateError('manifest payload file mismatch')
    if delta_bytes is not None and len(delta_bytes) > MAX_DELTA_BYTES:
        raise UpdateError('delta payload exceeds size cap')
    if delta_bytes is not None:
        if payload.get('sha256') != _sha256_bytes(delta_bytes):
            raise UpdateError('delta payload SHA-256 mismatch')
        if payload.get('size') != len(delta_bytes):
            raise UpdateError('delta payload size mismatch')
    for op in operations:
        if op.get('table') not in ALLOWED_TABLES:
            raise UpdateError('delta touches a non-allow-listed table: %s' % op.get('table'))
        if op.get('op') not in ('upsert', 'delete'):
            raise UpdateError('unknown delta operation: %s' % op.get('op'))
        if op['op'] == 'upsert' and not isinstance(op.get('row'), dict):
            raise UpdateError('upsert without row for %s' % op['table'])
        if not isinstance(op.get('key'), dict) or not op['key']:
            raise UpdateError('delta operation without key for %s' % op['table'])
    return True


def check_update(current_identity, manifest):
    """Version check: up_to_date / update_available / incompatible."""
    if manifest.get('format_version') != FORMAT_VERSION:
        return {'status': 'incompatible', 'reason': 'unsupported format_version'}
    if current_identity['build_id'] == manifest.get('to_build_id'):
        return {'status': 'up_to_date', 'reason': 'already on target build'}
    if current_identity['schema_version'] != manifest.get('schema_version'):
        return {'status': 'incompatible',
                'reason': 'schema mismatch; full database/app update required'}
    if current_identity['build_id'] != manifest.get('from_build_id'):
        return {'status': 'incompatible',
                'reason': 'delta does not start from the installed build'}
    if manifest.get('to_seq', 0) <= current_identity['seq']:
        return {'status': 'incompatible', 'reason': 'delta is not newer than installed database'}
    return {'status': 'update_available',
            'reason': 'delta applies to the installed build',
            'clinical_changes': manifest.get('clinical_changes', {})}


def _validate_sqlite(path):
    db = sqlite3.connect('file:%s?mode=ro' % os.path.abspath(path), uri=True)
    try:
        integrity = [r[0] for r in db.execute('PRAGMA integrity_check')]
        real = [r for r in integrity if r != 'ok' and 'inverted index' not in r]
        if real:
            raise UpdateError('integrity_check failed: %s' % '; '.join(real))
        fk = list(db.execute('PRAGMA foreign_key_check'))
        if fk:
            raise UpdateError('foreign_key_check failed: %s violation(s)' % len(fk))
    finally:
        db.close()


def _apply_operations(db, manifest, delta):
    db.execute('PRAGMA foreign_keys = OFF')
    db.execute('BEGIN IMMEDIATE')
    try:
        for op in delta['operations']:
            table = op['table']
            columns, pk = _table_info(db, table)
            key = {k: _decode_value(v) for k, v in op['key'].items()}
            if set(key) != set(pk):
                raise UpdateError('key mismatch for %s' % table)
            where = ' AND '.join('"%s" IS ?' % c for c in pk)
            if op['op'] == 'delete':
                db.execute('DELETE FROM "%s" WHERE %s' % (table, where),
                           [key[c] for c in pk])
            else:
                row = {k: _decode_value(v) for k, v in op['row'].items()}
                if set(row) != set(columns):
                    raise UpdateError('row shape mismatch for %s' % table)
                placeholders = ', '.join('?' for _ in columns)
                db.execute('INSERT OR REPLACE INTO "%s" (%s) VALUES (%s)' % (
                    table, ', '.join('"%s"' % c for c in columns), placeholders),
                    [row[c] for c in columns])
            db.execute(
                'INSERT INTO k_change_log(pack_seq, table_name, row_key, op, content_hash) '
                'VALUES (?, ?, ?, ?, ?)',
                (manifest['to_seq'], table,
                 '|'.join(str(key[c]) for c in pk), op['op'], op.get('row_hash', '')))
        pack = manifest.get('content_pack')
        if pack:
            db.execute("UPDATE content_pack SET status='retired' WHERE status='active'")
            db.execute(
                'INSERT OR REPLACE INTO content_pack VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)',
                (pack['pack_id'], pack['schema_version'], pack['seq'], pack['pack_kind'],
                 pack.get('parent_pack_id'), pack['content_hash'], pack['built_at'],
                 pack['generator'], pack['status']))
        for key, value in (('build_id', manifest['to_build_id']),
                           ('build_seq', str(manifest['to_seq'])),
                           ('schema', str(manifest['schema_version'])),
                           ('built', manifest.get('built', ''))):
            db.execute('INSERT OR REPLACE INTO meta(key, value) VALUES (?, ?)', (key, value))
        db.execute('COMMIT')
    except Exception:
        db.execute('ROLLBACK')
        raise


def _fsync_file(path):
    fd = os.open(path, os.O_RDONLY)
    try:
        os.fsync(fd)
    finally:
        os.close(fd)


def apply_package(database_path, package_path, user_data_paths=()):
    """Apply a verified delta atomically; retain .previous for rollback."""
    manifest, delta = read_package(package_path)
    current = database_identity(database_path)
    decision = check_update(current, manifest)
    if decision['status'] != 'update_available':
        raise UpdateError('update not applicable: %s' % decision['reason'])
    user_hashes = {p: _sha256_file(p) for p in user_data_paths if os.path.exists(p)}

    directory = os.path.dirname(os.path.abspath(database_path))
    fd, staging = tempfile.mkstemp(prefix='.knowledge-update-', suffix='.db', dir=directory)
    os.close(fd)
    backup = database_path + '.previous'
    try:
        shutil.copyfile(database_path, staging)
        db = sqlite3.connect(staging)
        try:
            _apply_operations(db, manifest, delta)
        finally:
            db.close()
        _validate_sqlite(staging)
        staged_id = database_identity(staging)
        if staged_id['build_id'] != manifest['to_build_id'] or staged_id['seq'] != manifest['to_seq']:
            raise UpdateError('staged database identity does not match manifest')
        _fsync_file(staging)
        if os.path.exists(backup):
            os.remove(backup)
        os.replace(database_path, backup)
        try:
            os.replace(staging, database_path)
        except Exception:
            os.replace(backup, database_path)
            raise
        _fsync_file(database_path)
        for path, before in user_hashes.items():
            if not os.path.exists(path) or _sha256_file(path) != before:
                rollback(database_path)
                raise UpdateError('user data changed during update; rolled back: %s' % path)
    except Exception:
        if os.path.exists(staging):
            os.remove(staging)
        raise
    return {
        'status': 'applied',
        'from_build_id': manifest['from_build_id'],
        'to_build_id': manifest['to_build_id'],
        'to_seq': manifest['to_seq'],
        'operation_count': manifest['operation_count'],
        'clinical_changes': manifest.get('clinical_changes', {}),
        'rollback_available': os.path.exists(backup),
    }


def rollback(database_path):
    backup = database_path + '.previous'
    if not os.path.exists(backup):
        raise UpdateError('no previous database available for rollback')
    _validate_sqlite(backup)
    failed = database_path + '.failed'
    if os.path.exists(failed):
        os.remove(failed)
    if os.path.exists(database_path):
        os.replace(database_path, failed)
    try:
        os.replace(backup, database_path)
    except Exception:
        if os.path.exists(failed):
            os.replace(failed, database_path)
        raise
    # Keep the replaced database as the new .previous so rollback is reversible.
    if os.path.exists(failed):
        os.replace(failed, backup)
    return database_identity(database_path)


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest='command', required=True)
    p = sub.add_parser('create'); p.add_argument('old'); p.add_argument('new'); p.add_argument('package')
    p = sub.add_parser('verify'); p.add_argument('package')
    p = sub.add_parser('check'); p.add_argument('database'); p.add_argument('package')
    p = sub.add_parser('apply'); p.add_argument('database'); p.add_argument('package')
    p.add_argument('--user-data', action='append', default=[])
    p = sub.add_parser('rollback'); p.add_argument('database')
    p = sub.add_parser('identity'); p.add_argument('database')
    args = parser.parse_args(argv)
    try:
        if args.command == 'create':
            result = create_package(args.old, args.new, args.package)
        elif args.command == 'verify':
            manifest, _ = read_package(args.package)
            result = {'status': 'verified', 'manifest': manifest}
        elif args.command == 'check':
            manifest, _ = read_package(args.package)
            result = check_update(database_identity(args.database), manifest)
        elif args.command == 'apply':
            result = apply_package(args.database, args.package, args.user_data)
        elif args.command == 'rollback':
            result = {'status': 'rolled_back', 'identity': rollback(args.database)}
        else:
            result = database_identity(args.database)
    except UpdateError as exc:
        print(json.dumps({'status': 'error', 'error': str(exc)}))
        return 1
    print(json.dumps(result, ensure_ascii=False, indent=2, sort_keys=True))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
