# QA — Yoruichi 6A evidence files, sample check (2026-12-26)

Requested by Yamamoto, Pachat seq 791. Closeout seq 790. **Verdict: HOLD
extending the method unchanged; needs-review draft only, no PASS, no merge.**
The evidence-capture method is sound and counts are exact, but "evidenced"
currently includes many name-only lines and source-count-only second sources.
Fix the four rules below first, then the next round can proceed.

## Scope checked

Latest file per batch retrieved from Pachat (conditions seq 777–788/720–735,
evidence, criteria-evidence, normal-evidence): 19 condition files,
19 evidence files, 18 criteria-evidence files (batch 16 none),
9 normal-evidence files. Copies in goal hidden_files/6a-evidence-sample-2026-12-26.

- Counts reconcile exactly: 816 conditions, 3,256 explanatory lines
  (What/Why/Distinguish/Diagnosis basis), 1,587 evidence entries,
  1,669 `[UNVERIFIED` marks; 1,587 + 1,669 = 3,256.
- Criteria-evidence 105 entries; normal-evidence 61 entries;
  358 "No criterion found" placeholders — all as claimed seq 790.
- All 816 conditions and all 19 files `needs-review`; no promotion.
- Integrity: every evidence line matches a condition finding verbatim,
  every evidence URL is in that batch's sources, no empty supporting
  sentences, no duplicate evidence entries, no evidenced line still marked.
- Single-source: batches 5–19 zero as claimed; batch 1 still has 1.

## Sample: 57 evidence lines (3 per batch, seed 20261226)

Most lines are faithful to their saved sentence. Spot-checked sentences
in place: hypernatraemia PMC-10175862 and adrenal ACTH PMC-4880116
verbatim on page; NICE NG237 fetched text truncated before the CRP
recommendation (not disproved).

Blocking pattern — evidenced ≠ explained (detail-lists rule):
635/1,587 evidenced lines are under 40 characters, 896 under 60
(e.g. "Diagnosis basis: biopsy", "What it means: measles",
"Distinguish: looks like PCOS", "Why it happens: trauma").
In the 57-line sample, 33 were under 60 characters. These are supported
labels, not explanations; counting them as done overstates progress.

Partial / context-dropped support in sample:
- CKD "kidney damage or an eGFR below 60" — sentence adds persisting
  ≥3 months; omission changes the definition.
- Adrenal crisis "treat with intravenous fluids" — sentence also requires
  IV hydrocortisone promptly; fluids-only line is unsafe if read alone,
  and it sits under Diagnosis basis.
- Hypertension "repeated or out-of-office readings" — sentence supports
  repeated office readings only.
- Parvovirus B19 line generalises a fetal (after 20 weeks) sentence.
- AMH "reflects follicle pool" vs sentence "may reflect functional
  ovarian reserve" with predictive-accuracy caveat dropped.
- After aortic repair: surveillance sentence is about aneurysm diameter
  surveillance, not post-repair follow-up — context mismatch.
- Typical bacterial pneumonia "usual bacterial lung infection" — sentence
  lists pathogen classes, does not support "usual".
- Inherited metabolic diseases "urgent confirmatory tests" — sentence is
  newborn-screening follow-up, context dropped.

## Title-picked second sources, batches 1–4

Identified by diffing against the full-detail files (seq 597/599/606/609):
exactly 10 added PMC links. All 10 titles are on-topic. But only 4 back
any line (liver disease, hypernatraemia, normal anion gap acidosis,
osteomalacia/rickets). Six back nothing — malignancy/ESR, paroxysmal cold
haemoglobinuria, drug-induced immune haemolytic anaemia, vitamin K
deficiency bleeding, low albumin, low urate in Fanconi — they close the
source count only, same caveat Yoruichi stated for batches 14/15.
Dates are fetch-metadata-unverified; ESR paper date not found.
Do not count these six as second-source backing.

## Criteria and normal findings samples

Criteria (1 per batch, 18 sampled): transcription faithful, definitions/
severity/staging caveats labelled in the group field as claimed.
Exceptions: diabetes criterion omits the OGTT arm present in its sentence;
MS criterion adds "separated in time and space" not in its sentence;
"after aortic repair" criterion is an AAA definition, context mismatch;
TLC <80% predicted is a fixed cut-off (LLN preferred) — flag at integration.
Normal findings (9 sampled): faithful table transcription, reporting-lab
rule kept; mostly one Australian laboratory (SA Pathology PUB-0816),
neonatal CSF protein limits flagged in-line as unusually high — keep flag,
verify before any use. Fibrinogen pregnancy line is from a journal table,
not SA Pathology.

## Required before next round extends the method

1. Evidenced lines must also explain: reword thin lines to the detail-lists
   standard or keep them marked; report evidenced-and-explanatory separately.
2. No context-dropping: population, persistence, and co-required treatment
   in the sentence must survive into the line (CKD, adrenal crisis above).
3. A second source counts only when it backs a named line; title-picked
   sources with no line stay declared as source-count only.
4. Criteria keep definition/severity labelling; normal ranges stay
   single-lab-flagged until a second laboratory or guideline confirms.

Everything remains needs-review. No PASS, no merge; independent QA on the
final integrated files still required.
