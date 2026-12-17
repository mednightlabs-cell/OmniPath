# Phase 3 — Cross-ref block sources (item 3)

Applied 2026-12-17 on `yamamoto/v60-integration-phase3`. Phase 1's map
(`docs/v60/phase1-crosslink-map.md`) listed 12 sourceless cross-ref
blocks; 6 are Batch 1 fold-pointers to retired slugs and need no source
(see below). The other 6 now carry verified sources, inserted textually
into each cross-ref block. No source was invented; each was verified
against the real guideline on 2026-12-17. No block remains in the "needs
Soi Fon confirmation" category for this item (Soi Fon still QA-checks the
branch as a whole).

## Verification notes

- **NICE NG123** is *Urinary incontinence and pelvic organ prolapse in
  women: management* (2019, last updated 24 June 2019). Bladder training
  for at least 6 weeks is first-line for urgency/mixed incontinence;
  anticholinergic treatment follows if bladder training has not worked;
  beta-3 agonists are second-line when antimuscarinics are
  contraindicated, ineffective, or not tolerated. Supervised pelvic floor
  muscle training for at least 3 months is first-line for stress/mixed
  urinary incontinence; surgery follows conservative treatment. NG123
  covers pelvic organ prolapse management and mesh surgery for stress
  incontinence/prolapse within its scope.
- **NICE NG137** is *Twin and triplet pregnancy* (published 4 September
  2019, last updated 9 April 2024). §1.4.36 covers selective fetal growth
  restriction referral criteria; §1.4.37 covers twin anaemia
  polycythaemia sequence monitoring with middle cerebral artery peak
  systolic velocity.
- **NICE NG210** is *Pelvic floor dysfunction: prevention and
  non-surgical management* (2021), already cited in sibling pelvic-floor
  entries.

## The 6 sourced blocks

| Entity | Body (one line) | Ref | Sources inserted |
|---|---|---|---|
| CON:anticholinergic-and-beta-3-agonist-therapy-for-overactive-bladder | Drug therapy is offered when bladder training and conservative measures have not controlled symptoms. | CON:bladder-training-for-urgency-incontinence | NICE Guideline NG123 Urinary incontinence and pelvic organ prolapse in women: management (2019) |
| CON:prolapse-surgery-by-compartment-options-and-counselling | Pelvic floor muscle training is first-line treatment before prolapse surgery. | CON:pelvic-floor-muscle-training | NICE Guideline NG123 Urinary incontinence and pelvic organ prolapse in women: management (2019); NICE NG210: Pelvic floor dysfunction: prevention and non-surgical management (2021) |
| CON:selective-fetal-growth-restriction-in-twins | Twin anaemia-polycythaemia sequence is the other monochorionic twin complication to distinguish from selective growth restriction. | CON:twin-anaemia-polycythaemia-sequence | NICE NG137 Twin and triplet pregnancy (2019, updated 2024) |
| CON:surgery-for-stress-urinary-incontinence-options-and-counselling | Pelvic floor muscle training is first-line treatment before surgery for stress urinary incontinence. | CON:pelvic-floor-muscle-training | NICE Guideline NG123 Urinary incontinence and pelvic organ prolapse in women: management (2019) |
| CON:twin-anaemia-polycythaemia-sequence | Selective fetal growth restriction is the other monochorionic twin complication to distinguish from twin anaemia-polycythaemia sequence. | CON:selective-fetal-growth-restriction-in-twins | NICE NG137 Twin and triplet pregnancy (2019, updated 2024) |
| CON:vaginal-mesh-complications-and-mesh-mdt-referral | Vaginal mesh complications follow mesh surgery for stress urinary incontinence or prolapse. | CON:surgery-for-stress-urinary-incontinence-options-and-counselling | NICE Guideline NG123 Urinary incontinence and pelvic organ prolapse in women: management (2019) |

Only the cross-ref block gained sources in each file; `cross_links`
were unchanged. Source strings match in-repo citation style.

## The 6 fold-pointers (sourceless by design, no change)

These document retired folded slugs and must not be "fixed" by
recreating retired entries:

- CON:bladder-outlet-obstruction-in-women → retired
  CON:post-micturition-dribble-in-women
- CON:chronic-pelvic-pain-with-pelvic-floor-dysfunction → retired
  CON:perineal-pain-and-pelvic-floor-spasm
- CON:obstructed-defecation-and-bowel-emptying-disorders-in-women →
  retired CON:anorectal-physiology-testing-and-defecography
- CON:posterior-vaginal-wall-prolapse-rectocele → retired CON:enterocele
- CON:tubal-factor-infertility → retired CON:hydrosalpinx
- CON:uterine-factor-infertility → retired CON:septate-uterus

They were already wired as sections/blocks in Phase 1.
