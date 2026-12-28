# 6B conflicts and missing data (Goti 13 seq1080)

All needs-review. "Open" means a person has to decide or a source still has to be read. 6A was not changed.
The per-graph gap lists inside the ten JSONs are the full record of missing data; this file adds the status of the pilot ones and lists the source conflicts.

## Source conflicts

| Graph | Sources that differ | What the graph does | Status |
|---|---|---|---|
| Chronic heart failure | NT-proBNP rule-out: NICE NG106 uses below 400 ng/L; the ESC figure in the 6A BNP entry is 125 pg/mL for non-acute presentation | Pilot wording follows NG106; 6A findings are shown as they are | Open: clinician to choose the threshold for this app |
| Chronic heart failure | Obesity: NG106 says it can lower natriuretic peptide levels; the ESC statement in 6A says to consider halving cut-offs | No cut-off change in our wording | Open: clinician |
| Chronic heart failure | CKS (August 2026) cites ESC 2026; the 6A BNP entry cites ESC 2021 | Both left as cited | Open: ESC 2026 not read |
| Acute appendicitis | Alvarado: StatPearls says 7 or more is strongly associated with appendicitis; WSES 2020 suggests not using it to confirm the diagnosis in adults | Both statements kept in the score item | Kept side by side; clinician to confirm |
| Acute appendicitis | CT diameter: 6A criterion says over 7 mm (some use over 6 mm); StatPearls says over 6 mm | 6A criterion shown as it is; our wording gives no number | Open: clinician |
| Bronchiolitis | StatPearls says investigations should include viral identification when possible; the NG9 recommendations read give no such instruction and diagnose clinically | Both stated in the viral PCR item | Open: local testing policy |
| Asthma (children) | FeNO cut-offs: the 6A entry carries both its adult/child thresholds and different ATS 2011 ones | Both shown in 6A findings | Open: clinician |
| Pre-eclampsia | Proteinuria: NG133 thresholds are protein:creatinine 30 mg/mmol or albumin:creatinine 8 mg/mmol; 6A also carries a StatPearls criterion in other units (ratio 0.3, or 24 h protein) | Both shown in 6A findings | Open: confirm which units the app uses |

## Corrections found while adding sentences (not source conflicts)

- Bacterial meningitis: white cell count, CRP, procalcitonin and PCR items cited the meningococcal disease section; they now cite the bacterial meningitis section (NG240 1.4.4, 1.4.5).
- Bacterial meningitis: lactate is in the NG240 meningococcal disease blood test list and not in the bacterial meningitis list; the item now says so.

## Missing data in the pilot graphs

Closed with a real source (new items): appendicitis abscess, interval appendicectomy, antibiotic timing, histology and follow-up, nil by mouth and fluids; meningitis risk factors, organism-specific courses, culture-negative course, fluids; heart failure mildly reduced and preserved ejection fraction.

Still open, with why: see below (copied from the graphs).

### acute-appendicitis
- Analgesia is not itemised: no passage is carried for it. Nil by mouth and intravenous fluid are now itemised from StatPearls.
- Antibiotic drug choice is not itemised. Timing and length of antibiotics, abscess management, interval appendicectomy and histology follow-up are now itemised from WSES 2020.
- No organism list: no passage read gives one for this graph.
- Only selected WSES 2020 recommendations are used. A newer guideline than 2020 was not searched for exhaustively.
- 6A gap: no 6A ultrasound entry has appendix findings, although ultrasound is the first-line imaging. 6A is closed and was not changed.
- Two app records match (gastro30 and GIT20); which is canonical is an app decision, no source settles it.
- StatPearls lists further differential causes beyond those given separate entries here; they are not itemised.

### bacterial-meningitis
- Organism-specific courses are now itemised from NG240; doses are left to the BNF, BNFC or local guidance.
- The NG240 symptom table (table 2) is not itemised: the table was not read as structured text. Risk factors and fluids are now itemised.
- CSF differential statements draw on the linked 6A CSF entry, whose source is a laboratory page.
- Three app records match (neuro26, CNS27, INF5); which is canonical is an app decision, no source settles it.
- StatPearls lists further causes of altered mental state ("among others") beyond those given separate entries here; they are not itemised.

### bronchiolitis
- The NG9 recommendations read name no clinical severity score, so clinical_scores is empty.
- The NG9 recommendations read give no instruction on routine viral testing; StatPearls says to identify the virus when possible.
- 6A gap: the 6A pulse oximetry entry lacks the NG9 bronchiolitis thresholds. 6A is closed and was not changed.
- Two app records match (RESPA15 and INF12); which is canonical is an app decision, no source settles it.
- The foreign body aspiration source is marked Archived by StatPearls; no replacement has been read.
- Causes, later asthma and several differentials rest on StatPearls, not a guideline.

### chronic-heart-failure
- ESC 2026 heart failure guideline: CKS (August 2026) cites it; it was not read. The linked 6A BNP entry cites ESC 2021, which needs checking against it.
- Mildly reduced and preserved ejection fraction treatment is now itemised from NG106; the named technology appraisals were not read.
- Causes, complications and prognosis figures rest on StatPearls, not a guideline.
- 6A gap: the 6A echocardiogram entry (114) has no result findings for heart failure. 6A is closed and was not changed.

### ectopic-pregnancy
- The NG126 recommendations read give no diagnostic clinical score, so clinical_scores is empty.
- Non-tubal ectopic pregnancy management is not covered: the NG126 recommendations used are for tubal ectopic pregnancy.
- 6A gap: the 6A obstetric ultrasound entry (137) has no ectopic scan findings; the NG126 1.7 scan signs are carried here only. 6A is closed and was not changed.

## Missing data in the next five graphs

None closed in this pass. Listed as the graphs declare them.

### acute-coronary-syndrome
- Sex-, age- and diabetes-specific troponin thresholds and serial-sampling timing are not carried here (see NICE diagnostic guidance on troponin assays; not read).
- No 6A findings for this condition on echocardiogram, chest X-ray, lipid profile, glucose or HbA1c.
- Antiplatelet and anticoagulant doses are left to the guideline.

### acute-pancreatitis
- NG104 refers fluid resuscitation to separate NICE intravenous fluid guidance, which was not read.
- No 6A findings for this condition on liver blood tests, urea and electrolytes, bone profile, CRP, blood gas, CT or MRCP.
- Analgesia and antibiotic drug choices are not itemised: no guideline passage read for them.

### asthma-children
- NG245 does not cover acute asthma attacks in the recommendations used here; acute management rests on StatPearls only and needs a guideline source (BTS/SIGN acute or local protocol; not read).
- Differentials listed by StatPearls but not given entries: rhinitis and sinusitis, vascular ring, laryngomalacia, tracheomalacia, masses, epiglottitis, primary ciliary dyskinesia, bronchopulmonary dysplasia and others.
- No validated severity score is itemised; symptom questionnaires are listed under clinical scores.
- Inhaler doses are left to the guideline.

### pre-eclampsia
- Placental growth factor (PlGF) testing, offered by NG133 to help rule out pre-eclampsia, has no 6A entry.
- No 6A findings for this condition on full blood count, urea and electrolytes, liver blood tests, obstetric ultrasound or CTG.
- Antihypertensive and magnesium sulfate doses are left to the guideline.
- Differentials listed by StatPearls but not given entries: antiphospholipid syndrome, epilepsy, chronic renal disease, chronic liver disease, phaeochromocytoma and other endocrine causes.

### malaria
- WHO guidance is global; Sudan national treatment protocol was not read and may differ.
- No 6A findings for this condition on full blood count, urea and electrolytes, liver blood tests, glucose, blood gas, blood culture, CSF or G6PD testing.
- Antimalarial doses are left to the guideline.
- Differentials listed by StatPearls but not given entries include viral haemorrhagic fevers, yellow fever, hepatitis and other bacterial and viral fevers.

## 6A findings gaps on investigations

Investigations marked status "gap" have no 6A findings for that condition. Each still has its own sourced diagnosis_basis where the graph states one.
- acute-appendicitis (6): Full blood count with differential; C-reactive protein; Ultrasound: abdomen and biliary; MRI abdomen and pelvis (no 6A entry); Pregnancy test (hCG, urine or serum); Urinalysis (dipstick and microscopy)
- bacterial-meningitis (8): Blood culture; Full blood count with differential; C-reactive protein; Procalcitonin; Lactate; Glucose (fasting, random); Whole-blood bacterial PCR (no 6A entry matched); CT head
- bronchiolitis (4): Pulse oximetry; Chest X-ray; Arterial / venous blood gas; Full blood count with differential
- chronic-heart-failure (11): Echocardiogram; 12-lead ECG; Urea and electrolytes with creatinine and eGFR; Thyroid function (TSH, free T4, free T3); Liver blood tests; Full blood count with differential; Iron studies and ferritin; Lipid profile; HbA1c; Urinalysis (dipstick and microscopy); Spirometry with reversibility
- ectopic-pregnancy (3): Ultrasound: obstetric; Ultrasound: pelvis; Blood group and antibody screen
- acute-coronary-syndrome (5): Echocardiogram; Chest X-ray; Glucose (fasting, random); HbA1c; Urea and electrolytes with creatinine and eGFR
- acute-pancreatitis (5): Liver blood tests; Bone profile (calcium, phosphate, albumin, ALP); Urea and electrolytes with creatinine and eGFR; CT abdomen and pelvis (including CT KUB); MRCP
- asthma-children (2): Pulse oximetry; Chest X-ray
- malaria (6): Full blood count with differential; Glucose (fasting, random); Urea and electrolytes with creatinine and eGFR; Arterial / venous blood gas; CSF analysis and culture; G6PD assay
- pre-eclampsia (5): Full blood count with differential; Urea and electrolytes with creatinine and eGFR; Liver blood tests; Ultrasound: obstetric; Cardiotocography (CTG)
