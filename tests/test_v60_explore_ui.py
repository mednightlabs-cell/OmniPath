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
# "coming in a later update", never as empty lists. Paediatric-emergency
# flipped live on 2026-12-20 (spec §6.1 step 2) and is no longer listed here.
# Five more flipped live 2026-12-28 (Gotei 13 seq 1578): clinical-genetics,
# paediatric-nephrology, paediatric-neurology, cardiothoracic-surgery,
# child-psychiatry.
EXPECTED_TO_BUILD = {
    'general-surgery': 'surgery',
}


# To-build branch facet counts on the split build (4,611 conditions): the
# age+system rule + staged frozen lists tag entities to the 8 branches in the
# facet layer (spec §3/§4), so the counts are non-zero there. The UI still
# shows them as "coming in a later update" until each branch flips live
# (spec §6.1); these counts assert the facets, not the UI state.
# On the paediatric-emergency branch build (4,622 conditions) the branch is
# live at 176 = 165 + 11 new part-b entries, and the other 7 keep these counts.
SPLIT_TO_BUILD_COUNTS = {
    'clinical-genetics': 37, 'paediatric-nephrology': 72,  # 61 + haematuria at the live flip + 10 Branch 3 entries (PR #25)
    'paediatric-neurology': 114, 'paediatric-emergency': 165,
    'general-surgery': 53, 'cardiothoracic-surgery': 37,
    'child-psychiatry': 62,
}

# The paediatric-emergency branch build (4,622 conditions): the live branch
# carries 176 topics and the 11 new part-b entry ids below (10 primary +
# haematuria, primary paediatric-nephrology, second paediatric-emergency).
# The Branch 5 build (4,699 conditions): the live oncology branch carries
# 156 topics = 145 staged entities carried over from missing_subspecialties
# + the 11 new part-b entries below.
ONCOLOGY_LIVE_COUNT = 156
ONCOLOGY_NEW_IDS = [
    'CON:acute-promyelocytic-leukaemia', 'CON:anal-cancer',
    'CON:bone-metastases', 'CON:brain-metastases',
    'CON:carcinoma-of-unknown-primary', 'CON:liver-metastases',
    'CON:neuroendocrine-tumours', 'CON:oligodendroglioma',
    'CON:peripheral-t-cell-lymphoma', 'CON:primary-cns-lymphoma',
    'CON:salivary-gland-tumours',
]

PAEDIATRIC_EMERGENCY_LIVE_COUNT = 176
PAEDIATRIC_EMERGENCY_NEW_IDS = [
    'CON:foreign-body-ingestion', 'CON:clonidine-poisoning',
    'CON:arterial-ischaemic-stroke-in-children', 'CON:severe-dengue',
    'CON:magnet-ingestion', 'CON:cerebral-oedema',
    'CON:hair-tourniquet-syndrome', 'CON:orbital-blowout-fracture',
    'CON:acute-nicotine-poisoning', 'CON:acute-cannabis-toxicity',
    'CON:haematuria',
]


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
                         ['dermatology', 'psychiatry', 'emergency-medicine',
                          'child-psychiatry'])  # live 2026-12-28, seq 1578

    def test_subspecialty_ids_unique_and_system_mapping(self):
        tax = load_taxonomy()
        subs = taxonomy_subspecialties(tax)
        seen_systems = {}
        # Facet-only live branches (2026-12-28, seq 1578): no primary CON
        # carries their id as system_code yet, so systems is [] until
        # their part-b records land (empty k_system would fail
        # specialty_systems_uncovered).
        facet_only = set()  # cardiothoracic Branch 7; clinical-genetics Branch 8; paediatric-neurology Branch 2; child-psychiatry Branch 4
        for sub_id, (_, sub) in subs.items():
            if sub_id in facet_only:
                self.assertEqual(sub.get('systems'), [], sub_id)
                continue
            self.assertTrue(sub.get('systems'),
                            'live branch %s has no systems' % sub_id)
            for system in sub['systems']:
                if system == 'emergency':
                    continue  # by design in two branches
                self.assertNotIn(system, seen_systems,
                                 'system %s mapped twice' % system)
                seen_systems[system] = sub_id
        # 45 systems: the 22 old ones plus one per v60 subspecialty, plus
        # paediatric-emergency (2026-12-20 flip), paediatric-nephrology
        # (2026-12-28 flip; the other four seq-1578 branches are facet-only)
        # and oncology (Branch 5 flip 2027-01-02).
        self.assertEqual(len(seen_systems) + 1, 49)  # +1 for emergency

    def test_to_build_branches(self):
        tax = load_taxonomy()
        missing = {(m['id'], m['specialty']) for m in tax['missing_subspecialties']}
        self.assertEqual(missing, set(EXPECTED_TO_BUILD.items()))
        subs = taxonomy_subspecialties(tax)
        for branch_id in EXPECTED_TO_BUILD:
            self.assertNotIn(branch_id, subs)
        for m in tax['missing_subspecialties']:
            self.assertEqual(m['status'], 'to-build')
        # Paediatric-emergency flipped live (2026-12-20): it is a live
        # subspecialty under Paediatrics, not a missing entry.
        self.assertIn('paediatric-emergency', subs)
        parent, entry = subs['paediatric-emergency']
        self.assertEqual(parent, 'paediatrics')
        self.assertEqual(entry.get('status'), 'live')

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
        # The paediatric-emergency branch build has 4,622 (4,611 + 11 new entries).
        # The Branch 3 build (PR #25) has 4,632 (4,622 + 10 paediatric-nephrology entries).
        cls.phase1 = cls.con_total == 3489
        cls.split = cls.con_total == 4611
        cls.branch3 = cls.con_total == 4632
        cls.branch7 = cls.con_total == 4643
        cls.branch8 = cls.con_total == 4654
        cls.branch2 = cls.con_total == 4666
        cls.branch4 = cls.con_total == 4664
        cls.branch24 = cls.con_total == 4676  # Branch 2 on Branch 4 main (PR #22 update)
        # The Branch 6 build has 4,688 (4,676 + 12 general-surgery entries).
        cls.branch6 = cls.con_total == 4688
        # The Branch 5 build has 4,699 (4,688 + 11 oncology entries).
        cls.branch5 = cls.con_total == 4699
        cls.branch = cls.con_total in (4622, 4632, 4643, 4654, 4664, 4666, 4676, 4688, 4699)
        assert cls.con_total in (3001, 3489, 4611, 4622, 4632, 4643, 4654, 4664, 4666, 4676, 4688, 4699), 'unexpected condition total %d' % cls.con_total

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
        if self.branch:
            # Branch build (4,622 conditions): the 11 new entries are all
            # paediatric, so adult-only stays 2,939 and paediatric-only grows
            # 1,672 -> 1,683. No shared group post-split.
            # Branch 3 build: 10 more paediatric-only entries (1,683 -> 1,693).
            # Branch 6 build: 12 more paediatric-only entries (1,737 -> 1,749).
            # Branch 5 build: 11 more adult-only entries (2,939 -> 2,950);
            # paediatric-only unchanged at 1,749.
            self.assertEqual(counts, {'adult-only': 2950 if self.branch5 else 2939,
                                      'paediatric-only': 1749 if (self.branch6 or self.branch5) else 1737 if self.branch24 else 1727 if self.branch2 else 1725 if self.branch4 else 1715 if self.branch8 else 1704 if self.branch7 else 1693 if self.branch3 else 1683,
                                      'shared': 0})
        elif self.split:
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
            if self.phase1 or self.split or self.branch:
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
        if self.branch:
            # Branch build (4,622 conditions): Paediatrics grows by the 11
            # new entries (all paediatric-only, O3 tag); every other
            # specialty is unchanged from the split build.
            # Branch 5 build: +11 internal-medicine entries (2,726 -> 2,737);
            # every other specialty unchanged from the Branch 6 build.
            self.assertEqual(dict(rows), {'cross-cutting': 692 if (self.branch4 or self.branch24 or self.branch6 or self.branch5) else 682,
                                          'internal-medicine': 2737 if self.branch5 else 2726 if (self.branch8 or self.branch2 or self.branch4 or self.branch24 or self.branch6) else 2715,
                                          'obstetrics-gynaecology': 321,
                                          # Branch 3 build: +10 paediatric entries (1,702 -> 1,712).
                                          # Branch 6 build: +12 paediatric entries (1,756 -> 1,768) and +12 surgery entries (1,212 -> 1,224).
                                          'paediatrics': 1768 if (self.branch6 or self.branch5) else 1756 if self.branch24 else 1746 if self.branch2 else 1744 if self.branch4 else 1734 if self.branch8 else 1723 if self.branch7 else 1712 if self.branch3 else 1702,
                                          'surgery': 1224 if (self.branch6 or self.branch5) else 1212 if (self.branch7 or self.branch8 or self.branch2 or self.branch4 or self.branch24) else 1201})
        elif self.split:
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
        self.assertEqual(len(listed), 44 if (self.phase1 or self.split or self.branch) else 32)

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
        # On the paediatric-emergency branch build the 7 remaining to-build
        # branches keep their staged counts and paediatric-emergency is live
        # at 176 topics, including all 11 new part-b entries.
        db = self.db
        for branch_id in EXPECTED_TO_BUILD:
            n = db.execute(
                "SELECT COUNT(*) FROM v_facet_resolved "
                "WHERE kind = 'subspecialty' AND value = ?", (branch_id,)).fetchone()[0]
            if self.branch or self.split:
                self.assertEqual(n, SPLIT_TO_BUILD_COUNTS[branch_id],
                                 'to-build branch %s has %d topics, expected %d'
                                 % (branch_id, n, SPLIT_TO_BUILD_COUNTS[branch_id]))
            else:
                self.assertEqual(n, 0, 'to-build branch %s already has topics' % branch_id)
        if self.branch:
            live_n = db.execute(
                "SELECT COUNT(*) FROM v_facet_resolved "
                "WHERE kind = 'subspecialty' AND value = 'paediatric-emergency'").fetchone()[0]
            self.assertEqual(live_n, PAEDIATRIC_EMERGENCY_LIVE_COUNT,
                             'live paediatric-emergency has %d topics, expected %d'
                             % (live_n, PAEDIATRIC_EMERGENCY_LIVE_COUNT))
            for eid in PAEDIATRIC_EMERGENCY_NEW_IDS:
                row = db.execute(
                    "SELECT COUNT(*) FROM entity WHERE type = 'CON' AND id = ?",
                    (eid,)).fetchone()[0]
                self.assertEqual(row, 1, 'new entry %s missing from the DB' % eid)
        if self.branch5:
            # Branch 5 (2027-01-02): oncology is live at 156 topics (145
            # staged + 11 new part-b entries), all 11 new entries present.
            oncology_n = db.execute(
                "SELECT COUNT(*) FROM v_facet_resolved "
                "WHERE kind = 'subspecialty' AND value = 'oncology'").fetchone()[0]
            self.assertEqual(oncology_n, ONCOLOGY_LIVE_COUNT,
                             'live oncology has %d topics, expected %d'
                             % (oncology_n, ONCOLOGY_LIVE_COUNT))
            for eid in ONCOLOGY_NEW_IDS:
                row = db.execute(
                    "SELECT COUNT(*) FROM entity WHERE type = 'CON' AND id = ?",
                    (eid,)).fetchone()[0]
                self.assertEqual(row, 1, 'new entry %s missing from the DB' % eid)


if __name__ == '__main__':
    unittest.main()
