# Mind-map three-layer split — slices 1–2 (Byakuya)

Continuation batch item (1): split the mind map into pathway / presentation /
theme layers, built so chain, mind map and graph all plug in on the same data.
Direction as corrected in Goti 13: the presentation engine carries all three
views (chain, mind map, graph) on the same pathway data, the pathway engine
feeds all three, theme stays shared, and the timing gate still stands — the
new views are taken once the investigation data is complete. The mind tree
stays the presentation for now; no chain or graph view is built in this slice.

## What this slice adds (additive, no clinical change)

- `features/pathway/PathwayEngine.kt` — the pathway layer. Owns the relation
  data as plain data, not tied to the tree: steps as nodes (layer-qualified
  keys, since shipped/local ids collide), CONTAINS and NEXT (chain order)
  relations, REFERENCES relations for each step's entity reference, its
  findings and its dose agents, and SHARED_REFERENCE relations plus a
  `sharedReferences` index for entities referenced by more than one step
  (shared findings/tests/treatments/organisms — the graph view's cross-links).
  Pure derivation from `PathModel`; nothing clinical is created or changed.
- `features/presentation/PresentationEngine.kt` — the presentation layer.
  Registers CHAIN, MIND_MAP and GRAPH on one interface (`PathwayRenderer`),
  with chain/graph unavailable behind the investigation-data timing gate.
  `resolve()` falls back to the mind map for a gated layout, so no half-built
  view is reachable. `renderMindTree` now resolves its layout through this
  engine; rendering itself is unchanged.
- `features/theme/PathwayTheme.kt` — the theme layer. One shared
  `PathwayTheme` (stage + line colours) over the existing Theme Studio
  accessors (`treeColor`/`treeLineColor`), so all three presentations share
  one palette.
- `features/pathway/RelationRanking.kt` — cross-condition relation ranking
  for graph/chain: shared findings/tests/treatments/organisms, rarity-weighted
  (IDF), top-20, first-line treatment outweighs second-line, sparse stays
  sparse, computed relations marked needs-review. Computation and data shape
  only; feeding it the corpus and rendering plug in behind the timing gate.
- `PathwaySplitTest` — JVM tests for containment/chain order/shared
  references, shipped/local key separation, the timing gate, theme
  delegation, presentation geometries, and relation ranking.

QA fixes on the rebased head (Soi Fon HOLD on f4dbfe32): findings/doses are
shipped-layer child rows loaded by shipped ids, so only shipped steps look
them up — a local step sharing a shipped id inherits none and fabricates no
shared-reference edge; a shared reference keeps the kind of its originating
reference (a shared finding stays FINDING, not CONDITION from its `CON:`
prefix); a cross-layer parent resolves to the layer that actually holds it
instead of dangling. Tests cover all three.

## Slice 2 — mind map consumes `PathwayGraph` (this branch)

Stage derivation now takes its structure from the pathway layer:
`MtBuildCtx` builds (or is handed) the `PathwayGraph` and derives visible
steps, roots and children for both the shipped tree and the local "Your
path" stage from graph nodes, instead of re-deriving them from `PathModel`.
`PathwayNode` gained `hidden` (from `step.isHidden`): the graph keeps full
data and the presentation filters hidden steps out, as before. Graph nodes
are already in (timingSort, id) order, so roots/children keep their order;
`all` keeps model order for the wrong-context evidence scan. The graph is
built only on a `buildMindStagesCached` cache miss (same LruCache(3)).
Clinical routing (the `stage*` functions), theme, and the chain/graph
timing gate are untouched; `MindStagesTest` output is the equivalence gate.
New `PathwaySplitTest` cases cover hidden shipped/local nodes, shipped/local
id collision in the derived structure, and cross-layer parents.

## Next slices (not in this branch)

1. Migrate the mind tree's colour call sites onto `PathwayTheme`.
2. Chain and graph renderers implementing `PathwayRenderer`, once the
   investigation data is complete (timing gate).
3. Batch items (2) reference test cases, (5) branch-only rebuild, (6) memory
   measurement, (8) rendering reductions, (9) large mind-map handling,
   (10) SavedStateHandle restore, (11) rendering test on PR #14's — separate
   slices/branches for Soi Fon QA, per Yamamoto's order.

Branch only, for Soi Fon QA. No merge by Byakuya; Yamamoto merges after QA PASS.
