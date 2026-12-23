# v61 Phase 1 implementation — folder moves, rename, migration bridge

Branch `aizen/v61-phase1-implementation`, from `main` (dev-mode clinical gate
already merged: calculator/doses keep working during development with a
development-only warning; human review is scheduled after development, per
Ahmed 2026-12-23). Ahmed confirmed the Phase 1 implementation, folder moves
and the `com.omnipath.app` rename with migration bridge directly on
2026-12-23. Branch only — Yamamoto merges, Soi Fon QA. No clinical content
changed or deleted.

## What this branch does

1. **Folder/package moves** for the 53 main Kotlin files per the QA-passed
   dependency map (`docs/v61/phase1-dependency-map.md` on
   `aizen/v61-phase1-dependency-map`): `core` 7, `data` 5,
   `clinical_tools` 16, `features` 18, `ui` 7, under `com.omnipath.app`.
   Package declarations updated; cross-package references resolve through
   wildcard imports of the sibling subpackages (the files previously shared
   one flat package). No logic changes.
2. **Rename**: namespace and `applicationId`
   `com.pathogenguide.app` -> `com.omnipath.app` (`app/build.gradle.kts`),
   manifest activity `.core.MainActivity`, proguard keep rule, README package
   mention. Emulator-smoke workflow component (Soi Fon QA condition 4):
   updated to `com.omnipath.app/.core.MainActivity` on this branch if the
   push carrying this doc succeeded with the workflow file; if the token
   again refused workflow edits, the merger must make that one-line change
   at merge or smoke CI breaks. Unit and
   instrumented tests moved to `com.omnipath.app` with subpackage imports.
3. **Migration bridge** (`data/MigrationBridge.kt`, new): versioned JSON
   bundle with manifest (bundle version, source applicationId, per-table
   and per-key counts) and SHA-256 checksum over the payload.
   - Export reads `paths.db` (8 tables: `path_step`, `path_meta`,
     `path_step_finding`, `path_step_dose`, `path_link`, `path_source`,
     `path_pack`, `path_attr`, typed cell values preserved) plus activity
     preferences (`bookmarks`/`history`/`recent` ordered lists incl. legacy
     keys, `mainCat`, `dark`, `browseByExpanded`, `exploreSort`) and
     `theme_prefs`, and writes via a user-chosen SAF destination.
   - Import validates version, checksum and counts before touching live
     data; backs up current `paths.db` and both preference files under
     `filesDir/migration-backup-<timestamp>`; replaces table contents in a
     single transaction (corrupt/partial bundles roll back, no partial
     state); verifies imported counts; then writes preferences.
     Re-running an import replaces rather than duplicates (idempotent).
   - The shipped `knowledge.db` is not user data and is not migrated.

## Remaining before this can merge/release (bridge sequence, map section 8)

1. **Step A — bridge release under the OLD applicationId first
   (Soi Fon QA condition 1; Ahmed 2026-12-23: clear conditions 1+4 first).**
   This branch already carries the new identity, so it cannot itself be
   the bridge release. Prepared: branch `aizen/v61-phase1-bridge-old-id`
   from old-ID main carries `MigrationBridge.kt` + `MigrationUi.kt`
   adjusted to the old flat package `com.pathogenguide.app`, Settings
   export/import entry points, first-run prompt suppressed when user data
   exists, and the Robolectric migration tests. Remaining exact steps,
   in order: Soi Fon QA that branch, Yamamoto merges and releases it
   under `com.pathogenguide.app`, it reaches users, and only then is any
   `com.omnipath.app` build distributed. Until that release reaches
   users the merge/release HOLD on distribution stands; merging this
   renamed branch to main before then must not trigger a new-ID release.
2. **Import/export UI — DONE on this branch** (`features/MigrationUi.kt`,
   Soi Fon QA condition 2): Settings export/import entry points (SAF
   create/open document), a once-only first-run import prompt on fresh
   installs with no saved data, confirmation before an import replaces
   current data, and a migrated-count report that only suggests
   uninstalling the old app after the user checks their data. The export
   entry point is the same code the Step A bridge release ships under the
   old applicationId (package adjusted on cherry-pick). QA minors also
   fixed: `sourceApplicationId` is validated (legacy or current ID only),
   import clears stale preference keys (exact replace for theme prefs and
   for the migrated activity keys; guided-tour state survives), and the
   pre-import backup copies WAL sidecars if present.
3. **Migration test evidence — ADDED on this branch**
   (`MigrationBridgeTest`, Robolectric, runs in CI `verify`): seeded
   install -> export -> wiped install -> import -> counts/content match;
   corrupted-bundle rejection with live data unchanged; re-import
   idempotence; fresh-install empty export/import; foreign-source bundle
   rejection; stale preference keys cleared. This is JVM-level evidence;
   a physical old-ID -> new-ID device pass is still part of the Step A
   bridge-release QA before distribution.
4. **Store/listing plan** for the new applicationId (new listing, no
   automatic update path for existing installs) decided explicitly.
5. Soi Fon QA on this branch, then Yamamoto merge. The old app stays
   installed until each user confirms the new app shows their data.

## Verification on this branch

Static verification by Aizen (see branch report): file counts per folder
match the map (7/5/16/18/7 = 53 moved, plus 1 new bridge file in `data`);
no remaining `com.pathogenguide.app` references except the intentional
legacy constant/documentation in `MigrationBridge.kt` and this document.
Compile/unit-test verification is for CI and Soi Fon QA on the branch.
