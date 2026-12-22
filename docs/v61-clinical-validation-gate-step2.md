# v61 clinical validation gate — step 2 (R-D1 + UI labels + candidate worklist)

Status: implemented on `soifon/v61-clinical-gate` after D1 step 1 (`76510daf`),
per Yamamoto's hand-off (Pachat Goti 13, 2026-12-22). Design §4/§6 G3/R2/§7/§8
Step 2/§9 Q2/Q6. Nothing here verifies clinical content, promotes a dose, or
changes dose content. Human review batches wait for Ahmed's D3/D5/D6.

## R-D1 calculator category enforcement

- `DoseValidationCategory` (ClinicalDoseParser.kt) mirrors
  `dose_validation.category`: `verified_structured` / `parsed` /
  `reference_only` / `unverified` / `incomplete`, with the exact §4 labels.
  Unknown stored values fall back to `unverified` — never a promotion.
- Every parsed stored dose defaults to `UNVERIFIED`. Parser classification
  (PARSED/RANGE) is not a safety category; a stated cap or source tag never
  promotes a dose (R-D3/R-D5). Manually editing calculator fields keeps the
  picked line's category.
- `calculateStoredDose` refuses unless category is `verified_structured`:
  refusal returns stored text (markers stripped) + the exact §4 label, with
  `perDose`/`perDay`/uncapped amounts null — never a number. Needs-review
  text refuses regardless of category (R-D2, checked first).
- `calculateWithOptionalAge` applies the same gate before weight, age-band
  and estimated-weight handling (R-D4: an estimated-weight result is a
  calculation, verified_structured only, still labelled estimated).
- **Plain consequence:** no dose is `verified_structured` yet (46,031/46,031
  `unverified`), so the calculator currently refuses every stored dose and
  shows it as labelled stored text. That is the intended gate, not a bug.
  Volume/tablet conversions only run on a calculated amount, so they cannot
  bypass the refusal.

### What is / is not wired at runtime

- Care-path doses: **wired.** `KnowledgeDb.pathDoses` LEFT JOINs
  `dose_validation` on `dose_key` and reads the stored category at runtime
  (missing row → `unverified`).
- Dose calculator: **not DB-wired, by construction.** Its lines come from
  drug-page Dosing section text, which carries no `dose_key`, so there is no
  honest row to look up; category defaults to `UNVERIFIED` and the plumbing
  (`StoredDose.category`, `DoseCalc.category`) is explicit and tested.
  Wiring the calculator to verified doses needs a dose_key-bearing source
  for drug dosing lines (or structured verified regimens) — future work,
  to be designed with the first human review batch. No runtime promotion
  path exists: category can only arrive from `dose_validation` data written
  by named human review.

## UI labels (§4 / Q6 / R-D6)

Exact §4 label shown on: calculator result (Status row + warning) and
regimen dropdown and stored-text panel (ClinicalDose.kt); care-path detail
card, compare cell and care-path export text (PathScreen.kt, runtime
category); mind-map dose lines incl. outline/share (MindTreeStages.kt,
runtime category); drug-page Dosing section and entity export/share/print
text (EntityScreen.kt, default unverified — section text is not a
dose_validation row). No raw `{{ }}` markers on these surfaces
(`doseDisplayText` / `cleanDisplayText` strip them).

Remaining surfaces (not labelled in this step): generic section prose that
mentions doses outside a Dosing heading (condition/drug body text, mind-map
branch prose derived from step detail/attrs), and the infusion/drip-rate
arithmetic tools (user-entered prescribed rates, no stored dose). Labelling
prose mentions needs a per-line category source that does not exist yet.

## Candidate worklist (design §8 Step 2)

`tools/clinical_candidate_worklist.py` reads the built DB read-only
(`dose_validation` + `path_node_dose`) and emits deterministic JSONL rows
plus a counts summary: parsed/incomplete candidate (amount/unit/route
mirror), cap presence, population, per-kg, needs-review marker/source tag,
and a priority tier (1 = child/neonate per-kg … 5 = incomplete adult).
Flags never change the stored category (R-D5); no wall-clock in output.

Counts on the current built DB (46,031 doses, all stored `unverified`,
0 promotions): parsed_candidate 29,694; incomplete_candidate 16,337;
cap_present 7,100; per_kg 11,938; needs_review_source_tag 14,527;
needs_review_marker 0. Priority tiers: 1: 9,644 · 2: 10,287 · 3: 2,294 ·
4: 15,310 · 5: 8,496. Population: adult 26,070 · child 16,899 ·
neonate 3,030 · any 30 · pregnancy 2.

## Tests

- Kotlin: one test per category (calculate/refuse, parsed-with-cap),
  exact-label and from-storage tests, needs-review-overrides-verified,
  non-verified refusal on weight/age/estimated-weight paths. Existing
  arithmetic tests now construct `verified_structured` doses explicitly;
  assertions unchanged.
- Python: `tests/test_clinical_candidate_worklist.py` (flags, tiers, order,
  stored category unchanged, summary, determinism).

## Remaining

- Human review batches (Step 3) — waiting on Ahmed D3 (release thresholds),
  D5 (high-alert list), D6 (named human reviewers/pace). Agents never verify.
- Calculator runtime lookup once drug dosing lines carry a dose_key /
  verified structured regimens exist.
- Legacy `{{...}}` retirement per entity after verification (Step 4).
- Ratchet/release thresholds (G6/R3/R4) once verified rows exist.
