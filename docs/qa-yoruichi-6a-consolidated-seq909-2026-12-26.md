# QA — Yoruichi 6A consolidated package seq 909, 2026-12-26

Verdict: HOLD stands — no PASS, no merge, needs-review draft only. The consolidated package is accepted as the package of record.

## Verified
- Attachments retrieved in full: consolidated 19-batch ZIP (65 files), audit CSV (1,396 rows), still-single CSV (20 rows).
- Counts exact per batch and total: 3,068 supported explanation lines / 861 [UNVERIFIED] (B1 349/49, B2 240/52, B3 224/68, B4 188/68, B5 173/26, B6 166/58, B7 126/55, B8 133/30, B9 160/49, B10 126/24, B11 162/64, B12 117/58, B13 74/40, B14 146/46, B15 143/60, B16 134/25, B17 150/37, B18 150/35, B19 107/17).
- 816/816 conditions needs-review; 0 dangling citation refs.
- Consolidation scope correct: file hashes match assembled current scopes (1-10 from seq 900, 11-15 from seq 897, 16-19 from seq 903) except two condition files with small corrections — B1/T1 Lymphopenia GAP line added, B4 two citation tags corrected to existing refs ([LASPB]->[LASP], [SPTLS]->[TLSSP]). No content loss.

## Single-source 20 vs 21 — resolved: 20 is correct, Yoruichi right
- B3/T21 Chronic lymphocytic leukaemia has two distinct supporting documents: StatPearls NBK470433 [SPCLL] and the iwCLL Blood guideline [iwCLL], the latter backing a Diagnosis basis line. My seq 912 recount missed it (lowercase ref), so 21 was my error; corrected to 20.
- B1/T1 Lymphopenia stays single: [MERCKL] and [R4N204] are the same Merck Manual article under different URL paths, one distinct document, GAP line present.
- Still-single list (20, all batches 1-5) verified entry by entry against the ZIP.

## Remaining blockers
1. 861 [UNVERIFIED] explanation lines and 20 single-backed entries stay open.
2. T155 Acute upper GI bleeding still lists NICE CG184 (dyspepsia) alongside CG141 — remove CG184 from the bleeding entry.
3. Duplicate-reading line pairs in tests 7, 22, 60, 69, 110 remain as noted.
4. Everything stays needs-review; human review before any verified status. No merge.
