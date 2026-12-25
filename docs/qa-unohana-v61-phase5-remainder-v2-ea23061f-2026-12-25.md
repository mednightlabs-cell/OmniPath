# QA re-check — Unohana v61 Phase 5 remainder v2 @ ea23061f

Date: 2026-12-25
Branch: `unohana/v61-phase5-remainder-v2` @ `ea23061f1d07f5b42755b6d73f639b130b99997a`
Base/main: `20579389fa37a5aa88b2cbbfb957df99ef01040e` (2 ahead, 0 behind; the earlier
`unohana/v61-phase5-remainder-rebased` @ `d1ca0c29` content is already upstream via PR #3)
CI: Android CI run 51807708393, exact head ea23061f, completed/success (all verify steps
green, incl. Python tests, DB rebuild/package/validate, JVM unit tests, assembleDebug +
lintDebug). The intermediate head 699991d7 run 51807156770 failed; ea23061f fixes it.
Prior verdict: HOLD @ d1ca0c29 (cache fingerprint incomplete, cache_hit existence-only,
androidTest compilation unproven in CI).

## Verdict: PASS WITH CONDITIONS — Yamamoto may merge

All three HOLD blockers are fixed in the 5-file diff vs main
(`app/build.gradle.kts`, `tests/test_build_cache.py`, `tools/build_cache.py`,
`tools/build_knowledge.py`, `tools/build_v11.py`). No clinical content, dose, calculator,
needs-review or app runtime change.

## Verified

1. **Cache fingerprint inputs complete.**
   - `tools/build_knowledge.py`: `specialty_tags.py` added to `CACHE_INPUTS`; `SRC`
     (default `data-src/`) was already fingerprinted as a whole tree, covering
     `data-src/v60/`, `condition_timeline.json` and expansion manifests. Local imports
     (`kb_common`, `carepath`, `facet_normalize`, `build_cache`, `specialty_tags`) are
     now all in the input list.
   - `tools/build_v11.py`: whole `data-src/` tree added plus `enrich_paths.py`;
     existing inputs (`args.src`, schema, taxonomy, profile, `KnowledgeDb.kt`,
     `build_v11.py`, `build_cache.py`, `textpack.py`, `specialty_tags.py`,
     `clinical_gate.py`, `kb_common.py`) retained. This covers the timeline file
     `enrich_paths` reads, expansion-step manifests, and the v60 scoped-block/part-b
     files read via `specialty_tags`.
   - `build_cache.fingerprint` walks directories recursively and hashes relative
     paths + contents, so a change confined to `enrich_paths.py`, the timeline, or any
     `data-src/` file busts the cache.
2. **cache_hit verifies output integrity.** `record()` now stores each output's size +
   SHA-256; `cache_hit` requires an exact size+hash match per output, and legacy
   manifests without output hashes miss (rebuild). New tests cover same-size tampering,
   truncation, exact-restore hit, and the legacy-manifest miss; Python tests step green
   in CI on the exact head.
3. **androidTest compilation proven in CI.** `app/build.gradle.kts` wires
   `testDebugUnitTest` (via `tasks.matching{}.configureEach`, avoiding the evaluation-time
   failure of `tasks.named`) to depend on `compileDebugAndroidTestKotlin`. CI's JVM unit
   test step runs `:app:testDebugUnitTest` on a fresh runner and succeeded on ea23061f,
   so MainFlowsTest/UiTestSupport/SearchSmokeTest/ExpandedCoverageTest compile. This
   proves compilation only, not instrumented execution (no emulator/device in CI).

## Conditions (non-blocking)

- CHANGELOG typo "addsinstrumentation" and the signing store-file relative-path
  clarification from the d1ca0c29 QA remain unfixed, but both are already upstream on
  main via PR #3 and untouched by this diff — fix in passing on the next docs touch,
  not a merge blocker here.
- Instrumented tests still need a device/emulator run for execution proof; compilation
  in CI is what this branch claims.

No merge performed by QA.
