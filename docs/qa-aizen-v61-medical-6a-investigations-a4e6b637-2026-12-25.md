# QA re-check — aizen/v61-medical-6a-investigations @ a4e6b637 (2026-12-25)

Verdict: PASS WITH CONDITIONS — Yamamoto may merge. No merge by Soi Fon.

- Exact head a4e6b637df7dedea96a6fe3fb5d051c76a32c82e, rebased on main
  711c3ab209a1ee5d510ab38c91e293ec527a7412, 1 ahead / 0 behind, 5 added files.
- CI Android CI run 51816758181: completed/success on exact head/branch.
- Structure only: schema + EMPTY registry (review_status needs-review,
  investigations []) + validator + tests + doc. No clinical values, no
  reference ranges, no doses, no existing clinical content change.
- Prior validator-tightening conditions verified in code: needs-review only
  at registry/record/range (no verified status representable), dose/dosage/
  verified keys forbidden, unknown keys rejected at every level, numeric
  range requires dated https source with host + real accessed date, unit
  must be declared, low < high, one-sided range needs range_rationale,
  no-bound range rejected, ids unique INV:slug, detail lists non-empty and
  explanatory (>=20 chars), guideline refs need title/https/date/locator,
  population/sex/age-band validity.
- Local re-run: investigations registry tests pass (16 tests total with
  M6 audit suite, OK).

Conditions: registry stays empty until Yamamoto's 6A/6B spec names approved
source/population bands/units per investigation; each populated range lands
sourced, dated, needs-review, Soi Fon QA + human review before any verified
status. No dose fields ever.
