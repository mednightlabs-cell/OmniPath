#!/usr/bin/env python3
"""Read-only duplicate / overlap audit of app/src/main/assets/knowledge.db.

Writes docs/dedupe_report.json and docs/DEDUPE_REVIEW.md.  It changes nothing in the database or the
sources: every finding is a *candidate* for a human ruling, recorded later in data-src/merges.json.

    python tools/dedupe_audit.py            # uses the packaged DB and docs/build_report.json
"""
import collections, json, os, re, sqlite3, sys, zlib

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, '..')
DB = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db')
DOCS = os.path.join(ROOT, 'docs')

SALT_WORDS = {'hydrochloride', 'hcl', 'sodium', 'potassium', 'sulfate', 'sulphate', 'calcium', 'mesylate', 'maleate',
              'tartrate', 'acetate', 'phosphate', 'citrate', 'succinate', 'besilate', 'fumarate', 'bromide', 'dihydrate'}


def norm(s):
    return re.sub(r'[^a-z0-9]+', ' ', (s or '').lower()).strip()


def body(blob):
    try:
        return zlib.decompress(blob).decode('utf-8')
    except Exception:
        return blob if isinstance(blob, str) else ''


def first_dosing(db, eid):
    for (b,) in db.execute("SELECT body FROM section WHERE entity_id=? AND heading LIKE 'Dosing%' ORDER BY ord LIMIT 1", (eid,)):
        lines = [l.strip('• ').strip() for l in body(b).split('\n') if l.strip()]
        return [re.sub(r'\u27e6[^|\u27e7]*\|([^\u27e7]*)\u27e7', r'\1', l)[:160] for l in lines[:3]]
    return []


def drug_groups(db):
    """Same-compound candidates: identical normalised name, or one name is the other plus salt words only.
    (Ferrous sulfate vs ferrous fumarate are different salts, so they are NOT grouped.)"""
    rows = db.execute("SELECT id, name, subtitle FROM entity WHERE type='DRG' ORDER BY id").fetchall()
    exact = collections.defaultdict(list)
    for r in rows:
        exact[norm(r[1])].append(r)
    groups, used = [], set()
    for k, v in exact.items():
        if len(v) > 1:
            groups.append(('identical name', v)); used.update(r[0] for r in v)
    bare = {norm(r[1]): r for r in rows}
    for r in rows:
        toks = norm(r[1]).split()
        core = ' '.join(t for t in toks if t not in SALT_WORDS)
        if core != norm(r[1]) and core in bare and r[0] not in used and bare[core][0] not in used:
            groups.append(('base name vs salt entry', [bare[core], r])); used.update([r[0], bare[core][0]])
    out = []
    for kind, members in groups:
        recs = []
        for eid, name, sub in members:
            recs.append({'id': eid, 'name': name, 'class': sub, 'dosing_sample': first_dosing(db, eid)})
        same = len({tuple(r['dosing_sample'][:1]) for r in recs}) == 1
        out.append({'kind': kind, 'dosing_first_line_identical': same, 'members': recs,
                    'ruling': 'UNDECIDED'})
    return out


def repeated_bodies(db, min_len=40, min_count=3):
    c = collections.Counter()
    for (b,) in db.execute('SELECT body FROM section'):
        t = body(b)
        if len(t) >= min_len:
            c[t] += 1
    rep = [(t, n) for t, n in c.items() if n >= min_count]
    saved = sum(len(t.encode()) * (n - 1) for t, n in rep)
    top = sorted(rep, key=lambda x: -x[1] * len(x[0]))[:12]
    return {'distinct_repeated_texts': len(rep), 'raw_bytes_saved_if_stored_once': saved,
            'top': [{'count': n, 'text': t[:140]} for t, n in top]}


def organism_condition_overlap(db):
    """Organisms with a documented CAUSES link to a condition where both pages carry Treatment/Diagnosis text."""
    q = """SELECT DISTINCT l.src, l.dst FROM link l JOIN entity o ON o.id=l.src JOIN entity c ON c.id=l.dst
           WHERE l.rel='CAUSES' AND l.how='structured' AND o.type='ORG' AND c.type='CON'"""
    pairs = db.execute(q).fetchall()

    def has(eid, words):
        return db.execute("SELECT 1 FROM section WHERE entity_id=? AND (" + ' OR '.join(['heading LIKE ?'] * len(words)) + ") LIMIT 1",
                          (eid, *[f'%{w}%' for w in words])).fetchone() is not None
    both = []
    for o, c in pairs:
        if has(o, ['treat', 'diagnos', 'manage']) and has(c, ['treat', 'diagnos', 'manage']):
            both.append((o, c))
    names = dict(db.execute('SELECT id, name FROM entity'))
    return {'structured_organism_to_condition_links': len(pairs),
            'pairs_where_both_pages_have_diagnosis_or_treatment_text': len(both),
            'sample': [{'organism': names[o], 'condition': names[c]} for o, c in both[:12]]}


def organism_double_storage(db):
    sec = db.execute("SELECT COUNT(*), COALESCE(SUM(LENGTH(body)),0) FROM section WHERE entity_id LIKE 'ORG:%'").fetchone()
    doc = db.execute('SELECT COUNT(*), COALESCE(SUM(LENGTH(doc)),0) FROM organism_doc').fetchone()
    total = os.path.getsize(DB)
    return {'organism_section_rows': sec[0], 'organism_section_bytes': sec[1],
            'organism_doc_rows': doc[0], 'organism_doc_bytes': doc[1], 'db_bytes': total,
            'organism_doc_share_of_db_pct': round(100 * doc[1] / total, 1)}


def heading_vocab(db):
    rows = db.execute("SELECT substr(entity_id,1,3), heading, COUNT(*) FROM section GROUP BY 1,2").fetchall()
    by = collections.defaultdict(dict)
    for t, h, n in rows:
        by[t][h] = n
    fam = {'diagnosis': [], 'treatment': []}
    for t, hs in by.items():
        for h in hs:
            hl = h.lower()
            if 'diagnos' in hl:
                fam['diagnosis'].append(f'{t}:{h}')
            if 'treat' in hl or 'management' in hl:
                fam['treatment'].append(f'{t}:{h}')
    return {'distinct_headings_by_type': {t: len(hs) for t, hs in by.items()}, 'overlapping_families': fam}


def main():
    db = sqlite3.connect(DB)
    build = {}
    bp = os.path.join(DOCS, 'build_report.json')
    if os.path.exists(bp):
        build = json.load(open(bp, encoding='utf-8'))
    rep = {
        'build_id': dict(db.execute('SELECT key, value FROM meta')).get('build_id'),
        'drug_candidates': drug_groups(db),
        'paediatric_near_matches_not_merged': build.get('paediatric_near_matches_not_merged', []),
        'paediatric_ambiguous_matches': build.get('paediatric_ambiguous_matches', []),
        'repeated_section_text': repeated_bodies(db),
        'organism_condition_overlap': organism_condition_overlap(db),
        'organism_double_storage': organism_double_storage(db),
        'heading_vocabulary': heading_vocab(db),
    }
    os.makedirs(DOCS, exist_ok=True)
    json.dump(rep, open(os.path.join(DOCS, 'dedupe_report.json'), 'w', encoding='utf-8'), indent=1, ensure_ascii=False)

    L = ['# Duplicate-data review (generated by tools/dedupe_audit.py)', '',
         f"Build `{rep['build_id']}`. Nothing here has been merged. Each item needs a ruling; record it in `data-src/merges.json`.", '',
         '## 1. Drug records that may describe the same compound', '',
         'Dosing differs between several pairs. Merging blindly would silently pick one dose, so these need a clinical ruling.', '']
    for g in rep['drug_candidates']:
        flag = 'first dosing line identical' if g['dosing_first_line_identical'] else '**dosing differs**'
        L.append(f"### {g['members'][0]['name']} ({g['kind']}, {flag})")
        for m in g['members']:
            L.append(f"- `{m['id']}` — {m['name']} · {m['class']}")
            for d in m['dosing_sample'][:2]:
                L.append(f"  - {d}")
        L.append('')
    L += ['## 2. Paediatric records close to an adult condition but not merged', '']
    for p in rep['paediatric_near_matches_not_merged']:
        L.append(f"- {p['paediatric']}  ↔  {p['adult']}  (overlap {p['overlap']})")
    for p in rep['paediatric_ambiguous_matches']:
        L.append(f"- AMBIGUOUS: {p}")
    r = rep['repeated_section_text']
    L += ['', '## 3. Repeated section text', '',
          f"{r['distinct_repeated_texts']} distinct texts occur 3+ times; storing each once saves about {r['raw_bytes_saved_if_stored_once']/1024:.0f} KB of raw text. Largest:", '']
    for t in r['top']:
        L.append(f"- ×{t['count']}: {t['text']!r}")
    o = rep['organism_condition_overlap']
    L += ['', '## 4. Organism ↔ condition overlap', '',
          f"{o['structured_organism_to_condition_links']} documented organism→condition links; in "
          f"{o['pairs_where_both_pages_have_diagnosis_or_treatment_text']} of them both pages carry diagnosis/treatment text.", '']
    for s in o['sample']:
        L.append(f"- {s['organism']} → {s['condition']}")
    d = rep['organism_double_storage']
    L += ['', '## 5. Organism data stored twice', '',
          f"Section rows: {d['organism_section_bytes']/1024:.0f} KB; `organism_doc`: {d['organism_doc_bytes']/1024:.0f} KB "
          f"({d['organism_doc_share_of_db_pct']}% of the database).", '']
    open(os.path.join(DOCS, 'DEDUPE_REVIEW.md'), 'w', encoding='utf-8').write('\n'.join(L) + '\n')
    print(json.dumps({k: (len(v) if isinstance(v, list) else '…') for k, v in rep.items()}, indent=1))


if __name__ == '__main__':
    main()
