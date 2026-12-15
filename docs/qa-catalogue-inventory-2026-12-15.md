# OmniPath catalogue inventory — 2026-12-15

Pulled read-only from `mednightlabs-cell/OmniPath` (main, the only branch)
via the connected OmniPath GitHub token, to prepare Part C
(Surgery + Paediatrics + Child Psychiatry) without duplicating entities.

## What is actually in the repo

- `data-src/json/` holds 22 system files with **4,176 entries** in total.
- Those entries carry **4,144 unique IDs** but only **3,075 unique names**
  (case-insensitive). About 1,092 names appear more than once, so the same
  condition often exists in several system files under different IDs.
- That unique-name count is close to the v60 plan's 3,001-condition
  catalogue, so the repo description's "1,556 cases" is outdated text,
  not the current data. The plan's catalogue and this repo are roughly
  the same size; the gap is duplicate-name resolution, not missing data.
- No `data-src/v60/` folder and no Phase 0b worklist on main yet.
- Largest files relevant to Part C: Infectious 398, GIT 289, Heme 283,
  Emergency 277, Endo 270, GeneralPaediatrics 267, CNS 261, Cardio 255,
  Respa 247, MSK 244, Renal 204, Skin 165, Psychiatry 159, Rheum 148.

## Spot checks against Part C examples

Existing entities already cover several topics the assignment names as
block targets, for example: Appendicitis (`gastro30`, `GIT20`),
Bowel Obstruction (`gastro26`), femoral / hiatus / incisional / inguinal /
umbilical hernia (`V46-*`), Hydrocephalus (`CNS43`), Mitral Stenosis
(`Cardio14`, plus pregnancy and paediatric variants), and aortic
aneurysms (`Cardio29`, `Cardio30`). "Colorectal cancer" has no exact-name
match, so it needs a name-variant check before any new entry is created.

## What this means for Part C

- A duplicate-safe starting list can be built from this inventory now:
  every Part C candidate topic can be checked against all 4,144 existing
  IDs and 3,075 names before a new ID is created.
- The one thing this inventory cannot decide is Yamamoto's Phase 0b
  call per topic — new entry vs block on an existing entity — especially
  where the same name exists under several IDs. Guessing that would
  break the one-entity-per-disease rule.
- Full machine-readable inventory (file, ID, name for every entry):
  `hidden_files/catalogue-inventory.json` in the Part C goal workspace.

## Decision needed from Soi

1. Start Part C now from this inventory, marking every
   entry-vs-block call as provisional for Yamamoto to confirm at
   integration, or
2. Wait for Yamamoto's Phase 0b worklist before writing entries,
   using this inventory only for duplicate checking.
