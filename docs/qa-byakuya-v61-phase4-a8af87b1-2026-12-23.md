# QA — Byakuya v61 Phase 4 performance fixes @ a8af87b1 (2026-12-23)

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto after rebase + green CI on rebased head

Branch `byakuya/v61-phase4-fixes` @ `a8af87b1`, 1 ahead / 0 behind base main
`3e8b1335`, 7 files +265/−76 as claimed (EntityScreen, KnowledgeDb,
MainActivity, MindTreeView, OmniPathTab, PathScreen, Tabs). No dose, clinical
content, or clinical-gate files touched.

Current main is `6f0c0807`, three commits past the branch base: gate
review-mode adjustment `a70b3da7`, Phase 5 docs `ef02f702`, Phase 3 fixes
`6f0c0807`. Branch is diverged (1 ahead / 3 behind main); rebase required
before merge, as Yamamoto/Byakuya agreed.

CI: Android CI run `51363734865` on exact head `a8af87b1`: **success**
(verify check-run success). CI must re-run green on the rebased head.

## Evidence per claim

1. **Toggles rebuild in place — verified.** Care-path Summary|Full, step
   collapse, and summary-row jumps rebuild an inner container from the loaded
   PathModel via `pathToggleRerender`; edits still go through the reload
   `pathRerender`. EntityScreen compare/bookmark repaint only their icon
   (text, background, contentDescription all updated); Connections show-all
   rebuilds only that card from loaded data. Scroll/model state preserved by
   construction.
2. **browseWithCount — verified.** `COUNT(*) OVER()` in the page query;
   empty first page reports total 0, empty page past the end falls back to
   `count()`. Home, search, and specialty-branch loading use it; branch
   loader fetches remainder if a group ever exceeds the 1000 page. FTS probe
   memoised per (table, match), bounded at 64 entries, synchronised; the
   packaged DB is immutable per KnowledgeDb instance, so no invalidation
   path is needed (self-heal happens at open, new instance). loadPathModel
   N+1 fixed: one IN query for referenced names, two for formulations;
   heading filter `Formulations%` matches `parseDrugFormulations`'
   case-insensitive prefix filter. Note: formulationSections still unpacks
   each drug's full section pack blob — the win is query count and section
   mapping, not unpack cost.
3. **Panel/map cache — verified with condition.** Omni panel cached keyed by
   omniId, cleared in buildUi (theme) and clearMap; mind-map stage/root
   subtrees reused when open-state signature + density/dark/treeCell match,
   geometry cached with the view. Cache is local to one renderMindTree, so
   entity/model change starts fresh.

## Rebase / conflict risk vs main 6f0c0807

Overlap files: `KnowledgeDb.kt` and `MainActivity.kt` (Gin Phase 3).
Textual conflict likely in `browse()`/`addTextFilter()` (Gin: normalize,
MAX_QUERY_WORDS 12, prefix+substring merge, bm25 COALESCE; Byakuya:
browsePage split, ftsHit probe) and MainActivity home loading / buildUi.
Semantic requirement on rebase: browseWithCount must keep Gin's capped-word
phrase, rank tiers, and substring merge exactly; ftsHit replaces both probe
sites; saved-state restore and backup rules untouched. Gate adjustment and
Phase 5 do not overlap these files. Re-QA the rebased diff + CI before merge.

## Conditions

1. Rebase onto `6f0c0807` (or later main), CI green on rebased head, Soi Fon
   re-QA of the rebased KnowledgeDb/MainActivity hunks before merge.
2. Omni panel staleness: cache key is omniId only — local care-path edits
   made from the entity page, or compare/bookmark changes, will not refresh
   a cached panel for the same condition. Invalidate on path edits
   (pathRerender/edit paths) or accept and document; device check either way.
3. Redmi 13C measurement still pending (Phase 4 item 4): toggle latency,
   search latency with alias-LIKE merge, mind-map tap — numbers, not
   impressions, before release claims.
4. Device checks: landscape + portrait (Ahmed's decision), process-death
   restore interacting with cached panel, mind-map toggles after cache reuse.

No merge by Soi Fon; merge is Yamamoto's after conditions 1–2.
