# QA Gin search typo tolerance @ 0fb2b74d — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2027-01-01.
- Branch: `gin/v61-search-typo-tolerance`, live head `0fb2b74dc589f12f987353d6b07e9758ae187251`, 2 commits ahead of live main `7ccdc066de3ed3054fedd344a30c9c013bbdc975`, 0 behind. No open PR at check time. This verdict covers exact head `0fb2b74d` only.
- CI green on exact head, verified live: check-run `verify` completed/success on `0fb2b74d` (GitHub Actions, 2027-01-01T17:33:50Z–17:40:25Z).
- Verdict: **PASS WITH CONDITIONS** — merge cleared through Yamamoto, needs-review only. Soi Fon performed no merge. This is not a clinical PASS; no content was verified or promoted.

## Verified live

- Diff is exactly the claimed slice, 4 files: `KnowledgeDb.kt` (+39/-1), new `SearchTypo.kt` (+126), new `SearchTypoTest.kt` (+106), `tests/test_m7_search.py` (+132/-20). No clinical content, schema, dose, or data change; needs-review marking is present in the new code/test headers.
- Fallback is miss-only: `browsePage` returns exact rows untouched when non-empty, skips the fallback for deep (organism) search and blank phrases, and an empty later page checks `countExact(spec) > 0` before falling back, so paging past the end of exact results does not switch to fuzzy results. Plain search ordering is never touched.
- Filters still apply: fuzzy ids re-enter through the same `BrowseSpec` with text cleared and `entityIds` narrowed (intersected with any pre-existing `entityIds`), ordered by `sortIds` rank; type/system/class/facet/specialty/age filters therefore still constrain fuzzy results. `count()` mirrors the fallback so the result counter stays in step, and `countExact` never feeds back into itself.
- Bounds are as claimed: words <4 chars exact-token only, 4–6 chars distance 1, 7+ chars distance 2 (Damerau transposition costs 1), at most 4 query words, at most 50 result ids, every query word must match a token of the same entity, and an all-exact query returns nothing from the fallback.
- Look-alike guard verified: a single word already in the name/alias vocabulary never fuzzy-matches (`prednisone` cannot surface `prednisolone`, distance 2, when filters hide the exact hit) — this is the second commit's fix and is pinned in both the Kotlin test and the Python M7 replica.
- Independent probe of the Python mirror (imported from the fetched `test_m7_search.py`): `asthama` → asthma; `prednisone` → [] (exact-vocabulary guard); `prednisolon` → prednisolone only; `hydralazin` → hydralazine only; `myocardial infarctoin` → myocardial infarction; nonsense and 5-word queries → []. Kotlin and Python implementations match line-for-line in threshold, bounded distance, guard, ranking (total, worst, id) and cap.
- M7 misspelling tests are promoted from expectedFailure to real assertions against the replica, including the look-alike non-cross-match cases; exact-query tests (prednisone/prednisolone, hydralazine/hydroxyzine, clonidine/clonazepam) remain.

## Conditions

1. Needs-review landing only; no clinical PASS. Nothing here promotes any content to verified.
2. Merge through Yamamoto only; no merge by Soi Fon or Gin. If the head moves beyond `0fb2b74d`, exact-head re-QA is required.
3. Follow-up (non-blocking, track before release): `facetCounts` and `classCounts` are not typo-aware — they still run `addFilters` with the original misspelled text, so under a typo query that browse/count now resolve, facet/class counts read zero and filter kinds can hide (`Categories.kt` gates on `facetCounts(...).values.any { it > 0 }`). Either route those counts through the same fuzzy spec or record the limitation where the filter UI is documented.

## Notes (non-blocking)

- The cap test is weaker than it looks: its 80-token fixture (`paracetamol1..80` vs `paracetemol`) yields only 9 matches in the mirror, so `ids.size <= MAX_FUZZY_RESULTS` passes without ever exercising the 50 cap. Determinism is genuinely pinned; the cap itself is code-evident (`.take(cap)` after sorting).
- First typo miss builds the token index lazily (all alias + entity name tokens) and each miss scans the vocabulary with a length prefilter. CI does not measure this; first-miss latency and memory on Ahmed's Redmi remain part of the pre-release device pass.
- Multi-word queries containing an exact look-alike token plus a typo in another word can still fuzzy-match (the exact-vocabulary guard is single-word only, by design); results are a displayed list, never an auto-selection, so the residual risk is ranking, not silent substitution.
- Queries of 5–12 words get no fallback (`MAX_FUZZY_WORDS = 4`); documented bound, acceptable for name search.
