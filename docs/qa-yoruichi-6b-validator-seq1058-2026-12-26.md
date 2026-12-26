# QA — 6B validator fix, seq1058 (2026-12-26)

Verdict: **HOLD integration/merge — validator regression closed; needs-review record, no PASS, no merge.**

## Verified independently (sandboxed, SIXA_DIR = 6A singles-closed package)

- No graph attached/changed: both updated build packages rebuild all 10 previously submitted graphs **byte-for-byte** (sha256-identical to seq1051/1052 graphs: next five 175 items, pilot 215 items).
- One validator everywhere: standalone `validate_6b.py`, next5-build and pilot-build copies are byte-identical (sha256 `5dbd8948…`); same for `test_validator.py` (`acf9e04e…`).
- Validator **0 errors on both sets**: next five 175 items / 27 differentials all with evidence / 38 investigations (15 linked, 23 gaps, 98 linked 6A lines, 72 with sentence); pilot 215 / 43 / 40 (8 linked, 32 gaps, 64 lines, 47 with sentence).
- Dose check scope confirmed from source: only `supporting_sentences` under `evidence`/`evidence_6a` are skipped (quoted source text); every other string is checked, including investigations, gaps and copied 6A lines.
- `test_validator.py` passes on both sets: **9 inserted dose-like values in non-quoted fields fail** (explanation, distinguishing, diagnosis_basis, gap note, hyphenated, grams, units, weight-based, copied 6A line) and **1 inside a quoted supporting sentence passes**.
- Three exact-phrase exceptions verified: each occurs exactly once, inside 6A `criteria_variants` copied verbatim (validator enforces equality with 6A) — methacholine positive/negative thresholds in asthma-children:16 investigation, 24-hour urine protein threshold in pre-eclampsia:13 investigation. These are test-result thresholds, not dosing instructions. Note: phrase removal is global, so the same exact phrase elsewhere would also be masked; no other occurrence exists in the 10 graphs. Declared pattern limits stand (doses in words / mmol units may be missed).
- CHANGE-LIST 47 verified against the actual diff (seq1038 pre-resubmission graphs → seq1051 graphs): old and new sha256 in the list match the files; changed-item set is exactly the 47 listed (ACS 10, pancreatitis 8, asthma-children 11, pre-eclampsia 9, malaria 9), no item added/removed, nothing outside items changed, 47 why notes (drafter's explanations, not clinical review), 2 fluid amounts shown as [dose omitted].

## Remaining (unchanged)

- 70 synthesis differential comparisons await clinician check (CLINICIAN-CHECK, none checked); all items needs-review.
- Declared gaps stand: 23 + 32 investigation gaps, asthma acute guideline, pancreatitis fluids/analgesia, Sudan malaria protocol.
- Quoted evidence sentences carry doses — must not surface as dosing text at integration.

No merge before Soi Fon PASS and clinician review.
