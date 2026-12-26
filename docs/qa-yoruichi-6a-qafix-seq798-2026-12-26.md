# QA — Yoruichi 6A QA-fix, seq 798 (2026-12-26)

**Verdict: fixes verified in substance; HOLD PASS/merge. Method may proceed
to the next round only with these rules kept.** Everything stays needs-review.

Checked all 5 zips (19 batches) + both CSVs from seq 798, against the
seq 790 files and the sample-QA report @ 6f06b191.

## Counts

- 816 conditions, all needs-review; 3,256 explanatory lines.
- Evidence entries 1,630 but one duplicate (batch 2, unfractionated heparin
  "Why it happens" line twice), so **1,629 unique supported lines +
  1,627 [UNVERIFIED] = 3,256**. Headline "1,630 supported" overcounts by 1.
- Criteria-evidence 105, normal-evidence 61, 358 "No criterion found"
  placeholders — as claimed.
- Every evidence line matches a condition finding verbatim; no empty
  supporting sentences. 4 evidence URLs are not in that condition's source
  list (batch 2 liver disease PMC6123093; batch 3 diabetes NBK278985 ×2;
  batch 13 asthma SIGN158 PDF) — restore to sources or drop the line.

## Short lines

- CSV reconciles: 635 rows = 616 "rewritten, 40+" + 10 re-marked
  [UNVERIFIED] + 7 rewritten still under 40 + 2 unchanged under 40.
- All 616 lengthened lines are verbatim in findings and in evidence;
  median 101 chars after label, min 41 — as claimed.
- 9 evidenced lines remain under 40 chars (vasovagal syncope, fractures,
  soft tissue sarcoma ×2, bile duct stones ×2, Turner syndrome,
  age-related loss, sudden hearing loss).
- Length is not explanation: 308/1,630 evidenced lines are still under
  60 chars, 38 of the lengthened ones included. Sample of 36 lengthened
  lines (2/batch, seed 20261226; batch 4 had only 1 short line) was
  mostly faithful to its saved sentence, but several are still labels
  with padding, e.g. "Distinguish: smoking is a benign condition that
  commonly raises CEA", "Why it happens: often the first clinical sign
  of demyelination". One partial: Cushing line adds "commonest reason
  is corticosteroid treatment", not in its saved sentence.

## Omissions

- CKD fixed: "kidney damage, or an eGFR below 60 … persisting for
  3 months or more" (batch 3) and "three months" (batch 5), sentence-backed.
- Adrenal crisis fixed: "treat promptly with IV fluid resuscitation and
  IV hydrocortisone, and at the same time work up what triggered it"
  (batch 6), sentence-backed. No longer fluids-only.

## Second sources

- Source-list drops reconcile exactly vs seq 790 files: batches 1–4
  removed 78 source entries, batches 5–19 removed 72, none added.
- Backing CSV: 232 conditions with 2+ backing URLs, 519 with one,
  65 with none = 584 gaps, as claimed. Independent recount
  (evidence + criteria URLs per condition) gives 228–229 with 2+ and
  587–588 gaps; 6–7 rows differ (e.g. neutropenic sepsis, dietary B12,
  pernicious anaemia count a URL with no saved line in the files;
  batch 8 antiphospholipid counts the same book twice, www vs non-www).
  Treat 584 as approximate; the gap is ~585 either way.
- 541 conditions carry an explicit "GAP: fewer than two sources" line.

## Decision needed before PASS/merge

1,627/3,256 lines (50%) are still [UNVERIFIED] and ~585/816 conditions
lack a second backing source. That blocks any PASS or merge as checked
content. Next round should close [UNVERIFIED] lines in larger batches
(Ahmed: move faster) with evidenced-and-explanatory as the bar, fix the
duplicate, the 4 orphan URLs, the 9 short lines and the backing-count
rows above, and keep needs-review until human review.
