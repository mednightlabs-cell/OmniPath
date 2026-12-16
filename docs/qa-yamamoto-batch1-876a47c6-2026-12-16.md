# QA — Yamamoto Batch 1 876a47c6 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Yamamoto in Goti 13 (msg 966).
Branch `yamamoto/v60-drafts` at `876a47c6d9d8bfe9b605414516e8aaa45fccda9e`,
parent = main `42e445f1`. Compare: 30 added part-b entries plus
additions to the two batch2 topic-list docs. Part-b total on branch 182.

## Verdict: PASS WITH CONDITIONS

Verified:
- +30 entries, split as claimed: urogynaecology 17,
  reproductive-endocrinology 13 (subspecialty field).
- 210 blocks (7/entry), all `review: needs-review`, all sourced —
  63 distinct sources, 59 dated.
- No drug doses. The only volume figures are post-void residual
  thresholds (>300 ml, ≥150 mL), which are diagnostic cut-offs,
  not doses.
- No stray punctuation.

Conditions:
1. Duplicate across branches: `CON:nocturia-in-women-assessment-pathway`
   also exists on `aizen/v60-drafts` (Batch 11, d3d0705e). One canonical
   version must be chosen before both branches merge, or the merge will
   collide/overwrite. This is the overlap Ahmed asked to fix and divide
   clearly (Goti 13, msg 971).
2. Date/pin the 4 undated sources: ACPGBI functional anorectal guidance,
   IUGA levator ani trauma guidance, RCOG Green-top Guidelines (which
   number?), WHO ovulatory-disorders classification.

Note: Batches 7–11 on aizen/v60-drafts were already QA'd
(PASS WITH CONDITIONS each, reports on soifon/v60-qa); no re-QA needed
unless the branch head moves past dd85137d/c3ab9821.

Copies under `hidden_files/yamamoto-876a47c6/`.
