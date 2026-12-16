# QA re-check — cross-ref fixes 107fabd2 (aizen/v60-drafts)

Date: 2026-12-16. Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 619).

Commit 107fabd2f55649967492bba0eeffe2e69b37dcab, 2 files modified.

## Verdict: PASS

1. `CON:unexplained-infertility` — new cross-ref block: do not offer ovarian
   stimulation / ovulation induction as stand-alone treatment for unexplained
   fertility problems (NICE NG257 1.38.2); after total 2 years trying, up to
   4 cycles IUI with gonadotrophin stimulation before IVF, or IVF directly
   (NG257 1.38.3). Ref `CON:intrauterine-insemination-pathway` (exists).
   Consistent with the entity's treatment block. needs-review retained, no doses.
2. `CON:bladder-training-for-urgency-incontinence` — editorial Phase 0b
   sentence removed from definition; new cross-ref block: bladder training
   minimum 6 weeks first-line for urgency/mixed; supervised PFMT at least
   3 months first-line for stress/mixed, not urgency alone; mixed directed to
   predominant symptom; quick contractions = urge suppression, not substitute
   first-line programme (NICE NG123). Ref `CON:pelvic-floor-muscle-training`
   (exists). needs-review retained, no doses.

## Condition
Fixes are on aizen/v60-drafts, not main. Main f4922c26 still carries the two
errors until Yamamoto merges 107fabd2. No release before that merge.
