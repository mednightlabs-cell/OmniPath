# v61 gate adjustment — development mode / review mode (2026-12-23)

Handed by Yamamoto (Pachat Goti 13 seq 84/86), relaying Ahmed: calculator
keeps working during development; strict refusal paused until Ahmed
prompts stop for clinical review. No merge by Soi Fon.

## Base

- `main` = `3e8b1335`, a squash of `soifon/v61-clinical-gate` @
  `ad2cfd02`; both trees identical (`562699c2`). The adjustment was based
  on the branch head `ad2cfd02` with no rebase/merge needed, so the new
  branch tree is main's tree plus this adjustment only.
- Branch: `soifon/v61-clinical-gate` @ `653ec66f` (6 file commits via
  contents API). Main not pushed; expansion branches 2–7 untouched; no
  dose content changed.

## Mode semantics

- **Development mode (default):** `BuildConfig.CLINICAL_REVIEW_MODE=false`.
  Every parseable dose calculates, including needs-review and
  non-verified categories, on weight and estimated-weight-from-age paths.
  Non-verified/needs-review results carry the warning "Development mode —
  strict clinical gate paused: this dose is not verified (…§4 label…).
  The calculation below is shown for development only; check the source
  before prescribing. Review mode refuses this calculation." and are
  flagged `needsReview`. Prose/BSA still never fabricate a number.
- **Review mode:** build with `-PclinicalReviewMode=true`. Strict
  R-D1/R-D2 exactly as before: needs-review never calculates; only
  `verified_structured` calculates; other categories return stored text
  plus exact §4 label, on weight, age-band and estimated-weight paths.
- Switch: Gradle property `clinicalReviewMode` → `CLINICAL_REVIEW_MODE`
  build flag; `calculateStoredDose`/`calculateWithOptionalAge` take a
  `reviewMode` parameter defaulting to the flag.
- Unchanged: D1 sidecars, `dose_validation`, `dose_key`, §4 labels,
  candidate worklist. Development-mode calculation promotes nothing.

## Files

- `app/build.gradle.kts` — `CLINICAL_REVIEW_MODE` build flag.
- `ClinicalDoseParser.kt` — mode-gated refusal, development warning.
- `ClinicalDosingLogic.kt` — mode threaded through weight/estimated-weight.
- `ClinicalDoseParserTest.kt`, `ClinicalDosingLogicTest.kt` — strict tests
  now run in review mode; new development-mode tests (default flag,
  unverified, needs-review, every category, prose, weight +
  estimated-weight).
- `docs/v61-clinical-gate-review-mode.md` — mode documentation.

## Verification

- Local: Python 158 tests OK; `build_knowledge` + `build_v11` exit 0;
  `verify_release` PASS (13 gates, review 20,488 needs_review, doses
  46,031 unverified); `verify_clinical_gate` PASS. No local Java, so JVM
  tests run in CI.
- Android CI on exact head `653ec66f`: run 51336708252 **success**
  (build gates, verify_release + clinical gate, Python tests, JVM
  Robolectric tests, assemble + lint).
