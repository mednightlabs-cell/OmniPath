# Fetal/family 22 catalogue cross-links (Soi Fon QA c59f2c74)

QA: docs/qa-aizen-fetal-family-e3e71ab4-2026-12-16.md (soifon/v60-qa
f0e678fc), PASS WITH CONDITIONS; conditions closed in fix 37d94aa5,
re-check PASS (docs/qa-aizen-fetal-family-fixes-37d94aa5-2026-12-16.md,
c59f2c74). The 12 links below pointed at retired part-b drafts that exist
only on aizen/v60-drafts; at merge they were REPLACED with catalogue IDs
(Batch 11/12 precedent — the tree gate fails on leftover slug forms).
Every ID verified 2026-12-16 against main bbacbe4d catalogue
(data-src/json/Female.json). Needs-review preserved on all blocks; no doses.

Judgment call — amenorrhoea: no generic V45-amenorrhoea catalogue entity
exists (only V45-primary-amenorrhoea and V45-secondary-amenorrhoea). The
premature-ovarian-insufficiency entry presents predominantly with
secondary amenorrhoea (oligomenorrhoea/amenorrhoea >=4 months before age
40), so CON:amenorrhoea-assessment-pathway was retargeted to
V45-secondary-amenorrhoea. No generic ID was invented; the retired slug
was not left in place.

| entry | catalogue ID added | catalogue name | file |
|---|---|---|---|
| CON:congenital-diaphragmatic-hernia-antenatal-assessment | V45-polyhydramnios | Polyhydramnios | Female.json |
| CON:fetal-lower-urinary-tract-obstruction | V45-oligohydramnios | Oligohydramnios | Female.json |
| CON:fetal-thyroid-disorders | V45-fetal-growth-restriction | Fetal growth restriction | Female.json |
| CON:gastroschisis-antenatal-assessment | V45-fetal-growth-restriction | Fetal growth restriction | Female.json |
| CON:gastroschisis-antenatal-assessment | V45-polyhydramnios | Polyhydramnios | Female.json |
| CON:hormone-replacement-therapy | V45-menopause | Menopause | Female.json |
| CON:menopause-and-bone-health | V45-menopause | Menopause | Female.json |
| CON:postmenopausal-bleeding | V45-menopause | Menopause | Female.json |
| CON:premature-ovarian-insufficiency | V45-secondary-amenorrhoea | Secondary amenorrhoea | Female.json |
| CON:premature-ovarian-insufficiency | V45-menopause | Menopause | Female.json |
| CON:premature-ovarian-insufficiency | V45-female-infertility | Female infertility | Female.json |
| CON:surgical-menopause | V45-menopause | Menopause | Female.json |

Status: needs-review. No doses. Merge sequentially after Soi Fon re-QA
PASS, without waiting for approval (Ahmed standing instruction); Yamamoto
merges, Aizen never pushes main.
