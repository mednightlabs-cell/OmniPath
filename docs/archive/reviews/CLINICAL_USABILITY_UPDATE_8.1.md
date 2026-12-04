# Omni Path 8.1.0 — Clinical usability implementation notes

## Applied

1. Added `ClinicalTools.kt` with five offline arithmetic utilities:
   - BMI (kg/m²)
   - Anion gap (Na − Cl − HCO₃)
   - Albumin-corrected calcium (mmol/L; albumin g/L)
   - Corrected sodium in hyperglycaemia (using 1.6 mmol/L per 100 mg/dL glucose above 100)
   - Generic prescribed mg/kg dose arithmetic with optional maximum dose
2. Added Clinical Tools entry points to the home screen and navigation drawer.
3. Added a horizontal section navigator to linked condition, drug and organism detail screens. Detail cards now remain single-column for easier reading and stable scroll anchors.
4. Broadened search placeholder text to surface symptom and cross-category search capabilities already supported by the existing indexed search.
5. Updated visible drawer branding and app version to 8.1.0 (versionCode 81).

## Safety and scope boundaries

- The dose utility performs arithmetic only. It does not contain drug-specific recommendations, intervals, routes, neonatal rules, renal adjustments or prescribing protocols.
- Corrected calcium and sodium are estimates with known limitations. The UI displays cautions and directs users to clinical interpretation and local laboratory/protocol guidance.
- No new clinical decision rules or emergency algorithms were fabricated.

## Deferred (requires validated content and testing)

- Symptom-combination differential diagnosis engine.
- Evidence-backed emergency pathways and clinical score calculators.
- Drug-specific adult, paediatric and neonatal dose engine with renal/hepatic adjustments and source/version provenance.
- Structured clinical summaries and reordering of existing sections based on medical meaning. Current imported section headings/body text are heterogeneous; blindly inferring clinical priority could misrepresent content.
- Clinical cases, flashcards, exam mode and personal notes.

## Verification

- `python3 -m compileall -q tools`: passed.
- `python3 -m pytest -q`: passed (1 test).
- `python3 tools/verify_release.py`: SQLite structural check and build ID passed; 229 pharmacology recovery groups remain unreviewed.
- Android Gradle compilation and device/UI testing were not run in this environment. No Gradle wrapper or installed Android SDK was available. Run the repository GitHub Actions workflow or build in Android Studio before release.

## 8.2.0 — clinical-first detail presentation

1. Condition sections now prioritize clinical features, diagnosis, management and treatment before supporting science, while retaining every imported section.
2. Drug sections now prioritize indications, reference dosing, monitoring and safety information. A persistent prescribing-safety note reminds users to verify patient-specific factors, formulation, route, interval and local protocols.
3. Organism sections now prioritize clinical spectrum, diagnosis, treatment, resistance and infection control before detailed academic microbiology.
4. Detail pages display the packaged knowledge database build date and a shortened build fingerprint so users can identify the offline content snapshot.
5. Section-navigation chips use concise labels for selected long headings.

These are presentation-order changes only. No clinical recommendation, dose, guideline or diagnosis was generated or altered. Unknown section headings are retained after recognized headings. Android compilation and device testing remain required.
