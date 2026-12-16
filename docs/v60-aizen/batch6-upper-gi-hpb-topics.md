# Batch 6 — Upper GI / HPB Surgery: proposed topic list (balanced)

Date: 2026-12-16. Balanced target: **10 new entries**
(worklist branch `upper-gi-hpb`, existing usable 30 = 26 re-tag +
4 needs-block; taxonomy subspecialty `upper-gi-hpb-surgery`,
parent specialty `surgery`, status `to-build` per
`files/subspecialty-id-mapping.md`).

Reconciled against the Phase 0b worklist
(`hidden_files/omnipath-specialty-explore-phase0b-worklists.md`,
Upper GI / HPB section) and `files/worklist-delta.md`. The
worklist names existing topics only, so the new-topic names below
are proposed here and every one was checked against the branch
re-tag and needs-block lists and against all worklist IDs for
near-name entities.

**Not drafted, existing entities:** the 26 re-tags (including
`CON:achalasia`, `CON:acute-cholecystitis`, `CON:cholelithiasis`,
`CON:chronic-pancreatitis`, `CON:cirrhosis`,
`CON:cholangiocarcinoma`, `CON:hepatocellular-carcinoma`) and the
4 must-write needs-block entities `CON:acute-pancreatitis`,
`CON:biliary-ascariasis`, `CON:duodenal-ulcer`,
`CON:gastric-ulcer` — those four get scoped blocks on the
existing entities, not new entries.

Marking: **likely-new** = pathway topic with no matching or
near-name worklist ID; **duplicate-check** = adjacent existing
entity exists elsewhere in the worklist, so pathway framing and
cross-linking are essential and Soi Fon QA must confirm it is not
a same-entity duplicate. No doses anywhere.

## Proposed 10

1. Acute cholangitis recognition and biliary drainage pathway —
   **likely-new** (no acute cholangitis ID in the worklist, only
   `CON:primary-biliary-cholangitis`) — Tokyo Guidelines 2018;
   NICE CG188. **Drafted**
   `CON:acute-cholangitis-recognition-and-biliary-drainage-pathway`.
2. Bile duct injury after cholecystectomy recognition and
   referral pathway — **likely-new** — WSES 2020 bile duct
   injury guidelines. **Drafted**
   `CON:bile-duct-injury-after-cholecystectomy-recognition-and-referral-pathway`.
3. Bariatric and metabolic surgery assessment pathway —
   **likely-new** — NICE NG246 (2025, successor to the CG189
   obesity guidance); BOMSS nutritional guidance. **Drafted**
   `CON:bariatric-and-metabolic-surgery-assessment-pathway`.
4. Choledocholithiasis and bile duct clearance pathway —
   **duplicate-check** (adjacent to re-tags `CON:cholelithiasis`
   and `CON:biliary-colic`; duct stone clearance, imaging choice
   and timing of cholecystectomy framing) — NICE CG188; ESGE
   common bile duct stone guideline.
5. Pancreatic cyst and intraductal papillary mucinous neoplasm
   surveillance and surgical referral pathway —
   **duplicate-check** (no pancreatic cyst ID in the worklist,
   but cystic neoplasm content may sit under oncology) —
   European evidence-based guidelines on pancreatic cystic
   neoplasms; check for a successor before drafting.
6. Oesophagogastric cancer staging and surgical decision
   pathway — **duplicate-check** (`CON:esophageal-adenocarcinoma`
   and `CON:esophageal-squamous-cell-carcinoma` exist elsewhere
   in the worklist; staging, fitness and MDT decision framing
   only) — NICE NG83; AUGIS.
7. Pancreatic cancer resectability and surgical pathway —
   **duplicate-check** (`CON:pancreatic-ductal-adenocarcinoma`
   and `CON:ampullary-carcinoma` exist; resectability, biliary
   drainage and perioperative framing only) — NICE NG104.
8. Incidental gallbladder cancer after cholecystectomy pathway —
   **duplicate-check** (`CON:gallbladder-carcinoma` exists
   elsewhere in the worklist; histology review, staging and
   re-resection decision framing only) — HPB MDT guidance.
9. Hiatus hernia and anti-reflux surgery assessment pathway —
   **duplicate-check** (`CON:hiatus-hernia` is an existing
   entity outside this branch; surgical assessment, physiology
   testing and fundoplication decision framing only) — AUGIS
   benign upper GI guidance; check currency before drafting.
10. Liver metastases resection and hepatobiliary MDT pathway —
    **duplicate-check** (primary cancer entities exist
    elsewhere; resectability, future liver remnant and MDT
    framing only) — HPB MDT guidance.

Count: **10 balanced**. Drafted so far: **3 of 10** (nos. 1–3,
the likely-new topics). Remaining: **7**, all duplicate-check.

## Drafted entries

`CON:acute-cholangitis-recognition-and-biliary-drainage-pathway`,
`CON:bile-duct-injury-after-cholecystectomy-recognition-and-referral-pathway`,
`CON:bariatric-and-metabolic-surgery-assessment-pathway` — in
`files/part-b/`, specialties `["surgery"]`, subspecialty
`upper-gi-hpb-surgery`, age_group `adult`, cross_links to
existing worklist entities, 7 core blocks each
(definition, aetiology, clinical-features, investigations,
treatment, red-flags, follow-up), every block sourced +
needs-review + updated 2026-12-16, no dose quantities.

Sources verified by web search 2026-12-16: Tokyo Guidelines
2018 acute cholangitis diagnostic criteria, severity grading and
drainage timing (still the current edition); WSES 2020 bile duct
injury guidelines (critical view of safety, bailout, Strasberg
and ATOM classification, hepatobiliary referral); NICE NG246
Overweight and obesity management (January 2025, referral and
expedited assessment thresholds, lower thresholds by family
background, agreement to long term follow-up); BOMSS
post-bariatric nutritional guidance (annual monitoring and
lifelong supplementation). Nothing pushed; coordinator pushes
after approval in Goti 13.

## Tranche update 2026-12-16 (5/10 → 7/10)

Drafted nos. 6–7:
`CON:oesophagogastric-cancer-staging-and-surgical-decision-pathway`
(cross-links `CON:esophageal-adenocarcinoma`,
`CON:esophageal-squamous-cell-carcinoma`,
`CON:gastric-adenocarcinoma`) and
`CON:pancreatic-cancer-resectability-and-surgical-pathway`
(cross-links `CON:pancreatic-ductal-adenocarcinoma`,
`CON:ampullary-carcinoma`,
`CON:acute-cholangitis-recognition-and-biliary-drainage-pathway`)
— in `files/part-b/`, specialties `["surgery"]`, subspecialty
`upper-gi-hpb-surgery`, age_group `adult`, 7 core blocks each,
every block sourced + needs-review + updated 2026-12-16, no dose
quantities.

Sources verified by web search 2026-12-16: NICE NG83
Oesophago-gastric cancer: assessment and management in adults
(2018, updated 2023 — PET-CT for radical oesophageal/junctional
tumours, staging laparoscopy in potentially curable gastric
cancer, selective endoscopic ultrasound, specialist surgical
units); NICE NG85 Pancreatic cancer in adults: diagnosis and
management (2018 — pancreatic protocol CT before biliary
drainage, specialist MDT, resection rather than routine
preoperative drainage in fit resectable disease). **Correction:**
the pancreatic guideline is NG85, not NG104 as listed under
no. 7 above. Nothing pushed; coordinator pushes after approval
in Goti 13.

## Tranche update 2026-12-16 — Batch 10 tranche C (7/10 → 10/10, complete)

Drafted nos. 8–10:
`CON:incidental-gallbladder-cancer-after-cholecystectomy-pathway`
(cross-links `CON:gallbladder-carcinoma`, `CON:cholelithiasis`,
`CON:acute-cholecystitis`),
`CON:hiatus-hernia-and-anti-reflux-surgery-assessment-pathway`
(cross-links `CON:hiatus-hernia`, `CON:achalasia`,
`CON:bariatric-and-metabolic-surgery-assessment-pathway`) and
`CON:liver-metastases-resection-and-hepatobiliary-mdt-pathway`
(cross-links `CON:colorectal-carcinoma`,
`CON:colorectal-cancer-multidisciplinary-team-staging-and-treatment-planning-pathway`,
`CON:cirrhosis`) — in `files/part-b/`, specialties
`["surgery"]`, subspecialty `upper-gi-hpb-surgery`, age_group
`adult`, version 1, 7 core blocks each, every block sourced +
needs-review + scope core + updated 2026-12-16, 60–90 words per
block, no dose quantities. Pathway framing only; no same-entity
duplicate of the gallbladder carcinoma, hiatus hernia or primary
cancer entities.

Sources verified by web search 2026-12-16: Vogel et al.,
Biliary tract cancer ESMO Clinical Practice Guideline, Ann
Oncol 2023 (completion surgery for incidental gallbladder
cancer stage T1b or deeper; T1a with clear margins observed);
Daly et al., SAGES guidelines for the surgical treatment of
hiatal hernias, Surg Endosc 2024, and NICE CG184 (2014,
updated 2019); Cervantes et al., Metastatic colorectal cancer
ESMO Clinical Practice Guideline, Ann Oncol 2023 (MDT
resectability, future liver remnant, perioperative/conversion
therapy sequencing). Nothing pushed; coordinator pushes after
approval in Goti 13.
