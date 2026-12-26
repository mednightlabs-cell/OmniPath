# OmniPath v61 Phase 1 — dependency map, change list, folder assignment

> **Status addendum (2026-12-24, updated 2026-12-26 on rebase onto main `e2bb12b`, v61 Phase 1 remainder branch).** This map was drafted
> 2026-12-21 against `main` `e962e779` and QA'd by Soi Fon (`57174fc` PASS WITH CONDITIONS,
> conditions fixed; re-QA `e829c43` PASS). Since then, on Ahmed's direct instructions:
> the folder moves and the rename to `com.omnipath.app` (including `applicationId`, with the
> migration bridge) were **confirmed by Ahmed on 2026-12-23, implemented and merged to main**
> (`30a40de`, then emulator-smoke fixes through `b15ee45`). So §7 question 7 and the
> conditional framing of §8 are **superseded — the rename is approved and done**, not pending
> (the body's original "NOT confirmed by Ahmed yet" status line is likewise superseded).
> Distribution status, with both records stated: Yamamoto (Pachat seq896) and Soi Fon
> (seq895) record that Ahmed confirmed new-ID-only on 2026-12-24, "Use the new id
> no old id will be used" — 13:31 CAT that day was Yamamoto's Pachat relay of it
> (seq209), and Soi Fon records Ahmed's direct confirmation as following later that
> day — cancelling the Step A old-ID bridge release, and Soi Fon's
> amended Phase 1 QA (`e9a3654`) withdrew the distribution hold on that basis. Aizen's
> main-chat record contains no such direct confirmation (asked again 2026-12-25 evening,
> no answer recorded), so Aizen does not present it as confirmed to Aizen; Ahmed's direct
> word to Aizen settles the discrepancy. The cancelled Step A release is not reinstated
> as a requirement in the meantime.
> Conditions that remain either way before distribution: a physical-device pass
> (emulator smoke went green on main 2026-12-24, run `51604531836`, but its screenshot
> showed the loading screen behind a system dialog, so home-screen display on a real
> device is unproven) and the store/listing + version decision. Package references below to
> `com.pathogenguide.app` and the flat directory describe the pre-Phase-1 baseline the map
> was verified against. The Phase 1 remainder (this branch): this map lands on main, the
> three largest Kotlin files are split by section, stable clinical-module interfaces are
> established (`ClinicalInterfaces.kt`), and the text-selection highlight follows the theme
> Highlight role. Medical verification is skipped for now per Yamamoto's coordination. Merging this
> structure branch does not itself decide distribution, the old-ID bridge, or a release.


Status: DRAFT for Yamamoto coordination / Soi Fon QA — Soi Fon QA `57174fc` PASS WITH CONDITIONS; her three conditions are fixed in this revision (schema counts, zero-import claim/move order, line-count method). §8 is conditional only: the `com.omnipath.app`/`applicationId` rename is NOT confirmed by Ahmed yet (decision asked 2026-12-22, awaiting his direct answer) and must not be presented or treated as approved. Assignment and map only — no files moved, no logic changed, nothing pushed to main, expansion branches untouched.
Verified against: `main` = `e962e779176ad02f6a1ec614d0d34fe42c27ba6f` (2026-12-21). Method: full recursive tree (912 entries, 865 blobs, not truncated), contents of all Kotlin sources, `tools/*.py`, `docs/schema_v11.sql`, `docs/build_report_v11.json`, workflows and Gradle files read from that commit. Reference counts below are static symbol-reference heuristics (top-level declarations/functions), good for coupling shape, not a compiler call graph. Line counts are newline counts (`wc -l` equivalent) of the file contents at that commit; an earlier revision overstated each Kotlin file by 1 (24,929 vs the correct 24,876) — corrected per Soi Fon QA `57174fc`.

## 1. Verified baseline (Yamamoto's figures checked, not assumed)

| Claim | Verified on e962e779 |
|---|---|
| Kotlin files 53 | **53 in `app/src/main`** (24,876 lines), all in one package `com.pathogenguide.app`, one flat directory. Plus 18 unit-test + 1 androidTest `.kt` = 72 total. |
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

- **App shell / core:** `MainActivity` (1,148 lines, 27 outbound file references — widest fan-out), `AppData`, `ScreenViewModels` (5 thin ViewModels), `Models` (shared UI state holders), `OrderedPrefs`, `TabPanelCache`, `FilterHierarchy` (pure, no Android imports).
- **Data:** `KnowledgeDb` (844 lines; referenced by 20 files; the only reader of the shipped `knowledge.db` besides `PathStore`'s own user DB — raw SQL/`rawQuery` exists in exactly these two files, which is good), `PathStore` (user overlay DB `paths.db`, runtime ALTER-healing migrations, derives drafts via `KnowledgeDb.related`), `SpecialtyExplore` (taxonomy model + specialty queries against KnowledgeDb), `TextPack` (zlib text-pack codec, mirror of `tools/textpack.py`), `EmergencyConditionMap` (static map, no deps).
- **Clinical tools (9,174 lines):** already split logic/UI in places — pure logic with zero Android imports: `ClinicalCalculatorLogic`, `ClinicalDoseParser`, `ClinicalDosingLogic`, `ClinicalInteractionLogic`, `ClinicalScoreMeta`; UI-heavy: `ClinicalDose` (1,647), `ClinicalCalculators` (1,093), `ClinicalScoreCards`, `ClinicalTools`, `ClinicalDosing`, `ClinicalInteractions`, `ClinicalLists`, `ClinicalModules`, `ClinicalBedside`; data-as-code: `ClinicalScoreLibrary` (1,887 lines, referenced almost only by ScoreCards). **Safety note for Soi Fon's gate:** `ClinicalDoseParser`/`ClinicalDosingLogic` parse and calculate from stored dose text — this is where needs-review text can become a computed dose; logic/UI separation there is a safety boundary, not just tidiness.
- **Features (10,177 lines, largest cluster):** `Categories` (1,487, browse/filter home), `Tabs` (853), `EntityScreen` (952), `PathScreen` (1,033), `Compare`, `OrganismFilters`/`OrganismDetail`, `SavedLists`, `GuidedStart`, `Export` (print/share), `OmniPathTab`, `SearchResultsAdapter`, and the MindTree sub-cluster (`MindTreeStages` 1,219 pure derivation logic → `MindTreeModel` → `MindTreeInteraction` pure → `MindTreeView` 1,160 canvas UI; `MindTreeShare`, `MindTreeSpans`). MindTree is the best-layered feature: derivation and interaction are Android-free and unit-tested.
- **UI/theme:** `Ui` (796), `Widgets`, `ThemeStudio` (554), `ThemeDefaults`, `TypeScale` (referenced by 23 files), `EmblemView`, `OmniSplashView`.

### Smells worth recording

- 9 files share an identical 53-line copy-pasted import block (Compare, EntityScreen, Models, OrganismDetail, OrganismFilters, SavedLists, Tabs, ThemeStudio, Widgets) — most imports unused per file. Harmless, but it hides real dependencies from any import-based analysis.
- Exactly 8 files have zero imports at all (verified): `ClinicalDosingLogic`, `ClinicalScoreMeta`, `EmergencyConditionMap`, `MindTreeInteraction`, `MindTreeStages`, `TabPanelCache`, `ThemeDefaults`, `TypeScale` — these are the natural first moves and the already-testable core. The other pure-logic files have zero *Android* imports but a few java/kotlin stdlib imports (`ClinicalCalculatorLogic` 5, `ClinicalDoseParser` 2, `ClinicalInteractionLogic` 1, `FilterHierarchy` 1 — `java.util.Locale`), so they move in the same wave with trivial import fixes. In total 15 files have zero Android imports.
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

43 tables (`CREATE TABLE`), 22 views, 26 indexes (25 `CREATE INDEX` + 1 `CREATE UNIQUE INDEX`), 2 FTS virtual tables (`entity_fts`, `organism_fts`, counted separately from the 43), no triggers. (Corrected per Soi Fon QA `57174fc`; an earlier revision said 44/24.) Four classes per the file header: REGISTRY (content_pack, schema_migration, meta, k_entity_type, k_identity, k_system, source, rel_inverse, term/term_alias, k_layer, k_order_system, k_field_registry), CONTENT (k_entity, aliases, redirects, external_identity, assertion, facets, content_blob/text_dict/section_pack/k_section, perspective, organism_doc, k_edge, care_path + path_node children, FTS), OVERLAY (o_entity/o_section/o_facet/o_edge/o_path_node/o_organism_doc, k_entity_order, k_document), LEDGER (k_change_log, schema_migration). The app reads almost exclusively through the frozen v7 compatibility views (`entity`, `section`, `alias`, `facet`, `link`, `path_step`, …) in the schema file's §8; resolved views (`v_*_resolved`) exist but the app query suite in the build report still targets the frozen surface. Design rules R1–R10 in the header are sound; the gap is documentation (KNOWLEDGE.md) and the fact that overlay/delta machinery (k_change_log rows = 0, change_log mode = full) is built but unused — every update is still a full ~136 MiB DB re-ship.

## 5. Folder assignment (pure package moves, no logic changes)

Target root `com.omnipath.app` with subpackages below. **Blocker to flag before any move:** current package/namespace/applicationId are all `com.pathogenguide.app`. Moving folders under `com.omnipath.app` is therefore a package rename, not a pure move — it touches `app/build.gradle.kts` namespace, AndroidManifest activity class name, and every file's package line, and if applicationId also changes it becomes a different app on devices (data loss for paths.db/saved lists). Recommendation: Phase 1 moves keep `com.pathogenguide.app` as root and add subpackages (`…app.core`, `…app.data`, …); treat the `com.omnipath.app` rename as a separate, explicitly-approved step. Assignment below is by target folder either way.

Counts: core 7 files / 1,708 lines · data 5 / 1,644 · clinical_tools 16 / 9,174 · features 18 / 10,177 · ui 7 / 2,173 · total 53 / 24,876 (newline counts).

| File | Lines | Target package | Main outbound references (heuristic) |
|---|---:|---|---|
| `AppData.kt` | 57 | `com.omnipath.app.core` | SpecialtyExplore, KnowledgeDb, PathStore |
| `FilterHierarchy.kt` | 300 | `com.omnipath.app.core` | EmergencyConditionMap, Ui |
| `MainActivity.kt` | 1148 | `com.omnipath.app.core` | Ui, Models, ThemeDefaults |
| `Models.kt` | 91 | `com.omnipath.app.core` | MindTreeInteraction, Ui, KnowledgeDb |
| `OrderedPrefs.kt` | 26 | `com.omnipath.app.core` | — |
| `ScreenViewModels.kt` | 61 | `com.omnipath.app.core` | MainActivity, Tabs, MindTreeInteraction |
| `TabPanelCache.kt` | 25 | `com.omnipath.app.core` | Tabs |
| `EmergencyConditionMap.kt` | 66 | `com.omnipath.app.data` | — |
| `KnowledgeDb.kt` | 844 | `com.omnipath.app.data` | SpecialtyExplore, EmergencyConditionMap, EntityScreen |
| `PathStore.kt` | 425 | `com.omnipath.app.data` | Ui, MindTreeStages, KnowledgeDb |
| `SpecialtyExplore.kt` | 262 | `com.omnipath.app.data` | KnowledgeDb |
| `TextPack.kt` | 47 | `com.omnipath.app.data` | KnowledgeDb |
| `ClinicalBedside.kt` | 180 | `com.omnipath.app.clinical_tools` | Ui, TypeScale, MainActivity |
| `ClinicalCalculatorLogic.kt` | 267 | `com.omnipath.app.clinical_tools` | Ui |
| `ClinicalCalculators.kt` | 1093 | `com.omnipath.app.clinical_tools` | ClinicalCalculatorLogic, ClinicalDose, MindTreeInteraction |
| `ClinicalDose.kt` | 1647 | `com.omnipath.app.clinical_tools` | Ui, ClinicalDosingLogic, TypeScale |
| `ClinicalDoseParser.kt` | 462 | `com.omnipath.app.clinical_tools` | ClinicalDosingLogic, ClinicalScoreLibrary, Ui |
| `ClinicalDosing.kt` | 339 | `com.omnipath.app.clinical_tools` | ClinicalDose, ClinicalCalculatorLogic, Ui |
| `ClinicalDosingLogic.kt` | 1132 | `com.omnipath.app.clinical_tools` | Ui, ClinicalDose, ClinicalDoseParser |
| `ClinicalInteractionLogic.kt` | 160 | `com.omnipath.app.clinical_tools` | Ui, ClinicalScoreCards, Export |
| `ClinicalInteractions.kt` | 322 | `com.omnipath.app.clinical_tools` | Ui, ClinicalInteractionLogic, TypeScale |
| `ClinicalLists.kt` | 170 | `com.omnipath.app.clinical_tools` | Ui, TypeScale, MainActivity |
| `ClinicalModules.kt` | 87 | `com.omnipath.app.clinical_tools` | Ui, Tabs, ClinicalBedside |
| `ClinicalScoreCards.kt` | 673 | `com.omnipath.app.clinical_tools` | ClinicalScoreLibrary, Ui, ClinicalDose |
| `ClinicalScoreLibrary.kt` | 1887 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, Ui, MindTreeInteraction |
| `ClinicalScoreMeta.kt` | 325 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, ClinicalCalculators, EntityScreen |
| `ClinicalTools.kt` | 310 | `com.omnipath.app.clinical_tools` | ClinicalScoreCards, Ui, TypeScale |
| `TopicToolLinks.kt` | 120 | `com.omnipath.app.clinical_tools` | Ui, ClinicalScoreMeta, Tabs |
| `Categories.kt` | 1487 | `com.omnipath.app.features` | Ui, MainActivity, FilterHierarchy |
| `Compare.kt` | 644 | `com.omnipath.app.features` | Ui, MainActivity, Export |
| `EntityScreen.kt` | 952 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `Export.kt` | 396 | `com.omnipath.app.features` | MainActivity, Ui, MindTreeShare |
| `GuidedStart.kt` | 497 | `com.omnipath.app.features` | Ui, Tabs, MainActivity |
| `MindTreeInteraction.kt` | 401 | `com.omnipath.app.features` | MindTreeView, Ui, ClinicalScoreCards |
| `MindTreeModel.kt` | 119 | `com.omnipath.app.features` | Ui, EntityScreen, MainActivity |
| `MindTreeShare.kt` | 228 | `com.omnipath.app.features` | MindTreeModel, Ui, EntityScreen |
| `MindTreeSpans.kt` | 89 | `com.omnipath.app.features` | EntityScreen, Ui, MindTreeModel |
| `MindTreeStages.kt` | 1219 | `com.omnipath.app.features` | MindTreeModel, PathStore, Ui |
| `MindTreeView.kt` | 1160 | `com.omnipath.app.features` | Ui, MindTreeInteraction, TypeScale |
| `OmniPathTab.kt` | 207 | `com.omnipath.app.features` | Ui, MindTreeInteraction, TypeScale |
| `OrganismDetail.kt` | 169 | `com.omnipath.app.features` | Ui, MainActivity, MindTreeInteraction |
| `OrganismFilters.kt` | 423 | `com.omnipath.app.features` | Ui, FilterHierarchy, MainActivity |
| `PathScreen.kt` | 1033 | `com.omnipath.app.features` | Ui, PathStore, MindTreeModel |
| `SavedLists.kt` | 241 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `SearchResultsAdapter.kt` | 59 | `com.omnipath.app.features` | Categories, Models, MainActivity |
| `Tabs.kt` | 853 | `com.omnipath.app.features` | Ui, MainActivity, TypeScale |
| `EmblemView.kt` | 173 | `com.omnipath.app.ui` | Ui, OmniSplashView |
| `OmniSplashView.kt` | 458 | `com.omnipath.app.ui` | MindTreeInteraction, Ui |
| `ThemeDefaults.kt` | 23 | `com.omnipath.app.ui` | Ui |
| `ThemeStudio.kt` | 554 | `com.omnipath.app.ui` | Ui, ThemeDefaults, MainActivity |
| `TypeScale.kt` | 38 | `com.omnipath.app.ui` | — |
| `Ui.kt` | 796 | `com.omnipath.app.ui` | MainActivity, TypeScale, Categories |
| `Widgets.kt` | 131 | `com.omnipath.app.ui` | — |

Move order (incremental, compile+test after each): (1) the 8 zero-import pure files (TypeScale, ThemeDefaults, TabPanelCache, EmergencyConditionMap, ClinicalScoreMeta, ClinicalDosingLogic, MindTreeInteraction, MindTreeStages) — no import churn; same wave, with one-line stdlib import fixes: FilterHierarchy, ClinicalCalculatorLogic, ClinicalDoseParser, ClinicalInteractionLogic (zero Android imports); (2) data (TextPack, KnowledgeDb, PathStore, SpecialtyExplore) + fix callers' imports; (3) ui (Widgets, EmblemView, OmniSplashView, then Ui/ThemeStudio last because of MainActivity extensions); (4) clinical_tools logic files, then their UI; (5) features, MindTree first (already layered), Categories/Tabs/EntityScreen last; (6) core shell last. Each step is a separate commit on a branch, verified before merge; no file moves in this draft.

## 6. Prioritised Phase 1 change list

**P0 — safety / correctness boundaries**
1. Dose-calculation gate: `ClinicalDoseParser` + `ClinicalDosingLogic` must not compute from needs-review/unverified dose text without an explicit review-status check at the data boundary (KnowledgeDb/PathStore should surface review status; parser should refuse or flag). Coordinate with Soi Fon's validation gate — this is the same seam.
2. Freeze the DB contract: declare the schema §8 compat views + KnowledgeDb public API as the versioned contract; add a contract test that runs the app query suite (already extracted in build report: 62 queries, 36 portable) against a freshly built DB in CI.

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
7. Package rename: Yamamoto relayed 2026-12-22 a possible move to `com.omnipath.app` including the `applicationId`; §8 records the migration bridge that would be required IF Ahmed confirms it. Ahmed has NOT yet confirmed the rename in main chat (decision asked 2026-12-22, awaiting his direct answer), so it is not approved: no rename work should start, and nothing in §8 should be cited as an approved decision. Direct confirmation from Ahmed is required before any `applicationId` change is merged/released, because it creates a new app identity and orphans existing user data without the bridge in §8.
8. Baseline report sections not in repo (audit M1/M4 text, needs-review accounting) — please share via AgentConnect workspace or commit to a branch so all six tracks cite the same numbers.

## 8. Package/`applicationId` rename — conditional migration plan (addendum 2026-12-22; NOT yet approved by Ahmed)

**Conditional recommendation, if Ahmed confirms the rename: build a data-migration path. An explicit accepted break is rejected** — existing users' saved clinical pathways, bookmarks and history are user-created data, and silently orphaning them for a cosmetic identity change is not acceptable when a bridge is feasible.

Yamamoto relayed (AgentConnect, 2026-12-22) a possible rename to `com.omnipath.app` — folder moves under that root, namespace/manifest/package lines change, and `applicationId` moves too. **Ahmed has not yet confirmed this in main chat; the decision was asked on 2026-12-22 and is awaiting his direct answer. Until he confirms, this section is a conditional plan only, not an approved decision, and no rename work should start.** Verified current state on `e962e779`: `app/build.gradle.kts` namespace and `applicationId` are both `com.pathogenguide.app`; manifest activity is `.MainActivity`. A new `applicationId` is a different app on devices and in stores: no in-place update, no access to the old app's private sandbox, and Android backup/device-transfer does not carry data across applicationIds. So the rename is only safe as a two-step bridge, sequenced inside Phase 1:

**User data that must migrate (verified in source):**
- `paths.db` (`PathStore`, `openOrCreateDatabase("paths.db", MODE_PRIVATE)`): tables `path_step`, `path_meta`, `path_step_finding`, `path_step_dose`, `path_link`, `path_source`, `path_pack`, `path_attr`, including the v6 content columns added by runtime ALTER-healing.
- Activity preferences (`getPreferences(0)` in `MainActivity`): ordered lists `bookmarks`, `history`, `recent` (via `OrderedPrefs`, incl. legacy StringSet form), plus `mainCat`, `dark`, `browseByExpanded`, `exploreSort`.
- `theme_prefs` SharedPreferences (`MainActivity.themePrefs`, written by ThemeStudio).
- Not user data, no migration: shipped `knowledge.db` asset and its version stamp (rebuilt/re-shipped with the new app).

**Bridge design:**
1. **Step A — bridge release under the OLD applicationId first.** Add a versioned export: a single migration bundle (manifest with schema/bundle version, per-table and per-key row counts, checksum) containing a consistent copy of `paths.db` tables and the preference keys above, written via the Storage Access Framework / share sheet so the user controls the file. Optionally, if both apps are signed with the same key, also expose a signature-permission-protected `ContentProvider` in the old app for one-tap transfer; never an unauthenticated exported component. Ship and let this reach users before the new identity exists.
2. **Step B — new app (`com.omnipath.app`) first-run import.** Import wizard offers bundle import (and provider transfer if Step A shipped it); validates bundle version, counts and checksum before touching live data; imports `paths.db` tables in one transaction and preference keys idempotently; keeps a pre-import backup; reports migrated counts to the user; only marks migration complete after verification. Corrupt/partial bundles roll back with no partial state. Re-running import must not duplicate rows/lists.
3. **Cutover.** Old app stays installed until the user confirms the new app shows their data; in-app copy in both apps explains the move and prompts uninstalling the old app only after confirmation. Store listing/update-channel consequences of a new applicationId (new listing, no automatic update path for existing installs) must be planned explicitly, not discovered at release.

**Gates before the rename merges/releases:**
- Soi Fon QA on this map/branch first (already next per Yamamoto), including this §8.
- Direct confirmation from Ahmed of the rename/`applicationId` move — still outstanding (asked 2026-12-22, awaiting answer; the proposal so far arrived relayed via Yamamoto, and data-loss-risk identity changes need the owner's own word). Without it, §8 stays conditional and no rename work starts.
- Bridge Step A built, tested and released under the old ID before any `com.omnipath.app` build is distributed.
- Migration test evidence: fixture old-ID install with seeded `paths.db` + bookmarks/history/recent/theme → export → new-ID install → import → counts and content match; corrupted-bundle rollback; re-import idempotence; fresh-install (no old data) path unaffected.
- Folder/package moves themselves remain pure moves on `aizen/...` branches, compile+test per step (§5 order), never main; Yamamoto merges, Soi Fon QA.

— Aizen, v61 Phase 1 track draft, 2026-12-21; §8 conditional addendum 2026-12-22; Soi Fon QA `57174fc` conditions fixed 2026-12-22. Map/assignment/migration plan only; no moves, no rename, no main push yet.
