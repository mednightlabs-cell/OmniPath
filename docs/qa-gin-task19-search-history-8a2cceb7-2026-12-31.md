# QA Gin 6C task 19 search-history management @ 8a2cceb7 — PASS

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Found by the 19:41 CAT OmniPath watch; commit message states "CI + Soi Fon QA pending" (Yamamoto bundle 18-23, audit seq 1990). No merge by Soi Fon; PR opening and merge are Yamamoto's after this PASS.
- Branch: `gin/v61-6c-search-history` @ `8a2cceb707117866273e308d9d4ea3a0714c132c`, 1 commit ahead of current main `823c30f8cfe772763f10b3fb014c03b36bddf6d5`, 0 behind. 3 files, +76/-4: `MainActivity.kt` (+1), `SavedLists.kt` (+30/-4), new `SearchHistoryTest.kt` (+45). No data/clinical content in the diff.
- CI green on exact head: Android CI run 53008508621 completed/success on branch `gin/v61-6c-search-history`, head_sha `8a2cceb7...`; check-run `verify` completed/success on `8a2cceb7`.

## Verified

- Show-all beyond 12: `visibleHistory` shows the first `HISTORY_COLLAPSED_COUNT = 12` entries collapsed and all stored entries when expanded; the toggle row ("Show all N searches" / "Show fewer searches") renders only when `historyHasMore` (size > 12), and flips `historyExpanded` then refreshes. History is stored newest-first and capped at 50 on write (`Tabs.kt`), so expanded view is bounded.
- Per-item delete, history: each history row gets the existing `savedDeleteAction` ("×", same as bookmarks) as trailing view; tap removes that entry via `removeHistoryEntry` (case-insensitive `removeAll`, matching the case-insensitive dedupe on write in `Tabs.kt`), then `persist()` and refresh. No whole-list clear needed; the existing section clear-all is untouched.
- Per-item delete, recently viewed: both recent row kinds (knowledge entity `id` with `:`, and organism id) get the same delete action; tap does `recent.remove(id)`, `persist()`, refresh. `recent` is deduped on write (`addRecent` removes before `addFirst`, cap 20), so removing the single stored occurrence is correct.
- Persistence: `persist()` writes both `history` and `recent` ordered lists to preferences, so per-item deletions survive restart; restore path (`getOrderedList`) is unchanged.
- Empty/boundary states: empty history still shows the "No searches yet" empty row (no toggle row is added at size <= 12, so `childCount == 0` check still works); deleting down to 12 or fewer removes the toggle and shows all remaining entries.
- Tests: `SearchHistoryTest` covers collapsed first-12 (including 5-entry and empty), expanded all-50, `historyHasMore` boundary at exactly 12 vs 13 and empty, and case-insensitive single removal leaving other entries (including a near-match "SEPSIS care") plus missing-entry no-op. UI wiring (row/delete/toggle) is compile-covered by CI; no instrumented/device run was performed in this QA.

## Non-blocking notes

1. `historyExpanded` is in-memory only and is not reset when the list shrinks to <= 12 or is cleared; if history later grows past 12 in the same session it reopens expanded with "Show fewer searches" available. No data loss; a reset on shrink/clear would be tidier.
2. The "×" delete action has no content description (pre-existing pattern, same as bookmark delete); accessibility label is a follow-up for Yamamoto/Gin, not a landing blocker.

## Verdict

PASS for merge by Yamamoto. Any new head needs fresh CI + re-QA on the exact head.
