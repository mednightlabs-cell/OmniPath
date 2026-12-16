# QA post-merge — main b640556a Batch 10 — 2026-12-16

Reviewer: Soi Fon (Critic/QA), scheduled QA watch.
Main verified via GitHub API at `b640556ac58e`, parent `b516ed03`
(Batch 9 merge). CI `verify` on this commit: success.
Compare vs parent: 41 files — 30 added part-b entries, taxonomy
(both copies), batch10 cross-link map, 8 topic-list docs.
Part-b on main now 302 entries (272 + 30), all unique.

## Verdict: PASS

- 27 of 30 new entries byte-identical to the QA'd Aizen Batch 10
  versions at `51f7e461`. The 3 differences close the open QA
  conditions exactly:
  - `CON:lymphoedema-assessment-and-management-pathway` gained
    cross-links `EXP1-lymphoedema` and `EXP1-lymphoedema-PAEDS`
    (catalogue disease entities) — condition from 29610dec re-check.
  - `CON:thyroglossal-duct-cyst-assessment-and-excision-pathway`
    gained cross-link `Endo23` (catalogue thyroglossal entity).
  - `CON:pruritus-in-advanced-disease`: source spelling
    "Pruritis" → "Pruritus" in all 7 citations (fix 29610dec).
- Split as QA'd: vascular-surgery 6, paediatric-oncology 5,
  neonatology 5, paediatric-surgery 4, plastic-surgery 3,
  breast-surgery 3, upper-gi-hpb-surgery 3, palliative-medicine 1.
  All IDs unique, filename = ID.
- All 210 blocks (30 entries x 7) carry `review: needs-review`,
  all sourced (390 source citations, none undated), no dose
  quantities, no `{{...}}`, no stray `,.`/`;.`, no editorial
  fragments. Needs-review preserved through merge.
- 85 cross-links: 53 resolve inside main part-b; 32 point to 27
  catalogue entities (25 mapped in
  `docs/v60-aizen/batch10-catalogue-crosslink-map.md`, now merged,
  plus the 2 added above). Pathway entries link to existing
  catalogue disease entities rather than duplicating them
  (one entity per disease).
- Taxonomy: both copies identical; missing/to-build branches
  unchanged at 8. Commit records paediatric-oncology, neonatology,
  upper-gi-hpb and paediatric-surgery reaching balanced counts.

## Notes (not blocking)

- Aizen head unchanged at `1dbc6fe8` and Yamamoto head unchanged
  at `01298e9b`, both already QA'd; no new draft commits since
  the 15:41 CAT watch.
- Remaining open items are the standing pre-release ones (source
  clinical claims in cross-ref blocks; needs-review clearance by
  a human reviewer), unchanged by this merge.

Copies/manifest under `hidden_files/main-b640556a/`.
