# Final 47 catalogue cross-links (Soi Fon QA b01ba011 / re-check b98cdf63)

QA: docs/qa-aizen-final47-1af73a91-2026-12-16.md (soifon/v60-qa
b01ba011), PASS WITH CONDITIONS on draft 1af73a91; fix 7080c9cd
re-checked PASS WITH CONDITIONS (docs/qa-aizen-final47-fix-7080c9cd-2026-12-16.md,
soifon/v60-qa b98cdf63). Both source-dating conditions closed by the
fix (NHS Fetal Anomaly Screening Programme guidance dated 22 April
2026; ESGO-ESMO-ESP site guidelines pinned 2024/2025/2023/2023;
"verify at QA" removed). The 14 links below pointed at retired
part-b drafts that exist only on aizen/v60-drafts; at merge they were
REPLACED with catalogue IDs (Batch 11/12/22/48 precedent — the tree
gate fails on leftover slug forms). All target IDs verified
2026-12-16 against main 956c727c catalogue (data-src/json/Female.json
and data-src/json/Renal.json). Needs-review preserved on all blocks;
no doses.

Judgment call — amenorrhoea, one-to-two (Batch 48 precedent for this
exact retired draft): no generic V45-amenorrhoea catalogue entity
exists (only V45-primary-amenorrhoea and V45-secondary-amenorrhoea).
The retired draft CON:amenorrhoea-assessment-pathway is a 7-block
assessment pathway explicitly covering BOTH primary amenorrhoea ("no
periods by the expected age of puberty") and secondary amenorrhoea,
and hypogonadotropic hypogonadism presents with both (primary:
failure to enter puberty, e.g. Kallmann; secondary: loss of menses),
so no single catalogue ID is faithful. No generic ID was invented;
the retired slug was not left in place.

| retired slug | catalogue IDs added | catalogue names | file | in entries |
|---|---|---|---|---|
| CON:amenorrhoea-assessment-pathway | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json | CON:hypogonadotropic-hypogonadism-and-fertility-pathway |
| CON:fetal-growth-restriction-surveillance | V45-fetal-growth-restriction | Fetal growth restriction | Female.json | CON:reduced-fetal-movement-assessment-pathway |
| CON:infertility-assessment-pathway | V45-female-infertility | Female infertility | Female.json | CON:adenomyosis-and-fertility-pathway, CON:endometriosis-and-fertility-pathway, CON:hypogonadotropic-hypogonadism-and-fertility-pathway |
| CON:overactive-bladder | V47-overactive-bladder | Overactive bladder | Renal.json | CON:bladder-pain-syndrome-assessment-pathway, CON:recurrent-urinary-tract-infection-in-women-pathway |
| CON:pelvic-organ-prolapse-assessment-and-management | V45-pelvic-organ-prolapse | Pelvic organ prolapse | Female.json | CON:faecal-incontinence-assessment-in-women-pathway, CON:recurrent-urinary-tract-infection-in-women-pathway |
| CON:recurrent-miscarriage-assessment | V45-recurrent-miscarriage | Recurrent miscarriage | Female.json | CON:pregnancy-loss-support-and-follow-up-pathway, CON:stillbirth-care-and-bereavement-support-pathway |
| CON:stress-urinary-incontinence | V45-stress-urinary-incontinence | Stress urinary incontinence | Female.json | CON:urinary-incontinence-in-pregnancy-and-postpartum-pathway |
| CON:urge-urinary-incontinence | V47-urge-urinary-incontinence | Urge urinary incontinence | Renal.json | CON:bladder-pain-syndrome-assessment-pathway, CON:urinary-incontinence-in-pregnancy-and-postpartum-pathway |

Status: needs-review. No doses. Merge sequentially after Soi Fon QA
PASS, without waiting for approval (Ahmed standing instruction);
Yamamoto merges, Aizen never pushes main. Part-b 442 -> 489.
