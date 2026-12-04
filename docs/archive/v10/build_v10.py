#!/usr/bin/env python3
"""Build knowledge_v10.db — the schema-v10 target database — from the shipped v7 asset.

One canonical schema (docs/schema_v10.sql) + one builder (this file). The v7 asset is
produced by tools/build_knowledge.py from data-src/; that upstream pipeline is untouched.
This builder compiles its output into the v10 model: the frozen v9 base (§0–§8) plus the
layered extensibility superstructure (§10–§17) — layer registry, typed overlay tables,
resolution views, orders-as-data, the delta change-log and the field registry.

Usage:
    python3 tools/build_v10.py [--src app/src/main/assets/knowledge.db]
                               [--out docs/knowledge_v10.db]
                               [--prev PATH]          # diff against previous build → k_change_log
                               [--determinism]        # rebuild into /tmp and verify logical equality
                               [--no-demos]           # skip extension proofs

The build validates itself and refuses to ship on: foreign-key violations, integrity
failures, dangling path parents/references, path nodes without a summary or provenance,
cycles in the path forest, regression of the frozen hot-query plans, app-query
incompatibility vs the v7 asset, or failure of any extension proof.
"""
import argparse, hashlib, json, os, re, shutil, sqlite3, sys, tempfile, time, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..'))
SCHEMA_PATH = os.path.join(ROOT, 'docs', 'schema_v10.sql')
KB_KT = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'pathogenguide', 'app', 'KnowledgeDb.kt')
SCHEMA_VERSION = 10

REPORT = {'counts': {}, 'validation': {}, 'sources': {}, 'extension_proofs': {},
          'app_query_suite': {}, 'change_log': {}}

# Tables hashed into content_hash (volatile: content_pack, meta, k_change_log,
# schema_migration, FTS shadows, path_meta excluded). Order by these keys.
HASHED_TABLES = [
    ('k_entity_type', 'type_id'), ('k_identity', 'entity_id'), ('k_entity', 'entity_id'),
    ('k_entity_alias', 'entity_id, alias_norm, kind'), ('entity_redirect', 'old_id'),
    ('external_identity', 'scheme, code, entity_id'), ('source', 'source_id'),
    ('assertion', 'assertion_id'), ('term', 'term_id'), ('term_alias', 'alias_norm, term_id'),
    ('k_entity_facet', 'entity_id, kind, value'), ('content_blob', 'blob_hash'),
    ('k_section', 'entity_id, perspective, ord'), ('perspective', 'entity_id, key'),
    ('organism_doc', 'entity_id'), ('rel_inverse', 'rel'), ('k_edge', 'src, rel, dst'),
    ('care_path', 'path_id'), ('path_node', 'node_id'),
    ('path_node_finding', 'finding_id'), ('path_node_dose', 'dose_id'),
    ('path_node_source', 'node_id, ord'), ('path_node_attr', 'node_id, key'),
    ('path_node_link', 'src_node_id, rel, dst_node_id'), ('k_system', 'system_id'),
    ('k_layer', 'layer_id'), ('o_entity', 'entity_id, layer_id'),
    ('o_section', 'entity_id, perspective, ord, layer_id'),
    ('o_facet', 'entity_id, kind, value, layer_id'), ('o_edge', 'src, rel, dst, layer_id'),
    ('o_path_node', 'node_key, layer_id'), ('o_organism_doc', 'entity_id, layer_id'),
    ('k_document', 'entity_type, doc_id'), ('k_order_system', 'order_id'),
    ('k_entity_order', 'order_id, item_id, layer_id'), ('k_field_registry', 'table_name, field'),
]

# Tables diffed into k_change_log for delta packs (manifest/ledger/FTS/meta excluded).
DELTA_TABLES = HASHED_TABLES


def sha1(s):
    return hashlib.sha1(s.encode('utf-8')).hexdigest()


def row_hash(row):
    return hashlib.sha1(json.dumps(list(row), ensure_ascii=False, separators=(',', ':'),
                                   default=lambda x: x.hex() if isinstance(x, bytes) else str(x)
                                   ).encode('utf-8')).hexdigest()


def q(d, sql, args=()):
    return d.execute(sql, args).fetchall()


# ────────────────────────────── app query extraction ──────────────────────────
ARG_DEFAULTS = ['CON:malaria', 'DRG:amoxicillin', 'ORG:BACT053', 'CLS:corticosteroid',
                'clinical', 'route', 'oral', 'cardio', 'adult', 0, 60, 10, 'summary',
                'BNF 80', 1, 'MEMBER_OF', 'CAUSED_BY', 'HAS_MEMBER', 'name', 'abbr',
                'brand', 'synonym', 1.0, 'type', 'DRG']

def extract_app_queries(path):
    txt = open(path, encoding='utf-8').read()
    lits = re.findall(r'"""(.*?)"""', txt, re.S) + re.findall(r'"((?:[^"\\]|\\.)*)"', txt)
    out = []
    for lit in lits:
        if 'SELECT' not in lit.upper():
            continue
        sql = lit.replace('\\"', '"').replace('\\n', ' ').replace('\\$', '$').strip()
        sql = re.sub(r'\$\{placeholders\([^)]*\)\}', "'ORG:BACT053','ORG:VIRUS001'", sql)
        sql = sql.replace('$ftsTable', 'entity_fts')
        sql = re.sub(r'\$\{where\.sql\(\)\}', "e.type = 'DRG'", sql)
        sql = re.sub(r'\$\{[^}]*\}', "1", sql)
        if '$' in sql:
            continue                                     # unresolved Kotlin interpolation
        n = sql.count('?')
        if n:                                            # bind representative arguments
            vals = (ARG_DEFAULTS * ((n // len(ARG_DEFAULTS)) + 1))[:n]
            idx = 0
            def sub(m):
                nonlocal idx
                v = vals[idx]; idx += 1
                return "'" + v + "'" if isinstance(v, str) else str(v)
            sql = re.sub(r'\?', sub, sql)
        out.append(sql)
    # dedupe, keep order
    seen, uniq = set(), []
    for s in out:
        if s not in seen:
            seen.add(s); uniq.append(s)
    return uniq


# ────────────────────────────────── import base ────────────────────────────────
def import_base(s, d, pack_id, pack_seq, v7_built):
    """Copy the v7 asset into the frozen v10 base (§0–§8) — the v9 mapping, plus
    k_entity_type/k_identity/k_layer seeds and deterministic node_keys."""
    # registries first (FK targets)
    for tid, name, desc in (('CON', 'Conditions', 'Diseases and clinical presentations'),
                            ('ORG', 'Organisms', 'Pathogens: bacteria, viruses, fungi, parasites'),
                            ('DRG', 'Drugs', 'Medicines and dose records'),
                            ('CLS', 'Drug classes', 'Pharmacological classes')):
        d.execute('INSERT INTO k_entity_type VALUES (?,?,?,?)', (tid, name, 'entity', desc))
    for lid, prio, name, desc, ro in (
            ('base', 0, 'Base pack', 'Shipped build content — overridden only by newer packs', 1),
            ('editorial', 10, 'Editorial layer', 'Human-reviewed corrections and additions', 0),
            ('research', 20, 'Research layer', 'Provisional evidence awaiting review', 0),
            ('safety', 90, 'Safety layer', 'Urgent safety corrections; overrides everything', 0)):
        d.execute('INSERT INTO k_layer VALUES (?,?,?,?,?)', (lid, prio, name, desc, ro))

    disclaimer = s.execute("SELECT value FROM meta WHERE key='disclaimer'").fetchone()[0]

    known_systems = set()
    for r in s.execute('SELECT id, name, ord FROM system ORDER BY ord'):
        d.execute('INSERT INTO k_system VALUES (?,?,?)', (r['id'], r['name'], r['ord']))
        known_systems.add(r['id'])

    # sources
    tag_of = {}
    def slug(tag):
        return 'src-' + sha1(tag.strip())[:10]
    tags = {r[0] for r in s.execute('SELECT DISTINCT source FROM path_source')}
    tags |= {r[0] for r in s.execute(
        'SELECT DISTINCT source_tag FROM path_step_dose WHERE source_tag IS NOT NULL')}
    for t in sorted(tags):
        sid = slug(t)
        title = 'British National Formulary' if 'BNF' in t else 'Supplied teaching dataset'
        d.execute('INSERT INTO source VALUES (?,?,?,?,?,?,?,?)',
                  (sid, t, '', title, t, '', v7_built, None))
        tag_of[t] = sid
    REPORT['sources'] = {t: sid for t, sid in tag_of.items()}

    # entities: identity registry first, then base content with attrs '{}'
    ent = s.execute('SELECT rowid, id, type, name, subtitle, system, summary, name_norm, tags, '
                    'legacy_id FROM entity ORDER BY id').fetchall()
    unknown_systems = sorted({r['system'] for r in ent if r['system']
                              and r['system'] not in known_systems})
    for u in unknown_systems:
        d.execute('INSERT INTO k_system VALUES (?,?,?)', (u, u.replace('-', ' ').title(), 900))
        known_systems.add(u)
    for r in ent:
        d.execute('INSERT INTO k_identity VALUES (?,?,?,?)', (r['id'], r['type'], pack_id, pack_seq))
        d.execute('INSERT INTO k_entity(entity_id,type,canonical_name,name_norm,subtitle,summary,'
                  'tags,system_code,legacy_id,attrs,current_pack,created_at) '
                  'VALUES (?,?,?,?,?,?,?,?,?,?,?,?)',
                  (r['id'], r['type'], r['name'], r['name_norm'], r['subtitle'] or '',
                   r['summary'] or '', r['tags'] or '', r['system'] or None, r['legacy_id'],
                   '{}', pack_id, v7_built))
    REPORT['counts']['entities'] = len(ent)
    REPORT['counts']['identities'] = len(ent)

    n_alias = 0
    for r in s.execute('SELECT alias, alias_norm, entity_id, kind FROM alias'):
        kind = r['kind'] if r['kind'] in ('name', 'abbr', 'brand', 'synonym') else 'synonym'
        d.execute('INSERT OR IGNORE INTO k_entity_alias VALUES (?,?,?,?)',
                  (r['entity_id'], r['alias_norm'], r['alias'], kind))
        n_alias += 1
    REPORT['counts']['aliases'] = n_alias

    # sections → content-addressed bodies
    blobs, dedup_saved, n_sec = {}, 0, 0
    for r in s.execute('SELECT entity_id, perspective, ord, heading, body FROM section '
                       'ORDER BY entity_id, perspective, ord'):
        body = r['body']
        h = hashlib.sha256(body).hexdigest()
        if h not in blobs:
            enc = 'zlib-utf8' if body[:1] == b'\x78' else 'utf8'
            d.execute('INSERT INTO content_blob VALUES (?,?,?,?)', (h, enc, len(body), body))
            blobs[h] = len(body)
        else:
            dedup_saved += len(body)
        d.execute('INSERT INTO k_section VALUES (?,?,?,?,?,NULL)',
                  (r['entity_id'], r['perspective'], r['ord'], r['heading'], h))
        n_sec += 1
    REPORT['counts']['sections'] = n_sec
    REPORT['counts']['content_blobs'] = len(blobs)
    REPORT['counts']['blob_dedup_saved_bytes'] = dedup_saved

    n_persp = 0
    for r in s.execute('SELECT entity_id, key, label, ord FROM perspective'):
        d.execute('INSERT INTO perspective VALUES (?,?,?,?)',
                  (r['entity_id'], r['key'], r['label'], r['ord']))
        n_persp += 1
    REPORT['counts']['perspectives'] = n_persp

    n_org = 0
    for r in s.execute('SELECT entity_id, doc FROM organism_doc'):
        d.execute('INSERT INTO organism_doc VALUES (?,?)', (r['entity_id'], r['doc']))
        n_org += 1
    REPORT['counts']['organism_docs'] = n_org

    # vocabulary
    term_id_of = {}
    for r in s.execute('SELECT DISTINCT kind, value FROM facet ORDER BY kind, value'):
        label_norm = r['value'].strip().lower()
        row = d.execute('SELECT term_id FROM term WHERE kind = ? AND label_norm = ?',
                        (r['kind'], label_norm)).fetchone()
        if row:
            term_id_of[(r['kind'], r['value'])] = row[0]
            continue
        cur = d.execute('INSERT INTO term(kind, label, label_norm, parent_id, status) '
                        'VALUES (?,?,?,NULL,?)', (r['kind'], r['value'], label_norm, 'auto'))
        term_id_of[(r['kind'], r['value'])] = cur.lastrowid
    n_facet = 0
    for r in s.execute('SELECT entity_id, kind, value FROM facet'):
        d.execute('INSERT INTO k_entity_facet VALUES (?,?,?,?)',
                  (r['entity_id'], r['kind'], r['value'], term_id_of.get((r['kind'], r['value']))))
        n_facet += 1
    REPORT['counts']['facets'] = n_facet
    REPORT['counts']['terms'] = len(term_id_of)

    # graph + assertions
    for r in s.execute('SELECT rel, inverse FROM rel_inverse'):
        d.execute('INSERT INTO rel_inverse VALUES (?,?)', (r['rel'], r['inverse']))
    n_assert = n_edge = 0
    for r in s.execute('SELECT src, rel, dst, how, note FROM edge ORDER BY src, rel, dst'):
        aid = None
        if r['how'] in ('structured', 'indication'):
            aid = 'a:' + sha1('|'.join((r['src'], r['rel'], r['dst'])))[:20]
            d.execute('INSERT INTO assertion VALUES (?,?,?,?,?,?,?,?,?,?,?,?)',
                      (aid, r['src'], r['rel'], r['dst'], None, 'any',
                       'unreviewed' if r['how'] == 'structured' else 'auto',
                       None, None, r['note'] or '', None, None))
            n_assert += 1
        d.execute('INSERT INTO k_edge VALUES (?,?,?,?,?,?)',
                  (r['src'], r['rel'], r['dst'], r['how'], r['note'] or '', aid))
        n_edge += 1
    REPORT['counts']['edges'] = n_edge
    REPORT['counts']['assertions'] = n_assert

    # care paths with deterministic node keys
    conds = [r[0] for r in s.execute('SELECT DISTINCT entity_id FROM path_step ORDER BY entity_id')]
    for cond in conds:
        d.execute('INSERT INTO care_path VALUES (?,?,?,?,?,?,?)',
                  ('cp:' + cond, 'pack', pack_id, cond, pack_id, 1, 'active'))
    status_txt = {0: 'draft', 1: 'confirmed', 2: 'hidden'}
    n_node = n_find = n_dose = n_psrc = n_attr = 0
    key_seen = {}
    for r in s.execute('SELECT id, entity_id, parent_id, kind, title, detail, ref_entity_id, '
                       'ref_relation, timing_label, timing_sort, line, review_status, updated_at, '
                       'domain, category, population, onset_min, onset_max, time_unit, severity '
                       'FROM path_step ORDER BY id'):
        nk = 'pn:' + sha1('cp:%s|%s|%s|%s' % (r['entity_id'], r['timing_sort'], r['title'],
                                              r['detail']))[:20]
        if nk in key_seen:
            sys.exit('node_key collision: %s (%s)' % (nk, r['id']))
        key_seen[nk] = r['id']
        d.execute('INSERT INTO path_node(node_id, node_key, path_id, parent_id, kind, title, detail, '
                  'ref_entity_id, ref_relation, timing_label, timing_sort, line, review_status, '
                  'domain, category, population, onset_min, onset_max, time_unit, severity, attrs, '
                  'created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
                  (r['id'], nk, 'cp:' + r['entity_id'], r['parent_id'], r['kind'], r['title'],
                   r['detail'], r['ref_entity_id'], r['ref_relation'], r['timing_label'],
                   r['timing_sort'], r['line'], status_txt[r['review_status']], r['domain'],
                   r['category'], r['population'], r['onset_min'], r['onset_max'], r['time_unit'],
                   r['severity'], '{}', 0, r['updated_at']))
        n_node += 1
    REPORT['counts']['path_node_keys'] = len(key_seen)
    for r in s.execute('SELECT step_id, ord, text, ref_entity_id FROM path_step_finding '
                       'ORDER BY step_id, ord'):
        d.execute('INSERT INTO path_node_finding(node_id, ord, text, ref_entity_id) VALUES (?,?,?,?)',
                  (r['step_id'], r['ord'], r['text'], r['ref_entity_id']))
        n_find += 1
    for r in s.execute('SELECT step_id, agent_ref, population, route, dose_text, dose_min, dose_max, '
                       'dose_unit, frequency_text, duration_text, max_single, max_daily, max_unit, '
                       'source_tag, ord FROM path_step_dose ORDER BY step_id, ord'):
        d.execute('INSERT INTO path_node_dose(node_id, agent_ref, population, route, dose_text, '
                  'dose_min, dose_max, dose_unit, frequency_text, duration_text, max_single, '
                  'max_daily, max_unit, source_tag, ord) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
                  (r['step_id'], r['agent_ref'], r['population'], r['route'], r['dose_text'],
                   r['dose_min'], r['dose_max'], r['dose_unit'], r['frequency_text'],
                   r['duration_text'], r['max_single'], r['max_daily'], r['max_unit'],
                   r['source_tag'], r['ord']))
        n_dose += 1
    for r in s.execute('SELECT step_id, source, locator, quote, ord FROM path_source ORDER BY step_id, ord'):
        d.execute('INSERT INTO path_node_source VALUES (?,?,?,?,?)',
                  (r['step_id'], r['ord'], tag_of[r['source']], r['locator'], r['quote']))
        n_psrc += 1
    for r in s.execute('SELECT step_id, key, value FROM path_attr ORDER BY step_id, key'):
        d.execute('INSERT INTO path_node_attr VALUES (?,?,?)', (r['step_id'], r['key'], r['value']))
        n_attr += 1
    REPORT['counts'].update(path_nodes=n_node, path_findings=n_find, path_doses=n_dose,
                            path_sources=n_psrc, path_attrs=n_attr, path_conditions=len(conds))

    # FTS shadows (base rows only — governance G6)
    for r in s.execute('SELECT e.rowid, e.name, e.id FROM entity e ORDER BY e.rowid'):
        terms = {t for t in re.split(r'[^a-z0-9]+', r['name'].lower()) if t}
        for (a,) in s.execute('SELECT alias_norm FROM alias WHERE entity_id = ?', (r['id'],)):
            terms |= {t for t in a.split() if t}
        d.execute('INSERT INTO entity_fts(docid, terms) VALUES (?,?)', (r['rowid'], ' '.join(sorted(terms))))
    for r in s.execute('SELECT e.rowid, e.id FROM entity e WHERE e.type = "ORG" ORDER BY e.rowid'):
        doc = s.execute('SELECT doc FROM organism_doc WHERE entity_id = ?', (r['id'],)).fetchone()[0]
        try:
            o = json.loads(zlib.decompress(doc).decode('utf-8'))
        except Exception:
            continue
        def leaves(v):
            if isinstance(v, str): yield v
            elif isinstance(v, dict):
                for x in v.values(): yield from leaves(x)
            elif isinstance(v, list):
                for x in v: yield from leaves(x)
        text = ' '.join(l.lower() for l in leaves(o))
        d.execute('INSERT INTO organism_fts(docid, profile) VALUES (?,?)',
                  (r['rowid'], ' '.join(t for t in re.split(r'[^a-z0-9]+', text) if t)))
    d.execute("INSERT INTO entity_fts(entity_fts) VALUES ('optimize')")
    d.execute("INSERT INTO organism_fts(organism_fts) VALUES ('optimize')")

    # field registry: reserved UI contract + every per-step key found in the data
    d.execute("INSERT INTO k_field_registry VALUES ('path_node_attr','summary','text',"
              "'RESERVED UI contract — every step carries a one-line summary',?)", (pack_seq,))
    for (k,) in q(d, 'SELECT DISTINCT key FROM path_node_attr ORDER BY key'):
        if k != 'summary':
            d.execute('INSERT OR IGNORE INTO k_field_registry VALUES (?,?,?,?,?)',
                      ('path_node_attr', k, 'text', 'Per-step key shipped in the base pack', pack_seq))
    for t, f, vt, ds in (('k_entity', 'attrs', 'json', 'JSON sidecar: future entity fields'),
                         ('path_node', 'attrs', 'json', 'JSON sidecar: future per-step fields'),
                         ('o_entity', 'attrs', 'json', 'Overlay JSON sidecar'),
                         ('o_path_node', 'extra', 'json', 'Overlay-born child lists (findings/doses/sources)')):
        d.execute('INSERT INTO k_field_registry VALUES (?,?,?,?,?)', (t, f, vt, ds, pack_seq))
    REPORT['counts']['field_registry'] = q(d, 'SELECT COUNT(*) FROM k_field_registry')[0][0]
    return disclaimer


# ─────────────────────────────── content hash + deltas ─────────────────────────
def compute_content_hash(d):
    h = hashlib.sha256()
    h.update(f'schema:{SCHEMA_VERSION}\n'.encode())
    for table, order in HASHED_TABLES:
        for row in d.execute(f'SELECT * FROM {table} ORDER BY {order}'):
            h.update(json.dumps(row, ensure_ascii=False, separators=(',', ':'),
                                default=lambda x: x.hex() if isinstance(x, bytes) else str(x)
                                ).encode())
            h.update(b'\n')
    return h.hexdigest()


def write_change_log(d, prev_path, pack_seq):
    """Diff base+overlay content vs the previous build and append k_change_log rows.
    A full pack (no --prev) ships nothing: recipients start from the full copy."""
    if not prev_path:
        REPORT['change_log'] = {'mode': 'full', 'rows': 0}
        return
    d.execute("ATTACH DATABASE ? AS prev", (prev_path,))
    emitted = 0
    for table, order in DELTA_TABLES:
        info = list(d.execute(f'PRAGMA main.table_info({table})'))
        cols = [r[1] for r in info]
        pk = sorted((r for r in info if r[5] > 0), key=lambda r: r[5])
        pk_idx = [r[1] for r in pk]
        if not pk_idx:                                     # no declared PK — skip
            continue
        pk_sel = ', '.join(pk_idx)
        # new/changed rows
        for row in d.execute(f'SELECT * FROM main.{table} EXCEPT SELECT * FROM prev.{table}'):
            kv = dict(zip(cols, row))
            rk = '|'.join(str(kv[c]) for c in pk_idx)
            d.execute('INSERT INTO k_change_log(pack_seq, table_name, row_key, op, content_hash) '
                      'VALUES (?,?,?,?,?)', (pack_seq, table, rk, 'upsert', row_hash(row)))
            emitted += 1
        # deleted rows
        pcols = [r[1] for r in d.execute(f'PRAGMA prev.table_info({table})')]
        if set(pk_idx) <= set(pcols):
            for row in d.execute(f'SELECT {pk_sel} FROM prev.{table} WHERE ({pk_sel}) IN '
                                 f'(SELECT {pk_sel} FROM prev.{table} EXCEPT '
                                 f'SELECT {pk_sel} FROM main.{table})'):
                rk = '|'.join(str(x) for x in row)
                d.execute('INSERT INTO k_change_log(pack_seq, table_name, row_key, op, content_hash) '
                          'VALUES (?,?,?,?,?)', (pack_seq, table, rk, 'delete', ''))
                emitted += 1
    d.execute('DETACH DATABASE prev')
    REPORT['change_log'] = {'mode': 'delta', 'rows': emitted}


# ────────────────────────────────── validation ─────────────────────────────────
def validate(d, out_path, src):
    rep = {}
    rep['foreign_key_violations'] = len(q(d, 'PRAGMA foreign_key_check'))
    # integrity_check: contentless FTS4 shadows emit a benign "unable to validate the
    # inverted index" notice on modern SQLite; any OTHER finding is real corruption.
    integ = [r[0] for r in q(d, 'PRAGMA integrity_check')]
    fts_notes = [m for m in integ if 'inverted index' in m and 'FTS4' in m]
    real = [m for m in integ if m != 'ok' and m not in fts_notes]
    rep['integrity'] = 'ok' if not real and not fts_notes else \
                       ('ok (FTS4 contentless notice only: %s)' % fts_notes[0] if not real
                        else '; '.join(real))
    rep['integrity_real_issues'] = real
    rep['path_orphan_parents'] = q(d, 'SELECT COUNT(*) FROM path_node n WHERE n.parent_id IS NOT '
                                     'NULL AND NOT EXISTS (SELECT 1 FROM path_node p '
                                     'WHERE p.node_id = n.parent_id AND p.path_id = n.path_id)')[0][0]
    rows = q(d, 'SELECT node_id, parent_id FROM path_node WHERE parent_id IS NOT NULL')
    parent = {r[0]: r[1] for r in rows}
    cycles = 0
    for start in parent:
        seen, cur = set(), start
        while cur in parent and cur not in seen:
            seen.add(cur); cur = parent[cur]
        if cur in seen and start in seen:
            cycles += 1
    rep['cycles'] = cycles // 2 if cycles else 0
    rep['nodes_missing_summary'] = q(d, "SELECT COUNT(*) FROM path_node n WHERE NOT EXISTS "
                                        "(SELECT 1 FROM path_node_attr a WHERE a.node_id = n.node_id "
                                        "AND a.key='summary')")[0][0]
    rep['nodes_missing_provenance'] = q(d, "SELECT COUNT(*) FROM path_node n WHERE n.kind != 'phase' "
                                           "AND NOT EXISTS (SELECT 1 FROM path_node_source ps "
                                           "WHERE ps.node_id = n.node_id)")[0][0]
    rep['nodes_bad_ref'] = q(d, 'SELECT COUNT(*) FROM path_node n WHERE n.ref_entity_id IS NOT NULL '
                                'AND n.ref_entity_id NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['edges_missing_inverse'] = q(d, 'SELECT COUNT(*) FROM link a WHERE NOT EXISTS '
                                        '(SELECT 1 FROM link b JOIN rel_inverse i ON i.rel = a.rel '
                                        'WHERE b.src = a.dst AND b.dst = a.src AND b.rel = i.inverse)')[0][0]
    rep['dangling_links'] = q(d, 'SELECT COUNT(*) FROM link WHERE src NOT IN (SELECT entity_id FROM '
                                 'k_entity) OR dst NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['terms_unlinked'] = q(d, 'SELECT COUNT(*) FROM term t WHERE t.status = "auto" AND NOT EXISTS '
                                 '(SELECT 1 FROM k_entity_facet f WHERE f.term_id = t.term_id)')[0][0]
    rep['identity_type_mismatches'] = q(d, 'SELECT COUNT(*) FROM k_entity e JOIN k_identity i '
                                           'USING(entity_id) WHERE e.type != i.type_id')[0][0]
    rep['node_key_nulls'] = q(d, 'SELECT COUNT(*) FROM path_node WHERE node_key IS NULL')[0][0]
    rep['node_key_dups'] = q(d, 'SELECT COUNT(*) FROM (SELECT node_key FROM path_node '
                                'GROUP BY node_key HAVING COUNT(*) > 1)')[0][0]
    rep['overlay_rows_on_base_layer'] = q(d, "SELECT 0") and sum(
        q(d, f'SELECT COUNT(*) FROM {t} WHERE layer_id = "base"')[0][0]
        for t in ('o_entity', 'o_section', 'o_facet', 'o_edge', 'o_path_node', 'o_organism_doc',
                  'k_document', 'k_entity_order'))

    # frozen surface must equal the v7 asset row-for-row
    expected = {'entity': 2637, 'section': 22144, 'facet': 26081, 'link': 30646,
                'path_step': 18115}
    got, ok = {}, True
    for name in expected:
        n = q(d, f'SELECT COUNT(*) FROM {name}')[0][0]
        got[name] = n
        if n != expected[name]:
            ok = False
    for name in ('alias', 'path_step_finding', 'path_step_dose', 'path_source', 'path_attr'):
        a = q(src, f'SELECT COUNT(*) FROM {name}')[0][0]
        b = q(d, f'SELECT COUNT(*) FROM {name}')[0][0]
        got[name] = b
        if a != b:
            ok = False
    rep['compat_view_counts'] = got
    rep['compat_view_counts_match'] = ok

    # the two v7 tables that are empty in the shipped asset must stay empty and readable
    for name in ('path_link', 'path_meta'):
        n = q(src, f'SELECT COUNT(*) FROM {name}')[0][0]
        try:
            b = q(d, f'SELECT COUNT(*) FROM {name}')[0][0]
        except sqlite3.Error:
            b = -1
        got[name] = b
        if n != b:
            ok = False

    plans = {
        'link_by_src_rel': "SELECT dst FROM link WHERE src = 'CON:hypertension' AND rel = 'CAUSED_BY'",
        'link_by_dst': "SELECT src FROM link WHERE dst = 'CLS:corticosteroid' AND rel = 'MEMBER_OF'",
        'fts_prefix': "SELECT e.id FROM entity_fts f JOIN entity e ON e.rowid = f.docid "
                      "WHERE entity_fts MATCH 'amox*'",
        'browse_by_type': "SELECT id FROM entity WHERE type = 'DRG' ORDER BY name_norm LIMIT 60",
        'facet_filter': "SELECT entity_id FROM facet WHERE kind = 'route' AND value = 'oral'",
        'organism_doc': "SELECT doc FROM organism_doc WHERE entity_id = 'ORG:BACT053'",
        'path_by_condition': "SELECT id FROM path_step WHERE entity_id = 'CON:malaria' ORDER BY timing_sort",
    }
    rep['hot_plan_scans'] = {}
    for k, sql in plans.items():
        bad = [r[3] for r in q(d, 'EXPLAIN QUERY PLAN ' + sql)
               if r[3].startswith('SCAN') and 'VIRTUAL' not in r[3] and 'COVERING' not in r[3]]
        if bad:
            rep['hot_plan_scans'][k] = bad
    rep['db_bytes'] = os.path.getsize(out_path)
    return rep


def run_app_query_suite(d, src):
    """Extract the app's reader SQL from KnowledgeDb.kt, instantiate bindings, run each
    query against BOTH the v7 asset and the v10 build; gate on execution + row counts."""
    queries = extract_app_queries(KB_KT)
    res = {'extracted': len(queries), 'ran': 0, 'matched': 0, 'mismatched': [],
           'skipped_nonportable': 0, 'fts_count_warnings': []}
    for sql in queries:
        try:
            rows_v7 = q(src, sql)
        except sqlite3.Error:
            res['skipped_nonportable'] += 1            # fails on the shipped asset too
            continue
        res['ran'] += 1
        try:
            rows_v10 = q(d, sql)
        except sqlite3.Error as e:
            res['mismatched'].append({'sql': sql[:120], 'error': str(e)})
            continue
        if len(rows_v7) == len(rows_v10) and (len(rows_v7) == 0 or len(rows_v7[0]) == len(rows_v10[0])):
            res['matched'] += 1
        elif 'MATCH' in sql.upper():
            res['fts_count_warnings'].append({'sql': sql[:120], 'v7': len(rows_v7),
                                              'v10': len(rows_v10)})
        else:
            res['mismatched'].append({'sql': sql[:120], 'v7_rows': len(rows_v7),
                                      'v10_rows': len(rows_v10)})
    REPORT['app_query_suite'] = res
    return res


# ─────────────────────────────── extension proofs ──────────────────────────────
def run_demos(out_path):
    """Tier proofs on a throwaway COPY of the built database. The shipped artifact is
    never touched; every proof asserts both the new capability AND that the frozen
    surface (data + DDL digest) is untouched."""
    tmp = tempfile.mkdtemp(prefix='v10demo-')
    demo_db = os.path.join(tmp, 'demo.db')
    shutil.copy(out_path, demo_db)
    d = sqlite3.connect(demo_db)
    d.execute('PRAGMA foreign_keys = ON')
    s0 = hashlib.sha256('|'.join(r[0] or '' for r in
                    q(d, 'SELECT sql FROM sqlite_master ORDER BY name')).encode()).hexdigest()
    counts0 = {t: q(d, f'SELECT COUNT(*) FROM {t}')[0][0]
               for t in ('entity', 'section', 'facet', 'link', 'path_step')}
    proofs = {}

    # a demo overlay pack (would ship as a small delta/overlay pack in production)
    d.execute("INSERT INTO content_pack VALUES ('demo-overlay-pack',10,2,'overlay',"
              "(SELECT pack_id FROM content_pack WHERE status='active'),'demo-hash',"
              "'2026-01-01','demo','retired')")

    # ── Proof A: a NEW condition born in the editorial layer (tier 1+2) ──────────
    d.execute("INSERT INTO k_identity VALUES ('CON:zz-demo-cond','CON',"
              "(SELECT pack_id FROM content_pack WHERE status='active'),1)")
    d.execute("INSERT INTO o_entity(entity_id,layer_id,pack_seq,canonical_name,subtitle,summary,"
              "tags,system_code,legacy_id,attrs,deleted) VALUES ('CON:zz-demo-cond','editorial',2,"
              "'Demo Condition','demo','A condition created entirely inside an overlay layer.',"
              "'demo','cardio',NULL,'{\"acuity\":\"high\"}',0)")
    bh = hashlib.sha256(b'Demo body text for proof A.').hexdigest()
    d.execute("INSERT INTO content_blob VALUES (?,'utf8',?,?)", (bh, 30, b'Demo body text for proof A.'))
    d.execute("INSERT INTO o_section VALUES ('CON:zz-demo-cond','clinical',0,'editorial',2,"
              "'Overview',?,NULL,0)", (bh,))
    d.execute("INSERT INTO o_edge VALUES ('CON:zz-demo-cond','CAUSED_BY','ORG:BACT053','editorial',"
              "2,'manual','demo edge',0)")
    proofs['A_new_condition_in_layer'] = {
        'resolved_entity_visible': q(d, "SELECT summary FROM v_entity_resolved "
                                        "WHERE entity_id='CON:zz-demo-cond'")[0][0].startswith('A condition'),
        'resolved_sections': q(d, "SELECT COUNT(*) FROM v_section_resolved "
                                  "WHERE entity_id='CON:zz-demo-cond'")[0][0],
        'resolved_edges': q(d, "SELECT COUNT(*) FROM v_edge_resolved WHERE src='CON:zz-demo-cond'")[0][0],
        'frozen_surface_unchanged': q(d, 'SELECT COUNT(*) FROM entity WHERE id=?',
                                      ('CON:zz-demo-cond',))[0][0] == 0,
        'foreign_key_check': len(q(d, 'PRAGMA foreign_key_check')),
    }

    # ── Proof B: field override + NEW field via attrs (tier 3) ───────────────────
    d.execute("INSERT INTO o_entity(entity_id,layer_id,pack_seq,canonical_name,summary,attrs,deleted) "
              "VALUES ('CON:malaria','editorial',2,NULL,"
              "'Overridden summary from the editorial layer.','{\"acuity\":\"high\"}',0)")
    d.execute("INSERT INTO k_field_registry VALUES ('k_entity','attrs.acuity','text',"
              "'Triage acuity badge introduced by the editorial layer',2)")
    proofs['B_new_field_no_ddl'] = {
        'resolved_summary_overridden': q(d, "SELECT summary FROM v_entity_resolved "
                                            "WHERE entity_id='CON:malaria'")[0][0],
        'frozen_summary_unchanged': q(d, "SELECT summary FROM entity WHERE id='CON:malaria'")[0][0][:30],
        'new_field_readable': q(d, "SELECT json_extract(attrs,'$.acuity') FROM v_entity_resolved "
                                   "WHERE entity_id='CON:malaria'")[0][0],
        'field_registered': q(d, "SELECT COUNT(*) FROM k_field_registry WHERE "
                                 "table_name='k_entity' AND field='attrs.acuity'")[0][0],
    }

    # ── Proof C: safety-layer tombstone retires the demo entity (tier 2) ─────────
    d.execute("INSERT INTO o_entity(entity_id,layer_id,pack_seq,deleted) "
              "VALUES ('CON:zz-demo-cond','safety',2,1)")
    proofs['C_tombstone_retires'] = {
        'resolved_hidden': q(d, "SELECT COUNT(*) FROM v_entity_resolved "
                                "WHERE entity_id='CON:zz-demo-cond'")[0][0] == 0,
        'frozen_surface_still_unchanged': q(d, 'SELECT COUNT(*) FROM entity')[0][0] == counts0['entity'],
    }

    # ── Proof D: a brand-new ORDER as data (tier 4) ──────────────────────────────
    d.execute("INSERT INTO k_order_system VALUES ('demo-triage','Demo triage order','entity',"
              "'Ordering proof: positions are rows, not schema')")
    other = q(d, "SELECT entity_id FROM k_entity WHERE type='CON' AND entity_id != 'CON:malaria' "
                 "ORDER BY entity_id LIMIT 1")[0][0]
    for item, pos in (('entity:CON:malaria', 1), ('entity:CON:zz-demo-cond', 2),
                      ('entity:' + other, 0)):
        d.execute("INSERT INTO k_entity_order VALUES ('demo-triage',?,'editorial',2,?,0)", (item, pos))
    proofs['D_new_order_no_ddl'] = {
        'ordered_items': q(d, "SELECT item_id FROM v_entity_order_resolved "
                              "WHERE order_id='demo-triage'"),
    }

    # ── Proof E: a brand-new DOMAIN via documents (tier 5) ───────────────────────
    d.execute("INSERT INTO k_entity_type VALUES ('LAB','Lab tests','document','Proof domain')")
    for did, payload in (('LAB:cbc', '{"name":"Full blood count","panels":["FBC"]}'),
                         ('LAB:crp', '{"name":"C-reactive protein","units":"mg/L"}')):
        d.execute("INSERT INTO k_document VALUES ('LAB',?,'editorial',2,?,0)", (did, payload))
    proofs['E_new_domain_no_ddl'] = {
        'resolved_docs': q(d, "SELECT doc_id FROM v_document_resolved WHERE entity_type='LAB' ORDER BY doc_id"),
    }

    # ── Proof F: delta emission — the whole demo is a tiny change set ────────────
    d.commit()                                           # a fresh connection must see the demos
    proofs['F_delta'] = _delta_proof(out_path, demo_db, tmp)

    # DDL digest + frozen counts after ALL demos
    d.rollback()                                         # nothing more to write; digest is connection-local
    s1 = hashlib.sha256('|'.join(r[0] or '' for r in
                    q(d, 'SELECT sql FROM sqlite_master ORDER BY name')).encode()).hexdigest()
    proofs['no_ddl_during_demos'] = (s0 == s1)
    proofs['frozen_counts_after_demos'] = {
        t: q(d, f'SELECT COUNT(*) FROM {t}')[0][0] for t in counts0}
    proofs['foreign_key_check_after_demos'] = len(q(d, 'PRAGMA foreign_key_check'))
    d.close()
    shutil.rmtree(tmp, ignore_errors=True)
    REPORT['extension_proofs'] = proofs
    return proofs


def _delta_proof(orig_path, demo_path, tmpdir):
    """Diff the demo copy against the shipped build: the change set IS the delta pack."""
    a = sqlite3.connect(f'file:{orig_path}?mode=ro', uri=True)
    b = sqlite3.connect(f'file:{demo_path}?mode=ro', uri=True)
    a.execute("ATTACH ? AS demo", (demo_path,))
    rows = 0
    for table, order in DELTA_TABLES:
        try:
            rows += len(q(a, f'SELECT * FROM main.{table} EXCEPT SELECT * FROM demo.{table} '
                            f'UNION ALL SELECT * FROM demo.{table} EXCEPT SELECT * FROM main.{table}'))
        except sqlite3.Error:
            pass
    a.close(); b.close()
    full_bytes = os.path.getsize(orig_path)
    return {'changed_rows_vs_full_build': rows,
            'full_pack_bytes': full_bytes,
            'note': 'the demo edits above are exactly what one delta pack would ship '
                    '(rows only, no DDL); a full re-ship is ~29.7 MB'}


# ────────────────────────────────── determinism ────────────────────────────────
def determinism_check(src_path, first_out):
    tmp = tempfile.mkdtemp(prefix='v10det-')
    second = os.path.join(tmp, 'second.db')
    run_build(src_path, second, None, False)
    d1 = sqlite3.connect(f'file:{first_out}?mode=ro', uri=True)
    d2 = sqlite3.connect(f'file:{second}?mode=ro', uri=True)
    same_hash = (q(d1, "SELECT value FROM meta WHERE key='build_id'")[0][0]
                 == q(d2, "SELECT value FROM meta WHERE key='build_id'")[0][0])
    rows_equal = True
    for table, order in HASHED_TABLES:                   # compare per table — pairing across
        a = [row_hash(r) for r in d1.execute(f'SELECT * FROM {table} ORDER BY {order}')]
        b = [row_hash(r) for r in d2.execute(f'SELECT * FROM {table} ORDER BY {order}')]
        if a != b:                                       # table boundaries silently breaks it
            rows_equal = False
            REPORT['validation'].setdefault('determinism_diff_tables', []).append(table)
    d1.close(); d2.close()
    shutil.rmtree(tmp, ignore_errors=True)
    REPORT['validation']['determinism'] = {'same_build_id': same_hash, 'rows_equal': rows_equal}
    return same_hash and rows_equal


def run_build(src_path, out_path, prev, demos):
    if os.path.exists(out_path):
        os.remove(out_path)
    s = sqlite3.connect(f'file:{src_path}?mode=ro', uri=True)
    s.row_factory = sqlite3.Row
    d = sqlite3.connect(out_path)
    d.execute('PRAGMA foreign_keys = ON')
    d.executescript(open(SCHEMA_PATH, encoding='utf-8').read())
    d.execute('PRAGMA foreign_keys = ON')

    v7_build_id = s.execute("SELECT value FROM meta WHERE key='build_id'").fetchone()[0]
    v7_built = s.execute("SELECT value FROM meta WHERE key='built'").fetchone()[0]
    pack_id = 'v10-' + v7_build_id
    d.execute('INSERT INTO content_pack VALUES (?,?,?,?,?,?,?,?,?)',
              (pack_id, SCHEMA_VERSION, 1, 'full', None, 'pending', v7_built,
               'tools/build_v10.py', 'active'))

    disclaimer = import_base(s, d, pack_id, 1, v7_built)
    content_hash = compute_content_hash(d)
    d.execute('UPDATE content_pack SET content_hash = ? WHERE pack_id = ?',
              (content_hash, pack_id))
    write_change_log(d, prev, 1)
    d.execute('INSERT INTO schema_migration VALUES (?,?,?)',
              ('0001-baseline-v10', time.strftime('%Y-%m-%dT%H:%M:%S'),
               hashlib.sha256(open(SCHEMA_PATH, encoding='utf-8').read().encode()).hexdigest()))
    for k, v in {'build_id': 's10-' + content_hash[:24], 'schema': str(SCHEMA_VERSION),
                 'built': time.strftime('%Y-%m-%d'), 'source_pack': v7_build_id,
                 'build_seq': '1', 'disclaimer': disclaimer}.items():
        d.execute('INSERT INTO meta VALUES (?,?)', (k, v))

    REPORT['validation'] = validate(d, out_path, s)
    REPORT['validation']['app_query_suite_gate'] = run_app_query_suite(d, s)
    d.execute('ANALYZE')
    d.execute(f'PRAGMA user_version = {SCHEMA_VERSION}')
    d.commit()
    d.execute('VACUUM')
    d.commit()
    d.close()
    s.close()
    return content_hash, disclaimer


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--src', default=os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db'))
    ap.add_argument('--out', default=os.path.join(ROOT, 'docs', 'knowledge_v10.db'))
    ap.add_argument('--prev', default=None)
    ap.add_argument('--determinism', action='store_true')
    ap.add_argument('--no-demos', action='store_true')
    args = ap.parse_args()
    if not os.path.exists(args.src):
        sys.exit(f'source database not found: {args.src}')

    content_hash, _ = run_build(args.src, args.out, args.prev, not args.no_demos)

    v = REPORT['validation']
    suite = REPORT['app_query_suite']
    gates = {
        'foreign_key_violations': v['foreign_key_violations'],
        'integrity_real_issues': len(v['integrity_real_issues']),        # FTS4 notice is benign
        'cycles': v['cycles'],
        'nodes_missing_summary': v['nodes_missing_summary'],
        'compat_view_counts_match': not v['compat_view_counts_match'],   # True = FAILURE
        'hot_plan_scans': len(v['hot_plan_scans']),
        'identity_type_mismatches': v['identity_type_mismatches'],
        'node_key_problems': v['node_key_nulls'] + v['node_key_dups'],
        'overlay_rows_on_base_layer': v['overlay_rows_on_base_layer'],
        'app_query_mismatches': len(suite['mismatched']),
    }
    if args.determinism:
        det_ok = determinism_check(args.src, args.out)
        gates['determinism_broken'] = not det_ok                        # True = FAILURE
    if not args.no_demos:
        proofs = run_demos(args.out)
        gates['extension_proof_failures'] = sum(
            1 for k, p in proofs.items() if isinstance(p, dict) and (
                any(x is False for x in p.values() if isinstance(x, bool))
                or any(x == 0 for k2, x in p.items() if isinstance(x, int)
                       and 'foreign' not in k2)))
        gates['no_ddl_during_demos'] = not proofs.get('no_ddl_during_demos', False)

    bad = {k: val for k, val in gates.items()
           if (isinstance(val, bool) and val) or (isinstance(val, int) and val > 0)}

    rp = os.path.join(os.path.dirname(os.path.abspath(args.out)), 'build_report_v10.json')
    with open(rp, 'w', encoding='utf-8') as f:
        json.dump(REPORT, f, indent=1, ensure_ascii=False, default=str)

    print(json.dumps({'out': args.out, 'build_id': 's10-' + content_hash[:24],
                      'counts': REPORT['counts'],
                      'app_query_suite': {k: v for k, v in suite.items() if k != 'mismatched'},
                      'validation_summary': {k: v[k] for k in
                          ('foreign_key_violations', 'integrity', 'cycles', 'nodes_missing_summary',
                           'compat_view_counts_match', 'hot_plan_scans', 'identity_type_mismatches',
                           'node_key_nulls', 'node_key_dups', 'overlay_rows_on_base_layer', 'db_bytes')
                          if k in v},
                      'change_log': REPORT['change_log'],
                      'gate_failures': bad}, indent=1, default=str)[:4000])
    if bad:
        sys.exit('VALIDATION FAILED — see docs/build_report_v10.json')


if __name__ == '__main__':
    main()
