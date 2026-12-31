# Re-QA PR #22 Branch 2 @ 8d4d87e4 — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Integration re-QA only; no duplicate content QA. Done after PR #26 re-QA per order.
- PR: #22 `yoruichi/v61-split-branch2`, live head `8d4d87e4f96c7f72bae12213fe85d88d4ce983a4`, base main `0908cb690531c2f99f93b23f15afe4b786d99477` (verified live; main head matches, not stacked on PR #26). Mergeable, mergeable_state clean.
- Head parents: `26ee485f` + `0908cb69` (update-branch merge onto current main).

## Verified live

- CI green on exact head: Android CI push run 52917338744 SUCCESS, Android CI pull_request run 52917343489 SUCCESS, Quick Check run 52917343472 SUCCESS; 3 check-runs completed/success on `8d4d87e4`.
- Diff unchanged from the `26ee485f` update onto `70e2aa9d`: compare `70e2aa9d...26ee485f` vs `0908cb69...8d4d87e4` — same 23 files, all 23 identical (status, additions/deletions, patch hash, blob SHA). No workflow file in diff.
- Content unchanged from original PASS WITH CONDITIONS head `10a05d83` (seq 1525; three fixes seq 1569): all 12 added entry JSONs blob-identical to that head; both QA reports (`docs/qa-yoruichi-branch2-seq1517-2026-12-28.md`, `docs/qa-yoruichi-branch2-three-fixes-seq1563-2026-12-28.md`) blob-identical.
- Scope: 12 entries / 84 blocks, every block `review: needs-review` (84/84), plus arterial-ischaemic-stroke `cross_links: [] -> ["neuro15"]` only. Counts in diff: CON 4,654 -> 4,666, total 8,238 -> 8,250. Paediatric-neurology systems flip + hybrid-rule 114 -> 126 as stated.
- 50 twins remain as-is, untouched by this diff.

## Verdict

PASS WITH CONDITIONS — needs-review landing only, no clinical PASS. Conditions carry unchanged: human clinical review before any verified status; 50 twins as-is. Merge through Yamamoto after PR #26; because PR #26 merges first, this branch must get one more update onto the new main with fresh green CI and exact-head re-QA before merging — this PASS covers head `8d4d87e4` on main `0908cb69` only.
