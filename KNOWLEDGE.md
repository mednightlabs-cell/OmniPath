# Knowledge graph (schema v11)

The app ships one offline SQLite file, `app/src/main/assets/knowledge.db`, linking **conditions, drugs, organisms and drug classes**.
Everything in it is generated from `data-src/` by the build pipeline — never edit the DB by hand:

```bash
python3 tools/build_knowledge.py
python3 tools/build_v11.py
python3 tools/verify_release.py
python3 -m unittest discover -s tests
```

## Contents (verified on main `3e8b1335`, 2026-12-23)

| Entity | Count |
|---|---:|
| Conditions (CON) | 4,622 |
| Drugs (DRG) | 2,000 |
| Organisms (ORG) | 405 |
| Drug classes (CLS) | 1,179 |
| **Total linked entities** | **8,206** |

Also verified: 71,270 stored edges (142,540 link rows), 82,825 inline hot links, 64,748 sections, 11,888 aliases, 8,270 perspectives, 1,122 adult/paediatric twin pairs, and 4,567 of 4,622 conditions graded (55 ungraded). `verify_release.py` passes 13 gates. App version 9.23.0 (versionCode 123). These counts are guarded by `tests/test_docs_catalogue.py` against the committed build reports; regenerate the reports from the release commit before shipping.

## Schema and search

- Schema v11 (`docs/schema_v11.sql`, `PRAGMA user_version` = 11); see `docs/EXTENDING.md` for how to extend it without editing the DDL.
- Full-text search uses FTS5 indexes for entities and organisms.
- Relations are stored once and queried in both directions through the link view; always query the view, not the raw edge table.
- Clinical validation data (dose keys, review labels, candidate worklist) lives in side tables added by the v61 clinical gate; in review mode (-PclinicalReviewMode=true) only verified_structured doses calculate, while development mode (the default) calculates with a development-only warning on unverified doses.

## History

Earlier versions of this file described the v21 / schema v3 graph (918 conditions, 934 drugs, 293 organisms, FTS4, a ~16 MB database) and the data-repair work needed on the originally supplied pharma SQL and paediatrics JSON. That material is historical provenance only: sources are now JSON under `data-src/`, and the numbers above supersede it.
