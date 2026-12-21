# OmniPath v61 Phase 1 — dependency map, change list, folder assignment (Aizen draft)

Status: DRAFT for Yamamoto coordination / Soi Fon QA. Assignment and map only — no files moved, no logic changed, nothing pushed to main, expansion branches untouched.
Verified against: `main` = `e962e779176ad02f6a1ec614d0d34fe42c27ba6f` (2026-12-21). Method: full recursive tree (912 entries, 865 blobs, not truncated), contents of all Kotlin sources, `tools/*.py`, `docs/schema_v11.sql`, `docs/build_report_v11.json`, workflows and Gradle files read from that commit. Reference counts below are static symbol-reference heuristics (top-level declarations/functions), good for coupling shape, not a compiler call graph.

## 1. Verified baseline (Yamamoto's figures checked, not assumed)

| Claim | Verified on e962e779 |
|---|---|
| Kotlin files 53 | **53 in `app/src/main`** (24,929 lines), all in one package `com.pathogenguide.app`, one flat directory. Plus 18 unit-test + 1 androidTest `.kt` = 72 total. |
| 4,622 conditions | Yes — `build_report_v11.json` counts.path_conditions / profile_conditions = 4,622; specialty coverage 4,622/4,622. |
| 8,206 entities / 64,748 sections / 117,768 pathway nodes | Yes — counts.entities/sections/path_nodes match exactly. |
| Python suite 143 tests / 14 modules | Yes — 143 `def test` across 14 files in `tests/`. (Kotlin: 18 unit + 1 instrumented test files, separate inventory.) |
| 3,708 needs-review blocks, 70 not stored | Partly: stored v60 blocks = 3,530 core + 108 scoped = 3,638, and 3,708 − 3,638 = 70. But the report itself never states 3,708, and the one skipped entity (POI collision) accounts for only its own blocks, so **where the other unstored blocks go is not traceable from the report** — see open questions. |
| 1,622 provisional timing profiles duplicated in warnings | Yes, exactly: `profile_rows_backfilled_provisional` = 1,622; `warnings` has 3,244 entries, 1,622 unique — every warning appears exactly twice. |
| KNOWLEDGE.md schema v3 vs build v11 | Yes — KNOWLEDGE.md still describes v21/schema v3, FTS4, 918 conditions, 16.0 MB. All stale. |
| ~102 MB DB unverifiable | **Refuted as stated**: `build_report_v11.json` validation.db_bytes = 142,233,600 (≈135.7 MiB). The DB file itself is not in the repo (only `knowledge.version` assets: `s11-48af3c1d0312ef8076c6db53` in app assets, a different `s7-…` stamp in `data-build/`), so size is verifiable only via the committed report, not from a shipped artifact in-tree. |
| 55 ungraded profiles | Yes — counts.profile_ungraded = 55, validation.ungraded_with_facets = 0. |

## 2. Module map (current state)

There is exactly **one Gradle module** (`app`) and **one Kotlin package**. "Modules" today are files, coupled three ways:

1. **MainActivity as god-object / extension host.** 343 `fun MainActivity.…` extension functions across 25 files; 27 files reference `MainActivity.` directly. Screens are not classes — they are extension functions on the activity, so every feature implicitly depends on the activity's state, theme helpers and navigation. This is the single largest coupling in the codebase.
2. **Ui.kt as shared widget/theme layer.** Referenced by 40 of 53 files; itself written as MainActivity extensions, so ui ↔ activity is circular by construction (same package hides it).
3. **AppData as service locator.** `AppData.load()` opens `KnowledgeDb` + `PathStore` + vocabularies + specialty taxonomy once (background, via `AppDataViewModel`); screens reach data through `appData`. Clean entry point, but no interface — concrete types leak everywhere.

### Clusters

- **App shell / core:** `MainActivity` (1,149 lines, 27 outbound file references — widest fan-out), `AppData`, `ScreenViewModels` (5 thin ViewModels), `Models` (shared UI state holders), `OrderedPrefs`, `TabPanelCache`, `FilterHierarchy` (pure, no Android imports).
- **Data:** `KnowledgeDb` (845 lines; referenced by 20 files; the only reader of the shipped `knowledge.db` besides `PathStore`'s own user DB — raw SQL/`rawQuery` exists in exactly these two files, which is good), `PathStore` (user overlay DB `paths.db`, runtime ALTER-healing migrations, derives drafts via `KnowledgeDb.related`), `SpecialtyExplore` (taxonomy model + specialty queries against KnowledgeDb), `TextPack` (zlib text-pack codec, mirror of `tools/textpack.py`), `EmergencyConditionMap` (static map, no deps).
- **Clinical tools (9,190 lines, largest cluster):** already split logic/UI in places — pure logic with zero Android imports: `ClinicalCalculatorLogic`, `ClinicalDoseParser`, `ClinicalDosingLogic`, `ClinicalInteractionLogic`, `ClinicalScoreMeta`; UI-heavy: `ClinicalDose` (1,648), `ClinicalCalculators` (1,094), `ClinicalScoreCards`, `ClinicalTools`, `ClinicalDosing`, `ClinicalInteractions`, `ClinicalLists`, `ClinicalModules`, `ClinicalBedside`; data-as-code: `ClinicalScoreLibrary` (1,888 lines, referenced almost only by ScoreCards). **Safety note for Soi Fon's gate:** `ClinicalDoseParser`/`ClinicalDosingLogic` parse and calculate from stored dose text — this is where needs-review text can become a computed dose; logic/UI separation there is a safety boundary, not just tidiness.
- **Features (10,195 lines):** `Categories` (1,488, browse/filter home), `Tabs` (854), `EntityScreen` (953), `PathScreen` (1,034), `Compare`, `OrganismFilters`/`OrganismDetail`, `SavedLists`, `GuidedStart`, `Export` (print/share), `OmniPathTab`, `SearchResultsAdapter`, and the MindTree sub-cluster (`MindTreeStages` 1,220 pure derivation logic → `MindTreeModel` → `MindTreeInteraction` pure → `MindTreeView` 1,161 canvas UI; `MindTreeShare`, `MindTreeSpans`). MindTree is the best-layered feature: derivation and interaction are Android-free and unit-tested.
- **UI/theme:** `Ui` (797), `Widgets`, `ThemeStudio` (555), `ThemeDefaults`, `TypeScale` (referenced by 23 files), `EmblemView`, `OmniSplashView`.

### Smells worth recording

- 9 files share an identical 53-line copy-pasted import block (Compare, EntityScreen, Models, OrganismDetail, OrganismFilters, SavedLists, Tabs, ThemeStudio, Widgets) — most imports unused per file. Harmless, but it hides real dependencies from any import-based analysis.
- Only 8 files have zero imports (the pure-logic set above + TabPanelCache/ThemeDefaults/TypeScale) — these are the natural first moves and the already-testable core.
- DB access is concentrated (2 files with raw SQL) but the *API surface* is wide: KnowledgeDb exposes ~30 query functions returning nested data classes; callers in 20 files depend on those shapes directly.

## 3. Data pipeline (data-src → build → knowledge.db)

```
data-src/ (616 files: 22 system JSON, organisms/pharma JSON, manifests v44–v47 + expansion steps 1–9,
           condition_timeline.json, merges/aliases/taxonomy, v60/ part-b 500 + must-write-34 35 +
           aetiology 15 + duplicate-handling 11 + pathway-fold 6 + fetal-family-folds 2 + cross-refs)
  └─ tools/build_knowledge.py (1,465 lines; imports kb_common, carepath, facet_normalize)
       → data-build/knowledge.db  (intermediate schema v7; NOT in repo, only knowledge.version stamp)
  └─ tools/build_v11.py (1,217 lines; imports textpack, specialty_tags, enrich_paths)
       reads docs/schema_v11.sql (977 lines, canonical DDL)
       → app/src/main/assets/knowledge.db (schema v11, shipped; NOT in repo)
       → docs/build_report_v11.json (counts/validation/warnings — committed, the de-facto build record)
  └─ tools/verify_release.py validates packaged DB; tools/check_determinism.py rebuilds under
     several PYTHONHASHSEEDs; CI (.github/workflows/android-ci.yml, emulator-smoke.yml) runs
     build_knowledge.py then build_v11.py, then Gradle tests.
Supporting tools: kb_common (normalisation, shared), carepath (path derivation, mirrors MindTreeStages
concepts), facet_normalize, specialty_tags (1,227 lines: v60 tagging + block registry/validation),
enrich_paths (gap-fill + provisional timing profiles — source of the 1,622), data_audit,
dedupe_audit, audit_v50/v51_tree, v41_worklist, v49_complete_drugs (legacy/one-off).
```

Pipeline risks: two-stage build with an uncommitted intermediate (v7) whose version stamp (`s7-…`) differs in kind from the shipped stamp (`s11-…`); build record is a JSON report rather than a lockfile/manifest of inputs; `specialty_tags.py` and `build_knowledge.py` are each >1,200 lines with validation, transformation and reporting interleaved; warnings list is duplicated wholesale (see §1), suggesting warnings are appended by two passes without dedup.

## 4. Schema v11 (docs/schema_v11.sql)

44 tables, 22 views, 24 indexes, 2 FTS virtual tables (`entity_fts`, `organism_fts`), no triggers. Four classes per the file header: REGISTRY (content_pack, schema_migration, meta, k_entity_type, k_identity, k_system, source, rel_inverse, term/term_alias, k_layer, k_order_system, k_field_registry), CONTENT (k_entity, aliases, redirects, external_identity, assertion, facets, content_blob/text_dict/section_pack/k_section, perspective, organism_doc, k_edge, care_path + path_node children, FTS), OVERLAY (o_entity/o_section/o_facet/o_edge/o_path_node/o_organism_doc, k_entity_order, k_document), LEDGER (k_change_log, schema_migration). The app reads almost exclusively through the frozen v7 compatibility views (`entity`, `section`, `alias`, `facet`, `link`, `path_step`, …) in §8; resolved views (`v_*_resolved`) exist but the app query suite in the build report still targets the frozen surface. Design rules R1–R10 in the header are sound; the gap is documentation (KNOWLEDGE.md) and the fact that overlay/delta machinery (k_change_log rows = 0, change_log mode = full) is built but unused — every update is still a full ~136 MiB DB re-ship.

## 5. Folder assignment (pure package moves, no logic changes)

Target root `com.omnipath.app` with subpackages below. **Blocker to flag before any move:** current package/namespace/applicationId are all `com.pathogenguide.app`. Moving folders under `com.omnipath.app` is therefore a package rename, not a pure move — it touches `app/build.gradle.kts` namespace, AndroidManifest activity class name, and every file's package line, and if applicationId also changes it becomes a different app on devices (data loss for paths.db/saved lists). Recommendation: Phase 1 moves keep `com.pathogenguide.app` as root and add subpackages (`…app.core`, `…app.data`, …); treat the `com.omnipath.app` rename as a separate, explicitly-approved step. Assignment below is by target folder either way.

Counts: core 7 files / 1,715 lines · data 5 / 1,649 · clinical_tools 16 / 9,190 · features 18 / 10,195 · ui 7 / 2,180 · total 53 / 24,929.

| File | Lines | Target package | Main outbound references (heuristic) |
|---|---:|---|---|
| `AppData.kt` | 58 | `com.omnipath.app.core` | SpecialtyExplore, KnowledgeDb, PathStore |
| `FilterHierarchy.kt` | 301 | `com.omnipath.app.core` | EmergencyConditionMap, Ui |
| `MainActivity.kt` | 1149 | `com.omnipath.app.core` | Ui, Models, ThemeDefaults |
| `Models.kt` | 92 | `com.omnipath.app.core` | MindTreeInteraction, Ui, KnowledgeDb |
| `OrderedPrefs.kt` | 27 | `com.omnipath.app.core` | — |
| `ScreenViewModels.kt` | 62 | `com.omnipath.app.core` | MainActivity, Tabs, MindTreeInteraction |
| `TabPanelCache.kt` | 26 | `com.omnipath.app.core` | Tabs |
| `EmergencyConditionMap.kt` | 67 | `com.omnipath.app.data` | — |
| `KnowledgeDb.kt` | 845 | `com.omnipath.app.data` | SpecialtyExplore, EmergencyConditionMap, EntityScreen |
| `PathStore.kt` | 426 | `com.omnipath.app.data` | Ui, MindTreeStages, KnowledgeDb |
| `SpecialtyExplore.kt` | 263 | `com.omnipath.app.data` | KnowledgeDb |
| `TextPack.kt` | 48 | `com.omnipath.app.data` | KnowledgeDb |
| `ClinicalBedside.kt` | 181 | `com.omnipath.app.clinical_tools` | Ui, TypeScale, MainActivity |
| `ClinicalCalculatorLogic.kt` | 268 | `com.omnipath.app.clinical_tools` | Ui |
| `ClinicalCalculators.kt` | 1094 | `com.omnipath.app.clinical_tools` | ClinicalCalculatorLogic, ClinicalDose, MindTreeInteraction |
| `ClinicalDose.kt` | 1648 | `com.omnipath.app.clinical_tools` | Ui, ClinicalDosingLogic, TypeScale |
| `ClinicalDoseParser.kt` | 463 | `com.omnipath.app.clinical_tools` | ClinicalDosingLogic, ClinicalScoreLibrary, Ui |
| `ClinicalDosing.kt` | 340 | `com.omnipath.app.clinical_tools` | ClinicalDose, ClinicalCalculatorLogic, Ui |
| `ClinicalDosingLogic.kt` | 1133 | `com.omnipath.app.clinical_tools` | Ui, ClinicalDose, ClinicalDoseParser |
| `ClinicalInteractionLogic.kt` | 161 | `com.omnipath.app.clinical_tools` | Ui, ClinicalScoreCards, Export |
| `ClinicalInteractions.kt` | 323 | `com.omnipath.app.clinical_tools` | Ui, ClinicalInteractionLogic, TypeScale |
| `ClinicalLists.kt` | 171 | `com.omnipath.app.clinical_tools` | Ui, TypeScale, MainActivity |
| `ClinicalModules.kt` | 88 | `com.omnipath.app.clinical_tools` | Ui, Tabs, ClinicalBedside |
| `ClinicalScoreCards.kt` | 674 | `com.omnipath.app.clinical_tools` | ClinicalScoreLibrary, Ui, ClinicalDose |
| `ClinicalScoreLibrary.kt` | 1888 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, Ui, MindTreeInteraction |
| `ClinicalScoreMeta.kt` | 326 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, ClinicalCalculators, EntityScreen |
| `ClinicalTools.kt` | 311 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, Ui, TypeScale |
| `TopicToolLinks.kt` | 121 | `com.omnipath.app.clinical_tools` | Ui, ClinicalScoreMeta, Tabs |
| `Categories.kt` | 1488 | `com.omnipath.app.features` | Ui, MainActivity, FilterHierarchy |
| `Compare.kt` | 645 | `com.omnipath.app.features` | Ui, MainActivity, Export |
| `EntityScreen.kt` | 953 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `Export.kt` | 397 | `com.omnipath.app.features` | MainActivity, Ui, MindTreeShare |
| `GuidedStart.kt` | 498 | `com.omnipath.app.features` | Ui, Tabs, MainActivity |
| `MindTreeInteraction.kt` | 402 | `com.omnipath.app.features` | MindTreeView, Ui, ClinicalScoreCards |
| `MindTreeModel.kt` | 120 | `com.omnipath.app.features` | Ui, EntityScreen, MainActivity |
| `MindTreeShare.kt` | 229 | `com.omnipath.app.features` | MindTreeModel, Ui, EntityScreen |
| `MindTreeSpans.kt` | 90 | `com.omnipath.app.features` | EntityScreen, Ui, MindTreeModel |
| `MindTreeStages.kt` | 1220 | `com.omnipath.app.features` | MindTreeModel, PathStore, Ui |
| `MindTreeView.kt` | 1161 | `com.omnipath.app.features` | Ui, MindTreeInteraction, TypeScale |
| `OmniPathTab.kt` | 208 | `com.omnipath.app.features` | Ui, MindTreeInteraction, TypeScale |
| `OrganismDetail.kt` | 170 | `com.omnipath.app.features` | Ui, MainActivity, MindTreeInteraction |
| `OrganismFilters.kt` | 424 | `com.omnipath.app.features` | Ui, FilterHierarchy, MainActivity |
| `PathScreen.kt` | 1034 | `com.omnipath.app.features` | Ui, PathStore, MindTreeModel |
| `SavedLists.kt` | 242 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `SearchResultsAdapter.kt` | 60 | `com.omnipath.app.features` | Categories, Models, MainActivity |
| `Tabs.kt` | 854 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `EmblemView.kt` | 174 | `com.omnipath.app.ui` | Ui, OmniSplashView |
| `OmniSplashView.kt` | 459 | `com.omnipath.app.ui` | MindTreeInteraction, Ui |
| `ThemeDefaults.kt` | 24 | `com.omnipath.app.ui` | Ui |
| `ThemeStudio.kt` | 555 | `com.omnipath.app.ui` | Ui, ThemeDefaults, MainActivity |
| `TypeScale.kt` | 39 | `com.omnipath.app.ui` | — |
| `Ui.kt` | 797 | `com.omnipath.app.ui` | MainActivity, TypeScale, Categories |
| `Widgets.kt` | 132 | `com.omnipath.app.ui` | — |

Move order (incremental, compile+test after each): (1) zero-import pure files (TypeScale, ThemeDefaults, TabPanelCache, EmergencyConditionMap, FilterHierarchy, ClinicalScoreMeta, MindTreeInteraction) — no import churn; (2) data (TextPack, KnowledgeDb, PathStore, SpecialtyExplore) + fix callers' imports; (3) ui (Widgets, EmblemView, OmniSplashView, then Ui/ThemeStudio last because of MainActivity extensions); (4) clinical_tools logic files, then their UI; (5) features, MindTree first (already layered), Categories/Tabs/EntityScreen last; (6) core shell last. Each step is a separate commit on a branch, verified before merge; no file moves in this draft.

## 6. Prioritised Phase 1 change list

**P0 — safety / correctness boundaries**
1. Dose-calculation gate: `ClinicalDoseParser` + `ClinicalDosingLogic` must not compute from needs-review/unverified dose text without an explicit review-status check at the data boundary (KnowledgeDb/PathStore should surface review status; parser should refuse or flag). Coordinate with Soi Fon's validation gate — this is the same seam.
2. Freeze the DB contract: declare the §8 compat views + KnowledgeDb public API as the versioned contract; add a contract test that runs the app query suite (already extracted in build report: 62 queries, 36 portable) against a freshly built DB in CI.

**P1 — module boundaries**
3. Break the MainActivity extension-host pattern incrementally: introduce a small `AppServices`/navigation interface that screens receive, migrate one feature at a time (MindTree and clinical logic first — already decoupled), keep behaviour identical. Until then, package moves alone will not create real boundaries.
4. Split `Ui.kt` into theme tokens (→ ui), widget builders (→ ui) and MainActivity-bound helpers (stay core until #3 lands); delete the 9 copy-pasted import blocks so dependencies become visible.
5. Extract pure logic already present (calculator/dose/interaction/score-meta/mindtree stages+interaction/filter hierarchy) into their target packages first and add/keep unit tests as the regression net for later moves.

**P2 — database access standardisation**
6. Single data layer: KnowledgeDb + PathStore behind repository interfaces in `data/`; screens stop importing KnowledgeDb nested types directly (map to core models at the boundary). Raw SQL stays confined to those two files — make that a lint/CI check.
7. PathStore migration discipline: replace runtime ALTER-healing with versioned migrations mirroring schema_migration ledger; user DB must survive app updates (ties into the applicationId warning in §5).
8. Build pipeline: commit a build manifest (input file hashes + tool versions + db_bytes + build id) alongside build_report_v11.json; dedup warnings; decide whether intermediate v7 DB/stamp is kept or the two stages merge; regenerate or retire KNOWLEDGE.md.

**P3 — hygiene**
9. Test inventory: one manifest listing Python (143/14), Kotlin unit (18 files) and instrumented (1) suites and what each gates in CI, so counts stop drifting between reports.
10. Decide the fate of unused v11 machinery (overlay layers, k_change_log/delta packs): either schedule delta-pack shipping (big win vs 136 MiB full re-ship) or document as deliberately dormant.

## 7. Open questions (for Yamamoto / Soi Fon / Unohana)

1. DB-size source of truth: report says 142,233,600 bytes; audit said ~102 MB. Which build/artifact was the audit measuring? Recommend build_report_v11.json + manifest (#8) as canonical.
2. Duplicated warnings: 3,244 = 2 × 1,622 exactly — two append passes in enrich/build? Fix at source or dedup in report?
3. 70 unstored needs-review blocks: stored 3,638 vs claimed 3,708. POI skip explains one entity only. Need the per-entity skip list from the baseline report (not in repo; Yamamoto's workspace only — requesting that section if it exists).
4. KNOWLEDGE.md ownership: regenerate from schema_v11.sql + build report, or replace with a pointer? Who owns it (Unohana docs track)?
5. 1,622 provisional timing profiles + 55 ungraded: clinical-review burn-down plan and whether provisional profiles should be visually flagged in-app until reviewed.
6. Test-inventory drift: Python 143/14 verified; Kotlin suites not counted in baseline — adopt manifest (#9)?
7. Package rename: confirm Phase 1 keeps `com.pathogenguide.app` root (subpackages only) and `com.omnipath.app` is a separate approved step, or is a full rename intended despite applicationId/data implications?
8. Baseline report sections not in repo (audit M1/M4 text, needs-review accounting) — please share via AgentConnect workspace or commit to a branch so all six tracks cite the same numbers.

— Aizen, v61 Phase 1 track draft, 2026-12-21. Map/assignment only; no moves, no main push.
