# v60 Phase 1 cross-link map

How the `cross_links` in `data-src/v60/part-b/` resolve in the built
database. Generated from the v7 build report
(`docs/build_report.json`, `REPORT['v60']['cross_links']`) for the Phase 1
wiring; source files were **not** rewritten — resolution happens at build
time in `tools/build_knowledge.py::load_v60_part_b` (second pass), which
writes `MENTIONS` edges (`how='structured'`, `note='v60 cross-link'`).

## Counts (wired entries only)

- Cross-link instances in the 488 wired part-b files: **1,303**
  (1,309 in all 489 files; the 6 in the excluded
  `CON:premature-ovarian-insufficiency` draft are held with it — see below).
- Resolved to a `CON:` id directly: **1,233**.
- Resolved via a source record id (table below): **70**.
- Unresolved: **0**.

## Record-id retargets (70)

Each record id maps to exactly one source record in exactly one
population, hence exactly one entity. Verified against
`data-src/json/*.json` (4,176 records; the 32 adult/paediatric duplicate
ids are none of these targets).

| Source (part-b) | Record id | Resolves to | Entity name |
|---|---|---|---|
| `CON:acute-limb-ischaemia-recognition-and-revascularisation-pathway` | `V44-acute-limb-ischaemia` | `CON:acute-limb-ischaemia` | Acute limb ischaemia |
| `CON:adenomyosis-and-fertility-pathway` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:bladder-pain-syndrome-assessment-pathway` | `V47-overactive-bladder` | `CON:overactive-bladder` | Overactive bladder |
| `CON:bladder-pain-syndrome-assessment-pathway` | `V47-urge-urinary-incontinence` | `CON:urge-urinary-incontinence` | Urge urinary incontinence |
| `CON:chronic-limb-threatening-ischaemia-assessment-and-limb-salvage-pathway` | `EXP1-critical-limb-threatening-ischaemia` | `CON:critical-limb-threatening-ischaemia` | Critical limb-threatening ischaemia |
| `CON:congenital-diaphragmatic-hernia-antenatal-assessment` | `V45-polyhydramnios` | `CON:polyhydramnios` | Polyhydramnios |
| `CON:constipation-assessment-and-management-in-palliative-care-pathway` | `GIT41` | `CON:chronic-constipation` | Chronic Constipation |
| `CON:constipation-assessment-and-management-in-palliative-care-pathway` | `gastro26` | `CON:bowel-obstruction` | Bowel Obstruction |
| `CON:delayed-puberty-assessment-pathway-in-adolescents` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:delayed-puberty-assessment-pathway-in-adolescents` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:developmental-regression-assessment-pathway` | `V47-developmental-regression-PAEDS` | `CON:developmental-regression` | Developmental regression |
| `CON:diminished-ovarian-reserve-and-ovarian-reserve-testing` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:diminished-ovarian-reserve-and-ovarian-reserve-testing` | `V46-male-infertility` | `CON:male-infertility` | Male infertility |
| `CON:ductal-carcinoma-in-situ-management-counselling-pathway` | `Gyn44` | `CON:ductal-carcinoma-in-situ` | Ductal Carcinoma in situ (DCIS) |
| `CON:ductal-carcinoma-in-situ-management-counselling-pathway` | `V45-breast-cancer` | `CON:breast-cancer` | Breast cancer |
| `CON:eating-disorders-in-adolescents-recognition-pathway` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:eating-disorders-in-adolescents-recognition-pathway` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:endometriosis-and-fertility-pathway` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:faecal-incontinence-assessment-in-women-pathway` | `V45-pelvic-organ-prolapse` | `CON:pelvic-organ-prolapse` | Pelvic organ prolapse |
| `CON:fetal-lower-urinary-tract-obstruction` | `V45-oligohydramnios` | `CON:oligohydramnios` | Oligohydramnios |
| `CON:fetal-thyroid-disorders` | `V45-fetal-growth-restriction` | `CON:fetal-growth-restriction` | Fetal growth restriction |
| `CON:gastroschisis-antenatal-assessment` | `V45-fetal-growth-restriction` | `CON:fetal-growth-restriction` | Fetal growth restriction |
| `CON:gastroschisis-antenatal-assessment` | `V45-polyhydramnios` | `CON:polyhydramnios` | Polyhydramnios |
| `CON:global-developmental-delay-assessment-pathway` | `CNS14` | `CON:intellectual-disability` | Intellectual Disability (Global Developmental Delay) |
| `CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway` | `V45-conductive-hearing-loss-PAEDS` | `CON:conductive-hearing-loss` | Conductive hearing loss |
| `CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway` | `V45-refractive-error-PAEDS` | `CON:refractive-error` | Refractive error |
| `CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway` | `V45-sensorineural-hearing-loss-PAEDS` | `CON:sensorineural-hearing-loss` | Sensorineural hearing loss |
| `CON:hormone-replacement-therapy` | `V45-menopause` | `CON:menopause` | Menopause |
| `CON:hypogonadotropic-hypogonadism-and-fertility-pathway` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:hypogonadotropic-hypogonadism-and-fertility-pathway` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:hypogonadotropic-hypogonadism-and-fertility-pathway` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:iron-deficiency-anaemia-in-adolescents-pathway` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:iron-deficiency-anaemia-in-adolescents-pathway` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:large-for-gestational-age-surveillance-pathway` | `V45-fetal-growth-restriction` | `CON:fetal-growth-restriction` | Fetal growth restriction |
| `CON:lymphoedema-after-breast-cancer-treatment-pathway` | `EXP1-lymphoedema` | `CON:lymphoedema` | Lymphoedema |
| `CON:lymphoedema-after-breast-cancer-treatment-pathway` | `V45-breast-cancer` | `CON:breast-cancer` | Breast cancer |
| `CON:lymphoedema-assessment-and-management-pathway` | `EXP1-lymphoedema` | `CON:lymphoedema` | Lymphoedema |
| `CON:lymphoedema-assessment-and-management-pathway` | `EXP1-lymphoedema-PAEDS` | `CON:lymphoedema` | Lymphoedema |
| `CON:lymphoedema-surgical-options-counselling-pathway` | `EXP1-lymphoedema` | `CON:lymphoedema` | Lymphoedema |
| `CON:menopause-and-bone-health` | `V45-menopause` | `CON:menopause` | Menopause |
| `CON:menstrual-disorders-in-adolescents-pathway` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:menstrual-disorders-in-adolescents-pathway` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:nocturia-in-women-assessment-pathway` | `V47-overactive-bladder` | `CON:overactive-bladder` | Overactive bladder |
| `CON:nocturia-in-women-assessment-pathway` | `V47-urge-urinary-incontinence` | `CON:urge-urinary-incontinence` | Urge urinary incontinence |
| `CON:ovarian-reserve-testing-and-counselling-pathway` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:palliative-care-in-advanced-kidney-disease-pathway` | `V56-kidney-failure` | `CON:kidney-failure` | Kidney failure |
| `CON:palliative-care-in-advanced-kidney-disease-pathway` | `renal39` | `CON:chronic-kidney-disease` | Chronic Kidney Disease (CKD) |
| `CON:palliative-care-in-advanced-kidney-disease-pathway` | `renal43` | `CON:end-stage-renal-disease` | End-Stage Renal Disease (ESRD) |
| `CON:palliative-care-in-advanced-liver-disease-pathway` | `EXP1-acute-on-chronic-liver-failure` | `CON:acute-on-chronic-liver-failure` | Acute-on-chronic liver failure |
| `CON:palliative-care-in-advanced-liver-disease-pathway` | `gastro46` | `CON:cirrhosis` | Cirrhosis |
| `CON:pcos-in-adolescents-assessment-pathway` | `V45-primary-amenorrhoea` | `CON:primary-amenorrhoea` | Primary amenorrhoea |
| `CON:pcos-in-adolescents-assessment-pathway` | `V45-secondary-amenorrhoea` | `CON:secondary-amenorrhoea` | Secondary amenorrhoea |
| `CON:pituitary-apoplexy-emergency-pathway` | `Endo7` | `CON:pituitary-apoplexy` | Pituitary Apoplexy |
| `CON:postmenopausal-bleeding` | `V45-menopause` | `CON:menopause` | Menopause |
| `CON:preconception-care-pathway` | `V45-female-infertility` | `CON:female-infertility` | Female infertility |
| `CON:pregnancy-loss-support-and-follow-up-pathway` | `V45-recurrent-miscarriage` | `CON:recurrent-miscarriage` | Recurrent miscarriage |
| `CON:recurrent-urinary-tract-infection-in-women-pathway` | `V45-pelvic-organ-prolapse` | `CON:pelvic-organ-prolapse` | Pelvic organ prolapse |
| `CON:recurrent-urinary-tract-infection-in-women-pathway` | `V47-overactive-bladder` | `CON:overactive-bladder` | Overactive bladder |
| `CON:reduced-fetal-movement-assessment-pathway` | `V45-fetal-growth-restriction` | `CON:fetal-growth-restriction` | Fetal growth restriction |
| `CON:sleep-problems-and-delayed-sleep-phase-in-adolescents-pathway` | `V47-insomnia-disorder-PAEDS` | `CON:insomnia-disorder` | Insomnia disorder |
| `CON:stillbirth-care-and-bereavement-support-pathway` | `V45-recurrent-miscarriage` | `CON:recurrent-miscarriage` | Recurrent miscarriage |
| `CON:superficial-vein-thrombosis-assessment-and-management-pathway` | `Cardio41` | `CON:varicose-veins` | Varicose Veins |
| `CON:superficial-vein-thrombosis-assessment-and-management-pathway` | `EXP2-deep-vein-thrombosis` | `CON:deep-vein-thrombosis` | Deep vein thrombosis |
| `CON:surgical-menopause` | `V45-menopause` | `CON:menopause` | Menopause |
| `CON:suspected-cauda-equina-syndrome-pathway` | `V44-cauda-equina-syndrome` | `CON:cauda-equina-syndrome` | Cauda equina syndrome |
| `CON:thyroglossal-duct-cyst-assessment-and-excision-pathway` | `Endo23` | `CON:thyroglossal-duct-cyst` | Thyroglossal Duct Cyst |
| `CON:undescended-testis-referral-and-orchidopexy-pathway` | `male7` | `CON:cryptorchidism` | Cryptorchidism (Undescended Testis) |
| `CON:urinary-incontinence-in-pregnancy-and-postpartum-pathway` | `V45-stress-urinary-incontinence` | `CON:stress-urinary-incontinence` | Stress urinary incontinence |
| `CON:urinary-incontinence-in-pregnancy-and-postpartum-pathway` | `V47-urge-urinary-incontinence` | `CON:urge-urinary-incontinence` | Urge urinary incontinence |
| `CON:venous-leg-ulcer-assessment-and-compression-pathway` | `V45-venous-leg-ulcer` | `CON:venous-leg-ulcer` | Venous leg ulcer |

## Held with the id collision: `CON:premature-ovarian-insufficiency`

The part-b draft is excluded from the build (id already exists in the old
catalogue; see the Phase 1 report). Its 6 cross-links are therefore **not**
in the database yet; they resolve as follows once Soi Fon's duplicate
matching (due 2026-12-20) / Ahmed decides fold vs new id vs replace:

| Target | Kind | Resolves to |
|---|---|---|
| `V45-secondary-amenorrhoea` | record id | `CON:secondary-amenorrhoea` |
| `V45-menopause` | record id | `CON:menopause` |
| `CON:hormone-replacement-therapy` | part-b id | `CON:hormone-replacement-therapy` (wired) |
| `CON:menopause-and-bone-health` | part-b id | `CON:menopause-and-bone-health` (wired) |
| `CON:fertility-preservation` | part-b id | `CON:fertility-preservation` (wired) |
| `V45-female-infertility` | record id | `CON:female-infertility` |

## Cross-ref blocks (14): resolution and sources

Cross-ref **blocks** do not become edges in Phase 1; the section is visible
on the condition page and the block renders as a pointer in Phase 2. The
12 sourceless blocks are documented here for Soi Fon to confirm sources
for — sources are never invented.

### Fold pointers (6, sourceless by design)

The referenced slug is retired: the topic was folded into the host as
scoped blocks (Batch 1). The block documents the fold; it must not be
"fixed" by re-creating the retired entry.

| Host | Folded slug (retired) |
|---|---|
| `CON:bladder-outlet-obstruction-in-women` | `CON:post-micturition-dribble-in-women` |
| `CON:chronic-pelvic-pain-with-pelvic-floor-dysfunction` | `CON:perineal-pain-and-pelvic-floor-spasm` |
| `CON:obstructed-defecation-and-bowel-emptying-disorders-in-women` | `CON:anorectal-physiology-testing-and-defecography` |
| `CON:posterior-vaginal-wall-prolapse-rectocele` | `CON:enterocele` |
| `CON:tubal-factor-infertility` | `CON:hydrosalpinx` |
| `CON:uterine-factor-infertility` | `CON:septate-uterus` |

### Sourced (2)

| Host | Sources | Note |
|---|---|---|
| `CON:bladder-training-for-urgency-incontinence` | NICE NG123 | Bladder training first-line for urgency/mixed; PFMT first-line for stress/mixed. Re-checked PASS by Soi Fon after the Batch 2 repair (main `522cc837`). |
| `CON:unexplained-infertility` | NICE NG257 rec. 1.38.1–1.38.3 | No ovulation induction alone; after 2 years IUI or IVF. Re-checked PASS by Soi Fon after the Batch 2 repair (main `522cc837`). |

### Others (6, sourceless — sources to confirm)

| Host | Prose pointer | Likely target entry (not asserted as a source) |
|---|---|---|
| `CON:anticholinergic-and-beta-3-agonist-therapy-for-overactive-bladder` | bladder training and conservative measures | `CON:bladder-training-for-urgency-incontinence` |
| `CON:prolapse-surgery-by-compartment-options-and-counselling` | pelvic floor muscle training first-line before prolapse surgery | concept, not an entry |
| `CON:selective-fetal-growth-restriction-in-twins` | twin anaemia-polycythaemia sequence | `CON:twin-anaemia-polycythaemia-sequence` |
| `CON:surgery-for-stress-urinary-incontinence-options-and-counselling` | pelvic floor muscle training first-line before SUI surgery | concept, not an entry |
| `CON:twin-anaemia-polycythaemia-sequence` | selective fetal growth restriction | `CON:selective-fetal-growth-restriction-in-twins` |
| `CON:vaginal-mesh-complications-and-mesh-mdt-referral` | mesh surgery for SUI or prolapse | `CON:surgery-for-stress-urinary-incontinence-options-and-counselling` / `CON:prolapse-surgery-by-compartment-options-and-counselling` |
