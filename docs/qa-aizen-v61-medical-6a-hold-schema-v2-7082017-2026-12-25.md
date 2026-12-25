# QA re-check — aizen/v61-medical-6a-hold-schema-v2 @ 7082017 (2026-12-25)

Verdict: **HOLD** — one schema fix, then quick re-QA. Do not merge yet.

## Verified
- Exact head `70820179212d2390daf400bea5cdc05c4d47bad0`, 2 ahead / 0 behind main `8a44a4e4`; 5 files, schema/validator/tests/docs only.
- CI run `51847210104` (Android CI, push) completed/success on exact head, incl. Python tests.
- Registry empty: `schema_version 2`, `review_status needs-review`, `investigations []`. No clinical values, no dose/verified representable.
- Qualitative schema present: `result_type` enum; `categorical_findings[]` (finding, sentence interpretation, dated https source + locator, needs-review); categorical types must carry findings and must not carry `reference_ranges` (validator-enforced, tested) — not forced into numeric bounds.
- `thresholds[]` separate from `reference_ranges[]`: kind incl. `equivocal`, explicit comparator (`< <= > >= = between`, inclusivity in comparator, no epsilon encoding), `value`/`value_high` (between requires value < value_high, tested), unit, population/sex/explicit age band, context, `method_or_lab` selector, source + locator, needs-review.
- `method_or_lab` + context required on every range/threshold row (tested); explicit non-null `age_min_years`; duplicate range selectors and unexplained age gaps rejected; orphan tags/UNVERIFIED rejected; fencing + sentence detail lists required.
- Validator tests: 18/18 pass locally on exact-head files.

## Blocker
- Threshold duplicate/gap check reuses the range selector key (population/sex/age/unit/method/context) **without `kind`**. Reproduced: a diagnostic threshold plus an alarm threshold for the same selector is rejected as "duplicate selector row" (and open-ended age overlap). So diagnostic + equivocal + alarm bands for one assay/population — the core use case, e.g. an equivocal band below a diagnostic cut-off — cannot be encoded except by hacking differing `context` strings, which corrupts the fencing selector.
- Fix: include `kind` in the threshold duplicate and age-gap grouping keys; add a test with diagnostic + equivocal (between) + alarm thresholds sharing one selector passing, and same-kind duplicates still rejected.

## Conditions / notes (non-blocking once blocker fixed)
- `equivocal` kind currently accepts a one-sided comparator; require `between` for equivocal (or document why not) with a test.
- Qualitative/categorical entries still require non-empty `units` — allow empty units for categorical types or document an explicit "none" convention, so units are not invented.
- `any` + sex-specific rows for the same age band pass (selector ambiguity); decide precedence or reject overlap.
- `schema.json` alone does not encode the conditional rules (categorical vs ranges, between/value_high); the validator is the gate — keep it that way and say so in the doc.
- Schema title still says "proposal pending owner/Yamamoto confirmation" while conditions[] is adopted per seq540; update wording to match the governing record.

No merge performed. Yamamoto merges after PASS.
