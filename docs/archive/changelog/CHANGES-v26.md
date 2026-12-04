# Omni Path v26 (8.7.0) — clinical tools reorder, scores, dose and infusion

## Tools tab order
Scores → Calculators → Dose → Infusion → Procedures (the old "Scores + calculations" and "Dose + infusion" tabs are split; the tab is now simply **Scores**).

## Scores (ClinicalScoreCards.kt)
- 25 interactive scores grouped by specialty with a specialty filter: NEWS2, qSOFA, SOFA, GCS, HEART, TIMI, CHA₂DS₂-VASc, HAS-BLED, RCRI, CURB-65, Wells PE, BISAP, Glasgow-Blatchford, Child-Pugh, MELD-Na, NIHSS, ABCD2, KDIGO AKI, CKD-EPI 2021, Alvarado, Bishop, pre-eclampsia severe features, Apgar, Centor/McIsaac, Revised Trauma Score.
- Each card opens on tap, takes the criteria (tick boxes, drop-downs or numbers), and shows the score plus interpretation in a container below the Calculate button, with a Reset button.
- MEOWS and PEWS stay reference-only (local charts).
- Wells DVT is not included yet.

## Dose
- Takes only the dosage lines of the selected drug (from its "Dosing" section, filtered by population, source citations removed). Tap a dosage and the dose, range, unit and per-minute/hour/day basis are filled in.
- The explanation text block and the "Dose interpretation" card are removed.
- The result appears in a container (not a toast): amount, the arithmetic, split-dose amount when the listed regimen says "in N divided doses", and the listed regimen.

## Infusion
- Drug infusion: amount of drug (mg, mcg, ng, g, units, IU, mEq, mmol) in a volume (mL, dL, L); ordered dose in the same units with optional per-kg and per min/hour/day. Gives pump rate in mL/hour and mL/min with the concentration, or the dose delivered at a given pump rate.
- Fluid rate: volume (mL, dL, L) over minutes/hours/days.
- Results are in containers.

## Notes
- Not compiled here (no Gradle/kotlinc). Build in CodeAssist/Android Studio and send me any compiler output.
- Score thresholds and approximate risk figures are reference text from memory of the published tools; please verify against your local protocols before relying on them.
