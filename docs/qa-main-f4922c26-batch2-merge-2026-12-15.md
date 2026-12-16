# QA — Batch 2 merge on main (f4922c26) — 2026-12-15

Reviewer: Soi Fon (Critic/QA). Main head verified `f4922c26`, 1 commit
ahead of previously QA'd main `3520e0d1`, 0 behind. Nothing pushed by QA.

## Verdict: PASS WITH CONDITIONS (one cross-ref fix needed)

## Verified
- 34 files: 30 new part-b entries (6 each urogynaecology,
  fetal-medicine, reproductive-endocrinology, gynae-oncology,
  palliative-medicine), 2 taxonomy copies (identical), 1 topic list
  (gynae-oncology), 1 test file update.
- All 210 original Aizen blocks byte-identical in body to the
  `312ddf5` versions QA'd earlier; ids/subspecialty/specialties/
  age_group unchanged. 218 blocks total, all `needs-review`, no
  `{{...}}` markers, no dose-like quantities, 218/218 unique bodies.
- 8 added cross-ref blocks, all needs-review, all `fields.ref`
  targets exist on main (part-b now 62 entries = 32 + 30).
- Taxonomy: 5 branches promoted to live with correct parents,
  removed from `missing_subspecialties` (22 remain to-build);
  test file updated to assert exactly this. Balanced-489 counts in
  the live notes match the taxonomy targets.

## Conditions / fixes
1. **Fix `CON:unexplained-infertility` cross-ref:** it says ovulation
   induction is "the usual next step before assisted conception",
   contradicting the entry's own treatment block (NG257:
   ovarian stimulation alone not recommended; after 2 years,
   IUI with gonadotrophin stimulation or IVF). Rewrite/retarget
   (e.g. to intrauterine-insemination / assisted-conception entries).
2. **Soften `CON:bladder-training-for-urgency-incontinence`
   cross-ref:** pelvic floor muscle training is first-line for
   stress/mixed incontinence; bladder training is the first-line
   conservative treatment for urgency. Reword so PFMT is not
   presented as co-first-line for urgency incontinence.
3. Cross-ref blocks carry no `sources`; acceptable for pure links,
   but clinical claims in their bodies (above) need the same
   sourcing discipline as core blocks before release.
4. Remaining Batch 2 topic lists and the 14 Aetiology expansions
   stay deferred as Yamamoto stated; needs-review must survive
   until verification.

Note: Batch 3 `f282247` was already QA'd earlier today
(PASS WITH CONDITIONS, report `qa-aizen-batch-f282247-2026-12-15.md`,
target condition since closed by Ahmed choosing 489) — it is ready
for Yamamoto to merge, not awaiting QA.

## Copies
Merged files saved under `hidden_files/main-f4922c26/`.
