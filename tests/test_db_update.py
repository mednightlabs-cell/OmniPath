"""v61 section 6D: controlled incremental database update ecosystem.

Covers version checking, delta creation, integrity verification, atomic
apply, rollback after a failed/rejected update, user-data preservation and
clear identification of changed clinical information.
"""
import json
import os
import sqlite3
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'tools'))
import db_update  # noqa: E402
from build_v11 import DELTA_TABLES  # noqa: E402

EXTRA_COLUMNS = {
    'k_entity': ['canonical_name', 'type'],
    'care_path': ['condition_id'],
    'path_node': ['condition_id'],
    'assertion': ['subject_id'],
    'path_node_dose': ['node_id'],
}


def make_db(path, build_id, seq, entities, schema=11):
    db = sqlite3.connect(path)
    db.execute('CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID')
    db.execute(
        'CREATE TABLE content_pack(pack_id TEXT PRIMARY KEY, schema_version INTEGER, '
        'seq INTEGER UNIQUE, pack_kind TEXT, parent_pack_id TEXT, content_hash TEXT, '
        'built_at TEXT, generator TEXT, status TEXT) WITHOUT ROWID')
    db.execute(
        'CREATE TABLE k_change_log(seq INTEGER PRIMARY KEY AUTOINCREMENT, pack_seq INTEGER, '
        'table_name TEXT, row_key TEXT, op TEXT, content_hash TEXT)')
    for table, order in DELTA_TABLES:
        pk = [c.strip() for c in order.split(',')]
        cols = pk + [c for c in EXTRA_COLUMNS.get(table, []) if c not in pk]
        definitions = ', '.join('"%s" TEXT' % c for c in cols)
        db.execute('CREATE TABLE "%s"(%s, PRIMARY KEY(%s))' % (
            table, definitions, ', '.join('"%s"' % c for c in pk)))
    for key, value in (('build_id', build_id), ('schema', str(schema)),
                       ('build_seq', str(seq)), ('built', '2026-12-24')):
        db.execute('INSERT INTO meta VALUES (?, ?)', (key, value))
    db.execute('INSERT INTO content_pack VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)',
               ('pack-%s' % seq, schema, seq, 'full', None, 'hash-%s' % seq,
                '2026-12-24', 'test', 'active'))
    for entity_id, name in entities:
        db.execute('INSERT INTO k_entity(entity_id, canonical_name, type) VALUES (?, ?, ?)',
                   (entity_id, name, 'CON'))
        db.execute('INSERT INTO k_identity(entity_id) VALUES (?)', (entity_id,))
    db.execute('PRAGMA user_version = %d' % schema)
    db.commit()
    db.close()


class DatabaseUpdateTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        root = self.tmp.name
        self.old = os.path.join(root, 'old.db')
        self.new = os.path.join(root, 'new.db')
        self.installed = os.path.join(root, 'knowledge.db')
        self.package = os.path.join(root, 'update.zip')
        self.user_data = os.path.join(root, 'paths.db')
        make_db(self.old, 's11-old', 1,
                [('CON:malaria', 'Malaria'), ('CON:removed', 'Removed')])
        make_db(self.new, 's11-new', 2,
                [('CON:malaria', 'Malaria (revised)'), ('CON:added', 'Added')])
        with open(self.old, 'rb') as src, open(self.installed, 'wb') as dst:
            dst.write(src.read())
        with open(self.user_data, 'wb') as f:
            f.write(b'user bookmarks and path edits')

    def tearDown(self):
        self.tmp.cleanup()

    def test_create_verify_check_apply_and_rollback(self):
        manifest = db_update.create_package(self.old, self.new, self.package)
        self.assertEqual(manifest['from_build_id'], 's11-old')
        self.assertEqual(manifest['to_build_id'], 's11-new')
        self.assertGreater(manifest['operation_count'], 0)
        changed = {e['entity_id']: e for e in
                   manifest['clinical_changes']['changed_entities']}
        self.assertEqual(changed['CON:malaria']['name'], 'Malaria (revised)')
        self.assertTrue(changed['CON:added']['added'])
        self.assertTrue(changed['CON:removed']['removed'])

        verified, _ = db_update.read_package(self.package)
        decision = db_update.check_update(
            db_update.database_identity(self.installed), verified)
        self.assertEqual(decision['status'], 'update_available')

        result = db_update.apply_package(
            self.installed, self.package, user_data_paths=[self.user_data])
        self.assertEqual(result['status'], 'applied')
        self.assertTrue(result['rollback_available'])
        self.assertEqual(db_update.database_identity(self.installed)['build_id'], 's11-new')
        with open(self.user_data, 'rb') as f:
            self.assertEqual(f.read(), b'user bookmarks and path edits')
        db = sqlite3.connect(self.installed)
        names = dict(db.execute('SELECT entity_id, canonical_name FROM k_entity'))
        self.assertEqual(names['CON:malaria'], 'Malaria (revised)')
        self.assertNotIn('CON:removed', names)
        self.assertGreater(
            db.execute('SELECT COUNT(*) FROM k_change_log').fetchone()[0], 0)
        db.close()

        identity = db_update.rollback(self.installed)
        self.assertEqual(identity['build_id'], 's11-old')

    def test_tampered_payload_is_rejected_without_touching_database(self):
        db_update.create_package(self.old, self.new, self.package)
        with zipfile.ZipFile(self.package) as z:
            manifest = z.read('manifest.json')
            delta = json.loads(z.read('delta.json'))
        delta['operations'][0]['row'] = {'entity_id': 'CON:tampered'}
        tampered = os.path.join(self.tmp.name, 'tampered.zip')
        with zipfile.ZipFile(tampered, 'w') as z:
            z.writestr('manifest.json', manifest)
            z.writestr('delta.json', json.dumps(delta))
        with self.assertRaises(db_update.UpdateError):
            db_update.apply_package(self.installed, tampered)
        self.assertEqual(db_update.database_identity(self.installed)['build_id'], 's11-old')
        self.assertFalse(os.path.exists(self.installed + '.previous'))

    def test_wrong_base_and_schema_require_full_update(self):
        db_update.create_package(self.old, self.new, self.package)
        manifest, _ = db_update.read_package(self.package)
        wrong = dict(db_update.database_identity(self.installed), build_id='s11-other')
        self.assertEqual(db_update.check_update(wrong, manifest)['status'], 'incompatible')
        wrong_schema = dict(db_update.database_identity(self.installed), schema_version=12)
        self.assertEqual(
            db_update.check_update(wrong_schema, manifest)['status'], 'incompatible')

    def test_non_allowlisted_table_is_rejected(self):
        manifest, delta = db_update.build_delta(self.old, self.new)
        delta['operations'].append({
            'op': 'delete', 'table': 'paths_user_data',
            'key': {'id': '1'}, 'row_hash': ''})
        manifest['operation_count'] = len(delta['operations'])
        manifest['payload'] = {'file': 'delta.json', 'sha256': '', 'size': 0}
        with self.assertRaises(db_update.UpdateError):
            db_update.verify_manifest_delta(manifest, delta)

    def test_delta_cannot_promote_dose_or_review(self):
        # Soi Fon QA HOLD 2026-12-24: clinical gate tables are not delta-updatable.
        for table in ('clinical_review', 'clinical_review_event', 'dose_validation'):
            self.assertNotIn(table, db_update.ALLOWED_TABLES)
            manifest, delta = db_update.build_delta(self.old, self.new)
            delta['operations'].append({
                'op': 'upsert', 'table': table,
                'key': {'dose_key': 'x'},
                'row': {'dose_key': 'x', 'category': 'verified_structured'},
                'row_hash': ''})
            manifest['operation_count'] = len(delta['operations'])
            manifest['payload'] = {'file': 'delta.json', 'sha256': '', 'size': 0}
            with self.assertRaises(db_update.UpdateError):
                db_update.verify_manifest_delta(manifest, delta)
        # Generated deltas never contain gate-table operations either.
        _, delta = db_update.build_delta(self.old, self.new)
        self.assertFalse(
            {op['table'] for op in delta['operations']} & db_update.FORBIDDEN_TABLES)


if __name__ == '__main__':
    unittest.main()
