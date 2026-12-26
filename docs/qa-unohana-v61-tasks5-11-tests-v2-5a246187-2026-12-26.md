# QA — unohana/v61-tasks5-11-tests-v2 @ 5a246187 (PR #14, 2026-12-26)

Verdict: HOLD merge stands. The smoke fix itself is correct, but Emulator
Smoke #31 (51978851079) on the exact head failed in the emulator/adb layer
before the instrumentation suite ran, so connectedDebugAndroidTest is still
unproven on this head. No merge performed.

## New commit verified
- 5a246187213a, 1 commit on 573f1562, one file:
  app/src/androidTest/java/com/omnipath/app/UiTestSupport.kt (+43/-30).
  PR #14 open, mergeable, 2 ahead / 0 behind main c4ce93ba, 7 files +181/-62.
- Root cause confirmed in main source: MigrationUi.kt:82 shows the
  non-cancelable (line 88) first-run migration prompt with negative button
  "Not now" over the main UI; Tabs.kt TAB_DEFS labels the nav item "Explore".
  The old awaitMainUi only dismissed "Skip tour", so Espresso never saw
  "Explore" displayed — matching smoke 51967478306 (17 tests, 12 UI tests
  timed out on "Explore", artifacts present, script exit 1).
- Fix is sound: every poll pass clicks "Not now" then "Skip tour" if
  displayed before checking the nav bar, repeats after a 750ms grace period,
  and only returns once "Explore" is displayed with no dialog up. A missing
  dialog text is harmless (clickIfDisplayed returns false). Test-only file;
  no clinical content, doses, or data-src changes.

## CI on exact head 5a246187
- Android CI pull_request 51978768891: success. Quick Check 51978768892:
  success.
- Android CI push 51978764511: failure at "JVM unit tests (Robolectric)".
  Same head passed the PR run minutes later, so this reads as a flaky unit
  test, not a defect in this commit — but it should be named if it recurs.
- Emulator Smoke workflow_dispatch 51978851079: failure. Step 9 ran exactly
  15:00 (17:02:02–17:17:02Z) and died with "adb failed with exit code 224";
  zero artifacts uploaded (no smoke.png, logcat.txt, or androidTest reports),
  unlike the previous smoke run. The script never produced its first
  screenshot, so connectedDebugAndroidTest never started: emulator/adb
  infrastructure failure, not a test assertion and not evidence against the
  fix.

## Blocker / clear condition
- Re-dispatch Emulator Smoke on unohana/v61-tasks5-11-tests-v2 @ 5a246187
  (needs an Actions-permission holder) and get connectedDebugAndroidTest
  green on the exact head; then merge (quick re-QA only if the head moves).
  If the re-dispatch also dies in adb with no artifacts, treat the emulator
  runner itself as the blocker, separately from this PR.
