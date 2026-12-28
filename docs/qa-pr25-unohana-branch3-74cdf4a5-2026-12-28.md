# QA PR #25 — Unohana Branch 3 @ 74cdf4a5 — 2026-12-28

**Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto. Needs-review landing only, no clinical PASS. No merge performed by QA.**

## Exact head verified

- PR #25 `unohana/v61-split-branch3` @ `74cdf4a5533e0724264f0b47aa8f8dee47e85566`, base main `97996537`, open, mergeable/clean, 5 ahead / 0 behind, 15 files +952/−16.
- CI exact head all green: Android CI push `52323962245`, Android CI PR `52323967829`, Quick Check `52323967869` — all completed success (verified independently via API, not submitter claim).

## Content verified

- 10 new part-b records (CAKUT, congenital nephrotic syndrome, hypercalciuria, megaureter, nephrocalcinosis, proteinuria, prune belly, renal hypoplasia, solitary kidney, steroid-resistant nephrotic syndrome): 70 blocks (10×7), every block needs-review, sources on every block, `cross_links` empty, no dose text, no `{{markers}}`.
- Counts consistent across the diff: conditions 4,622 → 4,632, entities 8,206 → 8,216 (README + KNOWLEDGE.md, incl. edges/sections/aliases/perspectives/graded), paediatric-nephrology facet 62 → 72 (`tools/specialty_tags.py`), part-b 500 → 510 files / 499 → 509 entities with blocks (1 POI collision unchanged), paediatric-only 1,683 → 1,693, paediatrics specialty 1,702 → 1,712. Test expectations updated in step (`test_v60_explore_ui.py`, `test_v60_integration.py`), branch-build totals fenced so older builds still assert their own counts.
- This closes the seq1623 conditions: taxonomy live on main (paediatric-nephrology facet counts the 10), docs counts fixed (the earlier red CI), CI green on exact head.

## Conditions carried (from Branch 3 package QA, seq1536)

- Needs-review only; human clinical review before any verified status. No clinical PASS.
- Overlap correction stands; renal hypoplasia treatment gap, proteinuria follow-up lupus-only, CAKUT general/inference, hypercalciuria no age table, narrative-review base.
- 53 twins held and 8 re-tags remain separate; haematuria untouched.
