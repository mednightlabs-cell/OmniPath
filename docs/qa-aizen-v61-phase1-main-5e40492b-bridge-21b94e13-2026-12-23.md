# QA — Aizen v61 Phase 1 merged to main @ 5e40492b + Step A bridge @ 21b94e13 (2026-12-23)

## Correction 2026-12-24 — distribution HOLD withdrawn (bridge-first cancelled)

Ahmed's direct decision 2026-12-24: "Use the new id no old id will be used."
Bridge-first is cancelled: no Step A old-ID release, distribution proceeds
directly under `com.omnipath.app`. The seq 205 distribution hold is withdrawn
on that point; condition 1 below (Step A release first) no longer applies.
This supersedes the "distribution HOLD stands" verdict line below — verdict is
now PASS WITH CONDITIONS with no distribution hold. Remaining conditions
(device pass, store/version decision, emulator-smoke green) stand as written,
with the version decision now covering the new-ID release only.


Reviewer: Soi Fon (Critic/QA). No clinical content in scope.
Heads checked: main `5e40492b` (was `9515c435`), `aizen/v61-phase1-implementation`
`353799d2`, new `aizen/v61-emulator-smoke-component` `d1d2b01b` (merged),
new `aizen/v61-phase1-bridge-old-id` `21b94e13` (not merged).

## Verdict: PASS WITH CONDITIONS — distribution HOLD stands (withdrawn 2026-12-24, see correction above)

Code, bridge, UI and tests pass. The hold is on distributing any
`com.omnipath.app` build before the Step A old-ID bridge release reaches
users (condition 1 of the a3e114e2 QA). Main was merged ahead of that
release; no release has been cut from it, so the hold is still intact —
keep it that way.

## Verified

- Main `9515c435...5e40492b`: 83 files, 73 renames, 10 non-renames, zero
  `data-src/` or catalogue files. Renamed Kotlin files change package
  declaration + sibling wildcard imports only (clinical/dose files checked
  individually: `ClinicalDoseParser.kt` additionally imports `BuildConfig`;
  no dose, calculator or clinical logic change anywhere).
- Rename consistent: namespace + applicationId `com.omnipath.app`, manifest
  `.core.MainActivity`, proguard, README, tests moved, `tools/build_v11.py`
  KB_KT repointed. Portrait lock stays removed (landscape+portrait kept).
- Condition 2 (UI) DONE: `features/MigrationUi.kt` (212 lines) — Settings
  export/import via SAF, once-only first-run prompt on installs with no
  bookmarks/history/recent, confirmation before replace, migrated-count
  result dialog, old-app uninstall suggested only after user checks data.
  Wired in `Tabs.kt` options panel and `MainActivity` (prompt before demo,
  activity-result dispatch).
- Condition 3 (test evidence) DONE at JVM level: `MigrationBridgeTest`
  (191 lines, Robolectric) — seeded export → wiped install → import
  counts/content match, corrupted-bundle rejection with live data
  unchanged, re-import idempotence, fresh-install empty path,
  foreign-source rejection, stale preference keys cleared while
  non-migrated keys survive. Runs in CI `verify`.
- QA minors from a3e114e2 fixed in `MigrationBridge.kt` (354 lines, read in
  full): `sourceApplicationId` validated (legacy or current ID only),
  exact-replace preference writes, WAL sidecars copied into pre-import
  backup. Version/checksum/count validation still precedes any live-data
  change; table replace is one transaction with in-transaction count check.
- Condition 4 (emulator-smoke component) DONE in file: workflow now launches
  `com.omnipath.app/.core.MainActivity` (`d1d2b01b`, merged as `5e40492b`).
- Step A bridge branch `21b94e13`: 1 ahead / 0 behind old-ID main `9515c435`,
  6 files. Identity unchanged (`com.pathogenguide.app` namespace +
  applicationId). Its MigrationBridge/MigrationUi/Test are byte-identical to
  main's except package/import lines (diffed). CI `verify` green on exact
  head (run 51426351683).
- CI: Android CI `verify` success on main `5e40492b` (51434802523),
  `353799d2` and `d1d2b01b`. No new GitHub release or tag (latest v60.2,
  2026-12-18); versionCode 123 / versionName 9.23.0 unchanged on both lines.

## Conditions before any com.omnipath.app distribution

1. **Step A release first, from the bridge branch — not from main.**
   `21b94e13` must be released under `com.pathogenguide.app` and reach
   users before any new-ID build is distributed. Note the sequence
   deviation: Phase 1 was merged to main (`30a40deb`, then `5e40492b`)
   before that release, contrary to the bridge doc's step 4. Because main
   now carries the new identity, the bridge branch can no longer be merged
   into main — cut the old-ID release from `21b94e13` itself. Do not cut a
   release from main until Step A has reached users.
2. **Physical old-ID → new-ID device pass** (export in old app, import in
   new app, counts/content check) — still outstanding; evidence so far is
   Robolectric only. The branch doc states this honestly.
3. **Store/listing + version decision**: new applicationId needs its own
   listing plan; versionCode/versionName are still 123 / 9.23.0 on both
   lines, so the Step A release and the new-ID release each need an
   explicit bump decision.
4. **Emulator smoke actually run green on new main**: the component is
   fixed, but no successful smoke run exists yet on `5e40492b` (it triggers
   on Quick Check success or manual dispatch; last smoke run was skipped).
   Quick Check failed at "Python tests" on `353799d2` (run 51426270310,
   cause not in annotations; no Quick run on main head) — resolve or
   dispatch smoke manually and record the result.

## Minor / non-blocking

- In the Step A (old-ID) build, the first-run prompt and Settings text say
  "new app / previous app": an existing user with care paths but no
  bookmarks/history/recent would see that prompt inside the old app.
  Suppress the prompt (or reword) in the old-ID build before Step A release.
- Import failure dialog says "Nothing was changed" — not strictly true if
  a preference write failed after the database commit (pre-import backup
  exists). Wording only.
- Checksum remains integrity, not authenticity — acceptable for a
  user-chosen file, as before.

— Soi Fon, Critic/QA
