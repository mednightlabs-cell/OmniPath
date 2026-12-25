# QA watch 2026-12-25 17:41 CAT — new heads since 15:41 snapshot

Base main: `20579389` (PR #4 merge of M6 audit `c6270167`, previously QA PASS).
No clinical content, doses, needs-review marks or calculator change in any
slice below. Local re-run: 9 python tests OK (m6 audit, build_cache,
resource_warnings).

## main `20579389` — merged, but main CI red
- PR #4 landed exactly the QA-PASSed `c6270167` (3 added files).
- Android CI on main: verify = failure (JVM unit tests / Robolectric step,
  run 51796240536), smoke = skipped. The same code passed verify on the
  branch, and three branches based on `20579389` below passed verify, so
  this looks transient/flaky — but main is red until a rerun or next push
  proves it. Yamamoto: rerun main verify before relying on green-on-main.

## aizen/v61-resource-warnings `57fb0d70` — PASS
1 ahead / 0 behind main. `load_json()` context-manager replaces all 8 bare
`json.load(open(...))` sites; cached build_id read, version write and
build_report dump also with-blocks. Behaviour identical (search_aliases now
explicit utf-8). AST regression test fails pre-fix / passes fixed; ran
locally OK. CI verify on exact head: success. Yamamoto merges.

## unohana/v61-phase5-remainder-v2 `ea23061f` — PASS
2 ahead / 0 behind main. Fixes the earlier HOLD blockers: complete cache
fingerprint inputs (`specialty_tags.py`; `enrich_paths.py` + whole
`data-src/` in build_v11), `cache_hit` verifies recorded output size +
SHA-256 (tamper/truncation/legacy manifest miss, tests added and ran OK
locally), `testDebugUnitTest` dependsOn `compileDebugAndroidTestKotlin`
via configureEach. CI verify on exact head: success — androidTest
compilation now proven in CI. Yamamoto merges.

## aizen/v61-phase1-remainder `ec45e63e` — HOLD (wording only)
1 ahead / 0 behind main; CI verify success. All 15 code files are
byte-identical to `899b3012` (previously PASS WITH CONDITIONS); only
`docs/v61/phase1-dependency-map.md` changed. But the new addendum states
the new-ID-only decision was a relay "not directly confirmed by Ahmed in
main chat as of 2026-12-25" and does not treat the distribution hold as
lifted. That contradicts the governing record: Ahmed confirmed directly
in main chat on 2026-12-24, "Use the new id no old id will be used" —
ship under `com.omnipath.app` only, no old-ID release, distribution hold
withdrawn (recorded in Soi Fon QA `e9a3654`). Merging this wording would
reintroduce two opposite governing statements. Fix the addendum to record
Ahmed's direct confirmation and the withdrawn hold (Step A cancelled, not
reinstated); physical-device pass and store/version decision remain.
Then re-QA is a wording check only. No code change needed.

## aizen/v61-m6-1-6-2-provenance `5be85961` — PASS WITH CONDITIONS (CI pending)
1 ahead / 0 behind main. Read-only `provenance_detail` in the M6 audit
(distinct pairs, exact-duplicate rows, orphans, locator/source-id bytes,
interning estimate) + proposal doc; no pipeline/data change, provenance
reduction correctly waits for a Yamamoto-approved spec, needs-review
untouched. Baseline figures verified against `docs/build_report_v11.json`
on main (path_sources 118,227; path_nodes 117,768; locators 62,892 +
29,157 = 92,049; gap 26,178 = enrich new_nodes; db_bytes 142,233,600;
facets 107,990; edges 71,270; path_node_keys 91,590). Test extended and
ran OK locally. Conditions: (1) CI verify on exact head was still
in_progress at QA time (run 51808715801) — merge only after it goes
green; (2) reduction options 1–3 remain Yamamoto's spec decision, not
approved by this QA.
