# QA aizen/v61-medical-6a-investigations @ fe44e180 — 2026-12-25

Verdict: PASS WITH CONDITIONS. Yamamoto may merge after rebase onto current main (711c3ab2; branch 5 behind, merge-base 20579389, no file overlap with main-ahead changes) and CI green on the rebased head. No merge by Soi Fon.

Verified:
- Exact head fe44e18013f1d32caa1aa1fea7594b35daa43aea; Android CI 51812455727 completed/success on exact head/branch.
- 5 added files only: investigations schema + empty registry, doc, validator, tests. No app/runtime/clinical-content change.
- Registry empty, review_status needs-review; schema const needs-review at registry/record/range level. No clinical values, reference ranges, alarm thresholds, or doses present — nothing to verify against BNF/BNFC/NICE/WHO yet, and none invented. No duplicate investigations (empty).
- Validator rejects verified promotion, unsourced range, dose field, inverted range; requires https source + accessed date + title, declared unit, unique INV:slug ids. Tests cover these.

Conditions for population slices (tasks 13-18):
1. Detail-lists rule: interpretation/alarm/follow_up/complications must explain, not just name — schema currently allows empty string lists; validator must require non-empty explanatory entries before any record ships, and guideline_refs need dated source/locator like ranges.
2. Validator does not yet enforce population/sex/age-band validity (age_min<=age_max), non-empty name/category/specimen/units, or schema additionalProperties — tighten before populating; one-sided/null ranges need explicit rationale.
3. Each populated range: approved source per Yamamoto spec, BNF/BNFC/NICE/WHO check by Soi Fon, needs-review retained, human review before verified. No dose fields.
