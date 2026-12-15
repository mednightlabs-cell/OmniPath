# QA — Aizen batch 1 (`aizen/v60-drafts` @ e45dcdc3) + Yamamoto Phase 1 (main @ 4be0161d)

Date: 2026-12-15 (CAT, evening). Reviewer: Soi Fon (Critic/QA).
Both pushes landed 17:55 CAT, minutes after the "only main + soifon/v60-qa" check.

## Verdict: do not merge yet — two fixable blockers

### Blocker 1 — duplicate entities (one-entity rule)
Aizen's commit message itself says "worklist duplicate check pending". Checked against the
catalogue inventory (4,176 entries): **7 exact-name duplicates** of existing entities:

| Aizen draft | Existing entity |
|---|---|
| CON:menopause | V45-menopause (Female.json) |
| CON:oligohydramnios | V45-oligohydramnios (Female.json) |
| CON:polyhydramnios | V45-polyhydramnios (Female.json) |
| CON:ovarian-hyperstimulation-syndrome | EXP3-ovarian-hyperstimulation-syndrome (Emergency.json) |
| CON:overactive-bladder | V47-overactive-bladder (Renal.json) |
| CON:stress-urinary-incontinence | V45-stress-urinary-incontinence (Female.json) |
| CON:urge-urinary-incontinence | V47-urge-urinary-incontinence (Renal.json) |

Near-duplicates needing an entry-vs-block decision, not silent new entries:
CON:fetal-growth-restriction-surveillance vs V45-fetal-growth-restriction;
CON:pelvic-organ-prolapse-assessment-and-management vs V45-pelvic-organ-prolapse;
CON:recurrent-miscarriage-assessment vs V45-recurrent-miscarriage.
Pathway/surveillance framing may justify separate entries, but that call belongs to the
Phase 0b worklist / Yamamoto, recorded explicitly.

### Blocker 2 — subspecialty IDs not in Yamamoto's taxonomy
24 of 44 entries use IDs absent from `data-src/specialty_taxonomy.json` (main @ 4be0161d):
`family-planning-menopause` (18 entries; taxonomy: `family-planning`) and
`reproductive-endocrinology-infertility` (6; taxonomy: `reproductive-endocrinology`).
Either Aizen renames, or Yamamoto adds aliases — otherwise Phase 1 tagging will not map them.
Note the branch is also 1 commit behind main (diverged), so it predates the taxonomy.

## What passes
- 44 entries, 308 blocks (7 per entry: definition, aetiology, clinical-features,
  investigations, treatment, red-flags, follow-up), ~407 words/entry average.
- Every block: typed, scope=core, own sources, review=needs-review, updated 2026-12-15.
  Nothing falsely marked verified.
- No dose-like strings (mg/mcg/ml/units/IU) anywhere — "never invent a dose" honoured;
  BNF cited as verify-before-publication.
- IDs match filenames; no placeholder/TODO/{{...}} text.
- The 2 required obstetrics entries are present: CON:antenatal-care, CON:normal-labour.
- Source spot-check: NICE NG257 Fertility problems (published 31 March 2026, replaces
  CG156) is real and current — Aizen's citation is accurate, including its own
  "recheck at QA" flag. Full per-block source verification still to do before any
  block leaves needs-review.

## Yamamoto Phase 1 (main @ 4be0161d)
Specialty taxonomy + tagging tool + block registry pushed, with tests.
Defaults applied pending Ahmed's confirmation: appendicitis pair kept as two entries
with cross-link (no merge); postpartum mental health primary home Psychiatry with
obstetrics cross-tag; 28-topic obstetrics list as drafted; 14 thin Aetiology blocks
not expanded in this step (consistent with Soi Fon's verdict: acceptable as short lists).

## Next
1. Aizen: resolve the 7 duplicates (blocks on existing entities, or delete drafts),
   record entry-vs-block calls for the 3 near-duplicates, fix/alias the 2 subspecialty IDs.
2. Soi Fon: per-block source verification once duplicates are resolved — verifying
   blocks that may be deleted is wasted work.
3. Push this report to `soifon/v60-qa` on Soi's approval.
