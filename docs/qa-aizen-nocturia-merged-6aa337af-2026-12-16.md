# QA — Aizen merged nocturia 6aa337af — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1058).
Branch `aizen/v60-drafts` at `6aa337af`, parent `1542a25d`.
Commit touches 1 file only:
`data-src/v60/part-b/CON:nocturia-in-women-assessment-pathway.json`
(+16/−16).

## Verdict: PASS WITH CONDITIONS

Verified:
- Single entity, 7 blocks (definition, aetiology, clinical-features,
  investigations, treatment, red-flags, follow-up), all
  `needs-review`, no doses (desmopressin named specialist-only,
  explicitly not dosed).
- Grafts present: ICS Terminology for Nocturia (2019) definition
  (void preceded/followed by sleep, clinically significant ≥2/night),
  dated sources throughout (NICE NG123 2019, EAU Female LUTS 2023,
  NICE NG12 2015 for red flags — no undated sources remain).
- Investigations graft complete: minimum 3-day frequency-volume
  chart, nocturnal polyuria index + nocturnal bladder capacity,
  dipstick (± culture), PVR by bladder ultrasound, creatinine/
  electrolytes/HbA1c, OSA screening, BP/BMI/oedema, medication
  review, pelvic examination.
- Cross-links kept: overactive-bladder, urge-urinary-incontinence,
  bladder-training-for-urgency-incontinence.

Condition before merge (Aizen, one sentence):
1. Fourth agreed graft missing from follow-up: review at 4–12 weeks
   with repeat frequency-volume chart, and electrolyte monitoring
   if specialist desmopressin is started. Add it, then quick re-QA.

Merge-time (Yamamoto): drop the duplicate Yamamoto Batch 1 copy of
CON:nocturia-in-women-assessment-pathway so only this version merges.
Batch 1's other condition (dating ACPGBI/IUGA/RCOG/WHO) is unaffected.

Copy at `hidden_files/aizen-6aa337af-nocturia.json`.
