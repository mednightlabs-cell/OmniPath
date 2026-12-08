#!/usr/bin/env python3
"""Structural audit of every OmniPath source record (v48).

Counts completeness/consistency only — it never edits data and makes no
clinical judgement. Usage:

    python3 tools/data_audit.py [--db app/src/main/assets/knowledge.db]

Prints one JSON object: condition records by population/system/field/filter
kind, drug field/subfield coverage, organism type/category/facet coverage,
condition_profile.txt and manifest reconciliation, and (with --db) entity,
section, alias, edge, facet and orphan counts from a built database.
"""
import argparse
import collections
import glob
import json
import os
import sqlite3
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import facet_normalize as fnorm  # noqa: E402
from kb_common import norm, slug  # noqa: E402


def nonempty(v):
    if isinstance(v, str):
        return bool(v.strip())
    if isinstance(v, dict):
        return any(nonempty(x) for x in v.values())
    if isinstance(v, list):
        return any(nonempty(x) for x in v)
    return v is not None


def field_coverage(records, fields):
    return {f: {'key': sum(f in r for r in records),
                'nonempty': sum(nonempty(r.get(f)) for r in records)}
            for f in fields}


def audit_conditions():
    records = []
    for path in sorted(glob.glob(os.path.join(ROOT, 'data-src/json/*.json'))):
        system = os.path.basename(path)[:-5]
        for r in json.load(open(path, encoding='utf-8')):
            records.append(dict(r, _file=system))
    out = {'records': len(records),
           'by_population': dict(collections.Counter(r.get('population') for r in records)),
           'by_file': {f: dict(collections.Counter(r.get('population') for r in records if r['_file'] == f))
                       for f in sorted({r['_file'] for r in records})},
           'dotted_needs_review_records': sum('{{' in json.dumps(r) for r in records)}
    fields = ['id', 'name', 'population', 'etiology', 'pathogenesis', 'morphology',
              'clinicalFeatures', 'diagnosis', 'treatment', 'management', 'prognosis',
              'notes', 'highYieldNote', 'filters']
    for pop in ('adult', 'paediatric'):
        rs = [r for r in records if r.get('population') == pop]
        out[pop] = {'records': len(rs), 'fields': field_coverage(rs, fields),
                    'duplicate_ids': len(rs) - len({r.get('id') for r in rs}),
                    'filters_all_empty': sum(not any((r.get('filters') or {}).values()) for r in rs)}
    for kind in ('etiology', 'clinical', 'diagnosis', 'treatment'):
        values = collections.Counter(v for r in records for v in (r.get('filters') or {}).get(kind) or [])
        mapping = fnorm.canonical_map(values)
        out.setdefault('filter_facets', {})[kind] = {
            'assignments': sum(values.values()), 'distinct_values': len(values),
            'singleton_values': sum(c == 1 for c in values.values()),
            'distinct_after_canonicalisation': len(set(mapping.values()))}
    paeds = [r for r in records if r.get('population') == 'paediatric']
    out['paediatric']['treatment_nonpharmacological'] = sum(
        nonempty((r.get('treatment') or {}).get('nonPharmacological')) for r in paeds)
    out['paediatric']['treatment_pharmacological'] = sum(
        nonempty((r.get('treatment') or {}).get('pharmacological')) for r in paeds)
    out['paediatric']['diagnosis_keywords'] = sum(
        len(r['diagnosis'].get('keywords') or []) for r in paeds if isinstance(r.get('diagnosis'), dict))
    return out


def audit_drugs():
    data = json.load(open(os.path.join(ROOT, 'data-src/pharma.json'), encoding='utf-8'))
    drugs = data['drugs']
    out = {'records': len(drugs), 'declared_count': data.get('count'),
           'dotted_needs_review_records': sum('{{' in json.dumps(d) for d in drugs),
           'fields': field_coverage(drugs, ['generic_name', 'brands', 'class', 'subclass', 'moa',
                                            'notes', 'pk', 'targets', 'indications', 'dosing',
                                            'adverse', 'contra', 'interactions', 'monitoring',
                                            'pregnancy']),
           'classes': len({d['class'] for d in drugs if d['class']}),
           'subclasses': len({d['subclass'] for d in drugs if d['subclass']}),
           'canonical_class_entities': len(fnorm.canonical_by_slug(
               [d['class'] for d in drugs] + [d['subclass'] for d in drugs if d['subclass']])),
           'subclass_equals_class': sum(bool(d['subclass']) and slug(d['subclass']) == slug(d['class'])
                                        for d in drugs),
           'duplicate_generic_name_norm': sorted(
               n for n, c in collections.Counter(norm(d['generic_name']) for d in drugs).items() if c > 1)}
    for field in ('indications', 'dosing', 'adverse', 'interactions', 'pregnancy', 'targets'):
        items = [x for d in drugs for x in d[field] or []]
        sub = {}
        for x in items:
            if isinstance(x, dict):
                for k, v in x.items():
                    sub.setdefault(k, [0, 0])
                    sub[k][0] += 1
                    sub[k][1] += nonempty(v)
        out[field] = {'items': len(items), 'drugs_empty': sum(not d[field] for d in drugs),
                      'subfields': {k: {'key': a, 'nonempty': b} for k, (a, b) in sorted(sub.items())}}
    out['pk'] = {'items': sum(len(d['pk']) for d in drugs),
                 'by_column': dict(collections.Counter(x[0] for d in drugs for x in d['pk'])),
                 'drugs_with_column': {c: sum(any(x[0] == c for x in d['pk']) for d in drugs)
                                       for c in sorted({x[0] for d in drugs for x in d['pk']})}}
    out['adverse_severity'] = dict(collections.Counter(
        x['severity'] if x['severity'] in ('Common', 'Uncommon', 'Rare', 'Red_flag',
                                           'Less common', 'Frequency not known') else '<non-canonical>'
        for d in drugs for x in d['adverse']))
    out['interaction_severity'] = dict(collections.Counter(
        x['severity'] if x['severity'] in ('High', 'Moderate', 'Low', 'Major', 'Minor', 'None')
        else '<non-canonical>' for d in drugs for x in d['interactions']))
    return out


def audit_organisms():
    data = json.load(open(os.path.join(ROOT, 'data-src/organisms.json'), encoding='utf-8'))
    orgs = data['organisms']
    declared = {c for ds in data.get('datasets', {}).values() for c in ds.get('categories', [])}
    present = {o['category'] for o in orgs}
    out = {'records': len(orgs),
           'dotted_needs_review_records': sum('{{' in json.dumps(o) for o in orgs),
           'by_pathogen_type': dict(collections.Counter(o['pathogenType'] for o in orgs)),
           'categories': dict(collections.Counter(o['category'] for o in orgs).most_common()),
           'categories_undeclared_in_datasets': sorted(present - declared),
           'categories_declared_but_empty': sorted(declared - present),
           'category_label_coverage': sum(c in fnorm.CATEGORY_LABEL for c in present),
           'fields': field_coverage(orgs, sorted({k for o in orgs for k in o}))}
    kinds = sorted({k for o in orgs for k in (o.get('facets') or {})})
    out['facets'] = {k: {'records_nonempty': sum(bool((o.get('facets') or {}).get(k)) for o in orgs),
                         'assignments': sum(len((o.get('facets') or {}).get(k) or []) for o in orgs),
                         'distinct_values': len({v for o in orgs
                                                 for v in (o.get('facets') or {}).get(k) or []})}
                     for k in kinds}
    out['derived_facets'] = dict(collections.Counter(
        f'{k}={v}' for o in orgs for k, v in fnorm.organism_derived_facets(o)))
    return out


def audit_profile_and_manifests(condition_ids=None):
    rows = []
    for line in open(os.path.join(ROOT, 'data-src/condition_profile.txt'), encoding='utf-8'):
        line = line.strip()
        if line and not line.startswith('#'):
            rows.append([x.strip() for x in line.split('|')])
    out = {'profile_rows': len(rows),
           'profile_severity': dict(collections.Counter(r[1] for r in rows if len(r) == 6)),
           'profile_window_nonempty': sum(bool(r[5]) for r in rows if len(r) == 6)}
    if condition_ids is not None:
        ids = {r[0] for r in rows}
        out['profile_rows_matching_conditions'] = len(ids & condition_ids)
        out['profile_rows_stale'] = len(ids - condition_ids)
        out['conditions_without_profile_row'] = len(condition_ids - ids)
    manifests = {}
    for path in sorted(glob.glob(os.path.join(ROOT, 'data-src/v4*_manifest.json'))):
        m = json.load(open(path, encoding='utf-8'))
        manifests[m['release']] = {k: len(m[k]) for k in ('conditions', 'drugs', 'organisms')}
    out['manifests'] = manifests
    return out


def audit_db(path):
    db = sqlite3.connect(f'file:{path}?mode=ro', uri=True)
    q = lambda sql, a=(): db.execute(sql, a).fetchall()  # noqa: E731
    out = {'entities': {t: n for t, n in q('SELECT type, COUNT(*) FROM entity GROUP BY type')},
           'entities_no_subtitle': {t: n for t, n in q(
               "SELECT type, COUNT(*) FROM entity WHERE subtitle='' GROUP BY type")},
           'entities_no_summary': {t: n for t, n in q(
               "SELECT type, COUNT(*) FROM entity WHERE summary='' GROUP BY type")},
           'sections': q('SELECT COUNT(*) FROM section')[0][0],
           'aliases': {f'{t}/{k}': n for t, k, n in q(
               'SELECT e.type, a.kind, COUNT(*) FROM alias a JOIN entity e ON e.id=a.entity_id '
               'GROUP BY e.type, a.kind')},
           'alias_norm_shared_by_entities': q(
               'SELECT COUNT(*) FROM (SELECT alias_norm FROM alias GROUP BY alias_norm '
               'HAVING COUNT(DISTINCT entity_id) > 1)')[0][0],
           'edges_stored': {f'{r}/{h}': n for r, h, n in q(
               'SELECT rel, how, COUNT(*) FROM edge GROUP BY rel, how')},
           'orphans_no_links': {t: n for t, n in q(
               'SELECT type, COUNT(*) FROM entity e WHERE NOT EXISTS '
               '(SELECT 1 FROM edge WHERE src=e.id OR dst=e.id) GROUP BY type')},
           'facets': {f'{t}/{k}': {'rows': n, 'entities': e, 'values': v} for t, k, n, e, v in q(
               'SELECT e.type, f.kind, COUNT(*), COUNT(DISTINCT f.entity_id), '
               'COUNT(DISTINCT f.value) FROM facet f JOIN entity e ON e.id=f.entity_id '
               'GROUP BY e.type, f.kind')},
           'duplicate_entity_name_norm': q(
               'SELECT type, name_norm, COUNT(*) FROM entity GROUP BY type, name_norm '
               'HAVING COUNT(*) > 1')}
    db.close()
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--db', help='built knowledge.db to audit as well')
    args = ap.parse_args()
    report = {'conditions': audit_conditions(), 'drugs': audit_drugs(),
              'organisms': audit_organisms()}
    condition_ids = None
    if args.db:
        report['db'] = audit_db(args.db)
        db = sqlite3.connect(f'file:{args.db}?mode=ro', uri=True)
        condition_ids = {r[0] for r in db.execute("SELECT id FROM entity WHERE type='CON'")}
        db.close()
    report['profile_manifests'] = audit_profile_and_manifests(condition_ids)
    print(json.dumps(report, indent=1, ensure_ascii=False, sort_keys=True))


if __name__ == '__main__':
    main()
