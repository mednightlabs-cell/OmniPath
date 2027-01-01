"""v61 M7 search tests, batch 1 (tasks 1-10; Yamamoto handoff, Pachat Goti 13
seq 1203). Soi Fon QA pending; everything here is needs-review.

What is under test is the shipped search behaviour, replicated in Python
against the built asset database (app/src/main/assets/knowledge.db), following
the pattern of tests/test_v60_explore_ui.py:

* KnowledgeDb.browse() / addFilters() / addTextFilter() / rankExpression()
  (app/src/main/java/com/omnipath/app/data/KnowledgeDb.kt): the query is
  normalised by normalizeSearchText (NFKD, combining marks stripped, lower
  case, non-alphanumerics to spaces -- the mirror of tools/kb_common.py
  ``norm``, which writes name_norm/alias_norm), capped at 12 words, matched
  as a word-prefix FTS5 MATCH ('word*') over entity_fts (name + alias tokens,
  built in tools/build_v11.py) merged with an alias_norm substring LIKE when
  every word is >= 3 chars; if the FTS probe misses entirely, the alias LIKE
  alone is the filter. Ranking tiers: 0 exact name/alias, 1 name prefix,
  2 word prefix inside the name, 3 anything else the filter let through;
  then bm25 (substring-only hits coalesced to 0.0), name length, name_norm,
  id. BrowseSpec filters: types, system (entity.system OR kind='system'
  facet), classId (descendant closure of MEMBER_OF, KnowledgeDb.ClassIndex),
  facet filters (AND across kinds, OR within a kind), specialty/subspecialty
  through v_facet_resolved, ageGroup from kind='age' facets, and deep=true
  switching the FTS table to organism_fts (organism profile text).
* The symptom surface is NOT browse(): it is the differential matcher in
  app/src/main/java/com/omnipath/app/features/Tabs.kt (differentialRows /
  symptomDocs / symptomNorm / symptomPattern), which word-start-matches
  symptom terms against each condition's name, tags, summary and kind=
  'clinical' facets, folding British/American oe/ae spellings. M7-4 tests
  that real surface, and separately records (expectedFailure) that plain
  browse() cannot find conditions by symptom.

knowledge.db is a build artifact (CI: python tools/build_knowledge.py then
python tools/build_v11.py). Quick Check runs the Python suite WITHOUT
building it, so every database test here skips cleanly when the asset is
absent; only the pure normalisation tests always run.

Where current search genuinely cannot do what a task asks (condition
search by causative organism, drug search by class name, the
beta-blocker class hierarchy), the test is unittest.expectedFailure with the
precise gap in its reason, so the gap is documented and the test starts
failing loudly (unexpected success) the day the gap is fixed. Assertions are
never weakened to assert the broken behaviour as correct.
"""
import os
import re
import sqlite3
import unicodedata
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSET_DB = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'knowledge.db')
DB_PRESENT = os.path.exists(ASSET_DB)
SKIP_REASON = ('knowledge.db asset not built (Quick Check does not build it); '
               'build with tools/build_knowledge.py + tools/build_v11.py')

MAX_QUERY_WORDS = 12        # KnowledgeDb.MAX_QUERY_WORDS
MIN_SUBSTRING_WORD = 3      # KnowledgeDb.MIN_SUBSTRING_WORD
MAX_FUZZY_WORDS = 4         # SearchTypo.MAX_FUZZY_WORDS
MAX_FUZZY_RESULTS = 50      # SearchTypo.MAX_FUZZY_RESULTS


def typo_threshold(word_length):
    """Mirror of SearchTypo.typoThreshold: 0 = exact token only."""
    if word_length < 4:
        return 0
    return 1 if word_length <= 6 else 2


def bounded_edit_distance(a, b, max_distance):
    """Mirror of SearchTypo.boundedEditDistance (Damerau, bounded)."""
    if abs(len(a) - len(b)) > max_distance:
        return None
    if a == b:
        return 0
    prev_prev = None
    prev = list(range(len(b) + 1))
    for i in range(1, len(a) + 1):
        cur = [i] + [0] * len(b)
        for j in range(1, len(b) + 1):
            cost = 0 if a[i - 1] == b[j - 1] else 1
            best = min(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            if (i > 1 and j > 1 and a[i - 1] == b[j - 2]
                    and a[i - 2] == b[j - 1]):
                best = min(best, prev_prev[j - 2] + 1)
            cur[j] = best
        if min(cur) > max_distance:
            return None
        prev_prev, prev = prev, cur
    return prev[len(b)] if prev[len(b)] <= max_distance else None


def fuzzy_search_ids(words, token_index, cap=MAX_FUZZY_RESULTS):
    """Mirror of SearchTypo.fuzzySearchIds."""
    if not words or len(words) > MAX_FUZZY_WORDS:
        return []
    # Single exact-vocabulary word is an exact query, never a typo
    # ("prednisone" must not fuzzy-surface prednisolone, distance 2).
    if len(words) == 1 and words[0] in token_index:
        return []
    combined = None
    for word in words:
        threshold = typo_threshold(len(word))
        per_word = {}
        if threshold == 0:
            for entity_id in token_index.get(word, ()):
                per_word[entity_id] = 0
        else:
            for token, ids in token_index.items():
                if abs(len(token) - len(word)) > threshold:
                    continue
                distance = bounded_edit_distance(word, token, threshold)
                if distance is None:
                    continue
                for entity_id in ids:
                    if entity_id not in per_word or distance < per_word[entity_id]:
                        per_word[entity_id] = distance
        if not per_word:
            return []
        if combined is None:
            combined = {i: (d, d) for i, d in per_word.items()}
        else:
            combined = {
                i: (combined[i][0] + d, max(combined[i][1], d))
                for i, d in per_word.items() if i in combined
            }
            if not combined:
                return []
    ranked = sorted(
        ((total, worst, entity_id)
         for entity_id, (total, worst) in combined.items() if total > 0))
    return [entity_id for _, _, entity_id in ranked[:cap]]


def normalize_search_text(s):
    """Mirror of KnowledgeDb.normalizeSearchText (and tools/kb_common.py norm)."""
    decomposed = unicodedata.normalize('NFKD', s)
    without_marks = ''.join(c for c in decomposed if not unicodedata.combining(c))
    return re.sub(r'[^a-z0-9]+', ' ', without_marks.lower()).strip()


class TestNormalizeSearchText(unittest.TestCase):
    """Pure-function mirror checks; these run even without the database."""

    def test_diacritics_fold_to_ascii(self):
        self.assertEqual(normalize_search_text('Ménière'), 'meniere')

    def test_punctuation_and_case(self):
        self.assertEqual(normalize_search_text("Crohn's Disease!"), 'crohn s disease')
        self.assertEqual(normalize_search_text('  ACE-inhibitor '), 'ace inhibitor')

    def test_non_ascii_script_normalises_away(self):
        # Documented in KnowledgeDb.kt: scripts with no ASCII decomposition
        # (e.g. Arabic) normalise away, as they do in the index.
        self.assertEqual(normalize_search_text('السكري'), '')


@unittest.skipUnless(DB_PRESENT, SKIP_REASON)
class SearchDbTestCase(unittest.TestCase):
    """browse()/differential replicas over the shipped asset database."""

    @classmethod
    def setUpClass(cls):
        cls.db = sqlite3.connect('file:%s?mode=ro' % ASSET_DB, uri=True)
        cls._class_closure_cache = {}
        cls._symptom_docs = None
        cls._token_index = None

    @classmethod
    def tearDownClass(cls):
        cls.db.close()

    # -- KnowledgeDb.browse replica -------------------------------------
    def browse(self, text='', types=(), system=None, class_id=None,
               filters=None, specialty=None, subspecialty=None, age_group=None,
               deep=False, limit=500, _fuzzy_ids=None):
        """Returns [(id, name, type), ...] in app order.

        Faithful to KnowledgeDb.browsePage/addFilters/addTextFilter/
        rankExpression, minus sortIds/entityIds (not exercised by M7 1-10)
        and minus the isEmptyQuery short-circuit (a blank, unnarrowed spec
        returns [] in the app; no test here relies on browsing everything).
        """
        clauses, args = [], []
        if types:
            clauses.append('e.type IN (%s)' % ','.join('?' * len(types)))
            args.extend(types)
        if _fuzzy_ids is not None:
            # KnowledgeDb.fuzzySpec: text cleared, ids narrowed, sortIds order.
            clauses.append('e.id IN (%s)' % ','.join('?' * len(_fuzzy_ids)))
            args.extend(_fuzzy_ids)
        words = normalize_search_text(text).split()[:MAX_QUERY_WORDS]
        phrase = ' '.join(words)
        fts_table = 'organism_fts' if deep else 'entity_fts'
        use_fts = False
        match = ''
        if words:
            match = ' '.join(w + '*' for w in words)
            hit = self.db.execute(
                'SELECT 1 FROM %s WHERE %s MATCH ? LIMIT 1' % (fts_table, fts_table),
                (match,)).fetchone()
            alias_substring = '(' + ' AND '.join(
                'e.id IN (SELECT entity_id FROM alias WHERE alias_norm LIKE ?)'
                for _ in words) + ')'
            if hit:
                use_fts = True
                if all(len(w) >= MIN_SUBSTRING_WORD for w in words):
                    clauses.append(
                        '(e.rowid IN (SELECT rowid FROM %s WHERE %s MATCH ?) OR %s)'
                        % (fts_table, fts_table, alias_substring))
                    args.append(match)
                    args.extend('%' + w + '%' for w in words)
                else:
                    clauses.append(
                        'e.rowid IN (SELECT rowid FROM %s WHERE %s MATCH ?)'
                        % (fts_table, fts_table))
                    args.append(match)
            else:
                for w in words:
                    clauses.append(
                        'e.id IN (SELECT entity_id FROM alias WHERE alias_norm LIKE ?)')
                    args.append('%' + w + '%')
        if system is not None:
            clauses.append("(e.system = ? OR e.id IN (SELECT entity_id FROM facet "
                           "WHERE kind = 'system' AND value = ?))")
            args.extend([system, system])
        if specialty is not None:
            clauses.append("EXISTS (SELECT 1 FROM v_facet_resolved f WHERE "
                           "f.entity_id = e.id AND f.kind = 'specialty' AND f.value = ?)")
            args.append(specialty)
        if subspecialty is not None:
            clauses.append("EXISTS (SELECT 1 FROM v_facet_resolved f WHERE "
                           "f.entity_id = e.id AND f.kind = 'subspecialty' AND f.value = ?)")
            args.append(subspecialty)
        if age_group is not None:
            other = 'Paediatric' if age_group == 'Adult' else 'Adult'
            clauses.append(
                "EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id "
                "AND f.kind = 'age' AND f.value = ?) AND NOT EXISTS "
                "(SELECT 1 FROM facet f WHERE f.entity_id = e.id "
                "AND f.kind = 'age' AND f.value = ?)")
            args.extend([age_group, other])
        if class_id is not None:
            drug_ids = sorted(self.class_drugs(class_id))
            if not drug_ids:
                clauses.append('1 = 0')
            else:
                clauses.append('e.id IN (%s)' % ','.join('?' * len(drug_ids)))
                args.extend(drug_ids)
        for kind, values in (filters or {}).items():
            values = sorted(values)
            if not values:
                continue
            clauses.append(
                'EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id '
                'AND f.kind = ? AND f.value IN (%s))' % ','.join('?' * len(values)))
            args.append(kind)
            args.extend(values)
        where = ' AND '.join(clauses) if clauses else '1 = 1'
        if not phrase and _fuzzy_ids:
            order = ('CASE e.id ' + ' '.join(
                'WHEN ? THEN %d' % i for i in range(len(_fuzzy_ids)))
                + ' ELSE %d END, e.name_norm, e.id' % len(_fuzzy_ids))
            args.extend(_fuzzy_ids)
        elif not phrase:
            order = 'e.name_norm, e.id'
        else:
            rank = ('CASE WHEN e.name_norm = ? OR EXISTS (SELECT 1 FROM alias a '
                    'WHERE a.alias_norm = ? AND a.entity_id = e.id) THEN 0 '
                    'WHEN e.name_norm LIKE ? THEN 1 '
                    'WHEN e.name_norm LIKE ? THEN 2 ELSE 3 END')
            args.extend([phrase, phrase, phrase + '%', '% ' + phrase + '%'])
            if use_fts:
                order = ('%s, COALESCE((SELECT bm25(%s) FROM %s WHERE %s MATCH ? '
                         'AND rowid = e.rowid), 0.0), length(e.name), e.name_norm, e.id'
                         % (rank, fts_table, fts_table, fts_table))
                args.append(match)
            else:
                order = '%s, length(e.name), e.name_norm, e.id' % rank
        sql = ('SELECT e.id, e.name, e.type FROM entity e WHERE %s '
               'ORDER BY %s LIMIT %d' % (where, order, limit))
        rows = self.db.execute(sql, args).fetchall()
        if rows or not phrase or deep or _fuzzy_ids is not None:
            return rows
        # KnowledgeDb typo fallback: only on an exact-search miss, re-entering
        # with the same filters so nothing plain search found is reordered.
        fuzzy_ids = fuzzy_search_ids(words, self.token_index())
        if not fuzzy_ids:
            return rows
        return self.browse(
            '', types=types, system=system, class_id=class_id,
            filters=filters, specialty=specialty, subspecialty=subspecialty,
            age_group=age_group, deep=deep, limit=limit, _fuzzy_ids=fuzzy_ids)

    def token_index(self):
        """Mirror of KnowledgeDb.searchTokenIndex (alias + name tokens)."""
        if self._token_index is None:
            index = {}
            pairs = list(self.db.execute(
                'SELECT entity_id, alias_norm FROM alias'))
            pairs += list(self.db.execute('SELECT id, name_norm FROM entity'))
            for entity_id, normalised in pairs:
                for token in (normalised or '').split(' '):
                    if token:
                        index.setdefault(token, set()).add(entity_id)
            self._token_index = index
        return self._token_index

    def ids(self, rows):
        return [r[0] for r in rows]

    def class_drugs(self, class_id):
        """KnowledgeDb.ClassIndex.drugsByClass: descendant closure of MEMBER_OF."""
        if class_id not in self._class_closure_cache:
            children, direct = {}, {}
            for src, dst in self.db.execute(
                    "SELECT src, dst FROM link WHERE rel = 'MEMBER_OF' "
                    "AND dst LIKE 'CLS:%' AND (src LIKE 'DRG:%' OR src LIKE 'CLS:%')"):
                target = direct if src.startswith('DRG:') else children
                target.setdefault(dst, set()).add(src)
            drugs, visited, stack = set(), set(), [class_id]
            while stack:
                current = stack.pop()
                if current in visited:
                    continue
                visited.add(current)
                drugs |= direct.get(current, set())
                stack.extend(children.get(current, ()))
            self._class_closure_cache[class_id] = drugs
        return self._class_closure_cache[class_id]

    # -- Tabs.kt differential (symptom) replica --------------------------
    @staticmethod
    def _symptom_norm(value):
        # Tabs.kt symptomNorm: British/American oe/ae spellings meet.
        return value.lower().replace('oe', 'e').replace('ae', 'e')

    def _symptom_index(self):
        if self._symptom_docs is None:
            docs = []
            # symptomDocs(): browse(CON, 5000) -- alphabetical, capped at 5000.
            for entity_id, name, tags, summary in self.db.execute(
                    "SELECT id, name, tags, summary FROM entity WHERE type = 'CON' "
                    'ORDER BY name_norm, id LIMIT 5000'):
                clinical = ' | '.join(
                    v.lower() for (v,) in self.db.execute(
                        "SELECT value FROM facet WHERE kind = 'clinical' "
                        'AND entity_id = ?', (entity_id,)))
                docs.append((entity_id, name, self._symptom_norm(name),
                             self._symptom_norm(tags or ''),
                             self._symptom_norm(summary or ''),
                             self._symptom_norm(clinical)))
            self._symptom_docs = docs
        return self._symptom_docs

    def differential(self, terms):
        """Tabs.kt differentialRows: returns (ids, matched_all)."""
        patterns = []
        for term in terms:
            words = [w for w in re.split(r'[^a-z0-9]+', self._symptom_norm(term)) if w]
            if words:
                patterns.append(re.compile(
                    r'(?<![a-z0-9])' + r'[^a-z0-9]+'.join(map(re.escape, words))))
        scored = []
        for entity_id, name, name_n, tags, summary, clinical in self._symptom_index():
            matched = score = 0
            for p in patterns:
                in_clinical = bool(p.search(clinical))
                in_name = bool(p.search(name_n))
                in_tags = bool(p.search(tags))
                in_summary = bool(p.search(summary))
                if in_clinical or in_name or in_tags or in_summary:
                    matched += 1
                    score += ((5 if in_name else 0) + (4 if in_clinical else 0)
                              + (3 if in_tags else 0) + (1 if in_summary else 0))
            if matched:
                scored.append((entity_id, name, score, matched))
        best = max((s[3] for s in scored), default=0)
        rows = sorted((s for s in scored if s[3] == best),
                      key=lambda s: (-s[2], s[1]))[:40]
        return [r[0] for r in rows], best == len(patterns)


class TestM7_1AbbreviationsAndAliases(SearchDbTestCase):
    """M7-1: abbreviations and alternative terms (aliases) find the entity."""

    def test_m7_1_abbreviation_copd_ranks_condition_first(self):
        rows = self.browse('COPD')
        self.assertEqual(rows[0][0], 'CON:chronic-obstructive-pulmonary-disease')

    def test_m7_1_short_abbreviation_mi_exact_alias_beats_prefix_drugs(self):
        # 'mi' prefix-matches many drug names (mifepristone, minocycline...);
        # the exact-alias tier (0) must still put myocardial infarction first.
        rows = self.browse('MI')
        self.assertEqual(rows[0][0], 'CON:myocardial-infarction')
        self.assertIn('DRG:minocycline', self.ids(rows))

    def test_m7_1_synonym_heart_attack_finds_only_myocardial_infarction(self):
        self.assertEqual(self.ids(self.browse('heart attack')),
                         ['CON:myocardial-infarction'])

    def test_m7_1_brand_names_find_generic_drugs(self):
        for brand, drug in [('Ventolin', 'DRG:salbutamol'),
                            ('Lasix', 'DRG:furosemide'),
                            ('Panadol', 'DRG:paracetamol'),
                            ('Advil', 'DRG:ibuprofen'),
                            ('Flagyl', 'DRG:metronidazole')]:
            with self.subTest(brand=brand):
                self.assertEqual(self.ids(self.browse(brand)), [drug])

    def test_m7_1_american_name_acetaminophen_finds_paracetamol(self):
        # M8 task 15: curated search aliases (data-src/search_aliases.json)
        # carry the US name and brand for paracetamol.
        self.assertIn('DRG:paracetamol', self.ids(self.browse('acetaminophen')))
        self.assertIn('DRG:paracetamol', self.ids(self.browse('tylenol')))

    def test_m7_1_us_uk_spelling_aliases_find_generic_drugs(self):
        # M8 task 15: US/UK name pairs resolve to the catalogue generic.
        for alias, drug in [('albuterol', 'DRG:salbutamol'),
                            ('frusemide', 'DRG:furosemide'),
                            ('amoxycillin', 'DRG:amoxicillin')]:
            with self.subTest(alias=alias):
                self.assertIn(drug, self.ids(self.browse(alias)))


class TestM7_2MisspelledNames(SearchDbTestCase):
    """M7-2: misspelled names.

    Typo tolerance is a bounded fallback (SearchTypo.kt): it runs only
    when exact prefix/alias search returns nothing, with edit-distance
    budget by word length, so plain results are never flooded or
    reordered and look-alike names do not cross-match. Correct prefix,
    diacritic folding and mid-word substring remain plain-search coverage.
    """

    def test_m7_2_misspelling_asthama_finds_asthma(self):
        # Extra letter, within the distance-1 budget for a 7-char word.
        self.assertIn('CON:asthma', self.ids(self.browse('asthama')))

    def test_m7_2_misspelling_pnuemonia_finds_pneumonia(self):
        # Transposed letters cost 1 under Damerau distance.
        rows = self.browse('pnuemonia', types=['CON'])
        self.assertTrue(any('pneumonia' in r[0] for r in rows))

    def test_m7_2_misspelling_hypertention_finds_hypertension(self):
        # Missing letter mid-word.
        self.assertIn('CON:hypertension', self.ids(self.browse('hypertention')))

    def test_m7_2_misspelling_paracetemol_finds_paracetamol(self):
        # Vowel substitution in a drug name.
        self.assertIn('DRG:paracetamol', self.ids(self.browse('paracetemol')))

    def test_m7_2_misspelling_does_not_cross_match_look_alikes(self):
        # One letter short of prednisolone; prednisone is out of budget,
        # and an exact look-alike query never reaches the fallback.
        rows = self.browse('prednisolon')
        self.assertEqual(rows[0][0], 'DRG:prednisolone')
        self.assertNotIn('DRG:prednisone', self.ids(rows))
        self.assertEqual(self.ids(self.browse('hydralazin')),
                         ['DRG:hydralazine'])

    def test_m7_2_correct_prefix_still_finds_entity(self):
        # The supported near-miss: an unfinished but correct word.
        self.assertEqual(self.browse('asthm')[0][0], 'CON:asthma')

    def test_m7_2_diacritic_spelling_folds(self):
        self.assertEqual(self.ids(self.browse('Ménière')), ['CON:meniere-disease'])
        self.assertEqual(self.ids(self.browse('meniere')), ['CON:meniere-disease'])

    def test_m7_2_midword_substring_finds_antibiotics(self):
        # The alias substring branch (>= 3 chars): 'mycin' is not a word
        # prefix of neomycin/erythromycin-style names but still finds them.
        found = self.ids(self.browse('mycin'))
        self.assertIn('DRG:neomycin', found)
        self.assertIn('DRG:kanamycin', found)


class TestM7_3LookAlikeNames(SearchDbTestCase):
    """M7-3: similar/look-alike names are distinguished; exact query first."""

    def test_m7_3_prednisone_vs_prednisolone(self):
        self.assertEqual(self.ids(self.browse('prednisone')), ['DRG:prednisone'])
        rows = self.browse('prednisolone')
        self.assertEqual(rows[0][0], 'DRG:prednisolone')
        self.assertNotIn('DRG:prednisone', self.ids(rows))

    def test_m7_3_hydralazine_vs_hydroxyzine(self):
        self.assertEqual(self.browse('hydralazine')[0][0], 'DRG:hydralazine')
        self.assertEqual(self.browse('hydroxyzine')[0][0], 'DRG:hydroxyzine')

    def test_m7_3_clonidine_vs_clonazepam(self):
        self.assertEqual(self.browse('clonidine')[0][0], 'DRG:clonidine')
        self.assertEqual(self.ids(self.browse('clonazepam')), ['DRG:clonazepam'])

    def test_m7_3_diabetes_insipidus_not_mellitus(self):
        found = self.ids(self.browse('diabetes insipidus'))
        self.assertEqual(found[0], 'CON:diabetes-insipidus')
        self.assertNotIn('CON:type-1-diabetes-mellitus', found)
        self.assertNotIn('CON:type-2-diabetes-mellitus', found)

    def test_m7_3_hyperthyroidism_not_hypothyroidism(self):
        self.assertEqual(self.browse('hyperthyroidism')[0][0], 'CON:hyperthyroidism')
        hypo = self.ids(self.browse('hypothyroidism'))
        self.assertNotIn('CON:hyperthyroidism', hypo)
        self.assertIn('CON:subclinical-hypothyroidism', hypo)


class TestM7_4SearchBySymptoms(SearchDbTestCase):
    """M7-4: search by symptoms.

    Served by the differential matcher (Tabs.kt), not by browse(): symptom
    terms match kind='clinical' facets / name / tags / summary. The browse
    gap is recorded as expectedFailure below.
    """

    def test_m7_4_chest_pain_differential_includes_acute_coronary_syndrome(self):
        found, matched_all = self.differential(['chest pain'])
        self.assertTrue(matched_all)
        self.assertIn('CON:acute-coronary-syndrome', found)

    def test_m7_4_fever_and_neck_stiffness_rank_meningitis_first_tier(self):
        found, matched_all = self.differential(['fever', 'neck stiffness'])
        self.assertTrue(matched_all)
        self.assertIn('CON:bacterial-meningitis', found)
        self.assertIn('CON:meningococcal-meningitis', found)

    def test_m7_4_us_and_uk_symptom_spellings_match_identically(self):
        # symptomNorm folds oe->e and ae->e on both query and documents.
        self.assertEqual(self.differential(['dyspnea'])[0],
                         self.differential(['dyspnoea'])[0])
        self.assertEqual(self.differential(['hemoptysis'])[0],
                         self.differential(['haemoptysis'])[0])

    def test_m7_4_polyuria_differential_includes_diabetes_insipidus(self):
        found, matched_all = self.differential(['polyuria'])
        self.assertTrue(matched_all)
        self.assertIn('CON:diabetes-insipidus', found)

    @unittest.expectedFailure
    def test_m7_4_plain_browse_by_symptom_finds_condition(self):
        # KNOWN GAP (browse surface): 'chest pain' / 'dyspnoea' are not name
        # or alias tokens, so browse(types=['CON']) returns [] even though
        # myocardial infarction carries clinical facet 'Prolonged Chest
        # Pain'. Only the differential surface answers symptom queries.
        self.assertIn('CON:myocardial-infarction',
                      self.ids(self.browse('chest pain', types=['CON'])))


class TestM7_5SearchByCausativeOrganism(SearchDbTestCase):
    """M7-5: search by causative organism.

    Organisms are found by name (entity_fts), by profile text in deep mode
    (organism_fts, BrowseSpec.deep), and conditions link to their causative
    organism through CAUSED_BY/CAUSES. Searching *conditions* by the
    organism's name does not work unless the condition name contains it;
    that gap is expectedFailure below.
    """

    def test_m7_5_organism_name_finds_organism_first(self):
        rows = self.browse('Plasmodium falciparum')
        self.assertEqual(rows[0][0], 'ORG:PAR010')
        rows = self.browse('Mycobacterium tuberculosis')
        self.assertEqual(rows[0][0], 'ORG:BACT030')

    def test_m7_5_deep_search_matches_organism_profile_text(self):
        # 'anopheles' (the vector) is profile text, not a name/alias token:
        # plain browse finds nothing, deep browse finds the Plasmodium spp.
        self.assertEqual(self.browse('anopheles', types=['ORG']), [])
        found = self.ids(self.browse('anopheles', types=['ORG'], deep=True))
        self.assertIn('ORG:PAR010', found)   # Plasmodium falciparum
        self.assertIn('ORG:PAR011', found)   # Plasmodium vivax

    def test_m7_5_caused_by_link_connects_condition_and_organism(self):
        caused_by = {r[0] for r in self.db.execute(
            "SELECT dst FROM link WHERE src = 'CON:malaria' AND rel = 'CAUSED_BY'")}
        self.assertIn('ORG:PAR010', caused_by)
        causes = {r[0] for r in self.db.execute(
            "SELECT dst FROM link WHERE src = 'ORG:PAR010' AND rel = 'CAUSES'")}
        self.assertIn('CON:malaria', causes)
        self.assertIn('CON:cerebral-malaria', causes)

    @unittest.expectedFailure
    def test_m7_5_condition_search_by_organism_name_finds_malaria(self):
        # KNOWN GAP: browse(types=['CON'], 'plasmodium falciparum') returns
        # [] -- condition names/aliases do not carry the causative organism,
        # and browse does not traverse CAUSED_BY. (It only works when the
        # organism is in the condition name, e.g. 'Staphylococcus aureus
        # Pneumonia'.)
        self.assertIn('CON:malaria', self.ids(
            self.browse('plasmodium falciparum', types=['CON'])))


class TestM7_6SearchByDrugClass(SearchDbTestCase):
    """M7-6: search by drug class.

    The class itself is a searchable CLS entity and class browsing
    (BrowseSpec.classId) lists member drugs through the descendant closure.
    Typing a class name into drug search does not list its drugs (class
    names are not drug name/alias tokens), and the beta-blocker hierarchy
    is incomplete; both gaps are expectedFailure below.
    """

    def test_m7_6_class_name_finds_class_entity_first(self):
        self.assertEqual(self.browse('beta blocker')[0][0], 'CLS:beta-blocker')
        self.assertEqual(self.browse('ace inhibitor')[0][0], 'CLS:ace-inhibitor')
        self.assertEqual(self.ids(self.browse('macrolide')), ['CLS:macrolide'])

    def test_m7_6_class_browsing_lists_exactly_member_drugs(self):
        rows = self.browse('', types=['DRG'], class_id='CLS:macrolide')
        self.assertEqual(set(self.ids(rows)),
                         {'DRG:azithromycin', 'DRG:clarithromycin',
                          'DRG:erythromycin', 'DRG:roxithromycin',
                          'DRG:spiramycin'})

    def test_m7_6_class_closure_includes_subclass_drugs_only(self):
        # Atenolol is a direct member of cardioselective-beta-blocker, a
        # subclass of antihypertensive: closure must include it, and must
        # not leak unrelated drugs.
        rows = self.browse('', types=['DRG'], class_id='CLS:antihypertensive')
        found = set(self.ids(rows))
        self.assertIn('DRG:atenolol', found)
        self.assertNotIn('DRG:amoxicillin', found)
        self.assertEqual(found, self.class_drugs('CLS:antihypertensive'))

    @unittest.expectedFailure
    def test_m7_6_beta_blocker_class_contains_atenolol_and_bisoprolol(self):
        # KNOWN GAP (class hierarchy data): cardioselective-beta-blocker is
        # filed only under antihypertensive, not under beta-blocker, so
        # browsing CLS:beta-blocker returns just metoprolol + propranolol
        # and misses atenolol/bisoprolol (esmolol and labetalol/carvedilol
        # are likewise outside it).
        found = set(self.ids(self.browse('', types=['DRG'],
                                         class_id='CLS:beta-blocker')))
        self.assertIn('DRG:atenolol', found)
        self.assertIn('DRG:bisoprolol', found)

    @unittest.expectedFailure
    def test_m7_6_drug_text_search_by_class_name_lists_member_drugs(self):
        # KNOWN GAP: browse(types=['DRG'], 'macrolide') returns [] -- a
        # drug's indexed terms are its name + aliases only, never its class.
        self.assertIn('DRG:azithromycin',
                      self.ids(self.browse('macrolide', types=['DRG'])))


class TestM7_7CrossSpecialtySearch(SearchDbTestCase):
    """M7-7: cross-specialty search -- no specialty narrowing hides results."""

    def _specialties_of(self, entity_ids):
        specialties = {}
        for entity_id in entity_ids:
            for (value,) in self.db.execute(
                    "SELECT value FROM v_facet_resolved WHERE entity_id = ? "
                    "AND kind = 'specialty'", (entity_id,)):
                specialties.setdefault(value, []).append(entity_id)
        return specialties

    def test_m7_7_sepsis_query_spans_specialties(self):
        found = self.ids(self.browse('sepsis', types=['CON']))
        specialties = self._specialties_of(found)
        # One unnarrowed query reaches internal medicine, paediatrics,
        # obstetrics-gynaecology, surgery and cross-cutting entities.
        self.assertGreaterEqual(len(specialties), 4)
        self.assertIn('CON:puerperal-sepsis',
                      specialties.get('obstetrics-gynaecology', []))
        self.assertIn('CON:sepsis-paediatric',
                      specialties.get('paediatrics', []))

    def test_m7_7_unnarrowed_is_superset_of_every_specialty_narrowing(self):
        unnarrowed = set(self.ids(self.browse('cancer', types=['CON'])))
        self.assertGreater(len(unnarrowed), 0)
        for specialty in ('internal-medicine', 'paediatrics', 'surgery',
                          'obstetrics-gynaecology', 'cross-cutting'):
            narrowed = set(self.ids(self.browse(
                'cancer', types=['CON'], specialty=specialty)))
            self.assertTrue(narrowed <= unnarrowed, specialty)
        # And the unnarrowed set really does contain more than any one
        # specialty's slice (nothing is hidden by a default narrowing).
        internal = set(self.ids(self.browse(
            'cancer', types=['CON'], specialty='internal-medicine')))
        self.assertTrue(internal < unnarrowed)

    def test_m7_7_unnarrowed_query_spans_entity_types(self):
        types = {r[2] for r in self.browse('cholera')}
        self.assertEqual(types, {'CON', 'DRG', 'ORG', 'CLS'})


class TestM7_8CombiningFilters(SearchDbTestCase):
    """M7-8: combining filters yields no irrelevant results (AND semantics)."""

    def test_m7_8_and_across_facet_kinds_only_keeps_satisfying_results(self):
        both = self.browse('infection', types=['CON'], filters={
            'severity': {'Severe'}, 'onset': {'Acute (hours to days)'}})
        self.assertGreater(len(both), 0)
        for entity_id in self.ids(both):
            facets = dict(self.db.execute(
                "SELECT kind, value FROM facet WHERE entity_id = ? "
                "AND kind IN ('severity', 'onset')", (entity_id,)))
            self.assertEqual(facets.get('severity'), 'Severe', entity_id)
            self.assertEqual(facets.get('onset'), 'Acute (hours to days)',
                             entity_id)
        # AND result is a subset of each single-filter result, and strictly
        # smaller than the text-only result (the filters really narrow).
        severe_only = set(self.ids(self.browse(
            'infection', types=['CON'], filters={'severity': {'Severe'}})))
        text_only = set(self.ids(self.browse('infection', types=['CON'])))
        self.assertTrue(set(self.ids(both)) <= severe_only <= text_only)
        self.assertLess(len(both), len(text_only))

    def test_m7_8_or_within_one_facet_kind(self):
        severe = set(self.ids(self.browse(
            'infection', types=['CON'], filters={'severity': {'Severe'}})))
        life = set(self.ids(self.browse(
            'infection', types=['CON'],
            filters={'severity': {'Life-threatening'}})))
        either = set(self.ids(self.browse(
            'infection', types=['CON'],
            filters={'severity': {'Severe', 'Life-threatening'}})))
        self.assertEqual(either, severe | life)
        self.assertGreater(len(either), len(severe))

    def test_m7_8_contradictory_combination_is_empty_not_irrelevant(self):
        # Asthma is respiratory; forcing the cardiovascular system must
        # yield nothing rather than falling back to unfiltered results.
        self.assertEqual(
            self.browse('asthma', types=['CON'], system='cardio'), [])
        # Text + type + facet that cannot co-occur likewise.
        self.assertEqual(self.browse(
            'asthma', types=['DRG'], filters={'route': {'Oral'}}), [])


class TestM7_9ContextualFiltering(SearchDbTestCase):
    """M7-9: contextual filtering keeps only in-context results."""

    def test_m7_9_age_group_keeps_only_that_age_twin(self):
        adult = self.ids(self.browse('asthma', types=['CON'],
                                     age_group='Adult'))
        paediatric = self.ids(self.browse('asthma', types=['CON'],
                                          age_group='Paediatric'))
        self.assertIn('CON:asthma', adult)
        self.assertNotIn('CON:asthma-paediatric', adult)
        self.assertIn('CON:asthma-paediatric', paediatric)
        self.assertNotIn('CON:asthma', paediatric)
        self.assertTrue(set(adult).isdisjoint(paediatric))

    def test_m7_9_specialty_context_keeps_only_in_specialty_results(self):
        obstetric = self.ids(self.browse(
            'sepsis', types=['CON'], specialty='obstetrics-gynaecology'))
        self.assertEqual(obstetric, ['CON:puerperal-sepsis'])
        paediatric = self.ids(self.browse(
            'sepsis', types=['CON'], specialty='paediatrics'))
        self.assertIn('CON:sepsis-paediatric', paediatric)
        self.assertNotIn('CON:puerperal-sepsis', paediatric)
        self.assertNotIn('CON:sepsis', paediatric)

    def test_m7_9_system_and_subspecialty_context(self):
        respiratory = self.ids(self.browse('asthma', types=['CON'],
                                           system='resp'))
        self.assertIn('CON:asthma', respiratory)
        cardiology = self.ids(self.browse(
            'hypertension', types=['CON'], subspecialty='cardiology'))
        self.assertEqual(set(cardiology),
                         {'CON:hypertension', 'CON:systemic-hypertension'})


class TestM7_10RelevanceOrder(SearchDbTestCase):
    """M7-10: result relevance -- top-N order for a fixed query.

    Expected lists are derived from KnowledgeDb.rankExpression tiers
    (0 exact name/alias, 1 name prefix, 2 word prefix, 3 other), then bm25,
    name length, name_norm, id -- and pinned exactly so a ranking change is
    a deliberate, reviewed event.
    """

    def test_m7_10_asthma_top5_exact_then_prefix(self):
        # Tier 0: the two exact-name twins. Tier 1: name-prefix matches in
        # bm25/length order. Word-prefix matches (occupational asthma...)
        # must not intrude into the top 5.
        self.assertEqual(
            self.ids(self.browse('asthma', limit=5)),
            ['CON:asthma', 'CON:asthma-paediatric',
             'CON:asthma-exacerbation', 'CON:asthma-exacerbation-paediatric',
             'CON:asthma-in-pregnancy'])

    def test_m7_10_hypertension_exact_name_before_word_prefix(self):
        top = self.ids(self.browse('hypertension', limit=3))
        self.assertEqual(top[0], 'CON:hypertension')          # tier 0
        self.assertEqual(set(top[1:]), {'CON:portal-hypertension',
                                        'CON:systemic-hypertension'})  # tier 2

    def test_m7_10_migraine_tiers_in_order(self):
        rows = self.browse('migraine', limit=5)
        self.assertEqual(self.ids(rows)[:2],
                         ['CON:migraine', 'CON:migraine-paediatric'])  # tier 0
        # Tier 2 word-prefix matches follow; the CLS substring/prefix hits
        # (antimigraine, tier 3) rank below every condition above.
        # Branch 2: hemiplegic-migraine (new) displaces the contraception
        # counselling pathway from the top 5 (CI d1567f62).
        self.assertEqual(set(self.ids(rows)[2:]),
                         {'CON:abdominal-migraine', 'CON:vestibular-migraine',
                          'CON:hemiplegic-migraine'})

    def test_m7_10_cholera_exact_twins_before_vaccine_and_organism(self):
        self.assertEqual(
            self.ids(self.browse('cholera', limit=5)),
            ['CON:cholera', 'CON:cholera-paediatric', 'DRG:cholera-vaccine',
             'ORG:BACT079', 'CLS:oral-inactivated-cholera-vaccine'])


if __name__ == '__main__':
    unittest.main()
