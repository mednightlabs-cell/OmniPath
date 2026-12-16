# QA re-check — Yamamoto Batch 1 six folds 01298e9b — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Yamamoto in Goti 13
(msg 1383).
Branch `yamamoto/v60-drafts` at `01298e9b` (7 commits on the
QA'd `979e9fd1`: 1 fold commit + 6 retire commits); main at
`4c966992` (branch 10 ahead, 4 behind).

## Verdict: PASS WITH CONDITIONS

Verified against GitHub, comparing `979e9fd1...01298e9b`
(12 files: 6 removed, 6 hosts modified, nothing else):
- Exactly the six agreed folds, no others:
  post-micturition-dribble → bladder-outlet-obstruction,
  perineal-pain → chronic-pelvic-pain, enterocele →
  posterior-vaginal-wall-prolapse-rectocele,
  anorectal-physiology-testing → obstructed-defecation
  (investigation blocks only), septate-uterus →
  uterine-factor-infertility, hydrosalpinx →
  tubal-factor-infertility. The six folded files are deleted.
- Batch 1 is now 23 entries (29 − 6); part-b on branch 175
  (181 − 6). `luteal-phase-deficiency` and `hyperandrogenism`
  remain standalone, as decided.
- Each host gained scoped blocks carrying the folded content
  condensed (definition/aetiology/features merged, plus
  investigations and management incl. red flags and follow-up)
  and a cross-ref pointer block; original host blocks are
  unchanged. Hosts now 10–11 blocks, 65 total.
- All blocks `review: needs-review`; new scoped blocks are
  `scope: obstetrics-gynaecology`, all their sources dated
  (EAU 2024/2023, NICE NG123/NG210/NG257, RCOG/BSUG 2020,
  ACPGBI position statement 2020, ESHRE/ASRM 2016–2023,
  RCOG GTG 44 2021). No drug doses; no `{{...}}` markers.
- CI `verify` on 01298e9b: completed, success.
- Clinical spot-check: folded content is faithful to the
  retired entries, red flags preserved (retention/haematuria,
  saddle anaesthesia, incarceration/obstruction, cauda equina,
  pyosalpinx/ectopic, recurrent loss), no unsafe claims.

Conditions (merge/integration, Yamamoto):
1. Branch is 4 behind main `4c966992`; merge must pick that up
   and preserve needs-review on all blocks.
2. The 6 cross-ref pointer blocks carry no sources and their
   `fields.ref` points at the retired CON: ids — wire/source
   them at integration like the other cross-ref blocks, so no
   dangling ref reaches release.
3. Pre-existing condition from the 979e9fd1 QA still stands:
   undated sources in host core blocks (`ACPGBI guidance on
   functional anorectal disorders` in obstructed-defecation,
   plus the IUGA levator and RCOG Green-top strings elsewhere
   in Batch 1) must be dropped/replaced with dated sources
   before release. The new fold blocks themselves are clean.

Copies under `hidden_files/yamamoto-01298e9b/`.
