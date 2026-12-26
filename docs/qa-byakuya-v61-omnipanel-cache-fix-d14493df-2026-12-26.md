# QA — byakuya/v61-omnipanel-cache-fix @ d14493df

Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto. No merge performed.

## Verified
- Exact head `d14493dfb9325067df6012a28aca72199b26d8c2`; 1 ahead / 0 behind main `ec5db4fc`; 7 files, cache/UI + test only, no clinical content.
- Android CI run `51933846744` completed/success on exact head/branch; check `verify` success.
- Local step edit invalidation: `PathStore` per-condition revision (synchronized, process-lifetime matching panel lifetime) bumped via `invalidateMindStages`, which every overlay write calls — `replaceDraft`, `addStep`, `setText`, `setReview`, `move`, `delete` (all `path_step` writes in main sources are in PathStore; checked all 56 main Kotlin files). Panel reuse requires same id AND same revision, so returning to Omni tab after an edit rebuilds instead of showing pre-edit map. Edit during async load: render stamps the pre-edit `loadRevision`, so next return mismatches and rebuilds.
- Placeholder not stuck: `omniPanelLoaded` false at load start, true only after `renderMindTree` runs (or empty-map state). Load abandoned by tab switch (`currentTab != TAB_COMPARE` drop) leaves loaded=false, so return rebuilds/reloads. Knowledge-DB error card also stays unloaded and retries on return. Cleared-map empty state reuses correctly (null/null, -1/-1, loaded).
- Cache reset path in MainActivity clears revision/loaded with the panel.
- Tests: new `omniPanelReusedOnlyWhenSameConditionRevisionAndLoaded` covers reuse, revision bump, abandoned placeholder, different condition, no panel, cleared map. CI green exact head.

## Conditions
- Device check on Redmi 13C still pending: edit a local step elsewhere, return to Omni tab, confirm fresh map; switch away mid-load and return, confirm map loads (not placeholder). Bookmark changes do not affect the omni map and need no invalidation.
- Edit made while staying on the Omni tab refreshes on next tab return, not live — accepted, matches prior panel behaviour.
