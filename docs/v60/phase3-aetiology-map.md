# Phase 3 — Aetiology expansions map (item 1)

Applied 2026-12-17 on `yamamoto/v60-integration-phase3`, from
`data-src/v60/aetiology-expansions/` (14 files) into the base catalogue
`data-src/json/` files. Each expansion replaced the base record's etiology
list with a single `{{...}}`-wrapped item containing the expanded text —
the base convention: `tools/build_knowledge.py` flattens the etiology list
into the Aetiology section and `tools/carepath.py` strips `{{`/`}}` at
render. Only the etiology array literal changed in each record; no JSON
re-serialisation.

## Verification (per expansion)

- Exactly one base record matched (by entity name, via the build's own
  name derivation).
- The expansion file's `original_text` exactly equalled
  `' '.join(base etiology list)`.
- `block_type == aetiology`, `review == needs-review`.
- Dose-pattern scan of `expanded_text`: 0 hits.
- No `{{` or `}}` already inside `expanded_text`.

## Map

| Expansion entity | Base record | File | Sources (from the expansion file) |
|---|---|---|---|
| CON:caesarean-scar-pregnancy | EXP9-caesarean-scar-pregnancy | Female.json | RCOG/AEPU Green-top Guideline No. 21: Diagnosis and Management of Ectopic Pregnancy (2016); NICE Guideline NG126: Ectopic pregnancy and miscarriage: diagnosis and initial management |
| CON:eclampsia | V44-eclampsia | Female.json | NICE Guideline NG133: Hypertension in pregnancy: diagnosis and management |
| CON:ectopic-pregnancy | Gyn31 | Female.json | NICE Guideline NG126: Ectopic pregnancy and miscarriage: diagnosis and initial management; RCOG/AEPU Green-top Guideline No. 21: Diagnosis and Management of Ectopic Pregnancy (2016) |
| CON:intrahepatic-cholestasis-of-pregnancy | EXP4-intrahepatic-cholestasis-of-pregnancy | Female.json | RCOG Green-top Guideline No. 43: Intrahepatic Cholestasis of Pregnancy (2022) |
| CON:obstetric-acute-kidney-injury | EXP8-obstetric-acute-kidney-injury | Renal.json | NICE NG148: Acute kidney injury: prevention, detection and management; NICE NG133: Hypertension in pregnancy: diagnosis and management; RCOG Green-top Guideline No. 64: Identification and Management of Maternal Sepsis During and Following Pregnancy |
| CON:obstetric-anal-sphincter-injury | EXP7-obstetric-anal-sphincter-injury | Female.json | RCOG Green-top Guideline No. 29: The Management of Third- and Fourth-Degree Perineal Tears (2015); NICE Guideline NG235: Intrapartum care |
| CON:obstructed-labour | V44-obstructed-labour | Female.json | WHO: Managing prolonged and obstructed labour: education material for teachers of midwifery, 2nd edition (2006); NICE Guideline NG235: Intrapartum care |
| CON:placental-abruption | V44-placental-abruption | Female.json | RCOG Green-top Guideline No. 63: Antepartum Haemorrhage (2011) |
| CON:postpartum-endometritis | EXP5-postpartum-endometritis | Female.json | RCOG Green-top Guideline No. 64: Identification and Management of Maternal Sepsis During and Following Pregnancy; NICE NG194: Postnatal care |
| CON:postpartum-haemorrhage | V44-postpartum-haemorrhage | Female.json | RCOG Green-top Guideline No. 52: Prevention and Management of Postpartum Haemorrhage; WHO/FIGO/ICM Consolidated guidelines for the prevention, diagnosis and treatment of postpartum haemorrhage (2025); NICE NG235: Intrapartum care |
| CON:pre-eclampsia | V44-pre-eclampsia | Female.json | NICE NG133: Hypertension in pregnancy: diagnosis and management; NICE NG201: Antenatal care |
| CON:prolonged-labour | EXP5-prolonged-labour | Female.json | NICE NG235: Intrapartum care |
| CON:pubic-symphysis-diastasis-in-pregnancy | EXP7-pubic-symphysis-diastasis-in-pregnancy | Female.json | NICE NG201: Antenatal care (pelvic girdle pain); RCOG Patient Information: Pelvic girdle pain and pregnancy |
| CON:retained-placenta | V44-retained-placenta | Female.json | RCOG Green-top Guideline No. 52: Prevention and Management of Postpartum Haemorrhage; RCOG Green-top Guideline No. 27a: Placenta Praevia and Placenta Accreta Spectrum: Diagnosis and Management; NICE NG235: Intrapartum care |

## Diff

- `Female.json`: 51 changed lines (38 old etiology item lines removed,
  13 expanded lines added). 151 records after edit.
- `Renal.json`: 4 changed lines (3 removed, 1 added). 204 records after edit.
- Both files parse as JSON.

## Nuance

- The old ectopic-pregnancy etiology items were **not** wrapped in
  `{{...}}`, unlike the other 13. The expanded replacement is wrapped,
  matching the dominant convention. Recorded for QA; no functional
  difference (the care-path render strips the markers either way).

## Audit trail

The expansion source files remain in `data-src/v60/aetiology-expansions/`.
The final build gate must show that the only old-entity section-text
changes are these 14 Aetiology sections, apart from expected derived
care-path changes for those entities.
