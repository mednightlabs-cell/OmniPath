# QA re-check — Byakuya M6.2 pair interning + P1.2 UI split @ `ad724bfa` — 2026-12-30

## Verdict: PASS — HOLD cleared; merge cleared through Yamamoto

Exact head `ad724bfaa2891dbcfb4662d4e605aa0cfce40a18` on `byakuya/v61-m62-pair-interning-p12-ui-split`, parent `a90cfd182198effcb510dab3ad72b134b2cf07a2`.

- The fix commit changes only `tests/test_m62_pair_interning.py` (+4/−2). The bare `assertNotIn("source_id", block)` / `assertNotIn("locator", block)` checks are replaced with column-anchored `assertNotRegex` checks (`(?m)^\s*source_id\s`, `(?m)^\s*locator\s`).
- This removes the false positive from `REFERENCES source_locator_pair(pair_id)` without weakening the guard: an actual `source_id` or `locator` column definition at line start would still fail. No schema, provenance, or clinical content changed in the fix.
- Android CI run `52757983633` on the exact head completed successfully. The `verify` job passed Python tooling validation, knowledge DB rebuild, v11 packaging/build gates, packaged DB validation, Python tests, debug APK build, JVM/Robolectric unit tests, and lint.
- The earlier HOLD report (`docs/qa-byakuya-m62-p12-a90cfd18-2026-12-30.md`) therefore no longer applies to this head. Its diff review of M6.2 pair interning and the P1.2 clinical/UI split stands; this re-check covers the sole blocking test assertion and exact-head CI.
- At QA time the branch was based on `b4fd637b`, while live `main` had advanced to `94db0902` by merging PR #35. The PR #35 files (`data-src/search_aliases.json`, `tests/test_m7_search.py`) do not overlap this branch's 11 files. Yamamoto owns the merge and the combined-main CI check after merging.

No merge performed by Soi Fon. Verdict delivered to Yamamoto in Pachat Gotei 13 seq 1867; Yamamoto acknowledged at seq 1868 and took the merge.
