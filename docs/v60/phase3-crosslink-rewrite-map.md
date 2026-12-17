# Phase 3 — Cross-link rewrite map (item 2)

Applied 2026-12-17 on `yamamoto/v60-integration-phase3`.

## What a "slug-form link" is

A part-b `cross_links` value in `CON:<slug>` form whose target is an
**old catalogue entity**, not a part-b entry. The direct catalogue ID
form is the old source record ID, e.g. `CON:female-infertility` ->
`V45-female-infertility`. Old catalogue records in `data-src/json/`
have no `cross_links` field at all; all rewritten instances are in
`data-src/v60/part-b/` files.

## Counts

- 126 distinct catalogue slugs found in part-b `cross_links` (266 instances, 126 files).
- **123 slugs rewritten, 259 instances, 125 files changed.**
- **7 instances held** (3 slugs, see below).
- 0 instances dropped: no file already contained all target record IDs
  alongside the slug (Batch 11 dedup rule never triggered).
- After the rewrite, part-b cross-link instances total 1,404:
  970 to part-b ids, 7 to old catalogue ids (the held slugs),
  427 record-id instances. The 259 rewritten instances expanded to
  354 record-id instances because multi-record entities write one
  record ID per record (46 slugs map to more than one record ID).

## Ordering rule

Multi-record entities receive **all** record IDs, adult records first,
then paediatric records (Batch 8/10 map order). 9 slugs were
order-sensitive because naive alphabetical sorting would put the
paediatric record first, e.g. `CON:acute-pancreatitis` -> `gastro61`,
`GIT29`; `CON:crohn-disease` -> `gastro29`, `GIT33`;
`CON:cystic-fibrosis` -> `Resp12`, `GEN5`, `RESPA23`;
`CON:sickle-cell-disease` -> `Heme14`, `GEN6`, `HEME7`.
Batch 8 listed only `gastro29` for Crohn disease; the derivation showed
`GIT33` ("Crohn's Disease", paediatric) also belongs to the same entity,
so both were written.

## Method

The rewrite map was derived from the build itself: `load_conditions()`
run in-process against the Phase 3 tree reproduced Phase 1 exactly
(3,489 entities; v60 cross-links 1,303 total, 1,233 resolved `CON:`,
70 resolved record ID, 0 unresolved; exactly one collision,
`CON:premature-ovarian-insufficiency`). Its `RECORD_ID_MAP` was
inverted to entity -> singleton record IDs and cross-checked against
the Batch 8/9/10 slug maps (95 map rows; 93 of the 126 slugs covered;
only 3 mismatches, all explained by the derivation). Edits were textual
replacements confined to each file's `"cross_links"` array span,
preserving each file's pretty/compact style; after each edit the file
was re-parsed and its `cross_links` compared to the expected new list.

## Held slugs (not rewritten)

These 3 slugs stay in `CON:` form because their record IDs are
ambiguous: the old catalogue reuses the same record ID across
populations for different diseases. Rewriting to the record ID would
make the build fail to resolve the link (`RECORD_ID_MAP[record_id]`
contains two entities; Phase 1 resolution requires exactly one). The
`CON:` form resolves directly and unambiguously in `ENT`.

1. `CON:abdominal-aortic-aneurysm` — 5 instances. `Cardio29` = Abdominal
   Aortic Aneurysm (AAA), adult; `Cardio29` also = Complete Heart Block,
   paediatric. `RECORD_ID_MAP['Cardio29'] = {CON:abdominal-aortic-aneurysm,
   CON:complete-heart-block}`.
2. `CON:patent-ductus-arteriosus` — 1 instance. `Cardio3` = Patent Ductus
   Arteriosus (PDA), adult; also Coarctation of the Aorta, paediatric.
   `Cardio19` = Nonbacterial Thrombotic Endocarditis, adult; also Patent
   Ductus Arteriosus, paediatric. Both candidate record IDs are ambiguous.
3. `CON:aortic-dissection` — 1 instance. `Cardio31` = Aortic Dissection,
   adult; `Cardio31` also = Rheumatic Heart Disease, paediatric.
   `RECORD_ID_MAP['Cardio31'] = {CON:aortic-dissection,
   CON:rheumatic-heart-disease}`.

## Rewrite table (123 slugs)

| Slug | Instances | Rewritten to |
|---|---|---|
| `CON:abdominal-trauma` | 1 | `V44-abdominal-trauma`, `V44-abdominal-trauma-PAEDS` |
| `CON:achalasia` | 1 | `gastro1` |
| `CON:acute-abdomen` | 1 | `EXP1-acute-abdomen`, `EXP1-acute-abdomen-PAEDS` |
| `CON:acute-cholecystitis` | 3 | `gastro59` |
| `CON:acute-hydrocephalus` | 2 | `EXP8-acute-hydrocephalus`, `EXP8-acute-hydrocephalus-PAEDS` |
| `CON:acute-lymphoblastic-leukemia` | 7 | `HEME59` |
| `CON:acute-pancreatitis` | 1 | `gastro61`, `GIT29` |
| `CON:acute-respiratory-distress-syndrome` | 2 | `Resp43` |
| `CON:acute-respiratory-failure` | 3 | `V44-acute-respiratory-failure`, `V44-acute-respiratory-failure-PAEDS` |
| `CON:adenomatous-colorectal-polyp` | 3 | `EXP1-adenomatous-colorectal-polyp` |
| `CON:airway-obstruction` | 6 | `V44-airway-obstruction`, `V44-airway-obstruction-PAEDS` |
| `CON:ampullary-carcinoma` | 1 | `EXP7-ampullary-carcinoma` |
| `CON:anal-fissure` | 1 | `V45-anal-fissure`, `V45-anal-fissure-PAEDS` |
| `CON:anal-fistula` | 1 | `V45-anal-fistula` |
| `CON:anaphylaxis` | 2 | `V44-anaphylaxis`, `V44-anaphylaxis-PAEDS` |
| `CON:anorectal-malformations` | 1 | `GIT12` |
| `CON:apnea-of-infancy-apnea-of-prematurity` | 1 | `RESPA34` |
| `CON:appendicitis` | 1 | `GIT20` |
| `CON:arteriovenous-malformation` | 3 | `neuro18`, `CNS25` |
| `CON:basal-skull-fracture` | 2 | `EXP5-basal-skull-fracture`, `EXP5-basal-skull-fracture-PAEDS` |
| `CON:birth-asphyxia` | 2 | `V44-birth-asphyxia`, `V44-birth-asphyxia-PAEDS` |
| `CON:bowel-obstruction` | 2 | `gastro26` |
| `CON:branchial-cleft-cyst` | 1 | `EXP3-branchial-cleft-cyst`, `EXP3-branchial-cleft-cyst-PAEDS` |
| `CON:cholangiocarcinoma` | 1 | `gastro56` |
| `CON:cholelithiasis` | 4 | `gastro58` |
| `CON:chronic-pancreatitis` | 1 | `gastro62` |
| `CON:chronic-subdural-haematoma` | 1 | `EXP1-chronic-subdural-haematoma` |
| `CON:cirrhosis` | 2 | `gastro46` |
| `CON:colorectal-carcinoma` | 8 | `gastro40` |
| `CON:congenital-diaphragmatic-hernia` | 1 | `V47-congenital-diaphragmatic-hernia`, `V47-congenital-diaphragmatic-hernia-PAEDS` |
| `CON:crohn-disease` | 3 | `gastro29`, `GIT33` |
| `CON:cystic-fibrosis` | 1 | `Resp12`, `GEN5`, `RESPA23` |
| `CON:deep-vein-thrombosis` | 5 | `EXP2-deep-vein-thrombosis` |
| `CON:delirium` | 2 | `V44-delirium` |
| `CON:depressed-skull-fracture` | 2 | `EXP8-depressed-skull-fracture`, `EXP8-depressed-skull-fracture-PAEDS` |
| `CON:diverticular-disease` | 2 | `gastro34` |
| `CON:diverticulitis` | 3 | `V45-diverticulitis` |
| `CON:esophageal-adenocarcinoma` | 1 | `gastro11` |
| `CON:esophageal-squamous-cell-carcinoma` | 1 | `gastro10` |
| `CON:familial-adenomatous-polyposis` | 2 | `gastro41` |
| `CON:female-infertility` | 3 | `V45-female-infertility` |
| `CON:fetal-growth-restriction` | 1 | `V45-fetal-growth-restriction` |
| `CON:focal-epilepsy` | 1 | `V46-focal-epilepsy`, `V46-focal-epilepsy-PAEDS` |
| `CON:foreign-body-airway-obstruction` | 1 | `EXP3-foreign-body-airway-obstruction`, `EXP3-foreign-body-airway-obstruction-PAEDS` |
| `CON:gallbladder-carcinoma` | 1 | `V46-gallbladder-carcinoma` |
| `CON:gastric-adenocarcinoma` | 1 | `gastro18` |
| `CON:gastroschisis` | 1 | `V47-gastroschisis`, `V47-gastroschisis-PAEDS` |
| `CON:glioblastoma` | 1 | `EXP4-glioblastoma` |
| `CON:gliomas` | 4 | `CNS35` |
| `CON:haemorrhoids` | 3 | `V46-haemorrhoids` |
| `CON:hepatoblastoma` | 1 | `EXP4-hepatoblastoma` |
| `CON:hiatus-hernia` | 2 | `V46-hiatus-hernia` |
| `CON:hirschsprung-associated-enterocolitis` | 1 | `EXP9-hirschsprung-associated-enterocolitis` |
| `CON:hirschsprung-disease` | 2 | `gastro33`, `GIT11` |
| `CON:hodgkin-lymphoma` | 2 | `HEME64` |
| `CON:hydrocephalus` | 4 | `CNS43` |
| `CON:hypercapnic-respiratory-failure` | 2 | `EXP1-hypercapnic-respiratory-failure`, `EXP1-hypercapnic-respiratory-failure-PAEDS` |
| `CON:hypospadias` | 1 | `V46-hypospadias`, `V46-hypospadias-PAEDS` |
| `CON:hypothermia` | 1 | `V44-hypothermia`, `V44-hypothermia-PAEDS` |
| `CON:inguinal-hernia` | 3 | `V46-inguinal-hernia`, `V46-inguinal-hernia-PAEDS` |
| `CON:intervertebral-disc-herniation` | 4 | `msk62` |
| `CON:intestinal-atresia` | 1 | `GIT7` |
| `CON:intracranial-hypertension` | 1 | `CNS46` |
| `CON:intraventricular-haemorrhage-of-prematurity` | 1 | `EXP6-intraventricular-haemorrhage-of-prematurity` |
| `CON:leukemia` | 7 | `HEME58` |
| `CON:local-anaesthetic-systemic-toxicity` | 4 | `EXP8-local-anaesthetic-systemic-toxicity`, `EXP8-local-anaesthetic-systemic-toxicity-PAEDS` |
| `CON:lymphoma` | 3 | `male17`, `HEME63` |
| `CON:male-infertility` | 2 | `V46-male-infertility` |
| `CON:malignant-spinal-cord-compression` | 4 | `V44-malignant-spinal-cord-compression` |
| `CON:meconium-ileus` | 1 | `GIT13` |
| `CON:medulloblastoma` | 4 | `CNS36` |
| `CON:meningioma` | 5 | `V47-meningioma` |
| `CON:mycotic-aortic-aneurysm` | 1 | `EXP8-mycotic-aortic-aneurysm`, `EXP8-mycotic-aortic-aneurysm-PAEDS` |
| `CON:neonatal-cholestasis` | 1 | `GIT22` |
| `CON:neonatal-hypoglycaemia` | 2 | `EXP2-neonatal-hypoglycaemia` |
| `CON:neonatal-jaundice` | 2 | `V44-neonatal-jaundice`, `V44-neonatal-jaundice-PAEDS` |
| `CON:neonatal-meningitis` | 1 | `EXP6-neonatal-meningitis` |
| `CON:neonatal-pneumonia` | 1 | `EXP6-neonatal-pneumonia` |
| `CON:neonatal-sepsis` | 3 | `V44-neonatal-sepsis`, `V44-neonatal-sepsis-PAEDS` |
| `CON:neuroblastoma` | 1 | `Endo38` |
| `CON:neutropenic-sepsis` | 3 | `EXP1-neutropenic-sepsis`, `EXP1-neutropenic-sepsis-PAEDS` |
| `CON:nonfunctioning-pituitary-adenoma` | 2 | `EXP4-nonfunctioning-pituitary-adenoma` |
| `CON:obstetric-anal-sphincter-injury` | 1 | `EXP7-obstetric-anal-sphincter-injury` |
| `CON:ovarian-hyperstimulation-syndrome` | 1 | `EXP3-ovarian-hyperstimulation-syndrome` |
| `CON:overactive-bladder` | 1 | `V47-overactive-bladder` |
| `CON:pancreatic-ductal-adenocarcinoma` | 2 | `gastro63` |
| `CON:pelvic-organ-prolapse` | 5 | `V45-pelvic-organ-prolapse` |
| `CON:perianal-abscess` | 1 | `V46-perianal-abscess`, `V46-perianal-abscess-PAEDS` |
| `CON:perianal-crohn-disease` | 2 | `EXP8-perianal-crohn-disease`, `EXP8-perianal-crohn-disease-PAEDS` |
| `CON:peripheral-arterial-disease` | 8 | `V45-peripheral-arterial-disease` |
| `CON:phenylketonuria` | 1 | `GEN12` |
| `CON:post-intubation-tracheal-stenosis` | 2 | `EXP8-post-intubation-tracheal-stenosis`, `EXP8-post-intubation-tracheal-stenosis-PAEDS` |
| `CON:post-thrombotic-syndrome` | 1 | `EXP1-post-thrombotic-syndrome` |
| `CON:pre-eclampsia` | 1 | `V44-pre-eclampsia` |
| `CON:preterm-labour` | 1 | `V45-preterm-labour` |
| `CON:rectal-prolapse` | 3 | `V46-rectal-prolapse`, `V46-rectal-prolapse-PAEDS` |
| `CON:recurrent-miscarriage` | 1 | `V45-recurrent-miscarriage` |
| `CON:respiratory-distress-syndrome-of-the-newborn` | 3 | `Resp57`, `RESPA40` |
| `CON:retinoblastoma` | 2 | `EXP3-retinoblastoma` |
| `CON:retinopathy-of-prematurity` | 2 | `EXP2-retinopathy-of-prematurity` |
| `CON:ruptured-abdominal-aortic-aneurysm` | 2 | `EXP4-ruptured-abdominal-aortic-aneurysm` |
| `CON:sepsis` | 7 | `V44-sepsis`, `V44-sepsis-PAEDS` |
| `CON:sepsis-associated-acute-kidney-injury` | 1 | `EXP9-sepsis-associated-acute-kidney-injury`, `EXP9-sepsis-associated-acute-kidney-injury-PAEDS` |
| `CON:septic-shock` | 1 | `V44-septic-shock`, `V44-septic-shock-PAEDS` |
| `CON:sickle-cell-disease` | 1 | `Heme14`, `GEN6`, `HEME7` |
| `CON:spinal-cord-injury` | 1 | `V44-spinal-cord-injury`, `V44-spinal-cord-injury-PAEDS` |
| `CON:spinal-epidural-abscess` | 2 | `V44-spinal-epidural-abscess` |
| `CON:splenic-rupture` | 1 | `EXP4-splenic-rupture`, `EXP4-splenic-rupture-PAEDS` |
| `CON:stress-urinary-incontinence` | 1 | `V45-stress-urinary-incontinence` |
| `CON:subarachnoid-hemorrhage` | 3 | `neuro17` |
| `CON:subdural-hematoma` | 3 | `neuro23` |
| `CON:thyroid-carcinoma` | 1 | `ENDO17` |
| `CON:traumatic-brain-injury` | 3 | `V44-traumatic-brain-injury`, `V44-traumatic-brain-injury-PAEDS` |
| `CON:trigeminal-neuralgia` | 1 | `V47-trigeminal-neuralgia` |
| `CON:ulcerative-colitis` | 4 | `gastro35`, `GIT34` |
| `CON:unruptured-cerebral-aneurysm` | 2 | `EXP5-unruptured-cerebral-aneurysm` |
| `CON:urge-urinary-incontinence` | 1 | `V47-urge-urinary-incontinence` |
| `CON:varicose-veins` | 3 | `Cardio41` |
| `CON:ventriculoperitoneal-shunt-infection` | 1 | `EXP7-ventriculoperitoneal-shunt-infection`, `EXP7-ventriculoperitoneal-shunt-infection-PAEDS` |
| `CON:ventriculoperitoneal-shunt-malfunction` | 1 | `EXP7-ventriculoperitoneal-shunt-malfunction`, `EXP7-ventriculoperitoneal-shunt-malfunction-PAEDS` |
| `CON:vitamin-k-deficiency-bleeding-of-the-newborn` | 1 | `HEME47` |
| `CON:volvulus` | 1 | `EXP2-volvulus`, `EXP2-volvulus-PAEDS` |
| `CON:wilms-tumor` | 1 | `renal36` |

## Held slugs in the table

| Slug | Instances | Candidate record IDs (ambiguous) |
|---|---|---|
| `CON:abdominal-aortic-aneurysm` | 5 |  |
| `CON:aortic-dissection` | 1 |  |
| `CON:patent-ductus-arteriosus` | 1 |  |

## Note on the Phase 1 map

`docs/v60/phase1-crosslink-map.md` is the Phase 1 record; it is
historical and superseded for the rewritten files. It was not edited
as if it were current.
