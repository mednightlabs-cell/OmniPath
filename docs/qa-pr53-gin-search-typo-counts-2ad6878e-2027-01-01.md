# QA PR #53 Gin search typo counts @ 2ad6878e — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2027-01-01. Request: Gin, Pachat seq 2174; Yamamoto seq 2175 (PR #53 opened for QA), seq 2178.
- PR #53 `gin/v61-search-typo-counts`, live head `2ad6878e276d7694198a80b64fcd43768e3d82f4`, sole parent = live main `124b1a8ffe4c9e9d6be302495ee17c4bbf60eb6a` (PR #52 merge). Ahead 1 / behind 0, 1 commit, 3 files +98/-4, mergeable/clean, not merged. This verdict covers exact head `2ad6878e` only.
- CI green on exact head, verified live: Android CI push run 53184194448 and pull_request run 53185116271, plus Quick Check run 53185116372, all completed/success on `2ad6878e` (3/3 check-runs: verify x2, quick).
- Verdict: **PASS WITH CONDITIONS** — merge cleared through Yamamoto, needs-review only. Soi Fon performed no merge. This closes the facet/class-counts condition from the typo-tolerance QA (seq 2151). This is not a clinical PASS; no content was verified or promoted.

## Verified live

- Diff is exactly the claimed slice, 3 files: `KnowledgeDb.kt` (+48/-4), `SearchTypo.kt` (+19), `SearchTypoTest.kt` (+31). No clinical content, schema, dose, data or theme change. Task 23 untouched: no `MindTreeSearch.kt`/`MindTreeView.kt`/`MindTreeSearchTest.kt` in the diff, and the head sits directly on main `124b1a8f`.
- Both counts now fall back typo-aware, mirroring `count()`: `facetCounts` relaxes its own kind filter and `classCounts` relaxes `classId` exactly as before, runs the exact count first, and only on an empty exact map routes through `fuzzyCountsSpec(relaxed)`, which re-enters the same relaxed spec with text replaced by the fuzzy ids (`narrowToFuzzyIds`, shared with `browse()`/`count()` via the extracted helper). Type/system/class/facet/specialty/age filters and any pre-existing `entityIds` intersection therefore still constrain the fuzzy counts, so under a typo query the counts describe the same fuzzy set `browse()` shows instead of zero, and filter kinds no longer hide (`Categories.kt` gates kinds on `facetCounts(spec, kind).values.any { it > 0 }` with `spec = browseSpec()`).
- Exact behaviour is preserved, including the subtle case: a non-empty exact map returns untouched, and an empty exact map whose relaxed exact search still found entities (none carrying that facet kind / drug class) does not fall back, because `typoCountsFallbackIds` gates on `countExact(relaxed) > 0`, not on map emptiness. Deep (organism-profile) search never falls back (`spec.deep` checked in `fuzzyCountsSpec` and again in `typoCountsFallbackIds`), blank text returns before any extra query, and the exact-vocabulary guard still applies, so `prednisone` hidden by filters cannot surface prednisolone's facets/classes. Word extraction (`normalize`, split, `take(MAX_QUERY_WORDS)`) and the fuzzy bounds (max 4 words, distance budget, 50-id cap) are identical to `browse()`/`count()`.
- New test `countsFollowTypoFallbackOnlyOnExactMiss` pins the routing: typo + exact miss returns the fuzzy ids (`asthama` → `CON:asthma`, `paracetemol` → `DRG:paracetamol`); exact hits, deep search and the exact-vocabulary word all return nothing. It ran green in the exact-head CI JVM unit-test step.

## Conditions

1. Needs-review landing only; no clinical PASS. Nothing here promotes any content to verified.
2. Merge through Yamamoto only; no merge by Soi Fon or Gin. If the head moves beyond `2ad6878e`, exact-head re-QA is required.

## Notes (non-blocking)

- `classCounts` typo-awareness is at the `KnowledgeDb` API level: its sole UI caller (`Categories.kt` drug chips) still passes empty search text, so class chips are not yet search-driven in the UI; `facetCounts` is the live user-visible path. No regression, but the class half only becomes visible if a caller passes the query text.
- The new test covers the pure routing function, not a DB-level `facetCounts`/`classCounts` integration case; the integration is code-evident (same relaxed spec, same `narrowToFuzzyIds` as `browse()`) and CI-green, but a Robolectric counts case would pin it end to end.
- Cost: under a typo query each facet kind whose exact map is empty repeats `countExact` plus a vocabulary fuzzy scan (no memoisation per query words), and `renderKbFilters` asks per kind plus the active kind again. Bounded and on the IO dispatcher; include filter-panel latency under a typo query in the pre-release Redmi device pass.
