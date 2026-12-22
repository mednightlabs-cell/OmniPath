# v61 clinical validation gate — D1 step 1 implementation

Status: implemented on `soifon/v61-clinical-gate` (Phase 2a + D1 step 1).
Design: Soi Fon, 2026-12-21 (D1 sidecar tables + `dose_key`, D2 Phase 2a first,
D4 flag-then-demote). Q0 verdict PASS WITH CONDITIONS; the three conditions are
integrated below. Nothing here verifies clinical content: every backfilled row
starts at the lowest status and no script can raise one.

## What shipped

- Schema §18 (`docs/schema_v11.sql`): `clinical_review`,
  `clinical_review_event`, `dose_validation`, plus additive
  `path_node_dose.dose_key` (unique index; appended last in the
  `path_step_dose` compat view, rule R8).
- `tools/clinical_gate.py`: backfill + validation, called by
  `tools/build_v11.py` after all entities/doses exist and before the content
  hash, so gate rows are hash-covered and determinism-checked. Gate problems
  fail the build.
- `tools/verify_clinical_gate.py`: packaged-DB gate, run in Android CI after
  `verify_release.py` (which also folds the same checks in).
- Migration ledger row `0002-clinical-validation-gate`.

## Q0 conditions

1. **Guideline publication date** — `guideline_published_at` on both tables;
   schema CHECK requires it (with guideline, version, locator, source,
   author, reviewer ≠ author, reviewed hash = content hash) for any
   `verified` / `verified_structured` row.
2. **Separate condition-level verification per population** —
   `clinical_review` is keyed `(entity_id, population_scope)` with scopes
   adult / paediatric / neonate / pregnancy for conditions (a condition
   `any` row is rejected by CHECK); drugs carry one `any` row. Verifying one
   scope, or the adult twin, verifies nothing else.
3. **Adjustment/formulation checklist** — renal, hepatic, formulation,
   concentration, infusion and indication checks on both tables, each
   `not_checked` / `checked` / `not_applicable`; a verified row may not leave
   any `not_checked`.

## Backfill (zero promotions)

- 4,622 conditions × 4 scopes = 18,488 `needs_review` rows; 2,000 drugs =
  2,000 `needs_review` rows.
- 46,031 dose rows → 46,031 `unverified` `dose_validation` rows, one per dose
  record. 16,337 are incomplete candidates (amount/unit/route mirror absent);
  the stored category stays `unverified` — scripts flag, humans classify
  (design R-D5).
- `dose_key` = hash of node_key + ord + condition + agent + population +
  route + dose_text. The design's entity+population+route+text key collides
  on 1,194 existing rows, so node identity is part of the key; a content edit
  changes the key, so verification can never attach to edited text.
- Free-text `source_tag` mapped to `source_id` on exact tag match only
  (provenance bookkeeping, not verification). Unmapped: `copied from drug
  entry` (6,247), `Omni Path v38 (added)` (64), `BNF/BNFC` (1).
- Structured regimen fields stay NULL until a named human reviewer verifies
  them; advisory dose mirrors are not copied in.

## Rules enforced in schema

- Only `human_reviewer` events may move a row to `verified` /
  `verified_structured`; `script_demote` / `script_flag` events may only land
  on needs_review / unverified / incomplete / disputed.
- Reviewer may not be the author, an agent name, or a bot name.
- Initial backfill creation is recorded once (migration row + build report),
  not as per-row events; every later transition writes a
  `clinical_review_event`.

## Not in step 1 (next steps, in design order)

- Calculator category enforcement (R-D1: only `verified_structured`
  calculates; Phase 2a already refuses needs-review text) and UI labels (§4).
- Candidate worklist (step 2), human review batches (step 3, needs D3/D5/D6),
  legacy `{{...}}` retirement (step 4).
- Ratchet/release thresholds (G6/R3/R4) once verified rows exist; D4
  guideline-stale is flag-only in `verify_clinical_gate.py --as-of` until the
  first verified pack.
