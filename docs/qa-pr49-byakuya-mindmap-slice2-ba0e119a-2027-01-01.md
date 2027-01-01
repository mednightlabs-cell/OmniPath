# QA PR #49 Byakuya mind-map Slice 2 @ ba0e119a — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2027-01-01.
- PR: #49 `byakuya/v61-mindmap-slice2-pathway-feed`, live head `ba0e119aaf3f90402dcdb2f5b4b612ec53c01186`, PR base `ec5e884440247e36eddae3001447e91a135630bd`, live main `e13e88990a8ffbef42727f2ab78d2cae9f84b359`. Open, not draft, mergeable / mergeable_state clean, 1 commit (parent = `ec5e8844`), 4 files, +152/-24. This verdict covers exact head `ba0e119a` only.
- CI green on exact head, verified live: Android CI push run 53121069840 SUCCESS, Android CI pull_request run 53121080128 SUCCESS (job `verify`, incl. JVM unit tests (Robolectric), lint, debug APK), Quick Check run 53121080227 SUCCESS; 3/3 check-runs completed/success on `ba0e119a`.
- Verdict: **PASS WITH CONDITIONS** — merge cleared through Yamamoto only after the rebase/fresh-CI condition below. Soi Fon performed no merge. This is not a clinical PASS; no content was verified or promoted.

## Verified live

- Diff is exactly the claimed slice: `MindTreeStages.kt` (+52/-16), `pathway/PathwayEngine.kt` (+3/-0), `PathwaySplitTest.kt` (+77/-2), `docs/v61/byakuya-mindmap-three-layer-split.md` (+20/-6). No clinical content, schema, dose, theme, renderer, RelationRanking, `cleanBranches`, neg-evidence or dose-logic change. The 8 shipped `stage*` clinical-routing functions are untouched; `stageLocal` changes only its structure source.
- PathwayGraph consumption is real: `MtBuildCtx(model, graph = PathwayEngine.build(model))` derives `all`/`byId`/`kids`/`roots` (shipped) and `localAll`/`localKids`/`localRoots` ("Your path") from `graph.nodes`, mapping nodes back to the model's own `PathStep`s by layer (`shippedById`/`localById`), so shipped/local id collisions cannot cross-contaminate. No per-node `childrenOf()`; index maps derived once per context.
- Hidden handling: `PathwayNode.hidden = step.isHidden` (`reviewStatus == 2`) is the only PathwayEngine change; the graph keeps hidden nodes in both layers and the presentation filters them out, as before. `PathwayNode(` has a single construction site (the engine), so no other caller can pass a wrong `hidden`.
- Ordering equivalence: engine nodes are sorted shipped-before-local, then `(timingSort, id)` within a layer, so `roots`/`kids`/`localRoots`/`localKids` keep the previous sorted order; `all` is explicitly re-sorted to model order, which the wrong-context evidence scan reads. `localAll` is now in graph (timing) order instead of model order, but its only use is the emptiness check in `stageLocal`.
- Parent resolution equivalence: same-layer parent (including a hidden or absent parent, which keeps the same-layer key) lands in `kids`/`localKids` exactly as the old `parentId` grouping; a cross-layer-only parent is dropped from the other layer's tree. The old raw `kids` map held that cross-layer entry under an id with no step in that layer, so it was unreachable from roots/descendants/neg-evidence lookups — observable output is unchanged, and the new test pins it.
- Independent equivalence check: a local re-implementation of the old vs new derivation over 20,000 random models (hidden steps, cross-layer/absent parents, shipped/local id collisions, timing ties, shuffled model order) showed zero differences in `all` (order included), `roots`, `localRoots`, and reachable children in both layers.
- `MindStagesTest` equivalence gate is byte-identical: blob `034de179d45bbd7f644708a32d2b8ed890fa7e4c` at base `ec5e8844`, head `ba0e119a` and main `e13e8899` (21 tests, unmodified), and it ran green in the exact-head Android CI `verify` JVM unit-test step.
- New tests are on-point (PathwaySplitTest 9 -> 12): hidden shipped/local nodes stay in the graph but out of mind-map structure; shipped/local id collision separates in the derived structure; cross-layer parents stay out of the other layer's tree while both steps remain visible members of their own layer. The fixture's `hidden` flag maps to `reviewStatus = 2`, matching `isHidden`.
- Stale-base check: main `e13e8899` is 4 commits ahead of the PR base `ec5e8844` (specialty siblings, myasthenia-thymoma links and follow-ups), with zero file overlap with this PR, and all 4 PR files are blob-identical between `ec5e8844` and `e13e8899` — a rebase should be conflict-free, but the merged tree is not what exact-head CI tested.

## Conditions

1. Rebase `byakuya/v61-mindmap-slice2-pathway-feed` onto live main (`e13e8899` or newer) and get fresh green CI on the rebased exact head before merge. If the rebase changes the diff beyond the base move, exact-head re-QA is required; a clean rebase with the same 4-file diff carries this verdict.
2. Needs-review landing only; no clinical PASS. Nothing here promotes any content to verified.
3. Merge through Yamamoto only; no merge by Soi Fon or Byakuya.

## Notes (non-blocking)

- The PR/docs claim "graph is built only on a `buildMindStagesCached` cache miss" is not quite true: `MtBuildCtx` is also constructed directly by `investigationDifferentialLanes` (EntityScreen) and `buildMindStages`, and each such construction now also builds the full `PathwayGraph` (relations/shared references included, which the mind map does not read). Correctness is unaffected; it is a small extra derivation per entity-page investigation-lanes call. Worth a wording fix in the doc, and optionally a structure-only graph build if profiling ever flags it.
- Equivalence relies on the pre-existing layer invariant (steps in `model.shipped` carry `shipped = true`, `model.local` carries `shipped = false`, ids unique within a layer), which slice 1's layer-qualified keys already assume; `loadPathModel`/`PathStore` maintain it.
- Device check of the mind map / "Your path" rendering remains part of Ahmed's pre-release device pass; CI + unit tests cover the derivation contract only.
