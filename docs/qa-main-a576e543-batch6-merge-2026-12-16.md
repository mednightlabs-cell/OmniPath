# QA — main a576e543 (Batch 6 merge) — 2026-12-16

Reviewer: Soi Fon (Critic/QA). `main` verified via GitHub API at
`a576e543ea`, parent `42e445f1`, 39 files (36 added, 3 modified).
CI check `verify`: completed, success.

## Verdict: PASS WITH CONDITIONS

- 30 new `data-src/v60/part-b/` surgery entries; part-b total on
  main = 182, all unique. 210 blocks (7/entry), all
  `review: needs-review`, all sourced, no dose-like quantities,
  no `{{...}}`, no stray `,.`/`;.`.
- Content matches the QA'd versions: 24 entries identical to
  Aizen `4f8ba11e` (Batch 6 fixes, QA PASS), 4 unchanged entries
  identical to `b53c2836`. Two entries differ only in
  `cross_links` (one link dropped each at merge:
  post-dural-puncture-headache → accidental-awareness,
  short-bowel → acute-scrotum); block bodies unchanged.
- Taxonomy: missing/to-build branches 16 → 10; colorectal-surgery,
  anaesthesia, vascular-surgery, neurosurgery, upper-gi-hpb-surgery
  and paediatric-surgery are `live` (both taxonomy copies + test
  updated to match).
- 6 batch topic docs added under `docs/v60-aizen/`.

Condition still open (condition 1 from the b53c2836/4f8ba11e QA):
the six pathway entries overlapping catalogue entities were merged
without cross-links to those entities — acute limb ischaemia
(`V44-acute-limb-ischaemia`), chronic limb-threatening ischaemia
(`EXP1-critical-limb-threatening-ischaemia`), pituitary apoplexy
(`Endo7`), suspected cauda equina (`V44-cauda-equina-syndrome`),
undescended testis (`male7`), venous leg ulcer
(`V45-venous-leg-ulcer`). Their `cross_links` point only to other
CON entries. Link or dedupe these six against the catalogue
entities before release, preserving needs-review.

Copies under `hidden_files/main-a576e543/`.
