# Batch 48 catalogue cross-links (Soi Fon QA a4ffd84b)

QA: docs/qa-aizen-batch48-b3fb9d0f-2026-12-16.md (soifon/v60-qa
a4ffd84b), PASS with no conditions on source b3fb9d0f. The 5 links below
pointed at a retired part-b draft that exists only on aizen/v60-drafts;
at merge they were REPLACED with catalogue IDs (Batch 11/12 precedent
— the tree gate fails on leftover slug forms). Both IDs verified
2026-12-16 against main 56c84bd3 catalogue (data-src/json/Female.json).
Needs-review preserved on all blocks; no doses.

Judgment call — amenorrhoea, one-to-two: no generic V45-amenorrhoea
catalogue entity exists (only V45-primary-amenorrhoea and
V45-secondary-amenorrhoea). The retired draft
CON:amenorrhoea-assessment-pathway is a 7-block assessment pathway
explicitly covering BOTH primary amenorrhoea ("no periods by the
expected age of puberty") and secondary amenorrhoea, so no single
catalogue ID is faithful. The 5 linking files' bodies never mention
amenorrhoea, so there is no per-file context to split primary vs
secondary — both IDs go in every file. Precedent for one-to-two:
Batch 10 lymphoedema (EXP1-lymphoedema + EXP1-lymphoedema-PAEDS).
Secondary-only (the Batch 22 precedent) was considered and rejected:
that draft covered secondary only, and delayed-puberty's context is
primary. No generic ID was invented; the retired slug was not left in
place.

| entry | catalogue IDs added | catalogue names | file |
|---|---|---|---|
| CON:delayed-puberty-assessment-pathway-in-adolescents | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json |
| CON:pcos-in-adolescents-assessment-pathway | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json |
| CON:eating-disorders-in-adolescents-recognition-pathway | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json |
| CON:iron-deficiency-anaemia-in-adolescents-pathway | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json |
| CON:menstrual-disorders-in-adolescents-pathway | V45-primary-amenorrhoea, V45-secondary-amenorrhoea | Primary amenorrhoea, Secondary amenorrhoea | Female.json |

Status: needs-review. No doses. Merge sequentially after Soi Fon QA
PASS, without waiting for approval (Ahmed standing instruction);
Yamamoto merges, Aizen never pushes main.
