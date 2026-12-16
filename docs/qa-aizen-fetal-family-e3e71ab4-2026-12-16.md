# QA — Aizen fetal/family e3e71ab4 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1279).
Branch `aizen/v60-drafts` head verified via GitHub API as
`e3e71ab4ce2b78e33f2e21f1c4f8347064e68fbd`, parent `ffc88baa`;
`main` at `63c91bce`. Compare vs parent: 22 files, all added part-b
entries, no modifications. Nothing written to main by QA.

## Verdict: PASS WITH CONDITIONS

Verified:
- +22 entries as claimed: 11 fetal-medicine independent, 7
  family-planning independent, 4 family-planning replacements
  (post-abortion-contraception, contraception-and-hypertension,
  surgical-menopause,
  contraception-in-people-with-learning-disabilities). Part-b total
  377 at this commit, all IDs unique, filename = ID.
- 154 blocks (7/entry: definition, aetiology, clinical-features,
  investigations, treatment, red-flags, follow-up), all
  `review: needs-review`, all sourced (37 distinct sources).
- No dose quantities, no `{{...}}`, no stray `,.`/`;.`, no editorial
  fragments. Numeric tokens are timings/thresholds only (e.g. POI
  FSH above 25 IU/L, 12-month postmenopausal-bleeding definition,
  16-week monochorionic surveillance start) — not doses.
- 104 cross-links, all resolve to existing part-b entries; none
  dangling, no catalogue-slug placeholders in this commit.
- Scope checks: monochorionic entry is MCDA/TTTS-scoped with MCMA
  cross-linked separately; copper-IUD and LNG-IUS are
  method-specific and cross-link the general intrauterine entry
  rather than repeating it; early-menopause content sits inside
  premature-ovarian-insufficiency.

Conditions (track before release):
1. 15 of 37 sources are undated as written (incl. the BNF
   placeholder and several FSRH/CoSRH, BMS and NICE citations):
   add publication/update years or replace before release; do not
   invent dates.
2. The vasomotor-symptoms and patch/ring folds are present only as
   mentions inside the existing `menopause` and
   `combined-hormonal-contraception` hosts (7 core blocks each, no
   scoped blocks, hosts unmodified in this commit). If scoped-block
   preservation is required for the count, add them as explicit
   scoped blocks with needs-review; otherwise record the mentions
   as the fold.

Merge remains Yamamoto's sequential step after this PASS.
Copies/manifest under `hidden_files/aizen-e3e71ab4/`.
