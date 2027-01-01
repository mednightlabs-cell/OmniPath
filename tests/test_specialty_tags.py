"""Phase 1 specialty tagging + Phase 1b block registry (v60).

Unit tests use synthetic in-memory databases and the real committed
data-src/specialty_taxonomy.json; they never touch data-build/ (gitignored)
or the shipped asset. The end-to-end gates (counts vs the Phase 0 recount,
specialty queries on the built v11 DB) run in tools/build_v11.py.
"""
import copy
import json
import os
import sqlite3
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import specialty_tags as st  # noqa: E402

# The 22 k_system ids in the v59 database (data-src ADULT_FILES in
# tools/build_knowledge.py). The taxonomy must cover exactly these.
# v60 Phase 1: the 22 v59 systems + one new system per wired v60
# sub-specialty (20), whose system id is the sub-specialty id.
V59_SYSTEMS = {
    'cardio', 'nervous', 'endocrine', 'female', 'general', 'gi', 'haem',
    'immune', 'male', 'msk', 'renal', 'resp', 'skin', 'paed-general',
    'infectious', 'nutrition', 'rheum', 'psychiatry', 'ent', 'eye',
    'dental', 'emergency',
}
V60_SYSTEMS = V59_SYSTEMS | {
    'palliative-medicine', 'geriatrics', 'developmental-medicine',
    'adolescent-medicine', 'paediatric-oncology', 'neonatology',
    'plastic-surgery', 'breast-surgery', 'neurosurgery', 'vascular-surgery',
    'anaesthesia', 'colorectal-surgery', 'upper-gi-hpb-surgery',
    'paediatric-surgery', 'obstetrics', 'urogynaecology', 'fetal-medicine',
    'reproductive-endocrinology', 'gynae-oncology', 'family-planning',
    'cardiothoracic-surgery',  # Branch 7 flip 2026-12-29 (Yamamoto seq 1754)
    'clinical-genetics',  # Branch 8 flip 2026-12-30 (Yamamoto)
    'paediatric-neurology',  # Branch 2 flip 2026-12-31 (Yamamoto)
    'child-psychiatry',  # Branch 4 flip 2026-12-31 (Yamamoto)
    # Paediatric-emergency branch flip (2026-12-20): the branch's own
    # system id, like every other v60 branch above.
    'paediatric-emergency',
    # Seq 1578 flips (2026-12-28): only paediatric-nephrology adds a
    # system (haematuria primary). The other four are facet-only live
    # branches with systems [] until their part-b records land.
    'paediatric-nephrology',
    'oncology',  # Branch 5 flip 2027-01-02 (Yamamoto)
}


def small_taxonomy():
    """Minimal taxonomy mirroring the real structure, for validation tests."""
    return {
        'version': 1,
        'specialties': [
            {'id': 'internal-medicine', 'label': 'Internal Medicine', 'ord': 1,
             'subspecialties': [
                 {'id': 'cardiology', 'label': 'Cardiology',
                  'systems': ['cardio'], 'ord': 1},
                 {'id': 'gastroenterology', 'label': 'Gastroenterology',
                  'systems': ['gi'], 'ord': 2},
                 {'id': 'nephrology', 'label': 'Nephrology',
                  'systems': ['renal'], 'ord': 3}]},
            {'id': 'surgery', 'label': 'Surgery', 'ord': 2,
             'subspecialties': [
                 {'id': 'emergency-surgery', 'label': 'Emergency Surgery',
                  'systems': ['emergency'], 'ord': 1}]},
            {'id': 'obstetrics-gynaecology', 'label': 'OBS&GYN', 'ord': 3,
             'subspecialties': [
                 {'id': 'obstetrics', 'label': 'Obstetrics', 'systems': [],
                  'ord': 1, 'entities': ['CON:pre-eclampsia']},
                 {'id': 'gynaecology', 'label': 'Gynaecology',
                  'systems': ['female'], 'ord': 2}]},
            {'id': 'cross-cutting', 'label': 'Other', 'ord': 4,
             'subspecialties': [
                 {'id': 'psychiatry', 'label': 'Psychiatry',
                  'systems': ['psychiatry'], 'ord': 1},
                 {'id': 'emergency-medicine', 'label': 'Emergency Medicine',
                  'systems': ['emergency'], 'ord': 2}]},
            # Minimal Paediatrics specialty: the rule branches parent here,
            # so validate_taxonomy must know the specialty id. No live
            # sub-specialties in this fixture (all four are to-build).
            {'id': 'paediatrics', 'label': 'Paediatrics', 'ord': 5,
             'subspecialties': []},
        ],
        'missing_subspecialties': [
            {'id': 'oncology', 'label': 'Oncology', 'specialty': 'internal-medicine',
             'status': 'to-build'},
            # The age+system rule's four branches (spec §3.1): they must be
            # defined here or compute_tags cannot resolve their parent
            # specialty. Parents mirror the real taxonomy.
            {'id': 'paediatric-nephrology', 'label': 'Paediatric Nephrology',
             'specialty': 'paediatrics', 'status': 'to-build'},
            {'id': 'paediatric-neurology', 'label': 'Paediatric Neurology',
             'specialty': 'paediatrics', 'status': 'to-build'},
            {'id': 'paediatric-emergency', 'label': 'Paediatric Emergency',
             'specialty': 'paediatrics', 'status': 'to-build'},
            {'id': 'child-psychiatry', 'label': 'Child Psychiatry',
             'specialty': 'cross-cutting', 'status': 'to-build'}],
        'cross_tags': [
            {'entity_id': 'CON:postpartum-depression', 'subspecialty': 'obstetrics',
             'specialty': 'obstetrics-gynaecology'}],
        'cross_links': [
            {'entities': ['CON:appendicitis', 'CON:acute-appendicitis'],
             'relation': 'same disease, split by age'}],
    }


def small_v7_db():
    """In-memory v7-shaped DB: system / entity / facet tables only."""
    db = sqlite3.connect(':memory:')
    db.execute('CREATE TABLE system(id TEXT, name TEXT, ord INTEGER)')
    db.execute('CREATE TABLE entity(id TEXT, type TEXT, name TEXT, system TEXT)')
    db.execute('CREATE TABLE facet(entity_id TEXT, kind TEXT, value TEXT)')
    systems = [('cardio', 'Cardiovascular', 0), ('gi', 'Gastrointestinal', 1),
               ('renal', 'Renal', 2), ('emergency', 'Emergency', 3),
               ('female', 'Female', 4), ('psychiatry', 'Psychiatry', 5)]
    db.executemany('INSERT INTO system VALUES (?,?,?)', systems)
    entities = [
        ('CON:heart-one', 'CON', 'Heart One', 'cardio'),
        # Post-split the shared heart entity is two single-age twins, as the
        # loader emits them (spec §2): no entity carries both age facets.
        ('CON:heart-shared', 'CON', 'Heart Shared', 'cardio'),
        ('CON:heart-shared-paediatric', 'CON', 'Heart Shared', 'cardio'),
        ('CON:trauma-one', 'CON', 'Trauma One', 'emergency'),
        ('CON:appendicitis', 'CON', 'Appendicitis', 'gi'),
        ('CON:acute-appendicitis', 'CON', 'Acute Appendicitis', 'gi'),
        ('CON:pre-eclampsia', 'CON', 'Pre-eclampsia', 'female'),
        ('CON:postpartum-depression', 'CON', 'Postpartum Depression', 'psychiatry'),
        ('CON:kidney-obstetric', 'CON', 'Obstetric AKI', 'renal'),
        ('CON:no-age', 'CON', 'No Age Facet', 'cardio'),
    ]
    db.executemany('INSERT INTO entity VALUES (?,?,?,?)', entities)
    facets = [
        ('CON:heart-one', 'age', 'Adult'),
        ('CON:heart-shared', 'age', 'Adult'),
        ('CON:heart-shared-paediatric', 'age', 'Paediatric'),
        ('CON:trauma-one', 'age', 'Paediatric'),
        ('CON:appendicitis', 'age', 'Paediatric'),
        ('CON:acute-appendicitis', 'age', 'Adult'),
        ('CON:pre-eclampsia', 'age', 'Adult'),
        ('CON:postpartum-depression', 'age', 'Adult'),
        ('CON:kidney-obstetric', 'age', 'Adult'),
    ]
    db.executemany('INSERT INTO facet VALUES (?,?,?)', facets)
    return db


class TaxonomyValidationTests(unittest.TestCase):
    def test_real_taxonomy_covers_all_v59_systems(self):
        tax = st.load_taxonomy()
        mapped = {}
        for _spec, sub in st._subspecialties(tax):
            for sys_id in sub.get('systems', []):
                mapped.setdefault(sys_id, []).append(sub['id'])
        # Phase 1 wires the 20 v60 sub-specialty systems on top of the v59 set.
        self.assertEqual(set(mapped), V60_SYSTEMS)
        for sys_id, subs in mapped.items():
            if sys_id == 'emergency':
                self.assertEqual(len(subs), 2, 'emergency must map twice by design')
            else:
                self.assertEqual(len(subs), 1, f'system {sys_id} mapped twice')

    def test_real_taxonomy_obstetrics_list_is_28(self):
        tax = st.load_taxonomy()
        for _spec, sub in st._subspecialties(tax):
            if sub['id'] == 'obstetrics':
                self.assertEqual(len(sub['entities']), 28)
                self.assertEqual(len(set(sub['entities'])), 28)
                self.assertIn('CON:obstetric-acute-kidney-injury', sub['entities'])
                self.assertIn('CON:ruptured-ectopic-pregnancy', sub['entities'])

    def test_real_taxonomy_missing_branches_are_to_build(self):
        tax = st.load_taxonomy()
        # 27 at Phase 1; 5 promoted to live by Phase 3 Batch 2 (2026-12-15);
        # 6 more promoted by Phase 3 Batches 3-5 (2026-12-16);
        # 6 more promoted by Phase 3 Batch 6 (2026-12-16);
        # 1 more promoted by Phase 3 Batch 7 (2026-12-16).
        # 1 more promoted by Phase 3 Batch 9 (2026-12-16).
        # 1 more promoted by the paediatric-emergency branch (2026-12-20).
        # 5 more promoted 2026-12-28 (Gotei 13 seq 1578): paediatric-
        # neurology, paediatric-nephrology, child-psychiatry,
        # cardiothoracic-surgery, clinical-genetics.
        # 1 more promoted by Branch 5 (2027-01-02): oncology.
        self.assertEqual(len(tax['missing_subspecialties']), 1)
        for m in tax['missing_subspecialties']:
            self.assertEqual(m['status'], 'to-build')

    def test_batch2_branches_are_live(self):
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        for bid in ('urogynaecology', 'fetal-medicine',
                    'reproductive-endocrinology', 'gynae-oncology',
                    'palliative-medicine'):
            self.assertIn(bid, live)
            self.assertEqual(live[bid].get('status', 'live'), 'live')
        missing = {m['id'] for m in tax['missing_subspecialties']}
        for bid in ('urogynaecology', 'fetal-medicine',
                    'reproductive-endocrinology', 'gynae-oncology',
                    'palliative-medicine'):
            self.assertNotIn(bid, missing)

    def test_batch345_branches_are_live(self):
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        for bid in ('plastic-surgery', 'breast-surgery',
                    'developmental-medicine', 'adolescent-medicine',
                    'geriatrics', 'family-planning'):
            self.assertIn(bid, live)
            self.assertEqual(live[bid].get('status', 'live'), 'live')
        missing = {m['id'] for m in tax['missing_subspecialties']}
        for bid in ('plastic-surgery', 'breast-surgery',
                    'developmental-medicine', 'adolescent-medicine',
                    'geriatrics', 'family-planning'):
            self.assertNotIn(bid, missing)

    def test_batch6_branches_are_live(self):
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        for bid in ('colorectal-surgery', 'anaesthesia',
                    'vascular-surgery', 'neurosurgery',
                    'upper-gi-hpb-surgery', 'paediatric-surgery'):
            self.assertIn(bid, live)
            self.assertEqual(live[bid].get('status', 'live'), 'live')
        missing = {m['id'] for m in tax['missing_subspecialties']}
        for bid in ('colorectal-surgery', 'anaesthesia',
                    'vascular-surgery', 'neurosurgery',
                    'upper-gi-hpb-surgery', 'paediatric-surgery'):
            self.assertNotIn(bid, missing)

    def test_batch7_paediatric_oncology_is_live(self):
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        self.assertIn('paediatric-oncology', live)
        self.assertEqual(live['paediatric-oncology'].get('status', 'live'), 'live')
        missing = {m['id'] for m in tax['missing_subspecialties']}
        self.assertNotIn('paediatric-oncology', missing)

    def test_batch9_neonatology_is_live(self):
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        self.assertIn('neonatology', live)
        self.assertEqual(live['neonatology'].get('status', 'live'), 'live')
        missing = {m['id'] for m in tax['missing_subspecialties']}
        self.assertNotIn('neonatology', missing)

    def test_paediatric_emergency_is_live(self):
        # Paediatric-emergency branch flip (2026-12-20, spec §6.1 step 2):
        # the branch moves out of missing_subspecialties into Paediatrics
        # with status live, its own system id, and the 15 Appendix B frozen
        # exception rows carried on the live entry (not re-staged).
        tax = st.load_taxonomy()
        live = {sub['id']: sub for _spec, sub in st._subspecialties(tax)}
        self.assertIn('paediatric-emergency', live)
        entry = live['paediatric-emergency']
        self.assertEqual(entry.get('status', 'live'), 'live')
        self.assertEqual(entry.get('systems'), ['paediatric-emergency'])
        self.assertEqual(entry.get('ord'), 6)
        self.assertEqual(set(entry.get('entities', [])),
                         st.APPENDIX_B_EXCEPTIONS['paediatric-emergency'])
        self.assertEqual(len(entry.get('entities', [])), 15)
        paeds = next(s for s in tax['specialties'] if s['id'] == 'paediatrics')
        self.assertIn('paediatric-emergency',
                      [s['id'] for s in paeds['subspecialties']])
        missing = {m['id'] for m in tax['missing_subspecialties']}
        self.assertNotIn('paediatric-emergency', missing)

    def test_seq1578_branches_are_live(self):
        # Gotei 13 seq 1578 (2026-12-28, Yamamoto): the five branch
        # mappings go live so the v11 specialty gate passes for branch
        # records; each carries its staged entity list under its taxonomy
        # parent specialty. Only paediatric-nephrology carries its own
        # system id (haematuria primary); the other four are facet-only
        # (systems []) until their part-b records land — an empty
        # k_system fails specialty_systems_uncovered (CI 52304607138).
        tax = st.load_taxonomy()
        live = {sub['id']: (spec_id, sub)
                for spec_id, sub in st._subspecialties(tax)}
        parents = {'paediatric-neurology': 'paediatrics',
                   'paediatric-nephrology': 'paediatrics',
                   'child-psychiatry': 'cross-cutting',
                   'cardiothoracic-surgery': 'surgery',
                   'clinical-genetics': 'internal-medicine'}
        for bid, parent in parents.items():
            spec_id, entry = live[bid]
            self.assertEqual(spec_id, parent)
            self.assertEqual(entry.get('status', 'live'), 'live')
            self.assertEqual(entry.get('systems'),
                             [bid] if bid in ('paediatric-nephrology', 'cardiothoracic-surgery',
                                  'clinical-genetics', 'paediatric-neurology',
                                  'child-psychiatry') else [])
        self.assertEqual(
            set(live['paediatric-neurology'][1].get('entities', [])),
            st.APPENDIX_B_EXCEPTIONS['paediatric-neurology'])
        self.assertEqual(
            set(live['child-psychiatry'][1].get('entities', [])),
            st.APPENDIX_B_EXCEPTIONS['child-psychiatry'])
        missing = {m['id'] for m in tax['missing_subspecialties']}
        self.assertTrue(missing.isdisjoint(parents))

    def test_to_build_branch_system_present_in_db_is_mapped(self):
        # A part-b entity whose primary branch is still to-build carries
        # that branch id as its system (haematuria / paediatric-nephrology,
        # paediatric-emergency branch 2026-12-20): validate_taxonomy must
        # accept the system as mapped when the DB carries it, and stay
        # silent about to-build ids with no system row yet.
        tax = small_taxonomy()
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry',
                                              'paediatric-nephrology'})
        self.assertEqual(problems, [], problems)

    def test_unmapped_system_fails(self):
        tax = small_taxonomy()
        tax['specialties'][0]['subspecialties'] = [
            s for s in tax['specialties'][0]['subspecialties']
            if s['id'] != 'nephrology']
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry'})
        self.assertTrue(any('renal' in p and 'unmapped' in p for p in problems), problems)

    def test_double_mapped_non_emergency_fails(self):
        tax = small_taxonomy()
        tax['specialties'][0]['subspecialties'][0]['systems'] = ['cardio', 'gi']
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry'})
        self.assertTrue(any('gi' in p and 'double' in p.lower() or 'mapped to 2' in p
                            for p in problems), problems)

    def test_emergency_double_mapping_is_allowed(self):
        tax = small_taxonomy()
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry'})
        self.assertEqual(problems, [], problems)

    def test_rule_branch_missing_from_taxonomy_fails(self):
        # A RULE_SYSTEM_TO_SUB branch defined in neither the live taxonomy
        # nor missing_subspecialties is a validation problem — compute_tags
        # must report it, never crash with KeyError on the parent lookup.
        tax = small_taxonomy()
        tax['missing_subspecialties'] = [
            m for m in tax['missing_subspecialties']
            if m['id'] != 'paediatric-emergency']
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry'})
        self.assertTrue(any('paediatric-emergency' in p for p in problems), problems)
        _tags, _report, cproblems = st.compute_tags(tax, small_v7_db())
        self.assertTrue(any('paediatric-emergency' in p for p in cproblems), cproblems)

    def test_obstetrics_list_wrong_size_fails(self):
        tax = small_taxonomy()
        for spec in tax['specialties']:
            for sub in spec['subspecialties']:
                if sub['id'] == 'obstetrics':
                    sub['entities'] = sub['entities'] + sub['entities']
        problems = st.validate_taxonomy(tax, {'cardio', 'gi', 'renal', 'emergency',
                                              'female', 'psychiatry'})
        self.assertTrue(any('obstetrics' in p and 'duplicate' in p for p in problems),
                        problems)


class AgeGroupTests(unittest.TestCase):
    def test_derive_age_group(self):
        self.assertEqual(st.derive_age_group({'Adult'}), 'adult-only')
        self.assertEqual(st.derive_age_group({'Paediatric'}), 'paediatric-only')
        # Post-split there is no 'shared' group (spec §2: derive_age_group
        # loses its shared branch). A two-valued set is a data problem, not
        # a group: compute_tags reports it and returns no tags.
        self.assertIsNone(st.derive_age_group({'Adult', 'Paediatric'}))
        self.assertIsNone(st.derive_age_group(set()))


class TaggingTests(unittest.TestCase):
    def setUp(self):
        self.tax = small_taxonomy()
        self.db = small_v7_db()

    def test_system_mapping_and_age_groups(self):
        tags, report, problems = st.compute_tags(self.tax, self.db)
        # CON:no-age has no age facet, so compute_tags reports a problem;
        # drop it and re-run for the happy-path assertions.
        self.assertTrue(any('CON:no-age' in p for p in problems), problems)
        self.db.execute("DELETE FROM entity WHERE id = 'CON:no-age'")
        tags, report, problems = st.compute_tags(self.tax, self.db)
        self.assertEqual(problems, [], problems)
        self.assertEqual(tags['CON:heart-one']['specialties'], {'internal-medicine'})
        self.assertEqual(tags['CON:heart-one']['subspecialties'], {'cardiology'})
        self.assertEqual(tags['CON:heart-one']['age_group'], 'adult-only')
        self.assertEqual(tags['CON:heart-shared']['age_group'], 'adult-only')
        self.assertEqual(tags['CON:heart-shared-paediatric']['age_group'],
                         'paediatric-only')
        self.assertEqual(report['age_group_totals'],
                         {'adult-only': 6, 'paediatric-only': 3})

    def test_emergency_paediatric_entity_gets_triple_tag(self):
        # sys_map is age-blind, so system 'emergency' still maps to the two
        # live doors (emergency-surgery + emergency-medicine); the age+system
        # rule (spec §3.1/§3.5) adds paediatric-emergency + Paediatrics on top
        # for a paediatric-only entity — the triple-tag, not two specialties.
        self.db.execute("DELETE FROM entity WHERE id = 'CON:no-age'")
        tags, _report, problems = st.compute_tags(self.tax, self.db)
        self.assertEqual(problems, [], problems)
        t = tags['CON:trauma-one']
        self.assertEqual(t['specialties'],
                         {'surgery', 'cross-cutting', 'paediatrics'})
        self.assertEqual(t['subspecialties'],
                         {'emergency-surgery', 'emergency-medicine',
                          'paediatric-emergency'})

    def test_appendicitis_pair_is_kept_not_merged(self):
        self.db.execute("DELETE FROM entity WHERE id = 'CON:no-age'")
        tags, _report, problems = st.compute_tags(self.tax, self.db)
        self.assertEqual(problems, [], problems)
        self.assertIn('CON:appendicitis', tags)
        self.assertIn('CON:acute-appendicitis', tags)
        self.assertNotEqual(tags['CON:appendicitis']['age_group'],
                            tags['CON:acute-appendicitis']['age_group'])
        self.assertEqual(tags['CON:appendicitis']['subspecialties'], {'gastroenterology'})

    def test_obstetrics_frozen_list_and_cross_tag(self):
        self.db.execute("DELETE FROM entity WHERE id = 'CON:no-age'")
        tags, _report, problems = st.compute_tags(self.tax, self.db)
        self.assertEqual(problems, [], problems)
        t = tags['CON:pre-eclampsia']
        self.assertEqual(t['specialties'],
                         {'obstetrics-gynaecology'})
        self.assertEqual(t['subspecialties'], {'gynaecology', 'obstetrics'})
        pp = tags['CON:postpartum-depression']
        self.assertEqual(pp['specialties'],
                         {'cross-cutting', 'obstetrics-gynaecology'})
        self.assertEqual(pp['subspecialties'], {'psychiatry', 'obstetrics'})

    def test_unknown_entity_in_taxonomy_fails(self):
        self.tax['cross_tags'].append(
            {'entity_id': 'CON:does-not-exist', 'subspecialty': 'obstetrics',
             'specialty': 'obstetrics-gynaecology'})
        _tags, _report, problems = st.compute_tags(self.tax, self.db)
        self.assertTrue(any('CON:does-not-exist' in p for p in problems), problems)


class BlockRegistryTests(unittest.TestCase):
    def test_registry_has_all_sixteen_types(self):
        # Phase 3 added 'specialty-scoped' and 'assessment' (must-write-34 /
        # duplicate-handling / pathway-fold scoped blocks).
        self.assertEqual(len(st.BLOCK_TYPES), 16)
        for btype in ('definition', 'aetiology', 'pathophysiology',
                      'clinical-features', 'investigations',
                      'investigation-detail', 'treatment', 'dosing',
                      'procedure', 'monitoring', 'staging', 'red-flags',
                      'follow-up', 'cross-ref', 'specialty-scoped',
                      'assessment'):
            self.assertIn(btype, st.BLOCK_TYPES)
            self.assertIn('label', st.BLOCK_TYPES[btype])
            self.assertIn('fields', st.BLOCK_TYPES[btype])

    def test_register_block_types_writes_seventeen_rows(self):
        d = sqlite3.connect(':memory:')
        d.execute('CREATE TABLE k_field_registry(table_name TEXT, field TEXT, '
                  'vtype TEXT, description TEXT, first_pack_seq INTEGER, '
                  'PRIMARY KEY(table_name, field)) WITHOUT ROWID')
        out = st.register_block_types(d, 1)
        self.assertEqual(out['block_types_registered'], 16)
        self.assertEqual(d.execute('SELECT COUNT(*) FROM k_field_registry').fetchone()[0], 17)
        self.assertEqual(
            d.execute("SELECT COUNT(*) FROM k_field_registry WHERE field LIKE 'attrs.blocks.%'").fetchone()[0], 16)

    def _blocks(self, **over):
        base = [
            {'block_id': 'definition', 'type': 'definition', 'scope': 'core',
             'body': 'What it is.', 'sources': ['BNF 80'], 'review': 'needs-review'},
            {'block_id': 'surgical-approach', 'type': 'procedure', 'scope': 'surgery',
             'body': 'Repair vs replacement.', 'fields': {'approach': ['sternotomy']},
             'sources': ['NICE'], 'review': 'needs-review'},
        ]
        for b in base:
            b.update(over.get(b['block_id'], {}))
        return {'CON:x': base}

    def test_valid_blocks_pass(self):
        self.assertEqual(st.validate_blocks(self._blocks()), [])

    def test_unknown_block_type_fails(self):
        blocks = self._blocks()
        blocks['CON:x'][1]['type'] = 'made-up-type'
        problems = st.validate_blocks(blocks)
        self.assertTrue(any('unknown block type' in p for p in problems), problems)

    def test_identical_view_block_fails(self):
        blocks = self._blocks()
        blocks['CON:x'].append(
            {'block_id': 'definition-surgery', 'type': 'definition',
             'scope': 'surgery', 'body': 'What it is.',
             'sources': ['BNF 80'], 'review': 'needs-review'})
        problems = st.validate_blocks(blocks)
        self.assertTrue(any('identical to the core' in p for p in problems), problems)

    def test_bad_scope_and_review_fail(self):
        blocks = self._blocks()
        blocks['CON:x'][1]['scope'] = 'nowhere'
        blocks['CON:x'][0]['review'] = 'maybe'
        problems = st.validate_blocks(blocks)
        self.assertTrue(any('bad scope' in p for p in problems), problems)
        self.assertTrue(any('bad review value' in p for p in problems), problems)

    def test_wrong_field_shape_fails(self):
        blocks = self._blocks()
        blocks['CON:x'][1]['fields'] = {'approach': 'sternotomy'}  # must be a list
        problems = st.validate_blocks(blocks)
        self.assertTrue(any("field 'approach'" in p for p in problems), problems)

    def test_duplicate_block_id_fails(self):
        blocks = self._blocks()
        blocks['CON:x'][1]['block_id'] = 'definition'
        problems = st.validate_blocks(blocks)
        self.assertTrue(any('duplicate block_id' in p for p in problems), problems)


if __name__ == '__main__':
    unittest.main()
