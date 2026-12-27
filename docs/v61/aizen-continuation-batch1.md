# Aizen continuation batch 1 — evidence (Pachat seq1227, 2026-12-27)

Base: main c4ce93b. Branch: aizen/v61-continuation-batch1. No clinical
content change; needs-review guardrails unchanged.

## (9) ResourceWarnings — already done and merged
- Branch aizen/v61-resource-warnings @57fb0d7 is 0 ahead / 19 behind main.
- On main: tests/test_resource_warnings.py (task 9: every open() in the
  builder is a context manager) and tools/build_knowledge.py:41 context
  manager comment. Nothing left to take through Soi Fon.

## (4) Repository interfaces — gap confirmed, interface added
- PR #10 interfaces are clinical_tools/ClinicalInterfaces.kt only
  (ClinicalToolDef, ClinicalToolCatalogue). No repository interface for
  DB access existed on main (no Repository file/interface).
- Added app/src/main/java/com/omnipath/app/data/KnowledgeRepository.kt
  mirroring KnowledgeDb's public read API. Additive only.
- Next slice: KnowledgeDb implements it (override keywords) and
  MainActivity's db holder is typed as the interface; Soi Fon QA +
  CI/smoke on exact head before merge.

## (7) dedupe_audit.py — evidence on file, rerun still needed
- tools/dedupe_audit.py exists (read-only audit; writes
  docs/dedupe_report.json + docs/DEDUPE_REVIEW.md; candidates only,
  human ruling in data-src/merges.json).
- Report on main is archived: docs/archive/reviews/dedupe_report.json,
  build s3-897f2e3b: 7 drug candidates, 33 paediatric near-matches not
  merged, 1 ambiguous, 396 repeated section texts (341,174 raw bytes
  if stored once), 47 structured organism->condition links all with
  diagnosis/treatment text both sides, organism_doc 1,273,063 bytes
  (8.0% of 15,958,016-byte DB at that build).
- That build predates current main; a fresh run against the current
  packaged knowledge.db is still required before any ruling. No
  deletion/merge from this audit without a human ruling.

## (2) Separate medical logic from UI / remove MainActivity extensions
- Inventory on main c4ce93b: 354 `fun MainActivity.` extensions.
  Largest: ui/Ui.kt 75, features/Categories.kt 51, PathScreen.kt 26,
  Tabs.kt 24, EntityScreen.kt 22, ThemeStudio.kt 20, Compare.kt 19.
- Removing all 354 in one commit is not safe while PR #14 smoke is
  HOLD. Proposed slice order for Yamamoto/Soi Fon: (a) pure logic
  first (no View/Context): severity/colour/label helpers in Ui.kt and
  OrganismFilters label/pretty helpers -> plain objects; (b) theme
  state (ThemeStudio) -> ThemeState holder; (c) feature renderers
  last, one file per PR with smoke green on exact head.
- Item 8 (M6.2 provenance) waits on Ahmed's decision per seq1227;
  item 6 is the standing incremental-migration rule.
