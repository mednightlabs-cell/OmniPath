# QA — Yoruichi 6A verification round batches 1–5 (Pachat seq 883), 2026-12-26

Verdict: HOLD stands — no PASS, no merge, needs-review draft only. Progress verified; method may continue to batches 6–10 with the fixes below.

## Counts — verified, with one wording correction
- Audit CSV: 448 explanation-rewrite rows in batches 1–5, of which 7 are exact duplicates, leaving 441 distinct rewritten lines (B1 130, B2 107, B3 81, B4 67, B5 56) — exactly as claimed.
- Remaining [UNVERIFIED] explanation lines B1–B5: 49/52/68/65/26 = 260 — exactly as claimed.
- Wording: 441/260 are not the whole denominator. Batches 1–5 hold 1,439 explanation lines (What/Why/Distinguish/Diagnosis): 1,179 without [UNVERIFIED] tag, 260 with. The 441 are this round's newly verified distinct lines.
- Every rewritten line_after is present verbatim in conditions findings and in the batch evidence file (0 mismatches); every row has URL + supporting sentence(s); line_before all carried [UNVERIFIED], line_after none.
- Still-single: 51 confirmed. Independent recount from evidence distinct URLs gives 766 two-plus / 50 single / 0 zero; the 51st is B1/T1 Lymphopenia, whose two Merck URL forms are one article (distinct-document rule), correctly kept single in the CSV. The six named new second documents (B2/T13 Obstetric haemorrhage, B2/T16 Type 3, B2/T18 Anti-K, B4/T37 Exercise-related rise, B5/T41 Non-specific mild rise, B5/T46 Other causes of a raised value) each show a 1→2 backing transition in the audit. 57→51 reconciles.
- 816/816 conditions needs-review, nothing promoted. Only 1 rewritten line under 60 chars.

## Sample — 30 rewritten lines (6/batch, seed 20261226) vs saved sentences
24 faithful and explanatory. 6 partial/thin/tangential:
- B2/T20 Myelofibrosis: saved sentence is prefibrotic disease (grade 0–1); line adds fibrotic grade 2/3, not in the saved sentence shown.
- B2/T13 Obstetric haemorrhage: drops the sentence's caveat that fibrinogen decline magnitude depends on cause/baseline/timing/resuscitation/assay.
- B4/T33 Raised without bacterial infection: procalcitonin early-stopping line; sentence says even in documented bacterial infection — context shift under this entry.
- B3/T26 Secondary low calcium and potassium: line labelled Diagnosis basis states a cause (low magnesium), mislabelled block.
- B1/T8 Warm AIHA: thin definition-only What it means.
- B5/T46 Other causes of a raised value: endoscopy-to-confirm-IBD line tangential to a raised-calprotectin entry.
Source mix of 448 rewrite rows: StatPearls/NCBI Books 200, PMC 88, NICE 16, NHS 11, Merck 5, other 128.

## Conditions to continue / lift HOLD
1. Batches 6–10 same method, but: no context-dropping caveats, block label must match content, line must belong to its entry, saved sentence must cover the whole line (myelofibrosis type).
2. Remaining 260 [UNVERIFIED] in B1–5 and 51 single-backed entries stay open; HOLD lifts only when verification completes across all 19 batches and a final sample passes.
3. Everything stays needs-review; human review before any verified status. No merge.
