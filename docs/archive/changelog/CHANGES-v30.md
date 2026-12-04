# CHANGES — v30: the care path becomes the Compare tab's main content

Based on the clean v29 tree (schema v7, in-pipeline derivation). No schema version change: the
per-step summaries ride the existing v7 extension table (`path_attr`), exactly as designed.

## What was wrong in v29 (user verdict)

The care path carries concise structured information — timing labels, a numeric time axis, and a
tree order that is clinically ordered at every depth — yet the Compare screen's condition
comparison showed vague section prose, and the path lived in a separate screen bolted next to it.

## What v30 does

### 1. Per-step summaries, derived at build time (`tools/carepath.py`, `tools/build_knowledge.py`)
- Every phase **and** every step now ships a one-line summary as `path_attr(key='summary')` —
  the v7 generic extension table, so **no schema bump and no migration**.
- Derivation is deterministic and grounded, never invented:
  - treatment steps with dose rows → the structured payload itself: `Ceftriaxone: IV 1–2 g every
    12 h · for 10–14 days (+1 more dose row)`;
  - everything else → the lead sentence of the grounded detail (word-boundary capped, single
    line, ≤ 170 chars);
  - chip-only rows (etiology organism children) → their title;
  - phases → `"<n> steps: <first five step titles>"`.
- `write_paths()` inserts summaries via a new `ins_attrs()` helper (phases included — they did not
  carry attrs before); pack generation bumped to `paths-v3`.
- Build validation gains a hard gate: `path_steps_missing_summary` must be 0 — verified **0 for
  all 18,115 rows** across 918 conditions.

### 2. The Compare tab (⊞ treemap icon) is now the home of the care path
- **Icon changed** from ⇄ to the treemap glyph ⊞ (a rectangle subdivided into tiles — what the
  care-path tree is). Tab label stays "Compare".
- **Conditions are the primary scope** (was organisms): search works exactly as before, but one
  to six conditions can be selected, and **a single condition is enough** — "the path should be
  able to compare also but can also contain one option".
- `startCompare()` routes: CON → care-path view; ORG → cross-pathogen comparison (unchanged);
  DRG/CLS → entity comparison (unchanged). The Explore-tab compare bar also accepts a single
  condition now.
- The **path browser moved into Compare**: `openCarePath()` (condition page button "Open care
  path in Compare ⊞") routes to the Compare tab with the condition preselected and opens the
  path. The standalone path screen no longer exists as a separate destination.

### 3. Two views of the same structured data, one toggle apart
- **Summary** (default, the main view): phases as headers with timing chips and step counts, one
  concise derived line per step. Tapping any line jumps to the full tree. Local (user-authored)
  steps get a synthesized summary fallback, so the view works for personal edits too.
- **Full tree**: the complete interactive tree — expand/collapse, domain/category/line/severity
  chips, expected findings, structured dosing rows, v7 attributes (the summary key is consumed as
  the summary line, not shown twice), verbatim source quotes — plus the step editor ("Add phase /
  Add top-level step", confirm/hide/delete for local rows) and exports.
- The choice (`cmpPathView`) is shared between the single workbench and the multi comparison.

### 4. Multi-condition comparison = structured rows, not prose
- One row per timed phase (phases merge across conditions; 'Hour 0 · Recognise' and 'Recognise'
  share a row), one column per condition, plus a "Path overview" row (phases · steps · draft
  standing).
- Cell content follows the same Summary / Full detail toggle: summaries by default; full detail
  renders each step with timing, category, detail, findings, dosing rows (with BNF/BNFC source
  tags), v7 attributes and the first verbatim source.
- Exports (Print/PDF, TXT, DOCX, Share) mirror the current view.
- **"Also mentioned in" kept as links**: a dedicated block under the phase rows lists each
  condition's `MENTIONED_IN` cross-references as tappable chips that open the entity page.
  (`showCompareSheet` gained an optional `appendBlocks` parameter for this.)

### 5. Condition page preview upgraded
- The inline "Care path & timeline" card now shows each step's **summary line** (was: bare step
  titles), and its button routes to the Compare workbench.

### 6. Exports carry summaries
- `pathPlainText()` (single-path TXT/PDF/Share) leads every entry with the step summary line
  before the detail, so offline exports match the in-app Summary view.

## Files touched

| Area | Files |
| --- | --- |
| Pipeline | `tools/carepath.py` (`_lead`, `step_summary`, `set_summaries`, `count_nodes['summaries']`), `tools/build_knowledge.py` (`ins_attrs`, pack v3, `path_steps_missing_summary` gate) |
| Kotlin | `Compare.kt` (routing, `showPathComparison`, `showPathComparisonSheet`, `pathMentionBlock`, `cmpClip(t, cap)`, `showCompareSheet(appendBlocks)`), `PathScreen.kt` (workbench + Summary/Full toggle, `summaryOf`, `shippedRoots/shippedChildren`, `pathPhaseCell`, summary list rendering, attr filter, export line), `Tabs.kt` (⊞ icon, path-first panel), `EntityScreen.kt` (summary preview, button), `MainActivity.kt` (`compareScope="CON"`, `cmpPathView`), `SavedLists.kt` (single-condition compare bar) |
| Docs | `README.md`, `docs/schema_v7_additions.sql`, this file |
| Tests | `tests/test_paths.py` — 3 new derivation tests (every node has a single-line ≤171-char summary; dose summaries carry agent/route/dose; phase summary counts steps), 1 compilation test (summary attr on every row), shipped-DB gate |

## Verification

- `python3 tests/test_paths.py` — 18/18 pass (derivation, compilation, shipped database).
- `tools/check_determinism.py` — three builds under different `PYTHONHASHSEED` values are
  hash-identical, including all path tables and the new summary rows.
- `tools/verify_release.py` — PASS (build_id matches `knowledge.version`; FTS coverage valid).
  Content standing unchanged: 229 pharma recovery groups still await review (inherited).
- Kotlin checked for syntax with kotlinc 2.0.21 (no Android SDK in the build sandbox, so a full
  Gradle build still needs Android Studio; resolution of `android.*` is the only expected error
  class outside Studio).

## Known limits (unchanged by design)

- Shipped trees remain review drafts (`review_status = 0`): summaries derive from the same
  grounded sentences, so a reviewer's promotion flow (`review_status = 1`) is what turns a path
  curated — summaries inherit the step's standing automatically.
- Multi-condition comparison shows the shipped (bundled) layer; personal local steps appear in
  the single-condition workbench, not in other conditions' columns.
