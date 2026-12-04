# Omni Path v27 (8.8.0) — MedCalc-style score and calculator library

## Scores (135 total)
- 10 new scores in each of the 11 systems (110 new) on top of the 25 from v26, with a search box and specialty chips. Cards build lazily so the list stays fast.
- Emergency & critical care: SIRS, MEWS, FOUR, RASS, Ramsay, PERC, San Francisco Syncope Rule, CAM-ICU, MACOCHA, Mallampati.
- Cardiology: CHADS₂, TIMI STEMI, Killip, NYHA, CCS angina, Wells DVT, Sgarbossa, Duke treadmill, H₂FPEF, DAPT.
- Respiratory: Revised Geneva, PESI, sPESI, CRB-65, PSI/PORT, BODE, STOP-BANG, Epworth, mMRC, Light's criteria.
- GI & liver: Ranson, Rockall, AIMS65, West Haven, Truelove & Witts, Harvey-Bradshaw, partial Mayo, Bristol, Glasgow-Imrie, revised Atlanta.
- Neurology: mRS, Hunt & Hess, WFNS, modified Fisher, ICH score, Ottawa SAH, MMSE, MoCA, Hoehn & Yahr, Hachinski.
- Nephrology & urology: KDIGO CKD risk, Mehran, RIFLE, AKIN, STONE, IPSS, Gleason grade group, D'Amico, lupus nephritis class, nephrotic criteria.
- Surgery: ASA, Caprini, LRINEC, surgical Apgar, ARISCAT, Mannheim peritonitis index, Boey, Clavien-Dindo, Clinical Frailty Scale, Padua.
- Obstetrics: BPP, PUQE-24, EPDS, HELLP (Tennessee, Mississippi), aspirin prophylaxis, 75 g OGTT, IOM weight gain, omqSOFA, NICHD FHR category.
- Paediatrics: paediatric GCS, Westley croup, PAS, Silverman-Anderson, Rochester, Kramer, PRAM, clinical dehydration scale, Kawasaki, Tanner.
- Infectious disease: IDSA/ATS severe CAP, modified Duke, FeverPAIN, bacterial meningitis score, MASCC, C. difficile severity, Kocher, Eron, IWGDF/IDSA diabetic foot, WHO dengue.
- Trauma: NEXUS, Canadian C-spine, Canadian CT head, ATLS haemorrhage class, paediatric trauma score, ISS, Ottawa ankle/foot, Ottawa knee, ABC score, ASIA scale.

## Calculators (50) with unit switching
- 36 calculations plus 14 unit converters. Every value has a unit selector (e.g. creatinine mg/dL or µmol/L, glucose mg/dL or mmol/L, weight kg/lb, height cm/m/in/ft, pressure mmHg/kPa/cmH₂O, haemoglobin g/dL, g/L or mmol/L, platelets ×10⁹/L, ×10³/µL or /µL, temperature °C/°F, volume mL/dL/L, time hours/minutes).
- Body & nutrition: BMI, BSA, ideal/adjusted body weight.
- Renal & fluids: Cockcroft-Gault, timed-urine CrCl, FENa, FEUrea, Holliday-Segar, Parkland.
- Acid-base & electrolytes: anion gap (albumin-corrected), Winter/delta ratio, corrected calcium, corrected sodium, osmolality/osmolar gap, free water deficit, Adrogué-Madias.
- Cardiovascular: MAP/pulse pressure, QTc (4 formulas), shock index, cardiac output/index, ABI.
- Respiratory: A–a gradient, P/F, ROX, oxygen content/delivery.
- Liver & GI: Maddrey, FIB-4, APRI, NAFLD fibrosis score.
- Metabolic: LDL (Friedewald), HOMA-IR/%B. Haematology: ANC, Mentzer, TSAT, Ganzoni. Drugs: steroid equivalence.
- Converters: glucose, creatinine, urea/BUN, cholesterol, triglycerides, bilirubin, calcium, haemoglobin, uric acid, lactate, temperature, weight, height, pressure.

## Formula + interpretation everywhere
- Every score, calculator, dose and infusion result now has a headline, a brief interpretation and a collapsible **Formula** line (scores that are plain sums list each item's points automatically).

## Notes
- Not compiled here (no Gradle/kotlinc): build in CodeAssist/Android Studio and send me compiler output.
- Thresholds, weights and risk percentages were written from published tools from memory; verify against the original publications and your local protocols before clinical use. Race-based and some older tools (STONE, Sgarbossa, Ranson, Boey) are included as published.
