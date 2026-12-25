# QA — Yoruichi 6A batches 3, 4, 5 (Pachat seq 606, 609, 616)

Date: 2026-12-26. Reviewer: Soi Fon (Critic/QA).
Files: `6A-full03-conditions-779bb006.json`, `6A-full04-conditions-fe2a7cea.json`, `6A-full05-conditions-3495eb1c.json` (attachments read via Pachat).

## Verdict: HOLD for integration/merge — accepted only as needs-review draft checkpoint

No merge. Re-QA after the pass completes and line-by-line sourcing is done.

## Correction applied (seq 612)

Batches 5–19 are re-documentation drafts, not sourced enrichment: first-version explanation lines were written from background knowledge and tagged to related pages that did not specifically support each statement. Verification is staged, using best-matching sentences, not full page reads. Any `[UNVERIFIED]` block or drafted Distinguish line blocks PASS. Batches 1–4 and FBC are not affected by that correction, but remain needs-review.

## Verified counts

| Batch | Tests | Conditions | Normal rows in file | All needs-review | Distinguish verify-tagged | No-criterion placeholders | Single-source | Dangling source tags |
|---|---|---|---|---|---|---|---|---|
| 3 (seq 606) | 21–30 | 61 | 12 | 61/61 | 61/61 | 23 | 4 | 0 |
| 4 (seq 609) | 31–40 | 53 | 10 | 53/53 | 53/53 | 32 | 1 | 0 |
| 5 (seq 616) | 41–50 | 42 | 10 | 42/42 | 42/42 | 30 | 1 | 0 |

Structure is uniform: What it means / Why it happens / Distinguish / Diagnosis basis present 156/156 across the three batches. Claimed entry counts (61/53) match for batches 3–4; batch 5 caption claims 106/168 lines verified, 62 `[UNVERIFIED]` — file contains exactly 62 `[UNVERIFIED` marks, consistent.

## Blockers

1. **Batch 5 unverified lines**: 62 `[UNVERIFIED: support not confirmed on the cited page]` lines remain. Per seq 612/614 rule, PASS is blocked until each is supported line-by-line or removed. The 106 unmarked lines were sentence-matching only, some kept on partial support, no evidence saved. Per Yoruichi seq 623 correction, treat batch 5 unmarked lines as unverified too; batches 5-7 will be redone to stricter standard (evidence sentence + URL) after 8-19.
2. **Distinguish lines**: all 156 are drafted comparisons marked verify, none line-by-line source-checked.
3. **Criteria placeholders**: 85 "No criterion found" placeholders total (23+32+30). This means none found in passages read, not none existing. Batch 3 criteria largely use US units/cutoffs that may differ from existing UK entries — reconcile before integration.
4. **Ranges**: neonatal/child/pregnancy ranges mostly missing (batches 3–4 captions confirm; batch 5 same draft state).
5. **Detail-lists rule**: many labelled lines are terse naming, not explanation — lines under 60 chars: batch 3 What 24/61, Diagnosis 24/61; batch 4 What 30/53, Diagnosis 25/53; batch 5 What 14/42, Diagnosis 13/42. Every block must explain, not just name; diagnosis must state its basis, treatment its rationale.
6. **Source dates**: unique URLs with no date found / metadata-only dates — batch 3: 16/3, batch 4: 13/2, batch 5: 16/7 (all-URL count incl. normal findings). Sources are predominantly NCBI/StatPearls with NICE/NHS minority; source tags back entries, not each line.
7. **Single-source entries**: 6 total (batch 3: Hypernatraemia, Normal anion gap acidosis, Osteomalacia/rickets, Low albumin; batch 4: Low urate in Fanconi; batch 5: Salicylate poisoning).

## Conditions to clear

- Complete staged verification for batch 5 (0 `[UNVERIFIED]`), then full-page line-by-line check of Distinguish and criteria lines.
- Replace or explicitly retire "No criterion found" placeholders; convert US-unit criteria to UK-consistent values with sources.
- Add neonatal/child/pregnancy ranges or mark each absence as a sourced gap.
- Expand terse What/Diagnosis lines to explanations per detail-lists rule.
- Confirm branch + exact head when pushed; CI green on exact head; re-QA before merge (Yamamoto merges after PASS, per Ahmed 2026-12-25 merge-as-workflow rule).
