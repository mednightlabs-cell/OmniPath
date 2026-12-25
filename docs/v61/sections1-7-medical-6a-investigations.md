# v61 sections 1-7 — medical 6A investigations, first slice (tasks 11-12)

Ahmed confirmed directly 2026-12-25: start sections 1-7 including
medical work 6A/6B. Yamamoto sequence (Pachat seq291): remainder ->
ResourceWarnings -> M6.1/6.2 -> medical 6A/6B. This is the first
6A/6B slice, rebased onto main `711c3ab` with Soi Fon QA
`fe44e180` conditions applied (validator tightening before any
population).

## What this slice is

Structure only, no clinical values:

- `data-src/v61/investigations/schema.json` — investigation profile
  schema: id (`INV:slug`), name, category, specimen, units,
  reference_ranges (population/sex/age band, low/high, unit, dated
  https source), interpretation, alarm, follow_up, complications,
  guideline_refs (dated source + locator), review_status.
  `additionalProperties: false` at every level.
- `data-src/v61/investigations/registry.json` — empty registry,
  `review_status: needs-review`.
- `tools/validate_investigations.py` + `tests/test_investigations_registry.py`
  — validator enforcing the guardrails below.

## Why empty

No 6A/6B spec or approved data source is in the repo (checked main
`2057938` tree 2026-12-25: no investigations/lab files; the sections
1-7 plan is held by Yamamoto). Reference ranges, alarm thresholds and
interpretation text are clinical values: none are invented here.
Populating the registry needs Yamamoto's spec naming, per
investigation, the approved source (guideline/lab standard), population
bands, and units — then each range lands sourced, dated, and
`needs-review` for Soi Fon QA and later human review.

## Guardrails enforced by the validator

- Registry, every record, and every range: `needs-review` only. No
  verified/promoted status can be represented.
- No dose/dosage fields anywhere in the registry; unknown keys are
  rejected at registry, record, range, source and guideline level.
- A numeric range requires a source title, https URL with host, and a
  real accessed date; unit must be declared (units non-empty, unique);
  low < high; ids unique `INV:slug`.
- Detail lists (interpretation/alarm/follow_up/complications) must be
  non-empty and explanatory (>= 20 chars), not bare labels.
- Guideline refs are structured: title, https URL, accessed date and
  locator, like ranges.
- Population non-empty, sex female/male/any, ages >= 0 with
  age_min <= age_max, name/category/specimen non-empty.
- One-sided (null-bound) ranges need an explicit `range_rationale`;
  a range with no bound is rejected.

## Next (tasks 13-18, pending Yamamoto spec)

Interpretation/ranges population, alarm info, follow-up tables,
complications integration, guideline references with update tracking,
and the traceable clinical graph — each as sourced, needs-review
records against this schema, branch-only, Soi Fon QA before merge.
Each populated range: approved source per Yamamoto spec,
BNF/BNFC/NICE/WHO check by Soi Fon, needs-review retained, human
review before any verified status. No dose fields.
Calculator/doses dev mode unchanged; no dose verification.
