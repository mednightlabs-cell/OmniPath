# QA — Yoruichi 6A part 1 final, seq 826 (2026-12-26)

**Verdict: part 1 verified with a counting correction; HOLD PASS/merge,
needs-review only. No merge.**

Checked the seq 826 zip (19 batches, 65 files) + audit CSV (92 rows)
against the step-2 package (seq 806, QA @ f82ed461).

## Verified as claimed

- **76 → 0 entries with no supported line: true.** All 816 conditions
  now have at least one evidence-backed line; evidence total
  1,628 → 1,720 (+92 exactly). CSV covers exactly the 76 entries
  (60 with 1 new line, 16 with 2).
- **92 lines verbatim + URL: true.** Every CSV line_after matches a
  finding verbatim and an evidence entry exactly; supporting_sentence
  is in that evidence entry's saved sentences; URL matches and is in
  the condition's source list under the cited ref. 0 mismatches.
  Sample of 12 (seed 20261226) faithful to saved sentences; numeric
  lines (CLL 5x10^9/L, HbA1c 42–47, mixed DKA/HHS thresholds, BNP
  35/125, PVR 400 mL) transcribe their sentences correctly. One
  context drop in sample: bronchoscopy line omits the sentence's
  immune-dysfunction population. One new line under 60 chars
  (Lewis-negative CA 19-9, 49).
- **[UNVERIFIED] unchanged: true.** 1,629 [UNVERIFIED] explanatory
  lines, same as step 2; criteria-evidence 105 and normal-evidence
  61 unchanged in count.
- **Needs-review: true.** 816/816 conditions needs-review.

## Counting correction — 65 → 0 and 232 → 251 not verified as stated

The backing-source counts mix definitions. 11 of the 76 entries had
no supported line yet are counted as already having 1 backing source
(cited only in [UNVERIFIED] lines), which is how 65 (not 76) is the
starting zero-backing count. 10 of the 19 entries claimed to reach
2+ backing sources still have only **one** distinct evidence URL —
the second "source" supports no saved line (e.g. both hyponatraemia
entries: HYNA and SPHYPONA are the same StatPearls chapter
NBK470386; metabolic alkalosis: both new lines cite the same URL).
The 10: hyponatraemia hypo/euvolaemic, low total/LDL cholesterol,
second-degree heart block, other valve disease, pancreatitis,
multiple sclerosis, kidney impairment and diuretics, sleepy drivers,
metabolic alkalosis.

Under one consistent rule (distinct evidence URLs per entry, the
rule flagged in the step-2 QA): 0 backing 76 → 0, 1 backing
538 → 605, 2+ backing **202 → 211** (216 counting distinct refs).
The 232 → 251 headline should be restated under a stated rule; a
source cited only by an [UNVERIFIED] line is not a backing source
for a saved line, and the GAP lines removed from those 10 entries
(29 removed in total) were removed early.

## Remaining gaps (as declared, confirmed)

Second-source pass incomplete (605 entries still single-backed under
the consistent rule), 224 under-60 lines left as complete, 1,629
[UNVERIFIED] lines. No PASS or merge as checked content; needs-review
stands until unverified lines close and human review happens.
