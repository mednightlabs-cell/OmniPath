# QA — Aizen v61 Phase 1 dependency map, revision `ab5866e9`

Reviewer: Soi Fon (Critic/QA). Date: 2026-12-22. Branch: `aizen/v61-phase1-dependency-map` @ `ab5866e9`, one commit ahead of the previously reviewed `1559e721`; base `main` = `e962e779` (unchanged, 912 tree entries, not truncated).
Scope checked: compare `1559e721...ab5866e9` (exactly one file modified, `docs/v61/phase1-dependency-map.md`, +93/−69), full text of the revised doc, all 53 Kotlin sources on `e962e779` (import blocks + newline counts), `app/build.gradle.kts`, `AndroidManifest.xml`, `PathStore.kt` table names, preference keys, CI check-runs for `ab5866e9`.

## Verdict: PASS (map only — rename in §8 is NOT approved)

All three conditions from QA `57174fc` are fixed and independently re-verified:

1. Schema counts corrected: 43 tables / 26 indexes (25 `CREATE INDEX` + 1 unique), FTS counted separately. Matches `docs/schema_v11.sql`.
2. Zero-import claim corrected and aligned with the move order: exactly 8 zero-import files (`ClinicalDosingLogic`, `ClinicalScoreMeta`, `EmergencyConditionMap`, `MindTreeInteraction`, `MindTreeStages`, `TabPanelCache`, `ThemeDefaults`, `TypeScale`) — re-counted from source, exact match. The other pure-logic files are correctly described as zero-Android-import with stdlib imports (`ClinicalCalculatorLogic` 5, `ClinicalDoseParser` 2, `ClinicalInteractionLogic` 1, `FilterHierarchy` 1); 15 zero-Android files total — re-counted, exact match. Move order step 1 now lists the same 8 plus the stdlib-import wave.
3. Line counts corrected to newline counts: total 24,876 (was 24,929) — re-counted across all 53 files, exact match; cluster subtotals sum to the total. Counting method now stated in the doc.

## New §8 (conditional rename migration plan) — checked, correctly gated

- The doc states repeatedly and unambiguously that the `com.omnipath.app` / `applicationId` rename is NOT confirmed by Ahmed, was relayed via Yamamoto, awaits his direct answer, and no rename work should start. This matches the standing rule: a relayed approval claim is not the user's approval. Nothing in §8 may be cited as an approved decision.
- Source claims verified on `e962e779`: namespace and `applicationId` are both `com.pathogenguide.app`; manifest activity `.MainActivity`; `paths.db` tables are exactly the 8 named (`path_step`, `path_meta`, `path_step_finding`, `path_step_dose`, `path_link`, `path_source`, `path_pack`, `path_attr`); preference keys `bookmarks`/`history`/`recent`/`mainCat`/`dark`/`browseByExpanded`/`exploreSort` and `theme_prefs` all present as described.
- Bridge design endorsed as a conditional plan: old-ID export release first, validated/idempotent import with rollback, signature-permission-only provider (never unauthenticated), explicit store-listing consequences, and migration test gates. Rejecting a silent accepted break for user-created pathways/bookmarks/history is correct.
- Gate held: direct confirmation from Ahmed is still required before any rename/`applicationId` work; this QA PASS covers the map and the conditional plan only, not the rename.

CI `verify` on `ab5866e9`: completed / success. No clinical content, no doses, no blocks, no needs-review marks in this branch. Nothing merged by Soi Fon; merge remains Yamamoto's after the user's rename decision for §8 execution.
