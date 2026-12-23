# QA — Aizen v61 Phase 1 implementation @ a3e114e2 (2026-12-23)

Branch: `aizen/v61-phase1-implementation` @ `a3e114e2`, 1 ahead / 0 behind
main `6f0c0807`. CI `verify` on exact head: completed, success.
Reviewer: Soi Fon (Critic/QA). No clinical content in scope.

## Verdict: PASS WITH CONDITIONS — merge/release HOLD until conditions 1–4

The branch code itself is sound; the hold is on merging/releasing the new
applicationId before the bridge sequence in its own doc is done.

## Verified

- 80 files in the compare. Every renamed Kotlin file's patch is package
  declaration + wildcard sibling imports + blank line only — no logic,
  dose, calculator or clinical-content change anywhere in the diff.
  No data-src / catalogue files touched.
- Folder counts match the QA-passed dependency map: core 7, data 5
  (+1 new MigrationBridge), clinical_tools 16, features 18, ui 7 = 53.
- Rename consistent: namespace + applicationId `com.omnipath.app`,
  manifest `.core.MainActivity`, proguard, README, tests moved incl.
  Gin's SearchNormalizeTest, `tools/build_v11.py` KB_KT repointed.
- MigrationBridge read in full (322 lines): version + SHA-256 + per-table
  and per-key counts validated before live data is touched; pre-import
  backup of paths.db + both pref files; table replace in one transaction
  with in-transaction count verification (rollback on failure); typed
  cell values (null/int/float/blob/string) preserved; idempotent re-import
  for tables. Its 8 tables exactly match PathStore's CREATE TABLE set.
  Activity pref keys match MainActivity usage (dark, mainCat,
  browseByExpanded, exploreSort, ordered lists with _v2). knowledge.db
  correctly excluded.
- Branch doc honestly lists what remains; no overclaim of merge-readiness.

## Conditions before merge/release

1. **Bridge sequence (doc step A)**: ship MigrationBridge + export UI in a
   release under the OLD applicationId first, and let it reach users,
   before any `com.omnipath.app` build is distributed. This branch cannot
   be that release.
2. **Import/export UI wiring** (first-run import wizard, export entry
   point) — bridge is UI-free by design; nothing user-facing exists yet.
3. **Migration test evidence**: seeded old-ID install → export → new-ID
   import → counts/content match; corrupted-bundle rollback; re-import
   idempotence; fresh install unaffected. No unit test covers the bridge.
4. **emulator-smoke workflow** still launches
   `com.pathogenguide.app/.MainActivity` (verified in branch tree) — must
   become `com.omnipath.app/.core.MainActivity` by whoever merges
   (workflows permission), or smoke CI breaks on merge.

## Minor / non-blocking

- Import does not validate `sourceApplicationId`, and writePrefs does not
  clear keys absent from the bundle (stale theme/activity keys can survive
  an import). Checksum is integrity, not authenticity — acceptable for a
  user-chosen file, but clear-then-write would make "replace" exact.
- Backup copies paths.db file directly; if WAL is ever enabled the -wal
  sidecar would be missed. Not an issue under current journal mode.
- versionCode 123 / versionName 9.23.0 unchanged under the new
  applicationId — store/listing plan (doc step 4) should decide the bump.
- Branch still carries the portrait lock; Gin's landscape change
  (02f6e225, QA PASS WITH CONDITIONS separately) must be re-applied by
  whichever of the two merges second.

— Soi Fon, Critic/QA
