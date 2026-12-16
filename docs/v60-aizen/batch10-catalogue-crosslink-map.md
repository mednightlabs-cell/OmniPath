# Batch 10 catalogue cross-link mapping (Soi Fon QA condition, 51f7e46194)

Batch 10 (30 entries, 314 total) carries 85 cross_links: 53 resolve inside part-b,
32 point at 27 unique existing catalogue entities (listed below). Every slug was
verified 2026-12-16 against main (42e445f) catalogue: 4,176 entities across
data-src/json/*.json, matched by slugified entity name. All 25 exist; no slug
changes needed. Where duplicate/PAEDS-variant catalogue IDs exist, all are listed;
Yamamoto to link the canonical entity at merge (one entity per disease).

| cross_link slug | catalogue ID(s) | catalogue name | file | used by (batch 10) |
|---|---|---|---|---|
| CON:abdominal-aortic-aneurysm | Cardio29 | Abdominal Aortic Aneurysm (AAA) | Cardio.json | iliac-artery-aneurysm-assessment-and-repair-decision-pathway, popliteal-artery-aneurysm-assessment-and-surveillance-pathway, vascular-graft-and-endograft-infection-recognition-pathway |
| CON:abdominal-trauma | V44-abdominal-trauma, V44-abdominal-trauma-PAEDS | Abdominal trauma | Emergency.json, GeneralPaediatrics.json | paediatric-solid-organ-injury-non-operative-management-pathway |
| CON:achalasia | gastro1 | Achalasia | GIT.json | hiatus-hernia-and-anti-reflux-surgery-assessment-pathway |
| CON:acute-cholecystitis | gastro59 | Acute Cholecystitis | GIT.json | incidental-gallbladder-cancer-after-cholecystectomy-pathway |
| CON:anorectal-malformations | GIT12 | Anorectal Malformations (Imperforate Anus) | GIT.json | anorectal-malformation-and-hirschsprung-disease-bowel-management-and-follow-up-pathway |
| CON:birth-asphyxia | V44-birth-asphyxia, V44-birth-asphyxia-PAEDS | Birth asphyxia | GeneralPaediatrics.json | newborn-transition-and-life-support-at-birth-pathway |
| CON:branchial-cleft-cyst | EXP3-branchial-cleft-cyst, EXP3-branchial-cleft-cyst-PAEDS | Branchial cleft cyst | ENT.json | thyroglossal-duct-cyst-assessment-and-excision-pathway |
| CON:cholelithiasis | gastro58 | Cholelithiasis (Gallstones) | GIT.json | incidental-gallbladder-cancer-after-cholecystectomy-pathway |
| CON:cirrhosis | gastro46 | Cirrhosis | GIT.json | liver-metastases-resection-and-hepatobiliary-mdt-pathway |
| CON:colorectal-carcinoma | gastro40 | Colorectal Carcinoma | GIT.json | liver-metastases-resection-and-hepatobiliary-mdt-pathway |
| CON:deep-vein-thrombosis | EXP2-deep-vein-thrombosis | Deep vein thrombosis | Cardio.json | thoracic-outlet-syndrome-vascular-assessment-pathway |
| CON:gallbladder-carcinoma | V46-gallbladder-carcinoma | Gallbladder carcinoma | GIT.json | incidental-gallbladder-cancer-after-cholecystectomy-pathway |
| CON:hiatus-hernia | V46-hiatus-hernia | Hiatus hernia | GIT.json | hiatus-hernia-and-anti-reflux-surgery-assessment-pathway |
| CON:hirschsprung-associated-enterocolitis | EXP9-hirschsprung-associated-enterocolitis | Hirschsprung-associated enterocolitis | GIT.json | anorectal-malformation-and-hirschsprung-disease-bowel-management-and-follow-up-pathway |
| CON:hirschsprung-disease | gastro33, GIT11 | Hirschsprung Disease / Hirschsprung Disease (Congenital Aganglionic Megacolon) | GIT.json | anorectal-malformation-and-hirschsprung-disease-bowel-management-and-follow-up-pathway |
| CON:leukemia | HEME58 | Leukemia | Heme.json | blood-product-transfusion-support-and-family-counselling-pathway-in-childhood-cancer |
| CON:lymphoedema | EXP1-lymphoedema, EXP1-lymphoedema-PAEDS | Lymphoedema | Cardio.json | lymphoedema-assessment-and-management-pathway |
| CON:mycotic-aortic-aneurysm | EXP8-mycotic-aortic-aneurysm, EXP8-mycotic-aortic-aneurysm-PAEDS | Mycotic aortic aneurysm | Cardio.json | vascular-graft-and-endograft-infection-recognition-pathway |
| CON:neonatal-sepsis | V44-neonatal-sepsis, V44-neonatal-sepsis-PAEDS | Neonatal sepsis | Infectious.json | necrotising-enterocolitis-surgical-pathway |
| CON:patent-ductus-arteriosus | Cardio3, Cardio19 | Patent Ductus Arteriosus (PDA) | Cardio.json | patent-ductus-arteriosus-assessment-pathway-in-the-preterm-infant |
| CON:peripheral-arterial-disease | V45-peripheral-arterial-disease | Peripheral arterial disease | Cardio.json | dialysis-vascular-access-assessment-and-surveillance-pathway, popliteal-artery-aneurysm-assessment-and-surveillance-pathway |
| CON:preterm-labour | V45-preterm-labour | Preterm labour | Female.json | preterm-neonatal-unit-admission-family-integrated-care-and-discharge-planning-pathway |
| CON:respiratory-distress-syndrome-of-the-newborn | Resp57, RESPA40 | Respiratory Distress Syndrome (RDS) of the Newborn / Respiratory Distress Syndrome of the Newborn (RDS) | Respa.json | newborn-transition-and-life-support-at-birth-pathway, patent-ductus-arteriosus-assessment-pathway-in-the-preterm-infant |
| CON:retinopathy-of-prematurity | EXP2-retinopathy-of-prematurity | Retinopathy of prematurity | GeneralPaediatrics.json | retinopathy-of-prematurity-screening-and-referral-pathway |
| CON:splenic-rupture | EXP4-splenic-rupture, EXP4-splenic-rupture-PAEDS | Splenic rupture | Emergency.json | paediatric-solid-organ-injury-non-operative-management-pathway |
| CON:thyroglossal-duct-cyst | Endo23 | Thyroglossal Duct Cyst | Endo.json | thyroglossal-duct-cyst-assessment-and-excision-pathway |
| CON:thyroid-carcinoma | ENDO17 | Thyroid Carcinoma | Endo.json | thyroglossal-duct-cyst-assessment-and-excision-pathway |

Also fixed with this map (Soi Fon Batch 10 QA condition):
- Spelling: pruritus corrected (was misspelled with an i)  in the Scottish Palliative Care
  Guidelines source citations in pruritus-in-advanced-disease (7 blocks) and in
  batch5-palliative-medicine-topics.md.

Status: needs-review. No doses. Cross_links in the 30 Batch 10 entries unchanged
(already present and now verified); this map is the merge-time linking record.
