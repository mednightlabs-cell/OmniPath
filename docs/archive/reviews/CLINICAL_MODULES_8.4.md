# Omni Path 8.4.0 – Clinical tools expansion

## Changes
- Added a standalone `ClinicalScores.kt` catalog with 25 score/reference entries across emergency, cardiology, respiratory, gastroenterology, neurology, nephrology, obstetrics, pediatrics, surgery, infectious disease, trauma and critical care.
- Expanded emergency pathways to 16 pathways and grouped the display by clinical system/service: multi-system, infectious disease/critical care, emergency/allergy, respiratory, endocrine, neurology, cardiovascular, gastroenterology, renal, surgery, obstetrics and pediatrics.
- Expanded bedside arithmetic to include a source-linked drug lookup, population reminder (adult, child, neonate, pregnancy/lactation, renal impairment), weight-based dose arithmetic, infusion pump-rate conversion and prescribed-fluid-volume rate conversion.
- Updated sliding-menu Compare action to resume an existing same-category comparison when two or more items are selected; otherwise opens the organism comparison picker. Picker panel now uses explicit full-height sizing to avoid weighted zero-height collapse in the overlay.

## Safety / limitations
- The 25-score catalog includes both numerical scores and structured clinical staging/assessment systems. Not every entry is an interactive calculator. Where exact validated scoring tables, units or local versions are required, the app directs the clinician to the official/local tool rather than inventing thresholds.
- The generic drug calculator uses the existing drug records as source material but still requires the clinician to verify and enter the dose from the correct indication and population-specific section. It does not auto-extract unstructured free-text regimens.
- Infusion and fluid calculators perform arithmetic only. They do not recommend a medication dose, fluid type, fluid volume or resuscitation regimen. Infusion concentration input is mg/mL.
- Emergency pathways are concise educational prompts, not executable order sets. Local protocols and senior review take precedence.
- Comparison blank-page correction is source-level only; Android runtime testing is still required.
