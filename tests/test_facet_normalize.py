import collections
import os
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import facet_normalize as fnorm  # noqa: E402


class CanonicalMapTests(unittest.TestCase):
    def test_case_and_punctuation_variants_merge_to_most_frequent(self):
        counter = collections.Counter({'Supportive Care': 131, 'Supportive care': 83,
                                       'Ash-leaf Spots': 2, 'Ash-Leaf Spots': 1, 'Fever': 5})
        m = fnorm.canonical_map(counter)
        self.assertEqual(m['Supportive care'], 'Supportive Care')
        self.assertEqual(m['Ash-Leaf Spots'], 'Ash-leaf Spots')
        self.assertEqual(m['Fever'], 'Fever')

    def test_tie_break_is_deterministic(self):
        counter = collections.Counter({'beta blocker': 1, 'Beta-blocker': 1})
        self.assertEqual(fnorm.canonical_map(counter)['beta blocker'], 'Beta-blocker')

    def test_distinct_concepts_do_not_merge(self):
        counter = collections.Counter({'Type 1 diabetes': 3, 'Type 2 diabetes': 3})
        m = fnorm.canonical_map(counter)
        self.assertNotEqual(m['Type 1 diabetes'], m['Type 2 diabetes'])

    def test_class_slug_canonicalisation(self):
        canon = fnorm.canonical_by_slug(
            ['Lipid Modifying Drug', 'Lipid-modifying Drug', 'Lipid-modifying Drug', None, ''])
        self.assertEqual(canon['lipid-modifying-drug'], 'Lipid-modifying Drug')


class OrganismFacetTests(unittest.TestCase):
    def test_category_labels_and_groups(self):
        self.assertEqual(fnorm.CATEGORY_LABEL['Gb-Cocci'], 'Gram-positive cocci')
        self.assertEqual(fnorm.category_group('bacteriology', 'Gn-Bacilli'),
                         'Gram-negative bacteria')
        self.assertEqual(fnorm.category_group('parasitology', 'helminths_Cestodes'), 'Helminths')
        self.assertEqual(fnorm.category_group('virology', 'envelopedRNAViruses'), 'RNA viruses')
        self.assertEqual(fnorm.category_group('mycology', 'Systemic'), 'Fungi')

    def test_derived_resistance_and_replication_facets(self):
        virus = {'pathogenType': 'virology', 'antiviralResistance': [{'drugClass': 'x'}],
                 'facets': {'resistance': ['enzymatic_inactivation', 'target_mutation'],
                            'morphology': ['enveloped']}}
        derived = fnorm.organism_derived_facets(virus)
        self.assertIn(('resistance', 'antiviral_resistance'), derived)
        self.assertIn(('resistance', 'drug_inactivation'), derived)
        self.assertIn(('resistance', 'target_alteration'), derived)
        self.assertIn(('replication', 'obligate_intracellular'), derived)

    def test_no_section_no_derived_resistance(self):
        record = {'pathogenType': 'bacteriology', 'facets': {'morphology': ['dimorphic']}}
        derived = fnorm.organism_derived_facets(record)
        self.assertEqual(derived, [('replication', 'dimorphic_cycle')])


class DrugFacetTests(unittest.TestCase):
    def test_populations(self):
        self.assertEqual(fnorm.populations_in('Adult/Child/Neonate'),
                         {'Adult', 'Child', 'Neonate'})
        self.assertEqual(fnorm.populations_in('Adolescent (12 years and over)'), {'Child'})
        self.assertEqual(fnorm.populations_in(''), set())

    def test_routes(self):
        self.assertEqual(fnorm.route_labels('Modified-release tablet', 'Oral'), ['Oral'])
        self.assertEqual(fnorm.route_labels('Linctus', ''), ['Oral'])
        self.assertEqual(fnorm.route_labels('Implant', ''), ['Implant'])
        self.assertEqual(fnorm.route_labels('Solution for bladder instillation', ''),
                         ['Instillation'])
        self.assertEqual(fnorm.route_labels('Solution', ''), [])


if __name__ == '__main__':
    unittest.main()
