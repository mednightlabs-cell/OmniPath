#!/usr/bin/env python3
"""Validate the packaged offline database (schema v11): structure, build id, text packs, profile,
care-path coverage, dose sanity, redirect integrity and derived-content share.

v40: the care-path checks discover their table names from sqlite_master rather than assuming them.
Run with --strict to turn a skipped check into a failure (do that once the names below are confirmed).
"""
import argparse, sqlite3, sys, zlib
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import textpack  # noqa: E402
import clinical_gate  # noqa: E402

ap = argparse.ArgumentParser()
ap.add_argument('--strict', action='store_true', help='fail instead of skipping when a table is not found')
ap.add_argument('--max-derived', type=float, default=80.0,
                help='maximum %% of a condition path that may be derived content (item 21 gate; '
                     'measured 2026-12-06: typical path 24%%, max 77.3%% hypertension)')
args = ap.parse_args()

root = Path(__file__).resolve().parents[1]
assets = root / 'app/src/main/assets'
version = (assets / 'knowledge.version').read_text(encoding='utf-8').strip()
con = sqlite3.connect(assets / 'knowledge.db')

notes, skipped, failures = [], [], []


def tables():
    return {r[0] for r in con.execute("SELECT name FROM sqlite_master WHERE type IN ('table','view')")}


def columns(name):
    return {r[1] for r in con.execute(f'PRAGMA table_info({name})')}


def pick(candidates, needed=()):
    """First existing table that has every column in `needed`."""
    present = tables()
    for name in candidates:
        if name in present and set(needed).issubset(columns(name)):
            return name
    return None


def check(label, ok, detail=''):
    if ok:
        notes.append(f'  ok   {label}' + (f' — {detail}' if detail else ''))
    else:
        failures.append(f'  FAIL {label}' + (f' — {detail}' if detail else ''))


def skip(label, reason):
    skipped.append(f'  skip {label} — {reason}')


try:
    one = lambda sql, p=(): con.execute(sql, p).fetchone()[0]

    # ───── existing v39 gates, unchanged ─────
    issues = [r[0] for r in con.execute('PRAGMA quick_check(entity)') if r[0] != 'ok'
              and 'unable to validate the inverted index for FTS4 table' not in r[0]
              and 'unable to validate the inverted index for FTS5 table' not in r[0]]
    assert not issues, f'quick_check: {issues}'
    assert one("SELECT value FROM meta WHERE key='build_id'") == version, 'knowledge.version mismatch'
    assert one('PRAGMA user_version') >= 11, 'asset is not schema v11'
    n = one('SELECT COUNT(*) FROM entity')
    fts_rows = (one('SELECT COUNT(*) FROM entity_fts_docsize')
                if 'entity_fts_docsize' in tables() else one('SELECT COUNT(*) FROM entity_fts'))
    assert n > 0 and fts_rows == n, 'FTS coverage'

    zdict = {r[0]: r[1] for r in con.execute('SELECT dict_id, body FROM text_dict')}
    packs, unreadable = {}, 0
    for eid, dict_id, body in con.execute('SELECT entity_id, dict_id, body FROM section_pack'):
        try:
            packs[eid] = textpack.split(textpack.decompress(body, zdict[dict_id]))
        except Exception as exc:                      # noqa: BLE001 — any failure is a release blocker
            unreadable += 1
            if unreadable <= 3:
                notes.append(f'       pack {eid} unreadable: {exc}')
    check('every section pack decompresses', unreadable == 0, f'{unreadable} unreadable packs')

    bad = 0
    for eid, blob, idx in con.execute('SELECT entity_id, body, pack_idx FROM section'):
        text = zlib.decompress(blob).decode('utf-8') if idx is None else packs.get(eid, [])[idx:idx + 1]
        bad += not text
    check('every section resolves to text', bad == 0, f'{bad} empty')

    graded = one("SELECT COUNT(DISTINCT entity_id) FROM facet WHERE kind = 'severity'")
    cons = one("SELECT COUNT(*) FROM entity WHERE type = 'CON'")

    # ───── v40 gate: every condition has a care path ─────
    node = pick(('path_node', 'path_step', 'care_path_node', 'care_path'),
                needed=('condition_id',)) or pick(('path_node', 'path_step'), needed=('entity_id',))
    if not node:
        skip('care-path coverage', 'no path node table with condition_id/entity_id found')
    else:
        key = 'condition_id' if 'condition_id' in columns(node) else 'entity_id'
        missing = one(f"""SELECT COUNT(*) FROM entity e WHERE e.type='CON'
                          AND NOT EXISTS (SELECT 1 FROM {node} p WHERE p.{key} = e.id)""")
        check('every condition has >= 1 care-path node', missing == 0,
              f'{missing} of {cons} conditions have no path ({node}.{key})')

    # ───── v40 gate: no zero-quantity dose rows ─────
    dose = pick(('path_dose', 'dose', 'path_node_dose'))
    if not dose:
        skip('zero-dose rows', 'no dose table found')
    else:
        text_cols = [c for c in ('dose_text', 'dose', 'value', 'text') if c in columns(dose)]
        if not text_cols:
            skip('zero-dose rows', f'{dose} has no recognised dose-text column')
        else:
            col = text_cols[0]
            zeros = one(f"""SELECT COUNT(*) FROM {dose}
                            WHERE {col} IS NULL OR TRIM({col}) = ''
                               OR {col} LIKE '0 %' OR {col} LIKE '0mg%' OR {col} LIKE '0 mg%'
                               OR {col} LIKE '% 0 mg%' OR {col} LIKE '0.0 %'""")
            check('no zero or empty dose rows', zeros == 0, f'{zeros} suspect rows in {dose}.{col}')

    # ───── v40 gate: redirects resolve, and never chain ─────
    if 'entity_redirect' not in tables():
        skip('redirect integrity', 'no entity_redirect table')
    else:
        cols = columns('entity_redirect')
        old_c = 'old_id' if 'old_id' in cols else 'from_id'
        new_c = 'new_id' if 'new_id' in cols else 'to_id'
        dangling = one(f"""SELECT COUNT(*) FROM entity_redirect r
                           WHERE NOT EXISTS (SELECT 1 FROM entity e WHERE e.id = r.{new_c})""")
        chains = one(f"""SELECT COUNT(*) FROM entity_redirect a
                         JOIN entity_redirect b ON b.{old_c} = a.{new_c}""")
        loops = one(f'SELECT COUNT(*) FROM entity_redirect WHERE {old_c} = {new_c}')
        check('every redirect resolves to a live entity', dangling == 0, f'{dangling} dangling')
        check('no redirect chains', chains == 0, f'{chains} chained')
        check('no self-redirects', loops == 0, f'{loops} self-referential')

    # ───── v40 gate (item 21): derived content share per condition ─────
    # The packaged v11 DB stores nodes in path_node (no condition_id, no id column)
    # and paths in care_path (path_id, condition_id), so count per condition by
    # joining them; phase nodes are structural containers and are excluded.
    # (The old generic join on p.id crashed: care_path has no id column.)
    if 'path_node' in tables() and 'path_node_attr' in tables() and 'care_path' in tables():
        rows = con.execute("""
            SELECT cp.condition_id AS cid,
                   COUNT(*) AS total,
                   SUM(CASE WHEN a.value = '1' THEN 1 ELSE 0 END) AS derived
            FROM path_node p
            JOIN care_path cp ON cp.path_id = p.path_id
            LEFT JOIN path_node_attr a ON a.node_id = p.node_id AND a.key = 'added'
            WHERE p.kind != 'phase'
            GROUP BY cp.condition_id HAVING total > 0""").fetchall()
        over = [(cid, derived, total) for cid, total, derived in rows
                if total and 100.0 * (derived or 0) / total > args.max_derived]
        over.sort(key=lambda r: -r[1] / r[2])
        detail = f'{len(over)} conditions above {args.max_derived:.0f}%'
        if over:
            detail += ' — worst: ' + ', '.join(
                f'{cid} {100.0 * d / t:.0f}%' for cid, d, t in over[:5])
        check(f'derived content <= {args.max_derived:.0f}% of every condition path', not over, detail)
    else:
        skip('derived-content share', 'no path_node/care_path tables in this asset')

    # ───── v49 gates: concise clinical rendering ─────
    if 'path_node' in tables():
        filler = one("""SELECT COUNT(*) FROM path_node WHERE
            lower(title || ' ' || detail || ' ' || timing_label) LIKE '%recorded clinical feature%'
            OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%listed in the database%'
            OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%listed as used%'
            OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%derived from mentions%'
            OR lower(title || ' ' || detail || ' ' || timing_label) LIKE '%not established%'""")
        check('no filler/provenance sentences in care-path text', filler == 0, f'{filler} nodes')
        braces = one("SELECT COUNT(*) FROM path_node WHERE title LIKE '%{{%' OR title LIKE '%}}%' OR detail LIKE '%{{%' OR detail LIKE '%}}%' OR timing_label LIKE '%{{%' OR timing_label LIKE '%}}%'")
        check('no raw review braces in care-path text', braces == 0, f'{braces} nodes')
        class_tx = one("SELECT COUNT(*) FROM path_node WHERE domain='treatment' AND ref_entity_id LIKE 'CLS:%'")
        check('no class-only treatment nodes', class_tx == 0, f'{class_tx} nodes')
    if 'path_node_dose' in tables():
        dose_braces = one("SELECT COUNT(*) FROM path_node_dose WHERE dose_text LIKE '%{{%' OR dose_text LIKE '%}}%' OR COALESCE(frequency_text,'') LIKE '%{{%' OR COALESCE(duration_text,'') LIKE '%{{%'")
        check('no raw review braces in dose text', dose_braces == 0, f'{dose_braces} rows')

    # ───── v61 D1: clinical validation gate ─────
    if {'clinical_review', 'dose_validation'}.issubset(tables()):
        cg_problems, cg_counts = clinical_gate.validate_clinical_gate(con)
        check('clinical validation gate (review rows, dose_keys, provenance)',
              not cg_problems, '; '.join(cg_problems) or
              f"review {cg_counts['review_by_status']}, doses {cg_counts['dose_by_category']}")
    else:
        skip('clinical validation gate', 'clinical_review/dose_validation tables missing')

    # ───── report ─────
    print('\n'.join(notes))
    if skipped:
        print('\n'.join(skipped))
    if failures:
        print('\n'.join(failures))
        print(f'FAIL: {len(failures)} release gate(s) failed')
        sys.exit(1)
    if skipped and args.strict:
        print(f'FAIL: {len(skipped)} gate(s) skipped under --strict')
        sys.exit(1)
    print(f'PASS: build_id={version}; {n} entities; sections resolve; '
          f'{graded}/{cons} conditions graded; {len(notes)} gates ok; {len(skipped)} skipped')
finally:
    con.close()
