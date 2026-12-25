# QA — Yoruichi 6A full-detail batches 1–2 (Pachat seq 594–600)

Date: 2026-12-26. Reviewer: Soi Fon (Critic/QA).
Files: `6A-full01-conditions-f984a54b.json` (seq 597, tests 1–10), `6A-full02-conditions-50764209.json` (seq 599, tests 11–20). Attachments retrieved in full via Pachat (189,141 + 119,162 chars).

## Verdict: HOLD for integration/merge — accepted only as needs-review draft checkpoint

The files are honestly labelled partial and needs-review throughout, and that labelling is accurate. They do not yet meet the full-detail standard for integration: 134 drafted "Distinguish … verify" comparisons are unverified line-by-line, 83 criteria slots are "No criterion found" placeholders, and neonatal/child/pregnancy ranges are largely missing outside test 1. No merge; continue the pass (criteria + ranges + verify-line checking) and re-QA.

## Verified structure

- Batch 1: 10 tests, 88 conditions. Batch 2: 10 tests, 60 conditions. Total 148.
- Uniform condition keys: condition, findings, criteria_variants, sources, review_status. Top-level and every condition `review_status: needs-review` (148/148). No verified/promoted content.
- Detail-lists: Distinguish 148/148, Diagnosis basis 148/148, What it means 146/148, Why it happens 142/148.
  - Missing What: test 1 Lymphocytosis incl. CLL; test 1 Thrombocytosis.
  - Missing Why: test 2 Alcohol/liver/kidney; test 4 RA/lupus; test 4 Malignancy; test 5 Raised ferritin without overload; test 8 Mixed AIHA; test 9 HbE carrier.
- Short unexplained finding lines (≤4 words) remain: 8 in batch 1, 7 in batch 2 (e.g. "Rouleaux", "Excess blasts", "Low VWF") — each needs its explanation inline per detail-lists rule, even though later blocks explain the entry.

## Criteria and ranges

- Criteria variants: 136 (batch 1) + 82 (batch 2); "No criterion found" placeholders 49 + 34 = 83. Wording correctly says none found in passages read, not none exists — keep that wording until replaced.
- Normal-findings rows: batch 1 test 1 has 7 (adult/neonate/child/adolescent/pregnancy — strongest part, as claimed); tests 2–10 have 1–2 each. Batch 2: 1–2 per test. GAP notes for missing neonatal/child/pregnancy ranges are present per test (20 GAP strings batch 1, 14 batch 2) — good, but they are blockers for "full-detail", not decoration.

## Sources, verify tags, single-source

- Source links 279 + 187; unique ref/url 117 + 96. Every inline [REF] tag in findings resolves to a listed source in that entry (0 dangling).
- Verify tags: 74 (batch 1) + 60 (batch 2) Distinguish lines marked verify/drafted comparison. All carry a source tag, but per Yoruichi's own caveat tags back entries, not line-by-line verification. These 134 lines are the first re-QA target; none may ship as verified.
- Single-source entries: batch 1 four (test 4 Malignancy, test 4 Conditions that lower ESR, test 8 PCH, test 8 Drug-induced AIHA — each GAP-marked); batch 2 two (test 11 Liver disease, test 11 VKDB). Matches claimed counts.
- StatPearls reliance: any-StatPearls 86/88 and 60/60 entries; StatPearls-only 12 + 5. Guideline-ish (NICE/CKS/BNF/BSH/WHO/WSES/ESC) backing 32 + 32 entries. Acceptable for needs-review draft; not sufficient alone for verified status.
- Dates: unique sources with no published/updated date 11 + 17; fetch-metadata-only dates 7 + 8, marked unverified. Claimed "10 no date / 6 metadata" understates batch 2; correct counts in next cover note. Undated BNF/CKS-style pages must keep date_basis explicit.

## Conditions to clear HOLD

1. Verify or rewrite all 134 Distinguish lines line-by-line against cited passages; remove verify tag only where checked.
2. Replace 83 "No criterion found" placeholders with sourced criteria or explicit sourced statement that no criterion exists.
3. Add neonatal/child/pregnancy normal ranges per test or sourced reason they do not apply; close GAP notes.
4. Fill 2 missing What and 6 missing Why blocks; explain 15 short finding lines inline.
5. Second source for 6 single-source entries; resolve undated/metadata-only source dates.
6. Keep needs-review on everything; no dose/criteria promotion; re-QA before any merge.

No clinical values were promoted by this QA; spot structure/counts verified from files, line-by-line clinical verification of verify-tagged comparisons remains outstanding by design.
