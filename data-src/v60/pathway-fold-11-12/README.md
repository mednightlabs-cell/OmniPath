# Pathway fold 11/12 — prepared, not pushed (v60)

Date: 2026-12-15. Prepared locally by Aizen pending Ahmed's go-ahead;
nothing pushed to GitHub, no entity deleted or merged.

Yamamoto's direction: the two pathway drafts do not stand alone and are
not deleted — their content folds as scoped blocks into existing
entities. All blocks `needs-review`, sourced, no doses.

## Target entities (verified on main, 2026-12-15)

| Pathway | Folds into | Source file | Blocks |
|---|---|---|---:|
| CON:amenorrhoea-assessment-pathway | V45-primary-amenorrhoea (Female.json) | V45-primary-amenorrhoea.assessment.json | 4 |
| CON:amenorrhoea-assessment-pathway | V45-secondary-amenorrhoea (Female.json) | V45-secondary-amenorrhoea.assessment.json | 4 |
| CON:amenorrhoea-assessment-pathway | EXP3-hypothalamic-amenorrhoea (Endo.json) | EXP3-hypothalamic-amenorrhoea.assessment.json | 4 |
| CON:infertility-assessment-pathway | V45-female-infertility (Female.json) | V45-female-infertility.assessment.json | 4 |
| CON:infertility-assessment-pathway | V46-male-infertility (Male.json) | V46-male-infertility.assessment.json | 4 |

Note the ID conventions differ from the v60 drafts: existing catalogue
entities use `V45-`/`V46-`/`EXP3-` prefixes, not `CON:`. The fold files
carry the real entity IDs so Yamamoto can apply them without renaming.

## How content was split (no content dropped)

- Amenorrhoea: shared core (pregnancy test first, level-by-level causes,
  hormone panel interpreted together, bone health, red flags) appears in
  each target scoped to that presentation; primary adds puberty/growth,
  karyotype/genetics and outflow-obstruction flags; secondary adds
  medicine review and ovulation-before-first-period contraception;
  hypothalamic adds functional causes, weight/exercise/psychological
  treatment and eating-disorder flag.
- Infertility: couple-level framing, 1-year/6-cycle definition and
  early-referral triggers appear in both targets; female carries
  ovulation confirmation, tubal patency, ovarian-reserve caveat and
  surgery/ovulation-induction options; male carries semen analysis with
  repeat-to-confirm, testicular/ejaculatory history and the timed-plan
  follow-up. Counselling throughout is stated in both.

## Next step on Ahmed's yes

Push these 6 files to `aizen/v60-drafts` under
`data-src/v60/pathway-fold-11-12/` for Soi Fon QA; Yamamoto merges and
retires the two standalone pathway files in `data-src/v60/part-b/` at
merge time (Aizen does not delete).
