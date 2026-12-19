"""v60 Phase 4 Explore UI: taxonomy shape + the new specialty/age-group queries.

The taxonomy-shape tests need no database and always run. The database tests run
against the packaged asset (app/src/main/assets/knowledge.db) and assert structural
properties that hold on any shipped build — the age groups partition every branch,
the frozen obstetrics 28 are all listed, the two emergency doors open the same set —
plus the exact SQL the app's BrowseSpec builds (specialty/subspecialty through
v_facet_resolved, the three age-group derivations from kind='age' facets).

The asset is the v59 build (3,001 conditions) until the Phase 1 build is packaged;
the tests read the condition total from the database and adjust the count
expectations that differ between the builds (obstetrics total, condition total,
age-group and specialty counts). The split build has 4,611 conditions and no
'shared' age group: every condition is adult-only or paediatric-only.
The end-to-end gate (gate_tree_phase4.py) runs these tests against a freshly built
Phase 1 database and records the per-branch counts in the Phase 4 report.
"""
import json
import os
import sqlite3
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TAXONOMY_SRC = os.path.join(ROOT, 'data-src', 'specialty_taxonomy.json')
TAXONOMY_ASSET = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'specialty_taxonomy.json')
ASSET_DB = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db')

# The frozen obstetrics list (Ahmed, 2026-12-15, Goti 13 message 106): no adds,
# removes or moves without a new decision. Mirrored here so a taxonomy edit that
# touches it fails loudly.
FROZEN_OBSTETRICS = [
    'CON:breech-presentation', 'CON:caesarean-scar-pregnancy',
    'CON:cephalopelvic-disproportion', 'CON:chorioamnionitis',
    'CON:defibulation-in-labour', 'CON:eclampsia', 'CON:ectopic-pregnancy',
    'CON:fetal-growth-restriction', 'CON:intrahepatic-cholestasis-of-pregnancy',
    'CON:intrauterine-fetal-death', 'CON:molar-pregnancy', 'CON:multiple-pregnancy',
    'CON:obstetric-anal-sphincter-injury', 'CON:obstetric-fistula',
    'CON:obstructed-labour', 'CON:placenta-accreta-spectrum', 'CON:placenta-praevia',
    'CON:placental-abruption', 'CON:postpartum-endometritis',
    'CON:postpartum-haemorrhage', 'CON:pre-eclampsia', 'CON:preterm-labour',
    'CON:preterm-prelabour-rupture-of-membranes', 'CON:prolonged-labour',
    'CON:pubic-symphysis-diastasis-in-pregnancy', 'CON:retained-placenta',
    'CON:obstetric-acute-kidney-injury', 'CON:ruptured-ectopic-pregnancy',
]

# To-build branches (the ones still missing from the taxonomy): shown as
# "coming in a later update", never as empty lists.
EXPECTED_TO_BUILD = {
    'oncology': 'internal-medicine',
    'clinical-genetics': 'internal-medicine',
    'paediatric-nephrology': 'paediatrics',
    'paediatric-neurology': 'paediatrics',
    'paediatric-emergency': 'paediatrics',
    'general-surgery': 'surgery',
    'cardiothoracic-surgery': 'surgery',
    'child-psychiatry': 'cross-cutting',
}


# To-build branch facet counts on the split build (4,611 conditions): the
# age+system rule + staged frozen lists tag entities to the 8 branches in the
# facet layer (spec §3/§4), so the counts are non-zero there. The UI still
# shows them as "coming in a later update" until each branch flips live
# (spec §6.1); these counts assert the facets, not the UI state.
SPLIT_TO_BUILD_COUNTS = {
    'oncology': 145, 'clinical-genetics': 37, 'paediatric-nephrology': 61,
    'paediatric-neurology': 114, 'paediatric-emergency': 165,
    'general-surgery': 53, 'cardiothoracic-surgery': 37,
    'child-psychiatry': 62,
}


def load_taxonomy():
    with open(TAXONOMY_SRC, encoding='utf-8') as f:
        return json.load(f)


def taxonomy_subspecialties(tax):
    out = {}
    for spec in tax['specialties']:
        for sub in spec.get('subspecialties', []):
            out[sub['id']] = (spec['id'], sub)
    return out


class TestTaxonomyShape(unittest.TestCase):
    def test_asset_is_byte_identical_to_data_src(self):
        with open(TAXONOMY_SRC, 'rb') as f:
            src = f.read()
        with open(TAXONOMY_ASSET, 'rb') as f:
            asset = f.read()
        self.assertEqual(src, asset)

    def test_four_specialties_plus_cross_cutting_in_order(self):
        tax = load_taxonomy()
        self.assertEqual(
            [(s['id'], s['ord']) for s in tax['specialties']],
            [('internal-medicine', 1), ('paediatrics', 2), ('surgery', 3),
             ('obstetrics-gynaecology', 4), ('cross-cutting', 5)])
        main = [s for s in tax['specialties'] if s['id'] != 'cross-cutting']
        self.assertEqual(len(main), 4)

    def test_standalone_cards_are_the_cross_cutting_branches(self):
        tax = load_taxonomy()
        cross = next(s for s in tax['specialties'] if s['id'] == 'cross-cutting')
        self.assertEqual([s['id'] for s in cross['subspecialties']],
                         ['dermatology', 'psychiatry', 'emergency-medicine'])

    def test_subspecialty_ids_unique_and_system_mapping(self):
        tax = load_taxonomy()
        subs = taxonomy_subspecialties(tax)
        seen_systems = {}
        for sub_id, (_, sub) in subs.items():
            self.assertTrue(sub.get('systems'),
                            'live branch %s has no systems' % sub_id)
            for system in sub['systems']:
                if system == 'emergency':
                    continue  # by design in two branches
                self.assertNotIn(system, seen_systems,
                                 'system %s mapped twice' % system)
                seen_systems[system] = sub_id
        # 42 systems: the 22 old ones plus one per v60 subspecialty.
        self.assertEqual(len(seen_systems) + 1, 42)  # +1 for emergency

    def test_to_build_branches(self):
        tax = load_taxonomy()
        missing = {(m['id'], m['specialty']) for m in tax['missing_subspecialties']}
        self.assertEqual(missing, set(EXPECTED_TO_BUILD.items()))
        subs = taxonomy_subspecialties(tax)
        for branch_id in EXPECTED_TO_BUILD:
            self.assertNotIn(branch_id, subs)
        for m in tax['missing_subspecialties']:
            self.assertEqual(m['status'], 'to-build')

    def test_frozen_obstetrics_list_untouched(self):
        tax = load_taxonomy()
        subs = taxonomy_subspecialties(tax)
        _, obs = subs['obstetrics']
        self.assertEqual(obs.get('entities'), FROZEN_OBSTETRICS)
        self.assertEqual(len(obs['entities']), 28)
        self.assertEqual(obs['frozen']['by'], 'Ahmed')
        self.assertEqual(len(set(obs['entities'])), 28)
        self.assertTrue(all(e.startswith('CON:') for e in obs['entities']))


def db_connection():
    return sqlite3.connect('file:%s?mode=ro' % ASSET_DB, uri=True)


def age_group_sql(group):
    """The exact age-group derivation KnowledgeDb.addFilters builds (BrowseSpec.ageGroup)."""
    adult = ("EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id "
             "AND f.kind = 'age' AND f.value = 'Adult')")
    paed = ("EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id "
            "AND f.kind = 'age' AND f.value = 'Paediatric')")
    if group == 'adult-only':
        return '%s AND NOT %s' % (adult, paed)
    if group == 'paediatric-only':
        return '%s AND NOT %s' % (paed, adult)
    return '%s AND %s' % (adult, paed)


class TestExploreQueries(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.db = db_connection()
        cls.con_total = cls.db.execute(
            "SELECT COUNT(*) FROM entity WHERE type = 'CON'").fetchone()[0]
        # The Phase 1 build wires 488 v60 entries (3,489 conditions); the v59 asset has 3,001.
        # The split build has 4,611 conditions (1,122 twin pairs, no shared age group).
        cls.phase1 = cls.con_total == 3489
        cls.split = cls.con_total == 4611
        assert cls.con_total in (3001, 3489, 4611), 'unexpected condition total %d' % cls.con_total

    @classmethod
    def tearDownClass(cls):
        cls.db.close()

    def test_every_condition_has_specialty_subspecialty_and_one_age_group(self):
        db = self.db
        no_specialty = db.execute(
            "SELECT COUNT(*) FROM entity e WHERE e.type = 'CON' AND NOT EXISTS "
            "(SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.id AND f.kind = 'specialty')"
        ).fetchone()[0]
        self.assertEqual(no_specialty, 0)
        no_subspecialty = db.execute(
            "SELECT COUNT(*) FROM entity e WHERE e.type = 'CON' AND NOT EXISTS "
            "(SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.id AND f.kind = 'subspecialty')"
        ).fetchone()[0]
        self.assertEqual(no_subspecialty, 0)
        # Exactly one age group per condition: the three derivations are disjoint
        # and cover every condition.
        counts = {}
        for group in ('adult-only', 'paediatric-only', 'shared'):
            counts[group] = db.execute(
                "SELECT COUNT(*) FROM entity e WHERE e.type = 'CON' AND " + age_group_sql(group)
            ).fetchone()[0]
        self.assertEqual(sum(counts.values()), self.con_total)
        if self.split:
            # No shared group post-split: 2,939 adult-only + 1,672 paediatric-only.
            self.assertEqual(counts, {'adult-only': 2939, 'paediatric-only': 1672,
                                      'shared': 0})
        elif self.phase1:
            self.assertEqual(counts, {'adult-only': 1817, 'paediatric-only': 550,
                                      'shared': 1122})
        else:
            self.assertEqual(counts, {'adult-only': 1451, 'paediatric-only': 439,
                                      'shared': 1111})

    def test_age_groups_partition_every_branch(self):
        db = self.db
        subs = taxonomy_subspecialties(load_taxonomy())
        for sub_id in sorted(subs):
            total = db.execute(
                "SELECT COUNT(DISTINCT e.id) FROM entity e JOIN v_facet_resolved f "
                "ON f.entity_id = e.id AND f.kind = 'subspecialty' AND f.value = ? "
                "WHERE e.type = 'CON'", (sub_id,)).fetchone()[0]
            parts = {}
            for group in ('adult-only', 'paediatric-only', 'shared'):
                parts[group] = db.execute(
                    "SELECT COUNT(DISTINCT e.id) FROM entity e JOIN v_facet_resolved f "
                    "ON f.entity_id = e.id AND f.kind = 'subspecialty' AND f.value = ? "
                    "WHERE e.type = 'CON' AND " + age_group_sql(group), (sub_id,)).fetchone()[0]
            self.assertEqual(sum(parts.values()), total,
                             'branch %s: age groups do not partition' % sub_id)
            if self.phase1 or self.split:
                self.assertGreater(total, 0, 'live branch %s has no topics' % sub_id)
            # On the v59 asset the 19 v60-created live branches are empty —
            # their topics arrive with the Phase 1 build (3,489 conditions).
            # The partition assertion above still holds on both builds.

    def test_specialty_counts_cover_every_condition(self):
        db = self.db
        rows = db.execute(
            "SELECT value, COUNT(DISTINCT entity_id) FROM v_facet_resolved "
            "WHERE kind = 'specialty' GROUP BY value ORDER BY value").fetchall()
        self.assertEqual([r[0] for r in rows],
                         ['cross-cutting', 'internal-medicine',
                          'obstetrics-gynaecology', 'paediatrics', 'surgery'])
        if self.split:
            # Split build (4,611 conditions): twins inherit their system's
            # specialty, so every specialty grows; Paediatrics carries all
            # 1,672 paediatric entities + 19 adult entities whose system is
            # paed-general (pre-existing sys_map behaviour).
            self.assertEqual(dict(rows), {'cross-cutting': 682, 'internal-medicine': 2715,
                                          'obstetrics-gynaecology': 321, 'paediatrics': 1691,
                                          'surgery': 1201})
        elif self.phase1:
            # v60 adds 65 IM + 99 Paediatrics + 166 Surgery + 158 OBS&GYN entries
            # (159 part-b obstetrics-gynaecology entries minus the excluded POI draft,
            # which collides with the old catalogue entry and is held for Soi Fon QA),
            # plus Phase 3's 3 taxonomy cross-tags (ovarian-hyperstimulation-syndrome,
            # overactive-bladder, urge-urinary-incontinence) -> 313 + 3 = 316.
            self.assertEqual(dict(rows), {'cross-cutting': 442, 'internal-medicine': 1964,
                                          'obstetrics-gynaecology': 316, 'paediatrics': 162,
                                          'surgery': 787})
        else:
            self.assertEqual(dict(rows), {'cross-cutting': 442, 'internal-medicine': 1899,
                                          'obstetrics-gynaecology': 155, 'paediatrics': 63,
                                          'surgery': 621})
        # Multi-membership is by design (emergency entities carry two specialties),
        # so the specialty totals overlap and must NOT sum to the condition total.
        self.assertGreater(sum(r[1] for r in rows), self.con_total)

    def test_frozen_obstetrics_28_all_listed(self):
        db = self.db
        listed = {r[0] for r in db.execute(
            "SELECT DISTINCT entity_id FROM v_facet_resolved "
            "WHERE kind = 'subspecialty' AND value = 'obstetrics'")}
        for entity_id in FROZEN_OBSTETRICS:
            self.assertIn(entity_id, listed, '%s missing from Obstetrics' % entity_id)
        # 28 frozen + 4 postpartum cross-tags + (12 v60 obstetrics entries on the Phase 1 build).
        # The split build keeps 44: no v60 obstetrics entry is shared, so no
        # paediatric twin gains the obstetrics facet.
        self.assertEqual(len(listed), 44 if (self.phase1 or self.split) else 32)

    def test_emergency_two_doors_same_topics(self):
        db = self.db
        med = {r[0] for r in db.execute(
            "SELECT DISTINCT entity_id FROM v_facet_resolved "
            "WHERE kind = 'subspecialty' AND value = 'emergency-medicine'")}
        surg = {r[0] for r in db.execute(
            "SELECT DISTINCT entity_id FROM v_facet_resolved "
            "WHERE kind = 'subspecialty' AND value = 'emergency-surgery'")}
        self.assertEqual(med, surg)
        self.assertGreater(len(med), 0)

    def test_specialty_browse_sql_matches_facet_counts(self):
        # The app's browse (specialty filter via v_facet_resolved) and its
        # facetCounts (GROUP BY on v_facet_resolved) must agree, per branch.
        db = self.db
        for sub_id in ('cardiology', 'obstetrics', 'dermatology', 'neonatology'):
            browsed = db.execute(
                "SELECT COUNT(*) FROM entity e WHERE e.type = 'CON' AND EXISTS "
                "(SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.id "
                "AND f.kind = 'subspecialty' AND f.value = ?)", (sub_id,)).fetchone()[0]
            counted = db.execute(
                "SELECT COUNT(DISTINCT e.id) FROM entity e JOIN v_facet_resolved f "
                "ON f.entity_id = e.id AND f.kind = 'subspecialty' "
                "WHERE e.type = 'CON' AND f.value = ?", (sub_id,)).fetchone()[0]
            self.assertEqual(browsed, counted, sub_id)

    def test_to_build_branches_have_staged_topics(self):
        # Pre-split the to-build branches carry no facets. On the split build
        # the age+system rule + staged frozen lists tag entities to them in
        # the facet layer (spec §3/§4) — the UI still hides them until each
        # branch flips live (spec §6.1), but the facets themselves exist.
        db = self.db
        for branch_id in EXPECTED_TO_BUILD:
            n = db.execute(
                "SELECT COUNT(*) FROM v_facet_resolved "
                "WHERE kind = 'subspecialty' AND value = ?", (branch_id,)).fetchone()[0]
            if self.split:
                self.assertEqual(n, SPLIT_TO_BUILD_COUNTS[branch_id],
                                 'to-build branch %s has %d topics, expected %d'
                                 % (branch_id, n, SPLIT_TO_BUILD_COUNTS[branch_id]))
            else:
                self.assertEqual(n, 0, 'to-build branch %s already has topics' % branch_id)


if __name__ == '__main__':
    unittest.main()
