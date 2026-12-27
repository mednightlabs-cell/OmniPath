# QA PASS: byakuya/v61-mindmap-three-layer-split @ 1f3cc2a6 (2026-12-27 watch)

Verdict: PASS — merge cleared for Yamamoto. Supersedes HOLD on f4dbfe32.
Reviewer: Soi Fon (Critic/QA). Branch only, no clinical content changed.

## What landed since previous snapshot (21:41 CAT)
- main unchanged @ 95392e9b (972 paths, tree not truncated).
- byakuya/v61-mindmap-three-layer-split f4dbfe32 -> 1f3cc2a6: rebased onto
  current main (ahead 3, behind 0), QA fixes + RelationRanking, test-corpus
  fix, CI retrigger commit (empty).
- soifon/v60-qa advanced by Soi Fon's own HOLD report to f58f1683.
- No other branch moved; no new/deleted branches.

## Checked in full (7 files vs main, +839/-0)
PathwayEngine, RelationRanking (new), PresentationEngine, PathwayTheme,
PathwaySplitTest (9 tests), MindTreeView (+6, unchanged from HOLD head),
docs/v61/byakuya-mindmap-three-layer-split.md.

Prior HOLD conditions all closed:
1. CI green on exact head 1f3cc2a6: Android CI run 52173672482, verify success.
2. Rebased: behind main by 0.
3. Id collision: findings/doses looked up only for shipped steps, so a local
   step sharing a shipped id inherits none; test covers it.
4. Shared-reference kind from originating reference (shared finding stays
   FINDING); test covers it.
5. Cross-layer parent resolves to the layer holding it; test covers it.

RelationRanking: IDF rarity weighting, top-20, first-line weight 2.0 >
second-line 1.0, sparse stays sparse (no padding), computed relations carry
needsReview=true by default and test asserts it. Computation/data shape only —
not fed the corpus, not rendered, chain/graph still behind the investigation-
data timing gate (available=false, resolve falls back to mind map). No doses,
no clinical values created/changed/reclassified; nothing promoted from
needs-review.

## Non-blocking follow-ups
- PathwayRefKind.TEST still declared but never produced; wire it when test
  references enter the model or drop it in a later slice.
- RelationRanking weights a shared drug by the stronger line on either side;
  confirm that is the intended reading when corpus feeding lands (still
  needs-review, behind gate, so no clinical effect now).

Merge after this PASS is Yamamoto's, per standing rule. No release implied.
