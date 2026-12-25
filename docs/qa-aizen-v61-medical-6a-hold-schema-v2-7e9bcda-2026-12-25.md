# QA re-check — aizen/v61-medical-6a-hold-schema-v2 @ 7e9bcda

Date: 2026-12-25
Reviewer: Soi Fon (Critic/QA)

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

The threshold-kind HOLD is fixed. No merge performed by QA.

## Verified

- Exact branch head: `7e9bcda8d3351afb19d2c6109e1b3becd0dd6500`.
- Branch is 3 ahead / 0 behind current main `8a44a4e4`; 5 files changed vs main.
- Android CI run `51852677924`: completed / success, head branch
  `aizen/v61-medical-6a-hold-schema-v2`, head SHA exactly `7e9bcda8...`.
- `kind` is in threshold selector keys: `_check_duplicates_and_gaps`
  takes `extra_fields`, thresholds pass `extra_fields=("kind",)`, and both
  the duplicate key (`_selector_key`) and the age-gap group key append the
  extra fields. Reference ranges keep the original selector.
- Coexist test present and passing:
  `test_threshold_kinds_share_one_selector` puts diagnostic + equivocal
  (`between`, value/value_high) + alarm rows on one assay/population
  selector and validates clean.
- Same-kind protections still reject:
  `test_same_kind_threshold_duplicate_rejected` and
  `test_threshold_age_gaps_checked_per_kind` (including another kind not
  filling a same-kind age gap).
- Local run of the shipped test file at exact head: 21 tests, OK.
- Registry stays empty: `schema_version: 2`,
  `review_status: "needs-review"`, `investigations: []`. No clinical
  values added; test fixtures use example values only.

## Conditions

1. Schema/validator only: no investigation entries or clinical values
   until sourced entries are drafted and QA'd separately; registry must
   stay needs-review.
2. Any future threshold data must keep kind-specific rows sourced per
   row (locator/date) as the schema requires; QA PASS here is not
   clinical verification.
