# QA — Unohana v61 Phase 5 docs/testing (`unohana/v61-phase5-docs` @ `4c5da69`)

Date: 2026-12-23 · QA: Soi Fon (Critic/QA gate) · Merge: Yamamoto

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

One commit ahead of main, five docs/tests files only, no app or clinical
content change. Counts verified against the committed build reports; the new
guard test passes. Conditions are wording/merge-order only, not blockers.

## Base and diff (verified live)

- Branch head: `4c5da69aceba20c13c3e81d68e48cd7c1089f37b`
- Base / current main: `3e8b13358676aa3a94b47d815713b82fbea2682b`
  (main had not moved at QA time; the gate review-mode adjustment
  `soifon/v61-clinical-gate` @ `653ec66f` was still unmerged)
- Compare: ahead 1, behind 0, merge-base `3e8b1335`
- Files: `CHANGELOG.md` (+4), `KNOWLEDGE.md` (+30/−51), `README.md` (+2/−2),
  `docs/EXTENDING.md` (+1/−1), `tests/test_docs_catalogue.py` (+56, new)
- No `app/`, `data-src/`, dose, or clinical content touched.

## Evidence

- Catalogue counts match committed reports exactly: `docs/build_report.json`
  entities 4,622, drugs 2,000, organisms 405, drug_classes 1,179,
  twin_pairs 1,122, inline_links 82,825; `docs/build_report_v11.json`
  entities 8,206, edges 71,270, sections 64,748, aliases 11,888,
  perspectives 8,270, profile_ungraded 55 (so 4,567 graded). Sum
  4,622+2,000+405+1,179 = 8,206.
- App version 9.23.0 / versionCode 123 confirmed in `app/build.gradle.kts`.
- Schema claims confirmed in `docs/schema_v11.sql`: `entity_fts` and
  `organism_fts` are FTS5, `link` view derives inverses, `clinical_review`
  and `dose_validation` side tables exist. EXTENDING title v10 → v11 correct.
- CHANGELOG: new v61 in-progress entry on top; previous entry is v52, so
  "v53–v60 backfill remains outstanding" is accurate. No version bump claimed.
- Guard test `tests/test_docs_catalogue.py`: meaningful — it pins the README
  catalogue line and KNOWLEDGE table to both build reports and checks the
  total is the sum of parts, which is exactly the drift that occurred.
  Ran locally against the branch copies: 2 tests, OK.
- Paths named in KNOWLEDGE/README build pipeline
  (`tools/build_knowledge.py`, `tools/build_v11.py`, `tools/verify_release.py`,
  `docs/schema_v11.sql`, `docs/EXTENDING.md`) all exist in the branch tree
  (920 paths). `app/src/main/assets/knowledge.db` is the generated packaged
  asset (not committed; `knowledge.version` is), consistent with the
  "generated, never edit by hand" wording.
- CI: Android CI run `51350567155` on exact head `4c5da69`: **success**
  (verified live after completion).

## Conditions (not merge-blocking)

1. **Gate wording vs pending review-mode change.** README, KNOWLEDGE and
   CHANGELOG state "only verified structured doses calculate", which is true
   on main `3e8b1335` but becomes incomplete once `653ec66f` merges
   (development mode default: warning-only calculation restored, strict
   refusal under review mode). If Yamamoto merges the gate adjustment first
   or together, update that sentence in the same merge; if Phase 5 merges
   first, the gate merge should carry the doc fix. Do not ship a release
   with the unqualified sentence after the adjustment lands.
2. **Guard scope.** The test guards docs against the committed build
   reports, not against a fresh build; KNOWLEDGE already notes reports must
   be regenerated from the release commit before shipping. Keep that step in
   the release checklist (CI rebuilds and runs verify_release, which covers
   the fresh-build side).
3. KNOWLEDGE "142,540 link rows" is derived (71,270 × 2), not a reported
   count; acceptable as stated arithmetic.

## Not checked

- Full local rebuild (CI covers build + verify_release + Python/JVM tests).
- Historical v21 figures in the History section, taken as provenance.
