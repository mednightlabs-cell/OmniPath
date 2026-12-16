# OmniPath — Specialty Explore, Phase 0b Block Audit: Per-Branch Worklists

Date: 2026-12-15. Status: read-only audit, no app code changed, no database
changed, nothing pushed. Source: the v59 database (3,001 CON), verified in the
Phase 0 v59 re-run (`omnipath-specialty-explore-phase0-recount-v59.md`).

## 0. Method — read before trusting any number

1. **Candidates are name-keyword matches** against CON names in the v59 DB,
   plus system/age-facet rules where stated. Every branch lists its exact
   keywords in its section. Keyword lists are a first pass: Phase 1/3 review
   confirms each candidate before it ships. False positives found and removed
   during review are listed in §5.
2. **Re-tag** = the topic is browsable under the branch as-is (grouping branches,
   or the branch's angle is already named in the topic's `treatment` facets).
   **Needs block** = the topic belongs under the branch but no procedure/angle
   is named in its treatment facets, so one new specialty-scoped block must be
   written on the existing entity. This is a proxy, not a reading of the full
   text: section bodies in the shipped DB are stored compressed in
   `section_pack` and were not decompressed in this session, so the check used
   the plain-text `facet` table (`kind='treatment'`, 1,289 of 3,245 entities
   with treatment facets already name a surgical procedure). A 're-tag' topic
   may still gain a richer specialty block in Phase 3 for depth; that is a
   quality decision, not a gate.
3. **New entries** = topics that do not exist yet, counted against the plan's
   'balanced' bar: every branch has 30 topics minimum, 40 for balanced.
   `new_min` = 30 − usable; `new_bal` = 40 − usable, where usable =
   re-tag + needs-block. Sums across branches are **upper bounds**: a new
   topic that serves two branches (e.g. paediatric neurosurgery) counts once
   in reality but once per branch here.
4. **No clinical content was written.** No doses, no conditions, no blocks.
   Worklists only.

## 1. Summary — every missing branch

| Branch | Specialty | Existing usable | Re-tag | Needs block | New entries (min 30) | New entries (balanced 40) |
|---|---|---:|---:|---:|---:|---:|
| Obstetrics | obstetrics-gynaecology | 28 | 28 | 0 | 2 | 12 |
| Gynae Oncology | obstetrics-gynaecology | 28 | 28 | 0 | 2 | 12 |
| Reproductive Endocrinology & Infertility | obstetrics-gynaecology | 10 | 10 | 0 | 20 | 30 |
| Urogynaecology | obstetrics-gynaecology | 7 | 7 | 0 | 23 | 33 |
| Fetal Medicine | obstetrics-gynaecology | 7 | 7 | 0 | 23 | 33 |
| Family Planning & Menopause | obstetrics-gynaecology | 1 | 1 | 0 | 29 | 39 |
| General Surgery | surgery | 58 | 52 | 6 | 0 | 0 |
| Neurosurgery | surgery | 22 | 22 | 0 | 8 | 18 |
| Cardiothoracic Surgery | surgery | 40 | 38 | 2 | 0 | 0 |
| Vascular Surgery | surgery | 20 | 17 | 3 | 10 | 20 |
| Plastic & Reconstructive Surgery | surgery | 9 | 9 | 0 | 21 | 31 |
| Anaesthesia & Critical Care | surgery | 19 | 2 | 17 | 11 | 21 |
| Breast Surgery | surgery | 9 | 9 | 0 | 21 | 31 |
| Colorectal Surgery | surgery | 16 | 16 | 0 | 14 | 24 |
| Upper GI / HPB Surgery | surgery | 30 | 26 | 4 | 0 | 10 |
| Paediatric Surgery | surgery | 29 | 27 | 2 | 1 | 11 |
| Paediatric Nephrology (named branch) | paediatrics | 61 | 61 | 0 | 0 | 0 |
| Neonatology | paediatrics | 29 | 29 | 0 | 1 | 11 |
| Paediatric Oncology | paediatrics | 17 | 17 | 0 | 13 | 23 |
| Paediatric Neurology | paediatrics | 114 | 114 | 0 | 0 | 0 |
| Developmental Medicine | paediatrics | 6 | 6 | 0 | 24 | 34 |
| Adolescent Medicine | paediatrics | 9 | 9 | 0 | 21 | 31 |
| Paediatric Emergency & Critical Care | paediatrics | 165 | 165 | 0 | 0 | 0 |
| Oncology / Haem-oncology | internal-medicine | 157 | 157 | 0 | 0 | 0 |
| Geriatrics | internal-medicine | 15 | 15 | 0 | 15 | 25 |
| Palliative Medicine | internal-medicine | 0 | 0 | 0 | 30 | 40 |
| Clinical Genetics | internal-medicine | 54 | 54 | 0 | 0 | 0 |
| Child Psychiatry | cross-cutting | 62 | 62 | 0 | 0 | 0 |
| **Total (branches overlap)** | | **1022** | **988** | **34** | **289** | **489** |

Unique existing topics usable across all missing branches: **864 of 3,001
(28%)**. The rest of the catalogue already sits in a named
branch of the tree.

Per-specialty new-entry totals (paediatric surgery counted under Paediatrics,
not double-counted under Surgery):

| Specialty | New entries (min) | New entries (balanced) |
|---|---:|---:|
| obstetrics-gynaecology | 99 | 159 |
| surgery | 85 | 155 |
| paediatrics | 60 | 110 |
| internal-medicine | 45 | 65 |
| cross-cutting | 0 | 0 |
| **Total** | **289** | **489** |

## 2. Corrected estimate (replaces final plan §5)

- **New entries: 289 minimum, 489 balanced** (upper bounds, see §0.3),
  against the plan's ~600. The plan overstated new entries because it did not
  count how many missing-branch topics already exist: 864 existing topics
  re-tag or take a block, most of them paediatric slices of existing systems
  (paediatric neurology 114, paediatric emergency 165) and existing cancers
  (oncology 157).
- **Must-write new blocks on existing entries: 34** (listed in §3), against
  the plan's ~500. The ~500 was a depth estimate (richer specialty blocks on
  already-covered topics); 34 is the minimum for every branch to be browsable.
- **Catalogue: 3,001 → 3,290 (minimum) / 3,490 (balanced)**, against the plan's
  ~3,600. Minimum-viable in the plan was ~400 entries + ~300 blocks; the
  audit says ~289 entries + 34 must-write blocks, with depth blocks on top
  only where Phase 3 judges them worth writing.

## 3. Worklists

`Re-tag` tables list topics that need only the specialty tag. `Needs block`
tables list topics that need one new specialty-scoped block. `New entries`
lists are counts only — the topics do not exist yet, so there is nothing to
list; Phase 3 drafts them from the branch's missing-topic list in §4.

### Obstetrics (`obstetrics`) — obstetrics-gynaecology

Existing usable: **28** (re-tag 28, needs block 0). New entries to reach 30: **2**; to reach 40: **12**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:breech-presentation` | Breech presentation | female | adult-only |
| `CON:caesarean-scar-pregnancy` | Caesarean scar pregnancy | female | adult-only |
| `CON:cephalopelvic-disproportion` | Cephalopelvic disproportion | female | adult-only |
| `CON:chorioamnionitis` | Chorioamnionitis | female | adult-only |
| `CON:defibulation-in-labour` | Defibulation in labour | female | adult-only |
| `CON:eclampsia` | Eclampsia | female | adult-only |
| `CON:ectopic-pregnancy` | Ectopic Pregnancy | female | adult-only |
| `CON:fetal-growth-restriction` | Fetal growth restriction | female | adult-only |
| `CON:intrahepatic-cholestasis-of-pregnancy` | Intrahepatic cholestasis of pregnancy | female | adult-only |
| `CON:intrauterine-fetal-death` | Intrauterine fetal death | female | adult-only |
| `CON:molar-pregnancy` | Molar pregnancy | female | adult-only |
| `CON:multiple-pregnancy` | Multiple pregnancy | female | adult-only |
| `CON:obstetric-anal-sphincter-injury` | Obstetric anal sphincter injury | female | adult-only |
| `CON:obstetric-fistula` | Obstetric fistula | female | adult-only |
| `CON:obstructed-labour` | Obstructed labour | female | adult-only |
| `CON:placenta-accreta-spectrum` | Placenta accreta spectrum | female | adult-only |
| `CON:placenta-praevia` | Placenta praevia | female | adult-only |
| `CON:placental-abruption` | Placental abruption | female | adult-only |
| `CON:postpartum-endometritis` | Postpartum endometritis | female | adult-only |
| `CON:postpartum-haemorrhage` | Postpartum haemorrhage | female | adult-only |
| `CON:pre-eclampsia` | Pre-eclampsia | female | adult-only |
| `CON:preterm-labour` | Preterm labour | female | adult-only |
| `CON:preterm-prelabour-rupture-of-membranes` | Preterm prelabour rupture of membranes | female | adult-only |
| `CON:prolonged-labour` | Prolonged labour | female | adult-only |
| `CON:pubic-symphysis-diastasis-in-pregnancy` | Pubic symphysis diastasis in pregnancy | female | adult-only |
| `CON:retained-placenta` | Retained placenta | female | adult-only |
| `CON:obstetric-acute-kidney-injury` | Obstetric acute kidney injury | renal | adult-only |
| `CON:ruptured-ectopic-pregnancy` | Ruptured ectopic pregnancy | emergency | adult-only |

### Gynae Oncology (`gynae-oncology`) — obstetrics-gynaecology

Existing usable: **28** (re-tag 28, needs block 0). New entries to reach 30: **2**; to reach 40: **12**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:adenocarcinoma-in-situ-and-invasive-adenocarcinoma` | Adenocarcinoma in situ (AIS) and Invasive Adenocarcinoma (of Cervix) | female | adult-only |
| `CON:breast-cancer` | Breast cancer | female | adult-only |
| `CON:cervical-adenocarcinoma` | Cervical adenocarcinoma | female | adult-only |
| `CON:cervical-cancer` | Cervical cancer | female | adult-only |
| `CON:cervical-intraepithelial-neoplasia-squamous-intraepithelial-lesion` | Cervical Intraepithelial Neoplasia (CIN) / Squamous Intraepithelial Lesion (SIL) | female | adult-only |
| `CON:choriocarcinoma` | Choriocarcinoma | female | adult-only |
| `CON:clear-cell-carcinoma` | Clear Cell Carcinoma (Ovarian) | female | adult-only |
| `CON:ductal-carcinoma-in-situ` | Ductal Carcinoma in situ (DCIS) | female | adult-only |
| `CON:endometrial-carcinoma` | Endometrial Carcinoma | female | adult-only |
| `CON:endometrioid-tumors` | Endometrioid Tumors (Ovarian) | female | adult-only |
| `CON:er-pr-positive-breast-cancer` | ER/PR Positive Breast Cancer | female | adult-only |
| `CON:gestational-trophoblastic-neoplasia` | Gestational trophoblastic neoplasia | female | adult-only |
| `CON:her2-neu-positive-breast-cancer` | HER2/neu Positive Breast Cancer | female | adult-only |
| `CON:inflammatory-breast-cancer` | Inflammatory breast cancer | female | adult-only |
| `CON:invasive-ductal-carcinoma` | Invasive Ductal Carcinoma (NOS) | female | adult-only |
| `CON:invasive-lobular-carcinoma` | Invasive Lobular Carcinoma | female | adult-only |
| `CON:lobular-carcinoma-in-situ` | Lobular Carcinoma in situ (LCIS) | female | adult-only |
| `CON:medullary-carcinoma` | Medullary Carcinoma | female | adult-only |
| `CON:molar-pregnancy` | Molar pregnancy | female | adult-only |
| `CON:mucinous-carcinoma` | Mucinous (Colloid) Carcinoma | female | adult-only |
| `CON:mucinous-tumors` | Mucinous Tumors (Ovarian) | female | adult-only |
| `CON:ovarian-cancer` | Ovarian cancer | female | adult-only |
| `CON:ovarian-surface-epithelial-tumors` | Ovarian Surface Epithelial Tumors (General) | female | adult-only |
| `CON:serous-tumors` | Serous Tumors (Ovarian) | female | adult-only |
| `CON:squamous-cell-carcinoma` | Squamous Cell Carcinoma (of Vulva) | female | adult-only |
| `CON:triple-negative-breast-carcinoma` | Triple-Negative Breast Carcinoma (TNBC) | female | adult-only |
| `CON:tubular-carcinoma` | Tubular Carcinoma | female | adult-only |
| `CON:vaginal-cancer` | Vaginal cancer | female | adult-only |

### Reproductive Endocrinology & Infertility (`repro-endo`) — obstetrics-gynaecology

Existing usable: **10** (re-tag 10, needs block 0). New entries to reach 30: **20**; to reach 40: **30**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:deep-infiltrating-endometriosis` | Deep infiltrating endometriosis | female | adult-only |
| `CON:endometriosis` | Endometriosis | female | adult-only |
| `CON:endometriosis-and-adenomyosis` | Endometriosis and Adenomyosis | female | adult-only |
| `CON:female-infertility` | Female infertility | female | adult-only |
| `CON:male-infertility` | Male infertility | male | adult-only |
| `CON:polycystic-ovary-syndrome` | Polycystic ovary syndrome | female | adult-only |
| `CON:premature-ovarian-insufficiency` | Premature ovarian insufficiency | female | adult-only |
| `CON:primary-amenorrhoea` | Primary amenorrhoea | female | shared |
| `CON:recurrent-miscarriage` | Recurrent miscarriage | female | adult-only |
| `CON:secondary-amenorrhoea` | Secondary amenorrhoea | female | adult-only |

### Urogynaecology (`urogynae`) — obstetrics-gynaecology

Existing usable: **7** (re-tag 7, needs block 0). New entries to reach 30: **23**; to reach 40: **33**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:obstetric-fistula` | Obstetric fistula | female | adult-only |
| `CON:pelvic-organ-prolapse` | Pelvic organ prolapse | female | adult-only |
| `CON:rectovaginal-fistula` | Rectovaginal fistula | female | adult-only |
| `CON:stress-urinary-incontinence` | Stress urinary incontinence | female | adult-only |
| `CON:ureterovaginal-fistula` | Ureterovaginal fistula | female | adult-only |
| `CON:uterine-prolapse` | Uterine prolapse | female | adult-only |
| `CON:vesicovaginal-fistula` | Vesicovaginal fistula | female | adult-only |

### Fetal Medicine (`fetal`) — obstetrics-gynaecology

Existing usable: **7** (re-tag 7, needs block 0). New entries to reach 30: **23**; to reach 40: **33**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:fetal-growth-restriction` | Fetal growth restriction | female | adult-only |
| `CON:hydrops-fetalis` | Hydrops fetalis | haem | paed-only |
| `CON:intrauterine-fetal-death` | Intrauterine fetal death | female | adult-only |
| `CON:oligohydramnios` | Oligohydramnios | female | adult-only |
| `CON:polyhydramnios` | Polyhydramnios | female | adult-only |
| `CON:potter-sequence` | Potter Sequence (Oligohydramnios Sequence) | renal | adult-only |
| `CON:twin-to-twin-transfusion-syndrome` | Twin-to-twin transfusion syndrome | female | adult-only |

### Family Planning & Menopause (`family-planning`) — obstetrics-gynaecology

Existing usable: **1** (re-tag 1, needs block 0). New entries to reach 30: **29**; to reach 40: **39**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:menopause` | Menopause | female | adult-only |

### General Surgery (`general-surgery`) — surgery

Existing usable: **58** (re-tag 52, needs block 6). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:abscess-furuncle-carbuncle` | Abscess / Furuncle / Carbuncle | skin | adult-only |
| `CON:acalculous-cholecystitis` | Acalculous cholecystitis | gi | adult-only |
| `CON:acute-appendicitis` | Acute Appendicitis | gi | adult-only |
| `CON:acute-cholecystitis` | Acute Cholecystitis | gi | adult-only |
| `CON:amoebic-liver-abscess` | Amoebic liver abscess | gi | shared |
| `CON:anal-fissure` | Anal fissure | gi | shared |
| `CON:anal-fistula` | Anal fistula | gi | adult-only |
| `CON:appendiceal-mucocele` | Appendiceal Mucocele | gi | adult-only |
| `CON:appendiceal-neoplasms` | Appendiceal Neoplasms | gi | adult-only |
| `CON:appendicitis` | Appendicitis | gi | paed-only |
| `CON:bartholin-abscess` | Bartholin abscess | female | adult-only |
| `CON:bezold-abscess` | Bezold abscess | ent | shared |
| `CON:bowel-obstruction` | Bowel Obstruction | gi | adult-only |
| `CON:brain-abscess` | Brain Abscess | nervous | paed-only |
| `CON:brain-herniation` | Brain herniation | emergency | shared |
| `CON:breast-abscess` | Breast abscess | female | adult-only |
| `CON:brodie-abscess` | Brodie abscess | msk | shared |
| `CON:congenital-diaphragmatic-hernia` | Congenital diaphragmatic hernia | paed-general | shared |
| `CON:dental-abscess` | Dental abscess | infectious | shared |
| `CON:diverticular-disease` | Diverticular Disease | gi | adult-only |
| `CON:diverticulitis` | Diverticulitis | gi | adult-only |
| `CON:emphysematous-cholecystitis` | Emphysematous cholecystitis | gi | adult-only |
| `CON:endemic-goitre` | Endemic goitre | nutrition | shared |
| `CON:femoral-hernia` | Femoral hernia | gi | adult-only |
| `CON:haemorrhoids` | Haemorrhoids | gi | adult-only |
| `CON:hiatus-hernia` | Hiatus hernia | gi | adult-only |
| `CON:incisional-hernia` | Incisional hernia | gi | adult-only |
| `CON:inguinal-hernia` | Inguinal hernia | gi | shared |
| `CON:intervertebral-disc-herniation` | Intervertebral Disc Herniation | msk | adult-only |
| `CON:klebsiella-liver-abscess` | Klebsiella liver abscess | gi | adult-only |
| `CON:lactational-breast-abscess` | Lactational breast abscess | female | adult-only |
| `CON:leukocyte-adhesion-deficiency` | Leukocyte Adhesion Deficiency (LAD) | immune | shared |
| `CON:lung-abscess` | Lung Abscess | resp | adult-only |
| `CON:meckel-s-diverticulum` | Meckel's Diverticulum | gi | paed-only |
| `CON:perianal-abscess` | Perianal abscess | gi | shared |
| `CON:perianal-crohn-disease` | Perianal Crohn disease | gi | shared |
| `CON:periapical-abscess` | Periapical abscess | dental | shared |
| `CON:peritonitis` | Peritonitis | gi | shared |
| `CON:peritonsillar-abscess` | Peritonsillar abscess | ent | shared |
| `CON:pilonidal-disease` | Pilonidal disease | skin | adult-only |
| `CON:psoas-abscess` | Psoas abscess | msk | shared |
| `CON:pyogenic-liver-abscess` | Pyogenic liver abscess | gi | adult-only |
| `CON:renal-abscess` | Renal abscess | renal | shared |
| `CON:retropharyngeal-abscess` | Retropharyngeal abscess | ent | shared |
| `CON:septal-abscess` | Septal abscess | ent | shared |
| `CON:spinal-epidural-abscess` | Spinal epidural abscess | nervous | adult-only |
| `CON:strangulated-hernia` | Strangulated hernia | gi | shared |
| `CON:thyroid-nodules` | Thyroid Nodules | endocrine | paed-only |
| `CON:tuberculous-peritonitis` | Tuberculous peritonitis | gi | shared |
| `CON:tubo-ovarian-abscess` | Tubo-ovarian abscess | female | adult-only |
| `CON:umbilical-hernia` | Umbilical hernia | gi | shared |
| `CON:zenker-diverticulum` | Zenker diverticulum | gi | adult-only |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:labial-adhesions` | Labial adhesions | paed-general | paed-only |
| `CON:overwhelming-post-splenectomy-infection` | Overwhelming post-splenectomy infection | immune | shared |
| `CON:perinephric-abscess` | Perinephric abscess | renal | shared |
| `CON:peritoneal-dialysis-peritonitis` | Peritoneal dialysis peritonitis | renal | adult-only |
| `CON:prostatic-abscess` | Prostatic abscess | male | adult-only |
| `CON:spontaneous-bacterial-peritonitis` | Spontaneous Bacterial Peritonitis (SBP) | gi | adult-only |

### Neurosurgery (`neurosurgery`) — surgery

Existing usable: **22** (re-tag 22, needs block 0). New entries to reach 30: **8**; to reach 40: **18**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acute-hydrocephalus` | Acute hydrocephalus | emergency | shared |
| `CON:arnold-chiari-malformation` | Arnold-Chiari Malformation (Type I, Type II) | nervous | adult-only |
| `CON:arteriovenous-malformation` | Arteriovenous Malformation (AVM) | nervous | shared |
| `CON:budd-chiari-syndrome` | Budd-Chiari Syndrome | gi | adult-only |
| `CON:chiari-malformations` | Chiari Malformations | nervous | paed-only |
| `CON:chronic-subdural-haematoma` | Chronic subdural haematoma | nervous | adult-only |
| `CON:craniosynostosis` | Craniosynostosis | paed-general | paed-only |
| `CON:gliomas` | Gliomas | nervous | paed-only |
| `CON:hydrocephalus` | Hydrocephalus | nervous | paed-only |
| `CON:malignant-spinal-cord-compression` | Malignant spinal cord compression | haem | adult-only |
| `CON:meningioma` | Meningioma | nervous | adult-only |
| `CON:nonfunctioning-pituitary-adenoma` | Nonfunctioning pituitary adenoma | endocrine | adult-only |
| `CON:normal-pressure-hydrocephalus` | Normal pressure hydrocephalus | nervous | adult-only |
| `CON:paraganglioma` | Paraganglioma | endocrine | adult-only |
| `CON:pulmonary-arteriovenous-malformation` | Pulmonary arteriovenous malformation | resp | shared |
| `CON:spina-bifida` | Spina Bifida (Occulta, Meningocele, Myelomeningocele) | nervous | shared |
| `CON:spinal-cord-injury` | Spinal cord injury | emergency | shared |
| `CON:subdural-empyema` | Subdural empyema | nervous | shared |
| `CON:subdural-hematoma` | Subdural Hematoma | nervous | adult-only |
| `CON:syringomyelia` | Syringomyelia | nervous | adult-only |
| `CON:trigeminal-neuralgia` | Trigeminal neuralgia | nervous | adult-only |
| `CON:unruptured-cerebral-aneurysm` | Unruptured cerebral aneurysm | nervous | adult-only |

### Cardiothoracic Surgery (`cardiothoracic`) — surgery

Existing usable: **40** (re-tag 38, needs block 2). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:abdominal-aortic-aneurysm` | Abdominal Aortic Aneurysm (AAA) | cardio | adult-only |
| `CON:anomalous-coronary-artery-origin` | Anomalous coronary artery origin | cardio | shared |
| `CON:aortic-dissection` | Aortic Dissection | cardio | adult-only |
| `CON:aortic-regurgitation` | Aortic Regurgitation | cardio | adult-only |
| `CON:aortic-stenosis` | Aortic Stenosis | cardio | shared |
| `CON:atrial-septal-defect` | Atrial Septal Defect (ASD) | cardio | shared |
| `CON:atrioventricular-septal-defect` | Atrioventricular Septal Defect (AVSD) | cardio | paed-only |
| `CON:coarctation-of-the-aorta` | Coarctation of the Aorta | cardio | shared |
| `CON:coronary-artery-aneurysm` | Coronary artery aneurysm | cardio | shared |
| `CON:coronary-artery-dissection-in-pregnancy` | Coronary artery dissection in pregnancy | cardio | adult-only |
| `CON:coronary-artery-fistula` | Coronary artery fistula | cardio | shared |
| `CON:ebstein-anomaly` | Ebstein anomaly | cardio | shared |
| `CON:empyema` | Empyema | resp | adult-only |
| `CON:empyema-thoracis` | Empyema thoracis | resp | shared |
| `CON:inflammatory-abdominal-aortic-aneurysm` | Inflammatory abdominal aortic aneurysm | rheum | adult-only |
| `CON:mitral-regurgitation` | Mitral Regurgitation | cardio | adult-only |
| `CON:mitral-stenosis` | Mitral Stenosis | cardio | adult-only |
| `CON:mitral-stenosis-in-pregnancy` | Mitral stenosis in pregnancy | cardio | adult-only |
| `CON:mycotic-aortic-aneurysm` | Mycotic aortic aneurysm | cardio | shared |
| `CON:open-pneumothorax` | Open pneumothorax | emergency | shared |
| `CON:patent-ductus-arteriosus` | Patent Ductus Arteriosus (PDA) | cardio | shared |
| `CON:pleural-effusion-empyema` | Pleural Effusion/Empyema | resp | paed-only |
| `CON:pneumothorax` | Pneumothorax | resp | shared |
| `CON:pulmonary-atresia` | Pulmonary atresia | cardio | shared |
| `CON:rheumatic-aortic-regurgitation` | Rheumatic aortic regurgitation | cardio | shared |
| `CON:rheumatic-aortic-stenosis` | Rheumatic aortic stenosis | cardio | shared |
| `CON:rheumatic-mitral-regurgitation` | Rheumatic mitral regurgitation | cardio | shared |
| `CON:rheumatic-mitral-stenosis` | Rheumatic mitral stenosis | cardio | shared |
| `CON:ruptured-abdominal-aortic-aneurysm` | Ruptured abdominal aortic aneurysm | emergency | adult-only |
| `CON:subdural-empyema` | Subdural empyema | nervous | shared |
| `CON:tetralogy-of-fallot` | Tetralogy of Fallot | cardio | shared |
| `CON:thoracic-aortic-aneurysm` | Thoracic Aortic Aneurysm | cardio | adult-only |
| `CON:total-anomalous-pulmonary-venous-return` | Total Anomalous Pulmonary Venous Return (TAPVR) | cardio | paed-only |
| `CON:transposition-of-the-great-arteries` | Transposition of the Great Arteries (TGA) | cardio | shared |
| `CON:truncus-arteriosus` | Truncus Arteriosus | cardio | shared |
| `CON:tuberculous-empyema` | Tuberculous empyema | resp | shared |
| `CON:ventricular-septal-defect` | Ventricular Septal Defect (VSD) | cardio | shared |
| `CON:ventricular-septal-rupture` | Ventricular septal rupture | cardio | adult-only |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:spontaneous-coronary-artery-dissection` | Spontaneous coronary artery dissection | cardio | adult-only |
| `CON:tension-pneumothorax` | Tension pneumothorax | resp | shared |

### Vascular Surgery (`vascular`) — surgery

Existing usable: **20** (re-tag 17, needs block 3). New entries to reach 30: **10**; to reach 40: **20**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:abdominal-aortic-aneurysm` | Abdominal Aortic Aneurysm (AAA) | cardio | adult-only |
| `CON:acute-mesenteric-ischaemia` | Acute mesenteric ischaemia | gi | adult-only |
| `CON:aneurysmal-bone-cyst` | Aneurysmal Bone Cyst | msk | adult-only |
| `CON:aortic-dissection` | Aortic Dissection | cardio | adult-only |
| `CON:buerger-disease` | Buerger disease | cardio | adult-only |
| `CON:chronic-mesenteric-ischaemia` | Chronic mesenteric ischaemia | gi | adult-only |
| `CON:coronary-artery-aneurysm` | Coronary artery aneurysm | cardio | shared |
| `CON:deep-vein-thrombosis` | Deep vein thrombosis | cardio | adult-only |
| `CON:inflammatory-abdominal-aortic-aneurysm` | Inflammatory abdominal aortic aneurysm | rheum | adult-only |
| `CON:mycotic-aortic-aneurysm` | Mycotic aortic aneurysm | cardio | shared |
| `CON:renal-artery-stenosis` | Renal Artery Stenosis | renal | adult-only |
| `CON:ruptured-abdominal-aortic-aneurysm` | Ruptured abdominal aortic aneurysm | emergency | adult-only |
| `CON:sinus-of-valsalva-aneurysm` | Sinus of Valsalva aneurysm | cardio | shared |
| `CON:subarachnoid-hemorrhage` | Subarachnoid Hemorrhage (Saccular Aneurysm / Berry Aneurysm) | nervous | adult-only |
| `CON:thoracic-aortic-aneurysm` | Thoracic Aortic Aneurysm | cardio | adult-only |
| `CON:unruptured-cerebral-aneurysm` | Unruptured cerebral aneurysm | nervous | adult-only |
| `CON:varicose-veins` | Varicose Veins | cardio | adult-only |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:peripheral-arterial-disease` | Peripheral arterial disease | cardio | adult-only |
| `CON:thromboangiitis-obliterans` | Thromboangiitis Obliterans (Buerger Disease) | cardio | adult-only |
| `CON:thrombophlebitis-deep-vein-thrombosis` | Thrombophlebitis & Deep Vein Thrombosis (DVT) | cardio | adult-only |

### Plastic & Reconstructive Surgery (`plastic`) — surgery

Existing usable: **9** (re-tag 9, needs block 0). New entries to reach 30: **21**; to reach 40: **31**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acne-keloidalis-nuchae` | Acne keloidalis nuchae | skin | adult-only |
| `CON:cleft-lip-and-palate` | Cleft lip and palate | paed-general | shared |
| `CON:diabetic-foot-infection` | Diabetic foot infection | infectious | adult-only |
| `CON:diabetic-foot-osteomyelitis` | Diabetic foot osteomyelitis | msk | adult-only |
| `CON:diabetic-foot-ulcer` | Diabetic foot ulcer | endocrine | adult-only |
| `CON:dupuytren-contracture` | Dupuytren Contracture | msk | adult-only |
| `CON:gynaecomastia` | Gynaecomastia | male | shared |
| `CON:keloid` | Keloid | skin | adult-only |
| `CON:major-burns` | Major burns | emergency | shared |

### Anaesthesia & Critical Care (`anaesthesia`) — surgery

Existing usable: **19** (re-tag 2, needs block 17). New entries to reach 30: **11**; to reach 40: **21**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:post-intubation-tracheal-stenosis` | Post-intubation tracheal stenosis | ent | shared |
| `CON:sepsis-associated-acute-kidney-injury` | Sepsis-associated acute kidney injury | renal | shared |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acute-respiratory-distress-syndrome` | Acute Respiratory Distress Syndrome (ARDS) | resp | adult-only |
| `CON:acute-respiratory-failure` | Acute respiratory failure | resp | shared |
| `CON:airway-obstruction` | Airway obstruction | emergency | shared |
| `CON:anaphylaxis` | Anaphylaxis | immune | shared |
| `CON:biphasic-anaphylaxis` | Biphasic anaphylaxis | emergency | shared |
| `CON:cardiogenic-shock` | Cardiogenic shock | cardio | shared |
| `CON:foreign-body-airway-obstruction` | Foreign body airway obstruction | emergency | shared |
| `CON:hypercapnic-respiratory-failure` | Hypercapnic respiratory failure | resp | shared |
| `CON:local-anaesthetic-systemic-toxicity` | Local anaesthetic systemic toxicity | emergency | shared |
| `CON:malignant-hyperthermia` | Malignant hyperthermia | emergency | shared |
| `CON:neonatal-sepsis` | Neonatal sepsis | infectious | shared |
| `CON:neutropenic-sepsis` | Neutropenic sepsis | emergency | shared |
| `CON:puerperal-sepsis` | Puerperal sepsis | female | adult-only |
| `CON:respiratory-distress-syndrome-of-the-newborn` | Respiratory Distress Syndrome of the Newborn (RDS) | resp | shared |
| `CON:sepsis` | Sepsis | infectious | shared |
| `CON:sepsis-induced-cardiomyopathy` | Sepsis-induced cardiomyopathy | cardio | adult-only |
| `CON:septic-shock` | Septic shock | infectious | shared |

### Breast Surgery (`breast`) — surgery

Existing usable: **9** (re-tag 9, needs block 0). New entries to reach 30: **21**; to reach 40: **31**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:breast-abscess` | Breast abscess | female | adult-only |
| `CON:breast-cancer` | Breast cancer | female | adult-only |
| `CON:breast-engorgement` | Breast engorgement | female | adult-only |
| `CON:er-pr-positive-breast-cancer` | ER/PR Positive Breast Cancer | female | adult-only |
| `CON:fat-necrosis` | Fat Necrosis (Breast) | female | adult-only |
| `CON:her2-neu-positive-breast-cancer` | HER2/neu Positive Breast Cancer | female | adult-only |
| `CON:inflammatory-breast-cancer` | Inflammatory breast cancer | female | adult-only |
| `CON:lactational-breast-abscess` | Lactational breast abscess | female | adult-only |
| `CON:triple-negative-breast-carcinoma` | Triple-Negative Breast Carcinoma (TNBC) | female | adult-only |

### Colorectal Surgery (`colorectal`) — surgery

Existing usable: **16** (re-tag 16, needs block 0). New entries to reach 30: **14**; to reach 40: **24**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:adenomatous-colorectal-polyp` | Adenomatous colorectal polyp | gi | adult-only |
| `CON:anal-fissure` | Anal fissure | gi | shared |
| `CON:anal-fistula` | Anal fistula | gi | adult-only |
| `CON:anorectal-malformations` | Anorectal Malformations (Imperforate Anus) | gi | paed-only |
| `CON:colorectal-carcinoma` | Colorectal Carcinoma | gi | adult-only |
| `CON:crohn-disease` | Crohn Disease | gi | shared |
| `CON:diverticular-disease` | Diverticular Disease | gi | adult-only |
| `CON:diverticulitis` | Diverticulitis | gi | adult-only |
| `CON:familial-adenomatous-polyposis` | Familial Adenomatous Polyposis (FAP) | gi | adult-only |
| `CON:haemorrhoids` | Haemorrhoids | gi | adult-only |
| `CON:meckel-s-diverticulum` | Meckel's Diverticulum | gi | paed-only |
| `CON:perianal-abscess` | Perianal abscess | gi | shared |
| `CON:perianal-crohn-disease` | Perianal Crohn disease | gi | shared |
| `CON:rectal-prolapse` | Rectal prolapse | gi | shared |
| `CON:ulcerative-colitis` | Ulcerative Colitis | gi | shared |
| `CON:zenker-diverticulum` | Zenker diverticulum | gi | adult-only |

### Upper GI / HPB Surgery (`upper-gi-hpb`) — surgery

Existing usable: **30** (re-tag 26, needs block 4). New entries to reach 30: **0**; to reach 40: **10**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acalculous-cholecystitis` | Acalculous cholecystitis | gi | adult-only |
| `CON:achalasia` | Achalasia | gi | adult-only |
| `CON:acute-cholecystitis` | Acute Cholecystitis | gi | adult-only |
| `CON:amoebic-liver-abscess` | Amoebic liver abscess | gi | shared |
| `CON:ampullary-carcinoma` | Ampullary carcinoma | gi | adult-only |
| `CON:autoimmune-pancreatitis` | Autoimmune pancreatitis | gi | adult-only |
| `CON:biliary-atresia` | Biliary Atresia | gi | paed-only |
| `CON:biliary-colic` | Biliary colic | gi | adult-only |
| `CON:cholangiocarcinoma` | Cholangiocarcinoma | gi | adult-only |
| `CON:cholelithiasis` | Cholelithiasis (Gallstones) | gi | adult-only |
| `CON:chronic-pancreatitis` | Chronic Pancreatitis | gi | adult-only |
| `CON:cirrhosis` | Cirrhosis | gi | adult-only |
| `CON:emphysematous-cholecystitis` | Emphysematous cholecystitis | gi | adult-only |
| `CON:gallstone-ileus` | Gallstone ileus | gi | adult-only |
| `CON:hepatocellular-carcinoma` | Hepatocellular Carcinoma (HCC) | gi | adult-only |
| `CON:hereditary-diffuse-gastric-cancer` | Hereditary diffuse gastric cancer | gi | adult-only |
| `CON:hereditary-pancreatitis` | Hereditary pancreatitis | gi | shared |
| `CON:hydatid-cyst-of-the-liver` | Hydatid cyst of the liver | gi | shared |
| `CON:klebsiella-liver-abscess` | Klebsiella liver abscess | gi | adult-only |
| `CON:non-cirrhotic-portal-hypertension` | Non-cirrhotic portal hypertension | gi | shared |
| `CON:portal-hypertension` | Portal Hypertension | gi | paed-only |
| `CON:primary-biliary-cholangitis` | Primary Biliary Cholangitis (PBC) | gi | adult-only |
| `CON:pyogenic-liver-abscess` | Pyogenic liver abscess | gi | adult-only |
| `CON:schistosomal-portal-hypertension` | Schistosomal portal hypertension | gi | shared |
| `CON:sinistral-portal-hypertension` | Sinistral portal hypertension | gi | adult-only |
| `CON:tropical-calcific-pancreatitis` | Tropical calcific pancreatitis | gi | shared |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acute-pancreatitis` | Acute Pancreatitis | gi | shared |
| `CON:biliary-ascariasis` | Biliary ascariasis | gi | shared |
| `CON:duodenal-ulcer` | Duodenal ulcer | gi | adult-only |
| `CON:gastric-ulcer` | Gastric ulcer | gi | adult-only |

### Paediatric Surgery (`paed-surgery`) — surgery

Existing usable: **29** (re-tag 27, needs block 2). New entries to reach 30: **1**; to reach 40: **11**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:anorectal-malformations` | Anorectal Malformations (Imperforate Anus) | gi | paed-only |
| `CON:appendicitis` | Appendicitis | gi | paed-only |
| `CON:biliary-atresia` | Biliary Atresia | gi | paed-only |
| `CON:brain-herniation` | Brain herniation | emergency | shared |
| `CON:branchial-cleft-cyst` | Branchial cleft cyst | ent | shared |
| `CON:bronchial-atresia` | Bronchial atresia | resp | shared |
| `CON:choanal-atresia` | Choanal atresia | ent | paed-only |
| `CON:choledochal-cyst` | Choledochal Cyst | gi | paed-only |
| `CON:cleft-lip-and-palate` | Cleft lip and palate | paed-general | shared |
| `CON:congenital-diaphragmatic-hernia` | Congenital diaphragmatic hernia | paed-general | shared |
| `CON:duodenal-atresia` | Duodenal Atresia | gi | paed-only |
| `CON:esophageal-atresia` | Esophageal Atresia (EA) | gi | paed-only |
| `CON:gastroschisis` | Gastroschisis | paed-general | shared |
| `CON:hirschsprung-disease` | Hirschsprung Disease | gi | shared |
| `CON:hypospadias` | Hypospadias | male | shared |
| `CON:inguinal-hernia` | Inguinal hernia | gi | shared |
| `CON:intestinal-atresia` | Intestinal Atresia | gi | paed-only |
| `CON:intestinal-malrotation-with-volvulus` | Intestinal Malrotation with Volvulus | gi | paed-only |
| `CON:intussusception` | Intussusception | gi | shared |
| `CON:meconium-ileus` | Meconium Ileus | gi | paed-only |
| `CON:omphalocele` | Omphalocele | paed-general | shared |
| `CON:pulmonary-atresia` | Pulmonary atresia | cardio | shared |
| `CON:pyloric-stenosis` | Pyloric Stenosis | gi | paed-only |
| `CON:strangulated-hernia` | Strangulated hernia | gi | shared |
| `CON:tricuspid-atresia` | Tricuspid Atresia | cardio | shared |
| `CON:umbilical-hernia` | Umbilical hernia | gi | shared |
| `CON:volvulus` | Volvulus | gi | shared |

Needs one new specialty-scoped block:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:clubfoot` | Clubfoot | msk | shared |
| `CON:hirschsprung-associated-enterocolitis` | Hirschsprung-associated enterocolitis | gi | paed-only |

### Paediatric Nephrology (named branch) (`paed-nephrology`) — paediatrics

Existing usable: **61** (re-tag 61, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:aminoglycoside-nephrotoxicity` | Aminoglycoside nephrotoxicity | renal | shared |
| `CON:amphotericin-b-nephrotoxicity` | Amphotericin B nephrotoxicity | renal | shared |
| `CON:apol1-associated-kidney-disease` | APOL1-associated kidney disease | renal | shared |
| `CON:asymptomatic-bacteriuria` | Asymptomatic bacteriuria | renal | shared |
| `CON:bartter-syndrome` | Bartter syndrome | renal | shared |
| `CON:bladder-exstrophy` | Bladder exstrophy | renal | paed-only |
| `CON:c3-glomerulopathy` | C3 glomerulopathy | renal | shared |
| `CON:cisplatin-nephrotoxicity` | Cisplatin nephrotoxicity | renal | shared |
| `CON:complement-mediated-haemolytic-uraemic-syndrome` | Complement-mediated haemolytic uraemic syndrome | renal | shared |
| `CON:cystinosis` | Cystinosis | renal | paed-only |
| `CON:cystinuria` | Cystinuria | renal | shared |
| `CON:cystitis` | Cystitis | renal | shared |
| `CON:dengue-associated-acute-kidney-injury` | Dengue-associated acute kidney injury | renal | shared |
| `CON:dense-deposit-disease` | Dense deposit disease | renal | shared |
| `CON:dent-disease` | Dent disease | renal | paed-only |
| `CON:duplex-collecting-system` | Duplex collecting system | renal | shared |
| `CON:ectopic-kidney` | Ectopic kidney | renal | shared |
| `CON:fabry-disease` | Fabry disease | renal | shared |
| `CON:gitelman-syndrome` | Gitelman syndrome | renal | shared |
| `CON:glomerulonephritis` | Glomerulonephritis | renal | shared |
| `CON:haemorrhagic-cystitis` | Haemorrhagic cystitis | renal | shared |
| `CON:horseshoe-kidney` | Horseshoe kidney | renal | shared |
| `CON:hyperphosphataemia` | Hyperphosphataemia | renal | shared |
| `CON:ifosfamide-nephrotoxicity` | Ifosfamide nephrotoxicity | renal | shared |
| `CON:infection-related-glomerulonephritis` | Infection-related glomerulonephritis | renal | shared |
| `CON:leptospiral-acute-kidney-injury` | Leptospiral acute kidney injury | renal | shared |
| `CON:liddle-syndrome` | Liddle syndrome | renal | shared |
| `CON:lupus-nephritis` | Lupus nephritis | renal | shared |
| `CON:malarial-acute-kidney-injury` | Malarial acute kidney injury | renal | shared |
| `CON:methotrexate-crystal-nephropathy` | Methotrexate crystal nephropathy | renal | shared |
| `CON:multicystic-dysplastic-kidney` | Multicystic dysplastic kidney | renal | paed-only |
| `CON:nephritic-syndrome` | Nephritic syndrome | renal | shared |
| `CON:nephronophthisis` | Nephronophthisis | renal | paed-only |
| `CON:nephrotic-syndrome` | Nephrotic syndrome | renal | shared |
| `CON:neurogenic-bladder` | Neurogenic bladder | renal | shared |
| `CON:obstructive-uropathy` | Obstructive uropathy | renal | shared |
| `CON:oxalate-nephropathy` | Oxalate nephropathy | renal | shared |
| `CON:page-kidney` | Page kidney | renal | shared |
| `CON:pelviureteric-junction-obstruction` | Pelviureteric junction obstruction | renal | shared |
| `CON:perinephric-abscess` | Perinephric abscess | renal | shared |
| `CON:post-renal-acute-kidney-injury` | Post-renal acute kidney injury | renal | shared |
| `CON:posterior-urethral-valves` | Posterior urethral valves | renal | shared |
| `CON:quartan-malarial-nephropathy` | Quartan malarial nephropathy | renal | paed-only |
| `CON:recurrent-urinary-tract-infection` | Recurrent urinary tract infection | renal | shared |
| `CON:renal-abscess` | Renal abscess | renal | shared |
| `CON:renal-fanconi-syndrome` | Renal Fanconi syndrome | renal | shared |
| `CON:renal-tubular-acidosis` | Renal tubular acidosis | renal | shared |
| `CON:renal-vein-thrombosis` | Renal vein thrombosis | renal | shared |
| `CON:rhabdomyolysis-associated-acute-kidney-injury` | Rhabdomyolysis-associated acute kidney injury | renal | shared |
| `CON:schistosomal-glomerulopathy` | Schistosomal glomerulopathy | renal | shared |
| `CON:sepsis-associated-acute-kidney-injury` | Sepsis-associated acute kidney injury | renal | shared |
| `CON:shiga-toxin-haemolytic-uraemic-syndrome` | Shiga toxin haemolytic uraemic syndrome | renal | paed-only |
| `CON:shunt-nephritis` | Shunt nephritis | renal | shared |
| `CON:snakebite-associated-acute-kidney-injury` | Snakebite-associated acute kidney injury | renal | shared |
| `CON:tenofovir-nephrotoxicity` | Tenofovir nephrotoxicity | renal | shared |
| `CON:tubulointerstitial-nephritis-and-uveitis-syndrome` | Tubulointerstitial nephritis and uveitis syndrome | renal | shared |
| `CON:urate-nephropathy` | Urate nephropathy | renal | shared |
| `CON:ureterocele` | Ureterocele | renal | paed-only |
| `CON:urinary-tuberculosis` | Urinary tuberculosis | renal | shared |
| `CON:vancomycin-nephrotoxicity` | Vancomycin nephrotoxicity | renal | shared |
| `CON:wunderlich-syndrome` | Wunderlich syndrome | renal | shared |

### Neonatology (`neonatology`) — paediatrics

Existing usable: **29** (re-tag 29, needs block 0). New entries to reach 30: **1**; to reach 40: **11**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:anaemia-of-prematurity` | Anaemia of prematurity | haem | paed-only |
| `CON:apnea-of-infancy-apnea-of-prematurity` | Apnea of Infancy / Apnea of Prematurity | resp | paed-only |
| `CON:birth-asphyxia` | Birth asphyxia | paed-general | shared |
| `CON:erythema-toxicum-neonatorum` | Erythema toxicum neonatorum | paed-general | paed-only |
| `CON:hemolytic-disease-of-the-fetus-and-newborn` | Hemolytic Disease of the Fetus and Newborn (HDFN) | haem | paed-only |
| `CON:intraventricular-haemorrhage-of-prematurity` | Intraventricular haemorrhage of prematurity | paed-general | paed-only |
| `CON:neonatal-abstinence-syndrome` | Neonatal abstinence syndrome | paed-general | paed-only |
| `CON:neonatal-alloimmune-thrombocytopenia` | Neonatal Alloimmune Thrombocytopenia (NAIT) | haem | paed-only |
| `CON:neonatal-cholestasis` | Neonatal Cholestasis | gi | paed-only |
| `CON:neonatal-diabetes` | Neonatal Diabetes | endocrine | paed-only |
| `CON:neonatal-hyperbilirubinaemia` | Neonatal hyperbilirubinaemia | paed-general | paed-only |
| `CON:neonatal-hypoglycaemia` | Neonatal hypoglycaemia | paed-general | paed-only |
| `CON:neonatal-jaundice` | Neonatal jaundice | paed-general | shared |
| `CON:neonatal-lupus` | Neonatal lupus | rheum | paed-only |
| `CON:neonatal-meningitis` | Neonatal meningitis | paed-general | paed-only |
| `CON:neonatal-onset-multisystem-inflammatory-disease` | Neonatal-Onset Multisystem Inflammatory Disease (NOMID / CINCA) | rheum | paed-only |
| `CON:neonatal-pneumonia` | Neonatal pneumonia | paed-general | paed-only |
| `CON:neonatal-seizures` | Neonatal Seizures | nervous | paed-only |
| `CON:neonatal-sepsis` | Neonatal sepsis | infectious | shared |
| `CON:neonatal-tetanus` | Neonatal tetanus | infectious | shared |
| `CON:ophthalmia-neonatorum` | Ophthalmia neonatorum | eye | shared |
| `CON:persistent-pulmonary-hypertension-of-the-newborn` | Persistent pulmonary hypertension of the newborn | resp | shared |
| `CON:polycythemia` | Polycythemia (Neonatal and others) | haem | paed-only |
| `CON:respiratory-distress-syndrome-of-the-newborn` | Respiratory Distress Syndrome of the Newborn (RDS) | resp | shared |
| `CON:retinopathy-of-prematurity` | Retinopathy of prematurity | paed-general | paed-only |
| `CON:tetanus-neonatorum` | Tetanus neonatorum | nervous | paed-only |
| `CON:transient-neonatal-hypoglycemia` | Transient Neonatal Hypoglycemia | endocrine | paed-only |
| `CON:transient-tachypnea-of-the-newborn` | Transient Tachypnea of the Newborn | resp | paed-only |
| `CON:vitamin-k-deficiency-bleeding-of-the-newborn` | Vitamin K Deficiency Bleeding (VKDB) of the Newborn | haem | paed-only |

### Paediatric Oncology (`paed-oncology`) — paediatrics

Existing usable: **17** (re-tag 17, needs block 0). New entries to reach 30: **13**; to reach 40: **23**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acute-lymphoblastic-leukemia` | Acute Lymphoblastic Leukemia (ALL) | haem | paed-only |
| `CON:acute-myeloid-leukemia` | Acute Myeloid Leukemia (AML) | haem | paed-only |
| `CON:anaplastic-large-cell-lymphoma` | Anaplastic large cell lymphoma | haem | shared |
| `CON:burkitt-lymphoma` | Burkitt lymphoma | haem | shared |
| `CON:chronic-myelogenous-leukemia` | Chronic Myelogenous Leukemia (CML) | haem | paed-only |
| `CON:gliomas` | Gliomas | nervous | paed-only |
| `CON:hepatoblastoma` | Hepatoblastoma | gi | paed-only |
| `CON:hodgkin-lymphoma` | Hodgkin Lymphoma | haem | paed-only |
| `CON:juvenile-myelomonocytic-leukemia` | Juvenile Myelomonocytic Leukemia (JMML) | haem | paed-only |
| `CON:leukemia` | Leukemia | haem | paed-only |
| `CON:lymphoma` | Lymphoma | male | shared |
| `CON:medulloblastoma` | Medulloblastoma | nervous | paed-only |
| `CON:myelodysplastic-syndromes` | Myelodysplastic Syndromes (MDS) | haem | shared |
| `CON:non-hodgkin-lymphoma` | Non-Hodgkin Lymphoma (NHL) | haem | paed-only |
| `CON:retinoblastoma` | Retinoblastoma | eye | paed-only |
| `CON:thyroid-carcinoma` | Thyroid Carcinoma | endocrine | paed-only |
| `CON:tumour-lysis-syndrome` | Tumour lysis syndrome | haem | shared |

### Paediatric Neurology (`paed-neurology`) — paediatrics

Existing usable: **114** (re-tag 114, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:absence-epilepsy` | Absence Epilepsy (Childhood) | nervous | paed-only |
| `CON:acute-disseminated-encephalomyelitis` | Acute Disseminated Encephalomyelitis (ADEM) | nervous | paed-only |
| `CON:acute-flaccid-myelitis` | Acute flaccid myelitis | nervous | paed-only |
| `CON:acute-flaccid-paralysis` | Acute flaccid paralysis | nervous | shared |
| `CON:acute-hydrocephalus` | Acute hydrocephalus | emergency | shared |
| `CON:adrenoleukodystrophy` | Adrenoleukodystrophy | nervous | paed-only |
| `CON:agenesis-of-the-corpus-callosum` | Agenesis of the Corpus Callosum | nervous | paed-only |
| `CON:anencephaly` | Anencephaly | nervous | shared |
| `CON:anti-nmda-receptor-encephalitis` | Anti-NMDA receptor encephalitis | nervous | shared |
| `CON:arteriovenous-malformation` | Arteriovenous Malformation (AVM) | nervous | shared |
| `CON:attention-deficit-hyperactivity-disorder` | Attention-Deficit/Hyperactivity Disorder (ADHD) | nervous | paed-only |
| `CON:autism-spectrum-disorder` | Autism Spectrum Disorder (ASD) | nervous | paed-only |
| `CON:autoimmune-encephalitis` | Autoimmune Encephalitis (NMDA Receptor) | nervous | paed-only |
| `CON:bacterial-meningitis` | Bacterial Meningitis | nervous | paed-only |
| `CON:becker-muscular-dystrophy` | Becker Muscular Dystrophy | nervous | shared |
| `CON:bell-palsy` | Bell palsy | nervous | shared |
| `CON:brain-abscess` | Brain Abscess | nervous | paed-only |
| `CON:carotid-cavernous-fistula` | Carotid-cavernous fistula | nervous | shared |
| `CON:cavernous-sinus-thrombosis` | Cavernous sinus thrombosis | nervous | shared |
| `CON:cerebral-cavernous-malformation` | Cerebral cavernous malformation | nervous | shared |
| `CON:cerebral-hydatid-disease` | Cerebral hydatid disease | nervous | shared |
| `CON:cerebral-palsy` | Cerebral Palsy | nervous | shared |
| `CON:cerebral-schistosomiasis` | Cerebral schistosomiasis | nervous | shared |
| `CON:cerebral-tuberculoma` | Cerebral tuberculoma | nervous | shared |
| `CON:cerebral-venous-thrombosis` | Cerebral venous thrombosis | nervous | shared |
| `CON:charcot-marie-tooth-disease` | Charcot-Marie-Tooth disease | nervous | shared |
| `CON:chiari-malformations` | Chiari Malformations | nervous | paed-only |
| `CON:chronic-daily-headache` | Chronic Daily Headache | nervous | paed-only |
| `CON:chronic-inflammatory-demyelinating-polyneuropathy` | Chronic inflammatory demyelinating polyneuropathy | nervous | shared |
| `CON:chronic-tic-disorders` | Chronic Tic Disorders | nervous | paed-only |
| `CON:complex-febrile-seizures` | Complex Febrile Seizures | nervous | paed-only |
| `CON:congenital-myopathies` | Congenital Myopathies | nervous | paed-only |
| `CON:craniopharyngioma` | Craniopharyngioma | nervous | paed-only |
| `CON:cryptococcal-meningitis` | Cryptococcal meningitis | infectious | shared |
| `CON:diphtheritic-neuropathy` | Diphtheritic neuropathy | nervous | shared |
| `CON:dopa-responsive-dystonia` | Dopa-responsive dystonia | nervous | paed-only |
| `CON:dravet-syndrome` | Dravet syndrome | nervous | paed-only |
| `CON:duchenne-muscular-dystrophy` | Duchenne Muscular Dystrophy | nervous | shared |
| `CON:dystonia` | Dystonia | nervous | shared |
| `CON:encephalocele` | Encephalocele | nervous | paed-only |
| `CON:eosinophilic-meningitis` | Eosinophilic meningitis | nervous | shared |
| `CON:ependymoma` | Ependymoma | nervous | paed-only |
| `CON:ethambutol-optic-neuropathy` | Ethambutol optic neuropathy | nervous | shared |
| `CON:facioscapulohumeral-muscular-dystrophy` | Facioscapulohumeral muscular dystrophy | nervous | shared |
| `CON:febrile-infection-related-epilepsy-syndrome` | Febrile infection-related epilepsy syndrome | nervous | paed-only |
| `CON:focal-epilepsy` | Focal epilepsy | nervous | shared |
| `CON:fourth-cranial-nerve-palsy` | Fourth cranial nerve palsy | nervous | shared |
| `CON:friedreich-ataxia` | Friedreich ataxia | nervous | paed-only |
| `CON:fungal-meningitis` | Fungal meningitis | nervous | shared |
| `CON:gambian-sleeping-sickness` | Gambian sleeping sickness | nervous | shared |
| `CON:generalised-tonic-clonic-epilepsy` | Generalised tonic-clonic epilepsy | nervous | shared |
| `CON:gliomas` | Gliomas | nervous | paed-only |
| `CON:granulomatous-amoebic-encephalitis` | Granulomatous amoebic encephalitis | infectious | shared |
| `CON:head-trauma` | Head Trauma | nervous | paed-only |
| `CON:herpes-simplex-encephalitis` | Herpes simplex encephalitis | nervous | shared |
| `CON:hydrocephalus` | Hydrocephalus | nervous | paed-only |
| `CON:infant-botulism` | Infant botulism | nervous | paed-only |
| `CON:infantile-spasms` | Infantile Spasms (West Syndrome) | nervous | paed-only |
| `CON:intellectual-disability` | Intellectual Disability (Global Developmental Delay) | nervous | paed-only |
| `CON:intracranial-hypertension` | Intracranial Hypertension (Pseudotumor Cerebri) | nervous | paed-only |
| `CON:japanese-encephalitis` | Japanese encephalitis | infectious | shared |
| `CON:juvenile-myasthenia-gravis` | Juvenile Myasthenia Gravis | nervous | paed-only |
| `CON:juvenile-myoclonic-epilepsy` | Juvenile myoclonic epilepsy | nervous | shared |
| `CON:learning-disabilities` | Learning Disabilities | nervous | paed-only |
| `CON:lennox-gastaut-syndrome` | Lennox-Gastaut Syndrome | nervous | paed-only |
| `CON:leukodystrophies` | Leukodystrophies | nervous | paed-only |
| `CON:limb-girdle-muscular-dystrophy` | Limb-girdle muscular dystrophy | nervous | shared |
| `CON:macrocephaly-and-microcephaly` | Macrocephaly and Microcephaly | nervous | paed-only |
| `CON:medulloblastoma` | Medulloblastoma | nervous | paed-only |
| `CON:meningococcal-meningitis` | Meningococcal meningitis | nervous | shared |
| `CON:metachromatic-leukodystrophy` | Metachromatic leukodystrophy | nervous | paed-only |
| `CON:metronidazole-induced-encephalopathy` | Metronidazole-induced encephalopathy | nervous | shared |
| `CON:migraine` | Migraine | nervous | shared |
| `CON:mitochondrial-disorders` | Mitochondrial Disorders | nervous | paed-only |
| `CON:mog-antibody-associated-disease` | MOG antibody-associated disease | nervous | shared |
| `CON:moyamoya-disease` | Moyamoya Disease | nervous | paed-only |
| `CON:myelin-oligodendrocyte-glycoprotein-antibody-associated-disease` | Myelin oligodendrocyte glycoprotein antibody-associated disease | nervous | shared |
| `CON:narcolepsy` | Narcolepsy | nervous | shared |
| `CON:neonatal-meningitis` | Neonatal meningitis | paed-general | paed-only |
| `CON:neonatal-seizures` | Neonatal Seizures | nervous | paed-only |
| `CON:neurocutaneous-disorders` | Neurocutaneous Disorders | nervous | paed-only |
| `CON:neurocysticercosis` | Neurocysticercosis | nervous | shared |
| `CON:neuronal-ceroid-lipofuscinoses` | Neuronal Ceroid Lipofuscinoses (Batten Disease) | nervous | paed-only |
| `CON:nipah-virus-encephalitis` | Nipah virus encephalitis | nervous | shared |
| `CON:periodic-paralysis` | Periodic paralysis | nervous | shared |
| `CON:pilocytic-astrocytoma` | Pilocytic astrocytoma | nervous | paed-only |
| `CON:pneumococcal-meningitis` | Pneumococcal meningitis | nervous | shared |
| `CON:post-malaria-neurological-syndrome` | Post-malaria neurological syndrome | nervous | shared |
| `CON:primary-amoebic-meningoencephalitis` | Primary amoebic meningoencephalitis | infectious | shared |
| `CON:rett-syndrome` | Rett Syndrome | nervous | paed-only |
| `CON:rhodesian-sleeping-sickness` | Rhodesian sleeping sickness | nervous | shared |
| `CON:secondary-headaches` | Secondary Headaches | nervous | paed-only |
| `CON:self-limited-epilepsy-with-centrotemporal-spikes` | Self-limited epilepsy with centrotemporal spikes | nervous | paed-only |
| `CON:simple-febrile-seizures` | Simple Febrile Seizures | nervous | paed-only |
| `CON:sixth-cranial-nerve-palsy` | Sixth cranial nerve palsy | nervous | shared |
| `CON:spina-bifida` | Spina Bifida (Occulta, Meningocele, Myelomeningocele) | nervous | shared |
| `CON:spinal-muscular-atrophy` | Spinal Muscular Atrophy (SMA) | nervous | paed-only |
| `CON:spinal-schistosomiasis` | Spinal schistosomiasis | nervous | shared |
| `CON:spinal-tuberculoma` | Spinal tuberculoma | nervous | shared |
| `CON:status-epilepticus` | Status Epilepticus | nervous | shared |
| `CON:subacute-sclerosing-panencephalitis` | Subacute sclerosing panencephalitis | nervous | paed-only |
| `CON:subdural-empyema` | Subdural empyema | nervous | shared |
| `CON:sydenham-chorea` | Sydenham chorea | nervous | paed-only |
| `CON:temporal-lobe-epilepsy` | Temporal lobe epilepsy | nervous | shared |
| `CON:tension-type-headache` | Tension-Type Headache | nervous | paed-only |
| `CON:tetanus-neonatorum` | Tetanus neonatorum | nervous | paed-only |
| `CON:tick-borne-encephalitis` | Tick-borne encephalitis | infectious | shared |
| `CON:tourette-syndrome` | Tourette Syndrome | nervous | paed-only |
| `CON:transverse-myelitis` | Transverse myelitis | nervous | shared |
| `CON:tuberculous-arachnoiditis` | Tuberculous arachnoiditis | nervous | shared |
| `CON:tuberculous-meningitis` | Tuberculous meningitis | nervous | shared |
| `CON:tuberous-sclerosis` | Tuberous Sclerosis | nervous | shared |
| `CON:vein-of-galen-malformation` | Vein of Galen malformation | nervous | paed-only |
| `CON:viral-meningitis` | Viral Meningitis | infectious | paed-only |

### Developmental Medicine (`developmental`) — paediatrics

Existing usable: **6** (re-tag 6, needs block 0). New entries to reach 30: **24**; to reach 40: **34**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:attention-deficit-hyperactivity-disorder` | Attention-Deficit/Hyperactivity Disorder (ADHD) | nervous | paed-only |
| `CON:autism-spectrum-disorder` | Autism Spectrum Disorder (ASD) | nervous | paed-only |
| `CON:cerebral-palsy` | Cerebral Palsy | nervous | shared |
| `CON:intellectual-disability` | Intellectual Disability (Global Developmental Delay) | nervous | paed-only |
| `CON:learning-disabilities` | Learning Disabilities | nervous | paed-only |
| `CON:trisomy-21` | Trisomy 21 (Down Syndrome) | general | shared |

### Adolescent Medicine (`adolescent`) — paediatrics

Existing usable: **9** (re-tag 9, needs block 0). New entries to reach 30: **21**; to reach 40: **31**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acne-keloidalis-nuchae` | Acne keloidalis nuchae | skin | adult-only |
| `CON:acne-vulgaris` | Acne vulgaris | skin | shared |
| `CON:anorexia-nervosa` | Anorexia nervosa | psychiatry | shared |
| `CON:binge-eating-disorder` | Binge-eating disorder | psychiatry | shared |
| `CON:bulimia-nervosa` | Bulimia nervosa | psychiatry | shared |
| `CON:central-precocious-puberty` | Central Precocious Puberty | endocrine | paed-only |
| `CON:constitutional-delay-of-growth-and-puberty` | Constitutional delay of growth and puberty | endocrine | paed-only |
| `CON:delayed-puberty` | Delayed Puberty | endocrine | paed-only |
| `CON:peripheral-precocious-puberty` | Peripheral precocious puberty | endocrine | paed-only |

### Paediatric Emergency & Critical Care (`paed-emergency`) — paediatrics

Existing usable: **165** (re-tag 165, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:abdominal-compartment-syndrome` | Abdominal compartment syndrome | emergency | shared |
| `CON:abdominal-trauma` | Abdominal trauma | emergency | shared |
| `CON:acute-abdomen` | Acute abdomen | emergency | shared |
| `CON:acute-dystonic-reaction` | Acute dystonic reaction | emergency | shared |
| `CON:acute-hydrocephalus` | Acute hydrocephalus | emergency | shared |
| `CON:acute-mountain-sickness` | Acute mountain sickness | emergency | shared |
| `CON:acute-radiation-syndrome` | Acute radiation syndrome | emergency | shared |
| `CON:air-embolism` | Air embolism | emergency | shared |
| `CON:airway-obstruction` | Airway obstruction | emergency | shared |
| `CON:alcohol-intoxication` | Alcohol intoxication | emergency | shared |
| `CON:aluminium-phosphide-poisoning` | Aluminium phosphide poisoning | emergency | shared |
| `CON:anaphylaxis` | Anaphylaxis | immune | shared |
| `CON:anticholinergic-toxidrome` | Anticholinergic toxidrome | emergency | shared |
| `CON:arsenic-poisoning` | Arsenic poisoning | emergency | shared |
| `CON:asystole` | Asystole | emergency | shared |
| `CON:baclofen-overdose` | Baclofen overdose | emergency | shared |
| `CON:basal-skull-fracture` | Basal skull fracture | emergency | shared |
| `CON:benzodiazepine-overdose` | Benzodiazepine overdose | emergency | shared |
| `CON:biphasic-anaphylaxis` | Biphasic anaphylaxis | emergency | shared |
| `CON:blackwater-fever` | Blackwater fever | emergency | shared |
| `CON:bladder-rupture` | Bladder rupture | emergency | shared |
| `CON:blast-injury` | Blast injury | emergency | shared |
| `CON:blast-lung-injury` | Blast lung injury | emergency | shared |
| `CON:brain-herniation` | Brain herniation | emergency | shared |
| `CON:bull-gore-injury` | Bull gore injury | emergency | shared |
| `CON:burn-injury` | Burn injury | emergency | shared |
| `CON:button-battery-ingestion` | Button battery ingestion | emergency | paed-only |
| `CON:calotropis-poisoning` | Calotropis poisoning | emergency | shared |
| `CON:camel-bite-injury` | Camel bite injury | emergency | shared |
| `CON:camphor-poisoning` | Camphor poisoning | emergency | paed-only |
| `CON:carbamate-poisoning` | Carbamate poisoning | emergency | shared |
| `CON:carbamazepine-poisoning` | Carbamazepine poisoning | emergency | shared |
| `CON:carbon-monoxide-poisoning` | Carbon monoxide poisoning | emergency | shared |
| `CON:cardiac-arrest` | Cardiac arrest | emergency | shared |
| `CON:cardiac-tamponade` | Cardiac tamponade | emergency | shared |
| `CON:cardiogenic-shock` | Cardiogenic shock | cardio | shared |
| `CON:castor-bean-poisoning` | Castor bean poisoning | emergency | shared |
| `CON:caustic-ingestion-injury` | Caustic ingestion injury | emergency | shared |
| `CON:cement-burn` | Cement burn | emergency | shared |
| `CON:cervical-spine-fracture` | Cervical spine fracture | emergency | shared |
| `CON:chest-trauma` | Chest trauma | emergency | shared |
| `CON:chlorine-gas-inhalation-injury` | Chlorine gas inhalation injury | emergency | shared |
| `CON:chloroquine-poisoning` | Chloroquine poisoning | emergency | shared |
| `CON:cholinergic-toxidrome` | Cholinergic toxidrome | emergency | shared |
| `CON:ciguatera-poisoning` | Ciguatera poisoning | emergency | shared |
| `CON:coma` | Coma | emergency | shared |
| `CON:complex-febrile-seizures` | Complex Febrile Seizures | nervous | paed-only |
| `CON:concussion` | Concussion | emergency | shared |
| `CON:corrosive-ingestion` | Corrosive ingestion | emergency | shared |
| `CON:crocodile-bite-injury` | Crocodile bite injury | emergency | shared |
| `CON:croup` | Croup (Laryngotracheobronchitis) | resp | paed-only |
| `CON:crush-syndrome` | Crush syndrome | emergency | shared |
| `CON:cyanide-poisoning` | Cyanide poisoning | emergency | shared |
| `CON:datura-poisoning` | Datura poisoning | emergency | shared |
| `CON:decompression-sickness` | Decompression sickness | emergency | shared |
| `CON:depressed-skull-fracture` | Depressed skull fracture | emergency | shared |
| `CON:diabetic-ketoacidosis` | Diabetic ketoacidosis (DKA) | endocrine | shared |
| `CON:diphtheritic-croup` | Diphtheritic croup | paed-general | paed-only |
| `CON:distributive-shock` | Distributive shock | emergency | shared |
| `CON:drowning` | Drowning | emergency | shared |
| `CON:electric-shock-injury` | Electric shock injury | emergency | shared |
| `CON:electrical-injury` | Electrical injury | emergency | shared |
| `CON:electrocution-injury` | Electrocution injury | emergency | shared |
| `CON:ethylene-glycol-poisoning` | Ethylene glycol poisoning | emergency | shared |
| `CON:fat-embolism-syndrome` | Fat embolism syndrome | emergency | shared |
| `CON:flail-chest` | Flail chest | emergency | shared |
| `CON:food-poisoning` | Food poisoning | infectious | shared |
| `CON:foreign-body-airway-obstruction` | Foreign body airway obstruction | emergency | shared |
| `CON:frostbite` | Frostbite | emergency | shared |
| `CON:globe-rupture` | Globe rupture | emergency | shared |
| `CON:gunshot-wound` | Gunshot wound | emergency | shared |
| `CON:haemothorax` | Haemothorax | emergency | shared |
| `CON:hanging-injury` | Hanging injury | emergency | shared |
| `CON:heat-cramps` | Heat cramps | emergency | shared |
| `CON:heat-exhaustion` | Heat exhaustion | emergency | shared |
| `CON:heat-stroke` | Heat stroke | emergency | shared |
| `CON:herbal-medicine-poisoning` | Herbal medicine poisoning | emergency | shared |
| `CON:hippopotamus-bite-injury` | Hippopotamus bite injury | emergency | shared |
| `CON:hydrofluoric-acid-burn` | Hydrofluoric acid burn | emergency | shared |
| `CON:hydrogen-sulfide-poisoning` | Hydrogen sulfide poisoning | emergency | shared |
| `CON:hymenoptera-sting-reaction` | Hymenoptera sting reaction | emergency | shared |
| `CON:hypoglycaemic-coma` | Hypoglycaemic coma | emergency | shared |
| `CON:hypothermia` | Hypothermia | emergency | shared |
| `CON:hypovolaemic-shock` | Hypovolaemic shock | emergency | shared |
| `CON:intussusception` | Intussusception | gi | shared |
| `CON:iron-poisoning` | Iron poisoning | emergency | shared |
| `CON:isoniazid-poisoning` | Isoniazid poisoning | emergency | shared |
| `CON:jellyfish-sting` | Jellyfish sting | emergency | shared |
| `CON:kerosene-aspiration` | Kerosene aspiration | emergency | paed-only |
| `CON:kerosene-ingestion` | Kerosene ingestion | emergency | paed-only |
| `CON:landmine-injury` | Landmine injury | emergency | shared |
| `CON:lead-poisoning` | Lead poisoning | emergency | shared |
| `CON:lightning-injury` | Lightning injury | emergency | shared |
| `CON:lithium-toxicity` | Lithium toxicity | emergency | shared |
| `CON:local-anaesthetic-systemic-toxicity` | Local anaesthetic systemic toxicity | emergency | shared |
| `CON:major-burns` | Major burns | emergency | shared |
| `CON:malignant-hyperthermia` | Malignant hyperthermia | emergency | shared |
| `CON:massive-haemoptysis` | Massive haemoptysis | emergency | shared |
| `CON:mercury-poisoning` | Mercury poisoning | emergency | shared |
| `CON:methanol-poisoning` | Methanol poisoning | emergency | shared |
| `CON:mushroom-poisoning` | Mushroom poisoning | emergency | shared |
| `CON:myocardial-contusion` | Myocardial contusion | emergency | shared |
| `CON:naphthalene-poisoning` | Naphthalene poisoning | emergency | shared |
| `CON:near-drowning` | Near drowning | emergency | shared |
| `CON:neonatal-sepsis` | Neonatal sepsis | infectious | shared |
| `CON:neurogenic-shock` | Neurogenic shock | emergency | shared |
| `CON:neutropenic-sepsis` | Neutropenic sepsis | emergency | shared |
| `CON:non-freezing-cold-injury` | Non-freezing cold injury | emergency | shared |
| `CON:obstructive-shock` | Obstructive shock | emergency | shared |
| `CON:oleander-poisoning` | Oleander poisoning | emergency | shared |
| `CON:open-pneumothorax` | Open pneumothorax | emergency | shared |
| `CON:opioid-overdose` | Opioid overdose | emergency | shared |
| `CON:opioid-toxidrome` | Opioid toxidrome | emergency | shared |
| `CON:organophosphate-poisoning` | Organophosphate poisoning | emergency | shared |
| `CON:paracetamol-poisoning` | Paracetamol poisoning | emergency | shared |
| `CON:paraphenylenediamine-poisoning` | Paraphenylenediamine poisoning | emergency | shared |
| `CON:paraquat-poisoning` | Paraquat poisoning | emergency | shared |
| `CON:pelvic-fracture` | Pelvic fracture | emergency | shared |
| `CON:penetrating-abdominal-injury` | Penetrating abdominal injury | emergency | shared |
| `CON:petrol-poisoning` | Petrol poisoning | emergency | shared |
| `CON:phenytoin-toxicity` | Phenytoin toxicity | emergency | shared |
| `CON:polytrauma` | Polytrauma | emergency | shared |
| `CON:pulmonary-contusion` | Pulmonary contusion | emergency | shared |
| `CON:pulseless-electrical-activity` | Pulseless electrical activity | emergency | shared |
| `CON:quinine-poisoning` | Quinine poisoning | emergency | shared |
| `CON:radiation-injury` | Radiation injury | emergency | shared |
| `CON:retrobulbar-haemorrhage` | Retrobulbar haemorrhage | emergency | shared |
| `CON:rib-fracture` | Rib fracture | emergency | shared |
| `CON:salicylate-poisoning` | Salicylate poisoning | emergency | shared |
| `CON:scombroid-poisoning` | Scombroid poisoning | emergency | shared |
| `CON:scorpion-sting-envenoming` | Scorpion sting envenoming | emergency | shared |
| `CON:sepsis` | Sepsis | infectious | shared |
| `CON:sepsis-associated-acute-kidney-injury` | Sepsis-associated acute kidney injury | renal | shared |
| `CON:septic-shock` | Septic shock | infectious | shared |
| `CON:serotonin-syndrome` | Serotonin syndrome | emergency | shared |
| `CON:simple-febrile-seizures` | Simple Febrile Seizures | nervous | paed-only |
| `CON:smoke-inhalation-injury` | Smoke inhalation injury | emergency | shared |
| `CON:snake-envenomation` | Snake envenomation | emergency | shared |
| `CON:snakebite-envenoming` | Snakebite envenoming | emergency | shared |
| `CON:spider-bite-envenomation` | Spider bite envenomation | emergency | shared |
| `CON:spinal-cord-injury` | Spinal cord injury | emergency | shared |
| `CON:spinal-shock` | Spinal shock | emergency | shared |
| `CON:splenic-rupture` | Splenic rupture | emergency | shared |
| `CON:stab-wound` | Stab wound | emergency | shared |
| `CON:status-epilepticus` | Status Epilepticus | nervous | shared |
| `CON:sulfonylurea-poisoning` | Sulfonylurea poisoning | emergency | shared |
| `CON:superwarfarin-rodenticide-poisoning` | Superwarfarin rodenticide poisoning | emergency | shared |
| `CON:sympathomimetic-toxidrome` | Sympathomimetic toxidrome | emergency | shared |
| `CON:tetrodotoxin-poisoning` | Tetrodotoxin poisoning | emergency | shared |
| `CON:theophylline-poisoning` | Theophylline poisoning | emergency | shared |
| `CON:thevetia-poisoning` | Thevetia poisoning | emergency | shared |
| `CON:tick-paralysis` | Tick paralysis | emergency | paed-only |
| `CON:toxic-shock-syndrome` | Toxic shock syndrome | infectious | shared |
| `CON:tracheobronchial-injury` | Tracheobronchial injury | emergency | shared |
| `CON:tramadol-overdose` | Tramadol overdose | emergency | shared |
| `CON:tramadol-poisoning` | Tramadol poisoning | emergency | shared |
| `CON:traumatic-amputation` | Traumatic amputation | emergency | shared |
| `CON:traumatic-brain-injury` | Traumatic brain injury | emergency | shared |
| `CON:traumatic-cardiac-arrest` | Traumatic cardiac arrest | emergency | shared |
| `CON:traumatic-diaphragmatic-rupture` | Traumatic diaphragmatic rupture | emergency | shared |
| `CON:urethral-injury` | Urethral injury | emergency | shared |
| `CON:valproate-poisoning` | Valproate poisoning | emergency | shared |
| `CON:ventriculoperitoneal-shunt-infection` | Ventriculoperitoneal shunt infection | emergency | shared |
| `CON:ventriculoperitoneal-shunt-malfunction` | Ventriculoperitoneal shunt malfunction | emergency | shared |
| `CON:volkmann-ischaemic-contracture` | Volkmann ischaemic contracture | emergency | shared |

### Oncology / Haem-oncology (`oncology`) — internal-medicine

Existing usable: **157** (re-tag 157, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acral-lentiginous-melanoma` | Acral Lentiginous Melanoma | skin | adult-only |
| `CON:actinic-keratosis` | Actinic Keratosis (Premalignant) | skin | adult-only |
| `CON:acute-lymphoblastic-leukemia` | Acute Lymphoblastic Leukemia (ALL) | haem | paed-only |
| `CON:acute-myeloid-leukemia` | Acute Myeloid Leukemia (AML) | haem | paed-only |
| `CON:adenocarcinoma-in-situ-and-invasive-adenocarcinoma` | Adenocarcinoma in situ (AIS) and Invasive Adenocarcinoma (of Cervix) | female | adult-only |
| `CON:adenocarcinoma-of-the-prostate` | Adenocarcinoma of the Prostate | male | adult-only |
| `CON:adrenocortical-carcinoma` | Adrenocortical Carcinoma | endocrine | adult-only |
| `CON:amelanotic-melanoma` | Amelanotic Melanoma | skin | adult-only |
| `CON:ameloblastoma` | Ameloblastoma | dental | adult-only |
| `CON:ampullary-carcinoma` | Ampullary carcinoma | gi | adult-only |
| `CON:anaplastic-large-cell-lymphoma` | Anaplastic large cell lymphoma | haem | shared |
| `CON:anaplastic-thyroid-carcinoma` | Anaplastic Thyroid Carcinoma | endocrine | adult-only |
| `CON:angiosarcoma` | Angiosarcoma | msk | adult-only |
| `CON:appendiceal-neoplasms` | Appendiceal Neoplasms | gi | adult-only |
| `CON:basal-cell-carcinoma` | Basal Cell Carcinoma (BCC) | skin | adult-only |
| `CON:benign-vs-malignant-neoplasms` | Benign vs. Malignant Neoplasms | general | adult-only |
| `CON:bladder-cancer` | Bladder cancer | renal | adult-only |
| `CON:breast-cancer` | Breast cancer | female | adult-only |
| `CON:bronchial-carcinoid-tumour` | Bronchial carcinoid tumour | resp | adult-only |
| `CON:burkitt-lymphoma` | Burkitt lymphoma | haem | shared |
| `CON:cancer-associated-thrombosis` | Cancer-associated thrombosis | haem | adult-only |
| `CON:cancer-cachexia` | Cancer cachexia | general | adult-only |
| `CON:cancer-epidemiology` | Cancer Epidemiology | general | adult-only |
| `CON:carcinoid-tumor` | Carcinoid Tumor (Stomach) | gi | adult-only |
| `CON:cervical-adenocarcinoma` | Cervical adenocarcinoma | female | adult-only |
| `CON:cervical-cancer` | Cervical cancer | female | adult-only |
| `CON:cholangiocarcinoma` | Cholangiocarcinoma | gi | adult-only |
| `CON:chondroblastoma` | Chondroblastoma | msk | adult-only |
| `CON:chondrosarcoma` | Chondrosarcoma | msk | adult-only |
| `CON:choriocarcinoma` | Choriocarcinoma | female | adult-only |
| `CON:chromophobe-renal-cell-carcinoma` | Chromophobe Renal Cell Carcinoma | renal | adult-only |
| `CON:chronic-lymphocytic-leukaemia` | Chronic lymphocytic leukaemia | haem | adult-only |
| `CON:chronic-myelogenous-leukemia` | Chronic Myelogenous Leukemia (CML) | haem | paed-only |
| `CON:chronic-myelomonocytic-leukaemia` | Chronic myelomonocytic leukaemia | haem | adult-only |
| `CON:clear-cell-carcinoma` | Clear Cell Carcinoma (Ovarian) | female | adult-only |
| `CON:clear-cell-renal-cell-carcinoma` | Clear Cell Renal Cell Carcinoma (ccRCC) | renal | adult-only |
| `CON:colorectal-carcinoma` | Colorectal Carcinoma | gi | adult-only |
| `CON:cylindroma` | Cylindroma ('Turban Tumor') | skin | adult-only |
| `CON:dermatofibrosarcoma-protuberans` | Dermatofibrosarcoma Protuberans (DFSP) | skin | adult-only |
| `CON:diffuse-large-b-cell-lymphoma` | Diffuse large B-cell lymphoma | haem | adult-only |
| `CON:dna-repair-genes-in-cancer` | DNA Repair Genes in Cancer | general | adult-only |
| `CON:ductal-carcinoma-in-situ` | Ductal Carcinoma in situ (DCIS) | female | adult-only |
| `CON:embryonal-carcinoma` | Embryonal Carcinoma | male | adult-only |
| `CON:endometrial-carcinoma` | Endometrial Carcinoma | female | adult-only |
| `CON:endometrioid-tumors` | Endometrioid Tumors (Ovarian) | female | adult-only |
| `CON:er-pr-positive-breast-cancer` | ER/PR Positive Breast Cancer | female | adult-only |
| `CON:esophageal-adenocarcinoma` | Esophageal Adenocarcinoma | gi | adult-only |
| `CON:esophageal-squamous-cell-carcinoma` | Esophageal Squamous Cell Carcinoma | gi | adult-only |
| `CON:ewing-sarcoma-pnet` | Ewing Sarcoma / PNET | msk | adult-only |
| `CON:fibromatoses` | Fibromatoses (Desmoid Tumor) | msk | adult-only |
| `CON:follicular-lymphoma` | Follicular lymphoma | haem | adult-only |
| `CON:follicular-thyroid-carcinoma` | Follicular Thyroid Carcinoma | endocrine | adult-only |
| `CON:gallbladder-carcinoma` | Gallbladder carcinoma | gi | adult-only |
| `CON:gastric-adenocarcinoma` | Gastric Adenocarcinoma | gi | adult-only |
| `CON:gastric-lymphoma` | Gastric Lymphoma (MALToma) | gi | adult-only |
| `CON:gastrointestinal-stromal-tumor` | Gastrointestinal Stromal Tumor (GIST) | gi | adult-only |
| `CON:genes-regulating-apoptosis-in-cancer` | Genes Regulating Apoptosis in Cancer | general | adult-only |
| `CON:gestational-trophoblastic-neoplasia` | Gestational trophoblastic neoplasia | female | adult-only |
| `CON:giant-cell-tumor-of-bone` | Giant Cell Tumor of Bone | msk | adult-only |
| `CON:glioblastoma` | Glioblastoma | nervous | adult-only |
| `CON:gliomas` | Gliomas | nervous | paed-only |
| `CON:granulosa-cell-tumor` | Granulosa Cell Tumor | female | adult-only |
| `CON:hairy-cell-leukaemia` | Hairy cell leukaemia | haem | adult-only |
| `CON:hepatoblastoma` | Hepatoblastoma | gi | paed-only |
| `CON:hepatocellular-carcinoma` | Hepatocellular Carcinoma (HCC) | gi | adult-only |
| `CON:her2-neu-positive-breast-cancer` | HER2/neu Positive Breast Cancer | female | adult-only |
| `CON:hereditary-diffuse-gastric-cancer` | Hereditary diffuse gastric cancer | gi | adult-only |
| `CON:hodgkin-lymphoma` | Hodgkin Lymphoma | haem | paed-only |
| `CON:inflammatory-breast-cancer` | Inflammatory breast cancer | female | adult-only |
| `CON:intraductal-papillary-mucinous-neoplasm` | Intraductal papillary mucinous neoplasm | gi | adult-only |
| `CON:invasive-ductal-carcinoma` | Invasive Ductal Carcinoma (NOS) | female | adult-only |
| `CON:invasive-lobular-carcinoma` | Invasive Lobular Carcinoma | female | adult-only |
| `CON:juvenile-myelomonocytic-leukemia` | Juvenile Myelomonocytic Leukemia (JMML) | haem | paed-only |
| `CON:kaposi-sarcoma` | Kaposi Sarcoma | msk | adult-only |
| `CON:large-cell-carcinoma` | Large Cell Carcinoma (Lung) | resp | adult-only |
| `CON:large-granular-lymphocytic-leukaemia` | Large granular lymphocytic leukaemia | haem | adult-only |
| `CON:laryngeal-carcinoma` | Laryngeal Carcinoma | resp | adult-only |
| `CON:leiomyosarcoma` | Leiomyosarcoma | female | adult-only |
| `CON:lentigo-maligna-melanoma` | Lentigo Maligna Melanoma | skin | adult-only |
| `CON:leukemia` | Leukemia | haem | paed-only |
| `CON:leydig-cell-tumor` | Leydig Cell Tumor | male | adult-only |
| `CON:liposarcoma` | Liposarcoma | msk | adult-only |
| `CON:lobular-carcinoma-in-situ` | Lobular Carcinoma in situ (LCIS) | female | adult-only |
| `CON:lung-adenocarcinoma` | Lung Adenocarcinoma | resp | adult-only |
| `CON:lung-carcinoid-tumour` | Lung carcinoid tumour | resp | adult-only |
| `CON:lymphoma` | Lymphoma | male | shared |
| `CON:malignant-giant-cell-tumor` | Malignant Giant Cell Tumor | msk | adult-only |
| `CON:malignant-mesothelioma` | Malignant mesothelioma | resp | adult-only |
| `CON:malignant-pleural-effusion` | Malignant pleural effusion | resp | adult-only |
| `CON:malignant-spinal-cord-compression` | Malignant spinal cord compression | haem | adult-only |
| `CON:mantle-cell-lymphoma` | Mantle cell lymphoma | haem | adult-only |
| `CON:marginal-zone-lymphoma` | Marginal zone lymphoma | haem | adult-only |
| `CON:medullary-carcinoma` | Medullary Carcinoma | female | adult-only |
| `CON:medullary-thyroid-carcinoma` | Medullary Thyroid Carcinoma | endocrine | adult-only |
| `CON:medulloblastoma` | Medulloblastoma | nervous | paed-only |
| `CON:merkel-cell-carcinoma` | Merkel Cell Carcinoma (MCC) | skin | adult-only |
| `CON:mesothelioma` | Mesothelioma | resp | adult-only |
| `CON:metastatic-carcinoma` | Metastatic Carcinoma (to Lung) | resp | adult-only |
| `CON:metastatic-tumors-to-the-heart` | Metastatic Tumors to the Heart | cardio | adult-only |
| `CON:mixed-germ-cell-tumor` | Mixed Germ Cell Tumor | male | adult-only |
| `CON:mucinous-carcinoma` | Mucinous (Colloid) Carcinoma | female | adult-only |
| `CON:mucinous-tumors` | Mucinous Tumors (Ovarian) | female | adult-only |
| `CON:multiple-myeloma` | Multiple Myeloma (Cast Nephropathy) | renal | adult-only |
| `CON:myelodysplastic-syndromes` | Myelodysplastic Syndromes (MDS) | haem | shared |
| `CON:myeloma-kidney` | Myeloma kidney | renal | adult-only |
| `CON:nasopharyngeal-carcinoma` | Nasopharyngeal carcinoma | ent | adult-only |
| `CON:neuroblastoma` | Neuroblastoma | endocrine | adult-only |
| `CON:nodular-melanoma` | Nodular Melanoma | skin | adult-only |
| `CON:non-hodgkin-lymphoma` | Non-Hodgkin Lymphoma (NHL) | haem | paed-only |
| `CON:oral-squamous-cell-carcinoma` | Oral squamous cell carcinoma | dental | adult-only |
| `CON:orbital-pseudotumour` | Orbital pseudotumour | rheum | adult-only |
| `CON:oropharyngeal-carcinoma` | Oropharyngeal carcinoma | ent | adult-only |
| `CON:osteoblastoma` | Osteoblastoma | msk | adult-only |
| `CON:osteosarcoma` | Osteosarcoma | msk | adult-only |
| `CON:ovarian-cancer` | Ovarian cancer | female | adult-only |
| `CON:ovarian-surface-epithelial-tumors` | Ovarian Surface Epithelial Tumors (General) | female | adult-only |
| `CON:pancreatic-ductal-adenocarcinoma` | Pancreatic Ductal Adenocarcinoma | gi | adult-only |
| `CON:papillary-renal-cell-carcinoma` | Papillary Renal Cell Carcinoma | renal | adult-only |
| `CON:papillary-thyroid-carcinoma` | Papillary Thyroid Carcinoma | endocrine | adult-only |
| `CON:paraganglioma` | Paraganglioma | endocrine | adult-only |
| `CON:parathyroid-carcinoma` | Parathyroid Carcinoma | endocrine | adult-only |
| `CON:penile-cancer` | Penile cancer | male | adult-only |
| `CON:penile-carcinoma` | Penile carcinoma | male | adult-only |
| `CON:plasma-cell-leukaemia` | Plasma cell leukaemia | haem | adult-only |
| `CON:prostate-cancer` | Prostate cancer | male | adult-only |
| `CON:retinoblastoma` | Retinoblastoma | eye | paed-only |
| `CON:rhabdomyosarcoma` | Rhabdomyosarcoma | msk | adult-only |
| `CON:sebaceous-carcinoma` | Sebaceous Carcinoma | skin | adult-only |
| `CON:serous-tumors` | Serous Tumors (Ovarian) | female | adult-only |
| `CON:sertoli-cell-tumor` | Sertoli Cell Tumor | male | adult-only |
| `CON:sertoli-leydig-cell-tumor` | Sertoli-Leydig Cell Tumor | female | adult-only |
| `CON:small-cell-lung-carcinoma` | Small Cell Lung Carcinoma (SCLC) | resp | adult-only |
| `CON:smouldering-multiple-myeloma` | Smouldering multiple myeloma | haem | adult-only |
| `CON:squamous-cell-carcinoma` | Squamous Cell Carcinoma (of Vulva) | female | adult-only |
| `CON:squamous-cell-carcinoma-of-skin` | Squamous cell carcinoma of skin | skin | adult-only |
| `CON:superficial-spreading-melanoma` | Superficial Spreading Melanoma | skin | adult-only |
| `CON:superior-sulcus-tumour` | Superior sulcus tumour | resp | adult-only |
| `CON:synovial-sarcoma` | Synovial Sarcoma | msk | adult-only |
| `CON:tenosynovial-giant-cell-tumor` | Tenosynovial Giant Cell Tumor (PVNS / GCTTS) | msk | adult-only |
| `CON:testicular-cancer` | Testicular cancer | male | adult-only |
| `CON:thyroid-carcinoma` | Thyroid Carcinoma | endocrine | paed-only |
| `CON:toombak-associated-oral-cancer` | Toombak-associated oral cancer | dental | adult-only |
| `CON:triple-negative-breast-carcinoma` | Triple-Negative Breast Carcinoma (TNBC) | female | adult-only |
| `CON:tubular-carcinoma` | Tubular Carcinoma | female | adult-only |
| `CON:tumor-angiogenesis` | Tumor Angiogenesis | general | adult-only |
| `CON:tumor-grading-and-staging` | Tumor Grading and Staging | general | adult-only |
| `CON:tumor-markers` | Tumor Markers | general | adult-only |
| `CON:tumor-suppressor-genes` | Tumor Suppressor Genes (General) | general | adult-only |
| `CON:tumour-induced-osteomalacia` | Tumour-induced osteomalacia | endocrine | adult-only |
| `CON:tumour-lysis-syndrome` | Tumour lysis syndrome | haem | shared |
| `CON:tumour-necrosis-factor-receptor-associated-periodic-syndrome` | Tumour necrosis factor receptor-associated periodic syndrome | rheum | shared |
| `CON:undifferentiated-pleomorphic-sarcoma` | Undifferentiated Pleomorphic Sarcoma (MFH) | msk | adult-only |
| `CON:urothelial-carcinoma-of-the-renal-pelvis` | Urothelial Carcinoma of the Renal Pelvis | renal | adult-only |
| `CON:vaginal-cancer` | Vaginal cancer | female | adult-only |
| `CON:verrucous-carcinoma` | Verrucous Carcinoma | male | adult-only |
| `CON:wilms-tumor` | Wilms Tumor (Nephroblastoma) | renal | adult-only |
| `CON:yolk-sac-tumor` | Yolk Sac Tumor (Endodermal Sinus Tumor) | female | adult-only |

### Geriatrics (`geriatrics`) — internal-medicine

Existing usable: **15** (re-tag 15, needs block 0). New entries to reach 30: **15**; to reach 40: **25**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:alcohol-withdrawal-delirium` | Alcohol withdrawal delirium | psychiatry | adult-only |
| `CON:alzheimer-disease` | Alzheimer Disease | nervous | adult-only |
| `CON:anticholinergic-delirium` | Anticholinergic delirium | psychiatry | shared |
| `CON:delirium` | Delirium | psychiatry | adult-only |
| `CON:delirium-tremens` | Delirium tremens | psychiatry | adult-only |
| `CON:dementia` | Dementia | nervous | adult-only |
| `CON:drug-induced-parkinsonism` | Drug-induced parkinsonism | psychiatry | adult-only |
| `CON:falls-in-older-adults` | Falls in older adults | general | adult-only |
| `CON:frailty` | Frailty | general | adult-only |
| `CON:frontotemporal-dementia` | Frontotemporal Dementia (Pick Disease) | nervous | adult-only |
| `CON:lewy-body-dementia` | Lewy Body Dementia | nervous | adult-only |
| `CON:parkinson-disease` | Parkinson Disease | nervous | adult-only |
| `CON:stress-urinary-incontinence` | Stress urinary incontinence | female | adult-only |
| `CON:urge-urinary-incontinence` | Urge urinary incontinence | renal | adult-only |
| `CON:vascular-dementia` | Vascular (Multi-Infarct) Dementia | nervous | adult-only |

### Palliative Medicine (`palliative`) — internal-medicine

Existing usable: **0** (re-tag 0, needs block 0). New entries to reach 30: **30**; to reach 40: **40**.

### Clinical Genetics (`genetics`) — internal-medicine

Existing usable: **54** (re-tag 54, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:achondroplasia` | Achondroplasia | msk | adult-only |
| `CON:alpha-thalassemia` | Alpha-Thalassemia | haem | shared |
| `CON:angelman-syndrome` | Angelman syndrome | paed-general | paed-only |
| `CON:autosomal-dominant-polycystic-kidney-disease` | Autosomal Dominant Polycystic Kidney Disease (ADPKD) | renal | adult-only |
| `CON:autosomal-recessive-polycystic-kidney-disease` | Autosomal Recessive Polycystic Kidney Disease (ARPKD) | renal | adult-only |
| `CON:becker-muscular-dystrophy` | Becker Muscular Dystrophy | nervous | shared |
| `CON:beta-thalassemia` | Beta-Thalassemia | haem | shared |
| `CON:beta-thalassemia-intermedia` | Beta-Thalassemia Intermedia | haem | paed-only |
| `CON:beta-thalassemia-major` | Beta-Thalassemia Major (Cooley's Anemia) | haem | paed-only |
| `CON:beta-thalassemia-trait-minor` | Beta-Thalassemia Trait/Minor | haem | paed-only |
| `CON:cystic-fibrosis` | Cystic Fibrosis | resp | shared |
| `CON:cystic-fibrosis-lung-disease` | Cystic fibrosis lung disease | resp | shared |
| `CON:cystic-fibrosis-related-diabetes` | Cystic fibrosis-related diabetes | endocrine | shared |
| `CON:delta-beta-thalassaemia` | Delta beta thalassaemia | haem | shared |
| `CON:duchenne-muscular-dystrophy` | Duchenne Muscular Dystrophy | nervous | shared |
| `CON:fabry-disease` | Fabry disease | renal | shared |
| `CON:facioscapulohumeral-muscular-dystrophy` | Facioscapulohumeral muscular dystrophy | nervous | shared |
| `CON:fragile-x-syndrome` | Fragile X syndrome | paed-general | paed-only |
| `CON:gaucher-disease` | Gaucher disease | endocrine | shared |
| `CON:haemoglobin-e-beta-thalassaemia` | Haemoglobin E beta thalassaemia | haem | shared |
| `CON:hemophilia-a` | Hemophilia A | haem | shared |
| `CON:hemophilia-b` | Hemophilia B (Christmas Disease) | haem | shared |
| `CON:huntington-disease` | Huntington Disease | nervous | adult-only |
| `CON:klinefelter-syndrome` | Klinefelter Syndrome | general | shared |
| `CON:limb-girdle-muscular-dystrophy` | Limb-girdle muscular dystrophy | nervous | shared |
| `CON:marfan-syndrome` | Marfan Syndrome | paed-general | paed-only |
| `CON:neurofibromatosis` | Neurofibromatosis (Type 1, Type 2) | nervous | adult-only |
| `CON:neurofibromatosis-type-1` | Neurofibromatosis Type 1 (NF1) | skin | shared |
| `CON:noonan-syndrome` | Noonan syndrome | paed-general | paed-only |
| `CON:osteogenesis-imperfecta` | Osteogenesis Imperfecta | msk | shared |
| `CON:phenylketonuria` | Phenylketonuria | paed-general | paed-only |
| `CON:polycystic-kidney-disease` | Polycystic kidney disease | renal | adult-only |
| `CON:prader-willi-syndrome` | Prader-Willi syndrome | paed-general | paed-only |
| `CON:rett-syndrome` | Rett Syndrome | nervous | paed-only |
| `CON:salmonella-osteomyelitis-in-sickle-cell-disease` | Salmonella osteomyelitis in sickle cell disease | msk | paed-only |
| `CON:sickle-beta-thalassemia` | Sickle Beta-Thalassemia | haem | paed-only |
| `CON:sickle-cell-anemia` | Sickle Cell Anemia (HbSS) | haem | paed-only |
| `CON:sickle-cell-avascular-necrosis` | Sickle cell avascular necrosis | msk | shared |
| `CON:sickle-cell-dactylitis` | Sickle cell dactylitis | msk | paed-only |
| `CON:sickle-cell-disease` | Sickle Cell Disease | haem | shared |
| `CON:sickle-cell-disease-in-pregnancy` | Sickle cell disease in pregnancy | haem | adult-only |
| `CON:sickle-cell-intrahepatic-cholestasis` | Sickle cell intrahepatic cholestasis | haem | shared |
| `CON:sickle-cell-leg-ulcer` | Sickle cell leg ulcer | skin | shared |
| `CON:sickle-cell-nephropathy` | Sickle Cell Nephropathy | renal | adult-only |
| `CON:sickle-cell-retinopathy` | Sickle cell retinopathy | eye | shared |
| `CON:sickle-cell-trait` | Sickle Cell Trait | haem | paed-only |
| `CON:sickle-cell-vaso-occlusive-crisis` | Sickle cell vaso-occlusive crisis | haem | shared |
| `CON:silent-cerebral-infarct-in-sickle-cell-disease` | Silent cerebral infarct in sickle cell disease | haem | paed-only |
| `CON:thalassaemia-trait` | Thalassaemia trait | haem | shared |
| `CON:thalassemias` | Thalassemias | paed-general | paed-only |
| `CON:trisomy-21` | Trisomy 21 (Down Syndrome) | general | shared |
| `CON:tuberous-sclerosis` | Tuberous Sclerosis | nervous | shared |
| `CON:turner-syndrome` | Turner Syndrome | general | shared |
| `CON:wilson-disease` | Wilson Disease | gi | shared |

### Child Psychiatry (`child-psychiatry`) — cross-cutting

Existing usable: **62** (re-tag 62, needs block 0). New entries to reach 30: **0**; to reach 40: **0**.

Re-tag:

| ID | Name | System | Age |
|---|---|---|---|
| `CON:acute-stress-disorder` | Acute stress disorder | psychiatry | shared |
| `CON:adjustment-disorder` | Adjustment disorder | psychiatry | shared |
| `CON:akathisia` | Akathisia | psychiatry | shared |
| `CON:anorexia-nervosa` | Anorexia nervosa | psychiatry | shared |
| `CON:anticholinergic-delirium` | Anticholinergic delirium | psychiatry | shared |
| `CON:attention-deficit-hyperactivity-disorder` | Attention-Deficit/Hyperactivity Disorder (ADHD) | nervous | paed-only |
| `CON:autism-spectrum-disorder` | Autism Spectrum Disorder (ASD) | nervous | paed-only |
| `CON:avoidant-restrictive-food-intake-disorder` | Avoidant/restrictive food intake disorder | psychiatry | shared |
| `CON:binge-eating-disorder` | Binge-eating disorder | psychiatry | shared |
| `CON:bipolar-disorder` | Bipolar disorder | psychiatry | shared |
| `CON:body-dysmorphic-disorder` | Body dysmorphic disorder | psychiatry | shared |
| `CON:bulimia-nervosa` | Bulimia nervosa | psychiatry | shared |
| `CON:cannabis-induced-psychosis` | Cannabis-induced psychosis | psychiatry | shared |
| `CON:cannabis-use-disorder` | Cannabis use disorder | psychiatry | shared |
| `CON:catatonia` | Catatonia | psychiatry | shared |
| `CON:childhood-onset-fluency-disorder` | Childhood-onset fluency disorder | psychiatry | paed-only |
| `CON:chronic-tic-disorders` | Chronic Tic Disorders | nervous | paed-only |
| `CON:complex-post-traumatic-stress-disorder` | Complex post-traumatic stress disorder | psychiatry | shared |
| `CON:conduct-disorder` | Conduct disorder | psychiatry | shared |
| `CON:conversion-disorder` | Conversion disorder | psychiatry | shared |
| `CON:depression-in-tuberculosis` | Depression in tuberculosis | psychiatry | shared |
| `CON:developmental-coordination-disorder` | Developmental coordination disorder | psychiatry | paed-only |
| `CON:disinhibited-social-engagement-disorder` | Disinhibited social engagement disorder | psychiatry | paed-only |
| `CON:disruptive-mood-dysregulation-disorder` | Disruptive mood dysregulation disorder | psychiatry | paed-only |
| `CON:enuresis` | Enuresis | paed-general | shared |
| `CON:excoriation-disorder` | Excoriation disorder | psychiatry | shared |
| `CON:functional-neurological-disorder` | Functional neurological disorder | psychiatry | shared |
| `CON:gender-dysphoria` | Gender dysphoria | psychiatry | shared |
| `CON:generalised-anxiety-disorder` | Generalised anxiety disorder | psychiatry | shared |
| `CON:glue-sniffing-dependence` | Glue sniffing dependence | psychiatry | paed-only |
| `CON:inhalant-use-disorder` | Inhalant use disorder | psychiatry | shared |
| `CON:insomnia-disorder` | Insomnia disorder | psychiatry | shared |
| `CON:intermittent-explosive-disorder` | Intermittent explosive disorder | psychiatry | shared |
| `CON:internet-gaming-disorder` | Internet gaming disorder | psychiatry | shared |
| `CON:isoniazid-induced-psychosis` | Isoniazid-induced psychosis | psychiatry | shared |
| `CON:kleine-levin-syndrome` | Kleine-Levin syndrome | psychiatry | shared |
| `CON:language-disorder` | Language disorder | psychiatry | paed-only |
| `CON:major-depressive-disorder` | Major depressive disorder | psychiatry | shared |
| `CON:malignant-catatonia` | Malignant catatonia | psychiatry | shared |
| `CON:nicotine-dependence` | Nicotine dependence | psychiatry | shared |
| `CON:nightmare-disorder` | Nightmare disorder | psychiatry | shared |
| `CON:obsessive-compulsive-disorder` | Obsessive-compulsive disorder | psychiatry | shared |
| `CON:oppositional-defiant-disorder` | Oppositional defiant disorder | psychiatry | shared |
| `CON:panic-disorder` | Panic disorder | psychiatry | shared |
| `CON:petrol-sniffing-dependence` | Petrol sniffing dependence | psychiatry | paed-only |
| `CON:pica` | Pica | psychiatry | paed-only |
| `CON:post-traumatic-stress-disorder` | Post-traumatic stress disorder | psychiatry | shared |
| `CON:pregabalin-misuse` | Pregabalin misuse | psychiatry | shared |
| `CON:reactive-attachment-disorder` | Reactive attachment disorder | psychiatry | paed-only |
| `CON:rumination-disorder` | Rumination disorder | psychiatry | shared |
| `CON:selective-mutism` | Selective mutism | psychiatry | shared |
| `CON:separation-anxiety-disorder` | Separation anxiety disorder | psychiatry | shared |
| `CON:sleep-terrors` | Sleep terrors | psychiatry | paed-only |
| `CON:sleepwalking` | Sleepwalking | psychiatry | shared |
| `CON:social-anxiety-disorder` | Social anxiety disorder | psychiatry | shared |
| `CON:somatic-symptom-disorder` | Somatic symptom disorder | psychiatry | shared |
| `CON:specific-learning-disorder` | Specific learning disorder | psychiatry | paed-only |
| `CON:specific-phobia` | Specific phobia | psychiatry | shared |
| `CON:suicidal-behaviour-and-self-harm` | Suicidal behaviour and self-harm | psychiatry | shared |
| `CON:tobacco-use-disorder` | Tobacco use disorder | psychiatry | shared |
| `CON:tourette-syndrome` | Tourette Syndrome | nervous | paed-only |
| `CON:trichotillomania` | Trichotillomania | psychiatry | shared |

## 4. §4.1 decisions — view/block vs separate entry (sampled)

Test (final plan §4.1): a separate entry only when Definition + Aetiology +
Diagnosis all differ between the specialty versions. Judged from the shared
facet data (`etiology` / `diagnosis` facet values are identical across
specialties for these topics; only `treatment` facets carry the specialty
angle). Sample of 9 representative cross-specialty topics, all decided
**BLOCK** — one entity, specialty views — with zero new separate entries:

| Topic | Cross-specialty | Decision | Why |
|---|---|---|---|
| CON:rheumatic-mitral-stenosis | IM / Paeds / Surgery | Block | Aetiology (rheumatic fever) and diagnosis (echo) are the same; treatment facets already name balloon commissurotomy + valve replacement |
| CON:acute-appendicitis + CON:appendicitis | GI / General Surgery | Block — and a data note | One disease split into TWO entries by age (adult vs paediatric), with different facet wording. Should be one entity with age perspectives, not two entries, and definitely not a third surgical entry. Flag for Phase 1 merge/cross-link review |
| CON:ulcerative-colitis | GI / Colorectal Surgery | Block | Shared aetiology/diagnosis; treatment facets already name colectomy + surgery |
| CON:tetralogy-of-fallot | Paeds / Cardiothoracic | Block | Congenital aetiology and echo diagnosis shared; treatment names palliative shunt + surgical repair |
| CON:hydrocephalus | Neurology / Neurosurgery | Block | Shared aetiology/diagnosis; treatment names endoscopic third ventriculostomy + surgical shunting |
| CON:aortic-dissection | Cardio / Cardiothoracic / Vascular | Block | Shared aetiology/diagnosis; treatment facets split Type A surgical repair vs Type B medical |
| CON:endometriosis | Gynae / Surgery | Block | Shared aetiology/diagnosis; treatment names laparoscopic excision |
| CON:ectopic-pregnancy | Obstetrics | One entry (already) | The obstetric entry itself; treatment names salpingectomy/salpingostomy |
| CON:wilms-tumor | Paediatric Oncology | One entry (already) | Paediatric-only disease; no adult counterpart exists, so no cross-specialty question arises |

No separate entry was created by this audit. The only separate-entry pattern
in the DB is the pregnancy variant (e.g. CON:mitral-stenosis-in-pregnancy),
which already exists as its own entity per the §4.1 precedent — and the
'X in pregnancy' entities (§6) stay in their home systems for the same reason.
No 'congenital mitral stenosis' entity exists; no duplicate was created.

## 5. Keyword-review notes — false positives removed

- Neonatology: removed adult ARDS (bare 'respiratory distress syndrome'),
  'premature ejaculation', 'premature ovarian insufficiency', 'premature
  adrenarche/thelarche', 'premature atrial/ventricular complexes' (paediatric
  cardiology/puberty, not neonatology). 36 → 29.
- Anaesthesia: removed 'Trisomy 18' (matched 'ards' inside 'Edwards').
- Child psychiatry: removed 'Acute and transient psychotic disorder' and
  'Brief psychotic disorder' (matched 'tic disorder' inside 'psychotic
  disorder'). 64 → 62.
- Oncology: removed 'Malignant otitis externa', 'Neuroleptic malignant
  syndrome', 'Malignant catatonia' ('malignant' ≠ cancer). 160 → 157. Kept
  and flagged as oncology-adjacent: actinic keratosis (premalignant), benign
  vs malignant neoplasms, malignant giant cell tumour, malignant mesothelioma,
  malignant pleural effusion, malignant spinal cord compression.
- Geriatrics: removed 'Non-retentive fecal incontinence' (childhood
  encopresis), 'Wolff-Parkinson-White syndrome' (arrhythmia, matched
  'parkinson'), 'Young-onset Parkinson disease' (not geriatrics). 18 → 15.
- Gynae oncology: bare 'ovarian'/'endometrial' keywords were too broad;
  removed ovarian torsion, ruptured ovarian cyst, tubo-ovarian abscess,
  endometrial polyp, endometrial hyperplasia, premature ovarian insufficiency.
  34 → 28.
- Paediatric oncology: removed 'Tumour necrosis factor receptor-associated
  periodic syndrome' (TRAPS, autoinflammatory, not a tumour). 19 → 17.
- Breast surgery: removed 'Breastfeeding and Lactation Difficulties'
  (nutrition, paediatric). 10 → 9.
- Urogynaecology: removed 'Umbilical cord prolapse' (obstetric emergency).
  8 → 7.
- Genetics: removed 'Acquired haemophilia' (acquired, not genetic). 55 → 54.
- Neonate facets: the plan's '103 Neonate facets exist in the old data' does
  not hold in the v59 DB — its `facet` table has only `Adult` and
  `Paediatric` values (4,112 age facets, no `Neonate`/`Child`). The
  neonatology worklist is therefore name-based (29 topics); there is no
  're-tag Neonate facets' step. Any neonatology re-tagging in Phase 1 works
  from this list, not from facets.

## 6. Obstetrics — the frozen-list candidate and the 'X in pregnancy' rule

The Obstetrics branch is the 26 Female-system topics in §3 plus two reviewed
adds from other systems (28 usable, 2 new entries to reach 30, 12 to reach 40):

- CON:obstetric-acute-kidney-injury (renal) and CON:ruptured-ectopic-pregnancy
  (emergency) — genuinely obstetric topics sitting outside Female.
- CON:hydrops-fetalis (haem, paediatric-only) belongs to Fetal Medicine, not
  Obstetrics, and is already counted there.
- Postpartum mental health (CON:postpartum-blues, CON:postpartum-depression,
  CON:postpartum-psychosis, CON:postpartum-obsessive-compulsive-disorder, all
  psychiatry) is a cross-list decision for Phase 1: obstetrics, psychiatry,
  or both. Not counted in either branch here.
- The other 36 'X in pregnancy' entities (e.g. CON:malaria-in-pregnancy,
  CON:asthma-in-pregnancy, CON:mitral-stenosis-in-pregnancy) stay in their home
  systems. They are separate entries by the §4.1 precedent (the pregnancy
  version is a different disease in practice), not obstetrics topics to move.
  False positives in the keyword sweep: CON:ectopic-kidney,
  CON:ectopic-acth-syndrome, CON:ectopic-hormone-production ('ectopic' =
  displaced, not pregnancy).
- All 28 obstetrics topics are adult-only. The branch has no paediatric
  content by nature; that is correct data, not a gap.

## 7. What blocks Phase 1

1. **Canonical working copy** (see the v59 recount, §4): `omnipath-current` is
   the canonical copy, but its working tree is dirty (30 modified tracked
   files vs local HEAD, 65 files differ from origin/main) and its local main
   is at 13ff669 (v53) while origin/main is at 33196c57 (v59). Before Phase 1
   writes `specialty_taxonomy.json` and `specialty_tags.py`, the tree must be
   reconciled (stash/reset to origin/main after verifying no uncommitted work
   is lost). That decision was not taken in this read-only step.
2. **Obstetrics list freeze**: the 28-topic list above plus the postpartum
   mental-health cross-list decision must be reviewed and frozen into the
   taxonomy file in Phase 1; keyword matching must not run at app runtime.
3. **Appendicitis pair**: CON:appendicitis (paediatric-only) vs
   CON:acute-appendicitis (adult-only) — one disease, two entries. Phase 1
   decides merge vs cross-link before the surgery tags are written.
4. Nothing else. The Phase 0 gate passed (3,001 = 1,451 + 439 + 1,111, zero
   CON without an age facet), every missing branch has a worklist, and the
   §4.1 sample found no separate entries needed.

No files were modified. No clinical text was changed. Nothing was pushed.
