# Batch 5 — Geriatrics: proposed topic list (balanced)

Date: 2026-12-15. Ahmed chose the **balanced** target.
Taxonomy verified on `main` 2026-12-15
(`data-src/specialty_taxonomy.json`, blob
`ccf12c1fda8f24f4f67b31394814f30dd5e20f5b`): subspecialty
**`geriatrics`** (label "Geriatrics"), parent specialty
**`internal-medicine`**, status `to-build`,
**15 new entries minimum / 25 balanced**. This list is the
25-entry balanced set. Internal Medicine overall 45/65;
palliative medicine (30/40) is a separate branch already drafted
in part (12 entries), so this branch is beyond palliative.

> **Not final.** Yamamoto's Phase 0b worklists file
> (`omnipath-specialty-explore-phase0b-worklists.md`, 1,022 rows)
> was not yet in the repo when last checked, so exact per-branch
> topics are unconfirmed. **Worklist/catalogue duplicate check
> must confirm every topic before it counts as final** — any topic
> already in the 3,001-condition catalogue (frailty, dementia,
> delirium, falls, osteoporosis, incontinence, depression,
> hip fracture, pressure ulcers, malnutrition and similar may
> exist under Neurology, Psychiatry, Orthopaedics, Endocrine,
> Urology or General Internal Medicine) must become a re-tag or a
> scoped block on the existing entity, not a new entry (one
> entity per disease). No deletion/merge proposed here.

Marking: **likely-new** = a geriatric pathway/assessment/service
topic a condition catalogue plausibly lacks; **duplicate-check**
= condition-named or syndrome topic that may already exist
elsewhere — pathway framing chosen to reduce risk, still needs
the catalogue check. No doses anywhere: drug classes only, doses
verified against BNF at publication.

## Core assessment and approach (7)

1. Comprehensive geriatric assessment — **likely-new** — BGS CGA
   Hub; BGS Fit for Frailty; NICE NG94. **Drafted**
   `CON:comprehensive-geriatric-assessment`.
2. Frailty identification and assessment pathway —
   **duplicate-check** (a frailty condition entity may exist;
   this is the identification/assessment pathway, cross-link or
   scope to it if so) — BGS Fit for Frailty; NICE NG56 frailty
   assessment in multimorbidity. **Drafted**
   `CON:frailty-identification-and-assessment-pathway`.
3. Multimorbidity management in older people — **likely-new** —
   NICE NG56. **Drafted**
   `CON:multimorbidity-management-in-older-people`.
4. Polypharmacy and deprescribing in older people —
   **likely-new** — NICE NG56; STOPP/START; BNF (dose
   verification only). **Drafted**
   `CON:polypharmacy-and-deprescribing-in-older-people`.
5. Anticholinergic burden and sedative load assessment —
   **likely-new** — overlaps no. 4; may merge into it if the
   worklist prefers fewer medicines topics. **Drafted**
   `CON:anticholinergic-burden-and-sedative-load-assessment`.
6. Capacity, consent and best-interests decision-making in
   older people — **duplicate-check** (may exist under
   Psychiatry/ethics; jurisdiction-specific law to be checked).
7. Safeguarding older adults / elder abuse recognition —
   **duplicate-check** (may exist under cross-cutting
   safeguarding content).

## Geriatric syndromes — pathway framing (8)

8. Falls risk assessment and multifactorial intervention —
   **duplicate-check** (a falls entity may exist; this is the
   NG249 comprehensive assessment/prevention pathway) — NICE
   NG249 (2025, replaced CG161). **Drafted**
   `CON:falls-risk-assessment-and-multifactorial-intervention`.
9. Delirium prevention and screening in older people —
   **duplicate-check** (a delirium entity may exist under
   Psychiatry/Neurology; this is the prevention/screening
   pathway) — NICE CG103 (updated 2023, 4AT); SIGN 157.
   **Drafted**
   `CON:delirium-prevention-and-screening-in-older-people`.
10. Cognitive assessment pathway in older people (memory
    clinic referral) — **duplicate-check** (dementia almost
    certainly exists; NICE NG97) — assessment/referral framing
    only.
11. Sarcopenia assessment and management — **duplicate-check**
    (may exist under Rheumatology/Endocrine; EWGSOP2
    strength-first framing).
12. Gait, balance and mobility assessment in older people —
    **likely-new** — overlaps no. 8; keep distinct as the
    examination/assessment topic or fold into falls. **Drafted**
    `CON:gait-balance-and-mobility-assessment-in-older-people`.
13. Continence assessment in older people —
    **duplicate-check** (incontinence entities exist in
    urogynaecology drafts and may exist in catalogue; geriatric
    multifactorial framing, reversible causes).
14. Nutrition, malnutrition and unintentional weight loss
    assessment in older people — **duplicate-check**
    (malnutrition may exist under General Internal
    Medicine/nutrition).
15. Postural hypotension and syncope assessment in older
    people — **duplicate-check** (syncope may exist under
    Cardiology; medicines/falls framing).

## Hospital, discharge and community pathways (6)

16. Acute frailty / front-door geriatric assessment (same-day
    emergency care) — **likely-new** — NICE NG94; BGS Silver
    Book. **Drafted**
    `CON:acute-frailty-and-front-door-geriatric-assessment`.
17. Hospital-associated deconditioning prevention —
    **likely-new** — early mobilisation, "end PJ paralysis"
    type content; no condition entity expected. **Drafted**
    `CON:hospital-associated-deconditioning-prevention`.
18. Orthogeriatrics and hip fracture co-management pathway —
    **duplicate-check** (hip fracture may exist under
    Orthopaedics; NICE CG124) — co-management framing only.
19. Perioperative geriatric assessment (prehabilitation and
    optimisation) — **likely-new** — overlaps anaesthesia
    must-write blocks; coordinate, do not duplicate. **Drafted**
    `CON:perioperative-geriatric-assessment-and-optimisation`.
20. Discharge planning, intermediate care and reablement —
    **likely-new** — NICE NG74 Intermediate care including
    reablement. **Drafted**
    `CON:discharge-planning-intermediate-care-and-reablement`.
21. Care-home medicine and enhanced health in care homes —
    **likely-new** — structured medication review, advance care
    planning links to palliative branch (do not duplicate
    `CON:advance-care-planning`). **Drafted**
    `CON:care-home-medicine-and-enhanced-health-in-care-homes`.

## Longer-term health in older people (4)

22. Bone health and fragility fracture prevention in older
    people — **duplicate-check** (osteoporosis likely exists
    under Endocrine/Rheumatology; falls/fracture-liaison
    framing).
23. Depression and loneliness in older people —
    **duplicate-check** (depression likely exists under
    Psychiatry; geriatric presentation/screening framing).
24. Sensory impairment (vision and hearing) assessment and
    impact in older people — **duplicate-check** (cataract,
    macular degeneration, hearing loss may exist under
    Ophthalmology/ENT; functional-impact framing).
25. Driving, transport and independence assessment in older
    people — **likely-new** — jurisdiction-specific licensing
    rules to be checked locally; overlaps no. 6. **Drafted**
    `CON:driving-transport-and-independence-assessment-in-older-people`.

Count: 7 + 8 + 6 + 4 = **25 balanced** (15 minimum would be
nos. 1–4, 8–11, 13, 16–18, 20, 22–23 as the core set, subject to
worklist confirmation).

## Drafted so far (14 of 25 balanced; all needs-review)

`CON:comprehensive-geriatric-assessment`,
`CON:frailty-identification-and-assessment-pathway`,
`CON:multimorbidity-management-in-older-people`,
`CON:polypharmacy-and-deprescribing-in-older-people`,
`CON:falls-risk-assessment-and-multifactorial-intervention`,
`CON:delirium-prevention-and-screening-in-older-people` — in
`files/part-b/`, specialties `["internal-medicine"]`,
subspecialty `geriatrics`, age_group `adult`, 7 core blocks
each, every block sourced + needs-review + updated 2026-12-15,
drug classes only, no dose quantities. Tranche E added
`CON:anticholinergic-burden-and-sedative-load-assessment` and
`CON:driving-transport-and-independence-assessment-in-older-people`
(2026-12-15). Remaining to balanced target: **11**, all
duplicate-check (likely-new topics exhausted).

Duplicate risk in the drafted six: lowest for CGA,
multimorbidity and polypharmacy/deprescribing (pathway topics);
**flagged** for frailty, falls and delirium pathways — the
underlying syndrome/condition entities may already exist in the
3,001-condition catalogue, in which case these become scoped
blocks/cross-links on those entities rather than standalone
entries. None of the six duplicates an existing part-b entry
(74 entries before this tranche, none geriatrics).

Sources verified by web search 2026-12-15: BGS Fit for Frailty
(2014; gait speed / timed up and go / PRISMA-7, CGA-based
holistic review, STOPP/START, no population screening); BGS CGA
Hub (multidomain, multidisciplinary, coordinated plan); NICE
NG56 Multimorbidity (person-centred approach, disease/treatment
burden, frailty assessment with gait speed/PRISMA-7/self-reported
health, structured medication review, deprescribing); NICE NG249
Falls (29 April 2025, replaced CG161; aged 65+ and 50–64 at
higher risk; do not use falls risk prediction tools; comprehensive
assessment triggers; strength and balance exercise); NICE CG103
Delirium (updated 18 January 2023; risk groups, daily observation,
4AT, CAM-ICU/ICDSC in critical care); SIGN 157 delirium; NICE
NG94 emergency/acute care; NICE NG97 dementia, CG124 hip
fracture, CG179 pressure ulcers and NG74 intermediate care
(checked for the undrafted list topics); BNF for dose
verification only. Nothing pushed to GitHub for this tranche;
coordinator pushes.
