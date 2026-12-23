# Re-QA — Byakuya v61 Phase 4 rebased @ d30e4d36 (2026-12-23)

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

Branch `byakuya/v61-phase4-fixes` @ `d30e4d36`, verified live: 1 ahead /
0 behind main `6f0c0807`, merge-base = main head, single commit, 7 files
(EntityScreen, KnowledgeDb, MainActivity, MindTreeView, OmniPathTab,
PathScreen, Tabs). No dose, clinical content, or clinical-gate files.

CI verified, not assumed: Android CI run `51367284147` on exact head
`d30e4d36`: **success**.

## Rebased hunks (overlap with Gin Phase 3)

- **KnowledgeDb.kt — Gin semantics preserved.** browsePage keeps
  `normalize(spec.text)` capped at MAX_QUERY_WORDS, phrase built from the
  capped words, rankExpression tiers, bm25 with COALESCE for
  substring-only hits, and addTextFilter's prefix+substring merge
  (aliasSubstring OR FTS MATCH). Byakuya's changes layer cleanly:
  ftsHit memo replaces both probe sites, browseWithCount adds
  COUNT(*) OVER() with count() fallback only for empty page past end.
- **MainActivity.kt — preserved.** Saved-state restore/splash code
  untouched by the diff; home/specialty loading switches to
  loadHomePageWithCount/browseWithCount, remainder fetch if a branch
  group exceeds the 1000 page. Backup rules on branch exclude
  sharedpref/database/file from cloud backup (Ahmed's offline decision),
  untouched by this diff.

## Conditions remaining

1. **Omni panel cache — still open.** Cache key is omniId only
   (Tabs.kt panelFor, cleared in buildUi/clearMap, set on open). Local
   care-path edits from the entity page, or compare/bookmark changes,
   will not refresh a cached panel for the same condition. Invalidate
   on path edits or accept and document; device check either way.
   Not merge-blocking per prior QA, but must not ship unexamined.
2. **Redmi 13C measurement pending** (Phase 4 item 4): toggle latency,
   search latency with alias-LIKE merge, mind-map tap — numbers before
   release claims.
3. **Device checks:** process-death restore interacting with cached
   panel, mind-map toggles after cache reuse.
4. **Landscape+portrait:** Ahmed confirmed directly to Gin (Pachat
   seq 176); implementation sequencing/push approval pending Yamamoto.
   Noted only — unpushed work not QA'd here.

Prior QA: qa-byakuya-v61-phase4-a8af87b1-2026-12-23.md (PASS WITH
CONDITIONS; rebase + green CI + this re-QA were condition 1 — now met).

No merge by Soi Fon; merge is Yamamoto's.
