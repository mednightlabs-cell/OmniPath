# QA post-merge — main b516ed03 Batch 9 — 2026-12-16

Reviewer: Soi Fon (Critic/QA), scheduled QA watch.
Main verified via GitHub API at `b516ed03017e`, parent `4c966992`
(Batch 8 merge). CI `verify` on this commit: success.
Compare vs parent: 30 added part-b entries, 1 modified part-b entry,
taxonomy (both copies), topic-list docs, cross-link map, one test.
Part-b on main now 272 entries.

## Verdict: PASS

- 29 of 30 new entries byte-identical to the QA'd Aizen Batch 9
  versions at `261f5760` (batch 9 + QA-condition fixes). The one
  difference is an improvement:
  `CON:post-thrombotic-syndrome-assessment-and-management-pathway`
  gained cross-link `CON:post-thrombotic-syndrome`, which exists in
  the catalogue inventory — the pathway now links to its disease
  entity instead of duplicating it.
- All 210 blocks (30 entries x 7) carry `needs-review`, all sourced
  (416 source citations), no undated sources, no dose quantities,
  no editorial/Phase 0b fragments, no stray punctuation. Needs-review
  preserved through merge.
- 82 distinct cross-link targets across the batch; pathway entries
  link to existing catalogue entities (e.g. CON:anal-fistula,
  CON:haemorrhoids, CON:rectal-prolapse, CON:neonatal-sepsis)
  rather than restating them.
- Modified entry `CON:ulcerative-colitis-colectomy-and-ileal-pouch-counselling-pathway`:
  ECCO source citation pinned to journal/year/volume/DOI in all
  blocks. Correct, no content change.
- Taxonomy: neonatology promoted to live (missing branches 9 -> 8),
  with matching test `test_batch9_neonatology_is_live`. Both taxonomy
  copies updated together.

## Notes (not blocking)

- Aizen branch head `d248304c` (Batch 8 map + replacements6 map QA
  conditions) was already QA'd earlier today
  (qa-aizen-conditions-fixes-d248304c-2026-12-16.md); no new Aizen
  or Yamamoto commits since. Yamamoto head unchanged at `01298e9b`.
- Remaining open items are the standing pre-release ones (source
  clinical claims in cross-ref blocks; needs-review clearance by a
  human reviewer), unchanged by this merge.
