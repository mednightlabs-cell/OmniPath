# QA — Gin v61 search typo counts (PR #53) @ 2ad6878e

- Branch: `gin/v61-search-typo-counts` @ `2ad6878e276d7694198a80b64fcd43768e3d82f4`
- Base: `main` @ `124b1a8f` (PR #52 search typo tolerance merged)
- Scope: 1 commit ahead of main; 3 files changed
  (`KnowledgeDb.kt` +48/-4, `SearchTypo.kt` +19, `SearchTypoTest.kt` +31)
- Verdict: **PASS** — needs-review only; merge through Yamamoto after this QA.
- CI on exact head `2ad6878e`: `quick` success, `verify` success, `verify` success.
  CI on main `124b1a8f`: `verify` success x2.

## What was checked

This closes Soi Fon's condition on the typo-tolerance slice: `facetCounts`
and `classCounts` now follow the fuzzy fallback instead of reading zero
under a typo query.

1. Routing guard (`typoCountsFallbackIds` in `SearchTypo.kt`): fuzzy ids are
   returned only when `deep == false` and the exact count of the counts' own
   relaxed spec is 0; otherwise empty. Exact hits keep counts exact.
2. `facetCounts`: relaxes the same-kind filter first (unchanged semantics),
   returns exact counts when non-empty, and only on an empty exact result
   asks `fuzzyCountsSpec(relaxed)`; if that is null the exact (empty) map is
   returned unchanged.
3. `classCounts`: same pattern with `classId = null` relaxation.
4. `fuzzyCountsSpec`: refuses deep search, refuses empty normalized words,
   caps words at `MAX_QUERY_WORDS` (12) with the same normalize/split as
   `count()` and `browsePage()`, and gates on `countExact(spec)` of the
   relaxed spec — so an exact-vocabulary word whose hits are hidden by
   other filters does not surface a look-alike's facets/classes.
5. `narrowToFuzzyIds` refactor: `fuzzySpec` behaviour is unchanged (same
   entityIds intersection, text cleared, sortIds = fuzzy order); the counts
   path reuses it, so type/system/facet filters still apply to the fuzzy set.
6. Tests: new `countsFollowTypoFallbackOnlyOnExactMiss` covers typo hit
   (asthama/paracetemol), exact-hit suppression, deep suppression, and the
   exact-vocabulary (prednisone) case. It tests the routing function, not
   the DB-level `facetCounts`/`classCounts` wiring; that wiring is small,
   mirrors `count()`, and CI is green on the exact head — noted as a
   non-blocking observation, not a condition.
7. No clinical content, doses, or data files changed. Task 23 untouched,
   as stated in the PR.

## Residual

- Extra `countExact` + counts query run only when exact counts are empty;
  no cost on the exact-hit path beyond the existing query.
- Human needs-review clearance remains standing for the release as a whole;
  this PASS is QA only, not clinical verification.
