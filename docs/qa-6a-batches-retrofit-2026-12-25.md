# QA 6A batches/retrofit (Pachat seq 356-497) — 2026-12-25

**Verdict: HOLD for merge as clinically checked. Acceptable only as explicitly needs-review draft. No PASS on validator/tag removal alone.**

Scope checked: Yoruichi batches 1-18 covers, retrofit batches 1-6 (seq467-483), updated batches 7-12 files (seq485-497), Yamamoto seq486. Batches 13/15/17/18 updated files fall after seq497 and were not in this QA. 83 investigations in files checked, all file/entry/range `needs-review`, 0 `[UNVERIFIED]` in JSON. Sampled ~28 high-risk thresholds in place against cited NICE/BNF/WHO/BSH/NHS lab sources. Numeric transcription is generally faithful; hazards are encoding, fencing, omissions and detail-list thinness.

## Blocking conditions
1. **Qualitative schema decision first.** 82/186 entries (44%) are cover-note-only; batches 14/16 have no JSON. Do not force numeric bounds. Schema needs result_type + thresholds[] separate from reference_ranges[] (kind, comparator/inclusivity, equivocal band, method/lab, context), categorical findings for imaging/endoscopy. Epsilon encoding (`<30`→29, `<400`→399) and inclusive lower thresholds (vitamin D 50, cortisol 300, progesterone 30, CSF glucose 70, FEV1/FVC 0.70) misclassify boundary values.
2. **Structured-data bugs:** CSF protein age null applies adult range to neonates; duplicate conflicting lab ranges with no selector (tryptase, ASO, RF, reticulocytes, PT/APTT); age-band holes 5-6/10-11/17-18y; orphan tags [PAMJ]/[BTSO2]/[RHSP]/[METB26].
3. **Clinical fencing/completeness:** ferritin NORMAL contradicts WHO <15/BSG 45; D-dimer FEU unstated in JSON + paediatric/pregnancy VTE fencing absent; INR 5-8 bleeding/route collapsed; lactate >4 critical-care referral omitted, adult sepsis (NG254 split) absent; OGTT 75g dose absent; HbA1c entry/≥48 absent; anti-c/anti-K, adult LMWH, NT-proBNP 2-week/high causes, BNP thresholds absent; FIT rectal/anal bypass group omitted; ACR pregnancy first-morning-void contradiction; hCG non-pregnant label; CD4 AIDS/prophylaxis context; spirometry LLN vs fixed 0.70.
4. **Detail-lists:** name-only cause lists remain (glucose, D-dimer, lactate, bone profile, CK, drug levels except lithium/digoxin, Jones criteria, CSF protein grades). Thin declared spots accurate but under-declared (Synacthen absent despite title, vitamin D follow-up, metanephrines/ACTH, PTH/AMH).
5. **Provenance:** batch12 retrofit undocumented in seq433 cover; stale UNVERIFIED counts in updated covers; qualitative notes batches 13-18 still carry UNVERIFIED tags (~50% batches14-16). Search-excerpt sourcing ≠ verification; keep needs-review until named human review.

## Verified correct (sample)
Ferritin/WHO values, PT/APTT bands, anti-Xa, glucose/OGTT GDM thresholds, ammonia, vitamin D bands, ACR/PCR NG203/NG133, FIT abdominal-mass correction NG12, drug levels Harmony/SPS, cortisol NG243, dexamethasone <50, metanephrines, PTH, progesterone, AMH bands, ANA/CCP, ANCA cut-offs, tryptase formula, ASO sources, CSF protein/glucose, NT-proBNP NG106, FeNO NG245.

No merge. Re-QA after schema decision + fixes above, on exact branch head with CI.
