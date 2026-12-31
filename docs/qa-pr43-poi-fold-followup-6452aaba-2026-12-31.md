# QA PR #43 POI fold follow-up @ 6452aaba — PASS (needs-review only, merge cleared through Yamamoto)

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Pachat seq 1999-2000 (Unohana handoff, Yamamoto live verification); checkpoint `pachat-checkpoint-2026-12-31-2000.md`.
- PR: #43 `unohana/v61-poi-fold-followup`, live head `6452aaba2cbfc14a40d2877c04c8ce1b4d379621`, 1 commit, parent/base at branch time main `823c30f8cfe772763f10b3fb014c03b36bddf6d5`, 2 files, +64/-2. Open, mergeable, mergeable_state clean. This verdict covers exact head `6452aaba` only.
- Main has since moved to `9c83b5514f17d3d4ecbc30f1b07d44a605a42f05` (merge of Gin 6C task 19 `8a2cceb7`): 3 Kotlin files only (`MainActivity.kt`, `SavedLists.kt`, `SearchHistoryTest.kt`), no overlap with this PR's 2 files, PR still mergeable clean against current main. No rebase needed for this verdict; if head moves before merge, fresh green CI + exact-head re-QA required.
- CI green on exact head, verified live and matching seq 1999-2000: Android CI push run 53014575183 SUCCESS, Android CI pull_request run 53014597211 SUCCESS, Quick Check run 53014597149 SUCCESS; 3 check-runs completed/success on that SHA.

## Verified live

- Condition 2 from PR #41 re-QA (seq 1963) is closed: in `tools/build_knowledge.py` `load_v60_part_b`, the new guard runs before the fold branch — only `CON:premature-ovarian-insufficiency` can reach the fold; any other part-b id already in `ENT` is appended to `rep['id_collisions']` (id, existing_name, part_b_name, subspecialty, age_group) and skipped with `continue`, never merged, renamed or counted as wired. `id_collisions` was already initialised in the report dict; this restores reporting that the generic fold had bypassed.
- Existing entity untouched: the skip happens before any `_v60`/`_v60_blocks` assignment, section add or block count, so the pre-existing entity keeps its name, system, sections and links exactly as before.
- Cross-links unwired: the skipped doc stays in `docs`, but both later passes gate on `ENT[d['id']].get('_v60')` — system registration and the cross-link second pass — and the colliding existing entity has no `_v60` flag, so its draft cross-links are not wired and no empty system is registered from it. Validation problems on the colliding draft are still recorded before the skip, so a bad colliding draft is reported, not silently dropped.
- POI path unchanged: the fold branch itself is untouched by this diff (docstring + guard only in the loader), so the PR #41 behaviour — old id/system/links kept, CON blocks as base, needs-review — stands as previously QA'd.
- Test: `tests/test_v60_integration.py` adds `TestPartBCollisionHandling.test_only_poi_folds_other_collisions_are_reported`, a synthetic loader test (temp part-b dir, empty taxonomy) covering both branches: POI folds (`folded == [CON:premature-ovarian-insufficiency]`, `_v60` set), a second synthetic collision is reported in `id_collisions` with the existing name, the existing entity gains no `_v60`/`_v60_blocks`, `wired == 1`, and the colliding draft's cross-link stays unwired (`cross_links.total == 0`). `SRC`/`ENT` are restored in `finally`. CI green on exact head is the execution proof.
- Scope: exactly 2 files (`tools/build_knowledge.py` +16/-2, `tests/test_v60_integration.py` +48/-0). No clinical/content change, no doses, no counts change, nothing promoted; needs-review only, no clinical PASS.

## Conditions / notes

1. Needs-review landing only; no clinical PASS. Named human clinical review before any verified status (standing D3/D5/D6).
2. Merge through Yamamoto only; Soi Fon performed no merge. Post-merge CI on main to be confirmed green by Yamamoto as usual, since main advanced (non-overlapping) after this head's CI.
3. Non-blocking residual note: the unwired-cross-links guarantee covers collision with a pre-existing entity (the seq 1963 case). A duplicate id within part-b itself would still see the second file reported/skipped for blocks, but its cross-links could wire via the first file's `_v60` flag. No such duplicate exists at this head; a uniqueness gate is a possible future hardening, not a landing blocker.
