# Omni Path knowledge schema v4 — proposal (nothing applied)

`schema_v4_additions.sql` is additive and was executed in SQLite (13 tables, hot queries use indexes).
Existing tables stay: `entity`, `section`, `alias`, `edge`/`link`, `facet`, `perspective`, `system`, `meta`, `organism_doc`, FTS.
Narrative text stays in sections; **facts move into rows**.

## What each new table fixes
| Table | Replaces / adds | Unlocks |
|---|---|---|
| `concept_code` | name-based identity (ICD-10/11, SNOMED, ATC, RxNorm, NCBI taxon) | dedup by code, safer merges, linking at 50k+ |
| `redirect` | n/a | merged ids keep working for bookmarks, history, hot links |
| `review` + `source` | the single `UNREVIEWED` list in build_report | per-fact status (auto / unreviewed / reviewed / disputed), source and edition shown in the UI |
| `term`, `term_alias` | free-text facet values (1,300–2,200 per kind) | one controlled vocabulary with parents (fever ⊂ systemic symptom), synonyms |
| `condition_feature` | `clinical`/`diagnosis` facets and prose | ranked differential (weighted overlap), red flags |
| `therapy` | guessed `indication` edges | "first-line for X in children", explicit line / population |
| `dosing` | flattened dosing text | numeric columns for calculators, `raw_text` kept and always displayed |
| `interaction` | prose lines | severity filter, one row per pair |
| `shared_text`, `section_ref` | 990 repeated section texts (~333 KB raw) | store once, edit once |
| `pack` | whole-database build id | per-pack versions and hashes for updates |

## Rules
1. `raw_text` is never dropped. Numeric dosing columns are filled only where parsing is unambiguous; calculators use numeric rows only when `review.status='reviewed'`, otherwise they ask the clinician to enter the dose.
2. Every structured row has a source; every fact-bearing object can carry a review status.
3. Sources of truth are per-table files in git (one file per entity or table), compiled by the build with foreign keys and CHECKs. The repaired SQL/JSON become a one-time migration.
4. Merges are applied from `data-src/merges.json` into `redirect`, so old ids survive.

## Fill order (each step shippable on its own)
1. `source`, `review`, `redirect`, `concept_code` (identity and provenance; no content change).
2. `therapy` from the existing structured indication edges (explicit, reviewable).
3. `dosing`: rows from the existing recovered dosing parts; numeric columns only where unambiguous.
4. `term` + `condition_feature` from the existing clinical-feature tags, normalised and merged by synonym (largest manual effort: needs clinician review of the vocabulary).
5. `interaction`, then `shared_text`.

## App impact (small)
- `KnowledgeDb`: add `differential(termIds)`, `therapyFor(conditionId, population)`, `dosingFor(drugId, population)`; entity pages show a "reviewed / unreviewed" badge and source.
- Differential finder becomes a feature picker (chips from `term`) instead of text search.
- Calculators can pre-fill from reviewed `dosing` rows.
- Heading vocabulary unification and the merged organism page need no schema change.

## Risks
- Splitting condition prose into features is the hard part; scripted extraction needs review, so keep `auto` status until checked.
- More tables raise build complexity; keep `verify_release.py` checks per table (orphans, dangling ids, plans without scans).
