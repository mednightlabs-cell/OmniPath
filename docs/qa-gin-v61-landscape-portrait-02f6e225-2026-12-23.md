# QA — Gin v61 landscape/portrait (02f6e225) — 2026-12-23

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

Ahmed confirmed 2026-12-23: app runs both landscape and portrait.

## Verified live

- Branch `gin/v61-landscape-portrait` @ `02f6e2257ebc2940f0e36527d139633d57968dd6`.
- Main @ `6f0c0807` (Phase 3 merge; Phase 4 not yet merged). Compare: 1 ahead / 0 behind, merge-base `6f0c0807`.
- Diff: exactly one file, `app/src/main/AndroidManifest.xml`, +1/−1 — `android:screenOrientation="portrait"` removed from `.MainActivity`. No other activity exists in the manifest.
- No dose, clinical content, gate, or backup changes. Backup attributes (`allowBackup`, `dataExtractionRules`, `fullBackupContent`) untouched.
- No layout/resource changes: no `layout-land`/`values-land` resources in the 925-path tree; UI is programmatic, so landscape reuses the same views.

## Rotation behaviour

- No `android:configChanges` and no `onConfigurationChanged`: rotation recreates the activity (standard Android behaviour, correct default — layouts re-measure for the new aspect).
- Recreation interacts correctly with Gin's Phase 3 saved state (already on main): `savedInstanceState != null` skips splash replay and restores tab, entity nav stack, search text/mode/scope, symptom terms, compare selection. Rotation therefore lands back where the user was.
- Byakuya's Phase 4 cached Omni panel / mind-map branch rebuild is not on main yet; when it lands, its caches are activity-scoped and will rebuild on rotation — performance cost only, no correctness issue expected, but re-check in that QA.

## CI

- Android CI run `51370783407` on exact head `02f6e225`: **success** (build gates, packaged DB validation, Python tests, debug APK, JVM Robolectric tests, assemble + lint).

## Conditions (not merge-blocking)

1. Device landscape check still required before release: rotate on Redmi 13C through Explore, entity detail, care path/mind-map, and calculator; confirm no clipped/overlapping programmatic layouts at landscape aspect. Not evidenced in branch or CI.
2. Calculator/tool inputs are not in saved state (deferred in Phase 3): rotation loses typed weight/age inputs. Acceptable for merge; fix with the deferred per-tool saved-state plumbing, or note in release.
3. Re-check rotation against Byakuya Phase 4 caches when that branch is QA'd.

No merge by Soi Fon.
