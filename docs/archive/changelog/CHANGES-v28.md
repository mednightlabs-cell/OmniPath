# Omni Path v28 (8.9.0) — animated splash, +20 scores, +20 calculators

## Splash screen
- New `OmniSplashView.kt`: native port of `OmniPath_LoadingScreen_SpeedControl.html` (no WebView). Same emblem paths, fin/arc/pin sequence, letter reveal, status line and touch-reactive dot grid.
- Removed the action buttons: theme toggle, Replay and the speed dial. Speed is fixed at 1.5× (`OmniSplashView.SPEED`), so the sequence runs about 2.9 s.
- Uses the app's current light/dark setting for colours. `MainActivity` keeps the splash up until the sequence ends (and the data has loaded), then builds the UI. Load errors still show the plain error screen.

## Scores: 135 → 155 (20 new; 3 new groups)
- Emergency: 4AT delirium screen. Cardiology: ORBIT bleeding risk. Respiratory: YEARS algorithm (PE), GOLD COPD group A/B/E.
- GI & liver: ALBI grade, Oakland score. Neurology: Cincinnati Prehospital Stroke Scale, Barthel Index. Nephrology & urology: Bosniak classification.
- Surgery: Charlson Comorbidity Index (age-adjusted, with 10-year survival). Obstetrics & gynaecology: PALM-COEIN. Paediatrics: PECARN head injury rule.
- Infectious disease: ALT-70 (cellulitis). Trauma & burns: Baux score (original and revised).
- New group Endocrine & metabolic: Burch-Wartofsky (thyroid storm), FINDRISC. New group Haematology & oncology: 4Ts (HIT), ECOG. New group Psychiatry: PHQ-9, GAD-7.

## Calculators: 50 → 70 (20 new, all with unit selectors)
- Body & nutrition: lean body mass (Boer/James), BMR + daily energy (Mifflin-St Jeor).
- Renal & fluids: bedside Schwartz eGFR, dehydration fluid deficit + maintenance.
- Acid-base & electrolytes: urine anion gap, bicarbonate deficit, Henderson-Hasselbalch pH, sodium deficit (with 3% saline volume and correction-rate warning).
- Cardiovascular: SVR. Respiratory: predicted body weight + tidal volume, oxygenation index, dead-space fraction (Bohr-Enghoff).
- Liver & GI: SAAG. Metabolic: HbA1c ⇄ eAG (% or mmol/mol), TyG index. Haematology: reticulocyte production index.
- Drugs: IV drip rate. New category Obstetrics & paediatrics: paediatric weight estimate (APLS), ETT size/depth, estimated fetal weight (Hadlock).

## Notes
- Not compiled here (no Gradle/kotlinc): build in Android Studio/CodeAssist and send any compiler output.
- Scores and formulas are written from the published tools; verify against the originals and local protocols before clinical use.
- Files: new `OmniSplashView.kt`, `ClinicalScoresD.kt`, `ClinicalCalcLibExtra.kt`; edited `MainActivity.kt`, `ClinicalScoreCards.kt`, `ClinicalCalcLib.kt`, `app/build.gradle.kts`.
- Fix: splash wait now times out after 5 s so the UI always opens (MainActivity.onCreate).
