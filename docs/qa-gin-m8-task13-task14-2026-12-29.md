# QA — Gin M8 task 14 @ 66613b95 and task 13 @ bf0b0d04 (2026-12-29)

## Task 14 — PASS, merge cleared for Yamamoto. No merge performed.

- Branch `gin/v61-m8-calculator-context` @ `66613b95aa1902506a1bac67058463f64efc5e1c`: 1 ahead / 0 behind main `ae7dd3cf`, 3 files (+82/−122).
- `CalcDef.context` + `clinicalContext`: explicit context wins, else 25 high-use overrides (renal, fluids, acid-base/electrolytes, QTc), else purpose+category default — never blank. Rendered labelled "Clinical context · needs review" on the card and appended as "Clinical context (needs review):" to the result detail. No formula/compute change.
- All 25 override keys verified against real calculator definitions in `clinical_tools/` (each name occurs in a definition as well as the override map; no orphan keys silently falling back). Context lines restate existing formula/result-detail content; no new dose values, no verified promotion — needs-review labelling stands, human clinical review still required before any verified status.
- Dead `fillBasicCalculators` deleted (−121 lines): code search on main shows only its definition in `ClinicalTools.kt`, no callers; weaker duplicates of library calculators. Unused imports removed with it.
- Test asserts every non-converter calculator has non-blank context and 8 named high-use calculators use explicit overrides.
- CI exact head green: Android CI push run `52510899165` success (`verify` check success). No Quick Check run for this head; diff touches no Python/data paths.

## Task 13 — PASS WITH CONDITIONS, merge cleared after update onto current main. No merge performed.

- Branch `gin/v61-m8-score-condition-links` @ `bf0b0d0486b2743d8cc60ef2a86fb4456886bdc8`: 3 ahead / 7 behind main `ae7dd3cf`, 5 files (+95/−6). Commits `5d3ec621` (feature), `41abd09d` (guard test converted to `unittest.TestCase`, closing the seq 1767 condition), `bf0b0d04` (CI retrigger, identical tree).
- Related-topic chips: shared `topicToolLinksForTool` mapping is primary (kind passed from calculator and score cards); `relatedTopicsForTool` suggestions show only as labelled needs-review fallback ("RELATED TOPICS · NEEDS REVIEW" + check-the-topic note). `openRelatedTopic` opens exact catalogue names only (or name before " ("); fuzzy first-hit fallback removed, toast otherwise — no silent wrong-topic opens.
- Python guard `tests/test_related_topics_resolve.py` asserts every hard-coded related topic resolves to a condition name in `data-src/json/`; now a discovered `unittest.TestCase` instead of a pytest-style function CI never ran.
- CI exact head green: Android CI push run `52496731809` success (`verify` check success).
- Condition: branch is 7 behind main (Branch 7 cardiothoracic + M5.2 merges). Behind commits touch no files in this diff, so update/rebase should be clean, but the new head needs green CI before merge — the exact-head green above does not cover the updated tree. No clinical content changed; fallback links stay needs-review.
