# Batch 1 catalogue cross-links (Soi Fon QA cc7c65fb)

QA: docs/qa-yamamoto-batch1-folds-01298e9b-2026-12-16.md (soifon/v60-qa
cc7c65fb), PASS WITH CONDITIONS (re-check of the six folds on
yamamoto/v60-drafts 01298e9b). The 2 links below pointed at catalogue
entities, not live part-b entries; at merge they were REPLACED with
catalogue IDs (Batch 11/12/22 precedent — the tree gate fails on
unresolved slug forms). Every ID verified 2026-12-16 against main
c2e110a7 catalogue (data-src/json/Female.json, 151 entities;
data-src/json/Male.json, 69 entities). Needs-review preserved on all
blocks; no doses.

Judgment call — none. Both catalogue IDs are the exact same-name
entities (V45 in Female.json, V46 in Male.json), the same mapping the
Batch 11 merge used for CON:infertility-assessment-pathway ->
V45-female-infertility. No other ID was invented; the CON: slugs were
not left in place.

| entry | catalogue ID added | catalogue name | file |
|---|---|---|---|
| CON:diminished-ovarian-reserve-and-ovarian-reserve-testing | V45-female-infertility | Female infertility | Female.json |
| CON:diminished-ovarian-reserve-and-ovarian-reserve-testing | V46-male-infertility | Male infertility | Male.json |

For the record, the other 2 cross-links in the same entry resolve to
live part-b entries and were left as-is:
CON:elective-egg-and-sperm-freezing, CON:unexplained-infertility.

Status: needs-review. No doses. Merge sequentially after Soi Fon
re-check PASS, without waiting for approval (Ahmed standing
instruction); Yamamoto merges, Aizen never pushes main.
