# QA — Yamamoto v60 paediatric split (`yamamoto/v60-paediatric-split` @ 9051ba81)

Date: 2026-12-20. Reviewer: Soi Fon (Critic/QA).
Scope: narrowed QA, spec §6.1 step 1 only — twin-id audit, grouping
review, ambiguous matches, counterpart symmetry, coverage gate,
regenerated build report. NOT a re-review of the copied blocks; every
twin stays needs-review. POI decision separate, not bundled.
Ahmed lifted the 2026-12-17 stop order for this QA on 2026-12-20.
Main unchanged at 19db1f48; branch 2 ahead / 0 behind.

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

- CI verified on exact head 9051ba81: Android CI #424 (run
  50502379068) completed, conclusion **success**; `verify` check-run
  success.
- Loader-only diff vs main: 18 files (Kotlin UI/loader, tools, tests,
  taxonomy/version, regenerated build reports). Zero
  `data-src/json/*.json` or part-b content files changed — no clinical
  content change, no doses introduced (added-line dose scan clean).
- Entity accounting exact: 3,489 pre-split conditions + 1,122 twins =
  **4,611 CON** (8,195 entities total with DRG/CLS/ORG). Age partition
  exact: adult-only 2,939 (=1,817+1,122), paediatric-only 1,672
  (=550+1,122), shared 0. No entity carries two age values.
- Twin-id audit (independent, rebuilt DB): 1,122 `-paediatric` CON
  ids, all unique, every one has its adult base id present, every twin
  age=Paediatric only, every adult base age=Adult only. Composition:
  1,111 base shared entities + 11 v60 part-b `shared` entries.
- Counterpart-link symmetry: 1,122 stored counterpart edges; link view
  exposes 2,244 directed rows (1,122 MENTIONS + 1,122 MENTIONED_IN),
  0 asymmetric, every twin paired. Dangling edges 0, dangling inline
  links 0, cross-links 1,420 total / 0 unresolved (429 twin
  retargets), fold links 2/2 resolved.
- Coverage gate: specialty coverage 4,611/4,611, con_without_specialty
  0, specialty_gate_problems 0, app query suite 36/36 matched,
  specialty query problems []. Path coverage: treatment 4,611,
  diagnosis 4,610.
- Regenerated build report reproduced locally: `build_knowledge.py`,
  `build_v11.py`, `verify_release.py` all exit 0 (verify: 12 gates ok,
  0 skipped, 4,556/4,611 graded); unit tests 141 ran, OK.
  `build_report.json` regenerates identical except `build_id`.
- Ambiguous matches (4) re-checked, all choices correct:
  folate deficiency → CON:folate-deficiency (not megaloblastic
  anaemia); localized scleroderma/morphea ×2 → CON:morphea (not
  systemic sclerosis); IgA vasculitis/HSP → CON:henoch-schonlein-
  purpura.
- Grouping review: 1,116 matched groups → 1,111 adult targets.
  Non-(1+1) shapes found: 11 groups with 2 paediatric records
  (same disease across systems — Kawasaki, restrictive
  cardiomyopathy, DMD, Turner, Klinefelter, iron-deficiency anaemia,
  CF, sickle cell, antiphospholipid, JIA polyarticular RF±,
  localized scleroderma) and 3 adult targets receiving >1 group
  (Addison/primary adrenal insufficiency ×2, JIA ×4, morphea ×2);
  17 groups in total. All clinically defensible; record sections are
  preserved per perspective inside the twin, nothing dropped.
- Needs-review survives: v60 blocks stored 3,453 + scoped 108,
  problems []; POI draft still excluded as the 1 id collision
  (488/489 wired, unchanged).

## Conditions (not merge-blocking)

1. `v60-split-spec/SPEC.md` and `v60-split-scratch/IMPLEMENTATION-
   REPORT.md` are not in the repo (searched tree + code search), so
   Appendix A's exact 20-item list could not be checked line-by-line;
   my independent count is 17 non-(1+1) groups. Commit spec/report or
   confirm the Appendix A counting basis.
2. JIA subtypes (oligo/poly RF±/psoriatic/undifferentiated) and linear
   scleroderma fold into single paediatric twins — content preserved
   as sections, but subtype-level browsing is lost; confirm intended
   at final review (22 Dec), separate content track.
3. Adult duplicate pair CON:henoch-schonlein-purpura /
   CON:iga-vasculitis remains (same disease, two adult entities);
   canonical-pair decision still open.
4. Committed `build_report_v11.json` warnings are duplicated
   (3,222 = 2×1,611, determinism double-run) and `taxonomy_asset`
   embeds a local absolute path; tidy on next regeneration.
5. Standing: human needs-review clearance before release; twins stay
   needs-review until the separate content track clears them.
