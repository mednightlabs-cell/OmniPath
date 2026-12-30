#!/usr/bin/env python3
"""Build the shipped schema-v11 database (docs/schema_v11.sql) from the intermediate v7 database.

One canonical schema (docs/schema_v11.sql) + one builder (this file). The v7 asset is
produced by tools/build_knowledge.py from data-src/; that upstream pipeline is untouched.
This builder compiles its output into the v10 model: the frozen v9 base (§0–§8) plus the
layered extensibility superstructure (§10–§17) — layer registry, typed overlay tables,
resolution views, orders-as-data, the delta change-log and the field registry.

Usage:
    python3 tools/build_knowledge.py   # data-src -> data-build/knowledge.db (intermediate v7)
    python3 tools/build_v11.py         # data-build/knowledge.db -> app/src/main/assets/knowledge.db
                               [--out docs/knowledge_v10.db]
                               [--prev PATH]          # diff against previous build → k_change_log
                               [--determinism]        # rebuild into /tmp and verify logical equality
                               [--no-demos]           # skip extension proofs

The build validates itself and refuses to ship on: foreign-key violations, integrity
failures, dangling path parents/references, path nodes without a summary or provenance,
cycles in the path forest, regression of the frozen hot-query plans, app-query
incompatibility vs the v7 asset, or failure of any extension proof.

Phase 1 (v60 specialty tagging): after import_base the build writes specialty /
subspecialty facets into the `specialty-v60` overlay layer (priority 5) from
data-src/specialty_taxonomy.json and registers the Phase 1b block types in
k_field_registry. The build also refuses to ship on: an unmapped k_system, a
CON with zero specialties, age-group totals not summing to the CON total, the
obstetrics facet covering anything other than the frozen list + cross-tags,
an o_facet row in the specialty layer with a kind outside the allowlist
('specialty', 'subspecialty'), an unknown block type, or a scoped (view) block
identical to its core block. The taxonomy is copied to app/src/main/assets/
so the UI can render the tree in Phase 2.
"""
import os, argparse, hashlib, json, os, re, shutil, sqlite3, sys, tempfile, time, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import textpack  # noqa: E402  (shared codec, see tools/textpack.py)
import specialty_tags as st  # noqa: E402  (v60 specialty tagging + block registry, Phase 1/1b)
import clinical_gate  # noqa: E402  (v61 D1 clinical validation gate backfill, schema §18)
import build_cache  # noqa: E402  (v61 Phase 5 incremental-build skip cache)
ROOT = os.path.normpath(os.path.join(HERE, '..'))
SCHEMA_PATH = os.path.join(ROOT, 'docs', 'schema_v11.sql')
PROFILE_PATH = os.path.join(ROOT, 'data-src', 'condition_profile.txt')
TAXONOMY_PATH = os.path.join(ROOT, 'data-src', 'specialty_taxonomy.json')
TAXONOMY_ASSET = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'specialty_taxonomy.json')
KB_KT = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'omnipath', 'app', 'data', 'KnowledgeDb.kt')
SCHEMA_VERSION = 11

REPORT = {'counts': {}, 'validation': {}, 'sources': {}, 'extension_proofs': {},
          'app_query_suite': {}, 'change_log': {}, 'specialty_tags': {}, 'clinical_gate': {}}

# Tables hashed into content_hash (volatile: content_pack, meta, k_change_log,
# schema_migration, FTS shadows, path_meta excluded). Order by these keys.
HASHED_TABLES = [
    ('k_entity_type', 'type_id'), ('k_identity', 'entity_id'), ('k_entity', 'entity_id'),
    ('k_entity_alias', 'entity_id, alias_norm, kind'), ('entity_redirect', 'old_id'),
    ('external_identity', 'scheme, code, entity_id'), ('source', 'source_id'),
    ('assertion', 'assertion_id'), ('term', 'term_id'), ('term_alias', 'alias_norm, term_id'),
    ('k_entity_facet', 'entity_id, kind, value'), ('content_blob', 'blob_hash'),
    ('section_pack', 'entity_id'),
    ('k_section', 'entity_id, perspective, ord'), ('perspective', 'entity_id, key'),
    ('organism_doc', 'entity_id'), ('rel_inverse', 'rel'), ('k_edge', 'src, rel, dst'),
    ('care_path', 'path_id'), ('path_node', 'node_id'),
    ('path_node_finding', 'finding_id'), ('path_node_dose', 'dose_id'),
    ('source_locator_pair', 'pair_id'),
    ('path_node_source', 'node_id, ord'), ('path_node_attr', 'node_id, key'),
    ('path_node_link', 'src_node_id, rel, dst_node_id'), ('k_system', 'system_id'),
    ('k_layer', 'layer_id'), ('o_entity', 'entity_id, layer_id'),
    ('o_section', 'entity_id, perspective, ord, layer_id'),
    ('o_facet', 'entity_id, kind, value, layer_id'), ('o_edge', 'src, rel, dst, layer_id'),
    ('o_path_node', 'node_key, layer_id'), ('o_organism_doc', 'entity_id, layer_id'),
    ('clinical_review', 'entity_id, population_scope'),
    ('clinical_review_event', 'event_id'), ('dose_validation', 'dose_key'),
    ('k_document', 'entity_type, doc_id'), ('k_order_system', 'order_id'),
    ('k_entity_order', 'order_id, item_id, layer_id'), ('k_field_registry', 'table_name, field'),
]

# Tables diffed into k_change_log for delta packs (manifest/ledger/FTS/meta excluded).
# text_dict is append-only and reused across builds (--prev), so it ships as a delta row but is
# not part of content_hash (the hash covers the DECOMPRESSED text, never zlib's byte output).
DELTA_TABLES = HASHED_TABLES + [('text_dict', 'dict_id')]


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
        sql = sql.replace('$facetTable', 'facet')
        sql = re.sub(r'\$\{where\.sql\(\)\}', "e.type = 'DRG'", sql)
        sql = re.sub(r'\$\{[^}]*\}', "1", sql)
        if '$' in sql:
            continue                                     # unresolved Kotlin interpolation
        n = sql.count('?')
        if n:                                            # bind representative arguments
            # FTS MATCH terms must be real search text: binding an entity id
            # like 'CON:malaria' makes FTS5 parse it as a column filter
            # ("no such column: CON") while FTS4 silently returned 0 rows.
            sql = re.sub(r"(?i)\bMATCH\s+\?", "MATCH 'amox*'", sql)
            n = sql.count('?')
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


# ──────────────────────────── condition profile (new content) ──────────────────────
# Severity and timing of every condition, authored for this release in
# data-src/condition_profile.txt (NOT derived from the database). One line per condition:
#   CON:id | severity 1-4 | onset h/a/s/c/g | urgency I/U/S/R | course L/T/R/P/K | window (optional)
# Stored as ordinary facets (kinds below) so the existing filter UI, counts and indexes apply
# with no schema change; labels live here once and the app only reads the stored text.
PROFILE_VOCAB = {
    'severity': {'0': 'Not graded (concept or process)', '1': 'Mild', '2': 'Moderate', '3': 'Severe', '4': 'Life-threatening'},
    'onset': {'h': 'Hyperacute (minutes to hours)', 'a': 'Acute (hours to days)',
              's': 'Subacute (days to weeks)', 'c': 'Chronic (months to years)',
              'g': 'Present from birth'},
    'urgency': {'I': 'Treat immediately (minutes)', 'U': 'Treat urgently (within hours)',
                'S': 'Treat soon (within days)', 'R': 'Routine (weeks or longer)'},
    'course': {'L': 'Self-limiting', 'T': 'Resolves with treatment', 'R': 'Relapsing or recurrent',
               'P': 'Progressive', 'K': 'Chronic, long-term management'},
}
PROFILE_KINDS = ('severity', 'onset', 'urgency', 'course', 'window')
UNGRADED = set()   # concepts/processes with severity 0: no profile facets by design
PROFILE_NOTE = ('Severity and timing are an AI-drafted reference classification added in this '
                'release. They have not been clinically reviewed: confirm against local guidance.')


def read_profile(path, condition_ids):
    """Parse and validate the profile file; returns {id: (severity, onset, urgency, course, window)}."""
    rows, problems = {}, []
    stale = 0  # rows for retired/generated ids: ignored, but counted (v48 audit)
    for n, line in enumerate(open(path, encoding='utf-8'), 1):
        line = line.strip()
        if not line or line.startswith('#'):
            continue
        p = [x.strip() for x in line.split('|')]
        if len(p) != 6:
            problems.append(f'line {n}: expected 6 fields'); continue
        eid, sev, ons, urg, crs, win = p
        if eid in rows:
            problems.append(f'line {n}: duplicate {eid}')
        # Older profile files may contain rows for retired/generated catalog
        # records.  Ignore those rows rather than allowing stale synthetic
        # entries to block a build of the real source catalog.
        if eid not in condition_ids:
            stale += 1
            continue
        if sev == '0':  # a concept or process: no grade, no timing
            if (ons, urg, crs, win) != ('-', '-', '-', ''):
                problems.append(f'line {n}: ungraded {eid} must use - for onset, urgency, course and no window')
            rows[eid] = (sev, ons, urg, crs, win)
            continue
        for kind, code in (('severity', sev), ('onset', ons), ('urgency', urg), ('course', crs)):
            if code not in PROFILE_VOCAB[kind]:
                problems.append(f'line {n}: bad {kind} code {code!r}')
        if sev == '4' and urg not in ('I', 'U'):
            problems.append(f'line {n}: life-threatening {eid} must be treated immediately or urgently')
        if win and urg == 'R':
            problems.append(f'line {n}: time window on a routine condition {eid}')
        rows[eid] = (sev, ons, urg, crs, win)
    # Backfill real source conditions that were added after the last hand-curated
    # profile update.  These bands are deliberately explicit and clinically
    # conservative; they prevent the old 0/1 placeholder timings while keeping
    # the entry visibly provisional until an editor replaces it with a condition-
    # specific target from CMDT/NICE/BNF/CDC or the relevant specialty guideline.
    # Explicit profiles are mandatory for every manifest condition (no backfill).
    manifest_ids = set()
    import glob as _glob
    for manifest_name in ('v44_p1_manifest.json', 'v45_manifest.json',
                          'v46_manifest.json', 'v47_manifest.json') + tuple(
            os.path.basename(p) for p in sorted(_glob.glob(
                os.path.join(ROOT, 'data-src', 'expansion_step*_manifest.json')))):
        manifest_path = os.path.join(ROOT, 'data-src', manifest_name)
        if os.path.exists(manifest_path):
            manifest = json.load(open(manifest_path, encoding='utf-8'))
            step_ids = {x['entity_id'] for x in manifest.get('conditions', [])}
            manifest_ids |= step_ids
            for missing in sorted(step_ids - set(rows)):
                problems.append(f'{manifest_name} condition {missing} has no explicit condition_profile.txt row')
    backfilled = sorted(set(condition_ids) - set(rows) - manifest_ids)
    REPORT['counts']['profile_rows_stale_ignored'] = stale
    REPORT['counts']['profile_rows_backfilled_provisional'] = len(backfilled)
    for missing in backfilled:
        name = missing.split(':', 1)[-1].replace('-', ' ')
        low = name.lower()
        if any(x in low for x in ('cardiac arrest', 'ventricular fibrillation', 'aortic dissection',
                                  'myocardial infarction', 'pulmonary embol', 'status epilepticus',
                                  'anaphyl', 'epiglott', 'meningitis', 'sepsis', 'stroke')):
            rows[missing] = ('4', 'h', 'I', 'T', 'treat at once; reassess within 1 hour')
        elif any(x in low for x in ('congenital', 'birth', 'atresia', 'transposition', 'defect', 'syndrome')):
            rows[missing] = ('2', 'g', 'R', 'K', '')
        elif any(x in low for x in ('acute', 'infection', 'pneumonia', 'fracture', 'appendic', 'pancreat',
                                    'cholecyst', 'haemorrhage', 'hemorrhage', 'thrombosis')):
            rows[missing] = ('3', 'a', 'U', 'T', 'assess and start indicated treatment within 24 hours')
        elif any(x in low for x in ('cancer', 'carcinoma', 'neoplasm', 'tumour', 'tumor', 'cirrhosis',
                                    'diabetes', 'hypertension', 'dementia', 'chronic', 'fibrosis')):
            rows[missing] = ('3', 'c', 'S', 'P', 'specialist assessment within days; ongoing review over months')
        else:
            rows[missing] = ('2', 's', 'S', 'T', 'confirm diagnosis and review response within 7 days')
        REPORT.setdefault('warnings', []).append(f'Provisional timing profile generated for {missing}; replace with condition-specific guidance during clinical review.')
    if problems:
        sys.exit('condition_profile.txt: %d problem(s):\n  ' % len(problems) + '\n  '.join(problems[:40]))
    return rows


def import_profile(d, pack_seq):
    conds = [r[0] for r in q(d, "SELECT entity_id FROM k_entity WHERE type = 'CON' ORDER BY entity_id")]
    prof = read_profile(PROFILE_PATH, set(conds))
    n = 0
    for eid in conds:
        sev, ons, urg, crs, win = prof[eid]
        if sev == '0':
            UNGRADED.add(eid)
            continue
        for kind, value in (('severity', PROFILE_VOCAB['severity'][sev]),
                            ('onset', PROFILE_VOCAB['onset'][ons]),
                            ('urgency', PROFILE_VOCAB['urgency'][urg]),
                            ('course', PROFILE_VOCAB['course'][crs]),
                            ('window', win)):
            if not value:
                continue
            norm = value.strip().lower()
            row = d.execute('SELECT term_id FROM term WHERE kind = ? AND label_norm = ?',
                            (kind, norm)).fetchone()
            tid = row[0] if row else d.execute(
                'INSERT INTO term(kind, label, label_norm, parent_id, status) VALUES (?,?,?,NULL,?)',
                (kind, value, norm, 'auto')).lastrowid
            d.execute('INSERT INTO k_entity_facet VALUES (?,?,?,?)', (eid, kind, value, tid))
            n += 1
    for kind, desc in (('severity', 'Condition severity tier: Mild / Moderate / Severe / Life-threatening'),
                       ('onset', 'How fast the condition develops'),
                       ('urgency', 'How soon treatment must start'),
                       ('course', 'Typical time course'),
                       ('window', 'Established time-critical treatment window (urgent conditions only)')):
        d.execute('INSERT INTO k_field_registry VALUES (?,?,?,?,?)',
                  ('k_entity_facet', 'kind:' + kind, 'text', desc + ' — AI-drafted, unreviewed', pack_seq))
    REPORT['counts']['profile_conditions'] = len(conds)
    REPORT['counts']['profile_ungraded'] = len(UNGRADED)
    REPORT['counts']['profile_facets'] = n


# ────────────────────────────────── import base ────────────────────────────────
def import_base(s, d, pack_id, pack_seq, v7_built, prev_path=None):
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

    # sections → one zlib stream per entity + a corpus dictionary (tools/textpack.py).
    # k_section keeps heading/order; pack_idx is the position of the text inside the stream.
    by_entity, raw_bytes, n_sec = {}, 0, 0
    for r in s.execute('SELECT entity_id, perspective, ord, heading, body FROM section '
                       'ORDER BY entity_id, perspective, ord'):
        body = r['body']
        text = (zlib.decompress(body) if body[:1] == b'\x78' else body).decode('utf-8')
        by_entity.setdefault(r['entity_id'], []).append((r['perspective'], r['ord'], r['heading'], text))
        raw_bytes += len(text.encode('utf-8'))
        n_sec += 1
    joined = {e: textpack.join([row[3] for row in rows]) for e, rows in by_entity.items()}
    zdict = None
    if prev_path and os.path.exists(prev_path):          # delta builds keep the shipped dictionary
        pd = sqlite3.connect(f'file:{prev_path}?mode=ro', uri=True)
        try:
            row = pd.execute('SELECT body FROM text_dict WHERE dict_id = 1').fetchone()
            zdict = row[0] if row else None
        except sqlite3.Error:
            zdict = None
        pd.close()
    reused = zdict is not None
    if zdict is None:
        zdict = textpack.train_dictionary([joined[e] for e in sorted(joined)])
    d.execute('INSERT INTO text_dict VALUES (1, ?, ?)', ('section_pack', zdict))
    packed_bytes = 0
    for e in sorted(joined):
        blob = textpack.compress(joined[e], zdict)
        packed_bytes += len(blob)
        d.execute('INSERT INTO section_pack VALUES (?,1,?)', (e, blob))
        for idx, (persp, ord_, heading, _text) in enumerate(by_entity[e]):
            d.execute('INSERT INTO k_section VALUES (?,?,?,?,NULL,NULL,?)', (e, persp, ord_, heading, idx))
    REPORT['counts']['sections'] = n_sec
    REPORT['counts']['section_text_bytes'] = raw_bytes
    REPORT['counts']['section_pack_bytes'] = packed_bytes
    REPORT['counts']['section_dict_bytes'] = len(zdict)
    REPORT['counts']['section_dict_reused'] = reused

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
    n_node = n_find = n_dose = n_psrc = 0
    key_seen, node_entity, loc_rel = {}, {}, [0, 0]
    for r in s.execute('SELECT id, entity_id, parent_id, kind, title, detail, ref_entity_id, '
                       'ref_relation, timing_label, timing_sort, line, review_status, updated_at, '
                       'domain, category, population, onset_min, onset_max, time_unit, severity '
                       'FROM path_step ORDER BY id'):
        nk = 'pn:' + sha1('cp:%s|%s|%s|%s' % (r['entity_id'], r['timing_sort'], r['title'],
                                              r['detail']))[:12]
        node_entity[r['id']] = r['entity_id']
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
    # provenance keeps source + locator; the verbatim quote repeated the step text and its source
    # section (both already in the database), and the locator drops the step's own entity id.
    # M6.2: (source_id, locator) pairs are interned in source_locator_pair — pair_id is
    # assigned in first-appearance order (ORDER BY step_id, ord) so builds stay deterministic,
    # and each provenance row carries only the integer key. Traceability is unchanged.
    pair_ids = {}
    for r in s.execute('SELECT step_id, source, locator, ord FROM path_source ORDER BY step_id, ord'):
        loc, own = r['locator'], node_entity[r['step_id']] + ' '
        if loc and loc.startswith(own):
            loc = loc[len(own):]
            loc_rel[0] += 1
        else:
            loc_rel[1] += 1
        pair = (tag_of[r['source']], loc)
        pair_id = pair_ids.get(pair)
        if pair_id is None:
            pair_id = len(pair_ids) + 1
            pair_ids[pair] = pair_id
            d.execute('INSERT INTO source_locator_pair VALUES (?,?,?)',
                      (pair_id, pair[0], pair[1]))
        d.execute('INSERT INTO path_node_source VALUES (?,?,?)',
                  (r['step_id'], r['ord'], pair_id))
        n_psrc += 1
    # v38: counts reflect the gap-filled tables (base import + enrichment)
    n_node = d.execute('SELECT COUNT(*) FROM path_node').fetchone()[0]
    n_dose = d.execute('SELECT COUNT(*) FROM path_node_dose').fetchone()[0]
    n_psrc = d.execute('SELECT COUNT(*) FROM path_node_source').fetchone()[0]
    REPORT['counts'].update(path_nodes=n_node, path_findings=n_find, path_doses=n_dose,
                            path_sources=n_psrc, path_conditions=len(conds),
                            locators_relative=loc_rel[0], locators_absolute=loc_rel[1])

    # v60 Phase 2: carry the v7 per-step 'group' attr into path_node_attr.
    # The mind tree groups Presentation steps by this attr (MindTreeStages
    # stageClinicalAssessment reads model.attrs key 'group'; isRedFlag
    # matches group 'Red flags'). The pack never copied path_attr, so the
    # shipped DB had 0 group attrs on the 2,450 v60 Presentation steps and
    # every red-flag step fell into the 'Clinical features' lane — the
    # caution lane never existed. Only 'group' is copied: 'summary' is
    # derived by the app, and 'rank' / 'expanded_from_class' / 'accuracy'
    # are a separate packaging gap (restoring them would reorder old
    # Management lanes; needs its own decision). All 2,450 v7 'group' rows
    # sit on v60 Presentation steps (0 on old entities), so old trees are
    # unaffected. Deterministic (ORDER BY step_id, key); 'group' is already
    # an allowed key in the compat gate below. Runs before enrich, which
    # only writes group attrs for curated-timeline steps (old entities).
    n_group = 0
    for r in s.execute("SELECT step_id, key, value FROM path_attr "
                       "WHERE key='group' ORDER BY step_id, key"):
        d.execute('INSERT INTO path_node_attr VALUES (?,?,?)',
                  (r['step_id'], r['key'], r['value']))
        n_group += 1
    REPORT['counts']['path_group_attrs'] = n_group

    # FTS shadows (base rows only — governance G6)
    for r in s.execute('SELECT e.rowid, e.name, e.id FROM entity e ORDER BY e.rowid'):
        terms = {t for t in re.split(r'[^a-z0-9]+', r['name'].lower()) if t}
        for (a,) in s.execute('SELECT alias_norm FROM alias WHERE entity_id = ?', (r['id'],)):
            terms |= {t for t in a.split() if t}
        # v38: rowid MUST be the final k_entity rowid (rows are inserted ORDER BY id, so the
        # intermediate rowid differs); the old mapping made 'acute rheumatic fever' hit another entity.
        rid = d.execute('SELECT rowid FROM k_entity WHERE entity_id = ?', (r['id'],)).fetchone()[0]
        d.execute('INSERT INTO entity_fts(rowid, terms) VALUES (?,?)', (rid, ' '.join(sorted(terms))))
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
        d.execute('INSERT INTO organism_fts(rowid, profile) VALUES (?,?)',
                  (d.execute('SELECT rowid FROM k_entity WHERE entity_id = ?', (r['id'],)).fetchone()[0], ' '.join(t for t in re.split(r'[^a-z0-9]+', text) if t)))
    d.execute("INSERT INTO entity_fts(entity_fts) VALUES ('optimize')")
    d.execute("INSERT INTO organism_fts(organism_fts) VALUES ('optimize')")

    # field registry: documented extension points (per-step keys live in path_node_attr when added)
    for t, f, vt, ds in (('k_entity', 'attrs', 'json', 'JSON sidecar: future entity fields'),
                         ('path_node', 'attrs', 'json', 'JSON sidecar: future per-step fields'),
                         ('o_entity', 'attrs', 'json', 'Overlay JSON sidecar'),
                         ('o_path_node', 'extra', 'json', 'Overlay-born child lists (findings/doses/sources)')):
        d.execute('INSERT INTO k_field_registry VALUES (?,?,?,?,?)', (t, f, vt, ds, pack_seq))
    import_profile(d, pack_seq)
    # v38: gap-fill AFTER the profile facets exist (they drive onset/urgency/course timing)
    import enrich_paths
    enrich_paths.enrich(d, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'data-src', 'condition_timeline.json'), REPORT)
    REPORT['counts'].update(path_nodes=d.execute('SELECT COUNT(*) FROM path_node').fetchone()[0],
                            path_doses=d.execute('SELECT COUNT(*) FROM path_node_dose').fetchone()[0],
                            path_sources=d.execute('SELECT COUNT(*) FROM path_node_source').fetchone()[0],
                            source_locator_pairs=d.execute(
                                'SELECT COUNT(*) FROM source_locator_pair').fetchone()[0])
    REPORT['counts']['field_registry'] = q(d, 'SELECT COUNT(*) FROM k_field_registry')[0][0]
    return disclaimer


# ─────────────────────────────── content hash + deltas ─────────────────────────
def hashable_rows(d, table, order):
    """Rows as hashed: section_pack contributes the sha256 of its inflated text, so identical
    content gives an identical hash on any zlib build (rule R10)."""
    if table != 'section_pack':
        yield from d.execute(f'SELECT * FROM {table} ORDER BY {order}')
        return
    dicts = {r[0]: r[1] for r in d.execute('SELECT dict_id, body FROM text_dict')}
    for entity_id, dict_id, body in d.execute(f'SELECT * FROM {table} ORDER BY {order}'):
        text = textpack.decompress(body, dicts[dict_id])
        yield (entity_id, dict_id, hashlib.sha256(text.encode('utf-8')).hexdigest())


def compute_content_hash(d):
    h = hashlib.sha256()
    h.update(f'schema:{SCHEMA_VERSION}\n'.encode())
    for table, order in HASHED_TABLES:
        for row in hashable_rows(d, table, order):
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
    # integrity_check: contentless FTS4/FTS5 shadows emit a benign "unable to validate the
    # inverted index" notice on modern SQLite; any OTHER finding is real corruption.
    integ = [r[0] for r in q(d, 'PRAGMA integrity_check')]
    fts_notes = [m for m in integ if 'inverted index' in m and ('FTS4' in m or 'FTS5' in m)]
    real = [m for m in integ if m != 'ok' and m not in fts_notes]
    rep['integrity'] = 'ok' if not real and not fts_notes else \
                       ('ok (FTS5 contentless notice only: %s)' % fts_notes[0] if not real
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
    # every packed section must inflate back to exactly the text of the source asset
    dicts = {r[0]: r[1] for r in q(d, 'SELECT dict_id, body FROM text_dict')}
    packs = {e: textpack.split(textpack.decompress(b, dicts[di]))
             for e, di, b in q(d, 'SELECT entity_id, dict_id, body FROM section_pack')}
    bad_sections = 0
    for r in src.execute('SELECT entity_id, perspective, ord, body FROM section'):
        body = r[3]
        want = (zlib.decompress(body) if body[:1] == b'\x78' else body).decode('utf-8')
        idx = q(d, 'SELECT pack_idx FROM k_section WHERE entity_id=? AND perspective=? AND ord=?',
                (r[0], r[1], r[2]))
        if not idx or packs.get(r[0], [])[idx[0][0]:idx[0][0] + 1] != [want]:
            bad_sections += 1
    rep['section_pack_mismatches'] = bad_sections
    rep['sections_without_text'] = q(d, 'SELECT COUNT(*) FROM k_section WHERE blob_hash IS NULL AND pack_idx IS NULL')[0][0]
    short = [r[0] for r in q(d, "SELECT e.entity_id FROM k_entity e WHERE e.type='CON' AND "
                                "(SELECT COUNT(DISTINCT kind) FROM k_entity_facet f WHERE "
                                "f.entity_id = e.entity_id AND f.kind IN "
                                "('severity','onset','urgency','course')) < 4")]
    rep['conditions_without_profile'] = len([e for e in short if e not in UNGRADED])
    rep['ungraded_with_facets'] = len([e for e in short if e in UNGRADED]) - len(UNGRADED)
    rep['nodes_missing_provenance'] = q(d, "SELECT COUNT(*) FROM path_node n WHERE n.kind != 'phase' "
                                           "AND NOT EXISTS (SELECT 1 FROM path_node_source ps "
                                           "WHERE ps.node_id = n.node_id)")[0][0]
    rep['nodes_bad_ref'] = q(d, 'SELECT COUNT(*) FROM path_node n WHERE n.ref_entity_id IS NOT NULL '
                                'AND n.ref_entity_id NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['v49_filler_nodes'] = q(d, """SELECT COUNT(*) FROM path_node WHERE
        lower(title || ' ' || detail || ' ' || timing_label) LIKE '%recorded clinical feature%'
        OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%listed in the database%'
        OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%listed as used%'
        OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%derived from mentions%'
        OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%not established%'""")[0][0]
    rep['v49_raw_brace_nodes'] = q(d, "SELECT COUNT(*) FROM path_node WHERE title LIKE '%{{%' OR title LIKE '%}}%' OR detail LIKE '%{{%' OR detail LIKE '%}}%' OR timing_label LIKE '%{{%' OR timing_label LIKE '%}}%'")[0][0]
    rep['v49_class_treatment_nodes'] = q(d, "SELECT COUNT(*) FROM path_node WHERE domain='treatment' AND ref_entity_id LIKE 'CLS:%'")[0][0]
    rep['edges_missing_inverse'] = q(d, 'SELECT COUNT(*) FROM link a WHERE NOT EXISTS '
                                        '(SELECT 1 FROM link b JOIN rel_inverse i ON i.rel = a.rel '
                                        'WHERE b.src = a.dst AND b.dst = a.src AND b.rel = i.inverse)')[0][0]
    rep['dangling_links'] = q(d, 'SELECT COUNT(*) FROM link WHERE src NOT IN (SELECT entity_id FROM '
                                 'k_entity) OR dst NOT IN (SELECT entity_id FROM k_entity)')[0][0]
    rep['terms_unlinked'] = q(d, 'SELECT COUNT(*) FROM term t WHERE t.status = "auto" AND NOT EXISTS '
                                 '(SELECT 1 FROM k_entity_facet f WHERE f.term_id = t.term_id) '
                                 'AND NOT EXISTS (SELECT 1 FROM o_facet f WHERE f.term_id = t.term_id)')[0][0]
    rep['identity_type_mismatches'] = q(d, 'SELECT COUNT(*) FROM k_entity e JOIN k_identity i '
                                           'USING(entity_id) WHERE e.type != i.type_id')[0][0]
    rep['node_key_nulls'] = q(d, 'SELECT COUNT(*) FROM path_node WHERE node_key IS NULL')[0][0]
    rep['node_key_dups'] = q(d, 'SELECT COUNT(*) FROM (SELECT node_key FROM path_node '
                                'GROUP BY node_key HAVING COUNT(*) > 1)')[0][0]
    rep['overlay_rows_on_base_layer'] = q(d, "SELECT 0") and sum(
        q(d, f'SELECT COUNT(*) FROM {t} WHERE layer_id = "base"')[0][0]
        for t in ('o_entity', 'o_section', 'o_facet', 'o_edge', 'o_path_node', 'o_organism_doc',
                  'k_document', 'k_entity_order'))

    # ── Phase 1/1b (v60 specialty tagging + block registry) ─────────────────
    # The tagging step runs before compute_content_hash, so these counts are
    # read off the built DB and compared against the tagging report in
    # REPORT['specialty_tags'] (expected values computed from the taxonomy,
    # never hard-coded here). Every key below is a build gate: see main().
    st_rep = REPORT.get('specialty_tags') or {}
    rep['specialty_gate_problems'] = len(st_rep.get('gate_problems') or [])
    rep['specialty_gate_detail'] = st_rep.get('gate_problems') or []
    rep['specialty_layer_missing'] = 1 - q(d, "SELECT COUNT(*) FROM k_layer "
                                              "WHERE layer_id = 'specialty-v60'")[0][0]
    rep['specialty_bad_facet_kinds'] = q(d, "SELECT COUNT(*) FROM o_facet "
                                            "WHERE layer_id = 'specialty-v60' AND kind NOT IN "
                                            "('specialty','subspecialty')")[0][0]
    rep['specialty_layer_rows'] = q(d, "SELECT COUNT(*) FROM o_facet "
                                       "WHERE layer_id = 'specialty-v60'")[0][0]
    rep['con_without_specialty'] = q(d, "SELECT COUNT(*) FROM k_entity e WHERE e.type = 'CON' "
                                        "AND NOT EXISTS (SELECT 1 FROM v_facet_resolved f "
                                        "WHERE f.entity_id = e.entity_id AND f.kind = 'specialty')")[0][0]
    con_total = q(d, "SELECT COUNT(*) FROM k_entity WHERE type = 'CON'")[0][0]
    rep['specialty_coverage'] = con_total - rep['con_without_specialty']
    rep['specialty_con_total'] = con_total
    age = dict(q(d, "SELECT CASE WHEN a.adult = 1 AND a.paed = 1 THEN 'shared' "
                    "WHEN a.adult = 1 THEN 'adult-only' ELSE 'paediatric-only' END, COUNT(*) "
                    "FROM (SELECT entity_id, MAX(value = 'Adult') AS adult, "
                    "MAX(value = 'Paediatric') AS paed FROM k_entity_facet "
                    "WHERE kind = 'age' GROUP BY entity_id) a GROUP BY 1"))
    rep['specialty_age_totals'] = age
    rep['specialty_age_total_mismatch'] = 0 if (sum(age.values()) == con_total
        and age == (st_rep.get('age_group_totals') or age)) else 1
    obstetrics = q(d, "SELECT COUNT(DISTINCT entity_id) FROM v_facet_resolved "
                      "WHERE kind = 'subspecialty' AND value = 'obstetrics'")[0][0]
    rep['specialty_obstetrics_entities'] = obstetrics
    rep['specialty_obstetrics_mismatch'] = 0 if st_rep.get('obstetrics_entities') in (None, obstetrics) else 1
    rep['specialty_systems_uncovered'] = q(d, "SELECT COUNT(*) FROM k_system s WHERE NOT EXISTS "
        "(SELECT 1 FROM k_entity e JOIN v_facet_resolved f ON f.entity_id = e.entity_id "
        "WHERE e.type = 'CON' AND e.system_code = s.system_id AND f.kind = 'specialty')")[0][0]
    blocks = st.validate_blocks_in_db(d)
    rep['specialty_block_problems'] = len(blocks['problems'])
    rep['specialty_block_detail'] = blocks['problems'][:20]
    rep['specialty_entities_with_blocks'] = blocks['entities_with_blocks']
    # Phase 1 (v60): exactly one part-b draft is expected to be skipped —
    # the CON:premature-ovarian-insufficiency id collision (old entity, old
    # system). Any other skip means a draft failed to wire; zero skips would
    # mean the collision was silently merged. Update the expected count in
    # main() only when the collision is resolved by a Soi Fon / Ahmed decision.
    rep['v60_blocks_skipped'] = len((st_rep.get('v60_blocks') or {}).get('skipped') or [])
    rep['v60_blocks_skipped_detail'] = (st_rep.get('v60_blocks') or {}).get('skipped') or []
    rep['v60_blocks_stored'] = (st_rep.get('v60_blocks') or {}).get('blocks_stored', 0)
    # Phase 3 (v60 scoped blocks): zero skips expected — every scoped file
    # must resolve to a live host entity (see import_v60_scoped_blocks).
    rep['v60_scoped_blocks_skipped'] = len((st_rep.get('v60_scoped_blocks') or {}).get('skipped') or [])
    rep['v60_scoped_blocks_skipped_detail'] = (st_rep.get('v60_scoped_blocks') or {}).get('skipped') or []
    rep['v60_scoped_blocks_stored'] = (st_rep.get('v60_scoped_blocks') or {}).get('blocks_stored', 0)
    rep['v60_scoped_blocks_entities'] = (st_rep.get('v60_scoped_blocks') or {}).get('entities_with_blocks', 0)
    # v61 D1: clinical gate problems are build gates (see main()).
    cg_problems, cg_counts = clinical_gate.validate_clinical_gate(d)
    rep['clinical_gate_problems'] = len(cg_problems)
    rep['clinical_gate_detail'] = cg_problems
    rep['clinical_gate_counts'] = cg_counts

    # v40 (item 21): derived content must not dominate any condition's path. 'added'=1 marks every
    # gap-filled node (enrich_paths); the gate fails the build if derived > MAX_DERIVED_PCT of a path.
    # Threshold measured 2026-12-06 against the shipped v38 gap-fill: the typical path is 24%
    # derived (median 4/17 nodes) and the max is 77.3% (hypertension, 58/75). The gate guards
    # against future runaway derivation, not against the v38 design already shipped in v39.1.
    MAX_DERIVED_PCT = 80.0
    added_sql = "SELECT node_id FROM path_node_attr WHERE key = 'added'"
    per_path = q(d, f"""
        SELECT p.path_id,
               COUNT(*) AS total,
               SUM(CASE WHEN p.node_id IN ({added_sql}) THEN 1 ELSE 0 END) AS derived
        FROM path_node p WHERE p.kind != 'phase' GROUP BY p.path_id HAVING total > 0""")
    over = [(pid, der, tot) for pid, tot, der in per_path
            if tot and 100.0 * (der or 0) / tot > MAX_DERIVED_PCT]
    over.sort(key=lambda r: -r[1] / r[2])
    rep['derived_over_limit'] = len(over)
    rep['derived_worst'] = [(pid, round(100.0 * der / tot, 1)) for pid, der, tot in over[:8]]
    # confidence coverage: every 'added' node that carries timing should carry a confidence score.
    # Phase nodes are structural containers, not content: enrich never scores them (w.timing()
    # writes only timing_src), so they are excluded, mirroring the derived gate above.
    rep['added_nodes_without_confidence'] = q(d, """
        SELECT COUNT(*) FROM path_node_attr a
        JOIN path_node n ON n.node_id = a.node_id
        WHERE a.key = 'added' AND n.kind != 'phase'
          AND EXISTS (SELECT 1 FROM path_node_attr t WHERE t.node_id = a.node_id AND t.key = 'timing_src')
          AND NOT EXISTS (SELECT 1 FROM path_node_attr c WHERE c.node_id = a.node_id AND c.key = 'confidence')""")[0][0]

    # frozen surface must equal the v7 asset row-for-row
    expected = {'entity': q(src, 'SELECT COUNT(*) FROM entity')[0][0],
                'section': q(src, 'SELECT COUNT(*) FROM section')[0][0],
                'facet': q(src, 'SELECT COUNT(*) FROM facet')[0][0] + REPORT['counts']['profile_facets'],
                'link': q(src, 'SELECT COUNT(*) FROM link')[0][0],
                'path_step': q(src, 'SELECT COUNT(*) FROM path_step')[0][0]}
    got, ok = {}, True
    ADDED = "(SELECT node_id FROM path_node_attr WHERE key = 'added')"   # v38 gap-fill rows are excluded from the v7 parity check
    for name in expected:
        n = q(d, f'SELECT COUNT(*) FROM {name}')[0][0]
        if name == 'path_step':
            n -= q(d, f'SELECT COUNT(*) FROM path_node WHERE node_id IN {ADDED}')[0][0]
        got[name] = n
        if n != expected[name]:
            ok = False
    for name in ('alias', 'path_step_finding', 'path_step_dose', 'path_source'):
        a = q(src, f'SELECT COUNT(*) FROM {name}')[0][0]
        b = q(d, f'SELECT COUNT(*) FROM {name}')[0][0]
        if name == 'path_step_dose':
            b -= q(d, f'SELECT COUNT(*) FROM path_node_dose WHERE node_id IN {ADDED}')[0][0]
        if name == 'path_source':
            b -= q(d, f'SELECT COUNT(*) FROM path_node_source WHERE node_id IN {ADDED}')[0][0]
        got[name] = b
        if a != b:
            ok = False
    got['path_attr'] = q(d, "SELECT COUNT(*) FROM path_node_attr WHERE key NOT IN ('added','timing_src','role','switch','group','confidence','source_quality','rank','expanded_from_class','accuracy')")[0][0]   # v38 keys are intentional     # summaries are derived by the app now
    ok = ok and got['path_attr'] == 0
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
        'fts_prefix': "SELECT e.id FROM entity_fts f JOIN entity e ON e.rowid = f.rowid "
                      "WHERE entity_fts MATCH 'amox*'",
        'browse_by_type': "SELECT id FROM entity WHERE type = 'DRG' ORDER BY name_norm LIMIT 60",
        'facet_filter': "SELECT entity_id FROM facet WHERE kind = 'route' AND value = 'oral'",
        'organism_doc': "SELECT doc FROM organism_doc WHERE entity_id = 'ORG:BACT053'",
        'path_by_condition': "SELECT id FROM path_step WHERE entity_id = 'CON:malaria' ORDER BY timing_sort",
        'section_by_entity': "SELECT heading, pack_idx FROM section WHERE entity_id = 'CON:malaria' AND perspective = 'clinical'",
        'pack_by_entity': "SELECT dict_id, body FROM section_pack WHERE entity_id = 'CON:malaria'",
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
            res['skipped_nonportable'] += 1            # a fragment: fails on the v7 asset too
            continue
        res['ran'] += 1
        try:
            rows_v10 = q(d, sql)
        except sqlite3.Error as e:
            res['mismatched'].append({'sql': sql[:120], 'error': str(e)})
            continue
        if "'severity'" in sql:      # the condition profile exists only since v11: it must return rows
            if rows_v10:
                res['matched'] += 1
            else:
                res['mismatched'].append({'sql': sql[:120], 'error': 'profile query returned no rows'})
        elif len(rows_v7) == len(rows_v10) and (len(rows_v7) == 0 or len(rows_v7[0]) == len(rows_v10[0])):
            res['matched'] += 1
        elif 'MATCH' in sql.upper():
            res['fts_count_warnings'].append({'sql': sql[:120], 'v7': len(rows_v7),
                                              'v10': len(rows_v10)})
        else:
            res['mismatched'].append({'sql': sql[:120], 'v7_rows': len(rows_v7),
                                      'v10_rows': len(rows_v10)})
    # ── Phase 1 (v60): specialty queries against the built DB's merged facet
    # surface. These have no v7 counterpart (KnowledgeDb.kt has no specialty
    # queries yet — Phase 2 adds them); they gate on execution + the counts
    # computed by the tagging step, and any failure also lands in mismatched
    # so the app_query_mismatches gate fires.
    st_rep = REPORT.get('specialty_tags') or {}
    if st_rep.get('con_total'):
        sq, sq_problems = st.run_specialty_queries(d, st_rep, fatal=False)
        res['specialty_queries'] = {k: (len(v) if k.endswith('_counts') else v)
                                    for k, v in sq.items()}
        res['specialty_query_problems'] = sq_problems
        REPORT['specialty_tags']['specialty_queries'] = res['specialty_queries']
        REPORT['specialty_tags']['query_problems'] = sq_problems
        for p in sq_problems:
            res['mismatched'].append({'sql': 'specialty query', 'error': p})
    else:
        res['specialty_queries'] = {}
        res['specialty_query_problems'] = ['specialty tagging did not run: no con_total in report']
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
    demo_seq = q(d, 'SELECT COALESCE(MAX(seq), 0) + 1 FROM content_pack')[0][0]

    # a demo overlay pack (would ship as a small delta/overlay pack in production)
    d.execute("INSERT INTO content_pack VALUES ('demo-overlay-pack',10,?,'overlay',"
              "(SELECT pack_id FROM content_pack WHERE status='active'),'demo-hash',"
              "'2026-01-01','demo','retired')", (demo_seq,))

    # ── Proof A: a NEW condition born in the editorial layer (tier 1+2) ──────────
    d.execute("INSERT INTO k_identity VALUES ('CON:zz-demo-cond','CON',"
              "(SELECT pack_id FROM content_pack WHERE status='active'),1)")
    d.execute("INSERT INTO o_entity(entity_id,layer_id,pack_seq,canonical_name,subtitle,summary,"
              "tags,system_code,legacy_id,attrs,deleted) VALUES ('CON:zz-demo-cond','editorial',?,"
              "'Demo Condition','demo','A condition created entirely inside an overlay layer.',"
              "'demo','cardio',NULL,'{\"acuity\":\"high\"}',0)", (demo_seq,))
    bh = hashlib.sha256(b'Demo body text for proof A.').hexdigest()
    d.execute("INSERT INTO content_blob VALUES (?,'utf8',?,?)", (bh, 30, b'Demo body text for proof A.'))
    d.execute("INSERT INTO o_section VALUES ('CON:zz-demo-cond','clinical',0,'editorial',?,"
              "'Overview',?,NULL,0)", (demo_seq, bh))
    d.execute("INSERT INTO o_edge VALUES ('CON:zz-demo-cond','CAUSED_BY','ORG:BACT053','editorial',"
              "?,'manual','demo edge',0)", (demo_seq,))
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
              "VALUES ('CON:malaria','editorial',?,NULL,"
              "'Overridden summary from the editorial layer.','{\"acuity\":\"high\"}',0)", (demo_seq,))
    d.execute("INSERT INTO k_field_registry VALUES ('k_entity','attrs.acuity','text',"
              "'Triage acuity badge introduced by the editorial layer',?)", (demo_seq,))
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
              "VALUES ('CON:zz-demo-cond','safety',?,1)", (demo_seq,))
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
        d.execute("INSERT INTO k_entity_order VALUES ('demo-triage',?,'editorial',?,?,0)", (item, demo_seq, pos))
    proofs['D_new_order_no_ddl'] = {
        'ordered_items': q(d, "SELECT item_id FROM v_entity_order_resolved "
                              "WHERE order_id='demo-triage'"),
    }

    # ── Proof E: a brand-new DOMAIN via documents (tier 5) ───────────────────────
    d.execute("INSERT INTO k_entity_type VALUES ('LAB','Lab tests','document','Proof domain')")
    for did, payload in (('LAB:cbc', '{"name":"Full blood count","panels":["FBC"]}'),
                         ('LAB:crp', '{"name":"C-reactive protein","units":"mg/L"}')):
        d.execute("INSERT INTO k_document VALUES ('LAB',?,'editorial',?,?,0)", (did, demo_seq, payload))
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
        a = [row_hash(r) for r in hashable_rows(d1, table, order)]
        b = [row_hash(r) for r in hashable_rows(d2, table, order)]
        if a != b:                                       # table boundaries silently breaks it
            rows_equal = False
            REPORT['validation'].setdefault('determinism_diff_tables', []).append(table)
    d1.close(); d2.close()
    shutil.rmtree(tmp, ignore_errors=True)
    REPORT['validation']['determinism'] = {'same_build_id': same_hash, 'rows_equal': rows_equal}
    return same_hash and rows_equal


def run_build(src_path, out_path, prev, demos, seq=1):
    if seq < 1:
        raise ValueError('database pack sequence must be >= 1')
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
    pack_id = 'v11-' + v7_build_id
    d.execute('INSERT INTO content_pack VALUES (?,?,?,?,?,?,?,?,?)',
              (pack_id, SCHEMA_VERSION, seq, 'full', None, 'pending', v7_built,
               'tools/build_v11.py', 'active'))

    disclaimer = import_base(s, d, pack_id, seq, v7_built, prev)

    # ── Phase 1/1b (v60): specialty tagging + block registry. Runs after
    # import_base (the base is complete) and before compute_content_hash, so
    # the new layer and registry rows are covered by the content hash and by
    # determinism_check (o_facet, k_layer, term and k_field_registry are all
    # in HASHED_TABLES). The base data is untouched: tagging writes only the
    # specialty-v60 overlay layer. fatal=False: gate failures are recorded
    # in REPORT['specialty_tags'] and the gates in main() refuse to ship.
    st_report = st.apply_tagging(d, seq, TAXONOMY_PATH, src_path, fatal=False)
    st_report['block_registry'] = st.register_block_types(d, seq)
    # Phase 1 (v60): store each wired part-b entity's blocks in
    # k_entity.attrs. Runs before compute_content_hash, so attrs are covered
    # by the content hash (k_entity is in HASHED_TABLES) and by
    # determinism_check; validate_blocks_in_db below then gates the stored
    # blocks. The id-collision draft is skipped here (see import_v60_blocks).
    st_report['v60_blocks'] = st.import_v60_blocks(d, seq, TAXONOMY_PATH)
    # Phase 3 (v60): store the scoped blocks on existing catalogue entities
    # (must-write-34, duplicate-handling, pathway-fold-11-12, canonical-pair
    # cross-refs) in k_entity.attrs. Same position as import_v60_blocks:
    # before compute_content_hash, so attrs are covered by the content hash
    # and by determinism_check; validate_blocks_in_db below gates them.
    # The build gate requires zero skips here (see validate()).
    st_report['v60_scoped_blocks'] = st.import_v60_scoped_blocks(d, seq, TAXONOMY_PATH)
    st_report['blocks'] = st.validate_blocks_in_db(d)
    REPORT['specialty_tags'] = st_report
    # ── v61 D1 step 1: clinical validation gate backfill (schema §18).
    # Runs after every dose/entity exists (import_base + enrich + v60 blocks)
    # and before compute_content_hash, so review rows and dose_keys are
    # hash-covered and determinism-checked. Zero promotions by construction:
    # conditions/drugs enter needs_review, doses enter unverified.
    REPORT['clinical_gate'] = clinical_gate.apply_clinical_gate(d)
    # the taxonomy is the single source of truth: copy it into the app assets
    # on every build so the packaged copy can never go stale silently
    # (Phase 2 UI reads this file to render the tree).
    shutil.copyfile(TAXONOMY_PATH, TAXONOMY_ASSET)
    REPORT['specialty_tags']['taxonomy_asset'] = TAXONOMY_ASSET

    content_hash = compute_content_hash(d)
    d.execute('UPDATE content_pack SET content_hash = ? WHERE pack_id = ?',
              (content_hash, pack_id))
    write_change_log(d, prev, seq)
    schema_checksum = hashlib.sha256(
        open(SCHEMA_PATH, encoding='utf-8').read().encode()).hexdigest()
    d.execute('INSERT INTO schema_migration VALUES (?,?,?)',
              ('0001-baseline-v11', time.strftime('%Y-%m-%dT%H:%M:%S'), schema_checksum))
    d.execute('INSERT INTO schema_migration VALUES (?,?,?)',
              ('0002-clinical-validation-gate', time.strftime('%Y-%m-%dT%H:%M:%S'),
               schema_checksum))
    for k, v in {'build_id': 's11-' + content_hash[:24], 'schema': str(SCHEMA_VERSION),
                 'built': time.strftime('%Y-%m-%d'), 'source_pack': v7_build_id,
                 'build_seq': str(seq), 'disclaimer': disclaimer,
                 'profile_note': PROFILE_NOTE}.items():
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
    ap.add_argument('--src', default=os.path.join(ROOT, 'data-build', 'knowledge.db'))      # from tools/build_knowledge.py
    ap.add_argument('--out', default=os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db'))
    ap.add_argument('--prev', default=None)
    ap.add_argument('--seq', type=int, default=1,
                    help='monotonic content-pack sequence for controlled DB updates (6D); '
                         'must increase across full packs and delta packages')
    ap.add_argument('--determinism', action='store_true')
    ap.add_argument('--no-demos', action='store_true')
    ap.add_argument('--force', action='store_true',
                    help='rebuild even when the incremental cache fingerprint matches')
    args = ap.parse_args()
    if not os.path.exists(args.src):
        sys.exit(f'source database not found: {args.src}')

    # v61 Phase 5: incremental builds. Skip packaging when every input
    # (intermediate database, schema, taxonomy, builder code, app query
    # source) is byte-identical to the last successful build and the outputs
    # still exist. --prev/--determinism always rebuild: they compare against
    # another build, which a skip cannot do.
    cache_manifest = os.path.join(ROOT, 'data-build', '.build-v11-cache.json')
    # data-src/ as a whole: condition_timeline.json (enrich_paths),
    # expansion_step*_manifest.json + v44-v47 manifests (profile backfill),
    # v60/ blocks (specialty_tags), taxonomy and profile all feed the output
    cache_inputs = [args.src, SCHEMA_PATH, TAXONOMY_PATH, PROFILE_PATH, KB_KT,
                    os.path.join(ROOT, 'data-src')] + [
        os.path.join(HERE, f) for f in
        ('build_v11.py', 'build_cache.py', 'textpack.py', 'specialty_tags.py',
         'clinical_gate.py', 'kb_common.py', 'enrich_paths.py')]
    cache_fp = build_cache.fingerprint(cache_inputs)
    cache_outputs = [args.out, TAXONOMY_ASSET,
                     os.path.join(os.path.dirname(os.path.abspath(args.out)),
                                  'knowledge.version'),
                     os.path.join(ROOT, 'docs', 'build_report_v11.json')]
    cache_extra = {'out': os.path.abspath(args.out), 'seq': args.seq}
    if (not args.force and not args.prev and not args.determinism
            and build_cache.cache_hit(cache_manifest, cache_fp, cache_outputs, cache_extra)):
        print(json.dumps({'cached': True, 'out': args.out,
                          'build_id': open(cache_outputs[2]).read().strip(),
                          'note': 'inputs unchanged since last successful build; '
                                  'pass --force to rebuild from scratch'}))
        return

    content_hash, _ = run_build(args.src, args.out, args.prev, not args.no_demos, seq=args.seq)

    v = REPORT['validation']
    suite = REPORT['app_query_suite']
    gates = {
        'foreign_key_violations': v['foreign_key_violations'],
        'integrity_real_issues': len(v['integrity_real_issues']),        # FTS5 notice is benign
        'cycles': v['cycles'],
        'section_pack_mismatches': v['section_pack_mismatches'],
        'sections_without_text': v['sections_without_text'],
        'conditions_without_profile': v['conditions_without_profile'],
        'compat_view_counts_match': not v['compat_view_counts_match'],   # True = FAILURE
        'hot_plan_scans': len(v['hot_plan_scans']),
        'identity_type_mismatches': v['identity_type_mismatches'],
        'node_key_problems': v['node_key_nulls'] + v['node_key_dups'],
        'overlay_rows_on_base_layer': v['overlay_rows_on_base_layer'],
        'app_query_mismatches': len(suite['mismatched']),
        'derived_over_limit': v['derived_over_limit'],
        'added_nodes_without_confidence': v['added_nodes_without_confidence'],
        'v49_filler_nodes': v['v49_filler_nodes'],
        'v49_raw_brace_nodes': v['v49_raw_brace_nodes'],
        'v49_class_treatment_nodes': v['v49_class_treatment_nodes'],
        # Phase 1/1b (v60): every one of these must be 0 for the build to ship
        'specialty_gate_problems': v['specialty_gate_problems'],
        'specialty_block_problems': v['specialty_block_problems'],
        'v60_blocks_unexpected_skips': abs(v['v60_blocks_skipped'] - 1),
        'v60_scoped_blocks_unexpected_skips': v['v60_scoped_blocks_skipped'],
        'specialty_layer_missing': v['specialty_layer_missing'],
        'specialty_bad_facet_kinds': v['specialty_bad_facet_kinds'],
        'con_without_specialty': v['con_without_specialty'],
        'specialty_age_total_mismatch': v['specialty_age_total_mismatch'],
        'specialty_obstetrics_mismatch': v['specialty_obstetrics_mismatch'],
        'specialty_systems_uncovered': v['specialty_systems_uncovered'],
        'specialty_query_problems': len(REPORT['specialty_tags'].get('query_problems') or []),
        'clinical_gate_problems': v['clinical_gate_problems'],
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

    os.makedirs(os.path.join(ROOT, 'docs'), exist_ok=True)
    rp = os.path.join(ROOT, 'docs', 'build_report_v11.json')      # never next to the asset: it would ship in the APK
    with open(rp, 'w', encoding='utf-8') as f:
        json.dump(REPORT, f, indent=1, ensure_ascii=False, default=str)

    print(json.dumps({'out': args.out, 'build_id': 's11-' + content_hash[:24],
                      'counts': REPORT['counts'],
                      'app_query_suite': {k: v for k, v in suite.items() if k != 'mismatched'},
                      'validation_summary': {k: v[k] for k in
                          ('foreign_key_violations', 'integrity', 'cycles', 'section_pack_mismatches',
                            'conditions_without_profile', 'derived_over_limit',
                            'added_nodes_without_confidence',
                           'compat_view_counts_match', 'hot_plan_scans', 'identity_type_mismatches',
                           'node_key_nulls', 'node_key_dups', 'overlay_rows_on_base_layer', 'db_bytes',
                           'specialty_gate_problems', 'specialty_block_problems',
                           'v60_blocks_skipped', 'v60_blocks_stored',
                           'v60_scoped_blocks_skipped', 'v60_scoped_blocks_stored',
                           'v60_scoped_blocks_entities',
                           'specialty_layer_rows', 'con_without_specialty',
                           'specialty_age_total_mismatch', 'specialty_obstetrics_mismatch',
                           'specialty_systems_uncovered', 'clinical_gate_problems',
                           'clinical_gate_counts')
                          if k in v},
                      'specialty_tags': REPORT['specialty_tags'],
                      'change_log': REPORT['change_log'],
                      'gate_failures': bad}, indent=1, default=str)[:6000])
    if bad:
        sys.exit('VALIDATION FAILED — see docs/build_report_v11.json')
    # the app re-copies the packaged database whenever this build id changes
    with open(os.path.join(os.path.dirname(os.path.abspath(args.out)), 'knowledge.version'), 'w', encoding='utf-8') as f:
        f.write('s11-' + content_hash[:24])
    build_cache.record(cache_manifest, cache_fp, cache_outputs,
                       dict(cache_extra, build_id='s11-' + content_hash[:24]))


if __name__ == '__main__':
    main()
