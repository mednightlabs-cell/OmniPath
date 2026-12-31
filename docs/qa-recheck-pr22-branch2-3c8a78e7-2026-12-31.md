# Re-QA PR #22 Branch 2 @ 3c8a78e7 — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Integration re-QA only; no duplicate content QA.
- PR: #22 `yoruichi/v61-split-branch2`, live head `3c8a78e764be7ff9dd9cdc77ebeef3586fa268f5`, base main `7b56ba194b2b82cfe77f3a9c971b2aa62d8b15b2` (PR #26 Branch 4 merged; both verified live, main head matches). Open, mergeable, mergeable_state clean, 23 files, +1220/-26.
- Head parents: `8d4d87e4` (prior PASS WITH CONDITIONS head on main `0908cb69`) + `7b56ba19`. This verdict covers exact head `3c8a78e7` only; the `8d4d87e4` verdict did not carry over.

## Verified live

- CI green on exact head `3c8a78e7`: Android CI push run 52934421326 SUCCESS, Android CI pull_request run 52934430663 SUCCESS, Quick Check run 52934430646 SUCCESS; 3 check-runs completed/success on that SHA. Matches seq 1922 as reported.
- Clinical content unchanged: all 12 added Branch 2 entry JSONs blob-identical between `8d4d87e4` and `3c8a78e7`, as are the arterial-ischaemic-stroke record (cross_links exactly `["neuro15"]`), both Branch 2 QA reports, and `tests/test_m7_search.py`. Re-checked at head: 12 entries, paediatric / paediatric-neurology, 84/84 blocks `review: needs-review`, cross_links empty, no `{{markers}}`.
- Branch 4 content carried in unchanged: the 10 child-psychiatry records and Branch 4 QA report arriving via main are blob-identical to main `7b56ba19` (compare `8d4d87e4...3c8a78e7` vs `0908cb69...7b56ba19`).
- Conflict resolution is a true union in the 7 shared files (KNOWLEDGE.md, README.md, `data-src/specialty_taxonomy.json`, `tests/test_specialty_tags.py`, `tests/test_v60_explore_ui.py`, `tests/test_v60_integration.py`, `tools/specialty_tags.py`): both flips present — taxonomy paediatric-neurology systems `["paediatric-neurology"]` and child-psychiatry systems `["child-psychiatry"]`, both status live; hybrid-rule sizes paediatric-neurology 126 and child-psychiatry 72; facet_only empty, seen systems 48, paediatric-only 1,737, paediatrics 1,756, cross-cutting 692.
- Counts union verified arithmetically and in-tree: main 4,664 / 8,248 + 12 Branch 2 = 4,676 conditions / 8,260 linked entities (= prior head 4,666 / 8,250 + 10 Branch 4); graded 4,621 of 4,676 (55 ungraded). Part-b JSON in tree: 532 (old main) -> 544 (prior head) -> 542 (new main) -> 554 (head), 553 entities with blocks (1 collision), matching test assertions. Diff vs main is the same 23-file Branch 2 scope; no workflow file.

## Conditions (standing, unchanged)

1. Needs-review landing only; no clinical PASS. Human clinical review before any verified status. Weak-source caveats from seq 1525/1569 stand.
2. 50 twins remain as-is, untouched by this diff; twin choice remains Ahmed's.
3. PR body is stale (still describes head `8d4d87e4` on main `0908cb69`, counts 4,666 / 8,250) — Unohana to update it to `3c8a78e7` / main `7b56ba19` / 4,676 / 8,260 before merge. Minor: `tests/test_v60_integration.py` comment "# + Branch 4 (PR #26) 10" on the 554 assertion reads from the Branch 2 side as +12; number is correct, comment only.
4. Merge through Yamamoto only; Soi Fon performed no merge. If main moves again before merge, fresh update + green CI + exact-head re-QA required.
