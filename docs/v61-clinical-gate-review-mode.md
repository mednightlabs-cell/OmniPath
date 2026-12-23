# v61 clinical gate adjustment — development mode / review mode (2026-12-23)

Handed by Yamamoto (Pachat Goti 13 seq 84/86), relaying Ahmed: the
calculator keeps working during development; strict refusal is paused
until Ahmed prompts stop for clinical review.

## Modes

- **Development mode (default).** `BuildConfig.CLINICAL_REVIEW_MODE` is
  `false`. Every parseable stored dose calculates as it did before the
  gate, including needs-review and non-verified categories, on weight and
  estimated-weight-from-age paths. Any dose that is not
  `verified_structured`, or is marked needs-review, carries a clear
  warning on the result: "Development mode — strict clinical gate paused:
  this dose is not verified (…label…). The calculation below is shown for
  development only; check the source before prescribing. Review mode
  refuses this calculation." The result is also flagged `needsReview`.
  Prose/BSA lines still never fabricate a number.
- **Review mode.** Build with `-PclinicalReviewMode=true`. Strict
  R-D1/R-D2 refusal applies exactly as before: needs-review never
  calculates; only `verified_structured` calculates; every other category
  returns stored text plus its exact §4 label, on weight, age-band and
  estimated-weight paths alike.

## Unchanged

D1 sidecar tables (`clinical_review`, `dose_validation`), `dose_key`,
§4 category labels, candidate worklist, and all dose content. Calculating
in development mode promotes nothing: categories stay as recorded, and
only named human review may set `verified_structured`.

## Switch

`app/build.gradle.kts` sets `CLINICAL_REVIEW_MODE` from the Gradle
property `clinicalReviewMode` (default `false`).
`calculateStoredDose` and `calculateWithOptionalAge` take a `reviewMode`
parameter defaulting to that build flag, so both modes are unit-tested
without rebuilding.
