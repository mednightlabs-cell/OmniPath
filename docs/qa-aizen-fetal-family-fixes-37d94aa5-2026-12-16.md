# QA re-check — Aizen fetal/family fixes 37d94aa5 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1333).
Commit verified via GitHub API as
`37d94aa5790fa4336a825f77779490db5f3f5686`, parent `e3e71ab4`.
Compare vs parent: 15 files (11 modified part-b entries, 4 added
under `data-src/v60/fetal-family-folds/`). Nothing written to main.

## Verdict: PASS

Both conditions from QA f0e678fc on e3e71ab4 are closed:

1. Undated sources: all 15 distinct undated sources now pinned to
   year/edition in the 11 affected entries (UKMEC 2025 Dec 2025;
   FSRH CHC 2019 amended 2023, Contraception After Pregnancy 2017
   amended 2020, Male and Female Sterilisation Sep 2014; NICE NG23
   2015 upd 2026, NG12 2015 upd 2026, NG136 2019 upd 2026, NG140
   2019 upd 2025, NG93 2018, CG146 2012 upd 2017; BMS unscheduled
   bleeding Apr 2024 upd May 2026, HRT practical prescribing Aug
   2026, surgical menopause Sep 2024; NOGG 2021 upd Dec 2024).
   BNF placeholder replaced with named monographs (copper IUD,
   levonorgestrel IUS, HRT) accessed Dec 2026. Diff inspection:
   only source lines changed in the 11 entries; no clinical text,
   block, or review-flag changes. All entries retain needs-review.
2. Folds as scoped blocks: vasomotor-symptoms-of-menopause ->
   CON:menopause (2 blocks), combined-contraceptive-patch and
   vaginal-contraceptive-ring -> CON:combined-hormonal-contraception
   (2 blocks each), in `data-src/v60/fetal-family-folds/` with
   README. All 6 blocks `review: needs-review`, sources dated, no
   dose quantities, no standalone entries created.

Remaining integration step (Yamamoto, at sequential merge): wire the
6 scoped blocks into their host entities preserving needs-review;
they are not yet inside the host files. Merge remains Yamamoto's
step after this PASS.
Copies/manifest under `hidden_files/aizen-37d94aa5/`.
