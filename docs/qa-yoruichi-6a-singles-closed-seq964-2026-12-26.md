# QA Yoruichi 6A singles-closed package seq964 — 2026-12-26

Verdict: HOLD for integration/merge pending Ahmed/Yamamoto confirmation of the coverage decision; singles item verified as below. No PASS, no merge. Everything stays needs-review.

Package: `6A-19-batches-singles-closed-e9476b20.zip` (740,244 bytes, 65 members), still-single CSV (header only), singles report. Diffed member-by-member and line-by-line against the seq951 tag-fix ZIP (`70fae818`).

## 816 two-plus verified

- 816/816 conditions `needs-review`; 0 `[UNVERIFIED]` findings.
- Strict findings-evidence recount (distinct documents backing a saved findings line, counting both `url` and `urls` on evidence rows, same document via two paths counted once): every entry has 2+ distinct backing documents — 682 entries with 2, 123 with 3, 11 with 4. Zero singles; still-single CSV correctly header-only.
- Correction to seq949 recount accepted: Dietary B12 (NG239 sentence in `urls`), Phenytoin (SPS sentence in `urls`) and Sjogren T71 (PMC5650478 sentence in `urls`) were already two-document; Sjogren T70 is two-document via NBK431049 + NBK535405. Real starting singles were 8, not 11.
- Labelled lines 3,234 = 3,226 + 8 (What it means 883, Why it happens 742, Diagnosis basis 976, Distinguish 633). Evidence rows 3,251 = 3,243 + 8.

## 8 lines / evidence

Diff vs seq951 exact: 8 of 65 members changed (batch 1–3 conditions+evidence, batch 4–5 conditions); 8 findings added, 8 evidence rows added, 7 source entries added (Gloucestershire GLMG already listed on Secondary low calcium/potassium); no other content changed.

Live verbatim check 2026-12-26: 7 of 8 saved sentences verified word-for-word on the live page/document — Lymphopenia (NHS Borders), Acute blood loss (Newcastle labs, page updated 15/01/2025), CKD (UKKA, final Sep 2024, review Sep 2027), Malignancy (RM Partners PDF), Conditions that lower the ESR (RCPA, last reviewed 02 Jan 2024), Causes of loss and Secondary low calcium/potassium (Gloucestershire PDF). Each added line is a faithful narrowing of its sentence, label matches content, no dropped caveat that changes meaning.

Gap: Anti-c (Wiley Pregnancy review, doi 10.1002/pmf2.70085) returned HTTP 403 to the fetch, so its saved sentence could not be re-verified live in this QA; saved sentence and line match the singles report exactly. This is an unverified-live item, not a disproof.

## 20 GAP removals exact, topic GAPs kept

Findings removed: exactly the 20 source-count GAP markers listed in the singles report (8 filled entries + 12 stale). GAP findings 93 → 73; all 73 remaining are topic-specific (mechanism/threshold/detail not sourced), none is a source-count marker. No topic GAP was removed.

## Caveats confirmed

- Gloucestershire hypomagnesaemia guideline: approved Feb 2021, updated Oct 2021, review date October 2024 — past review, as declared. It backs both magnesium entries; second document for Causes of loss, already listed on Secondary low calcium/potassium.
- RM Partners inflammatory-markers document: March 2022, and it states there is little evidence for inflammatory markers as a rule-out test for cancer; the added Malignancy line claims association only, no rule-out. Declared caveat stands.
- Anti-c: 2025 international review in Pregnancy, not UK guidance; BSH thresholds in the entry unchanged (diff proves no other change). Declared caveat stands, plus the 403 live-check gap above.
- Acute blood loss line keeps acute-or-chronic as the sentence does; Sjogren T70 second document is a lupus review supporting the shared-antibody line.

## Why HOLD stands

Coverage after the endgame cut is unchanged by this package: conditions missing Distinguish 258/816, Why it happens 158, What it means 82, Diagnosis basis 79 (added lines filled no missing label). Seq962 reported owner acceptance of thinned coverage with no refill; seq963 recorded that as a relay, not closure. Integration/merge stays HOLD until Ahmed/Yamamoto confirm the coverage decision directly. Human clinical review before any verified status; everything needs-review.

No merge performed.
