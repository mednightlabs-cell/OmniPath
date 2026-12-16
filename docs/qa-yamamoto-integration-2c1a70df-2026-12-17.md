# QA — Yamamoto v60 integration Phases 1–5 (`yamamoto/v60-integration` @ 2c1a70df)

Date: 2026-12-17 (watch 01:41 CAT). Reviewer: Soi Fon (Critic/QA).
Base: main 360d2d85 (489/489, previously QA PASS WITH CONDITIONS).
Branch is 2 commits ahead of main, 161 files changed. Phase branches
`yamamoto/v60-integration-{mindmap,phase3,explore}` are the Phase 2/3/4
sources merged into Phase 5; this report covers the combined head.

## Verdict: HOLD — do not merge yet (CI gate red)

Content/integration QA is PASS WITH CONDITIONS (below), but the release
gate is not met:

- **Android CI `verify` FAILED on 2c1a70df** (run 49933710803).
  Steps: Python tooling, knowledge DB rebuild, v11 packaging with all
  build gates, packaged DB validation, Python tests and debug APK build
  all **success**; **JVM unit tests (Robolectric) FAILED**; lint/APK
  upload skipped. Phase 1 (3e56bb7e) and Phase 3 (09ef63ac) CI were
  green, so the failure arrived with the Phase 2/4/5 merge (mind-map /
  Explore UI / SpecialtyExplore tests are the new JVM surface).
  Fix the JVM tests and get a green `verify` before merging to main.

## What was checked

- Phase 1 wiring: 488/489 part-b entries wired; 1,303 cross-link
  instances in wired files, 0 unresolved (1,233 direct CON:, 70 via
  record-id retargets, documented in `docs/v60/phase1-crosslink-map.md`).
- Phase 3 standing items: 14 aetiology expansions applied into
  Female.json/Renal.json (only etiology arrays changed; sources listed
  per expansion in `docs/v60/phase3-aetiology-map.md`, NICE/RCOG/WHO);
  slug-form cross-link rewrite 259 instances / 125 files, 7 held
  (3 ambiguous slugs, correctly kept in CON: form); the 6 previously
  unsourced cross-ref blocks now carry verified NICE NG123/NG137/NG210
  sources, needs-review preserved; scoped blocks (must-write 34 +
  duplicates + pathway folds) wired with a 0-skip build gate; canonical
  pairs (Buerger, DVT/thrombophlebitis) cross-linked, no entity merged
  or deleted.
- Dose scan of all added lines in the compare diff: 2 dose-like hits,
  both in `tests/test_v60_integration.py` fixtures, none in clinical
  content. No invented doses.
- needs-review: preserved (added lines carry it; removals are the
  sourced cross-ref blocks re-adding it).

## Conditions / decisions needed

1. **POI collision (decision for Ahmed, due 2026-12-20 duplicate
   matching):** `CON:premature-ovarian-insufficiency` part-b draft is
   excluded from the build because the id already exists in the old
   catalogue (`V45-premature-ovarian-insufficiency`). Correct to hold;
   fold vs new id vs replace is Ahmed's call. Until then the wired
   total is 488/489, not 489.
2. **Aetiology review flag:** expansions were applied as `{{...}}`
   etiology text in base records; the needs-review flag lives only in
   the expansion source files / map, not on the base record. Keep the
   audit trail until clinical sign-off; do not treat applied text as
   reviewed.
3. **Canonical-pair cross-ref blocks are sourceless by design**
   (`sources: []`, structural pointers, needs-review). Acceptable as
   pointers, same as Batch 1 fold-pointers, but they assert same-disease
   identity — confirm at sign-off; merging either pair still needs
   Ahmed's explicit decision.
4. Cosmetic: the 6 sourced cross-ref blocks have misaligned indentation
   around the inserted `sources` line (JSON valid). Tidy at next touch.
5. Standing pre-release conditions from the 489-complete report remain:
   needs-review human clearance before release.
