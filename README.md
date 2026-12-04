# Omni Path — Native Kotlin Android (v33.1 / app 8.9.5)

Changes are recorded in one file, `CHANGELOG.md` (recent releases summarized in place; the per-version files of v21–v32 are archived under `docs/archive/changelog/`).

## Database (v33.1 — schema v10)

- The bundled asset is `app/src/main/assets/knowledge.db` (schema v11, 23.5 MB). It is built in two steps and never edited by hand: `python tools/build_knowledge.py` turns `data-src/` into the intermediate `data-build/knowledge.db` (schema v7), then `python tools/build_v11.py` packages it into the asset (packed section text, layered v10 model, condition profile) and runs every build gate.
- **`docs/schema_v10.sql` is THE canonical schema** — the single reviewed DDL for the target database and the writable paths overlay. §0–§8 freeze the v7/v9 reader surface as compatibility views; §10–§17 add the layered extensibility superstructure (layer registry, typed overlay tables, resolution views, entity-kind registry + JSON document store, orders as data, delta ledger, field registry). There are no additive patch SQL files; schema changes happen in that one file with a `schema_migration` row.
- **`docs/knowledge_v10.db`** is the built v10 target database, produced by `python3 tools/build_v10.py` and self-validated: 0 foreign-key violations, clean path forest, frozen-surface row counts identical to the shipped v7 asset, 0 full-scan plans on the frozen hot queries, 22/22 extractable app queries replayed with identical results, and a deterministic-rebuild check (identical build id and rows across two builds). The current app code runs on it unchanged.
- **Growth without migrations**: new conditions/drugs/organisms are rows (tier 1), corrections and retires are overlay rows in a layer (tier 2), new fields are `attrs` JSON + `k_field_registry` rows (tier 3), new orderings are `k_order_system` + `k_entity_order` rows (tier 4), brand-new domains are `k_entity_type` + `k_document` rows (tier 5), and updates ship as full, delta (`k_change_log`) or overlay packs (tier 6). The exact SQL for every tier is in **`docs/EXTENDING.md`**.
- See `docs/build_report_v10.json` for the build/validation report (including the six extension proofs), `docs/archive/schema-v9/` for the superseded v9 artifacts and `docs/archive/reviews/` for the v32-era review documents.

This version is a **real native Android application written in Kotlin**. It no longer uses WebView, HTML/CSS, Capacitor, or WebToApp for the application UI.

## Care paths for every condition (v29 — schema v7; Omni path tab + embedded on the condition page since v30)

Every condition ships with a **timed care-path tree** built into `knowledge.db` itself:

* **Recognise** — etiology (causative organisms as tappable chips) and pathogenesis
* **Diagnose** — investigations, gold standard first, with expected findings and quoted accuracy figures
* **Treat** — category buckets (antibiotics, corticosteroids, …) with one child step per drug and structured dose rows (population / dose / frequency / max / duration / BNF-BNFC source tag)
* **Complications** — ordered by onset on a real time axis (onset_min/onset_max + unit), each with its management step
* **Follow-up** — prognosis and high-yield notes

Nothing is invented: every step carries provenance rows quoting the bundled source text verbatim, and all derived rows ship as **review drafts** (`review_status = 0`) that the UI badges until they are reviewed. Users can extend the tree with their own steps in a separate writable store (`paths.db`) that survives database updates. Since v30 every step also ships a **one-line summary** (`path_attr` key `summary`) derived from the same grounded content — dosing rows for treatment steps, the lead sentence otherwise — so the path can be read at a glance.

**How it is maintained — one pipeline, no per-condition files.** The derivation engine (`tools/carepath.py`) runs *inside* `tools/build_knowledge.py` on the same in-memory entity graph the sections were built from, and the trees are compiled straight into the `path_*` tables of `knowledge.db`. There are **no intermediate JSON files**: edit any source in `data-src/`, rerun `python tools/build_knowledge.py` and `python tools/build_v11.py`, and every care path regenerates. Future per-step information needs **no schema change**: `path_attr(step_id, key, value)` is a generic extension table (`path_node_attr` in `docs/schema_v11.sql`); step summaries are no longer stored, the app derives them, and domain/category values are data, not schema.

**Where it appears in the app.** The care path is the **main topic of the Omni path tab** (drawn trident icon; formerly the Compare tab). Conditions are the tab's primary scope: selecting **one to six** conditions opens the structured path view — a single condition opens the interactive workbench (`PathScreen.kt`) with a **Summary / Full tree** toggle (per-step summaries grouped by time window, or the complete tree with findings, dosing rows, v7 attributes and verbatim sources, plus the step editor), several conditions open a side-by-side comparison with **one row per timed phase**, one column per condition, and a tappable "Also mentioned in" links block. Since v32 the condition page **embeds the same dual-view block directly, unboxed** (no outer card container): the care path (Summary ↔ Full) leads the page, the prose section cards (clinical features … morphology) follow **with their inline hot links restored**, top navigation chips jump to the care path and to each section, every step carries its timing (own label → structured onset → inherited from its phase), and the **Connections block stays last**. A fast-scroll rail (one track: tap any point to glide there with quick motion, drag to scrub — no end buttons) sits on the right of every long page **and on the main Explore list**. Entity export includes the care-path outline with summaries.

## Preserved data
- 293 organisms
- 60 virology
- 80 mycology
- 99 bacteriology
- 54 parasitology
- Cross-pathogen normalized facets and vocabulary
- Specialty-specific organism fields

The organism source data is `data-src/organisms.json`; `tools/build_knowledge.py` and `tools/build_v11.py` compile it, with conditions and drugs, into the bundled offline database `app/src/main/assets/knowledge.db` (the app no longer ships or parses `organisms.json`).

## Native features
- Five bottom tabs: Explore, Search, Omni path, Tools, Options (no side menu)
- Native search field and scrolling lists
- Native filter chips and filter-option search
- Cross-pathogen filtering
- Omni path tab (drawn trident icon): 1–6 conditions as structured care paths (per-step summaries ↔ full tree); organisms and drugs side by side
- Condition pages: the care path embedded unboxed with the same Summary ↔ Full toggle, prose sections with hot links below, top section chips, fast-scroll rail on the right; Connections stays the last block
- Search-driven comparison of 2–6 organisms
- Native organism detail screens
- Bookmarks, history and recently viewed pages (Search tab)
- Light/dark mode switch
- Native Android share intent
- Native TXT/DOC document creation
- Native Android print/PDF pipeline using `PdfDocument`/`PrintManager`
- Epidemiology and other legacy HTML fragments rendered as Android `Spanned` text rather than WebView

## Theme studio (Options → Open theme studio)
- 9 base palettes (light and dark each) plus per-colour editing of accent, highlight, background, cards and text (HSV sliders or hex)
- Shape: container and button corner radius (Sharp / Classic / Soft / Pill presets or sliders) and outline weight
- Size: one interface-size scale drives text and spacing together; a separate text-size control moves type with spacing following at a lower rate, so proportions hold
- Layout: cards per row (1–3; type size stays fixed and cards show less text as rows get denser), buttons per row (menu actions and category chips) and detail sections per row
- Live preview inside the studio; settings persist in `theme_prefs`

## Omni Path home (v7.1)
Explore shows three accent-coloured category buttons: **Conditions, Organisms, Drugs** (v22; search moved to the Search tab). Everything below them follows the selection:
* **Organisms** – pathogen type + category chips and the 12 vocabulary filters (unchanged).
* **Conditions** – body-system and age-group chips; filters for aetiology, clinical features, diagnosis, treatment.
* **Drugs** – drug-class and subclass chips; filters for route/formulation, dosing population, molecular target, pregnancy category.
* **All** – one search across everything.
Cards, bookmarks and compare exist for every category, and every card opens the same linked page (organisms included; the classic organism profile with print/export is one tap away on that page). Comparison only accepts items of the same category (organisms with organisms, conditions with conditions, drugs with drugs). The menu button sits on the right and the menu slides in from the right.

## Knowledge graph (v7.0)
Conditions (adult + paediatric by system), drugs and drug classes are now linked to the organisms through hot links, a back stack and a Library browser (menu → Library / Conditions / Drugs; organism profiles have a **Connections** button). See `KNOWLEDGE.md` for the data model, rebuild steps and the data problems found in the supplied files.

## Build
Open the folder in Android Studio and let Gradle sync the Android/Kotlin plugins and dependencies, then run:

```bash
./gradlew assembleDebug
```

or use **Build > Build APK(s)** in Android Studio.

No WebView or WebToApp runtime is required for this native version.

## Code layout (v33)
`MainActivity.kt` holds state, lifecycle and the paged home list. Each screen is a file of extension functions on `MainActivity`: `Categories` (main categories, condition/drug filters, result cards), `OrganismFilters`, `Tabs` (bottom navigation plus the Search, Omni path and Options panels), `SavedLists`, `ClinicalTools`/`ClinicalModules` (Tools tab), `OrganismDetail` (shared detail-card widget), `Compare`, `PathScreen` (care-path workbench + shared dual-view content), `EntityScreen` (pages, page menu, export), `ThemeStudio`, `Export`, and `Ui` (view factories, shapes, colours, the drawn trident icon, the fast-scroll rail — ScrollView and RecyclerView variants). `Models.kt`/`Widgets.kt` hold small shared classes, `KnowledgeDb.kt` all database access, `AppData.kt` the background asset load, `ThemeDefaults.kt` the default look. The clinical content libraries are two reviewed files: `ClinicalScoreLibrary.kt` (all interactive score definitions, sectioned — formerly A–D letter files) and `ClinicalCalculators.kt` (all calculators — formerly lib + extra). New entries go inside the matching section of those files, never in a new letter/patch file.

## v21 (app 8.0.0)
Scaling release: organisms, conditions and drugs all come from one reproducible database (`link` view, FTS4 prefix + deep-text search, compressed text), loaded in the background, with a paged home list. New default look: containers/cards and buttons/chips 66% rounded, 2 dp outline, interface size 93%, 2 cards per row (devices that already saved a theme keep it; use Reset in the theme studio). See the v21 entry in `CHANGELOG.md` / `docs/archive/changelog/CHANGES-v21.md`.


## Engineering verification (v21 remediation)

- GitHub Actions workflow: `.github/workflows/android-ci.yml` (Python tooling, knowledge DB rebuild, Android debug build and lint).
- Run `python -m compileall -q tools` and `python -m pytest -q` to check import/recovery tooling.
- Rebuild the packaged knowledge DB with `python tools/build_knowledge.py && python tools/build_v11.py`; inspect `docs/build_report.json` and `docs/build_report_v11.json`, especially `pharma_stray_rows`. These are explicitly marked `UNREVIEWED` and require clinical/editorial disposition before a production content release.
- The database build ID now hashes all user-visible logical tables and the vocabulary asset, so alias/facet/relationship/profile changes invalidate installed content.
- DOCX export now emits a minimal OOXML `.docx` package; TXT remains UTF-8 plain text.
- Database asset replacement validates the temporary copy and preserves the previous database until the replacement succeeds.


## Clinical usability update (8.1.0)

- Added a home-screen Clinical Tools shortcut and a matching drawer action.
- Added offline arithmetic utilities: BMI, anion gap, albumin-corrected calcium, corrected sodium in hyperglycaemia, and generic weight-based dose arithmetic with an optional maximum. These are calculators only, not prescribing protocols.
- Added a horizontally scrollable section navigator to entity detail pages. Tapping a section jumps to its content. Entity detail sections remain in a single column to preserve clinical reading flow and reliable anchors.
- Updated universal search guidance to mention symptoms, conditions, organisms and drugs. Search continues to use the existing indexed knowledge base; this update does not add a true symptom-to-differential clinical reasoning engine.
- Updated visible project identity and app version.

### Deferred clinical workflow work

The following recommendations are not implemented in this release because they require validated clinical datasets, new content schemas, or dedicated testing: symptom-combination differential diagnosis, evidence-backed emergency algorithms, guideline-aware dose recommendations, patient-specific renal/neonatal dosing, clinical scores, case-based learning, flashcards, and personal notes. Do not treat the generic dose arithmetic tool as a drug dose recommendation.


## Clinical usability 8.2.0

Entity detail pages prioritize existing clinical sections (presentation, diagnosis, management; drug indications/dosing/monitoring/safety; organism clinical spectrum/diagnosis/treatment) without changing source content. Drug pages include a prescribing-safety reminder. Detail pages show the offline database build date and fingerprint. These presentation aids do not replace current guidelines or patient-specific clinical review.

### Clinical usability update (8.2.0)

- Condition details prioritize clinical features, diagnosis and management before supporting science.
- Drug details prioritize indications, reference dosing, monitoring and safety; a prescribing-safety reminder is shown.
- Organism details prioritize clinical spectrum, diagnosis, treatment, resistance and infection control.
- Detail pages show the packaged offline database build date and fingerprint. All source sections remain available; no clinical content or dosing was generated or rewritten.

## Clinical decision support 8.4.0

See `CLINICAL_MODULES_8.4.md` for the expanded score catalog, emergency-by-system pathways, source-linked drug lookup, dose/infusion/fluid arithmetic and comparison overlay correction. Clinical scoring and dosing remain subject to validation against current local protocols before clinical deployment.
