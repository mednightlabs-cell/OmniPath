# Omni Path v22 (app 8.5.0) — navigation and page changes (no database changes)

This patch changes the app only. `knowledge.db` and the build pipeline are untouched; the database schema work
(`docs/SCHEMA_V4_PROPOSAL.md`, `schema_v4_additions.sql`) and the duplicate-data rulings (`data-src/merges.json`) are
proposals that come next. **Not compiled in the authoring environment (no Kotlin compiler available) — run
`./gradlew assembleDebug` or the CI workflow before using it.**

## Navigation: five bottom tabs, no side menu
* **Explore** — browse only. Three types (Conditions, Organisms, Drugs; "All" removed), then the existing drill-down
  chips (body system and age group / drug class and subclass / pathogen group). Filters sit behind one **Filters**
  button that shows how many are active.
* **Search** — one search box with a *Search | Differential* switch, scope chips (All, Conditions, Drugs, Organisms),
  and, while the box is empty, Recently viewed, Bookmarks and Search history. Differential ranks conditions by how many
  typed terms their name, summary or tags contain (now run off the main thread, results open the condition page).
* **Compare** — its own tab: the current selection, Compare button, add from Explore, search organisms to compare.
* **Tools** — three sub-tabs: Calculators (quick calculators + drug / fluid / infusion), Scores, Pathways.
  The old Differential tab moved to Search.
* **Options** — theme and theme studio, clear history / bookmarks / recents, reset local settings, version and
  database build, disclaimer.
* Back from any tab other than Explore returns to Explore.

## Pages
* **Library removed** (it duplicated the Explore buttons).
* **Organism pages merged**: the separate "classic profile" screen is gone. Every page (condition, drug, organism)
  has a **⋯ page menu**: Print / PDF, TXT, DOCX, Share. The text comes from the page itself.
* **Unified section names for organisms (display only)**: Diagnostic Approach / Laboratory Diagnosis → Diagnosis;
  Treatment Guidelines / Management → Treatment; the four resistance headings → Resistance; Pathogenesis Clinical
  Outcomes → Pathogenesis. If one page carries two headings that would collapse into one name, both keep their own
  name. Stored headings are unchanged. Conditions keep Management and Treatment separate (600 pages carry both).
* Clinical-first section order, first-mention hot links, result cards and the Unreviewed handling are unchanged.

## Removed / replaced
`Drawer.kt` → `SavedLists.kt` (saved-list widgets). `LibraryScreen.kt` and the classic organism profile screen
deleted. New `Tabs.kt` holds the navigation, Search, Compare and Options panels. `organism_doc` is still read for
cards, filters and organism comparison; removing that second copy waits for the database step.
