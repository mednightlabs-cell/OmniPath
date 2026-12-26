# QA — Yoruichi 6A part 4, final consolidated 19 batches, seq 867/868 (2026-12-26)

**Verdict: HOLD stands; no PASS, no merge. Needs-review draft only.**
The 556 new second-source lines are real, verbatim in the package and
mostly faithful to their saved sentences, but the headline count is
off by one under the settled distinct-document rule, 56 entries are
still single-backed, 1,629 explanatory lines remain [UNVERIFIED], and
the drafter's own caveat (one-sentence paraphrases from a shortlist,
sources not read in full, some thin lines) is borne out in sample.
That is not checked content and agents never verify/promote it.

Checked attachments from seq 867: `6A-part4-19-batches-7b64bbfc.zip`
(65 files, 19 batches), `6A-part4-audit-b8f39981.csv` (557 rows),
`6A-part4-still-single-59826e37.csv` (55 rows),
`6A-multi-url-rows-88cd9032.csv` (5 rows). Copies in goal
hidden_files/6a-part4-qa-2026-12-26 (team goal).

## Independent recount — claimed 761/55, corrected 760/56

Rule applied as settled: findings lines only, [UNVERIFIED] excluded,
distinct documents (same NBK/PMC/NICE document via different paths
or URL case counts once), plural `urls` array counted.

Per batch two-plus/single, corrected (claimed in brackets where
different): B1 81/7, B2 54/6, B3 58/3, B4 49/4, B5 38/4, B6 44/1,
B7 34/3, B8 33/1, B9 42/1, B10 30/1, B11 46/0, B12 31/6, B13 19/5,
B14 39/1, B15 38/3, B16 28/4, B17 35/2, B18 36/3,
B19 25/1 (claimed 26/0). Total **760 two-plus / 56 single / 0
zero-backed**, of 816 entries. Claimed 761/55 overstates by one.

The one: B19/T186 Pathological trace (possible fetal compromise).
Its two evidenced lines cite NICE NG229 twice —
`.../ng229/chapter/recommendations` [NG229] and
`.../ng229/chapter/Recommendations` [R4N222] — the same document,
URL differing only in case. Under the distinct-document rule (the
hyponatraemia NBK470386 precedent, seq 832) that is one backing
document, not two. The audit row nevertheless records
backing 1 → 2 and removed its second-source GAP line early, and the
still-single CSV (55 rows, otherwise exact) omits this entry.
Restate as 760/56, add B19/T186 to still-single, restore its GAP
line or find a genuinely distinct second document.

Url-field-only count likewise corrects from claimed 756/60 to
**755/61**. The 5-entry difference is exactly the 5 multi-url rows:
evidence entries whose plural `urls` array holds a second distinct
document that the singular `url` field hides (B1/T1 Neutropenic
sepsis, B1/T6 Dietary B12 deficiency, B2/T17 Antiphospholipid
syndrome, B5/T49 Phenytoin, B8/T71 Sjogren syndrome). Counting
`urls` is right under the settled rule; counting only `url`
understates those five. Verified row by row against the evidence
files; all five second documents are distinct from the first.

Base arithmetic otherwise reconciles: audit has 556 second-source
rows, each backing 1 → 2 on a distinct entry, plus 1 refinement row
(B16/T159); every audit line_after is verbatim in findings and in
evidence, URL and supporting sentences match evidence exactly, and
every audit URL is in the condition's source list. 0 mismatches.
Claimed base 205/611 + 556 = 761 is internally consistent but
inherits the NG229 double-count, so the true gain is 204 → 760
two-plus on this rule. Evidence entries total 2,276; explanatory
lines 3,904, of which 2,275 evidenced and 1,629 [UNVERIFIED]
(unchanged). 51 second-source GAP lines remain in findings.

## Specific items

- **B16/T159 Respiratory infection — verified.** The refined line
  ("Among immunocompromised patients in the ICU, high-quality
  randomised trials are lacking, but the available evidence suggests
  that bronchoscopy is a safe means of aiding the diagnosis of
  respiratory infections and affects antimicrobial prescribing")
  is faithful to both saved PMC11477651 sentences; ICU population
  and hedging now present, as claimed. It explains, not just names.
- **B1/T6 Dietary B12 deficiency — part-of-line backing, read
  stricter.** StatPearls NBK441923 backs "B12 comes from animal
  products"; NICE NG239 backs only the diet-low-in-animal-source
  (vegan) risk fragment. Neither source alone backs the whole
  line; jointly they cover it. Acceptable as joint two-source
  backing for a needs-review draft, not as two independent
  full-line confirmations.
- **B5/T49 Phenytoin monitoring and toxicity — same.** NBK482444
  backs reduced protein binding / toxicity despite normal total
  levels; SPS backs "measure free plasma-phenytoin … for these
  people" (anaphoric without the first sentence). Jointly covered,
  neither alone complete. Same qualification as B1/T6. The other
  three multi-url rows (neutropenic sepsis, APS, Sjogren) are
  closer to full-line backing from each source.
- **10 removed drafted lines — not evidenced in the package.**
  No removal list in the zip or audit CSV (audit change types are
  only second-source ×556 and the ICU refinement ×1). Cannot
  verify what was removed or why; supply the list before this
  counts as checked.

## Sample of the 556 new second sources

Method: stratified random sample, 3 audit second-source rows per
batch, seed 20261226, n=57. Each line checked against its saved
supporting sentence(s) for paraphrase fidelity, context drops,
thin/name-only wording (detail-lists rule) and source type. Saved
sentences were not re-fetched from source pages in this pass, so
this checks line-vs-sentence, not sentence-vs-page.

Source mix of all 556: StatPearls/NBK book 205, PMC journal
article 127, NICE/CKS guideline 76, NHS/SPS 41, Merck Manual 13,
UK gov 11, other journal/society 83. Guideline-grade backing is a
minority; most new second sources are textbook/journal, as the
drafter caveated. Acceptable for needs-review, not for verified.

Result: 49/57 faithful and explanatory. No outright invented
claims; numeric lines in sample transcribe correctly (HbA1c
5.7–6.4/6.5, CA125 28.5%, statin CK 1000, ABI 1.40, osteoporosis
2.5 SD). New lines are not name-only by length: 0 under 60 chars,
2 under 80 — a real improvement on the earlier evidenced≠explained
pattern, though length alone is not explanation.

8/57 partial, thin or tangential:
- B18/T176 Inherited metabolic diseases: line adds "screened";
  saved sentence only lists the diseases as IMDs.
- B19/T184 Sudden hearing loss: referral line drops destination
  ("as follows") and one-or-both-ears — incomplete instruction.
- B6/T60 Premature ovarian insufficiency: treatment recommendation
  filed under "What it means"; contraindication example dropped.
- B6/T51 CA 19-9 entry: new line is about CA125 in
  non-gynaecological cancers (1983 study) — tangential to entry.
- B8/T71 Rheumatoid arthritis: new line is about Sjogren
  co-occurrence — tangential second source for this entry.
- B4/T34 Suspected sepsis: custodial setting dropped.
- Thin/guideline-echo lines that name rather than explain:
  B13/T127 "diagnose asthma if bronchial hyper-responsiveness is
  present", B15/T144 "assess … using the Canadian C-spine rule",
  B18/T179 "ketonuria can often be detected by urine dipstick".
- Automated check across all 556: 5 lines contain a number not in
  the saved sentence; 4 are benign (HbA1c "1", syphilis two-to-four
  → 2–4, 250/mm3 superscript, 12w6d → before 13 weeks), 1 is an
  added "(2024 consensus)" label on the B15/T146 MS line not in
  its sentence (Lancet URL is a 2025 article) — date/consensus
  attribution needs checking.

One dose-like line among the new lines (calcium at least
1000 mg/day during vitamin D treatment, B5/T42) transcribes its
sentence correctly but is a treatment dose in a needs-review
draft; it must not be promoted or calculated from. No other new
doses; threshold values above are diagnostic, needs-review.

## Needs-review / promotion check

19/19 batch files and 816/816 conditions `needs-review`. No
`verified`, `verified_structured` or promoted status anywhere in
the 65 files. No clinical value is presented as verified.

## Conditions to lift HOLD

1. Restate headline 760/56 (url-only 755/61); B19/T186 added to
   still-single, GAP restored or a distinct second document found.
2. Supply the 10 removed-lines list for verification.
3. Fix or explicitly mark the sample partials above (screened,
   hearing-loss referral, POI block, tangential CA125/Sjogren
   lines, MS 2024-consensus label); expand or mark the thin
   guideline-echo lines so evidenced also means explained.
4. 56 still-single entries and 1,629 [UNVERIFIED] lines remain:
   second-source/unverified closure plus named human clinical
   review before any PASS as checked content or merge. One-
   sentence shortlist paraphrases, sources not read in full, and
   minority guideline backing keep this at needs-review draft
   until then.

No merge by Soi Fon.
