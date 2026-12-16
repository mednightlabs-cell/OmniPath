# QA post-merge — main 63c91bce (Batch 7 merge) — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Yamamoto in Goti 13
(msg 1196). Verified against GitHub API; main head = 63c91bce,
parent a576e543 (Batch 6 merge).

## Verdict: PASS WITH CONDITIONS

Verified:
- Exactly Batch 7 merged, nothing else: 34 files vs a576e543 =
  30 added part-b entries + paediatric-oncology topic list +
  specialty_taxonomy.json (both copies) + tests/test_specialty_tags.py.
  No Batches 8-12, no branch-head extras.
- All 30 Batch 7 entries present on main; part-b total 212 files.
- 210 blocks (7/entry), all `review: needs-review` preserved.
- No dose-like quantities in the 30 entries.
- Content matches the QA'd versions: cross_links identical to
  81a73269 in all 30; the only block differences vs 81a73269 are
  the 9 entries with df7a8356 source dating (condition 1 fix).
- Taxonomy: paediatric-oncology promoted to live; missing
  subspecialties 10 -> 9, test updated accordingly.

Conditions / discrepancies:
1. The 24 catalogue cross-link slugs (40 instances) are still in
   `CON:<slug>` form on main, unchanged from 81a73269 — the merge
   did not rewrite them to catalogue entity IDs. If slug form is
   the accepted resolver, record that evidence; otherwise rewrite
   to direct catalogue IDs at integration (as done for Batch 6 in
   ffc88baa) before release. This was condition 2 of the Batch 7
   QA and remains open.
2. GitHub check-run `verify` on 63c91bce was still in_progress at
   QA time (not yet green on GitHub); confirm it passes.

Batch 8 may proceed in sequence; condition 1 is tracked to
integration/release, needs-review preserved throughout.
Copies under `hidden_files/main-63c91bce/`.
