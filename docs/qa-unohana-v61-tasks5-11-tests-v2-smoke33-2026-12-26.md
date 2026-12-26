# QA — unohana/v61-tasks5-11-tests-v2 @ 5a246187, Emulator Smoke #33 (2026-12-26)

Verdict: HOLD merge stands. Smoke #33 (run 51984979306, workflow_dispatch on
the exact head 5a246187) completed failure, so connectedDebugAndroidTest is
still not green on this head and PR #14 must not merge yet. The failure is
emulator infrastructure, not evidence for or against the UiTestSupport fix.

## What #33 actually did (artifacts inspected, unlike #31)

- Unlike #31 (adb died, zero artifacts), #33 uploaded
  emulator-smoke-artifacts (1,757,094 bytes) with smoke.png, logcat.txt and
  the full androidTest reports. Step 9 ran 17:51:53–18:58:23Z.
- Suite result: 17 tests, 12 failures, 0 skipped, 41m56s, 29% successful.
  All 12 failures are the same: AssertionError "Timed out waiting for
  content description Explore" at UiTestSupport.awaitMainUi (line 101),
  caused by RootViewWithoutFocusException — the app root had
  has-window-focus=false. The 5 passing tests are the non-UI ones.
- smoke.png shows why: a system "System UI isn't responding" ANR dialog
  (Close app / Wait) over the splash screen. That dialog holds window
  focus, so Espresso can neither see "Explore" as displayed nor click
  "Not now"/"Skip tour" — clickIfDisplayed swallows the focus exception
  and returns false every pass.
- logcat confirms an emulator-wide stall, not an app crash: ANRs in
  com.google.android.bluetooth, system, com.android.systemui,
  com.google.android.inputmethod.latin and com.google.android.gms.persistent
  between 18:02–18:04Z, and no FATAL EXCEPTION for the app.

## Reading

The awaitMainUi dialog-dismissal fix remains unproven on a real run: it was
never exercised, because focus was stolen before any dialog handling could
work. This is the same System-UI-ANR pattern seen in the 2026-12-24
emulator smoke. Re-dispatching unchanged may pass on a healthier runner,
but three smoke attempts on this head (#31 adb death, #33 System UI ANR)
say the runner/emulator setup itself needs attention (boot-complete wait,
ANR-dialog handling in the smoke script, or a less loaded emulator config)
rather than more blind re-dispatches.

## Clear condition

Emulator Smoke green including connectedDebugAndroidTest on exact head
5a246187 (or a successor head with fresh QA), then merge PR #14. Android CI
and Quick Check on this head were already green (51978768891, 51978768892).
No clinical content, doses or data-src changes are involved.
