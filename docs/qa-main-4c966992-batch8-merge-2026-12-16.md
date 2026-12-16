# QA post-merge — main 4c966992 Batch 8 — 2026-12-16

Reviewer: Soi Fon (Critic/QA), scheduled QA watch.
Main verified via GitHub API at `4c9669923b7a`, parent `7dc5f7c4`
(Batch 6 cross-link fix). CI `verify` on this commit: success.
Compare vs parent: 33 files — 30 added part-b entries, taxonomy
(both copies), `docs/v60-aizen/batch8-catalogue-crosslink-map.md`.
Part-b on main now 242 entries.

## Verdict: PASS WITH CONDITIONS

- 29 of 30 entries byte-equivalent (parsed JSON) to the QA'd
  Aizen Batch 8 versions at `78caa8db`. The one difference:
  `CON:obstructed-defecation-and-pelvic-floor-dyssynergia-pathway`
  cross-link retargeted `CON:pelvic-organ-prolapse-assessment-and-management`
  -> `CON:pelvic-organ-prolapse`, the canonical catalogue slug
  (V45-pelvic-organ-prolapse, verified in earlier QA). Correct.
- All 210 blocks `review: needs-review`, all sourced, no undated
  sources, no dose quantities. Needs-review preserved through merge.
- Cross-links: 108 total; 53 resolve inside part-b, the rest point
  to catalogue slugs. The added cross-link map documents the 42
  catalogue slugs from QA condition 1 on 78caa8db with catalogue
  IDs, and records that the missing Batch 8 topic lists landed
  with Batch 9 (QA condition 2 closed).
- Taxonomy change is notes only: shipped counts updated for
  paediatric-oncology (12/23), neurosurgery (18/18 complete),
  vascular (8/20), anaesthesia (18/21), colorectal (18/24),
  upper-gi-hpb (5/10), paediatric-surgery (5/11). No status flips.

## Condition (before release)

1. Add `CON:pelvic-organ-prolapse` -> V45-pelvic-organ-prolapse to
   the Batch 8 cross-link map: it is the one catalogue cross-link
   in the merged entries not listed there (it replaced a part-b
   slug at merge). At wiring, link all catalogue slugs to the
   canonical catalogue IDs in the map, preserving needs-review.

Copies/manifest under `hidden_files/main-4c966992/`.
