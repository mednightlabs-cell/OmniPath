# Batch 8 catalogue cross-link mapping (Soi Fon QA condition, 78caa8db7c)

Batch 8 (30 entries, 254 total) carries 108 cross_links: as merged to main
(4c966992) 53 resolve inside part-b and 55 point at 43 unique existing
catalogue entities (listed below; the 43rd, CON:pelvic-organ-prolapse, was
retargeted at merge from a part-b slug — post-merge QA condition, soifon
3bc0df4). Every slug was
verified 2026-12-16 against main (42e445f) catalogue: 4,176 entities across
data-src/json/*.json, matched by slugified entity name (pelvic-organ-prolapse
re-verified 2026-12-16 against main 4c966992 Female.json). All 43 exist; no slug
changes needed. Five catalogue names carry a parenthetical suffix
(acute-lymphoblastic-leukemia, cholelithiasis, intracranial-hypertension,
subarachnoid-hemorrhage, arteriovenous-malformation) — slug is the base name.
Where duplicate/PAEDS-variant catalogue IDs exist, all are listed; Yamamoto to
link the canonical entity at merge (one entity per disease).

Topic lists named in the Batch 8 commit message but absent from that commit
landed with Batch 9 (b8fb0f486d): batch6 anaesthesia/colorectal/paediatric-surgery/
upper-gi-hpb/vascular + batch7 paediatric-oncology lists modified,
batch9 neonatology list added (docs/v60-aizen/).

| cross_link slug | catalogue ID(s) | catalogue name | file | used by (batch 8) |
|---|---|---|---|---|
| CON:acute-hydrocephalus | EXP8-acute-hydrocephalus, EXP8-acute-hydrocephalus-PAEDS | Acute hydrocephalus | Emergency.json | external-ventricular-drain-care-and-complications-pathway, intracerebral-haemorrhage-neurosurgical-assessment-pathway |
| CON:acute-lymphoblastic-leukemia | HEME59 | Acute Lymphoblastic Leukemia (ALL) | Heme.json | cardiac-renal-and-hearing-late-effects-surveillance-counselling-after-childhood-cancer-treatment, clinical-trial-discussion-consent-and-assent-pathway-in-childhood-cancer, oral-mucositis-and-mouth-care-supportive-pathway-in-children-on-cancer-treatment |
| CON:acute-pancreatitis | gastro61, GIT29 | Acute Pancreatitis | GIT.json | choledocholithiasis-and-bile-duct-clearance-pathway |
| CON:airway-obstruction | V44-airway-obstruction, V44-airway-obstruction-PAEDS | Airway obstruction | Emergency.json, GeneralPaediatrics.json | difficult-airway-assessment-and-planning, perioperative-management-of-obstructive-sleep-apnoea, tracheostomy-care-and-weaning-in-critical-care |
| CON:arteriovenous-malformation | neuro18, CNS25 | Arteriovenous Malformation (AVM) | CNS.json | intracerebral-haemorrhage-neurosurgical-assessment-pathway |
| CON:basal-skull-fracture | EXP5-basal-skull-fracture, EXP5-basal-skull-fracture-PAEDS | Basal skull fracture | Emergency.json | postoperative-cerebrospinal-fluid-leak-assessment-pathway |
| CON:bowel-obstruction | gastro26 | Bowel Obstruction | GIT.json | emergency-large-bowel-obstruction-surgical-decision-pathway |
| CON:cholelithiasis | gastro58 | Cholelithiasis (Gallstones) | GIT.json | choledocholithiasis-and-bile-duct-clearance-pathway |
| CON:chronic-pancreatitis | gastro62 | Chronic Pancreatitis | GIT.json | pancreatic-cyst-and-intraductal-papillary-mucinous-neoplasm-surveillance-and-surgical-referral-pathway |
| CON:colorectal-carcinoma | gastro40 | Colorectal Carcinoma | GIT.json | emergency-large-bowel-obstruction-surgical-decision-pathway |
| CON:congenital-diaphragmatic-hernia | V47-congenital-diaphragmatic-hernia, V47-congenital-diaphragmatic-hernia-PAEDS | Congenital diaphragmatic hernia | GeneralPaediatrics.json | congenital-lung-malformation-assessment-and-surgical-pathway |
| CON:crohn-disease | gastro29 | Crohn Disease | GIT.json | crohn-disease-surgical-decision-and-optimisation-pathway |
| CON:deep-vein-thrombosis | EXP2-deep-vein-thrombosis | Deep vein thrombosis | Cardio.json | hospital-acquired-venous-thromboembolism-prevention-pathway |
| CON:delirium | V44-delirium | Delirium | Psychiatry.json | intensive-care-sedation-analgesia-and-delirium-pathway |
| CON:depressed-skull-fracture | EXP8-depressed-skull-fracture, EXP8-depressed-skull-fracture-PAEDS | Depressed skull fracture | Emergency.json | extradural-haematoma-assessment-and-neurosurgical-referral-pathway |
| CON:diverticulitis | V45-diverticulitis | Diverticulitis | GIT.json | emergency-large-bowel-obstruction-surgical-decision-pathway |
| CON:foreign-body-airway-obstruction | EXP3-foreign-body-airway-obstruction, EXP3-foreign-body-airway-obstruction-PAEDS | Foreign body airway obstruction | Emergency.json | difficult-airway-assessment-and-planning |
| CON:gliomas | CNS35 | Gliomas | CNS.json | neurocognitive-and-educational-late-effects-monitoring-after-childhood-brain-tumour-treatment |
| CON:hepatoblastoma | EXP4-hepatoblastoma | Hepatoblastoma | GIT.json | cancer-predisposition-assessment-and-family-genetic-counselling-pathway-in-children |
| CON:hodgkin-lymphoma | HEME64 | Hodgkin Lymphoma | Heme.json | cardiac-renal-and-hearing-late-effects-surveillance-counselling-after-childhood-cancer-treatment |
| CON:hydrocephalus | CNS43 | Hydrocephalus | CNS.json | external-ventricular-drain-care-and-complications-pathway, intracerebral-haemorrhage-neurosurgical-assessment-pathway, postoperative-cerebrospinal-fluid-leak-assessment-pathway |
| CON:hypothermia | V44-hypothermia, V44-hypothermia-PAEDS | Hypothermia | Emergency.json, GeneralPaediatrics.json | perioperative-hypothermia-prevention |
| CON:intracranial-hypertension | CNS46 | Intracranial Hypertension (Pseudotumor Cerebri) | CNS.json | decompressive-craniectomy-decision-and-aftercare-pathway |
| CON:leukemia | HEME58 | Leukemia | Heme.json | sibling-support-and-family-bereavement-pathway-in-childhood-cancer |
| CON:malignant-spinal-cord-compression | V44-malignant-spinal-cord-compression | Malignant spinal cord compression | Heme.json | spinal-metastases-without-cord-compression-pathway |
| CON:medulloblastoma | CNS36 | Medulloblastoma | CNS.json | cancer-predisposition-assessment-and-family-genetic-counselling-pathway-in-children, neurocognitive-and-educational-late-effects-monitoring-after-childhood-brain-tumour-treatment |
| CON:meningioma | V47-meningioma | Meningioma | CNS.json | postoperative-cerebrospinal-fluid-leak-assessment-pathway |
| CON:obstetric-anal-sphincter-injury | EXP7-obstetric-anal-sphincter-injury | Obstetric anal sphincter injury | Female.json | faecal-incontinence-assessment-and-stepped-management-pathway |
| CON:pancreatic-ductal-adenocarcinoma | gastro63 | Pancreatic Ductal Adenocarcinoma | GIT.json | pancreatic-cyst-and-intraductal-papillary-mucinous-neoplasm-surveillance-and-surgical-referral-pathway |
| CON:pelvic-organ-prolapse | V45-pelvic-organ-prolapse | Pelvic organ prolapse | Female.json | obstructed-defecation-and-pelvic-floor-dyssynergia-pathway (retargeted at merge 4c966992 from CON:pelvic-organ-prolapse-assessment-and-management) |
| CON:perianal-crohn-disease | EXP8-perianal-crohn-disease, EXP8-perianal-crohn-disease-PAEDS | Perianal Crohn disease | GIT.json | crohn-disease-surgical-decision-and-optimisation-pathway |
| CON:peripheral-arterial-disease | V45-peripheral-arterial-disease | Peripheral arterial disease | Cardio.json | major-lower-limb-amputation-decision-and-rehabilitation-pathway |
| CON:post-intubation-tracheal-stenosis | EXP8-post-intubation-tracheal-stenosis, EXP8-post-intubation-tracheal-stenosis-PAEDS | Post-intubation tracheal stenosis | ENT.json | tracheostomy-care-and-weaning-in-critical-care |
| CON:rectal-prolapse | V46-rectal-prolapse, V46-rectal-prolapse-PAEDS | Rectal prolapse | GIT.json | faecal-incontinence-assessment-and-stepped-management-pathway, obstructed-defecation-and-pelvic-floor-dyssynergia-pathway |
| CON:retinoblastoma | EXP3-retinoblastoma | Retinoblastoma | Eye.json | cancer-predisposition-assessment-and-family-genetic-counselling-pathway-in-children |
| CON:subarachnoid-hemorrhage | neuro17 | Subarachnoid Hemorrhage (Saccular Aneurysm / Berry Aneurysm) | CNS.json | external-ventricular-drain-care-and-complications-pathway, intracerebral-haemorrhage-neurosurgical-assessment-pathway |
| CON:subdural-hematoma | neuro23 | Subdural Hematoma | CNS.json | decompressive-craniectomy-decision-and-aftercare-pathway, extradural-haematoma-assessment-and-neurosurgical-referral-pathway |
| CON:traumatic-brain-injury | V44-traumatic-brain-injury, V44-traumatic-brain-injury-PAEDS | Traumatic brain injury | Emergency.json, GeneralPaediatrics.json | decompressive-craniectomy-decision-and-aftercare-pathway, extradural-haematoma-assessment-and-neurosurgical-referral-pathway |
| CON:ulcerative-colitis | gastro35, GIT34 | Ulcerative Colitis | GIT.json | ulcerative-colitis-colectomy-and-ileal-pouch-counselling-pathway |
| CON:unruptured-cerebral-aneurysm | EXP5-unruptured-cerebral-aneurysm | Unruptured cerebral aneurysm | CNS.json | intracerebral-haemorrhage-neurosurgical-assessment-pathway |
| CON:ventriculoperitoneal-shunt-infection | EXP7-ventriculoperitoneal-shunt-infection, EXP7-ventriculoperitoneal-shunt-infection-PAEDS | Ventriculoperitoneal shunt infection | Emergency.json | external-ventricular-drain-care-and-complications-pathway |
| CON:ventriculoperitoneal-shunt-malfunction | EXP7-ventriculoperitoneal-shunt-malfunction, EXP7-ventriculoperitoneal-shunt-malfunction-PAEDS | Ventriculoperitoneal shunt malfunction | Emergency.json | external-ventricular-drain-care-and-complications-pathway |
| CON:volvulus | EXP2-volvulus, EXP2-volvulus-PAEDS | Volvulus | GIT.json | emergency-large-bowel-obstruction-surgical-decision-pathway |

Status: needs-review. No doses. Cross_links in the 30 Batch 8 entries unchanged
(already present and now verified); this map is the merge-time linking record.
