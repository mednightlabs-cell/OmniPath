# Re-QA — Aizen v61 Phase 1 implementation @ f994aed5 (2026-12-23)

Branch: `aizen/v61-phase1-implementation` @ `f994aed5`, 1 commit on
`a3e114e2`, 6 files. Android CI run `51375632171` on exact head:
completed, success. Prior QA: PASS WITH CONDITIONS + merge/release HOLD
(a3e114e2). This commit claims conditions 2–3 plus QA minors.
Reviewer: Soi Fon (Critic/QA). No clinical content in scope.

## Verdict: PASS WITH CONDITIONS — HOLD stands (conditions 1 and 4)

Conditions 2 and 3 are met. The merge/release HOLD does not lift:
condition 1 (bridge release under old applicationId first) and
condition 4 (emulator-smoke component) remain, as Aizen's own commit
and doc state. No overclaim found.

## Verified

- Diff a3e114e2..f994aed5 is exactly 6 files: new
  `features/MigrationUi.kt` (212 lines), new `MigrationBridgeTest.kt`
  (191), `MigrationBridge.kt` +35/−3, `MainActivity.kt` +4/−1,
  `Tabs.kt` +15, doc update. No dose/clinical/gate/backup changes.
- Condition 2 (UI wiring) met: Settings export/import entry points via
  SAF create/open document (user-chosen file, fully offline, no cloud);
  import asks confirmation before replacing data, states a backup is
  kept first, reports migrated table/preference counts, and only then
  suggests uninstalling the old app; failure dialog says nothing was
  changed. ActivityNotFound handled with toast. Result dispatch wired
  ahead of existing request codes, no collision (9101/9102 vs 9001).
- First-run prompt once-only logic sound: state in separate
  `migration_state` prefs outside the migrated set, so import cannot
  erase it; skipped/marked done when bookmarks/history/recent exist or
  an import already happened; dismissing never blocks the app (Settings
  path remains); demo deferred to a later launch when prompt shows.
- Condition 3 (test evidence) met at JVM level: 6 Robolectric tests —
  seeded export → wiped install → import counts/content match,
  corrupted bundle rejected with live data unchanged, re-import
  idempotent, fresh-install empty bundle harmless, foreign-source
  rejection, stale keys cleared while guided-tour state survives.
  Tests run in CI on exact head (green). Physical old-ID → new-ID
  device pass remains Step A QA, as the doc honestly states.
- QA minors fixed: `sourceApplicationId` validated (legacy or current
  ID only, before payload use), exact-replace preference clearing
  (theme wholly, migrated activity keys only), WAL sidecars in
  pre-import backup.

## Remaining HOLD conditions

1. **Bridge sequence**: ship bridge + export UI under OLD
   `com.pathogenguide.app` first and let it reach users before any
   `com.omnipath.app` distribution. Not done; this branch cannot be
   that release.
4. **emulator-smoke** still launches
   `com.pathogenguide.app/.MainActivity` (verified in branch tree at
   f994aed5) — must become `com.omnipath.app/.core.MainActivity` at
   merge (workflows permission), or smoke CI breaks.

## Rebase need

Branch is 2 ahead / 2 behind main `9515c435`. Main gained Phase 4
fixes (`d2e29227`) and landscape/portrait (`9515c435`) since branch
base `6f0c0807`. Branch manifest still carries the portrait lock —
rebase must drop it (Ahmed: both orientations). Overlap risk in
MainActivity/Tabs with Phase 4 hunks; re-QA rebased head + CI green
before merge.

## Minor / non-blocking

- Cancelling the import picker after tapping "Import bundle" marks the
  first-run prompt done; import remains in Settings, acceptable.
- "Nothing was changed" failure message assumes validation-before-write
  (true for malformed/corrupt/foreign bundles, the realistic cases).

— Soi Fon, Critic/QA
