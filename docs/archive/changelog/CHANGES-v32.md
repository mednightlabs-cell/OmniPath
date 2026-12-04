# CHANGES — v32: the condition page opens up, the tree is fully timed, the groups never vanish

Based on the clean v31 tree (schema v7, `paths-v3` shipped layer). **No schema change, no data
rebuild, `knowledge.db` untouched** — this release is presentation, navigation and filtering only.

## 1. The care path block loses its outer container

The embedded care path on condition pages no longer sits inside the bordered detail card (left
accent bar, "CARE PATH" caption, box chrome). It renders directly on the page:

- A light section heading (`sectionHeading`, the same typography the card titles used) marks the
  block; a thin divider hands over to the content below it.
- Everything inside is unchanged: the Summary | Full tree toggle, the DRAFT banner, the view
  itself, the foot actions and the fine print, all still shared with the Omni path workbench via
  `carePathContent`.

## 2. Prose sections are back on condition pages — with their hot links

v31 replaced the prose with the care path and accidentally dropped the **main text**: the section
bodies are the only place the 17,671 inline hot links (`⟦ID|text⟧`) live, and the care-path rows
carry no markup. v32 restores them:

- Conditions show their prose section cards again (*Clinical features, Diagnosis, Treatment,
  Aetiology, Prognosis, Pathogenesis, Morphology, …*), rendered through `linkedBody` exactly like
  organism and drug pages — every cross-reference is a tappable link again.
- The perspective switch (adult / paediatric, per-system views) matters for conditions again and is
  shown whenever a condition carries more than one perspective.
- The "CLINICAL READING ORDER" banner returns for conditions.
- The care path stays the leading content of the page; Connections stays the last block.

## 3. Top navigation chips on condition pages

The horizontally scrollable section navigator (already on organism/drug pages) now also appears on
condition pages:

- A leading **"Care path"** chip scrolls to the unboxed care-path block.
- One chip per prose section (pathogenesis, diagnosis, …) scrolls to that card.
- The chips sit in the same place as on the other entity pages: between the header and the content.

## 4. Fast-scroll rail on the right of every long page

`scrollRail` (Ui.kt) adds a vertical rail beside the page scroll:

- A **slider** (drag anywhere on the track) moves the page up and down; the thumb mirrors the
  scroll position while the page moves by any means (fling, chips, links).
- A **jump-to-top button on its upper end** and a **jump-to-bottom button on its lower end**.
- Hosted by the entity overlay (all entity types) and the Omni path workbench.

## 5. The Omni path icon is a downward trident

`TreeNetworkIconView` is redrawn: a trident **facing down** — pommel circle, shaft, rounded
crossbar, three tines whose outer pair leans gently inward on quadratic curves, and **a circle on
every end** (each tine tip plus the pommel). Round caps and joins throughout; no square corners
anywhere. Same class, so the bottom tab, the "Omni path" button and the saved-row icons all pick
the new mark up automatically.

## 6. Organisms: the main groups never disappear

Selecting a subtype used to collapse the chip rows above the grid: with the *Atypicals* category
selected, only Bacteriology survived the PATHOGEN row and only "Atypicals" survived the CATEGORY
row — Virology, Mycology and every other group vanished. The chips are the navigation skeleton, so
they are now built from the **full universe** of pathogen types and categories (queried once
unfiltered):

- Every group chip stays visible whatever is selected; only the counts follow the live filters, so
  a zero count ("Virology 0") tells you the current selection has no members there and the chip
  still switches you over (the existing auto-reset of a conflicting category still applies).
- Counts keep their previous semantics: each chip shows what *choosing it* would add to the other
  active filters (`facetCounts` already excludes its own kind).

## 7. Timing on every step; Summary reorganized by time

Two gaps in the care-path views:

- **Timing was only visible where an explicit label existed** — the phases ("Hour 0", "Day 0–1",
  "Course of illness", "Follow-up") and a minority of steps; 11,911 of 18,115 steps showed no time
  at all, so the path read as if only "Hour 0" were timed. Now every row answers "when"
  (`effectiveTiming`): its own label, else its structured v6 onset window
  ("Hour 0–168", "Day 2–7", "Month 1–12"), else the nearest ancestor's timing — a step under the
  "Day 0–1" phase happens on day 0–1. The Full tree shows a timing chip on every step.
- **The Summary view now groups by time window instead of mirroring the tree's phase order**: the
  steps are collected under the phase timing each one falls in, phases that share a window merge
  (the "Diagnose" and "Treat" phases of the same condition share "Day 0–1" and now appear as one
  group), the groups run chronologically (Hour 0 → Day 0–1 → Course of illness → Follow-up), and
  each group header carries the timing chip, the phase titles it spans and the step count. Tapping
  a header or a line still opens the full tree. Local (user-authored) steps group under their own
  phase titles when they carry no timing.

## Files touched

| Area | Files |
| --- | --- |
| Trident icon & rail | `Ui.kt` (`TreeNetworkIconView` redrawn, `RailTrackView`, `scrollRail`) |
| Condition page | `EntityScreen.kt` (unboxed care path, `sectionHeading`, restored sections/perspectives/banner, top chips, rail) |
| Path views | `PathScreen.kt` (`effectiveTiming`/`formatOnset`, timed `stepRow`, time-grouped `renderSummaryList`/`summaryGroupRow`, rail in the workbench) |
| Organism browser | `OrganismFilters.kt` (full chip universes in `renderOrganismSections`) |
| Docs | `README.md`, this file |
| Version | `app/build.gradle.kts` (versionCode 93, versionName 8.9.4) |

## Verification

- Kotlin checked for syntax with kotlinc 2.0.21 (no Android SDK in the build sandbox, so a full
  Gradle build still needs Android Studio; resolution of `android.*` is the only expected error
  class outside Studio).
- Shipped `knowledge.db` untouched (still schema v7 / paths-v3): `python3 tests/test_paths.py`
  passes; build determinism unaffected.
- Content standing unchanged: 229 pharma recovery groups still await review (inherited).

## Known limits (unchanged by design)

- Shipped trees remain review drafts (`review_status = 0`); summaries inherit the step's standing
  automatically once a reviewer promotes them.
- Multi-condition comparison still shows the shipped layer, phase-ordered columns; personal local
  steps appear in the single-condition workbench and on their own condition's page.
