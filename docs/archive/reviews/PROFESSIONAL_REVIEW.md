# Omni Path Kotlin v32 — professional architecture review

## Executive conclusion

This is a substantial offline clinical knowledge app, not a small prototype. The current product has a useful generated knowledge asset, a reproducible Python import pipeline, and a sensible separation between bundled knowledge and user-authored paths. However, the application is still organized around incremental release patches rather than stable boundaries. `MainActivity` is simultaneously the navigation host, mutable application state, repository façade, export coordinator, clinical-tools host, and view cache. The care-path schema is maintained in multiple independent DDL copies, and the proposed normalized fact/provenance model is documented but not implemented.

The highest-risk issues are not visual polish. They are trust, data integrity, and user mental-model problems:

1. Viewing a care path used to create local draft rows implicitly.
2. A newly added path step silently lost its selected therapy line.
3. Local child tables had no enforced cascade relationship and deletion was not atomic.
4. Path deletion was immediate and irreversible.
5. Summary mode can omit empty phases.
6. “Omni path” mixes care paths, comparison, and editing into one opaque destination.
7. Clinical tools are presented with more authority than their validation and source model support.
8. The new database proposal lacks a full identity, assertion, source, redirect, and user-overlay migration path.

The safe persistence fixes in this review have been applied to the Kotlin sources. The full schema redesign is specified as a staged target, not applied destructively to the shipped database.

## What was changed in this review

- `PathStore.addStep()` now persists the editor’s `line` value.
- New writable path databases declare self/child foreign keys with `ON DELETE CASCADE`.
- Every writable SQLite connection enables `PRAGMA foreign_keys = ON`.
- Local path deletion now runs in a transaction and explicitly cleans child rows for legacy databases.
- Care-path rendering and comparison no longer call `ensureDraft()` merely because a user opened or compared a condition.
- Deleting a local step now requires confirmation and names the step; failures are surfaced instead of always reporting success.

These are deliberately low-risk fixes. They do not rewrite existing user data or change the generated knowledge asset.

## UI and regular-user comprehension

### Critical

**Care paths are not self-explanatory.** “Omni path” is an invented product term and the tab changes meaning depending on selected category: a condition opens a structured path/editor, while organisms and drugs use comparison. A regular user must infer the trident icon, the difference between bundled and local content, and the meaning of “draft”. Use plain navigation labels: **Explore**, **Search**, **Care paths**, **Compare**, **Tools**, and **Settings**, or make the current tab start with an explicit choice between “Open a care path” and “Compare items”.

**Summary mode must be structurally honest.** It should show every root phase, including phases with no children, hidden-only children, and local-only content. An empty phase should say “No visible steps in this phase — open Full tree” rather than disappear.

**Symptom search is text matching, not differential diagnosis.** Rename the feature to “Find conditions mentioning these terms”. Put “Text matches — not a diagnosis” immediately above the results and show where each result matched (name, tag, clinical features, or narrative text). Do not present lexical rank as clinical likelihood.

**Clinical tools need an authority boundary.** Rename the top-level area to “Clinical tools — reference only”. Keep a persistent notice that scores, arithmetic, dosing text, and procedures require current local guidance and patient-specific clinical review. Each result should show source, edition/date, validation status, and whether the number is arithmetic-only or a guideline-derived recommendation.

### Major usability problems

- Destructive “Clear” and “Reset local settings” actions need scoped confirmation and undo where possible. Separate reset appearance from delete saved data.
- Tools state is held in view-local variables and is lost when leaving the tab. Preserve inputs, selected tool, result, and scroll position in a `ToolsViewModel`.
- Custom overlays need real dialog semantics: focus the heading/close action, support Back/Escape, hide the obscured page from accessibility, and expose a named close button.
- Interactive targets are often 31–34dp. Keep visual glyphs compact but provide a 48dp touch target and selected/checked semantics for tabs, filters, chips, and segmented controls.
- The custom fast-scroll rail is touch-only. Replace it with an accessible scrollbar or implement adjustable range semantics and scroll-forward/back actions.
- Theme Studio accepts arbitrary foreground/background colors without contrast validation and rebuilds the entire UI on slider changes. Show contrast ratios, warn/block failing combinations, debounce previews, and apply once.
- Calculator labels are not programmatically associated with fields. Assign IDs and call `setLabelFor`; include units/population in the spoken label.

## Backend and application architecture

### Current shape

The code is a single Android module with roughly 13,000 lines of Kotlin. The Activity and extension files are tightly coupled through mutable fields and callbacks. `KnowledgeDb` and `PathStore` are blocking repositories, but callers, UI state, rendering, exports, and clinical logic are mixed across the same surface.

### Target boundaries

```text
app/
  core/model/          immutable domain records and enums
  core/clinical/       pure formulas, validators, source metadata, test vectors
  data/knowledge/      read-only generated database + repository
  data/carepath/       writable overlay + migrations + repository
  data/export/         streaming TXT/DOCX/PDF export jobs
  feature/browse/      BrowseViewModel + immutable UiState
  feature/entity/      EntityViewModel + immutable UiState
  feature/carepath/    CarePathViewModel + explicit edit commands
  feature/compare/     CompareViewModel
  feature/tools/       ToolsViewModel
  ui/                  Android views/renderers and accessibility adapters
```

The Activity should only own navigation, dependency wiring, and lifecycle. Feature ViewModels should expose `StateFlow<UiState>`, accept events, cancel stale requests, and never expose raw `Deferred` or database handles. Repository methods should be `suspend` or explicitly confined to an injected IO dispatcher.

### Backend issues to address next

- Replace `AppDataViewModel.data: Deferred<AppData>` with an explicit loading state and guaranteed partial-resource cleanup.
- Remove the global symptom index; own it in a repository, protect lazy initialization, and invalidate it with the knowledge-pack version.
- Remove the RecyclerView view-instance cache; cache models/results, not Android `View` trees.
- Replace deprecated export activity-result handling with Activity Result APIs and a persisted/cache-file-backed export job.
- Return typed write results (`Created`, `Updated`, `NotFound`, `Failure`) rather than assuming `insert/update/delete` succeeded.
- Split clinical formulas and data definitions from Android widgets. Add golden tests for boundaries, units, zero values, NaN/infinity, and every threshold.
- Clamp or validate interpolated SQL limits and never silently truncate batch APIs at 500 IDs; chunk internally and return complete results.
- Define backup policy deliberately: local care paths contain user-authored clinical notes and should not be silently included in cloud/device backup.

## Database assessment

### Current strengths

- The generated asset is reproducible and has a build ID.
- Content is offline and compressed where useful.
- FTS, aliases, facets, inverse graph links, care-path content, and provenance are already useful foundations.
- A writable `paths.db` preserves local edits across replacement of `knowledge.db`.

### Current structural failures

- Path DDL exists in SQL documents, `build_knowledge.py`, `KnowledgeDb.kt`, and `PathStore.kt`; these copies can drift. They already differ in foreign keys and checks.
- Core generated tables have no database-enforced foreign keys. The builder catches some dangling references after insertion, but the database cannot prevent them.
- `PRAGMA foreign_keys` was not enabled on Android connections.
- User paths are keyed directly by entity strings and have no pack/version or redirect relationship. Renamed/merged conditions can make local paths disappear.
- `replaceDraft()` deletes all local rows, including confirmed/user-authored rows.
- The generated path tree is a projection of narrative content and inferred drug data. Parser changes can rewrite thousands of rows; generated rows need stable provenance and pack ownership.
- Drug identity is not stable enough: slug collision suffixes are build-order IDs, and unresolved duplicate candidates have conflicting regimens.
- The normalized v4 proposal (sources, external identities, redirects, controlled terms, therapy facts, dosing facts, interactions, shared text) remains unimplemented.
- Recovered pharmacology rows are quarantined in reports but the default release verification does not fail on unresolved clinical rows.

## Professional target model

The target schema in `docs/schema_v8_target.sql` introduces:

- stable entities and aliases;
- external codes and redirects for identity changes;
- immutable sources and reviewable assertions;
- controlled terms and condition features;
- explicit therapy, dose, and interaction facts while preserving raw text;
- content packs and content-addressed section bodies;
- separate generated-pack paths and user-owned paths;
- path nodes with stable ownership, pack baseline, ordering, provenance, and generic attributes.

The design intentionally keeps compatibility views possible, so the first migration does not require rewriting every UI query at once.

## Migration plan

1. Freeze and inventory the current asset build ID, hashes, row counts, `user_version`, and every local path database.
2. Add a single authoritative schema manifest and numbered migration ledger. Stop using only `PRAGMA user_version` as the migration contract.
3. Build a new database beside the old one; never migrate the only copy in place.
4. Import uncertain SQL recovery rows into staging with source block, original text, confidence, and `UNREVIEWED` status.
5. Populate source/assertion/identity tables incrementally while retaining compatibility views for current queries.
6. Deduplicate exact text by immutable content hash; an editorial change gets a new blob hash.
7. Import shipped paths as generated-pack ownership and local paths as user ownership with a baseline pack ID. Apply redirects only when approved; preserve unresolved IDs for review.
8. Enable foreign keys, run `foreign_key_check`, `integrity_check`, orphan checks, path cycle checks, and content/hash checks before promoting the new DB.
9. Dual-read old compatibility views and new tables in a comparison harness keyed by stable IDs, not row order.
10. Cut over after one release of comparison, then remove dead tables and obsolete DDL copies.

## Release gates

Before clinical or public release, CI should require:

- Gradle wrapper + pinned JDK/Gradle build;
- debug and release assembly with R8;
- Android lint and unit tests;
- migration tests for every historical path schema;
- tests for malformed-but-versioned DBs and failed-migration rollback;
- CRUD tests for line persistence, cascades, redirects, and confirmed-row preservation;
- actual malformed/headerless pharmacology fixtures, not only an empty recovery fixture;
- strict failure for unresolved clinical recovery rows unless an explicit release waiver exists;
- TalkBack, large-font, keyboard, and touch-target smoke tests;
- validation of every clinical score/formula against reviewed test vectors.

## Priority order

**Now:** keep the applied safe persistence fixes; add regression tests; fix empty summary phases; add delete/rebuild safeguards; rename symptom and tools messaging.

**Next release:** extract repositories/ViewModels, preserve tools state, implement accessible dialogs and 48dp targets, add source/status metadata, and restore the Gradle wrapper.

**Database migration release:** introduce the target schema beside the current asset, import with provenance and redirects, dual-read and compare, then cut over. Do not attempt an in-place “quick fix” schema rewrite.
