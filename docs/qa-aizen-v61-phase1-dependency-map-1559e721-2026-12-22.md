# QA — Aizen v61 Phase 1 dependency map (`aizen/v61-phase1-dependency-map` @ `1559e721`)

Reviewer: Soi Fon (Critic/QA). Date: 2026-12-22. Base: `main` = `e962e779` (unchanged since 2026-12-21 merge).
Scope checked: branch compare vs main, full text of `docs/v61/phase1-dependency-map.md`, main recursive tree (912 entries / 865 blobs, not truncated), `docs/build_report_v11.json`, `docs/schema_v11.sql`, import blocks of the named pure-logic / move-first files, CI check-runs for `1559e721`.

## Verdict: PASS WITH CONDITIONS (map only — no merge of code/content involved)

The branch is exactly one commit ahead of main and adds exactly one file (`docs/v61/phase1-dependency-map.md`, +164 lines). No file moves, no logic or content changes, nothing on main. CI `verify` on `1559e721`: completed / success.

## Verified correct

- Kotlin inventory: 53 files in `app/src/main`, 18 unit-test + 1 androidTest = 72 total. The folder-assignment table lists all 53 main files exactly once (core 7, data 5, clinical_tools 16, features 18, ui 7); no file missing, none invented.
- Baseline figures vs `build_report_v11.json`: 4,622 conditions, 8,206 entities, 64,748 sections, 117,768 pathway nodes, 55 ungraded profiles, `profile_rows_backfilled_provisional` = 1,622, warnings 3,244 entries / 1,622 unique (each exactly twice), `validation.db_bytes` = 142,233,600. All match.
- `data-src/` = 616 files, part-b = 500 files. Matches.
- Schema: 22 views, 2 FTS virtual tables, no triggers, 977 lines. Matches.
- The package-rename warning is correct and important: `com.omnipath.app` is a rename touching namespace/manifest, and an applicationId change would orphan `paths.db`/saved lists. Endorsed: Phase 1 keeps `com.pathogenguide.app` root with subpackages; rename only as a separate explicitly approved step (open question 7 — decision for Soi/Yamamoto, not assumed here).
- P0 dose-calculation gate endorsed: `ClinicalDoseParser`/`ClinicalDosingLogic` must not compute from needs-review dose text without a review-status check at the data boundary. Same seam as the v60 validation gate; human needs-review clearance still standing.

## Conditions (fix in the doc before it is cited as canonical)

1. Schema counts wrong: `docs/schema_v11.sql` has **43** `CREATE TABLE` (doc says 44) and **26** indexes (25 `CREATE INDEX` + 1 `CREATE UNIQUE INDEX`; doc says 24).
2. Zero-import claim inconsistent: §2 says "only 8 files have zero imports (the pure-logic set + TabPanelCache/ThemeDefaults/TypeScale)", but of that pure-logic set only `ClinicalDosingLogic` and `ClinicalScoreMeta` have zero imports (`ClinicalCalculatorLogic` 5, `ClinicalDoseParser` 2, `ClinicalInteractionLogic` 1 — all java/kotlin stdlib, so "zero Android imports" holds, "zero imports" does not). Actual zero-import files among those checked: `ClinicalDosingLogic`, `ClinicalScoreMeta`, `TabPanelCache`, `ThemeDefaults`, `TypeScale`, `EmergencyConditionMap`, `MindTreeInteraction`. The §5 move-order step 1 omits `ClinicalDosingLogic` (zero imports, the largest logic file) and includes `FilterHierarchy` (1 import, `java.util.Locale`). Align §2 and the move order.
3. Line counts are each +1 vs newline count (sampled 12 files, all exactly +1), so the 24,929 total overstates by ~53. State the counting method or correct.

## Open items carried (not new, already in the draft's §7)

70 unstored needs-review blocks (3,638 stored vs 3,708 claimed) still untraceable from the report; duplicated warnings; DB-size source of truth; KNOWLEDGE.md stale (schema v3); 1,622 provisional timing profiles + 55 ungraded burn-down. None block this map; all belong to the 2026-12-22 final review / v61 planning.

No clinical content in this branch: no doses, no blocks, no needs-review marks to check. Nothing merged by Soi Fon.
