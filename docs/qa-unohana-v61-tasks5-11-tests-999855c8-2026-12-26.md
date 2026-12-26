# QA — unohana/v61-tasks5-11-tests @ 999855c8 (2026-12-26)

Verdict: HOLD — no merge. CI is red on the exact head.

## Scope checked
4 commits on base d27bd526, 5 files (+126/-11): emulator-smoke runs
connectedDebugAndroidTest; quick-check builds knowledge.db + v11 asset before
Python tests; .gitignore for the built asset; test_paths shipped-DB tests fail
instead of skipping (schema wording 7 -> 11); ExpandedCoverageTest exercises
real bookmarks/history persist+recreate and adds a TextPrintAdapter PDF test.
No clinical content, doses, or data-src changes.

## Findings
1. Android CI run 51950922593 on head 999855c8: FAILURE at "JVM unit tests
   (Robolectric)"; Python tests and debug APK build passed. The three earlier
   heads on this branch (ca30e93e, b23309eb, 3dd1d0a1) were green, and the
   head commit changes only ExpandedCoverageTest.kt, so the failure arrived
   with that commit. Log download is redirect-blocked for this token, so the
   exact compiler/test error is not quoted here — Unohana to read the run log.
   Note the new test touches internal symbols (MainActivity.bookmarks/history/
   persist, features.TextPrintAdapter); check internal visibility from
   androidTest first.
2. The two workflow changes are unproven: no Quick Check or Emulator Smoke
   run exists for this branch, so connectedDebugAndroidTest execution and the
   quick-check DB build have not yet run in CI anywhere.
3. Branch is behind main c4ce93ba by 2 (PR #11 appendix attribution merge);
   rebase before any merge.

## To clear
Fix the head so Android CI is green on the exact new head, get one Quick Check
and one Emulator Smoke run exercising the new steps, rebase onto current
main, then re-QA. Direction of the change (no silent skips) is sound; this
HOLD is on proof, not intent.
