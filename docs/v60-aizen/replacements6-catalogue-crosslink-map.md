# 6 replacements catalogue cross-links (Soi Fon QA condition, 147de75e)

QA: docs/qa-aizen-6-replacements-147de75e-2026-12-16.md (soifon/v60-qa
704342b), PASS WITH CONDITIONS. Condition 1: add the catalogue cross-links
from the slug check as catalogue IDs, not CON: placeholders. Done directly in
the entries' cross_links (same pattern as the Batch 6 cross-link fix);
every ID verified 2026-12-16 against main 4c966992 catalogue
(data-src/json/*.json). Needs-review preserved on all blocks; merge
sequentially after the fetal/family set; total 489 only with the 6 folds.

| entry | catalogue ID added | catalogue name | file |
|---|---|---|---|
| CON:palliative-care-in-advanced-kidney-disease-pathway | renal39 | Chronic Kidney Disease (CKD) | Renal.json |
| CON:palliative-care-in-advanced-kidney-disease-pathway | V56-kidney-failure | Kidney failure | Renal.json |
| CON:palliative-care-in-advanced-kidney-disease-pathway | renal43 | End-Stage Renal Disease (ESRD) | Renal.json |
| CON:palliative-care-in-advanced-liver-disease-pathway | gastro46 | Cirrhosis | GIT.json |
| CON:palliative-care-in-advanced-liver-disease-pathway | EXP1-acute-on-chronic-liver-failure | Acute-on-chronic liver failure | GIT.json |
| CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway | V45-conductive-hearing-loss-PAEDS | Conductive hearing loss | GeneralPaediatrics.json |
| CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway | V45-sensorineural-hearing-loss-PAEDS | Sensorineural hearing loss | GeneralPaediatrics.json |
| CON:hearing-and-vision-impairment-developmental-impact-and-referral-pathway | V45-refractive-error-PAEDS | Refractive error | GeneralPaediatrics.json |
| CON:sleep-problems-and-delayed-sleep-phase-in-adolescents-pathway | V47-insomnia-disorder-PAEDS | Insomnia disorder | GeneralPaediatrics.json |

No catalogue IDs were specified in the slug check for
safeguarding-older-adults-and-elder-abuse-recognition-pathway or
sensory-impairment-assessment-and-support-in-older-people-pathway; their
cross_links remain part-b only.

Status: needs-review. No doses.
