# Omni Path v28.2 (8.9.1) — performance, threading and accessibility patch set

Source-level patch set produced by a code audit of v28.1 (splash-fix). No behaviour was removed;
every change keeps the existing interaction model. Build in Android Studio and report any
compiler output (this file set was patched without a Gradle toolchain).

## Why: what the audit found
- The home `RecyclerView` rebuilt every card view tree on every `onBindViewHolder` (no reuse), so
  scroll flings and every bookmark/compare rebind allocated full card trees plus new drawables on
  the UI thread.
- Chip and filter panels (systems, ages, drug classes/subclasses, facet filters) ran their
  `COUNT(*)`/`facetCounts` queries synchronously on the main thread on every render — and the
  filter option search re-ran all of them per keystroke with no debounce.
- Entity pages ran all section inflations (zlib) and connection queries on the main thread.
- Compare tab search and the dose tool's suggestions ran queries (and organism profile JSON
  inflation) on the main thread per keystroke, with no debounce.
- The splash forced ~2.9 s on every cold start and kept redrawing at 60 fps after finishing.
- Search "Show more" could pile hundreds of card views into one `LinearLayout`.
- Icon-only buttons (back, bookmark, compare, close, menu) had no `contentDescription`.

## Changed files
- `MainActivity.kt` — `HomeAdapter` now caches the built card per item id + state version (LRU,
  64 entries) and reuses it across binds; `append` adds in place; render-generation counters
  (`chipGen`/`filterGen`/`entityRenderGen`) and their jobs added.
- `Categories.kt` — condition/drug chip counts and KB filter option counts are computed on
  `Dispatchers.IO` in two phases (data → views); option search debounced 250 ms.
- `OrganismFilters.kt` — same two-phase treatment for organism filter panels + debounce.
- `EntityScreen.kt` — `renderEntity` prefetches everything (sections, relations, meta) in one
  background pass (`loadEntityPageData` → `buildEntityPage`); export text built on IO.
- `Tabs.kt` — compare search debounced 220 ms and moved to IO with stale-result guards; search
  results capped at 200 loaded cards with an explanatory caption.
- `Compare.kt` — comparison picker search debounced 220 ms on IO; organism profile loading and
  entity comparison sections fetched on IO.
- `ClinicalDose.kt` — drug suggestions debounced 220 ms and fetched on IO.
- `OmniSplashView.kt` — tap anywhere to skip the sequence; the 60 fps loop stops once finished.
- `KnowledgeDb.kt` — organism profile cache 64 → 24 entries (retained-memory bound).
- `Ui.kt` — `iconAction` gained an optional `contentDescription`; call sites updated
  (`EntityScreen.kt`, `Categories.kt`, `Compare.kt`, `ThemeStudio.kt`).
- `app/build.gradle.kts` — release builds now run R8 minification + resource shrinking
  (`isMinifyEnabled`/`isShrinkResources`); versionCode 90, versionName 8.9.1.
- `app/proguard-rules.pro` — keeps all ViewModel constructors; without this rule R8 strips the
  reflectively-invoked `(Application)` constructor of `AppDataViewModel` and release builds crash at
  startup with "Cannot create an instance of class v1.a" (fixed in v28.2.1).

## Hotfix v28.2.2 — release-build ViewModel crash
- `MainActivity.kt` — `loader` now uses an explicit `viewModelFactory { initializer { ... } }`
  instead of the reflective default factory. This makes startup independent of any R8/keep-rule
  behaviour: the `(Application)` constructor is called directly by app code.
- `app/proguard-rules.pro` — added a named keep rule for `AppDataViewModel` as extra insurance.

## Hotfix v28.2.3 — ClinicalDose compile error
- `ClinicalDose.kt:364-383` — the debounced drug-suggestion watcher used a lambda parameter named
  `text`, and the "No matching drug found." empty state did `apply { text = ... }`. The compiler
  resolved `text` to the lambda parameter (a val) instead of `TextView.text`, failing with
  "'val' cannot be reassigned". Parameter renamed to `typed` and the assignment qualified as
  `this.text`. Audited the rest of the codebase for the same shadowing pattern: no other
  occurrence assigns to a property name that an enclosing scope declares as a val/parameter.

## v28.3 — schema v5: sequenced care paths (timeline screen)

The core product concept — a connected, timed tree per condition — now exists. Schema v5 adds
`path_step` (tree via parent_id, timing_label + timing_sort, therapy line, review_status) in two
layers, and a new timeline screen renders and edits it.

### Schema v5
- `docs/schema_v5_additions.sql` — new, additive DDL (nothing existing changes).
- `tools/build_knowledge.py` — SCHEMA_VERSION 3 → 5; `path_step` + indexes + `path_meta` are part
  of every future build (shipped empty; curated rows from later data builds surface automatically).
- `KnowledgeDb.kt` — `migrateV5()` upgrades the private copy of the bundled database at startup
  (CREATE IF NOT EXISTS + PRAGMA user_version, non-fatal on failure); `pathSteps()` reads shipped
  curated rows (empty until a v5 build ships content).
- `PathStore.kt` — NEW. Writable store in its own `paths.db` (schema v5) so user steps survive
  knowledge.db replacement on app updates. Derives the draft from live relations only (CAUSED_BY
  organisms → "Recognise and confirm", TREATED_BY therapies → "Treat"; review_status = 0, nothing
  invented), plus tree CRUD: add/edit/move/delete/hide/confirm, nextSort, descendant delete.

### Timeline screen
- `PathScreen.kt` — NEW. Full-page overlay: left rail with connector lines and kind dots, phase
  cards (primary outline) vs step cards, collapse/expand per node, timing chips, linked-entity
  chips (tap → entity page), line/status tags, per-step actions (Edit, Move up/down, Add sub-step,
  Confirm/Reopen, Hide/Show, Delete), draft warning banner with explicit not-a-guideline wording,
  step editor overlay (title/timing/therapy line/notes), rebuild-draft confirmation, and
  Print/PDF, TXT and Share export of the numbered tree.
- `EntityScreen.kt` — conditions show a "Care path & timeline" card with an "Open care path"
  button.
- `MainActivity.kt` — path overlay state + render generation guard; back button closes
  editor → timeline → entity page in the right order.
- `AppData.kt` — PathStore opens with the assets on Dispatchers.IO and closes with them.

### Notes
- Draft derivation never invents clinical facts: every step is a link that already exists in the
  database, marked Draft until the user confirms it; the banner says to check local protocols.
- Shipped and local step ids are layer-prefixed in the UI state so the two id spaces cannot alias.
- versionCode 91, versionName 8.9.2.

## Hotfix v28.3.1 — schema v5 / timeline compile errors

- `PathStore.kt` — `PathStep`, `DraftStep` and `PathStore` were declared `internal` but surface
  through public API (`AppData.paths`, `MainActivity.paths()`, `KnowledgeDb.pathSteps()`),
  failing with "'public' property exposes its 'internal' type 'PathStore'" and "'public' function
  exposes its 'internal' return type argument 'PathStep'". All three declarations are now public;
  the internal top-level extension functions that consume them remain valid.
- `PathStore.kt` (`cv`) — `putNull("parent_id", null)` / `putNull("ref_entity_id", null)` passed
  two arguments to `ContentValues.putNull`, which takes only the column key ("Too many arguments
  for 'fun putNull(p0: String!)'"). Now `putNull("parent_id")` / `putNull("ref_entity_id")`.
- `PathStore.kt` (`delete`) — `db.delete("path_step", "id IN ($ph)", doomed.toList())` passed a
  `List<Long>` where `Array<String>` is required; now
  `doomed.map { it.toString() }.toTypedArray()`.
- `KnowledgeDb.kt` — the v5 work had added a second, byte-identical `meta(key)` member beside the
  original one, producing "Conflicting overloads" at the declarations and "Overload resolution
  ambiguity" at every `k.meta(...)` call site in EntityScreen.kt and Tabs.kt. Duplicate removed;
  a single definition remains. No changes needed in EntityScreen.kt or Tabs.kt.
- Audited the rest of the v5 patch for the same patterns: no other `internal` type is exposed
  through a public signature, no other `putNull` misuse, no other duplicated declaration.

## Notes
- The card cache invalidates on every compare/bookmark change (`rebind()` bumps the state
  version), so selection state always repaints correctly.
- All async renders are guarded by generation counters; a render that finishes after the user has
  already changed category/filter/tab is discarded instead of overwriting newer state.
- Nothing in the data pipeline (`tools/`, `data-src/`, `assets/knowledge.db`) changed.
