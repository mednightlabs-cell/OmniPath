# OmniPath — Offline Clinical Knowledge for Android

OmniPath is a native Kotlin Android app that brings conditions, drugs, organisms and bedside clinical tools together in one fast, fully offline knowledge graph.

**Current catalogue:** 4,622 conditions · 2,000 drugs · 405 organisms · 1,179 drug classes · 8,206 linked entities.

Counts are catalogue entries by type (the four type counts sum to the linked-entity total). The shipped database's raw entity total is higher: the paediatric split stores adult and paediatric twins of a condition as separate entities, so database entity counts and catalogue counts are not directly comparable.

## What it does

- **Explore and search offline** across conditions, drugs and organisms, with full-text search, aliases, filters and cross-links between related entries.
- **Follow the Omni Path**: each condition is presented as a mirrored clinical mind map covering recognition, diagnosis, treatment, complications and follow-up, with expandable branches and curved connectors.
- **Compare entries** side by side within the same category.
- **Use clinical tools** in five tabs: Scores, Calculators, Dosing, Interactions and Bedside.
- **Save and personalise**: bookmarks, history, your own care-path steps, light/dark themes and Theme Studio customisation.
- **Export and share** entity summaries as text or document files, or print them from Android.

## Clinical content and safety

Condition, drug and organism records are cross-linked so differentials, causative organisms, treatments, dosing references, contraindications, interactions and monitoring can be reached from the entry being read.

Content added to fill catalogue gaps remains **needs-review** in structured reference metadata until clinically reviewed; raw review markers and provenance filler are not rendered in clinical text. Uncertain or context-dependent dosing is shown as reference text rather than a calculated recommendation. OmniPath supports clinical learning and bedside reference; it does not replace current guidelines, local protocols, formularies or patient-specific clinical judgement.

## Data and architecture

- Native Kotlin Android app (`com.pathogenguide.app`), with no WebView UI.
- The app reads a packaged, read-only SQLite knowledge database (`knowledge.db`, schema v11) with FTS5 search.
- Source data lives in `data-src/`; the database is generated, never edited by hand.
- User-added care-path steps are stored separately in `paths.db`, so knowledge-database updates do not overwrite them.
- Build pipeline:
  ```bash
  python3 tools/build_knowledge.py
  python3 tools/build_v11.py
  python3 tools/verify_release.py
  python3 -m unittest discover -s tests
  ```
- Android CI rebuilds the database, runs the release gates and Python tests, then runs lint, JVM unit tests and the debug APK build.

## Build the app

Open the project in Android Studio, let Gradle sync, then build or run the `app` module. From the command line:

```bash
./gradlew assembleDebug
```

## Repository layout

- `app/` — native Android application and packaged knowledge asset
- `data-src/` — condition, drug, organism, profile and manifest source data
- `tools/` — database builders, care-path derivation and release verification
- `tests/` — Python data and manifest tests
- `docs/` — schema, build reports and archived design/review material
- `CHANGELOG.md` — release and step history

## Status

The v44–v47 catalogue expansion added 966 clinically worthwhile common entries. v48 audited and normalized the full data structure, rebuilt filtering as contextual hierarchies, and added curated emergency timelines. v49 made the care path primary with prose behind Reference details. Later releases grew the catalogue to its current size, added specialty Explore with icons and detail pages, split adult/paediatric twins, and flipped the paediatric-emergency branch live (v60). v61 is in progress: a clinical validation gate has landed on main (development mode by default — the calculator works with a development-only warning on unverified doses; review mode (-PclinicalReviewMode=true) restores strict refusal, where only verified_structured doses calculate), with documentation/testing, structural, core-functionality and performance lanes following report-first.
