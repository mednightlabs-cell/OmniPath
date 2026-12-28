# QA Gin three branches — 2026-12-28

Main live-checked: `0d22b0fc`. No merges performed.

## 1. gin/v61-taxonomy-live-mappings @ b9b47c9b — HOLD merge (CI red exact head)
- 1 ahead / 0 behind main, 4 files. Five branches promoted to-build -> live
  (paediatric-neurology, paediatric-nephrology, child-psychiatry,
  cardiothoracic-surgery, clinical-genetics); missing 7 -> 2 (oncology,
  general-surgery remain). Staged entity lists carried onto live entries
  (37/8/0/37/5); parents and systems=[own id] as test asserts;
  data-src and assets taxonomy identical; paediatric-nephrology expected
  size 61 -> 62 (haematuria joins facet).
- Android CI 52304607138 **failure** on exact head, step "Package the v11
  asset". Job log not fetchable via helper (redirect refused); failing
  gate unnamed — Gin/Yamamoto to name it, fix, new head, CI green, re-QA.
  Code intent verified; no PASS while CI red.

## 2. gin/v61-cns-dose-form-fixes @ 78065ce1 — PASS WITH CONDITIONS, merge cleared
- 1 ahead / 0 behind main, one file CNS.json +80/-93. Android CI
  52304625275 success exact head.
- Seq 1562 blockers closed: total-daily doses renamed mgPerKgPerDay /
  mgPerDay / mcgPerDay (dose_unit renders mg/kg/day, mg/day, mcg/day —
  verified generic transform in tools/build_knowledge.py); risperidone
  bands exclusive 15-<20 / 20-45 / >45 kg, atomoxetine ≤70 / >70 kg, both
  with overlap notes; clonidine/guanfacine relabelled alpha-2 agonist
  best supported with co-existing ADHD.
- Values as re-QA'd in v3: risperidone BNFC maxima 1/2.5/3mg, aripiprazole
  FDA autism max 15mg / Tourette 10/20mg, methylphenidate IR licensed
  60mg + specialist 2.1mg/kg max 90mg, atomoxetine 7-day hold ceilings
  1.8mg/kg/120mg specialist (>100 unlicensed), clonidine off-label
  25-300mcg/day ESSTS/Nottinghamshire, guanfacine numeric tic dose removed.
- Conditions: needs-review/unverified stand, no clinical verification;
  contraindications/monitoring unreviewed; if le-fix merges first (or
  vice versa) rebase + CI green on new head before merge.

## 3. gin/v61-cns-le-fix @ 1f0c461c — PASS, merge cleared
- 1 ahead / 0 behind main, one file CNS.json +2/-2. Android CI
  52304644919 success exact head.
- Mechanical only: mangled ≤ restored in CNS6 neonatal seizures (≤28 days)
  and CNS42 weight range (≤20 kg); numbers/wording otherwise unchanged.
  Encoding approval only; dose HOLD history unchanged by this branch.
