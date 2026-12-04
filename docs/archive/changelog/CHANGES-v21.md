# Omni Path v21 (app 8.0.0) — scaling changes

Goal: stay fast with 10–50k topics. Everything below is in this patch; `v20-to-v21.patch` has the text diff (the binary `knowledge.db` is rebuilt by `tools/build_knowledge.py`).

## Database / pipeline
* `edge` stores one direction per relation pair; the `link` view derives the inverse (15,323 stored rows → 30,646 link rows, identical content). Always query `link`.
* WITHOUT ROWID for edge/facet/perspective/system/meta; `section` stays a rowid table (bodies are large). Facet primary key `(entity_id, kind, value)` + covering index `(kind, value, entity_id)`.
* `entity.tags` precomputed (removes a per-row subquery from every list query).
* `entity_fts` rebuilt as FTS4 over name + aliases only (FTS5 is not reliably available in Android's SQLite).
* `ANALYZE` stats shipped; `user_version = 2`; DB 22.1 MB → 16.8 MB.
* Validator fails the build if a hot query plans a full table scan.
* **Build is now reproducible** (v20 produced 30,652 or 30,646 links depending on Python's hash seed). `tools/check_determinism.py` verifies it. One ambiguous match is reported (`paediatric_ambiguous_matches`).
* Build id now covers content, so edited text always reaches installed apps.

## Android
* `KnowledgeDb`: one `browse(BrowseSpec, limit, offset)` + `count(spec)` replace `search()` and `browse()`; FTS prefix search with ranking (exact > name prefix > word prefix) and a substring fallback; static panels (systems, counts, top classes) cached; DB opens read-only and fails loudly instead of silently.
* `AppData`/`AppDataViewModel`: organisms.json, vocabularies.json, the search index and the DB copy load on a background thread and survive rotation; a loading screen shows meanwhile.
* Home list: first page of 40 + load-more on scroll (was up to 4,000 rows at once), queries off the main thread, 200 ms typing debounce, stale queries cancelled. Selecting/bookmarking only rebinds cards instead of re-querying.
* "All" is now one database query (organisms resolved back to their rich cards) instead of merging three lists in memory.
* `matchingOrganisms()` replaces the copy-pasted `filtered()`/`filteredWithout()`; dead `searchText/buildIndexes/buildSearchText/homeItems` removed.
* Bug fix: search history, recents and bookmarks lost their order (StringSet). Now ordered (`OrderedPrefs.kt`), old data still read.
* New 

## Behaviour changes to be aware of
* Text search matches word prefixes (FTS) instead of any substring; substring is only the fallback when nothing matches. "amox" no longer returns tamoxifen.
* In the **All** tab, search matches names/aliases for organisms too (before, it scanned each organism's whole profile). The **Organisms** tab still does the full-profile search and keeps its 12 filters.

## Second pass: the previously deferred items
* **Organisms moved into the database.** `organisms.json` (3.7 MB, parsed and indexed at every start) is gone from the app. Profiles live in `organism_doc` (zlib), the 12 filters + pathogen type + category are `facet` rows, and `organism_fts` provides deep profile search. The organism tab is now a normal paged database query like conditions and drugs, with facet counts computed in SQL (`facetCounts`). Startup no longer builds a 14 MB in-memory search index.
* **Dead code removed with it:** the free-text "source value" filter (`rawValues`, `specificText`, `filterSourceButton`) could never run because all 12 filters have vocabulary options; `flatten`, `unique`, `epi`, the facet/raw caches and `matchingOrganisms` are gone.
* **Section bodies compressed** (zlib): 8.2 MB → 4.8 MB. DB is 16.0 MB with all organism data.
* **MainActivity split by screen:** 4,273 → ~830 lines. Screens are extension functions in per-screen files (see README "Code layout"); shared classes moved to `Models.kt`/`Widgets.kt`; class members that screens use are `internal` instead of `private`; `lateinit` checks go through `drawerReady/contentReady/homeReady`.
* **PDF text size fixed:** `TextPrintAdapter` used the UI-scaled text size, so printed PDFs changed with the interface-size setting. It is now a standalone class with a fixed size.
* **New default look** (`ThemeDefaults.kt`, one place instead of three): containers & cards 66%, buttons & chips 66%, outline 2 dp, interface size 93%, 2 cards per row, everything else unchanged. Installs that already saved a theme keep theirs (Reset in the theme studio applies the new defaults).
* Organism list order is now alphabetical (it was file order); organism tab pathogen chips follow a fixed order.

## NOT verified here (no Android SDK/Gradle in the sandbox)
* The Kotlin was reviewed by hand and brace-checked per file but **not compiled or run**. The split in particular is a mechanical move of ~250 functions; expect a few compile errors to fix on first build (most likely a missing `internal`, an unresolved nested-class name, or an overload ambiguity). The SQL, schema, compression and index plans were executed against the real database.

## Still not done, and why
* **DiffUtil:** every reload rebinds the cards anyway (theme/selection changes), so DiffUtil would add async races without saving work. Appending pages uses `notifyItemRangeInserted`.
* **Integer ids for facet values:** facets are 2.5 MB of 16 MB; ids would save about 1.3 MB but rewrite every facet query and label path.
* **Content packs / delta updates:** needs distribution infrastructure (Play Asset Delivery or a server and signing), which cannot be built or tested from this project alone. The build id (content hash) and reproducible build are the groundwork.
* Real screen classes (instead of extension files) and moving state out of the activity into ViewModels: the next refactor, best done with an emulator and UI tests.


## Clinical usability pass — app 8.1.0

- Clinical Tools is now accessible from the home screen and drawer.
- Added arithmetic-only BMI, anion gap, corrected calcium, corrected sodium and weight-based dose calculators with prominent safety caveats.
- Added sticky horizontal section navigation to condition, drug and organism entity pages. Clinical detail cards are now deliberately single-column for easier scanning.
- Broadened search placeholder wording to make symptom and cross-entity search discoverable; underlying search semantics remain those of the existing index.
- Not implemented: validated symptom differential engine, clinical decision algorithms, protocol-based drug dose engine, clinical scores, cases, flashcards and notes. These need dedicated clinical content and validation before release.


## Clinical usability pass — app 8.2.0

- Reordered condition sections for clinical reading: clinical features, diagnosis, management/treatment, then supporting science.
- Reordered drug sections: overview, indications, reference dosing, monitoring, contraindications/interactions/adverse effects, then pharmacology. Added a prescribing-safety reminder.
- Reordered organism sections to surface clinical spectrum, diagnosis, treatment, resistance and infection control before academic microbiology.
- Added the offline database build date and shortened build fingerprint to entity pages.
- Presentation-only change: original section content is retained without clinical inference or rewriting.
- Python tooling, test suite and SQLite release validation pass. Android compilation/device testing not performed; 229 pharmacology recovery groups remain unreviewed.
