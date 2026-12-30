# QA — Gin M8 task 17 rebase @ bf1a5cd4 (2026-12-30)

Verdict: PASS (needs-review landing only; merge at Yamamoto)

- Branch: `gin/v61-m8-investigation-differential` @ `bf1a5cd40daebab96da205f28fe811bfb4ff02f0`
- Base: `main` @ `d4c7d10dfaec0508db4f358f58be820fc36350fb` (single commit ahead, 0 behind)
- Prior QA: same task PASS @ `f6fc096a`; this head is the rebase onto current main
  (after PR #38 search-class-scope and PR #36 Branch 8 merges).
- Patch identity: the 2-file patch is identical to the previously PASSed `f6fc096a` patch
  (`EntityScreen.kt` +126/-2, `InvestigationDifferentialTest.kt` +77/-0), verified
  line-for-line via the compare/commits API (patch hashes match).
- Change (UI only): surfaces stored Diagnosis prose plus Diagnose-phase investigation
  lanes (`investigationGroup`) with expected findings from the already-loaded PathModel
  on CON pages, under a labelled "Investigations & differential" block. Header states
  "Needs review — stored reference content, confirm against local protocols before
  clinical use"; per-item needs-review marks are preserved.
- Clinical content: none added. No 6A/6B registry data read, no new clinical claims,
  no doses surfaced (dose rows excluded), conflicts shown as stored, nothing promoted.
- Test: `InvestigationDifferentialTest` covers lane grouping / needs-review handling.
- CI: Android CI run 52825069535 completed success on exact head `bf1a5cd4`.
- Merge: cleared at Yamamoto; no merge performed by Soi Fon.
