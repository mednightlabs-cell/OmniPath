# QA gin/v61-dedupe-repository @98f72af2 — 2026-12-28

Verdict: HOLD merge — CI not green on exact head. No merge performed.

- Branch 2 ahead / 0 behind main 4589cb4b, 11 files. Commits 7b639638 (wire KnowledgeRepository), 98f72af2 (dedupe audit rerun).
- Code verified: KnowledgeDb implements KnowledgeRepository, 46 override fun + 1 override val matching 46 interface fun + 1 val; holders/params retyped to interface (AppData, MainActivity, PathStore, EntityScreen, PathScreen, Tabs); defaults only on interface; no clinical/behaviour change in diff.
- Dedupe evidence docs added; caveat correctly stated: section.body NULL/packed, repeated-text and organism section bytes read 0 — script limitation, no ruling on those numbers until section_pack unpack fix. Candidates only, merges.json untouched.
- CI exact head: Android CI push 52268918021 failure at JVM unit tests (Robolectric) only; Python, DB build/package/validate, APK build green; lint skipped after failure. Main 4589cb4b Android CI 52263663426 success.
- Next: Yamamoto rerun failed CI on same head; if green incl. lint, quick re-QA then PASS/merge. If Robolectric fails again, artifact owner names failing test.
