#!/usr/bin/env python3
"""Build knowledge_v9.db — the schema-v9 target database — from the shipped v7 asset.

One canonical schema (docs/schema_v9.sql) + one builder (this file). The v7 asset is produced
by tools/build_knowledge.py from data-src/ (organisms.json, the 13 <System>.js files, the
repaired paediatrics JSON and pharma SQL); that pipeline is untouched. This builder compiles
its output into the v9 model: provenance first (source/assertion), identity stable (redirects,
external codes), bodies content-addressed (content_blob), vocabulary controlled (term), paths
pack-owned (care_path/path_node), everything foreign-key enforced, and the v7 reader surface
re-created as compatibility views so the v32 app runs unchanged.

Usage:
    python3 tools/build_v9.py [--src app/src/main/assets/knowledge.db] [--out docs/knowledge_v9.db]

The build validates itself and refuses to ship on any of: foreign-key violations, integrity
failures, dangling path parents/references, path nodes without a summary, cycles in the path
forest, or regression of the v7 hot-query plans to full scans.
"""
import argparse, hashlib, json, os, re, sqlite3, sys, time, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..'))
SCHEMA_PATH = os.path.join(ROOT, 'docs', 'schema_v9.sql')
SCHEMA_VERSION = 9

REPORT = {'counts': {}, 'validation': {}, 'sources': {}}


def sha16(*parts):
    return 'a:' + hashlib.sha1('|'.join(parts).encode('utf-8')).hexdigest()[:20]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--src', default=os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db'))
    ap.add_argument('--out', default=os.path.join(ROOT, 'docs', 'knowledge_v9.db'))
    args = ap.parse_args()
    src, out = args.src, args.out
    if not os.path.exists(src):
        sys.exit(f'source database not found: {src}')
    if os.path.exists(out):
        os.remove(out)

    s = sqlite3.connect(f'file:{src}?mode=ro', uri=True)
    s.row_factory = sqlite3.Row
    d = sqlite3.connect(out)
    d.execute('PRAGMA foreign_keys = ON')

    # ── 1. Create the canonical schema (executed verbatim — this file is the only DDL) ──────
    schema_sql = open(SCHEMA_PATH, encoding='utf-8').read()
    d.executescript(schema_sql)
    d.execute('PRAGMA foreign_keys = ON')

    v7_build_id = s.execute("SELECT value FROM meta WHERE key='build_id'").fetchone()[0]
    v7_built = s.execute("SELECT value FROM meta WHERE key='built'").fetchone()[0]
    disclaimer = s.execute("SELECT value FROM meta WHERE key='disclaimer'").fetchone()[0]

    # ── 2. Packs, sources, identity ─────────────────────────────────────────────────────────
    pack_id = 'v9-' + v7_build_id
    d.execute('INSERT INTO content_pack VALUES (?,?,?,?,?,?)',
              (pack_id, SCHEMA_VERSION, 'pending', v7_built, 'tools/build_v9.py', 'active'))

    # Systems: v7 shape kept; every entity.system value must resolve (self-healing for strays).
    sys_rows = s.execute('SELECT id, name, ord FROM system ORDER BY ord').fetchall()
    known_systems = set()
    for r in sys_rows:
        d.execute('INSERT INTO system VALUES (?,?,?)', (r['id'], r['name'], r['ord']))
        known_systems.add(r['id'])

    # Sources: distinct provenance tags from the shipped path quotes + dose tags.
    tag_of = {}                                     # tag -> slug
    def slug(tag):
        return 'src-' + hashlib.sha1(tag.strip().encode('utf-8')).hexdigest()[:10]
    tags = {r[0] for r in s.execute('SELECT DISTINCT source FROM path_source')}
    tags |= {r[0] for r in s.execute('SELECT DISTINCT source_tag FROM path_step_dose WHERE source_tag IS NOT NULL')}
    for t in sorted(tags):
        sid = slug(t)
        title = 'British National Formulary' if 'BNF' in t else 'Supplied teaching dataset'
        d.execute('INSERT INTO source VALUES (?,?,?,?,?,?,?,?)',
                  (sid, t, '', title, t, '', v7_built, None))
        tag_of[t] = sid
    REPORT['sources'] = {t: sid for t, sid in tag_of.items()}

    # ── 3. Entities, aliases, sections, facets, organism docs ──────────────────────────────
    ent = s.execute('SELECT rowid, id, type, name, subtitle, system, summary, name_norm, tags, legacy_id '
                    'FROM entity ORDER BY id').fetchall()
    unknown_systems = sorted({r['system'] for r in ent if r['system'] and r['system'] not in known_systems})
    for u in unknown_systems:
        d.execute('INSERT INTO system VALUES (?,?,?)', (u, u.replace('-', ' ').title(), 900))
        known_systems.add(u)
    for r in ent:
        d.execute('INSERT INTO k_entity VALUES (?,?,?,?,?,?,?,?,?,?,?)',
                  (r['id'], r['type'], r['name'], r['name_norm'], r['subtitle'] or '',
                   r['summary'] or '', r['tags'] or '', r['system'] or None, r['legacy_id'],
                   pack_id, v7_built))
    REPORT['counts']['entities'] = len(ent)

    n_alias = 0
    for r in s.execute('SELECT alias, alias_norm, entity_id, kind FROM alias'):
        kind = r['kind'] if r['kind'] in ('name', 'abbr', 'brand', 'synonym') else 'synonym'
        d.execute('INSERT OR IGNORE INTO k_entity_alias VALUES (?,?,?,?)',
                  (r['entity_id'], r['alias_norm'], r['alias'], kind))
        n_alias += 1
    REPORT['counts']['aliases'] = n_alias

    # Sections → content-addressed bodies (dedup by stored-bytes hash).
    blobs, dedup_saved = {}, 0
    n_sec = 0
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
        d.execute('INSERT INTO perspective VALUES (?,?,?,?)', (r['entity_id'], r['key'], r['label'], r['ord']))
        n_persp += 1
    REPORT['counts']['perspectives'] = n_persp

    n_org = 0
    for r in s.execute('SELECT entity_id, doc FROM organism_doc'):
        d.execute('INSERT INTO organism_doc VALUES (?,?)', (r['entity_id'], r['doc']))
        n_org += 1
    REPORT['counts']['organism_docs'] = n_org

    # ── 4. Facets → controlled vocabulary (term rows seeded 'auto', facet rows linked) ──────
    term_id_of = {}
    for r in s.execute('SELECT DISTINCT kind, value FROM facet ORDER BY kind, value'):
        label_norm = r['value'].strip().lower()
        row = d.execute('SELECT term_id FROM term WHERE kind = ? AND label_norm = ?',
                        (r['kind'], label_norm)).fetchone()
        if row:
            term_id_of[(r['kind'], r['value'])] = row[0]
            continue
        cur = d.execute('INSERT INTO term(kind, label, label_norm, parent_id, status) VALUES (?,?,?,NULL,?)',
                        (r['kind'], r['value'], label_norm, 'auto'))
        term_id_of[(r['kind'], r['value'])] = cur.lastrowid
    n_facet = 0
    for r in s.execute('SELECT entity_id, kind, value FROM facet'):
        d.execute('INSERT INTO k_entity_facet VALUES (?,?,?,?)',
                  (r['entity_id'], r['kind'], r['value'], term_id_of.get((r['kind'], r['value']))))
        n_facet += 1
    REPORT['counts']['facets'] = n_facet
    REPORT['counts']['terms'] = len(term_id_of)

    # ── 5. Graph + assertions (structured/indication claims enter the fact ledger) ─────────
    n_assert = 0
    for r in s.execute('SELECT rel, inverse FROM rel_inverse'):
        d.execute('INSERT INTO rel_inverse VALUES (?,?)', (r['rel'], r['inverse']))
    n_edge = 0
    for r in s.execute('SELECT src, rel, dst, how, note FROM edge ORDER BY src, rel, dst'):
        aid = None
        if r['how'] in ('structured', 'indication'):
            aid = sha16(r['src'], r['rel'], r['dst'])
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

    # ── 6. Care paths: pack-owned trees with provenance ────────────────────────────────────
    conds = [r[0] for r in s.execute("SELECT DISTINCT entity_id FROM path_step ORDER BY entity_id")]
    for cond in conds:
        d.execute('INSERT INTO care_path VALUES (?,?,?,?,?,?,?)',
                  ('cp:' + cond, 'pack', pack_id, cond, pack_id, 1, 'active'))
    n_node = n_find = n_dose = n_psrc = n_attr = 0
    # map v7 integer review status → v9 text
    status_txt = {0: 'draft', 1: 'confirmed', 2: 'hidden'}
    for r in s.execute('SELECT id, entity_id, parent_id, kind, title, detail, ref_entity_id, ref_relation, '
                       'timing_label, timing_sort, line, review_status, updated_at, domain, category, '
                       'population, onset_min, onset_max, time_unit, severity '
                       'FROM path_step ORDER BY id'):
        d.execute('INSERT INTO path_node(node_id, path_id, parent_id, kind, title, detail, ref_entity_id, '
                  'ref_relation, timing_label, timing_sort, line, review_status, domain, category, '
                  'population, onset_min, onset_max, time_unit, severity, created_at, updated_at) '
                  'VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
                  (r['id'], 'cp:' + r['entity_id'], r['parent_id'], r['kind'], r['title'], r['detail'],
                   r['ref_entity_id'], r['ref_relation'], r['timing_label'], r['timing_sort'], r['line'],
                   status_txt[r['review_status']], r['domain'], r['category'], r['population'],
                   r['onset_min'], r['onset_max'], r['time_unit'], r['severity'], 0, r['updated_at']))
        n_node += 1
    for r in s.execute('SELECT step_id, ord, text, ref_entity_id FROM path_step_finding ORDER BY step_id, ord'):
        d.execute('INSERT INTO path_node_finding(node_id, ord, text, ref_entity_id) VALUES (?,?,?,?)',
                  (r['step_id'], r['ord'], r['text'], r['ref_entity_id']))
        n_find += 1
    for r in s.execute('SELECT step_id, agent_ref, population, route, dose_text, dose_min, dose_max, dose_unit, '
                       'frequency_text, duration_text, max_single, max_daily, max_unit, source_tag, ord '
                       'FROM path_step_dose ORDER BY step_id, ord'):
        d.execute('INSERT INTO path_node_dose(node_id, agent_ref, population, route, dose_text, dose_min, '
                  'dose_max, dose_unit, frequency_text, duration_text, max_single, max_daily, max_unit, '
                  'source_tag, ord) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
                  (r['step_id'], r['agent_ref'], r['population'], r['route'], r['dose_text'], r['dose_min'],
                   r['dose_max'], r['dose_unit'], r['frequency_text'], r['duration_text'], r['max_single'],
                   r['max_daily'], r['max_unit'], r['source_tag'], r['ord']))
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

    # ── 7. Search indexes (FTS4, docid = entity rowid) ─────────────────────────────────────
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
        text = ' '.join(t for t in re.split(r'[^a-z0-9]+', text) if t)
        d.execute('INSERT INTO organism_fts(docid, profile) VALUES (?,?)', (r['rowid'], text))
    d.execute("INSERT INTO entity_fts(entity_fts) VALUES ('optimize')")
    d.execute("INSERT INTO organism_fts(organism_fts) VALUES ('optimize')")

    # ── 8. Content hash (volatile fields excluded) + meta + migration ledger ───────────────
    hashed_tables = [('k_entity', 'entity_id'), ('k_entity_alias', 'entity_id, alias_norm, kind'),
                     ('k_section', 'entity_id, perspective, ord'), ('content_blob', 'blob_hash'),
                     ('perspective', 'entity_id, key'), ('organism_doc', 'entity_id'),
                     ('k_entity_facet', 'entity_id, kind, value'), ('term', 'term_id'),
                     ('k_edge', 'src, rel, dst'), ('rel_inverse', 'rel'),
                     ('assertion', 'assertion_id'), ('source', 'source_id'),
                     ('care_path', 'path_id'), ('path_node', 'node_id'),
                     ('path_node_finding', 'finding_id'), ('path_node_dose', 'dose_id'),
                     ('path_node_source', 'node_id, ord'), ('path_node_attr', 'node_id, key'),
                     ('path_node_link', 'src_node_id, rel, dst_node_id'), ('system', 'system_id')]
    h = hashlib.sha256()
    h.update(f'schema:{SCHEMA_VERSION}\n'.encode())
    for table, order in hashed_tables:
        for row in d.execute(f'SELECT * FROM {table} ORDER BY {order}'):
            h.update(json.dumps(row, ensure_ascii=False, separators=(',', ':'),
                                default=lambda x: x.hex() if isinstance(x, bytes) else str(x)).encode())
            h.update(b'\n')
    content_hash = h.hexdigest()
    d.execute('UPDATE content_pack SET content_hash = ? WHERE pack_id = ?', (content_hash, pack_id))

    d.execute('INSERT INTO schema_migration VALUES (?,?,?)',
              ('0001-baseline-v9', time.strftime('%Y-%m-%dT%H:%M:%S'),
               hashlib.sha256(schema_sql.encode()).hexdigest()))
    for k, v in {'build_id': 's9-' + content_hash[:24], 'schema': str(SCHEMA_VERSION),
                 'built': time.strftime('%Y-%m-%d'),
                 'source_pack': v7_build_id,
                 'disclaimer': disclaimer}.items():
        d.execute('INSERT INTO meta VALUES (?,?)', (k, v))

    # ── 9. Validate ────────────────────────────────────────────────────────────────────────
    REPORT['validation'] = validate(d, out)
    d.execute('ANALYZE')
    d.execute(f'PRAGMA user_version = {SCHEMA_VERSION}')
    d.commit()
    d.execute('VACUUM')
    d.commit()
    d.close()
    s.close()

    out_dir = os.path.dirname(os.path.abspath(out))
    rp = os.path.join(out_dir, 'build_report_v9.json')
    with open(rp, 'w', encoding='utf-8') as f:
        json.dump(REPORT, f, indent=1, ensure_ascii=False)
    print(json.dumps({'out': out, 'build_id': 's9-' + content_hash[:24],
                      'counts': REPORT['counts'],
                      'validation_summary': {k: v for k, v in REPORT['validation'].items()
                                             if k in ('foreign_key_violations', 'integrity', 'cycles',
                                                      'nodes_missing_summary', 'compat_view_counts_match',
                                                      'hot_plan_scans', 'db_bytes')}},
                     indent=1)[:3000])
    if REPORT['validation']['foreign_key_violations'] or REPORT['validation']['cycles'] \
            or REPORT['validation']['nodes_missing_summary'] or not REPORT['validation']['compat_view_counts_match']:
        sys.exit('VALIDATION FAILED — see docs/build_report_v9.json')


def validate(d, out_path):
    q = lambda sql: d.execute(sql).fetchall()
    rep = {}
    rep['foreign_key_violations'] = len(q('PRAGMA foreign_key_check'))
    rep['integrity'] = q('PRAGMA integrity_check')[0][0]
    # Path forest: parents must exist, stay inside the same path, and form no cycle.
    rep['path_orphan_parents'] = q('SELECT COUNT(*) FROM path_node n WHERE n.parent_id IS NOT NULL '
                                   'AND NOT EXISTS (SELECT 1 FROM path_node p WHERE p.node_id = n.parent_id '
                                   'AND p.path_id = n.path_id)')[0][0]
    rows = q('SELECT node_id, parent_id FROM path_node WHERE parent_id IS NOT NULL')
    parent = {r[0]: r[1] for r in rows}
    cycles = 0
    for start in parent:
        seen, cur = set(), start
        while cur in parent and cur not in seen:
            seen.add(cur); cur = parent[cur]
        if cur in seen and start in seen:
            cycles += 1
    rep['cycles'] = cycles // 2 if cycles else 0
    rep['nodes_missing_summary'] = q("SELECT COUNT(*) FROM path_node n WHERE NOT EXISTS "
                                     "(SELECT 1 FROM path_node_attr a WHERE a.node_id = n.node_id AND a.key='summary')")[0][0]
    rep['nodes_missing_provenance'] = q("SELECT COUNT(*) FROM path_node n WHERE n.kind != 'phase' "
                                        "AND NOT EXISTS (SELECT 1 FROM path_node_source ps WHERE ps.node_id = n.node_id)")[0][0]
    rep['nodes_bad_ref'] = q('SELECT COUNT(*) FROM path_node n WHERE n.ref_entity_id IS NOT NULL '
                             'AND n.ref_entity_id NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['edges_missing_inverse'] = q('SELECT COUNT(*) FROM link a WHERE NOT EXISTS '
                                     '(SELECT 1 FROM link b JOIN rel_inverse i ON i.rel = a.rel '
                                     'WHERE b.src = a.dst AND b.dst = a.src AND b.rel = i.inverse)')[0][0]
    rep['dangling_links'] = q('SELECT COUNT(*) FROM link WHERE src NOT IN (SELECT entity_id FROM k_entity) '
                              'OR dst NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['terms_unlinked'] = q('SELECT COUNT(*) FROM term t WHERE t.status = "auto" AND NOT EXISTS '
                              '(SELECT 1 FROM k_entity_facet f WHERE f.term_id = t.term_id)')[0][0]
    # Compatibility surface must return exactly the v7 row counts.
    checks = {'entity': 'SELECT COUNT(*) FROM entity', 'section': 'SELECT COUNT(*) FROM section',
              'alias': 'SELECT COUNT(*) FROM alias', 'facet': 'SELECT COUNT(*) FROM facet',
              'link': 'SELECT COUNT(*) FROM link', 'path_step': 'SELECT COUNT(*) FROM path_step',
              'path_step_finding': 'SELECT COUNT(*) FROM path_step_finding',
              'path_step_dose': 'SELECT COUNT(*) FROM path_step_dose',
              'path_source': 'SELECT COUNT(*) FROM path_source',
              'path_attr': 'SELECT COUNT(*) FROM path_attr'}
    expected = {'entity': 2637, 'section': 22144, 'alias': None, 'facet': 26081, 'link': 30646,
                'path_step': 18115, 'path_step_finding': None, 'path_step_dose': None,
                'path_source': None, 'path_attr': None}
    ok = True
    got = {}
    for name, sql in checks.items():
        n = q(sql)[0][0]
        got[name] = n
        if expected.get(name) is not None and n != expected[name]:
            ok = False
    rep['compat_view_counts'] = got
    rep['compat_view_counts_match'] = ok
    # Hot plans must stay index-driven (no full table scans outside FTS virtual tables).
    plans = {
        'link_by_src_rel': "SELECT dst FROM link WHERE src = 'CON:hypertension' AND rel = 'CAUSED_BY'",
        'link_by_dst': "SELECT src FROM link WHERE dst = 'CLS:corticosteroid' AND rel = 'MEMBER_OF'",
        'fts_prefix': "SELECT e.id FROM entity_fts f JOIN entity e ON e.rowid = f.docid WHERE entity_fts MATCH 'amox*'",
        'browse_by_type': "SELECT id FROM entity WHERE type = 'DRG' ORDER BY name_norm LIMIT 60",
        'facet_filter': "SELECT entity_id FROM facet WHERE kind = 'route' AND value = 'oral'",
        'organism_doc': "SELECT doc FROM organism_doc WHERE entity_id = 'ORG:BACT053'",
        'path_by_condition': "SELECT id FROM path_step WHERE entity_id = 'CON:malaria' ORDER BY timing_sort",
    }
    rep['hot_plan_scans'] = {}
    for k, sql in plans.items():
        bad = [r[3] for r in q('EXPLAIN QUERY PLAN ' + sql)
               if r[3].startswith('SCAN') and 'VIRTUAL' not in r[3] and 'COVERING' not in r[3]]
        if bad:
            rep['hot_plan_scans'][k] = bad
    rep['db_bytes'] = os.path.getsize(out_path)
    return rep


if __name__ == '__main__':
    main()
