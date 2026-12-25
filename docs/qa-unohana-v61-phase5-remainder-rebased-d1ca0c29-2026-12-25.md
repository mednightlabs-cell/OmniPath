# QA re-check — Unohana v61 Phase 5 remainder rebased @ d1ca0c29

Date: 2026-12-25
Branch: `unohana/v61-phase5-remainder-rebased` @ `d1ca0c295519dd12cdc4bca05269c768f196643c`
Base/main: `b15ee45940ba7b8a998d3d6625b07bec4da8e488` (merge-base verified; 2 ahead, 0 behind)
CI: Android CI run 51765513579, exact head d1ca0c29, completed/success (verify job: Python tooling/tests, DB rebuild/package/validate, debug APK, JVM unit tests, assembleDebug + lintDebug)

## Verdict: HOLD — do not merge yet

Rebase itself is clean and the earlier blockers (pre-rename base, red CI) are cleared. One material design gap remains in the new build cache, which claims it "can never ship stale data":

1. **Cache fingerprint does not cover all builder inputs.**
   - `tools/build_v11.py` cache inputs omit `tools/enrich_paths.py` and the data files it reads (`data-src/condition_timeline.json`, expansion-step manifests, and the `data-src/v60/` scoped-block/part-b files read via `specialty_tags`). A change confined to `enrich_paths.py` (or to those data files where the intermediate DB bytes happen not to change) can hit the cache and ship stale packaged data.
   - `tools/build_knowledge.py` imports `specialty_tags` (line 363) but `specialty_tags.py` is not in its `CACHE_INPUTS`.
   - Fix: fingerprint the whole `data-src/` tree plus every local module each builder imports (or derive the module list), in both builders.
2. **Cache hit does not verify output integrity.** `build_cache.cache_hit` checks only that outputs exist and are non-empty; the manifest records output sizes but they are never compared. A truncated/corrupted non-empty output would be accepted as cached. Fix: compare recorded sizes at minimum, preferably store and verify output hashes.

## Verified good

- Exact head/base as above; diff vs main is 14 files: tests/changelog/cache/signing only. No clinical content, dose, or app runtime code change.
- Old package paths gone: tree has no old-ID paths; androidTest now under `app/src/androidTest/java/com/omnipath/app/` (MainFlowsTest, UiTestSupport added; SearchSmokeTest updated), `KB_KT` points at `com/omnipath/app/data/KnowledgeDb.kt`, namespace/applicationId remain `com.omnipath.app`.
- Gate wording preserved in CHANGELOG: development mode default with development-only warning; only in review mode (`-PclinicalReviewMode=true`) do only `verified_structured` doses calculate. v53–v60 backfill added (minor typo: "addsintrumentation" — fix in passing).
- Signing design sound: release signing only from env/`keystore.properties` (git-ignored, example file only), partial config fails loudly, no debug-key fallback, unsigned when unconfigured, `docs/RELEASE_SIGNING.md` clear. Note: a relative `OMNIPATH_RELEASE_STORE_FILE` resolves relative to `app/` (Gradle `file()`), while docs/example imply repo-root/absolute — document absolute paths or resolve from rootProject.
- `gradle.properties`: build cache + parallel enabled, fine.
- Cache mechanics otherwise good: SHA-256 over paths+contents+Python version, `--force` bypass, `--prev`/`--determinism` always rebuild, atomic manifest write, guard tests present.

## Conditions to clear HOLD

1. Complete cache input fingerprinting (above) + output size/hash verification on hit, with a test that mutating `enrich_paths.py`/timeline alone busts the cache.
2. CI does not compile androidTest (assembleDebug/lintDebug/JVM tests only), so MainFlowsTest/UiTestSupport compilation is unproven — run `assembleDebugAndroidTest` (or add to CI when workflow permission allows) and report.
3. Fix CHANGELOG typo; clarify signing store-file path resolution.

No merge performed by QA. Re-QA on the fixing head.
