#!/usr/bin/env python3
"""v41 coverage worklist. Ranks every condition, drug and organism by clinical priority and reports
how much of each is 'covered' per the v41 definition of done. Read-only against the intermediate
build (data-build/knowledge.db). Writes docs/v41_worklist.json. Run after tools/build_knowledge.py.

    python3 tools/v41_worklist.py [data-build/knowledge.db]
"""
import json, os, sqlite3, sys, collections

HERE = os.path.dirname(os.path.abspath(__file__))
DB = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, '..', 'data-build', 'knowledge.db')
OUT = os.path.join(HERE, '..', 'docs', 'v41_worklist.json')

SEV = {'Life-threatening': 4, 'Severe': 3, 'Moderate': 2, 'Mild': 1}
URG = {'Treat immediately (minutes)': 4, 'Treat urgently (within hours)': 3,
       'Treat soon (within days)': 2, 'Routine (weeks or longer)': 1}


def facet(d, eid, kind):
    r = d.execute("SELECT value FROM facet WHERE entity_id = ? AND kind = ?", (eid, kind)).fetchone()
    return r[0] if r else ''


def degree(d, eid, rels):
    qs = ','.join('?' * len(rels))
    return d.execute(
        f"SELECT COUNT(*) FROM link WHERE (src = ? OR dst = ?) AND rel IN ({qs})",
        (eid, eid, *rels)).fetchone()[0]


def rank_conditions(d, curated_keys):
    rows = []
    for (eid, name) in d.execute("SELECT id, name FROM entity WHERE type = 'CON' ORDER BY id"):
        sev = SEV.get(facet(d, eid, 'severity'), 0)
        urg = URG.get(facet(d, eid, 'urgency'), 0)
        deg = degree(d, eid, ('CAUSED_BY', 'CAUSES', 'TREATED_BY', 'TREATS'))
        has_tl = eid in curated_keys
        tier = 'C-A' if (sev >= 4 and urg >= 3) else ('C-B' if (sev >= 3 or deg >= 12) else 'C-C')
        score = sev * 100 + urg * 25 + min(deg, 40)
        rows.append({'id': eid, 'name': name, 'severity': sev, 'urgency': urg,
                     'degree': deg, 'has_timeline': has_tl, 'tier': tier, 'score': score})
    rows.sort(key=lambda r: (-r['score'], r['has_timeline'], r['id']))
    return rows


def rank_drugs(d):
    rows = []
    for (eid, name) in d.execute("SELECT id, name FROM entity WHERE type = 'DRG' ORDER BY id"):
        treats = degree(d, eid, ('TREATS',))
        rows.append({'id': eid, 'name': name, 'treats_edges': treats, 'score': treats})
    rows.sort(key=lambda r: (-r['score'], r['id']))
    return rows


def rank_organisms(d):
    rows = []
    for (eid, name) in d.execute("SELECT id, name FROM entity WHERE type = 'ORG' ORDER BY id"):
        causes = degree(d, eid, ('CAUSES',))
        rows.append({'id': eid, 'name': name, 'causes_edges': causes, 'score': causes})
    rows.sort(key=lambda r: (-r['score'], r['id']))
    return rows


def main():
    d = sqlite3.connect(f'file:{DB}?mode=ro', uri=True)
    tl_path = os.path.join(HERE, '..', 'data-src', 'condition_timeline.json')
    curated = set(json.load(open(tl_path, encoding='utf-8')).keys()) if os.path.exists(tl_path) else set()
    conditions = rank_conditions(d, curated)
    drugs = rank_drugs(d)
    organisms = rank_organisms(d)
    tiers = collections.Counter(r['tier'] for r in conditions)
    report = {
        'totals': {'conditions': len(conditions), 'drugs': len(drugs), 'organisms': len(organisms)},
        'condition_tiers': dict(tiers),
        'curated_timelines': len(curated),
        'top_conditions': conditions[:60],
        'top_drugs': drugs[:60],
        'top_organisms': organisms[:60],
        'all_conditions': conditions,
        'all_drugs': drugs,
        'all_organisms': organisms,
    }
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    json.dump(report, open(OUT, 'w', encoding='utf-8'), indent=1, ensure_ascii=False)
    print(json.dumps({'conditions': len(conditions), 'drugs': len(drugs),
                      'organisms': len(organisms), 'tiers': dict(tiers),
                      'curated_timelines': len(curated)}, indent=1))


if __name__ == '__main__':
    main()
