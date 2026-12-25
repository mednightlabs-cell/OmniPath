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

## Soi Fon QA HOLD b080aaa response (2026-12-25, schema v2 proposal)

Soi Fon QA `b080aaa` (Pachat seq538; Yamamoto seq539): HOLD for merge
as clinically checked; acceptable only as explicitly needs-review
draft; no PASS on validator/tag removal alone. The batch files checked
(Yoruichi batches, Pachat seq356-497, 83 investigations) are **not in
this repo** and are not merged here; the registry stays empty. This
slice implements the schema/validator side so those errors cannot be
encoded when the batches are integrated, and lists the data-side
items that remain unresolved at source. At seq539 owner confirmation was pending; Yamamoto then relayed at
seq540 that the owner directly confirmed adopting the conditions
structure, so `conditions[]` is adopted. The qualitative/thresholds
schema remains a proposal for Yamamoto/Soi Fon re-QA.

Implemented (schema_version 2, validator + schema.json + tests):

1. Qualitative schema: `result_type` (quantitative /
   semi-quantitative / qualitative / categorical / imaging /
   endoscopy / physiological); `thresholds[]` separate from
   `reference_ranges[]` with kind, explicit comparator (inclusivity
   is the comparator; epsilon encoding such as `<30` stored as 29 is
   prohibited), `value_high` for between/equivocal bands, context and
   `method_or_lab` selector; `categorical_findings[]` for
   imaging/endoscopy/qualitative entries, which must not carry
   reference ranges and are never forced into numeric bounds.
   `conditions[]` structure (condition findings +
   `criteria_variants[]`, sourced, needs-review) for the batch 9 /
   full-detail format, adopted per Yamamoto seq540 relay of the
   owner's direct confirmation.
2. Structured-data guards: `age_min_years` explicit non-null on every
   range/threshold (null age applying an adult range to neonates is
   rejected); duplicate selector rows rejected (population/sex/age/
   unit/method/context picks exactly one row, plus `kind` for
   thresholds so diagnostic + equivocal + alarm bands for one
   assay/population are distinct rows, per Soi Fon QA HOLD f9c372e);
   age-band gaps for one selector (per kind for thresholds) rejected
   unless an `age_gap_rationale` sentence explains them; orphan
   bracket tags and UNVERIFIED markers rejected.
3. Fencing/completeness: `fencing[]` required and explanatory (where
   the entry does not apply: population, pregnancy/paediatric
   exclusions, assay/unit systems); context + method_or_lab required
   on every numeric row.
4. Detail lists: entries must explain in sentences (>= 40 chars,
   >= 6 words), not name-only cause lists; condition/variant findings
   and threshold labels likewise.
5. Provenance: every source (range, threshold, finding, condition,
   variant, guideline) requires title, https URL, real accessed date
   and locator.

Unresolved at source (not fixed here, no values invented; for
Yoruichi/Yamamoto correction with dated https citations, then Soi Fon
re-QA on the exact integrated head with CI): CSF protein neonatal
range, duplicate conflicting lab ranges, age-band holes, orphan tags,
ferritin/D-dimer FEU/INR/lactate/OGTT/HbA1c/FIT/ACR fencing gaps and
the other clinical completeness items, thin detail lists, and batch 12
retrofit provenance in the QA doc. Until then the batches remain
needs-review draft only; search-excerpt sourcing is not verification,
and human review is required before any verified status.
