# Batch 11 catalogue cross-links + nocturia source dates (Soi Fon QA f262988)

QA: docs/qa-aizen-batch11-fix-12a8eaf2-2026-12-16.md (soifon/v60-qa
f262988), PASS WITH CONDITIONS. Conditions closed directly in the
entries' cross_links (Batch 6 pattern); every ID verified 2026-12-16
against main b640556 catalogue (data-src/json/*.json). Needs-review
preserved on all blocks; no doses.

Nocturia (CON:nocturia-in-women-assessment-pathway): NICE NG123 pinned
"published 2 April 2019, last updated 24 June 2019"; EAU Non-neurogenic
Female LUTS pinned "2023 edition" in every block citing them.

| entry | catalogue ID added | catalogue name | file |
|---|---|---|---|
| CON:nocturia-in-women-assessment-pathway | V47-overactive-bladder | Overactive bladder | Renal.json |
| CON:nocturia-in-women-assessment-pathway | V47-urge-urinary-incontinence | Urge urinary incontinence | Renal.json |
| CON:superficial-vein-thrombosis-assessment-and-management-pathway | EXP2-deep-vein-thrombosis | Deep vein thrombosis | Cardio.json |
| CON:superficial-vein-thrombosis-assessment-and-management-pathway | Cardio41 | Varicose Veins | Cardio.json |
| CON:ductal-carcinoma-in-situ-management-counselling-pathway | Gyn44 | Ductal Carcinoma in situ (DCIS) | Female.json |
| CON:ductal-carcinoma-in-situ-management-counselling-pathway | V45-breast-cancer | Breast cancer | Female.json |
| CON:global-developmental-delay-assessment-pathway | CNS14 | Intellectual Disability (Global Developmental Delay) | CNS.json |
| CON:lymphoedema-after-breast-cancer-treatment-pathway | EXP1-lymphoedema | Lymphoedema | Cardio.json |
| CON:lymphoedema-after-breast-cancer-treatment-pathway | V45-breast-cancer | Breast cancer | Female.json |
| CON:constipation-assessment-and-management-in-palliative-care-pathway | GIT41 | Chronic Constipation | GIT.json |
| CON:constipation-assessment-and-management-in-palliative-care-pathway | gastro26 | Bowel Obstruction | GIT.json |

Status: needs-review. No doses. Merge Batch 11 sequentially after
Soi Fon re-QA PASS, without waiting for approval (Ahmed standing
instruction); Yamamoto merges, Aizen never pushes main.
