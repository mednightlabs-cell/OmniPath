"""v60 Phase 1 integration: wire data-src/v60/part-b/ into the build.

Unit tests use synthetic entities (no full build) plus the real committed
part-b files and taxonomy; the end-to-end gates (entity count 3,489,
validate_blocks 0 problems, determinism) run in tools/build_v11.py and in
the Phase 1 gate script. Nothing here touches data-build/ or the asset.
"""
import json
import os
import re
import sqlite3
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import build_knowledge as bk  # noqa: E402
import carepath  # noqa: E402
import specialty_tags as st  # noqa: E402

PART_B = os.path.join(ROOT, 'data-src', 'v60', 'part-b')
TAXONOMY = os.path.join(ROOT, 'data-src', 'specialty_taxonomy.json')

# The one id collision: POI folds into the old entity (Ahmed, 2026-12-31).
COLLISION_ID = 'CON:premature-ovarian-insufficiency'

# Dose-shaped numbers that are NOT drug doses (diagnostic thresholds),
# found by the Phase 1 dose-pattern scan and allow-listed here so the
# "0 doses invented" gate stays meaningful. The scan regex requires a word
# boundary after the unit, so 'up to 4 gonadotrophin-stimulated cycles'
# (count, not a dose) does not match.
DOSE_PATTERN_ALLOWLIST = {
    'post-void residual >300 ml',
    '\u2265150 ml',
    'above 25 iu/l',
    # Paediatric-emergency branch (2026-12-20): WHO dengue fluid
    # resuscitation in CON:severe-dengue — crystalloid rates (5-10 and
    # 20 mL/kg) and the oliguria urine-output threshold (0.5 mL/kg/hour)
    # are guideline fluid volumes / monitoring thresholds from the WHO
    # Dengue guidelines cited on the blocks, not drug doses. Needs-review
    # drafts: Soi Fon verifies the rates at branch QA.
    'urine output',
    'crystalloid',
    # Branch 6 (2027-01-01): enterocutaneous-fistula output thresholds
    # (under 200 mL/day low, above 500 mL/day high) are fistula-output
    # monitoring thresholds from the cited sources, not drug doses.
    # Needs-review draft: Soi Fon verifies the thresholds at branch QA.
    'measure the output',
}


def part_b_docs():
    docs = {}
    for name in sorted(os.listdir(PART_B)):
        if not name.endswith('.json'):
            continue
        with open(os.path.join(PART_B, name), encoding='utf-8') as f:
            doc = json.load(f)
        docs[doc['id']] = doc
    return docs


class TestDeriveName(unittest.TestCase):
    def test_acronyms_and_small_words(self):
        self.assertEqual(bk.v60_derive_name('CON:chronic-fatigue-me-cfs-in-adolescents'),
                         'Chronic Fatigue ME/CFS in Adolescents')
        self.assertEqual(bk.v60_derive_name('CON:breast-implant-complications-and-bia-alcl'),
                         'Breast Implant Complications and BIA-ALCL')
        self.assertEqual(bk.v60_derive_name('CON:adhd-in-children-assessment-and-management'),
                         'ADHD in Children Assessment and Management')
        self.assertEqual(bk.v60_derive_name('CON:contraception-over-40-and-when-to-stop'),
                         'Contraception Over 40 and When to Stop')
        self.assertEqual(bk.v60_derive_name('CON:y-chromosome-microdeletion'),
                         'Y Chromosome Microdeletion')
        self.assertEqual(bk.v60_derive_name('CON:ivf-and-icsi-overview'),
                         'IVF and ICSI Overview')

    def test_no_duplicate_derived_names(self):
        names = [bk.v60_derive_name(eid) for eid in part_b_docs()]
        self.assertEqual(len(names), len(set(names)))

    def test_heading_map_covers_registered_block_types(self):
        # Every block type the registry knows must have a section heading,
        # so no wired block is ever invisible on the condition page.
        for btype in st.BLOCK_TYPES:
            self.assertIn(btype, bk.V60_BLOCK_HEADINGS)


class TestPartBCollisionHandling(unittest.TestCase):
    def test_only_poi_folds_other_collisions_are_reported(self):
        # Soi Fon PR #41 re-QA condition (seq 1963): the loader fold is
        # restricted to CON:premature-ovarian-insufficiency; any other
        # part-b id collision is reported in id_collisions and skipped,
        # never folded silently into the existing entity.
        other = 'CON:synthetic-collision'
        with tempfile.TemporaryDirectory() as td:
            pdir = os.path.join(td, 'v60', 'part-b')
            os.makedirs(pdir)
            with open(os.path.join(td, 'specialty_taxonomy.json'), 'w',
                      encoding='utf-8') as f:
                json.dump({'specialties': []}, f)
            for doc in ({'id': COLLISION_ID, 'subspecialty': 'repro',
                         'age_group': 'adult', 'blocks': [],
                         'cross_links': []},
                        {'id': other, 'subspecialty': 'repro',
                         'age_group': 'adult', 'blocks': [],
                         'cross_links': [COLLISION_ID]}):
                name = doc['id'].split(':', 1)[1] + '.json'
                with open(os.path.join(pdir, name), 'w',
                          encoding='utf-8') as f:
                    json.dump(doc, f)
            saved_src, saved_ent = bk.SRC, bk.ENT
            bk.SRC = td
            bk.ENT = {COLLISION_ID: {'id': COLLISION_ID,
                                     'name': 'Premature ovarian insufficiency'},
                      other: {'id': other, 'name': 'Existing entry'}}
            try:
                bk.load_v60_part_b()
                rep = bk.REPORT['v60']
                self.assertEqual([f['id'] for f in rep['folded']],
                                 [COLLISION_ID])
                self.assertTrue(bk.ENT[COLLISION_ID]['_v60'])
                self.assertEqual([c['id'] for c in rep['id_collisions']],
                                 [other])
                self.assertEqual(rep['id_collisions'][0]['existing_name'],
                                 'Existing entry')
                self.assertNotIn('_v60', bk.ENT[other])
                self.assertNotIn('_v60_blocks', bk.ENT[other])
                self.assertEqual(rep['wired'], 1)
                # The colliding draft's cross-links stay unwired.
                self.assertEqual(rep['cross_links']['total'], 0)
            finally:
                bk.SRC, bk.ENT = saved_src, saved_ent


class TestPartBData(unittest.TestCase):
    def test_500_files_all_validate(self):
        docs = part_b_docs()
        # 500 + Branch 3's 10 paediatric-nephrology entries (PR #25).
        self.assertEqual(len(docs), 577)  # + Branch 5 11
        problems = st.validate_blocks({eid: doc.get('blocks', [])
                                       for eid, doc in docs.items()})
        self.assertEqual(problems, [])

    def test_only_known_id_collision(self):
        docs = part_b_docs()
        self.assertIn(COLLISION_ID, docs)
        self.assertEqual(len([eid for eid in docs
                              if eid == COLLISION_ID]), 1)

    def test_no_template_markers_and_no_doses(self):
        dose_re = re.compile(r'\d+\s*(mg|mcg|\u00b5g|g|ml|mL|units|IU)\b')
        for eid, doc in part_b_docs().items():
            for b in doc.get('blocks', []):
                body = b.get('body') or ''
                self.assertNotIn('{{', body, eid)
                self.assertNotIn('}}', body, eid)
                for m in dose_re.finditer(body):
                    # The match is a diagnostic threshold only when its
                    # sentence carries an allow-listed phrase (normalised:
                    # narrow no-break spaces / hyphens folded to plain ones).
                    sent = body[max(0, m.start() - 80):m.end() + 80].lower()
                    sent = (sent.replace('\u202f', ' ').replace('\u00a0', ' ')
                            .replace('\u2011', '-').replace('\u2013', '-'))
                    self.assertTrue(
                        any(p in sent for p in DOSE_PATTERN_ALLOWLIST),
                        f'{eid}: unallow-listed dose-shaped number {m.group(0)!r}')

    def test_all_non_cross_ref_blocks_have_sources(self):
        # Every wired block carries its sources, so care-path provenance
        # can cite the block instead of the generic notes. The only
        # sourceless blocks are the 6 Batch 1 fold-pointer cross-ref
        # blocks (sourceless by design: they point at retired folded
        # slugs). The other 6 sourceless cross-ref blocks from Phase 1
        # gained verified NICE sources in Phase 3 (item 3).
        sourceless_cross_ref = 0
        for eid, doc in part_b_docs().items():
            for b in doc.get('blocks', []):
                if b['type'] == 'cross-ref':
                    if not b.get('sources'):
                        sourceless_cross_ref += 1
                    continue
                self.assertIsInstance(b.get('sources'), list, eid)
                self.assertTrue(b['sources'], f'{eid} {b["block_id"]}: no sources')
        self.assertEqual(sourceless_cross_ref, 6)

    def test_subspecialties_are_live_taxonomy_branches(self):
        # A part-b entry's primary subspecialty is a live branch — except
        # a second-branch entry drafted before its primary branch flips:
        # CON:haematuria is primary paediatric-nephrology (still to-build)
        # with paediatric-emergency as its second branch, so to-build
        # branches are allowed here too. The loader registers the system
        # and the facet follows when the primary branch flips live.
        tax = st.load_taxonomy(TAXONOMY)
        live = {sub['id'] for _s, sub in st._subspecialties(tax)
                if sub.get('status', 'live') == 'live'}
        to_build = {m['id'] for m in tax.get('missing_subspecialties', [])}
        for eid, doc in part_b_docs().items():
            self.assertIn(doc.get('subspecialty'), live | to_build, eid)


class TestCrossLinkResolution(unittest.TestCase):
    def test_record_id_targets_resolve_to_single_entities(self):
        # The record-id cross-link targets each map to exactly one
        # source record in exactly one population (checked here against
        # the raw json files, the same rule the loader applies). Phase 3
        # item 2 rewrote 259 slug-form instances to record ids (multi-record
        # entities expand one slug to several ids), so the distinct target
        # count grew from 39 (Phase 1) to 198.
        docs = part_b_docs()
        record_ids = {}
        for name in sorted(os.listdir(os.path.join(ROOT, 'data-src', 'json'))):
            if not name.endswith('.json'):
                continue
            with open(os.path.join(ROOT, 'data-src', 'json', name),
                      encoding='utf-8') as f:
                for r in json.load(f):
                    record_ids.setdefault(r['id'], []).append(
                        (r.get('population', 'adult'), name))
        targets = set()
        for doc in docs.values():
            for t in doc.get('cross_links') or []:
                if not t.startswith('CON:'):
                    targets.add(t)
        self.assertEqual(len(targets), 204)  # + 5 new record-id targets from Branch 5 retargets (CNS35 already targeted)
        for t in sorted(targets):
            self.assertEqual(len(record_ids.get(t, [])), 1, t)
            self.assertEqual(len({p for p, _f in record_ids[t]}), 1, t)

    def test_con_targets_count(self):
        # Instance counts (verified 2026-12-16, updated Phase 3 item 2):
        # 1,404 cross-links total = 970 to part-b ids (including 3 to the
        # collision id CON:premature-ovarian-insufficiency, which resolves
        # to the OLD entity) + 7 to old catalogue ids (the 3 held ambiguous
        # slugs: abdominal-aortic-aneurysm x5, patent-ductus-arteriosus,
        # aortic-dissection) + 427 record-id instances. The 259 rewritten
        # slug instances expanded to 354 record-id instances because
        # multi-record entities write one id per record. Existence of
        # every target in the built DB is gated by the Phase 1 gate script,
        # not here.
        docs = part_b_docs()
        total = to_pb = to_old = rec = 0
        for doc in docs.values():
            for t in doc.get('cross_links') or []:
                total += 1
                if t.startswith('CON:'):
                    if t in docs:
                        to_pb += 1
                    else:
                        to_old += 1
                else:
                    rec += 1
        self.assertEqual(total, 1430)
        self.assertEqual(to_pb, 977)
        self.assertEqual(to_old, 19)
        self.assertEqual(rec, 434)


class TestCarepathConversion(unittest.TestCase):
    def _v60_ent(self, blocks):
        """Synthetic v60 entity with the loader's sidecar shape."""
        ent = {'id': 'CON:test-entry', 'type': 'CON', 'name': 'Test Entry',
               'persp': {'adult': 'Adult'}, 'sections': [], 'aliases': [],
               'facets': [], 'systems': ['family-planning'], '_v60': True,
               '_v60_blocks': []}
        for heading, body, sources in blocks:
            ent['sections'].append(['adult', heading, body])
            ent['_v60_blocks'].append({'heading': heading, 'body': body,
                                       'sources': sources})
        return ent

    def test_presentation_phase_from_clinical_features_and_red_flags(self):
        ent = self._v60_ent([
            ('Clinical features',
             'Intermittent pelvic pain. Dyspareunia affects daily life.',
             ['NICE NG88']),
            ('Red flags',
             'Sudden severe pain with vomiting needs urgent review.',
             ['NICE NG88']),
            ('Treatment', 'Offer analgesia as needed.', ['NICE NG88']),
        ])
        phases = carepath.build_path(ent)
        titles = [p['title'] for p in phases]
        self.assertIn('Presentation', titles)
        pres = phases[titles.index('Presentation')]
        groups = [s['attrs']['group'] for s in pres['steps']]
        self.assertIn('Clinical features', groups)
        self.assertIn('Red flags', groups)
        # Phase order: Presentation sits between Recognise and Diagnose.
        self.assertEqual(titles, ['Presentation', 'Treat'])
        # Provenance cites the block's own source, not the generic notes.
        self.assertEqual(pres['steps'][0]['provenance'][0]['source'], 'NICE NG88')

    def test_no_pathophysiology_phase_without_a_block(self):
        # Ahmed's no-filler rule: no pathophysiology block -> no
        # Pathophysiology stage, and no Complications phase unless the
        # mining finds a grounded cue.
        ent = self._v60_ent([
            ('Definition', 'A condition defined here.', ['NICE NG88']),
            ('Clinical features', 'Mild pain on most days.', ['NICE NG88']),
            ('Follow-up', 'Review in clinic in six weeks.', ['NICE NG88']),
        ])
        phases = carepath.build_path(ent)
        titles = [p['title'] for p in phases]
        self.assertNotIn('Complications (ordered by onset)', titles)
        self.assertIn('Presentation', titles)
        self.assertIn('Follow-up & prognosis', titles)

    def test_old_entity_has_no_presentation_phase(self):
        ent = {'id': 'CON:old-entry', 'type': 'CON', 'name': 'Old Entry',
               'persp': {'adult': 'Adult'}, 'sections': [], 'aliases': [],
               'facets': [], 'systems': ['female']}
        ent['sections'].append(['adult', 'Clinical features',
                                'Mild pain on most days.'])
        phases = carepath.build_path(ent)
        self.assertNotIn('Presentation', [p['title'] for p in phases])

    def test_diagnosis_reads_investigations_heading(self):
        ent = self._v60_ent([
            ('Investigations',
             'The gold standard is laparoscopy. Blood tests are routine.',
             ['NICE NG88']),
        ])
        steps = carepath.diagnosis_steps(
            ent, carepath.perspective_segments(ent), False)
        self.assertTrue(steps)
        self.assertEqual(steps[0]['category'], 'gold_standard')

    def test_followup_reads_follow_up_heading(self):
        ent = self._v60_ent([
            ('Follow-up', 'Review in clinic in six weeks.', ['NICE NG88']),
        ])
        ph = carepath.followup_phase(
            ent, carepath.perspective_segments(ent), False)
        self.assertIsNotNone(ph)
        self.assertEqual(ph['steps'][0]['title'], 'Follow-up')

    def test_diagnosis_cap_10_for_v60_7_for_old(self):
        # Phase 2: v60 Investigations blocks are one-sentence-per-test
        # lists (max 9 segments in part-b); cap 7 drops material sentences
        # in 2 entries, so v60 entries get cap 10. The old catalogue keeps
        # its long-standing cap 7 (75 old entries also exceed 7; raising
        # theirs is a separate decision).
        body = ' '.join(f'Investigation {i} is performed.' for i in range(1, 10))
        ent = self._v60_ent([('Investigations', body, ['NICE NG88'])])
        steps = carepath.diagnosis_steps(
            ent, carepath.perspective_segments(ent), False)
        self.assertEqual(len(steps), 9)
        old = {'id': 'CON:old-entry', 'type': 'CON', 'name': 'Old Entry',
               'persp': {'adult': 'Adult'}, 'sections': [], 'aliases': [],
               'facets': [], 'systems': ['female']}
        old['sections'].append(['adult', 'Diagnosis', body])
        old_steps = carepath.diagnosis_steps(
            old, carepath.perspective_segments(old), False)
        self.assertEqual(len(old_steps), 7)


class TestLinkerOverlap(unittest.TestCase):
    def test_drug_alias_beats_longer_condition_alias(self):
        # v60 Phase 1: 'levonorgestrel intrauterine system' is a condition
        # alias; 'levonorgestrel' is a drug alias. The drug keeps its link
        # at the same span, so the care path keeps its dose child.
        saved_ent, saved_edges, saved_linker = bk.ENT, bk.EDGES, bk.LINKER
        try:
            import collections as _c
            bk.ENT = _c.OrderedDict()
            bk.EDGES = {}
            bk.LINKER = {'index': None, 'dropped': []}
            d = bk.new_entity('DRG:levonorgestrel', 'DRG', 'Levonorgestrel')
            bk.add_alias('DRG:levonorgestrel', 'Levonorgestrel', 'name')
            bk.new_entity('CON:levonorgestrel-intrauterine-system', 'CON',
                          'Levonorgestrel Intrauterine System')
            bk.ENT['CON:levonorgestrel-intrauterine-system']['_v60'] = True
            bk.add_alias('CON:levonorgestrel-intrauterine-system',
                         'Levonorgestrel Intrauterine System', 'name')
            bk.build_linker()
            marked, hits = bk.link_text(
                'Use a levonorgestrel intrauterine system for bleeding.')
            self.assertIn('\u27e6DRG:levonorgestrel|levonorgestrel\u27e7', marked)
            self.assertNotIn('CON:levonorgestrel-intrauterine-system', marked)
            self.assertEqual(hits, ['DRG:levonorgestrel'])
        finally:
            bk.ENT, bk.EDGES, bk.LINKER = saved_ent, saved_edges, saved_linker

    def test_longer_condition_alias_still_wins_without_drug(self):
        # Without a competing drug/class alias, the longest match still
        # wins (e.g. 'hormone replacement therapy' links to the condition).
        saved_ent, saved_edges, saved_linker = bk.ENT, bk.EDGES, bk.LINKER
        try:
            import collections as _c
            bk.ENT = _c.OrderedDict()
            bk.EDGES = {}
            bk.LINKER = {'index': None, 'dropped': []}
            bk.new_entity('CON:hormone-replacement-therapy', 'CON',
                          'Hormone Replacement Therapy')
            bk.ENT['CON:hormone-replacement-therapy']['_v60'] = True
            bk.add_alias('CON:hormone-replacement-therapy',
                         'Hormone Replacement Therapy', 'name')
            bk.build_linker()
            marked, hits = bk.link_text(
                'Excellent with hormone replacement therapy.')
            self.assertIn('\u27e6CON:hormone-replacement-therapy|hormone replacement therapy\u27e7',
                          marked)
            self.assertEqual(hits, ['CON:hormone-replacement-therapy'])
        finally:
            bk.ENT, bk.EDGES, bk.LINKER = saved_ent, saved_edges, saved_linker

    def test_old_overlaps_keep_longest_wins(self):
        # Old-vs-old overlaps are untouched by the v60 rule: the longer
        # condition name still beats the shorter organism name.
        saved_ent, saved_edges, saved_linker = bk.ENT, bk.EDGES, bk.LINKER
        try:
            import collections as _c
            bk.ENT = _c.OrderedDict()
            bk.EDGES = {}
            bk.LINKER = {'index': None, 'dropped': []}
            bk.new_entity('ORG:PLAS001', 'ORG', 'Plasmodium vivax')
            bk.add_alias('ORG:PLAS001', 'Plasmodium vivax', 'name')
            bk.new_entity('CON:plasmodium-vivax-malaria', 'CON',
                          'Plasmodium Vivax Malaria')
            bk.add_alias('CON:plasmodium-vivax-malaria',
                         'Plasmodium vivax malaria', 'name')
            bk.build_linker()
            marked, hits = bk.link_text(
                'Treat Plasmodium vivax malaria promptly.')
            self.assertIn('\u27e6CON:plasmodium-vivax-malaria|Plasmodium vivax malaria\u27e7',
                          marked)
            self.assertEqual(hits, ['CON:plasmodium-vivax-malaria'])
        finally:
            bk.ENT, bk.EDGES, bk.LINKER = saved_ent, saved_edges, saved_linker


class TestSplitSentences(unittest.TestCase):
    def test_visible_length_not_protected_length(self):
        # The <20-char merge rule must measure visible text: a 42-char
        # sentence whose link shrinks it to 19 protected chars must not
        # glue itself to the next sentence (Hashimoto Prognosis, v60 Phase 1).
        body = ('Excellent with \u27e6CON:hormone-replacement-therapy|hormone '
                'replacement therapy\u27e7. There is a small increased risk of '
                'developing primary thyroid B-cell lymphoma.')
        segs = carepath.segments(body)
        self.assertEqual(len(segs), 2)
        self.assertEqual(segs[0]['text'],
                         'Excellent with hormone replacement therapy.')
        self.assertEqual(segs[1]['text'],
                         'There is a small increased risk of developing '
                         'primary thyroid B-cell lymphoma.')


class TestAttrsStorage(unittest.TestCase):
    def test_import_v60_blocks_writes_canonical_attrs(self):
        # Synthetic v11-shaped DB with every part-b entity present: wired
        # ones carry system_code == subspecialty; the POI fold entity
        # keeps its old system 'female' and still wires (fold decision).
        docs = part_b_docs()
        d = sqlite3.connect(':memory:')
        d.execute('CREATE TABLE k_entity(entity_id TEXT PRIMARY KEY, '
                  'system_code TEXT, attrs TEXT)')
        for eid, doc in docs.items():
            system = 'female' if eid == COLLISION_ID else doc['subspecialty']
            d.execute('INSERT INTO k_entity VALUES (?, ?, ?)',
                      (eid, system, '{}'))
        rep = st.import_v60_blocks(d, 1, TAXONOMY)
        # All 577 part-b wire, POI fold included; zero skips.
        self.assertEqual(rep['entities_with_blocks'], 577)
        self.assertEqual(rep['skipped'], [])
        self.assertEqual(rep['problems'], [])
        row = d.execute("SELECT attrs FROM k_entity WHERE entity_id = "
                        "'CON:antenatal-care'").fetchone()[0]
        parsed = json.loads(row)
        self.assertEqual([b['type'] for b in parsed['blocks']],
                         ['definition', 'aetiology', 'clinical-features',
                          'investigations', 'treatment', 'red-flags',
                          'follow-up'])
        # Deterministic: re-import writes byte-identical attrs.
        rep2 = st.import_v60_blocks(d, 1, TAXONOMY)
        row2 = d.execute("SELECT attrs FROM k_entity WHERE entity_id = "
                         "'CON:antenatal-care'").fetchone()[0]
        self.assertEqual(row, row2)
        self.assertEqual(rep2['entities_with_blocks'], 577)
        # validate_blocks_in_db gates the stored blocks.
        d.execute('CREATE TABLE k_field_registry(a TEXT, b TEXT, c TEXT, '
                  'd TEXT, e INT)')
        blocks = st.validate_blocks_in_db(d)
        self.assertEqual(blocks['entities_with_blocks'], 577)
        self.assertEqual(blocks['problems'], [])

    def test_obstetrics_gate_counts_v60(self):
        self.assertEqual(len(st.v60_obstetrics_ids(TAXONOMY)), 12)


class TestPhase3AetiologyExpansions(unittest.TestCase):
    def test_14_expansions_applied_to_base_records(self):
        # Phase 3 item 1: each expansion file's expanded_text replaced the
        # base record's etiology list with a single {{...}}-wrapped item;
        # original_text matched the old list verbatim; 0 doses; all
        # needs-review. The base record is found by the entity's name
        # (build_knowledge derivation, same as the apply script).
        exp_dir = os.path.join(ROOT, 'data-src', 'v60', 'aetiology-expansions')
        files = sorted(n for n in os.listdir(exp_dir) if n.endswith('.json'))
        self.assertEqual(len(files), 14)
        ent, _rmap = _built_entities()
        dose_re = re.compile(r'\d+\s*(mg|mcg|\u00b5g|g|ml|mL|units|IU)\b')
        base = {}
        for name in sorted(os.listdir(os.path.join(ROOT, 'data-src', 'json'))):
            if not name.endswith('.json'):
                continue
            with open(os.path.join(ROOT, 'data-src', 'json', name),
                      encoding='utf-8') as f:
                for r in json.load(f):
                    base[r['id']] = r
        for fname in files:
            with open(os.path.join(exp_dir, fname), encoding='utf-8') as f:
                exp = json.load(f)
            self.assertEqual(exp['block_type'], 'aetiology', fname)
            self.assertEqual(exp['review'], 'needs-review', fname)
            self.assertTrue(exp.get('sources'), fname)
            self.assertEqual(dose_re.findall(exp['expanded_text']), [], fname)
            eid = exp['entity_id']
            self.assertIn(eid, ent, fname)
            recs = [r for r in base.values()
                    if st.mnorm(st.strip_paren(r.get('name') or ''))
                    == st.mnorm(st.strip_paren(ent[eid]['name']))]
            self.assertEqual(len(recs), 1, fname)
            self.assertEqual(recs[0].get('etiology'),
                             ['{{' + exp['expanded_text'] + '}}'], fname)


class TestPhase3CrossLinkRewrite(unittest.TestCase):
    def test_only_held_slugs_remain(self):
        # Phase 3 item 2: 123 slugs rewritten (259 instances -> 354
        # record-id instances). The only catalogue slugs left are the 3
        # held ones whose record ids are ambiguous across populations
        # (Cardio29/Cardio3/Cardio19/Cardio31), so the CON: form — which
        # resolves directly — is kept.
        docs = part_b_docs()
        slugs = sorted({t for doc in docs.values()
                        for t in doc.get('cross_links') or []
                        if t.startswith('CON:') and t not in docs})
        # Branch 7 added held myasthenia-gravis targets; Branch 8 lands
        # Loeys-Dietz (closing that held target) and links it to the old
        # catalogue CON:thoracic-aortic-aneurysm.
        # Branch 5 adds 6 held oncology staged targets: the new records link
        # them in CON: form, which resolves directly to catalogue entities
        # (their part-b records are not built yet).
        self.assertEqual(slugs, ['CON:abdominal-aortic-aneurysm',
                                 'CON:anaplastic-large-cell-lymphoma',
                                 'CON:aortic-dissection',
                                 'CON:carcinoid-tumor',
                                 'CON:diffuse-large-b-cell-lymphoma',
                                 'CON:glioblastoma',
                                 'CON:juvenile-myasthenia-gravis',
                                 'CON:malignant-spinal-cord-compression',
                                 'CON:metastatic-carcinoma',
                                 'CON:myasthenia-gravis',
                                 'CON:patent-ductus-arteriosus',
                                 'CON:thoracic-aortic-aneurysm'])

    def test_female_infertility_rewritten_to_record_id(self):
        docs = part_b_docs()
        self.assertIn('V45-female-infertility',
                      docs['CON:cervical-factor-infertility']['cross_links'])
        self.assertNotIn('CON:female-infertility',
                         docs['CON:cervical-factor-infertility']['cross_links'])

    def test_multi_record_slug_expands_to_all_records(self):
        docs = part_b_docs()
        links = docs['CON:choledocholithiasis-and-bile-duct-clearance-pathway']['cross_links']
        for rid in ('gastro58', 'gastro61', 'GIT29'):
            self.assertIn(rid, links)


class TestPhase3ScopedBlocks(unittest.TestCase):
    def test_registry_has_scoped_types(self):
        for btype in ('specialty-scoped', 'assessment'):
            self.assertIn(btype, st.BLOCK_TYPES)
            self.assertEqual(st.BLOCK_TYPES[btype]['fields'],
                             {'subspecialty': 'text'})

    def test_scope_normalization(self):
        tax = st.load_taxonomy(TAXONOMY)
        # Live branch -> parent specialty.
        self.assertEqual(st._scoped_parent_specialty(tax, 'vascular-surgery'),
                         'surgery')
        self.assertEqual(st._scoped_parent_specialty(tax, 'urogynaecology'),
                         'obstetrics-gynaecology')
        self.assertEqual(st._scoped_parent_specialty(tax, 'anaesthesia'),
                         'surgery')
        # To-build branches -> parent specialty (wire now, promote later).
        self.assertEqual(st._scoped_parent_specialty(tax, 'general-surgery'),
                         'surgery')
        self.assertEqual(st._scoped_parent_specialty(tax, 'cardiothoracic-surgery'),
                         'surgery')
        self.assertIsNone(st._scoped_parent_specialty(tax, 'no-such-branch'))

    def test_labial_adhesions_override(self):
        # must-write-34 README: Paediatric & Adolescent Gynaecology primary
        # / Paediatric Surgery secondary; general-surgery is the worklist
        # bucket only. PAG has no branch id yet, so the block scopes to
        # obstetrics-gynaecology with the live secondary branch in fields.
        self.assertEqual(st._LABIAL_ADHESIONS_SCOPE,
                         ('obstetrics-gynaecology', 'paediatric-surgery'))

    def test_import_v60_scoped_blocks(self):
        # Synthetic v11-shaped DB with every built entity present
        # (canonical_name = entity name, as the v11 build stores it).
        ent, rmap = _built_entities()
        d = sqlite3.connect(':memory:')
        d.execute('CREATE TABLE k_entity(entity_id TEXT PRIMARY KEY, '
                  'type TEXT, system_code TEXT, canonical_name TEXT, attrs TEXT)')
        for eid, e in ent.items():
            d.execute('INSERT INTO k_entity VALUES (?, ?, ?, ?, ?)',
                      (eid, 'CON', '', e['name'], '{}'))
        # A drug-class row shares the overactive-bladder name: host
        # resolution must ignore non-CON rows (the v11 failure this guards).
        d.execute('INSERT INTO k_entity VALUES (?, ?, ?, ?, ?)',
                  ('CLS:overactive-bladder', 'CLS', '', 'Overactive bladder', '{}'))
        rep = st.import_v60_scoped_blocks(d, 1, TAXONOMY)
        self.assertEqual(rep['problems'], [])
        self.assertEqual(rep['skipped'], [])
        self.assertEqual(rep['entities_with_blocks'], 53)
        self.assertEqual(rep['blocks_stored'], 110)

        def attrs(eid):
            return json.loads(d.execute(
                'SELECT attrs FROM k_entity WHERE entity_id = ?',
                (eid,)).fetchone()[0])

        # Must-write host: vascular block + canonical-pair cross-ref.
        buerger = attrs('CON:thromboangiitis-obliterans')
        self.assertEqual(len(buerger['blocks']), 2)
        scoped = [b for b in buerger['blocks']
                  if b['type'] == 'specialty-scoped'][0]
        self.assertEqual(scoped['scope'], 'surgery')
        self.assertEqual(scoped['fields']['subspecialty'], 'vascular-surgery')
        xref = [b for b in buerger['blocks'] if b['type'] == 'cross-ref'][0]
        self.assertEqual(xref['fields']['ref'], 'CON:buerger-disease')
        self.assertEqual(xref['scope'], 'core')
        self.assertEqual(xref['sources'], [])
        # Labial adhesions override.
        labial = attrs(next(iter(rmap['EXP9-labial-adhesions'])))
        self.assertEqual(len(labial['blocks']), 1)
        self.assertEqual(labial['blocks'][0]['scope'], 'obstetrics-gynaecology')
        self.assertEqual(labial['blocks'][0]['fields']['subspecialty'],
                         'paediatric-surgery')
        # Duplicate-handling host: 5 blocks, urogynaecology branch.
        overactive = attrs(next(iter(rmap['V47-overactive-bladder'])))
        self.assertEqual(len(overactive['blocks']), 5)
        self.assertTrue(all(b['scope'] == 'obstetrics-gynaecology'
                            and b['fields']['subspecialty'] == 'urogynaecology'
                            for b in overactive['blocks']))
        # Fetal-family fold host: the 5 duplicate-handling blocks plus the
        # 2 vasomotor blocks (Soi Fon host decision 2026-12-17: host stays
        # CON:menopause, as scoped blocks, needs-review), same
        # family-planning branch as the host's other scoped blocks.
        menopause = attrs('CON:menopause')
        self.assertEqual(len(menopause['blocks']), 7)
        vaso = [b for b in menopause['blocks']
                if b['block_id'].startswith('vasomotor-symptoms-')]
        self.assertEqual(len(vaso), 2)
        self.assertTrue(all(b['scope'] == 'obstetrics-gynaecology'
                            and b['fields']['subspecialty'] == 'family-planning'
                            and b['review'] == 'needs-review'
                            for b in vaso))
        # Reciprocal cross-refs: both myasthenia hosts carry one
        # needs-review pointer block to CON:thymoma (Branch 7 held link).
        for eid in ('CON:myasthenia-gravis',
                    'CON:juvenile-myasthenia-gravis'):
            blocks = attrs(eid)['blocks']
            self.assertEqual(len(blocks), 1, eid)
            self.assertEqual(blocks[0]['type'], 'cross-ref', eid)
            self.assertEqual(blocks[0]['fields']['ref'], 'CON:thymoma', eid)
            self.assertEqual(blocks[0]['review'], 'needs-review', eid)
        # Pathway-fold host: 4 blocks, reproductive-endocrinology branch.
        feminf = attrs(next(iter(rmap['V45-female-infertility'])))
        self.assertEqual(len(feminf['blocks']), 4)
        self.assertTrue(all(b['fields']['subspecialty']
                            == 'reproductive-endocrinology'
                            for b in feminf['blocks']))
        # Acute pancreatitis: the gastro61 must-write block wires to the
        # single merged entity (no cross-ref block needed for this pair).
        pancreatitis = attrs('CON:acute-pancreatitis')
        self.assertEqual(len(pancreatitis['blocks']), 1)
        self.assertEqual(pancreatitis['blocks'][0]['type'], 'specialty-scoped')
        self.assertEqual(pancreatitis['blocks'][0]['fields']['subspecialty'],
                         'upper-gi-hpb-surgery')
        # Deterministic: re-import rewrites byte-identical attrs.
        before = d.execute('SELECT attrs FROM k_entity WHERE entity_id = ?',
                           ('CON:thromboangiitis-obliterans',)).fetchone()[0]
        rep2 = st.import_v60_scoped_blocks(d, 1, TAXONOMY)
        after = d.execute('SELECT attrs FROM k_entity WHERE entity_id = ?',
                          ('CON:thromboangiitis-obliterans',)).fetchone()[0]
        self.assertEqual(before, after)
        self.assertEqual(rep2['entities_with_blocks'], 53)
        self.assertEqual(rep2['blocks_stored'], 110)
        # validate_blocks_in_db gates the stored blocks.
        d.execute('CREATE TABLE k_field_registry(a TEXT, b TEXT, c TEXT, '
                  'd TEXT, e INT)')
        blocks = st.validate_blocks_in_db(d)
        self.assertEqual(blocks['problems'], [])


class TestPhase3CanonicalPairsAndTaxonomy(unittest.TestCase):
    def test_canonical_pairs_file(self):
        ent, _rmap = _built_entities()
        with open(os.path.join(ROOT, 'data-src', 'v60',
                               'canonical-pairs-cross-refs.json'),
                  encoding='utf-8') as f:
            doc = json.load(f)
        self.assertEqual(len(doc['blocks']), 4)
        seen = set()
        for item in doc['blocks']:
            self.assertIn(item['entity_id'], ent)
            b = item['block']
            self.assertEqual(b['type'], 'cross-ref')
            self.assertEqual(b['scope'], 'core')
            self.assertEqual(b['sources'], [])
            self.assertEqual(b['review'], 'needs-review')
            self.assertIn(b['fields']['ref'], ent)
            self.assertNotIn((item['entity_id'], b['block_id']), seen)
            seen.add((item['entity_id'], b['block_id']))
        # Mutual pointers: each pair links both ways.
        refs = {(i['entity_id'], i['block']['fields']['ref'])
                for i in doc['blocks']}
        self.assertIn(('CON:thromboangiitis-obliterans', 'CON:buerger-disease'), refs)
        self.assertIn(('CON:buerger-disease', 'CON:thromboangiitis-obliterans'), refs)
        self.assertIn(('CON:thrombophlebitis-deep-vein-thrombosis',
                       'CON:deep-vein-thrombosis'), refs)
        self.assertIn(('CON:deep-vein-thrombosis',
                       'CON:thrombophlebitis-deep-vein-thrombosis'), refs)

    def test_taxonomy_phase3_entries(self):
        ent, _rmap = _built_entities()
        tax = st.load_taxonomy(TAXONOMY)
        self.assertEqual(len(tax['cross_links']), 3)
        # 7 Phase 3 cross-tags + CON:haematuria, second branch
        # paediatric-emergency (paediatric-emergency branch, 2026-12-20).
        self.assertEqual(len(tax['cross_tags']), 8)
        # The appendicitis DEFAULT entry is untouched.
        self.assertIn({'action': 'keep both entries; author cross-ref blocks '
                                 'linking them in Phase 3',
                       'entities': ['CON:appendicitis', 'CON:acute-appendicitis'],
                       'note': "DEFAULT (pending Ahmed's confirmation): do NOT "
                               'merge. Merging deletes an entity and needs his '
                               'explicit decision.',
                       'relation': 'same disease, split by age (paediatric-only '
                                   'vs adult-only)'},
                      tax['cross_links'])
        for entry in tax['cross_links']:
            for eid in entry['entities']:
                self.assertIn(eid, ent, eid)
        new_tags = [t for t in tax['cross_tags']
                    if t['entity_id'] in ('CON:ovarian-hyperstimulation-syndrome',
                                          'CON:overactive-bladder',
                                          'CON:urge-urinary-incontinence')]
        self.assertEqual(len(new_tags), 3)
        for t in new_tags:
            self.assertIn(t['entity_id'], ent, t['entity_id'])
            self.assertEqual(t['specialty'], 'obstetrics-gynaecology')
        # Both taxonomy copies stay byte-identical.
        with open(TAXONOMY, 'rb') as f:
            data = f.read()
        with open(os.path.join(ROOT, 'app', 'src', 'main', 'assets',
                               'specialty_taxonomy.json'), 'rb') as f:
            asset = f.read()
        self.assertEqual(data, asset)


_BUILT = None


def _built_entities():
    """The built v7 entity map (bk.load_conditions, cached): ENT plus
    RECORD_ID_MAP. Used by the Phase 3 tests to resolve source record ids
    to entities exactly as the build does."""
    global _BUILT
    if _BUILT is None:
        # build_knowledge takes SRC from sys.argv[1] when present, which
        # under unittest is the test module name — point it at data-src.
        bk.SRC = os.path.join(ROOT, 'data-src')
        bk.load_conditions()
        _BUILT = (dict(bk.ENT), {k: set(v) for k, v in bk.RECORD_ID_MAP.items()})
    return _BUILT


if __name__ == '__main__':
    unittest.main()
