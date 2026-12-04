# CHANGES — v31: the condition page IS the care path; "Compare" becomes "Omni path"

Based on the clean v30 tree (schema v7, per-step summaries in `path_attr`). **No schema change, no
data rebuild** — v30 already ships `paths-v3` with a summary on every phase and step; this release
is pure presentation and navigation.

## 1. Tapping a condition card now lands on the care path itself

The old condition page stacked a small "Care path & timeline" *preview* on top of the full prose
sections ("Clinical features", "Diagnosis", … down to "Morphology"). That duplication is gone:

- **Removed**: the inline care-path preview card (`CarePathPreview`/`PhasePreview`/`StepPreview`
  and their render path) and **all prose section cards on condition pages** — every heading from
  *Clinical features* down to *Morphology*. The "CLINICAL READING ORDER" banner and the
  perspective switch (which existed to reorder/choose those sections) disappear with them.
- **Replaces them**: one **"Care path" block carrying both views** — the exact dual-view content
  the Omni path tab hosts, extracted into `carePathContent(container, model, rerender)` and
  rendered inside the page:
  - the **Summary | Full tree** segmented toggle, sharing the `cmpPathView` preference with the
    tab workbench and the multi-condition comparison, so all three views stay in step;
  - Summary: timed phase headers (timing chip + step count) with one derived summary line per
    step — tap any line to jump to the full tree;
  - Full: the complete interactive tree — expand/collapse, domain/category/line/severity chips,
    detail, expected findings, structured dosing rows, v7 attributes, verbatim sources, plus the
    step editor ("Add phase / Add top-level step", per-step actions for local rows);
  - the DRAFT standing banner and the bundled-steps fine print.
- **Connections stays the last block** — after the care path, unchanged (all relationship groups,
  "Show all", the solid/light outline legend). Footer meta and disclaimer still follow as fine
  print.
- **Page view stays side-effect-free**: the embedded block loads the shipped + local layers
  read-only; unlike the tab workbench it never calls `ensureDraft()`, so merely opening a
  condition page never writes to `paths.db`.
- Empty-state fallback: a condition with no shipped steps and no local steps shows the sequenced
  draft explainer and a "Start it in the Omni path tab" action.
- A small "Compare paths in the Omni path tab" action under the block routes to the tab with the
  condition preselected (the previous entry point, kept for the multi-comparison flow).
- **Organism, drug and class pages are untouched** — sections, perspectives and their reading
  order only disappear for conditions.
- The condition export now prints the phase/step outline **with each step's summary line** (the
  same text the Summary view shows), matching what the README already promised.

## 2. Refresh routing: one care-path content, two hosts

- New activity state `pathRerender: () -> Unit` — whoever builds a path surface sets how it
  rebuilds. The Omni path tab's workbench reruns `renderCarePath()`; the embedded block reruns
  `renderEntity(true)`, which rebuilds the page while preserving the scroll position.
- View switches (segmented control, tapping a summary line), collapse toggles, the async step
  actions (move / confirm / hide / delete), the step editor save and draft rebuild all route
  through `pathRerender`, so the same code serves both hosts without hard-coding a surface.

## 3. The compare action button is now "Omni path" with a drawn tree-network icon

- **`TreeNetworkIconView`** (Ui.kt): the mark is **drawn with Canvas**, not a font glyph — one root
  node over a distribution bus branching to three children, the middle child continuing to a
  deeper node: the shape of a care-path tree. It tints with the theme and renders identically on
  every device.
- **Bottom tab**: label "Compare" → **"Omni path"**, treemap glyph ⊞ replaced by the drawn icon.
- **Explore compare bar**: the primary action button (`compareActionButton`) is now
  `omniPathButton { startCompare() }` — the tree icon + "Omni path" label in the filled primary
  style. Show/hide and count logic unchanged.
- Omni path panel: eyebrow "COMPARE" → "OMNI PATH", single-selection button "Open care path" →
  "Open Omni path", selection rows use the drawn mark (new `savedRow` overload taking a View
  icon). The workbench header eyebrow reads "OMNI PATH · CARE PATH".
- Internal identifiers (`TAB_COMPARE`, `startCompare`, `showPathComparison`) are unchanged — this
  is a rename of what the user sees, not of the routing.

## Files touched

| Area | Files |
| --- | --- |
| Icon & button | `Ui.kt` (`TreeNetworkIconView`, `omniPathButton`), `SavedLists.kt` (`savedRow` View overload, `omniPathRowIcon`) |
| Navigation | `Tabs.kt` (tab defs + `renderNav` drawn icon, Omni path panel wording), `MainActivity.kt` (compare bar button, `pathRerender` state) |
| Path rendering | `PathScreen.kt` (`carePathContent` extracted from the workbench; every refresh routed via `pathRerender`) |
| Condition page | `EntityScreen.kt` (preview classes removed, `pathModel` in `EntityPageData`, embedded dual-view block, CON sections/perspectives/reading-order dropped, export summaries) |
| Docs | `README.md`, this file |
| Version | `app/build.gradle.kts` (versionCode 92, versionName 8.9.3) |

## Verification

- Kotlin checked for syntax with kotlinc 2.0.21 (no Android SDK in the build sandbox, so a full
  Gradle build still needs Android Studio; resolution of `android.*` is the only expected error
  class outside Studio).
- Shipped `knowledge.db` untouched (still schema v7 / paths-v3): `python3 tests/test_paths.py`
  — 18/18 pass; build determinism unaffected.
- Content standing unchanged: 229 pharma recovery groups still await review (inherited).

## Known limits (unchanged by design)

- Shipped trees remain review drafts (`review_status = 0`); summaries inherit the step's standing
  automatically once a reviewer promotes them.
- Multi-condition comparison shows the shipped layer; personal local steps appear in the
  single-condition workbench and on their own condition's page, not in other conditions' columns.
