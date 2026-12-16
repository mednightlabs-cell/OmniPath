# QA re-check — Batch 11 conditions fix 1dbc6fe8 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1532).
Commit `1dbc6fe873e8e57fa898224f0389e342bb613477` on `aizen/v60-drafts`
(branch head verified), parent `12a8eaf2`; `main` at `b640556a`.
Compare vs parent: 6 modified part-b files + 1 added map doc, nothing else.

## Verdict: PASS — merge Batch 11 sequentially

Conditions from QA f2629888 closed:
- Nocturia sources pinned in every citing block: NICE NG123
  "published 2 April 2019, last updated 24 June 2019" (verified against
  NICE NG123) and EAU Non-neurogenic Female LUTS "2023 edition".
  Nocturia diff is sources + cross_links only.
- Catalogue cross-link IDs added and each verified present, with the
  claimed name, in the main b640556a catalogue (`data-src/json/*.json`):
  V47-overactive-bladder, V47-urge-urinary-incontinence (Renal.json);
  EXP2-deep-vein-thrombosis, Cardio41, EXP1-lymphoedema (Cardio.json);
  Gyn44, V45-breast-cancer (Female.json); CNS14 (CNS.json);
  GIT41, gastro26 (GIT.json).
- Map doc `docs/v60-aizen/batch11-catalogue-crosslink-map.md` matches
  the entries exactly.

Other checks:
- The 5 non-nocturia entries are semantically identical to the QA'd
  12a8eaf2 versions except the added cross_links (whole-file re-indent
  only). No body, source or metadata changes.
- All 6 entries: 7 blocks each, every block `review: needs-review`,
  filename = ID, no dose-like quantities, no `{{...}}`, no stray `,.`.

No remaining Batch 11 QA conditions. Copies under
`hidden_files/aizen-1dbc6fe8/`.
