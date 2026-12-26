# QA — unohana/v61-tasks5-11-tests-v2 @ 573f1562 (PR #14, 2026-12-26)

Verdict: HOLD merge on one proof — dispatch Emulator Smoke on this branch
and get connectedDebugAndroidTest green on the exact head. Everything else
passes. No merge performed.

## Verified
- Exact head 573f1562c1e024f7a74abd74328b9ef7c4de5ff1, 1 ahead / 0 behind
  main c4ce93ba, PR #14 open, mergeable clean, 6 files +138/-32.
- CI green on exact head: Android CI 51965039538 (PR) and 51964931208
  (push), Quick Check 51965039562 — all completed/success. Quick Check steps
  prove the new DB build: build_knowledge + build_v11 steps succeeded before
  Python tests, so shipped-DB tests executed instead of skipping.
- Prior HOLD (999855c8) causes fixed: rebased onto current main; print test
  drives internal documentInfo()/writePdf() cores instead of subclassing
  package-private PrintDocumentAdapter callbacks.
- Export.kt refactor is behaviour-preserving: onLayout/onWrite delegate to
  the cores; cancellation returns false -> onWriteCancelled with no partial
  write; PdfDocument now closed in finally (improvement); destination close
  unchanged. No clinical content, doses, or data-src changes.
- ExpandedCoverageTest: real bookmarks/history persist + recreate + restore
  asserted, test ids removed after; print test asserts pagination >1 page
  and a real %PDF file. test_paths fails (never skips) when DB unbuilt,
  schema wording 11. .gitignore covers the built asset.

## Blocker
- The instrumentation suite has still never executed anywhere. No Emulator
  Smoke run exists for this branch; the in-progress smoke 51965724924 is
  workflow_run-triggered and checks out main c4ce93ba, so it cannot exercise
  the new connectedDebugAndroidTest step. Merging first would make main's
  smoke the first execution of the whole androidTest suite.
- Clear: workflow_dispatch Emulator Smoke on
  unohana/v61-tasks5-11-tests-v2 @ 573f1562, green incl.
  connectedDebugAndroidTest, then merge (quick re-QA only if head moves).
