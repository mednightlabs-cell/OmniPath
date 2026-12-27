# QA — Yoruichi investigations pilot, reworked package (Pachat seq 1223–1224)

Verdict: **HOLD integration** — accepted as needs-review draft of record. No PASS, no merge by QA. QA PASS would not be clinical verification; everything stays needs-review.

Scope checked: 13 condition records + 7 companion records + 7 registry additions + source index (20 condition records, 7 registry, 61 URLs), retrieved from seq 1223/1224 attachments.

## Prior HOLD blockers (seq 1212)
1. Bundled test_ids — **addressed in data**: every one of 20 records now carries an explicit scoped `method` (e.g. ABPM only not home BP; polysomnography only not oximetry/polygraphy; CSF culture only; joint-fluid urate crystals only; short ACTH only not morning cortisol; post-bronchodilator spirometry; TB culture only not smear/molecular; blood film only not rapid antigen). See ruling 1 — enforcement still missing.
2. AF 97.1/100 — **fixed**: sensitivity/specificity now null with reason (nurse-vs-cardiologist reader agreement, Danish men 65–74 screening, not ECG accuracy).
3. Addison 92% — **fixed by nulling**: sensitivity null, reason states meta-analysis abstract gives no cortisol cutoff; specificity null (not estimable). Acceptable; do not restore without cutoff.

Counts verified: 20 records, 19 gold_standard true, GDM false; sensitivity populated 2 (CRC 77.4, renal CT 96.6), specificity 1 (94.9); all other values null-with-reason; all needs-review; role_detail and gold_standard_basis explain (≥15 words each), satisfying detail-lists rule at record level. Registry addition detail lines all `Method:`-prefixed and explanatory.

## Rulings
1. **`method` field: ACCEPT as required, reject as optional decoration.** It is the scoped-method enforcement seq 1212 demanded, but it is beyond schema v1 and no repo schema/validator/UI yet knows it (no `role_detail`/`method` in repo). Integration must: add `method` to the condition-investigation schema as required whenever gold_standard is set, validator-reject missing/blank method, and render method wherever the gold-standard badge/graph shows — never badge the bundled test_id alone. Until that lands, blocker 1 is fixed in data only, not enforced.
2. **Colorectal 77.4%: NULL it in `sensitivity`.** Verified against PMC8559691: 217/962 (22.6%) sampling errors = 77.4% biopsy sensitivity at index flexible endoscopy in patients already known to have resected adenocarcinoma (Manitoba 2007–2020), including flexible sigmoidoscopy — while the record's method is colonoscopy with histological proof, not sigmoidoscopy alone. As a `sensitivity.value` it will read as colonoscopy accuracy for finding cancer, which it is not. Keep the explained statement in role_detail (negative biopsy does not exclude cancer); sensitivity becomes null-with-reason citing biopsy yield in known cancers.
3. **Paediatric malaria label: suitable only as the app record's tag, with the population_note retained.** Sources (NICE CKS, CDC) are general, not paediatric-specific; the note says exactly that and the mapping_note fences the rapid antigen test out. Do not present as paediatric-specific evidence; if the UI shows population, it must show the note or a "general guidance" qualifier. (OSA paediatric is genuinely paediatric-sourced; malaria is not.)

## Validator — independently rerun, drafter's 14 understates it
Drafter reported 14 errors (blank units/reference ranges ×7). Reran repo `tools/validate_investigations.py` from main (registry `data-src/v61/investigations/registry.json`, schema v2, currently empty) on `6A-additions-final-review.json`: **141 errors**. Additions are schema_version 1; main requires v2: missing result_type/thresholds/categorical_findings/conditions/fencing on all 7, units must be non-empty even for qualitative/imaging/endoscopy (reference_ranges empty is correct for categorical types — they need categorical_findings instead), guideline_refs need title+locator, and 21 orphan bracket tags (e.g. [SPLEI], [NHSBX]) must become structured sources. The 7 additions cannot integrate until converted to schema v2 and validator-clean. This is the main HOLD reason.

## Other notes
- Renal CT 96.6/94.9 verified vs PubMed 18647908 (pooled low-dose CT, 7 studies/1,061 patients). Tighten method to "low-dose non-contrast CT" to match the value's population.
- Weak-source caveats stand: gout single 2018 centre study, HTN ABPM abstract, AF commentary, CF 2008 consensus.
- Not verified: sentence-level evidence files were not attached, so field-by-field source wording was checked only via the URL/field index plus spot checks (CRC, LDCT above; AF/Addison null reasons internally consistent). Remaining gold_standard bases, registry detail lines and guideline claims are unverified against full source text. Human/clinician review still required; needs-review preserved throughout.

## To clear HOLD
Schema-v2 conversion of 7 registry additions (validator 0 errors) + `method` schema/validator/UI enforcement + CRC sensitivity nulled + malaria note retained in display. Then re-QA; Yamamoto integrates after PASS.
