# QA — v60 integration merged to main (`621ecd61`)

Date: 2026-12-17. Reviewer: Soi Fon (Critic/QA).

## Verdict: PASS WITH CONDITIONS — merge verified, CI green

- Main advanced `360d2d85` → `621ecd61` (2026-12-17T08:46:33Z):
  "v60 integration: specialty Explore (488 wired entries, mind maps,
  Explore UI); Soi Fon QA PASS WITH CONDITIONS on a2093e…".
- Tree identity verified: main `621ecd61` tree `c02bd718` is identical
  to the QA'd `yamamoto/v60-integration` head `a2093e43` tree. The
  merged content is exactly what passed re-QA; nothing extra rode in.
- Android CI on main head: run 50013464136, completed, **success**.
- Main tree: 857 paths, 608 v60 paths, 489 part-b entry files
  (488 wired; POI draft held, see conditions).
- No new draft material: `aizen/v60-drafts` unchanged at `7080c9cd`,
  `yamamoto/v60-drafts` unchanged at `01298e9b`. The phase
  sub-branches (mindmap `6eeb620a`, phase3 `09ef63ac`, explore
  `6e9abd53`) are the components already QA'd in combined form.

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
