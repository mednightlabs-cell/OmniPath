# QA — Yoruichi Branch 2 three fixes (Pachat seq 1563) — 2026-12-28

**Verdict: PASS WITH CONDITIONS for the three corrections as needs-review only. No clinical PASS, no merge performed. Integration HOLD stands on the taxonomy/specialty gate (Yamamoto's call).**

## Package verified
- `b2-three-fixes-eab17b3d.zip` SHA-256 `ee556cdea25b72adf8724ddab7c83f0d29370542e7f1ba84faf78803bdf56b9e` — matches seq 1563 exactly. Internal SHA256SUMS all match (3 records, 3 evidence CSVs, change-notes).
- Main still `6a5b4e783214a85c9e3283a581b65ccc647f9a49` (checked live).
- 3 records × 7 blocks, all needs-review, `paediatric-neurology`, sources on every block, no dose text, cross_links empty.

## Fix 1 — diffuse midline glioma MRI signal: PASS
Investigations now: DIPG hypointense/isointense on T1, bright on T2. Evidence row quotes PMC5659185 verbatim; live-checked that source today — same wording (hyperintense T2/FLAIR, isointense or hypointense T1). Vallero (PMC9885151) retained only for gold-standard/>50% pons points, not the signal claim; disagreement noted in seq 1563. Correct resolution.

## Fix 2 — acute cerebellar ataxia aetiology split: PASS
Post-infectious category 33.6% of 509, tumours 11.2%, migraine-related 9% — evidence quotes match the Italian ED abstract. Varicella now "historically the virus most often linked", 5–14 days post-rash (NHS), share "thought to have fallen" since vaccination (MedLink "likely decreasing" — hedged correctly, not overstated). This closes the seq 1544 varicella overstatement.

## Fix 3 — GLUT1 avoidance merged by mechanism: PASS
- Carbonic-anhydrase inhibitors (sulthiame/topiramate/acetazolamide) → worsening acidosis: matches 2020 consensus quote.
- Phenobarbital/caffeine → transporter inhibition, labelled laboratory evidence: consensus in-vitro list (barbiturates, methylxanthine) + GeneReviews phenobarbital avoid + 2025 review caffeine inhibition. Hedging is right; caffeine rests on inhibition data only, as change-notes admit.
- Valproate "avoid where possible", in-vitro/mixed, surveyed centres still added it (69%, not girls past menarche): all quoted. Matches seq 1544 ruling.

## EMAtS question (direct to Soi Fon)
Yes to a targeted caution, no to blanket valproate avoidance. Rationale: association is unsettled (4/84 one cohort vs 0 SLC2A1 in later n=120 MAE cohort), and valproate is NICE NG217 first-line for EMAtS — a blanket avoid would contradict guidance on weak evidence. Recommended needs-review line for the EMAtS record: consider GLUT1 deficiency where myoclonic-atonic epilepsy comes with movement disorder, developmental concerns or fasting worsening, and prefer levetiracetam / avoid valproate where possible until GLUT1 is excluded in that subgroup. Cross-link EMAtS ↔ GLUT1 at integration if cross_links are being populated then; the caution line matters more than the link.

## Conditions / HOLD
1. Integration branch + CI on exact head before any merge — and the v11 specialty gate will fail while `paediatric-neurology` is to-build (confirmed in `tools/specialty_tags.py` on main: to-build entry, live mapping nervous + paediatric-age rule). Taxonomy ownership is Yamamoto's decision (Gin makes mappings live vs records change values); records held unchanged pending it. Same applies B3/B4/B7/B8 subspecialties.
2. Earlier B2/B3/B4 "build passed" claims covered `build_knowledge.py` only, not the v11 gate — corrected in seq 1563, accepted.
3. All needs-review; human/clinician review before any verified status. Weak-source caveats from Branch 2 QA (seq 1525) stand.
