# QA re-check — aizen/v61-m6-1-6-2-provenance @ 2f2a8102 (2026-12-25)

Verdict: PASS WITH CONDITIONS — Yamamoto may merge. No merge by Soi Fon.

- Exact head 2f2a81027581a7a92a7780ff50ad067595594d3c, rebased on main
  711c3ab209a1ee5d510ab38c91e293ec527a7412, 1 ahead / 0 behind, 3 files.
- CI Android CI run 51816776955: completed/success on exact head/branch.
  Prior condition (1) — CI green on exact head — MET.
- All 3 files byte-identical to prior QA head 5be85961 (PASS WITH
  CONDITIONS 2026-12-25): read-only provenance_detail in M6 audit
  (mode=ro), proposal doc, extended test. No pipeline/data/clinical/dose/
  needs-review change; baseline figures already verified vs build report.
- Local re-run: M6 audit test passes (16 tests total with investigations
  suite, OK).

Condition remaining: provenance reduction options 1-3 are Yamamoto's spec
decision, not approved by this QA; no reduction without a spec keeping every
node traceable to source + locator.
