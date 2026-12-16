# QA re-check — Batch 11 source-dating fix 12a8eaf2 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1521),
per Ahmed's decision relayed by Yamamoto (msg 1518): re-QA before merging
Batch 11. Commit `12a8eaf2c9772ecc14a84d23719016122d3037ec` on
`aizen/v60-drafts` (branch head verified), parent `d248304c`;
`main` at `b640556a`. Compare vs parent: 28 modified part-b files,
nothing else.

## Verdict: PASS WITH CONDITIONS — merge Batch 11 sequentially

Verified against the original Batch 11 copies (d3d0705e QA):
- Semantic diff is sources-only: all 28 entries identical to the QA'd
  versions once `sources` are stripped — no body, cross-link or metadata
  changes. The 2 unchanged Batch 11 entries are hiccups-in-advanced-disease
  (already dated) and nocturia-in-women (see condition).
- 52 source strings replaced with dated versions (year / edition /
  accessed December 2026), matching the 52 requested in QA 36814c72.
- HFEA editorial note "(verify current version at QA)" removed; citation
  now reads accessed December 2026.
- All 30 Batch 11 entries: 210 blocks (7/entry), every block
  `review: needs-review`, filename = ID, no dose-like quantities, no
  `{{...}}`, no stray `,.`.

Condition (at integration / before release, does not block merge):
1. "Zero undated sources remain" is not quite accurate: 2 distinct sources
   in CON:nocturia-in-women-assessment-pathway still carry no date —
   NICE NG123 and the EAU non-neurogenic female LUTS guideline. Date both
   at integration.
2. Original merge-step conditions still stand: link the 2 catalogue slugs
   (CON:deep-vein-thrombosis, CON:varicose-veins) and catalogue entities for
   the DCIS, GDD, lymphoedema-after-breast-cancer and palliative-constipation
   pathways, preserving needs-review.

Copies under `hidden_files/aizen-12a8eaf2/`.
