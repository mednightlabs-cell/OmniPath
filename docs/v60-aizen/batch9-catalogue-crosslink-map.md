# Batch 9 catalogue cross-link mapping (Soi Fon QA condition, b8fb0f486d)

Batch 9 (30 entries, 284 total) carries 103 cross_links: 53 resolve inside part-b,
50 point at 41 unique existing catalogue entities (listed below). Every slug was
verified 2026-12-16 against main (42e445f) catalogue: 4,176 entities across
data-src/json/*.json, matched by slugified entity name. All 40 exist; no slug
changes needed. Where duplicate/PAEDS-variant catalogue IDs exist, all are listed;
Yamamoto to link the canonical entity at merge (one entity per disease).

| cross_link slug | catalogue ID(s) | catalogue name | file | used by (batch 9) |
|---|---|---|---|---|
| CON:acute-abdomen | EXP1-acute-abdomen, EXP1-acute-abdomen-PAEDS | Acute abdomen | Emergency.json | ovarian-torsion-in-children-and-adolescents-pathway |
| CON:acute-respiratory-failure | V44-acute-respiratory-failure, V44-acute-respiratory-failure-PAEDS | Acute respiratory failure | Respa.json | non-invasive-ventilation-and-high-flow-oxygen-pathway |
| CON:ampullary-carcinoma | EXP7-ampullary-carcinoma | Ampullary carcinoma | GIT.json | pancreatic-cancer-resectability-and-surgical-pathway |
| CON:anal-fissure | V45-anal-fissure, V45-anal-fissure-PAEDS | Anal fissure | GIT.json | haemorrhoid-procedural-options-counselling-pathway |
| CON:anal-fistula | V45-anal-fistula | Anal fistula | GIT.json | anal-fistula-surgical-options-and-sphincter-preservation-counselling-pathway |
| CON:apnea-of-infancy-apnea-of-prematurity | RESPA34 | Apnea of Infancy / Apnea of Prematurity | Respa.json | intraventricular-haemorrhage-and-periventricular-leukomalacia-pathway |
| CON:appendicitis | GIT20 | Appendicitis | GIT.json | ovarian-torsion-in-children-and-adolescents-pathway |
| CON:birth-asphyxia | V44-birth-asphyxia, V44-birth-asphyxia-PAEDS | Birth asphyxia | GeneralPaediatrics.json | thermoregulation-and-hypothermia-in-the-newborn-pathway |
| CON:colorectal-carcinoma | gastro40 | Colorectal Carcinoma | GIT.json | hereditary-colorectal-cancer-surveillance-and-risk-counselling-pathway |
| CON:cystic-fibrosis | GEN5, Resp12, RESPA23 | Cystic Fibrosis / Cystic Fibrosis (CF) | GeneralPaediatrics.json, Respa.json | newborn-screening-pathway |
| CON:deep-vein-thrombosis | EXP2-deep-vein-thrombosis | Deep vein thrombosis | Cardio.json | chronic-venous-disease-and-varicose-vein-intervention-pathway, post-thrombotic-syndrome-assessment-and-management-pathway |
| CON:esophageal-adenocarcinoma | gastro11 | Esophageal Adenocarcinoma | GIT.json | oesophagogastric-cancer-staging-and-surgical-decision-pathway |
| CON:esophageal-squamous-cell-carcinoma | gastro10 | Esophageal Squamous Cell Carcinoma | GIT.json | oesophagogastric-cancer-staging-and-surgical-decision-pathway |
| CON:familial-adenomatous-polyposis | gastro41 | Familial Adenomatous Polyposis (FAP) | GIT.json | hereditary-colorectal-cancer-surveillance-and-risk-counselling-pathway |
| CON:gastric-adenocarcinoma | gastro18 | Gastric Adenocarcinoma | GIT.json | oesophagogastric-cancer-staging-and-surgical-decision-pathway |
| CON:haemorrhoids | V46-haemorrhoids | Haemorrhoids | GIT.json | anal-cancer-referral-and-chemoradiotherapy-pathway, haemorrhoid-procedural-options-counselling-pathway |
| CON:hypercapnic-respiratory-failure | EXP1-hypercapnic-respiratory-failure, EXP1-hypercapnic-respiratory-failure-PAEDS | Hypercapnic respiratory failure | Respa.json | non-invasive-ventilation-and-high-flow-oxygen-pathway |
| CON:inguinal-hernia | V46-inguinal-hernia, V46-inguinal-hernia-PAEDS | Inguinal hernia | GIT.json | hydrocele-in-children-assessment-pathway |
| CON:intraventricular-haemorrhage-of-prematurity | EXP6-intraventricular-haemorrhage-of-prematurity | Intraventricular haemorrhage of prematurity | GeneralPaediatrics.json | intraventricular-haemorrhage-and-periventricular-leukomalacia-pathway |
| CON:local-anaesthetic-systemic-toxicity | EXP8-local-anaesthetic-systemic-toxicity, EXP8-local-anaesthetic-systemic-toxicity-PAEDS | Local anaesthetic systemic toxicity | Emergency.json | regional-anaesthesia-safety-and-complications-pathway |
| CON:neonatal-cholestasis | GIT22 | Neonatal Cholestasis | GIT.json | neonatal-feeding-growth-and-parenteral-nutrition-pathway |
| CON:neonatal-hypoglycaemia | EXP2-neonatal-hypoglycaemia | Neonatal hypoglycaemia | GeneralPaediatrics.json | neonatal-feeding-growth-and-parenteral-nutrition-pathway, thermoregulation-and-hypothermia-in-the-newborn-pathway |
| CON:neonatal-jaundice | V44-neonatal-jaundice, V44-neonatal-jaundice-PAEDS | Neonatal jaundice | GeneralPaediatrics.json | neonatal-feeding-growth-and-parenteral-nutrition-pathway, routine-newborn-care-and-newborn-examination-pathway |
| CON:neonatal-meningitis | EXP6-neonatal-meningitis | Neonatal meningitis | GeneralPaediatrics.json | late-onset-neonatal-infection-recognition-pathway |
| CON:neonatal-pneumonia | EXP6-neonatal-pneumonia | Neonatal pneumonia | GeneralPaediatrics.json | late-onset-neonatal-infection-recognition-pathway |
| CON:neonatal-sepsis | V44-neonatal-sepsis, V44-neonatal-sepsis-PAEDS | Neonatal sepsis | Infectious.json | late-onset-neonatal-infection-recognition-pathway, thermoregulation-and-hypothermia-in-the-newborn-pathway |
| CON:neutropenic-sepsis | EXP1-neutropenic-sepsis, EXP1-neutropenic-sepsis-PAEDS | Neutropenic sepsis | Emergency.json | febrile-neutropenia-family-education-and-twenty-four-hour-access-pathway, infection-prevention-and-antimicrobial-prophylaxis-counselling-pathway-in-children-on-cancer-treatment |
| CON:pancreatic-ductal-adenocarcinoma | gastro63 | Pancreatic Ductal Adenocarcinoma | GIT.json | pancreatic-cancer-resectability-and-surgical-pathway |
| CON:perianal-abscess | V46-perianal-abscess, V46-perianal-abscess-PAEDS | Perianal abscess | GIT.json | anal-fistula-surgical-options-and-sphincter-preservation-counselling-pathway |
| CON:perianal-crohn-disease | EXP8-perianal-crohn-disease, EXP8-perianal-crohn-disease-PAEDS | Perianal Crohn disease | GIT.json | anal-fistula-surgical-options-and-sphincter-preservation-counselling-pathway |
| CON:peripheral-arterial-disease | V45-peripheral-arterial-disease | Peripheral arterial disease | Cardio.json | asymptomatic-carotid-stenosis-surveillance-and-decision-pathway, diabetic-foot-vascular-assessment-and-revascularisation-pathway, intermittent-claudication-exercise-and-revascularisation-decision-pathway |
| CON:phenylketonuria | GEN12 | Phenylketonuria | GeneralPaediatrics.json | newborn-screening-pathway |
| CON:post-thrombotic-syndrome | EXP1-post-thrombotic-syndrome | Post-thrombotic syndrome | Cardio.json | post-thrombotic-syndrome-assessment-and-management-pathway |
| CON:rectal-prolapse | V46-rectal-prolapse, V46-rectal-prolapse-PAEDS | Rectal prolapse | GIT.json | rectal-prolapse-surgical-options-counselling-pathway |
| CON:respiratory-distress-syndrome-of-the-newborn | Resp57, RESPA40 | Respiratory Distress Syndrome (RDS) of the Newborn / Respiratory Distress Syndrome of the Newborn (RDS) | Respa.json | thermoregulation-and-hypothermia-in-the-newborn-pathway |
| CON:retinopathy-of-prematurity | EXP2-retinopathy-of-prematurity | Retinopathy of prematurity | GeneralPaediatrics.json | intraventricular-haemorrhage-and-periventricular-leukomalacia-pathway |
| CON:sepsis | V44-sepsis, V44-sepsis-PAEDS | Sepsis | Infectious.json | late-onset-neonatal-infection-recognition-pathway |
| CON:sickle-cell-disease | GEN6, Heme14, HEME7 | Sickle Cell Disease / Sickle Cell Disease (SCD) | GeneralPaediatrics.json, Heme.json | newborn-screening-pathway |
| CON:ulcerative-colitis | gastro35, GIT34 | Ulcerative Colitis | GIT.json | ileal-pouch-dysfunction-and-pouchitis-pathway |
| CON:varicose-veins | Cardio41 | Varicose Veins | Cardio.json | chronic-venous-disease-and-varicose-vein-intervention-pathway, post-thrombotic-syndrome-assessment-and-management-pathway |
| CON:vitamin-k-deficiency-bleeding-of-the-newborn | HEME47 | Vitamin K Deficiency Bleeding (VKDB) of the Newborn | Heme.json | routine-newborn-care-and-newborn-examination-pathway |

Also fixed with this map (Soi Fon Batch 9 QA conditions):
- Dated the 3 NHS newborn screening programme standards sources (blood spot last updated 16 April 2025; hearing 8 May 2025; NIPE 10 October 2024, standards from 1 April 2024) in newborn-screening-pathway and routine-newborn-care-and-newborn-examination-pathway.
- ECCO ulcerative colitis surgical guideline year verified correct: 2026 update (Journal of Crohn's and Colitis 2026;20(6):jjag072, doi:10.1093/ecco-jcc/jjag072, updating the 2022 guideline); citation pinned with volume/article/DOI in ileal-pouch-dysfunction-and-pouchitis-pathway and ulcerative-colitis-colectomy-and-ileal-pouch-counselling-pathway.

Status: needs-review. No doses. Cross_links in the 30 Batch 9 entries unchanged
(already present and now verified); this map is the merge-time linking record.
