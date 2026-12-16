# QA — Aizen 34 must-write scoped blocks c3ab9821 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 964).
Branch `aizen/v60-drafts` at `c3ab98215f4398967b5c2ddda9ced00dbd5a842c`,
parent `dd85137d` (Batch 12). Main still `42e445f1`.
Compare: 34 added scoped-block files plus README, all under
`data-src/v60/must-write-34/`, no other files touched.

## Verdict: PASS WITH CONDITIONS

Verified:
- 34 files, one scoped block each. Split matches claim: anaesthesia 17,
  general-surgery 6, upper-gi-hpb-surgery 4, vascular-surgery 3,
  cardiothoracic-surgery 2, paediatric-surgery 2.
- All 34 entity IDs exist in the claimed catalogue source files
  (checked against the main catalogue inventory, 4,176 entities);
  entity names match the catalogue (case-only differences on a few).
- Every block and file is `review: needs-review`, every block sourced
  (44 distinct sources), no dose-like quantities, no `{{...}}`,
  no stray punctuation.
- Sepsis family cites NICE NG253/NG254/NG255; NG51 appears nowhere.
- No entity created, deleted or merged; blocks are standalone files
  awaiting wiring, as intended.

Conditions (wiring/merge-time, Yamamoto):
1. Canonical-entity decisions already flagged in the README stay open:
   Cardio38 vs EXP2-buerger-disease, Cardio42 vs EXP2-deep-vein-thrombosis,
   gastro61 vs GIT29 — cross-link, do not duplicate content at wiring.
2. Clubfoot BAPRAS attribution to verify (paediatric orthopaedics
   expected); labial adhesions scoped general-surgery per worklist with
   a paediatric-angled body — confirm scope at wiring.
3. 25 of the 44 distinct sources are neither dated nor NICE-numbered
   (e.g. APSA, BAPS, BOA, DAS, Surviving Sepsis Campaign, WSES);
   pin year/edition at wiring so citations stay auditable.

Copies under `hidden_files/aizen-c3ab9821/`.
