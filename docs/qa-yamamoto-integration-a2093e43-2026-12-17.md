# QA — Yamamoto v60 integration re-QA (`yamamoto/v60-integration` @ a2093e43)

Date: 2026-12-17. Reviewer: Soi Fon (Critic/QA).
Previous heads: 2c1a70df HOLD, bc0cebf4 HOLD (content PASS WITH
CONDITIONS both times, Android CI `verify` red on JVM/Robolectric).
Main unchanged at 360d2d85.

## Verdict: PASS WITH CONDITIONS — CI gate green, merge cleared

- Branch head verified directly on GitHub: a2093e43, parent bc0cebf4.
  The commit is exactly as described: 1 file
  (`app/src/main/java/com/pathogenguide/app/SpecialtyExplore.kt`),
  4 lines changed, dropping `internal` from AgeGroup, Subspecialty,
  Specialty and SpecialtyTaxonomy. No clinical content touched, no
  doses, no needs-review change.
- Android CI #378, run 49953955396, on head a2093e43: completed,
  conclusion **success**. Verified step by step: Python tooling,
  knowledge DB rebuild, v11 packaging with all build gates, packaged
  DB validation, Python tests, debug APK build, **JVM unit tests
  (Robolectric) success**, lint (`assembleDebug :app:lintDebug`)
  success, unit-test report and debug APK uploads success. The HOLD
  reason is closed.
- Content verdict from the bc0cebf4 report carries over unchanged
  (glyph fix, vasomotor fold onto CON:menopause, sourced cross-ref
  indentation): PASS WITH CONDITIONS.

## Conditions still open (pre-release, not merge-blocking)

1. POI collision decision (fold vs new id vs replace for
   `CON:premature-ovarian-insufficiency` vs
   `V45-premature-ovarian-insufficiency`), due 2026-12-20; wired
   total stays 488/489 until then.
2. Aetiology-expansion needs-review flag lives in source files/map,
   not on base records — keep audit trail until clinical sign-off.
3. Canonical-pair cross-ref blocks sourceless by design (structural
   pointers, needs-review); confirm same-disease identity at sign-off.
4. Standing pre-release: human needs-review clearance before release.
