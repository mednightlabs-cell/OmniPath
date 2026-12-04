# Omni Path v21 remediation notes

## Applied in this archive

1. **Complete database content fingerprint** — the build identifier now hashes deterministic rows from entity, perspective, section, alias, facet, edge, inverse-relation, system and organism-profile tables, plus the packaged vocabulary asset and schema version. Alias, facet, edge, profile or vocabulary edits now invalidate installed database copies.
2. **Safer offline database installation** — the packaged DB is copied to a versioned temporary file, checked before replacement, and the prior working database is preserved until the new file is moved into place. Validation uses the normal `entity` table because this project uses contentless FTS4 tables whose inverted-index diagnostic is a documented SQLite limitation.
3. **Pharmacology recovery visibility** — `docs/build_report.json` now contains all 229 recovered stray statement groups, their source block, inferred kind, original rows, reason and an explicit `UNREVIEWED` disposition. The records are not silently discarded from the audit trail. This is not clinical validation; review is still mandatory.
4. **Correct Word export** — the former `.doc` plain-text export was replaced with a genuine editable OOXML `.docx` package for organism details and comparisons. TXT remains UTF-8. Export cancellation and null destination handling now clear pending export state safely.
5. **Release checks and CI** — added `.github/workflows/android-ci.yml`, `tools/verify_release.py`, and a Python test fixture. CI rebuilds the offline database, checks source tooling and database/FTS coverage, and runs Android debug assembly + lint with Gradle 8.9 / JDK 17.
6. **Documentation consistency** — project name and documented knowledge build ID updated.

## Validation performed here

- `python -m compileall -q tools` — passed.
- `python -m pytest -q tests` — passed (1 test).
- `python tools/build_knowledge.py` — passed; generated build ID `s3-897f2e3b5bf8912f2c75410a`; 2,637 entities; zero dangling edges; complete FTS docsize coverage.
- `python tools/verify_release.py` — passed structural/content-version checks and explicitly reports 229 unreviewed pharma groups.

## Not claimed / remaining work

- Android Kotlin compilation, APK assembly, emulator/device testing and lint were **not run in this environment** (no Android SDK/Gradle installation was available). The new CI workflow is intended to perform those checks on GitHub.
- The large UI-thread database paths identified in the audit (suggestions, library search, entity detail and comparison rendering) still need a coordinated lifecycle-aware coroutine/ViewModel refactor and device profiling. They were not mechanically rewritten here because the UI currently shares mutable Activity state across screen extensions; a blind conversion risks regressions.
- The 229 pharmacology groups and the paediatric salvage ledger still require qualified clinical/editorial review. Do not publish the content as clinically verified until each row has a documented disposition and the dose/interaction data has been checked against current authoritative sources.
- A Gradle wrapper JAR could not be provisioned in this offline environment. CI uses a pinned Gradle 8.9 distribution directly; add the official wrapper files when the build environment can generate and verify them.
