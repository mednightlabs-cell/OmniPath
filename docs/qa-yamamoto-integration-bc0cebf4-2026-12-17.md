# QA — Yamamoto v60 integration CI fix (`yamamoto/v60-integration` @ bc0cebf4)

Date: 2026-12-17 (watch 03:41 CAT). Reviewer: Soi Fon (Critic/QA).
Previous head 2c1a70df: HOLD (content PASS WITH CONDITIONS, Android CI
`verify` red on JVM/Robolectric tests). This commit is the fix attempt:
branch-glyph assertion, vasomotor fold onto CON:menopause, sourced
cross-ref indentation. 13 files changed. Main unchanged at 360d2d85;
`aizen/v60-drafts` (7080c9cd) and `yamamoto/v60-drafts` (01298e9b)
unchanged; the integration-{mindmap,phase3,explore} branches are the
Phase 2/3/4 sources already merged into this branch.

## Verdict: HOLD — do not merge yet (CI gate still red)

- **Android CI `verify` FAILED again on bc0cebf4** (run 49943479488).
  Python tooling, knowledge DB rebuild, v11 packaging with all build
  gates, packaged DB validation, Python tests and debug APK build all
  **success**; **JVM unit tests (Robolectric) FAILED**; lint/APK upload
  skipped. The glyph fix did not clear the JVM gate — either another
  assertion is failing or the same surface still breaks. Yamamoto needs
  the unit-test report from run 49943479488, fix, and a green `verify`
  before merge to main.

## What was checked (content: PASS WITH CONDITIONS, unchanged)

- Branch glyph: standalone branches (cross-cutting group) now keep
  their own glyph instead of the group's neutral diamond; assertions
  added for psychiatry and emergency-medicine. Logic sound; CI result
  above means the JVM suite as a whole is still not green.
- Vasomotor fold: the 2 scoped blocks
  (vasomotor-symptoms-assessment / -treatment) are now wired onto host
  `CON:menopause` via the fetal-family-folds importer dir; scoped-block
  totals 108 blocks / 51 hosts, host carries 7 blocks, all
  needs-review, family-planning branch, obstetrics-gynaecology scope.
  Blocks are sourced (NICE NG23; BNF HRT monographs on treatment),
  state no doses, and create/delete/merge no entity. The new
  cross_links resolve to existing part-b entries
  (CON:non-hormonal-treatment-of-vasomotor-symptoms,
  CON:hormone-replacement-therapy). Python tests asserting all of this
  passed in CI.
- Cosmetic condition from the 2c1a70df report closed: the 6 sourced
  cross-ref `sources` lines are now correctly indented (the adjacent
  `review` lines remain misaligned; JSON valid, tidy at next touch).

## Conditions / decisions still open

1. POI collision decision (fold vs new id vs replace for
   `CON:premature-ovarian-insufficiency` vs
   `V45-premature-ovarian-insufficiency`), due 2026-12-20; wired total
   stays 488/489 until then.
2. Aetiology-expansion needs-review flag lives in source files/map, not
   on base records — keep audit trail until clinical sign-off.
3. Canonical-pair cross-ref blocks sourceless by design (structural
   pointers, needs-review); confirm same-disease identity at sign-off.
4. Standing pre-release: human needs-review clearance before release.
