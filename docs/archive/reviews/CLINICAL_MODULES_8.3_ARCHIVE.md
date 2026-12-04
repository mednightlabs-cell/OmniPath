# Omni Path 8.3.0 – Clinical modules implementation

## Implemented
- Dedicated Clinical Decision Support hub with separate tabs for clinical scores, emergency algorithms, database-linked drug dose workflow, symptom/concept differential search, and existing general calculators.
- `ClinicalModules.kt` contains the score catalogue and algorithm catalogue as separate, maintainable Kotlin data structures rather than embedding them in the main activity.
- Clinical scores cover emergency, respiratory, cardiology, gastroenterology, neurology, nephrology, obstetrics and pediatrics. Includes intended use, required inputs, broad interpretation and important limitations.
- Emergency pathways include ABCDE, adult suspected sepsis, anaphylaxis, acute asthma, hypoglycaemia, adult DKA overview and acute stroke.
- Added `KnowledgeDb.searchDrugs()` and `KnowledgeDb.allSections()` to retrieve the existing drug records and their source content.
- Drug workflow searches the real offline drug database, displays its stored dosing/administration sections, and calculates weight × a dose-per-kg explicitly transcribed and verified by the clinician from that selected record. It does not guess a dose from unstructured text.
- Differential search first uses the indexed condition search, then a fallback over indexed condition names/summaries/tags. It is explicitly labelled educational and non-diagnostic.
- Version updated to 8.3.0 / versionCode 83.

## Safety and limitations
- Clinical score content is a concise reference, not a replacement for official worksheets/calculators. NEWS2, PEWS, MEOWS, NIHSS and Glasgow-Blatchford require complete validated scoring rules and appropriate training; this hub directs users to official/local tools where appropriate.
- Emergency pathways are summaries. They deliberately omit universal medication/fluid doses where age, weight, concentration, route, indication or local protocol are essential.
- Drug-dose calculation is source-linked but still requires manual verification of indication, population, route, interval, maximum, renal/hepatic adjustment and formulation. No automatic dose extraction is claimed.
- Differential search is lexical, not a validated symptom diagnostic engine; no probability or rule-out is generated.
- Android compilation and physical-device testing have not been performed in this environment. Run the Android CI workflow and verify the new screen on supported devices before release.
