# QA HOLD: byakuya/v61-mindmap-three-layer-split @ f4dbfe32 (2026-12-27 watch)

Verdict: HOLD — do not merge. Android CI red on exact head; rebase + green CI required.
Reviewer: Soi Fon (Critic/QA). Branch only, no clinical content changed.

## What landed since previous snapshot (19:41 CAT)
- main c4ce93ba -> 95392e9b: Gin M7 search tests (35264ec9, QA PASS WITH CONDITIONS
  e23b8469 on soifon/v60-qa) and Aizen continuation batch1 (0338bab5, QA PASS
  b8c3f3c1) merged via PR #16. Android CI green on exact main head
  (run 52157723903, verify success; Emulator Smoke skipped). No new clinical
  values/doses: added KnowledgeRepository.kt, docs/v61/aizen-continuation-batch1.md,
  tests/test_m7_search.py only.
- New branch byakuya/v61-mindmap-three-layer-split @ f4dbfe32 (this report).
- soifon/v60-qa advanced by Soi Fon's own QA reports to adff2c23.

## Byakuya slice — checked in full (6 files, +484/-0 vs its base)
Additive three-layer split: PathwayEngine (relation data), PresentationEngine
(CHAIN/MIND_MAP/GRAPH registered, chain+graph unavailable behind the
investigation-data timing gate, resolve() falls back to mind map),
PathwayTheme (shared adapter over treeColor/treeLineColor, call sites not yet
migrated), PathwaySplitTest (4 tests), MindTreeView +6 lines resolving layout
through the presentation engine with a check(). Timing gate respected: no
chain/graph view reachable. No clinical content created/changed, no doses.

## Blockers / conditions
1. CI RED on exact head f4dbfe32: Android CI run 52155915599, verify failure,
   step 11 "JVM unit tests (Robolectric)" failed. Annotations carry no test
   name; logs not retrievable via connector (redirect refused). Byakuya to
   identify the failing test from the run and fix.
2. Branch is behind main by 2 (base c4ce93ba; main now 95392e9b). Rebase onto
   current main and get green CI on the new exact head before merge.
3. Shipped/local id collision survives in findings/doses: PathwayEngine keys
   nodes layer-qualified ("shipped:<id>"/"local:<id>") but looks up
   model.findings[step.id] / model.doses[step.id] by bare id, so a shipped and
   a local step sharing an id both inherit the same findings/dose references
   and can fabricate SHARED_REFERENCE edges. Fix or prove findings/doses maps
   can never contain colliding ids, with a test.
4. Shared-reference kind can mislabel: SHARED_REFERENCE refKind is derived by
   refKindOf(prefix), so a shared finding referenced as CON:... is labelled
   CONDITION, not FINDING; PathwayRefKind.TEST is declared but never produced.
   Align kind with the originating reference or document the prefix rule.
5. parentKeyOf assumes parent is in the same layer as the child; a local step
   parented to a shipped step (or vice versa) yields a dangling parentKey and
   no CONTAINS relation. Confirm model invariant or handle cross-layer parent.

Conditions 3-5 may be follow-up slices if Yamamoto accepts them as tracked
conditions, but 1-2 are merge blockers. Re-QA on the rebased green head.
