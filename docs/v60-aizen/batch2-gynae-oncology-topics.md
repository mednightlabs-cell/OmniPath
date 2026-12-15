# Batch 2 — Gynae Oncology: proposed topic list

Date: 2026-12-15. Canonical taxonomy ID: **`gynae-oncology`**
(label "Gynae Oncology", parent specialty `obstetrics-gynaecology`,
status `to-build`, in `missing_subspecialties` of
`data-src/specialty_taxonomy.json` on main, blob
`ccf12c1fda8f24f4f67b31394814f30dd5e20f5b`).
Branch size per taxonomy: **2 new entries minimum / 12 balanced.**

This is by far the smallest OBS&GYN missing branch (compare Family
Planning & Menopause 29/39, Urogynaecology 23/33, Fetal Medicine
23/33, Reproductive Endocrinology & Infertility 20/30; with
obstetrics 2/12 these sum to the OBS&GYN total 99/159). The small
minimum is consistent with the individual cancers — cervical,
endometrial, ovarian, vulval, vaginal — almost certainly already
existing in the catalogue and filling most of the branch by
re-tagging. **New entries here should therefore be pathway /
management topics, not the cancers themselves.**

> **⚠️ NOT FINAL — Yamamoto's Phase 0b worklist must confirm.**
> The Phase 0b worklists file
> (`omnipath-specialty-explore-phase0b-worklists.md`, 1,022 rows) is
> not yet in the GitHub repo, so the exact per-branch topic list is
> unavailable. This is Aizen's proposed list to start drafting
> safely. **Yamamoto's worklist must confirm every topic before it
> counts as final.** Any topic already catalogued must become a
> **re-tag or a scoped block on the existing entity, not a new
> entry** (one entity per disease). Nothing pushed to GitHub.

Marking: **likely-new** = a pathway/management topic a condition
catalogue plausibly lacks; **possible-duplicate-check-needed** = a
condition or symptom topic that may already exist under Female
reproductive, Oncology, Clinical Genetics or another system.

## Minimum core (2 — the taxonomy minimum)

1. Suspected gynaecological cancer referral pathway — **likely-new**
   — NG12 recognition/referral pathway across ovary, endometrium,
   cervix, vulva and vagina; not any single cancer. Drafted.
2. Cervical screening abnormal results pathway — **likely-new** —
   hrHPV-primary screening, cytology triage, colposcopy referral and
   test-of-cure pathway (NHS Cervical Screening Programme); cervical
   cancer/CIN conditions themselves are separate. Drafted.

## Balanced pass (further 10 to reach 12, if Ahmed chooses balanced)

3. Hereditary gynaecological cancer risk — **likely-new** — BRCA1/2
   and related genes, Lynch syndrome, risk-reducing surgery,
   surveillance limits, cascade testing (NICE CG164, BGCS ovarian
   2024, BGCS uterine 2022). Cross-tag candidate: Clinical Genetics.
   Drafted.
4. Fertility-sparing treatment in gynaecological cancer —
   **likely-new** — selection, counselling and surveillance pathway
   across cervix/ovary/endometrium (ESGO-ESHRE-ESGE 2024). Drafted.
5. Gynaecological cancer follow-up and survivorship — **likely-new**
   — risk-stratified / patient-initiated follow-up, late effects
   (BGCS PIFU guidance). Cross-links palliative medicine. Drafted.
6. Menopause management after gynaecological cancer — **likely-new**
   — HRT decision-making by site/histology (BGCS/BMS joint guidance,
   NICE NG23); overlaps Family Planning & Menopause menopause entry,
   hence the cancer-specific angle. Drafted.
7. Postmenopausal bleeding assessment pathway —
   **possible-duplicate-check-needed** — high duplicate risk: a
   symptom topic a catalogue plausibly already holds, and it overlaps
   topic 1 (NG12 endometrial referral) and the endometrial cancer
   entity. Only draft if the worklist shows a gap; otherwise scoped
   blocks on the existing entity. Not drafted.
8. Endometrial hyperplasia / atypical hyperplasia management —
   **possible-duplicate-check-needed** — named premalignant condition
   (RCOG/BSGE GTG 67); may already exist. Not drafted.
9. Cervical intraepithelial neoplasia and colposcopy treatment —
   **possible-duplicate-check-needed** — named condition; may exist,
   and overlaps topic 2. Not drafted.
10. Vulval intraepithelial neoplasia and lichen sclerosus
    surveillance — **possible-duplicate-check-needed** — named
    conditions; lichen sclerosus may exist under Dermatology /
    Female reproductive. Not drafted.
11. HPV vaccination pathway — **possible-duplicate-check-needed** —
    programme topic (Green Book ch. 18a) but routine delivery is
    adolescent / cross-cutting immunisation, so it may belong to
    Adolescent Medicine or a cross-cutting home rather than
    `gynae-oncology`, and an HPV/vaccine entity may exist. Needs
    Ahmed/Yamamoto placement decision. Not drafted.
12. Gynaecological cancer in pregnancy / palliative aspects of
    gynaecological cancer — **likely-new** as a pathway, but overlaps
    obstetrics and the palliative-medicine branch; may be scoped
    blocks / cross-links rather than an entry. Not drafted.

**Balanced total: 12** (likely-new 7, possible-duplicate-check-needed 5).

## Explicitly not proposed as new entries

Cervical cancer, endometrial (uterine) cancer, ovarian / tubal /
primary peritoneal cancer, vulval cancer, vaginal cancer, gestational
trophoblastic disease, borderline ovarian tumours and uterine
sarcomas: assumed already catalogued (the taxonomy minimum of 2 only
makes sense if they are). If the worklist shows any of these missing,
that changes the branch arithmetic and Yamamoto/Ahmed should re-plan
rather than Aizen drafting them unilaterally. Their correct action in
Phase 3 is re-tagging to `gynae-oncology` plus any must-write blocks.

## Drafted so far (6; all needs-review, worklist check pending)

`CON:suspected-gynaecological-cancer-referral-pathway`,
`CON:cervical-screening-abnormal-results-pathway`,
`CON:hereditary-gynaecological-cancer-risk`,
`CON:fertility-sparing-treatment-in-gynaecological-cancer`,
`CON:gynaecological-cancer-follow-up-and-survivorship`,
`CON:menopause-management-after-gynaecological-cancer` — in
`files/part-b/`, subspecialty `gynae-oncology`, specialty
`obstetrics-gynaecology`, age_group `adult`, 7 core blocks each, all
blocks sourced + needs-review + updated 2026-12-15, no doses stated.

Note on counts: 6 drafts exceed the taxonomy **minimum of 2** and sit
within the **balanced total of 12**. If Ahmed chooses the minimum
target, topics 1–2 are the keepers and topics 3–6 become balanced-pass
material (or scoped blocks if the worklist shows duplicates); if
balanced, 6 of 12 are done. All six are pathway topics chosen for low
duplicate risk, but even these need the worklist duplicate check
before any push.
