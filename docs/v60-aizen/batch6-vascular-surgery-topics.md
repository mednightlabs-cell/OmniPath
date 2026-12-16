# Batch 6 — Vascular Surgery: proposed topic list (balanced, 20 remaining)

Date: 2026-12-16. Canonical tagging for every entry below:
specialties `["surgery"]`, subspecialty `vascular-surgery`.
Worklist position (Phase 0b, reconciled in `worklist-delta.md`):
20 existing usable (17 re-tag + 3 needs-block), 20 balanced new
entries remaining, none drafted before this batch.

## Existing entities that must not be re-drafted

Re-tag (17): `CON:abdominal-aortic-aneurysm`,
`CON:acute-mesenteric-ischaemia`, `CON:aneurysmal-bone-cyst`
(keyword false positive for vascular purposes),
`CON:aortic-dissection`, `CON:buerger-disease`,
`CON:chronic-mesenteric-ischaemia`,
`CON:coronary-artery-aneurysm`, `CON:deep-vein-thrombosis`,
`CON:inflammatory-abdominal-aortic-aneurysm`,
`CON:mycotic-aortic-aneurysm`, `CON:renal-artery-stenosis`,
`CON:ruptured-abdominal-aortic-aneurysm`,
`CON:sinus-of-valsalva-aneurysm`, `CON:subarachnoid-hemorrhage`,
`CON:thoracic-aortic-aneurysm`,
`CON:unruptured-cerebral-aneurysm`, `CON:varicose-veins`.

Needs-block / duplicate flags (3, not drafted here):
`CON:peripheral-arterial-disease`,
`CON:thromboangiitis-obliterans` (same disease as re-tag
`CON:buerger-disease` — merge or cross-link decision for QA),
`CON:thrombophlebitis-deep-vein-thrombosis` (overlaps re-tag
`CON:deep-vein-thrombosis` — same flag).

Marking: **likely-new** = pathway or service topic a condition
catalogue plausibly lacks; **possible-duplicate** = condition-named
or adjacent to an existing entity elsewhere in the catalogue, so
Soi Fon QA must confirm against the full catalogue before it counts
as new; pathway framing and cross-links are used to reduce risk.
No doses anywhere: drug classes only.

Source currency checked 2026-12-16: abdominal aortic aneurysm is
NICE NG156 (2020), not NG147; peripheral arterial disease is NICE
CG147; hospital-acquired venous thromboembolism prevention is NICE
NG89 (2018, updated 2019) and venous thromboembolic disease
treatment is NICE NG158 (2020, updated 2023); varicose veins is
NICE CG168. ESVS guidance used: abdominal aorto-iliac aneurysms
2024, carotid and vertebral artery disease 2023, chronic venous
disease 2022, venous thrombosis 2021, acute limb ischaemia 2020,
plus the Global Vascular Guidelines on chronic limb-threatening
ischaemia (2019). Vascular Society service guidance to be rechecked
for current edition at QA.

## Aortic and carotid (5)

1. Abdominal aortic aneurysm screening, surveillance and referral
   pathway — **possible-duplicate** (adjacent to re-tag
   `CON:abdominal-aortic-aneurysm`; this is the screening and
   surveillance pathway) — NICE NG156; ESVS 2024. **Drafted**
   `CON:abdominal-aortic-aneurysm-screening-surveillance-and-referral-pathway`.
2. Symptomatic carotid stenosis assessment and intervention
   pathway — **possible-duplicate** (a carotid stenosis entity may
   exist under cardiology or neurology) — ESVS 2023. **Drafted**
   `CON:symptomatic-carotid-stenosis-assessment-and-intervention-pathway`.
3. Asymptomatic carotid stenosis surveillance and decision pathway
   — **possible-duplicate** (same check as no. 2; separate
   surveillance and shared decision-making angle) — ESVS 2023.
4. Endovascular aneurysm repair surveillance and endoleak pathway
   — **likely-new** — NICE NG156; ESVS 2024. **Drafted**
   `CON:endovascular-aneurysm-repair-surveillance-and-endoleak-pathway`.
5. Iliac artery aneurysm assessment and repair decision pathway —
   **possible-duplicate** (may sit inside an aortic aneurysm
   entity) — ESVS 2024. **Drafted**
   `CON:iliac-artery-aneurysm-assessment-and-repair-decision-pathway`.

## Limb arterial disease (6)

6. Acute limb ischaemia recognition and revascularisation pathway
   — **possible-duplicate** (may exist under emergency medicine;
   this is the vascular recognition and revascularisation pathway)
   — ESVS 2020; NICE CG147. **Drafted**
   `CON:acute-limb-ischaemia-recognition-and-revascularisation-pathway`.
7. Chronic limb-threatening ischaemia assessment and limb-salvage
   pathway — **possible-duplicate** (adjacent to needs-block
   `CON:peripheral-arterial-disease`; limb-salvage pathway, not a
   redefinition of peripheral arterial disease) — Global Vascular
   Guidelines 2019; NICE CG147. **Drafted**
   `CON:chronic-limb-threatening-ischaemia-assessment-and-limb-salvage-pathway`.
8. Intermittent claudication exercise and revascularisation
   decision pathway — **possible-duplicate** (adjacent to
   needs-block `CON:peripheral-arterial-disease`) — NICE CG147;
   ESVS asymptomatic peripheral arterial disease and intermittent
   claudication guidance.
9. Diabetic foot vascular assessment and revascularisation pathway
   — **possible-duplicate** (diabetic foot ulcer and infection
   entities exist as plastic surgery re-tags; this is the vascular
   assessment angle, cross-link) — Global Vascular Guidelines
   2019; NICE CG147.
10. Popliteal artery aneurysm assessment and surveillance —
    **possible-duplicate** (peripheral aneurysm entity may exist
    elsewhere) — ESVS peripheral arterial guidance. **Drafted**
    `CON:popliteal-artery-aneurysm-assessment-and-surveillance-pathway`.
11. Major lower-limb amputation decision and rehabilitation
    pathway — **likely-new** — Vascular Society service guidance;
    Global Vascular Guidelines 2019. **Drafted**
    `CON:major-lower-limb-amputation-decision-and-rehabilitation-pathway`
    (already in part-b before Batch 10 tranche B; mark reconciled).

## Venous and lymphatic disease (6)

12. Venous leg ulcer assessment and compression pathway —
    **possible-duplicate** (a leg ulcer entity may exist under
    dermatology or general medicine) — ESVS 2022; NICE CG168.
    **Drafted**
    `CON:venous-leg-ulcer-assessment-and-compression-pathway`.
13. Chronic venous disease and varicose vein intervention pathway
    — **possible-duplicate** (adjacent to re-tag
    `CON:varicose-veins`; intervention decision pathway) — ESVS
    2022; NICE CG168.
14. Post-thrombotic syndrome assessment and management —
    **possible-duplicate** (adjacent to re-tag
    `CON:deep-vein-thrombosis`) — ESVS 2021 venous thrombosis;
    ESVS 2022.
15. Superficial vein thrombosis assessment and management —
    **possible-duplicate** (adjacent to needs-block
    `CON:thrombophlebitis-deep-vein-thrombosis`; do not draft until
    that duplicate flag is resolved) — ESVS 2021; NICE NG158.
16. Hospital-acquired venous thromboembolism prevention pathway —
    **likely-new** — NICE NG89. **Drafted**
    `CON:hospital-acquired-venous-thromboembolism-prevention-pathway`
    (already in part-b before Batch 10 tranche B; mark reconciled).
17. Lymphoedema assessment and management pathway —
    **possible-duplicate** (may exist under oncology or general
    medicine) — ESVS 2022 chronic venous disease context;
    specialist lymphoedema guidance to confirm at QA. **Drafted**
    `CON:lymphoedema-assessment-and-management-pathway`.

## Access, graft, trauma and thoracic outlet (3)

18. Dialysis vascular access assessment and surveillance pathway —
    **likely-new** (check renal catalogue for an access entity) —
    vascular access guidance to confirm at QA. **Drafted**
    `CON:dialysis-vascular-access-assessment-and-surveillance-pathway`.
19. Vascular graft and endograft infection recognition pathway —
    **possible-duplicate** (adjacent to re-tag
    `CON:mycotic-aortic-aneurysm`) — ESVS 2024; ESVS vascular graft
    infection guidance. **Drafted**
    `CON:vascular-graft-and-endograft-infection-recognition-pathway`.
20. Thoracic outlet syndrome vascular assessment pathway —
    **possible-duplicate** (may exist under neurology or
    orthopaedics; arterial and venous forms only here) — vascular
    thoracic outlet guidance to confirm at QA. **Drafted**
    `CON:thoracic-outlet-syndrome-vascular-assessment-pathway`.

Reserve topics if QA removes any of the 20 as duplicates: vascular
trauma recognition and damage-control pathway, fibromuscular
dysplasia vascular assessment, Raynaud phenomenon vascular
assessment pathway, compartment syndrome recognition after
revascularisation, carotid body tumour assessment pathway.

## Drafted in this tranche (6)

Nos. 1, 2, 4, 6, 7 and 12 above, as JSON in `files/part-b/`, each
with 7 core blocks (definition, aetiology, clinical-features,
investigations, treatment, red-flags, follow-up), sourced,
`needs-review`, updated 2026-12-16. Remaining after this tranche:
14 of the 20 balanced vascular topics, subject to duplicate checks.

## Drafted in next tranche (5) — 8/20 to 13/20

Nos. 3, 8, 9, 13 and 14 above, as JSON in `files/part-b/`, each
with 7 core blocks (definition, aetiology, clinical-features,
investigations, treatment, red-flags, follow-up), sourced,
`needs-review`, updated 2026-12-16:

- No. 3 **Drafted**
  `CON:asymptomatic-carotid-stenosis-surveillance-and-decision-pathway`
  — ESVS 2023 carotid and vertebral artery disease.
- No. 8 **Drafted**
  `CON:intermittent-claudication-exercise-and-revascularisation-decision-pathway`
  — ESVS 2024 asymptomatic peripheral arterial disease and
  intermittent claudication; NICE CG147. Cross-links
  `CON:peripheral-arterial-disease`.
- No. 9 **Drafted**
  `CON:diabetic-foot-vascular-assessment-and-revascularisation-pathway`
  — IWGDF, ESVS and SVS 2023 intersocietal peripheral artery
  disease in diabetes and foot ulcer guidance; NICE NG19; NICE
  CG147.
- No. 13 **Drafted**
  `CON:chronic-venous-disease-and-varicose-vein-intervention-pathway`
  — ESVS 2022 chronic venous disease; NICE CG168. Cross-links
  `CON:varicose-veins`.
- No. 14 **Drafted**
  `CON:post-thrombotic-syndrome-assessment-and-management-pathway`
  — ESVS 2021 venous thrombosis; ESVS 2022 chronic venous disease;
  NICE NG158. Cross-links `CON:deep-vein-thrombosis`.

Vascular progress after this tranche: 13 of the 20 balanced topics
drafted, subject to duplicate checks. No doses in any entry.

## Drafted in Batch 10 tranche B (6) — 13/20 to 19/20

Nos. 18 (likely-new, safest first), 5, 10, 17, 19 and 20 above
(possible-duplicates kept in pathway framing), as JSON in
`files/part-b/`, each with 7 core blocks (definition, aetiology,
clinical-features, investigations, treatment, red-flags, follow-up),
sourced, `needs-review`, updated 2026-12-16:

- No. 18 **Drafted**
  `CON:dialysis-vascular-access-assessment-and-surveillance-pathway`
  — ESVS 2018 vascular access; KDOQI 2019 vascular access.
- No. 5 **Drafted**
  `CON:iliac-artery-aneurysm-assessment-and-repair-decision-pathway`
  — ESVS 2024 abdominal aorto-iliac aneurysms; NICE NG156.
- No. 10 **Drafted**
  `CON:popliteal-artery-aneurysm-assessment-and-surveillance-pathway`
  — Society for Vascular Surgery 2022 popliteal artery aneurysms;
  ESVS 2024 asymptomatic peripheral arterial disease and
  intermittent claudication.
- No. 17 **Drafted**
  `CON:lymphoedema-assessment-and-management-pathway`
  — International Society of Lymphology 2023 consensus; ESVS 2022
  chronic venous disease.
- No. 19 **Drafted**
  `CON:vascular-graft-and-endograft-infection-recognition-pathway`
  — ESVS 2020 vascular graft and endograft infections; ESVS 2024
  abdominal aorto-iliac aneurysms.
- No. 20 **Drafted**
  `CON:thoracic-outlet-syndrome-vascular-assessment-pathway`
  — Society for Vascular Surgery 2016 thoracic outlet syndrome
  reporting standards; ESVS 2021 venous thrombosis.

Vascular progress after this tranche: 19 of the 20 balanced topics
drafted, subject to duplicate checks. Remaining: No. 15 superficial
vein thrombosis only, held until the
`CON:thrombophlebitis-deep-vein-thrombosis` duplicate flag is
resolved. Nos. 11 and 16 were already present in part-b (counted in
the 13/20) and their drafted marks were reconciled in this update.
No doses in any entry.
