"""v49 gates: complete drug fields, ARF acceptance structure, clean generation helpers."""
import json
import os
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import carepath  # noqa: E402


def load(*parts):
    with open(os.path.join(ROOT, *parts), encoding='utf-8') as f:
        return json.load(f)


class DrugCompletenessTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.drugs = []
        for _pf in ('pharma.json', 'pharma_2.json', 'pharma_3.json', 'pharma_4.json'):
            cls.drugs.extend(load('data-src', _pf)['drugs'])
        cls.data = {'count': len(cls.drugs)}

    def test_count_includes_condition_mentioned_additions(self):
        self.assertEqual(len(self.drugs), 2000)
        self.assertEqual(self.data['count'], 2000)
        names = {d['generic_name'] for d in self.drugs}
        for name in ('Prednisone', 'Deflazacort', 'Methimazole', 'Diazoxide',
                     'Tolvaptan', 'Nafcillin', 'Palivizumab', 'Isoprenaline',
                     'Canakinumab', 'Alendronate', 'Trientine', 'Zinc acetate'):
            self.assertIn(name, names)

    def test_every_drug_has_every_field(self):
        fields = ('generic_name', 'brands', 'class', 'subclass', 'moa', 'notes', 'pk',
                  'targets', 'indications', 'dosing', 'adverse', 'contra',
                  'interactions', 'monitoring', 'pregnancy', 'references')
        for drug in self.drugs:
            for field in fields:
                self.assertTrue(drug.get(field), (drug['generic_name'], field))

    def test_every_dosing_row_is_structured(self):
        fields = ('population', 'formulation', 'route', 'parts', 'frequency',
                  'duration', 'maximum')
        for drug in self.drugs:
            for row in drug['dosing']:
                for field in fields:
                    self.assertTrue(row.get(field), (drug['generic_name'], field, row))


class CleanTextTests(unittest.TestCase):
    def test_filler_and_braces_are_removed(self):
        text = carepath.clean_clinical_text(
            'Recorded clinical feature: {{Fever}} Listed in the database as used for infection.')
        self.assertNotIn('{{', text)
        self.assertNotIn('}}', text)
        self.assertNotIn('Recorded clinical feature', text)
        self.assertNotIn('Listed in the database', text)
        self.assertIn('Fever', text)

    def test_short_text_is_bounded(self):
        self.assertLessEqual(len(carepath.short_clinical_text('word ' * 200)), 281)


class ArfTests(unittest.TestCase):
    def test_arf_has_specific_ranked_treatments(self):
        arf = load('data-src', 'condition_timeline.json')['CON:acute-rheumatic-fever']
        titles = [x['title'] for x in arf['treat']]
        self.assertTrue(any(t.startswith('1. Eradication: benzathine') for t in titles))
        self.assertTrue(any(t.startswith('2. Eradication: penicillin V') for t in titles))
        self.assertTrue(any(t.startswith('Aspirin') for t in titles))
        self.assertTrue(any('Prednisone' in t for t in titles))
        blob = json.dumps(arf)
        self.assertNotIn('The database says', blob)
        for item in arf['treat']:
            for dose in item.get('doses') or []:
                for field in ('pop', 'route', 'dose', 'freq', 'dur'):
                    self.assertTrue(dose.get(field), (item['title'], field))


if __name__ == '__main__':
    unittest.main()
