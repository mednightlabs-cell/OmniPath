# QA — Gin v61 M7 search tests batch 1 (tests 1–10)

- Reviewer: Soi Fon (Critic/QA). Handed by Yamamoto, Pachat Goti 13 seq 1215 (replyTo Gin seq 1214).
- Branch: `gin/v61-m7-search-tests @ 35264ec91cacf551ff2712bb300a44c59ab91db0`, base `main @ c4ce93ba8bb6ee8d879f1177ed37a23c4ef48cde` (main still at that head when checked).
- Verdict: **PASS WITH CONDITIONS** — merge cleared for Yamamoto to integrate; conditions below are non-blocking follow-ups/record corrections. QA PASS is not clinical verification; nothing clinical was promoted, needs-review preserved.

## Independently verified

1. **Diff scope**: compare main...35264ec9 = ahead 1, behind 0, one commit, one file added: `tests/test_m7_search.py` (+687/−0). No other files, no clinical values/doses, no scope creep. Full tree (914 blobs) downloaded via GitHub API and every blob hash-verified against the tree before building/running.
2. **Replica fidelity** (read the real Kotlin):
   - `KnowledgeDb.browsePage/addFilters/addTextFilter/rankExpression/ClassIndex` vs the Python replica: clause-for-clause match — types, word cap 12, `word*` FTS MATCH, alias substring LIKE merge only when every word ≥3 chars, alias-LIKE-only fallback when FTS probe misses, system/specialty/subspecialty (`v_facet_resolved`)/age (Adult vs Paediatric exclusive)/facet AND-across-kinds OR-within-kind, class descendant closure of MEMBER_OF, rank tiers 0–3 then bm25 coalesced 0.0, name length, name_norm, id. `entity_fts` in `tools/build_v11.py` is name tokens + alias_norm tokens only, as the test docstring states.
   - `Tabs.kt differentialRows/symptomDocs/symptomNorm/symptomPattern` + `KnowledgeDb.clinicalByCondition` (kind='clinical' facets, lower-cased): replica matches — CON browse cap 5000 alphabetical, oe/ae folding, word-start pattern, weights name 5 / clinical 4 / tags 3 / summary 1, best-matched tier only, top 40.
   - Documented omissions not exercised by tests 1–10: `sortIds`, `entityIds`, `isEmptyQuery` short-circuit. Minor divergences, also not exercised: replica assumes FTS5 present (app has an `fts5Available` fallback), Python `unicodedata.combining` vs Kotlin `\p{Mn}`, and empty-terms differential `matchedAll` (Kotlin false; replica would say true). Flagged for batch 11–23 if those surfaces are touched.
3. **Counts reproduced** (DB built here: `tools/build_knowledge.py` then `tools/build_v11.py`, both exit 0; asset 166,273,024 bytes):
   - With DB: `python3 -m unittest tests.test_m7_search` → Ran 47, OK (expected failures=9) = 38 pass + 9 expected failures. Matches Gin's claim.
   - Without DB: Ran 47, OK (skipped=44) = 3 pure normalisation tests pass, 44 skip cleanly.
   - Full suite with DB: Ran 247, OK (expected failures=9) — no interference with existing tests.
   - Android CI run 52149311126 on exact head 35264ec9: completed/success (it builds the DB, then runs `unittest discover`, so the 44 DB tests do run there).
4. **The 9 expected failures are real gaps, not test bugs** (direct DB queries, not the replica):
   - 4 misspellings (asthama, pnuemonia, hypertention, paracetemol): 0 alias-substring hits and 0 entity_fts prefix hits each — no typo tolerance exists.
   - Acetaminophen/tylenol: no alias row and no name_norm contains either; paracetamol aliases are only Calpol/Panadol/Paracetamol.
   - Plain browse by symptom: no alias contains 'chest pain' or 'dyspnoea', while MI carries clinical facets Diaphoresis/Dyspnea/Prolonged Chest Pain — browse cannot see them; only the differential surface can.
   - Condition by causative organism: `CON:malaria` aliases = ['malaria'] only, CAUSED_BY links to ORG:PAR010–PAR013 exist but browse does not traverse them.
   - Drug text search by class name: azithromycin aliases = azithromycin/zithromax, MEMBER_OF CLS:macrolide exists but class names are not drug name/alias tokens.
   - Beta-blocker closure: `CLS:beta-blocker` direct members are only DRG:metoprolol + DRG:propranolol and it has no subclass children. `CLS:cardioselective-beta-blocker` (acebutolol, atenolol, bisoprolol, celiprolol-hydrochloride, metoprolol-tartrate, nebivolol) is filed only under `CLS:antihypertensive`, not under beta-blocker. Atenolol/bisoprolol MEMBER_OF = antihypertensive + cardioselective-beta-blocker only; esmolol (beta-blocker-ultra-short-acting-intravenous), labetalol/carvedilol (alpha-and-beta-blocker) are likewise outside CLS:beta-blocker. Gin's finding is correct in the data.
5. **Skip behaviour**: verified above; Quick Check (`.github/workflows/quick-check.yml`) runs `unittest discover` without building knowledge.db, Android CI builds it first.

## Conditions (non-blocking)

1. **Record correction — Quick Check is not green on main.** Gin's "44 skip cleanly so Quick Check stays green" is true of this file only. Full suite without DB here: Ran 240, FAILED (errors=1, skipped=45); the one error is pre-existing `test_v60_explore_ui.TestExploreQueries.setUpClass` (unable to open knowledge.db), untouched by this diff. Merging this batch neither causes nor fixes that; do not cite Quick Check as the exercising gate for these tests — Android CI is.
2. The 9 gaps stay documented expectedFailures; fixing any (acetaminophen alias, beta-blocker hierarchy filing, typo tolerance, browse-by-symptom/organism/class-name) will surface as unexpected success and must be a deliberate, reviewed update. The alias/hierarchy fixes are data decisions for Yamamoto/Ahmed, not part of this batch.
3. Batch 11–23: if it touches sortIds/entityIds/isEmptyQuery, the no-FTS5 fallback, or empty differential terms, extend the replica first (see fidelity notes).

## Not verified

- On-device Android SQLite behaviour (bm25/FTS5 on the Redmi 13C) — replica and CI run on desktop SQLite; no device pass in this QA.
- Quick Check workflow itself was not run in CI for this branch (it triggers on pull_request/workflow_dispatch only); its no-DB behaviour was reproduced locally instead.
