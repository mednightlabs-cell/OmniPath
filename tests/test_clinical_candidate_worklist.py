"""v61 Step 2: candidate worklist flags prioritise human review; they never
change a stored category (R-D5) and output is deterministic."""
import os
import sqlite3
import sys
import unittest

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import clinical_candidate_worklist as wl  # noqa: E402


def fresh_db():
    d = sqlite3.connect(':memory:')
    d.executescript("""
        CREATE TABLE path_node_dose(
          dose_id INTEGER PRIMARY KEY, agent_ref TEXT, population TEXT,
          route TEXT, dose_text TEXT, dose_min REAL, dose_max REAL,
          dose_unit TEXT, max_single REAL, max_daily REAL, max_unit TEXT,
          source_tag TEXT, dose_key TEXT);
        CREATE TABLE dose_validation(
          dose_key TEXT PRIMARY KEY, condition_id TEXT, category TEXT
          NOT NULL DEFAULT 'unverified');
    """)
    rows = [
        # child per-kg with cap -> tier 1, parsed candidate
        (1, 'DRG:a', 'child', 'oral', '15mg/kg every 6 hours · Maximum 60mg/kg daily',
         15, None, 'mg', None, 60, 'mg', 'BNFC 2022-2023', 'dose:1', 'CON:x'),
        # adult flat, complete mirror -> tier 4
        (2, 'DRG:b', 'adult', 'oral', '500mg every 8 hours',
         500, None, 'mg', None, None, None, 'BNF 80', 'dose:2', 'CON:y'),
        # incomplete: no amount/unit/route, needs-review tag -> tier 5
        (3, 'DRG:c', 'adult', None, 'consult specialist',
         None, None, None, None, None, None,
         'v44 needs-review reference', 'dose:3', 'CON:z'),
        # neonate, marker in text -> tier 2 (not per-kg)
        (4, 'DRG:d', 'neonate', 'intravenous', '{{5mg once daily}}',
         5, None, 'mg', None, None, None, 'BNF/BNFC/WHO EML (needs-review)',
         'dose:4', 'CON:w'),
    ]
    for r in rows:
        d.execute('INSERT INTO path_node_dose VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)',
                  r[:13])
        d.execute('INSERT INTO dose_validation VALUES (?,?,?)',
                  (r[12], r[13], 'unverified'))
    return d


class WorklistTest(unittest.TestCase):
    def setUp(self):
        self.d = fresh_db()
        self.rows, self.summary = wl.build_worklist(self.d)

    def test_flags_and_tiers(self):
        by_key = {r['dose_key']: r for r in self.rows}
        self.assertEqual(by_key['dose:1']['priority_tier'], 1)
        self.assertIn('parsed_candidate', by_key['dose:1']['candidate_flags'])
        self.assertIn('cap_present', by_key['dose:1']['candidate_flags'])
        self.assertIn('per_kg', by_key['dose:1']['candidate_flags'])
        self.assertEqual(by_key['dose:2']['priority_tier'], 4)
        self.assertEqual(by_key['dose:3']['priority_tier'], 5)
        self.assertIn('incomplete_candidate', by_key['dose:3']['candidate_flags'])
        self.assertIn('route_missing', by_key['dose:3']['candidate_flags'])
        self.assertIn('amount_or_unit_missing', by_key['dose:3']['candidate_flags'])
        self.assertIn('needs_review_source_tag', by_key['dose:3']['candidate_flags'])
        self.assertEqual(by_key['dose:4']['priority_tier'], 2)
        self.assertIn('needs_review_marker', by_key['dose:4']['candidate_flags'])

    def test_order_is_priority_then_dose_key(self):
        self.assertEqual([r['dose_key'] for r in self.rows],
                         ['dose:1', 'dose:4', 'dose:2', 'dose:3'])

    def test_stored_category_never_changes(self):
        self.assertTrue(all(r['stored_category'] == 'unverified'
                            for r in self.rows))
        self.assertEqual(self.summary['stored_category'], {'unverified': 4})
        self.assertEqual(self.summary['promotions'], 0)
        # Building the worklist wrote nothing back.
        self.assertEqual(self.d.execute(
            "SELECT COUNT(*) FROM dose_validation "
            "WHERE category != 'unverified'").fetchone()[0], 0)

    def test_summary_counts(self):
        self.assertEqual(self.summary['total'], 4)
        self.assertEqual(self.summary['candidate_flags']['parsed_candidate'], 3)
        self.assertEqual(self.summary['candidate_flags']['incomplete_candidate'], 1)
        self.assertEqual(self.summary['population'],
                         {'adult': 2, 'child': 1, 'neonate': 1})

    def test_deterministic(self):
        rows2, summary2 = wl.build_worklist(self.d)
        self.assertEqual(self.rows, rows2)
        self.assertEqual(self.summary, summary2)


if __name__ == '__main__':
    unittest.main()
