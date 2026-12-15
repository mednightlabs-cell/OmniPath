# Thin Aetiology block expansions — obstetrics (v60)

Date: 2026-12-15. Directed by Ahmed; drafted by Aizen; all blocks
`needs-review`, no doses, nothing pushed yet. Next step: push to
`aizen/...` for Soi Fon QA, Yamamoto merges.

## How the 14 were identified

Yamamoto's plan: 14 Aetiology blocks under 20 words among the frozen
28 obstetrics topics (eclampsia 11, ectopic pregnancy 6). In the repo
source (`data-src/json/Female.json`, plus `Renal.json` for obstetric
AKI) the `etiology` field is a list; counting words + list items
reproduces the plan's figures exactly (eclampsia 9 words + 2 items =
11; ectopic 4 + 2 = 6) and yields exactly 14 of the frozen 28 under
20. Plain word counts are in the table; plan-style counts are +items.
Near misses excluded by this rule: chorioamnionitis (17+4=21),
defibulation-in-labour (19+3=22), placenta accreta spectrum (17+3=20),
placenta praevia (17+3=20), ruptured ectopic pregnancy (20+3=23,
Emergency.json).

| Entity | Original words | Expanded words | Sources | Omitted major cause added? |
|---|---:|---:|---|---|
| CON:caesarean-scar-pregnancy | 15 | 83 | RCOG GTG 21; NICE NG126 | Detail only |
| CON:eclampsia | 9 | 76 | NICE NG133 | Detail only |
| CON:ectopic-pregnancy | 4 | 77 | NICE NG126; RCOG GTG 21 | **Yes — previous ectopic pregnancy** |
| CON:intrahepatic-cholestasis-of-pregnancy | 14 | 78 | RCOG GTG 43 (2022) | **Yes — previous ICP** |
| CON:obstetric-acute-kidney-injury | 8 | 92 | NICE NG148; NG133; RCOG GTG 64 | **Yes — postrenal obstruction/retention** |
| CON:obstetric-anal-sphincter-injury | 8 | 80 | RCOG GTG 29; NICE NG235 | **Yes — nulliparity** |
| CON:obstructed-labour | 10 | 81 | WHO prolonged/obstructed labour; NICE NG235 | **Yes — soft-tissue pelvic obstruction** |
| CON:placental-abruption | 8 | 81 | RCOG GTG 63 | **Yes — PPROM/intrauterine infection** |
| CON:postpartum-endometritis | 12 | 88 | RCOG GTG 64; NICE NG194 | **Yes — retained products of conception** |
| CON:postpartum-haemorrhage | 15 | 87 | RCOG GTG 52; WHO/FIGO/ICM PPH 2025; NICE NG235 | Detail only (four Ts already complete) |
| CON:pre-eclampsia | 16 | 85 | NICE NG133; NG201 | **Yes, rare — molar pregnancy** |
| CON:prolonged-labour | 9 | 85 | NICE NG235 | **Yes — inadequate maternal expulsive effort** |
| CON:pubic-symphysis-diastasis-in-pregnancy | 9 | 91 | NICE NG201; RCOG pelvic girdle pain PI | **Yes — forceful leg hyperabduction/lithotomy** |
| CON:retained-placenta | 15 | 94 | RCOG GTG 52; GTG 27a; NICE NG235 | **Yes — placenta praevia/low-lying placenta** |

11 of 14 expansions add at least one genuinely omitted major cause or
risk factor; 3 (caesarean scar pregnancy, eclampsia, postpartum
haemorrhage) add mechanism/risk-factor detail only.

Each `CON:<slug>.aetiology.json` carries entity_id, block_type
aetiology, scope core, original_text verbatim, expanded_text, sources,
review needs-review, updated 2026-12-15. No entity deleted or merged;
no other blocks touched.
