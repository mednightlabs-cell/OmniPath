#!/usr/bin/env python3
"""Care-path tests: derivation engine (in memory) + database compilation (schema v6/v7).

Part 1 builds a small synthetic entity graph (condition + organisms + drug with dosing), runs
carepath.derive_all() twice and asserts the trees are identical (deterministic), correctly shaped
(phases, gold-standard-first diagnosis, category buckets, complication timing) and fully grounded
(every step carries provenance).

Part 2 compiles the derived trees through build_knowledge.write_paths() into an in-memory SQLite
database with the real path_* DDL and asserts referential integrity, review-status standing and
the path_attr extension row.

Part 3 (integration) validates the shipped assets/knowledge.db: every condition has
a tree, no dangling references, every non-phase step has provenance, schema version = 11.
The database is a build artifact, not committed, so it must be built first
(tools/build_knowledge.py + tools/build_v11.py, as both CI workflows do); a missing
database fails this test instead of skipping it, so the suite can never report green
while the shipped-database checks silently did not run.

Run: python3 tests/test_paths.py
"""
import json, os, sqlite3, sys, unittest, collections

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
sys.path.insert(0, os.path.join(ROOT, 'tools'))

import carepath
from kb_common import norm
import build_knowledge as bk


def synthetic_ents():
    ents = collections.OrderedDict()

    def ent(eid, typ, name, subtitle='', system='', summary=''):
        e = {'id': eid, 'type': typ, 'name': name, 'subtitle': subtitle, 'system': system, 'summary': summary,
             'persp': collections.OrderedDict(), 'sections': [], 'aliases': [], 'facets': [], 'systems': []}
        ents[eid] = e
        return e

    org = ent('ORG:testococcus', 'ORG', 'Testococcus aureus', 'Bacterium', 'infectious', 'A test organism.')
    org['persp']['main'] = 'Overview'

    drg = ent('DRG:testroxime', 'DRG', 'Testroxime', ' — Cephalosporin', '', '')
    drg['persp']['main'] = 'Overview'
    drg['drug_raw'] = {
        'class': 'cephalosporin', 'subclass': '', 'brands': '', 'notes': '', 'moa': '', 'targets': [],
        'indications': [], 'pk': [], 'adverse': [], 'contra': [], 'interactions': [], 'monitoring': [],
        'pregnancy': [],
        'dosing': [{'population': 'Adult', 'formulation': 'Injection vial', 'route': 'IV',
                    'parts': ['1-2 g', 'every 24 h', 'for 10-14 days', 'max 4 g daily'],
                    'source': 'BNF 80'},
                   {'population': 'Child', 'formulation': 'Oral suspension', 'route': 'PO',
                    'parts': ['20 mg/kg', 'in 4 divided doses'], 'source': 'BNFC 2022-2023'}],
    }

    con = ent('CON:testitis', 'CON', 'Testitis', '', 'nervous', 'Inflammation of the test organ.')
    con['persp']['adult'] = 'Adult'
    con['sections'] = [
        ['adult', 'Aetiology', 'Commonly caused by \u27e6ORG:testococcus|Testococcus aureus\u27e7 spreading haematogenously.'],
        ['adult', 'Pathogenesis', 'The organism seeds the tissue and triggers suppurative inflammation with necrosis.'],
        ['adult', 'Clinical features', 'Fever and focal pain develop rapidly.'],
        ['adult', 'Diagnosis', '\u2022 Blood cultures: positive in most cases\n'
                              '• PCR of tissue aspirate: gold standard, diagnosis is confirmed by PCR with sensitivity 95%\n'
                              '• Imaging supports the diagnosis but is not definitive'],
        ['adult', 'Treatment', 'Treat with \u27e6DRG:testroxime|testroxime\u27e7 intravenously as first-line therapy; supportive care with rest.'],
        ['adult', 'Management', 'Management includes drainage of any abscess; supportive measures and monitoring.'],
        ['adult', 'Prognosis', 'Most recover fully; complications such as abscess, septic shock and chronic fibrosis may occur within weeks.'],
        ['adult', 'High-yield note', 'Testitis is a high-yield cause of focal organ inflammation.'],
    ]
    return ents


class DerivationTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.ents = synthetic_ents()
        cls.trees1 = carepath.derive_all(cls.ents, None)
        cls.trees2 = carepath.derive_all(synthetic_ents(), None)

    def test_all_conditions_have_a_tree(self):
        self.assertIn('CON:testitis', self.trees1)
        self.assertGreaterEqual(len(self.trees1['CON:testitis']), 3)

    def test_deterministic(self):
        self.assertEqual(json.dumps(self.trees1, sort_keys=True), json.dumps(self.trees2, sort_keys=True))

    def test_phase_order_is_clinical(self):
        titles = [p['title'] for p in self.trees1['CON:testitis']]
        order = ['Recognise \u00b7 at presentation', 'Diagnose', 'Treat', 'Complications (ordered by onset)', 'Follow-up & prognosis']
        idx = [order.index(t) for t in titles if t in order]
        self.assertEqual(idx, sorted(idx))

    def test_etiology_children_reference_organisms(self):
        rec = next(p for p in self.trees1['CON:testitis'] if p['title'] == 'Recognise \u00b7 at presentation')
        et = next(s for s in rec['steps'] if s['domain'] == 'etiology')
        kids = et.get('steps') or []
        self.assertTrue(kids and kids[0]['ref_entity'] == ['ORG:testococcus'])

    def test_diagnosis_gold_standard_first_with_findings(self):
        diag = next(p for p in self.trees1['CON:testitis'] if p['title'] == 'Diagnose')
        self.assertEqual(diag['steps'][0]['category'], 'gold_standard')
        self.assertTrue(all('gold_standard' not in json.dumps(s) or s['category'] == 'gold_standard'
                            for s in diag['steps'][1:]))
        gold = diag['steps'][0]
        self.assertIn('attrs', gold)          # v7: accuracy figure becomes a generic attribute
        self.assertIn('accuracy', gold['attrs'])

    def test_treatment_categories_with_dose_rows(self):
        tr = next(p for p in self.trees1['CON:testitis'] if p['title'] == 'Treat')
        ab = next(s for s in tr['steps'] if s['category'] == 'antibiotic')
        kids = ab.get('steps') or []
        self.assertTrue(kids)
        doses = kids[0].get('doses') or []
        self.assertTrue(doses)
        d = doses[0]
        self.assertEqual(d['agent_ref'], 'DRG:testroxime')
        self.assertEqual(d['source_tag'], 'BNF 80')
        self.assertEqual(d['dose_min'], 1.0)
        self.assertEqual(d['max_daily'], 4.0)
        self.assertEqual(d['population'], 'adult')

    def test_complications_carry_timing_and_management(self):
        comp = next(p for p in self.trees1['CON:testitis'] if p['title'].startswith('Complications'))
        self.assertTrue(comp['steps'])
        for st in comp['steps']:
            self.assertIn('timing', st)
            self.assertIn('onset_min', st['timing'])
            self.assertIn('unit', st['timing'])
        with_mgmt = [s for s in comp['steps'] if any(c.get('domain') == 'management' for c in s.get('steps') or [])]
        self.assertTrue(with_mgmt)

    def test_every_step_has_provenance(self):
        def walk(st):
            self.assertTrue(st.get('provenance'), f"step without provenance: {st.get('title')}")
            for ch in st.get('steps') or []:
                walk(ch)
        for ph in self.trees1['CON:testitis']:
            for st in ph.get('steps') or []:
                walk(st)

    def test_every_node_has_a_single_line_summary(self):
        """v30: every phase and step carries path_attr key 'summary' (Compare tab main view)."""
        def walk(st):
            s = st.get('summary')
            self.assertTrue(s and s.strip(), f"step without summary: {st.get('title')}")
            self.assertNotIn('\n', s)
            self.assertLessEqual(len(s), carepath.SUMMARY_CAP + 1)
            for ch in st.get('steps') or []:
                walk(ch)
        for ph in self.trees1['CON:testitis']:
            self.assertTrue(ph.get('summary'), f"phase without summary: {ph.get('title')}")
            for st in ph.get('steps') or []:
                walk(st)

    def test_dose_step_summary_carries_agent_route_and_dose(self):
        """Treatment steps summarise to their structured dose payload, not vague prose."""
        tr = next(p for p in self.trees1['CON:testitis'] if p['title'] == 'Treat')
        ab = next(s for s in tr['steps'] if s['category'] == 'antibiotic')
        drug = ab['steps'][0]
        self.assertIn('Testroxime', drug['summary'])
        self.assertIn('IV', drug['summary'])
        self.assertIn('1-2 g', drug['summary'])
        self.assertIn('+1 more dose row', drug['summary'])  # the paediatric row is summarised too

    def test_phase_summary_counts_steps(self):
        tr = next(p for p in self.trees1['CON:testitis'] if p['title'] == 'Treat')
        cnt = lambda st: 1 + sum(cnt(c) for c in st.get('steps') or [])
        n = sum(cnt(s) for s in tr['steps'])
        self.assertTrue(tr['summary'].startswith(f'{n} steps:'))


class CompilationTests(unittest.TestCase):
    """compile the synthetic trees through the real write_paths() into an in-memory database."""

    @classmethod
    def setUpClass(cls):
        cls.trees = carepath.derive_all(synthetic_ents(), None)
        # The path_* subset of the production SCHEMA (same DDL text).
        full = bk.SCHEMA
        start = full.index('CREATE TABLE path_step(')
        end = full.index('CREATE TABLE path_meta') + len('CREATE TABLE path_meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;')
        cls.db = sqlite3.connect(':memory:')
        cls.db.executescript('PRAGMA foreign_keys = ON; ' + full[start:end])
        cls.counts = bk.write_paths(cls.db, cls.trees)
        # write_paths() stamps entity_id onto nested step dicts while compiling (bookkeeping only).
        cls.trees = None

    def test_counts_consistent(self):
        c = self.counts
        self.assertEqual(self.db.execute('SELECT COUNT(*) FROM path_step').fetchone()[0], c['steps'] + c['phases'])
        self.assertEqual(self.db.execute('SELECT COUNT(*) FROM path_source').fetchone()[0], c['sources'])
        self.assertEqual(self.db.execute('SELECT COUNT(*) FROM path_step_dose').fetchone()[0], c['doses'])
        self.assertEqual(self.db.execute('SELECT COUNT(*) FROM path_attr').fetchone()[0], c['attrs'])

    def test_referential_integrity(self):
        q = self.db.execute
        # The synthetic graph has no entity table; integrity against entities is asserted by the
        # production build validator (build_knowledge.validate) and the integration test below.
        orphans = q('SELECT COUNT(*) FROM path_step s WHERE s.parent_id IS NOT NULL AND s.parent_id NOT IN (SELECT id FROM path_step)').fetchone()[0]
        self.assertEqual(orphans, 0)
        unowned = q("SELECT COUNT(*) FROM path_step WHERE kind != 'phase' AND NOT EXISTS (SELECT 1 FROM path_source WHERE step_id = path_step.id)").fetchone()[0]
        self.assertEqual(unowned, 0)

    def test_all_rows_are_drafts_with_provenance(self):
        n_curated = self.db.execute('SELECT COUNT(*) FROM path_step WHERE review_status != 0').fetchone()[0]
        self.assertEqual(n_curated, 0)

    def test_phase_sibling_ordering(self):
        rows = self.db.execute("SELECT timing_sort, parent_id FROM path_step WHERE parent_id IS NULL ORDER BY timing_sort").fetchall()
        self.assertEqual(rows, sorted(rows, key=lambda r: r[0]))

    def test_path_attr_extension(self):
        rows = self.db.execute("SELECT step_id, key, value FROM path_attr").fetchall()
        self.assertTrue(any(k == 'accuracy' and '%' in v for _, k, v in rows))

    def test_summary_attr_for_every_row(self):
        missing = self.db.execute(
            "SELECT COUNT(*) FROM path_step WHERE NOT EXISTS "
            "(SELECT 1 FROM path_attr a WHERE a.step_id = path_step.id AND a.key = 'summary')"
        ).fetchone()[0]
        self.assertEqual(missing, 0)
        self.assertTrue(self.db.execute(
            "SELECT COUNT(*) FROM path_attr WHERE key = 'summary'").fetchone()[0] > 0)


class ShippedDatabaseTests(unittest.TestCase):
    """Integration: the rebuilt asset database. Fails, never skips, when unbuilt."""

    def setUp(self):
        self.db_path = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db')
        self.assertTrue(
            os.path.exists(self.db_path),
            'assets/knowledge.db not built: run tools/build_knowledge.py then '
            'tools/build_v11.py before the Python tests (both CI workflows do)')

    def test_schema_and_coverage(self):
        db = sqlite3.connect(self.db_path)
        q = lambda s: db.execute(s).fetchone()[0]
        self.assertEqual(db.execute('PRAGMA user_version').fetchone()[0], 11)
        self.assertGreater(q("SELECT COUNT(DISTINCT entity_id) FROM path_step WHERE entity_id LIKE 'CON:%'"), 900)
        self.assertEqual(q("SELECT COUNT(*) FROM path_step WHERE entity_id NOT IN (SELECT id FROM entity)"), 0)
        self.assertEqual(q("SELECT COUNT(*) FROM path_step WHERE ref_entity_id IS NOT NULL AND ref_entity_id NOT IN (SELECT id FROM entity)"), 0)
        self.assertEqual(q("SELECT COUNT(*) FROM path_step s WHERE s.parent_id IS NOT NULL AND s.parent_id NOT IN (SELECT id FROM path_step)"), 0)
        self.assertEqual(q("SELECT COUNT(*) FROM path_step WHERE kind != 'phase' AND NOT EXISTS (SELECT 1 FROM path_source WHERE step_id = path_step.id)"), 0)
        self.assertEqual(q("SELECT COUNT(*) FROM path_step WHERE review_status != 0"), 0)
        for dom in ('etiology', 'pathogenesis', 'diagnosis', 'treatment', 'complication', 'followup'):
            self.assertGreater(q(f"SELECT COUNT(*) FROM path_step WHERE domain = '{dom}'"), 0, f'domain {dom} missing')
        self.assertGreater(q('SELECT COUNT(*) FROM path_step_dose'), 0)
        self.assertGreater(q('SELECT COUNT(*) FROM path_source'), 0)
        # v34: step summaries are derived by the app (PathModel.summaryOf), so none are stored.
        # v38: only the gap-fill keys may exist (added / timing_src / role / switch / group)
        # v40 (item 21): confidence scoring adds 'confidence' and 'source_quality' on gap-filled nodes.
        # v49: ranked class expansion adds 'rank' and 'expanded_from_class' provenance attrs.
        self.assertEqual(q("SELECT COUNT(*) FROM path_attr WHERE key NOT IN ('added','timing_src','role','switch','group','confidence','source_quality','rank','expanded_from_class')"), 0)
        # v34: every condition is either graded (severity + timing) or an ungraded concept.
        graded = q("SELECT COUNT(DISTINCT entity_id) FROM facet WHERE kind = 'severity'")
        self.assertEqual(q("SELECT COUNT(*) FROM entity WHERE type = 'CON'") - graded, 55)
        for kind in ('onset', 'urgency', 'course'):
            self.assertEqual(q(f"SELECT COUNT(DISTINCT entity_id) FROM facet WHERE kind = '{kind}'"), graded)
        # a life-threatening condition must call for immediate or urgent treatment
        self.assertEqual(q("SELECT COUNT(*) FROM facet s JOIN facet u ON u.entity_id = s.entity_id AND u.kind = 'urgency' "
                           "WHERE s.kind = 'severity' AND s.value = 'Life-threatening' "
                           "AND u.value NOT LIKE 'Treat immediately%' AND u.value NOT LIKE 'Treat urgently%'"), 0)
        db.close()


if __name__ == '__main__':
    unittest.main(verbosity=2)
