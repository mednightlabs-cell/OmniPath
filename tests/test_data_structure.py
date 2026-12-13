"""Structural invariants over every source record (v48 data audit).

These guard the shape the builders rely on; they deliberately do not assert
clinical correctness. Counts are the 9.10.0 catalogue (1,556 conditions /
2,000 drugs / 405 organisms as entities; condition source records are more
numerous because adult and paediatric records merge into one entity).
"""
import glob
import json
import os
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import facet_normalize as fnorm  # noqa: E402


def load(*parts):
    with open(os.path.join(ROOT, *parts), encoding='utf-8') as f:
        return json.load(f)


class ConditionSourceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.records = []
        for path in sorted(glob.glob(os.path.join(ROOT, 'data-src/json/*.json'))):
            cls.records.extend(load('data-src', 'json', os.path.basename(path)))

    def test_record_counts_and_populations(self):
        self.assertEqual(len(self.records), 4176)
        self.assertEqual(sum(r['population'] == 'adult' for r in self.records), 2600)
        self.assertEqual(sum(r['population'] == 'paediatric' for r in self.records), 1576)

    def test_every_record_has_id_name_and_core_sections(self):
        for r in self.records:
            self.assertTrue(r.get('id') and r.get('name'), r)
            for field in ('pathogenesis', 'clinicalFeatures'):
                self.assertTrue(str(r.get(field) or '').strip(), (r['id'], field))

    def test_filter_kinds_are_the_four_known_kinds(self):
        for r in self.records:
            self.assertLessEqual(set((r.get('filters') or {}).keys()),
                                 {'etiology', 'clinical', 'diagnosis', 'treatment'}, r['id'])
            for values in (r.get('filters') or {}).values():
                self.assertTrue(all(isinstance(v, str) and v.strip() for v in values), r['id'])


class DrugSourceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.drugs = []
        for _pf in ('pharma.json', 'pharma_2.json', 'pharma_3.json', 'pharma_4.json'):
            cls.drugs.extend(load('data-src', _pf)['drugs'])
        cls.data = {'count': len(cls.drugs)}

    def test_counts_and_class_coverage(self):
        self.assertEqual(len(self.drugs), 2000)
        self.assertEqual(self.data['count'], 2000)
        self.assertTrue(all(d['generic_name'] and d['class'] for d in self.drugs))

    def test_subfield_shapes(self):
        for d in self.drugs:
            for item in d['indications']:
                self.assertTrue(item['condition'] and item['population'], d['generic_name'])
            for item in d['dosing']:
                self.assertTrue(item['population'] and item['parts'], d['generic_name'])
            # Structured formulations: every drug carries the field, routes
            # cover its dosing routes, strengths are well-formed when present
            # (empty = not yet curated, never an invented value).
            self.assertTrue(d['formulations'], d['generic_name'])
            # (superset: curation may add available forms not in dosing[])
            self.assertLessEqual({item['route'] for item in d['dosing']},
                                 {f['route'] for f in d['formulations']},
                                 d['generic_name'])
            for f in d['formulations']:
                self.assertTrue(f['form'].strip(), d['generic_name'])
                self.assertIn(f['review_status'], {'needs-review', 'reviewed'},
                              d['generic_name'])
                for s in f['strengths']:
                    self.assertIsInstance(s['amount'], (int, float), d['generic_name'])
                    self.assertGreater(s['amount'], 0, d['generic_name'])
                    self.assertTrue(s['unit'] and s['label'], d['generic_name'])
                    self.assertTrue(s['per_amount'] is None
                                    or isinstance(s['per_amount'], (int, float)),
                                    d['generic_name'])
                    self.assertTrue(s['per_unit'] is None
                                    or isinstance(s['per_unit'], str),
                                    d['generic_name'])
            for col, _text, _sure in d['pk']:
                self.assertIn(col, {'absorption', 'distribution', 'metabolism', 'excretion',
                                    'half_life', 'bioavailability'}, d['generic_name'])


class OrganismSourceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.orgs = load('data-src', 'organisms.json')['organisms']

    def test_counts_types_and_category_labels(self):
        self.assertEqual(len(self.orgs), 405)
        self.assertEqual(len({o['id'] for o in self.orgs}), 405)
        for o in self.orgs:
            self.assertIn(o['pathogenType'], fnorm.ORGANISM_TYPE_LABEL, o['id'])
            # Every category in the data must have a display label + group,
            # including prions / bed bugs, which datasets{} does not declare.
            self.assertIn(o['category'], fnorm.CATEGORY_LABEL, o['id'])
            self.assertTrue(fnorm.category_group(o['pathogenType'], o['category']), o['id'])

    def test_facet_kinds_match_vocabulary(self):
        vocab = load('app', 'src', 'main', 'assets', 'vocabularies.json')['facets']
        for o in self.orgs:
            self.assertLessEqual(set((o.get('facets') or {}).keys()), set(vocab), o['id'])
            for kind, values in (o.get('facets') or {}).items():
                options = {opt['id'] for g in vocab[kind]['groups'] for opt in g['options']}
                self.assertLessEqual(set(values), options, (o['id'], kind))


class ManifestTests(unittest.TestCase):
    def test_manifest_totals(self):
        totals = {'conditions': 0, 'drugs': 0, 'organisms': 0}
        seen = {k: set() for k in totals}
        for name in ('v44_p1_manifest.json', 'v45_manifest.json',
                     'v46_manifest.json', 'v47_manifest.json'):
            m = load('data-src', name)
            for kind in totals:
                ids = [x['entity_id'] for x in m[kind]]
                self.assertEqual(len(ids), len(set(ids)), (name, kind))
                self.assertFalse(seen[kind] & set(ids), (name, kind))
                seen[kind].update(ids)
                totals[kind] += len(ids)
        self.assertEqual(totals, {'conditions': 638, 'drugs': 216, 'organisms': 112})


if __name__ == '__main__':
    unittest.main()
