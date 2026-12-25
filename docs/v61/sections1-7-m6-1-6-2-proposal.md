# v61 M6.1/M6.2 — duplicate/provenance quantification + reduction proposal

Yamamoto seq 291 sequence, step 3 (tasks 7–8: duplicate audit, reduce
source records), after Phase 1 remainder `ec45e63e` and ResourceWarnings
`57fb0d70`. Base: main `2057938` (M6 audit merged via PR #4).
Branch only; Soi Fon QA; Yamamoto merges.

**No build-pipeline or data change in this slice.** The audit doc on main
requires a Yamamoto-approved spec before deleting/collapsing provenance,
and no such spec is in the repo yet. So M6.1 quantifies, M6.2 proposes;
the reduction itself waits for Yamamoto's spec approval below.
Guardrails: needs-review flags untouched, no dose verification/promotion,
no clinical content deleted, calculator/doses dev mode unchanged.

## M6.1 — what is now measured

`tools/m6_db_size_audit.py` gains `provenance_detail` (still `mode=ro`):

- rows vs distinct `(source_id, locator)` pairs and the extra rows beyond
  distinct pairs (compression headroom, **not** deletable rows — the same
  pair on different nodes is traceability for each node);
- exact-duplicate provenance rows `(node_id, source_id, locator)` — the
  only rows that are redundant by construction;
- distinct locators, locator text bytes vs distinct-locator bytes;
- `source_id` text bytes across all provenance rows;
- orphan `source` rows (never referenced), duplicate normalized source
  titles, nodes with/missing provenance, max sources per node;
- interning estimate, net of a 4-byte key per row, excluding index/page
  overhead: locator dictionary and integer source key. Negative = loses.

Run on the packaged DB (166 MB uncompressed in the v61 pre-release APK
per Yamamoto seq 291; 142,233,600 bytes in `docs/build_report_v11.json`):
`python3 tools/m6_db_size_audit.py <knowledge.db> --json m6.json`.
The DB is not in the repo, so the numbers below are the in-repo
build-report figures the audit run will replace with measured ones.

## Baseline numbers already in repo (build report, main `2057938`)

- `path_sources` 118,227 rows for 117,768 `path_nodes`
  (`nodes_missing_provenance` 0 in validation).
- Classified locators: 62,892 relative + 29,157 absolute = 92,049,
  which equals the compat `path_source` view count; the 26,178-row gap
  to 118,227 is exactly the enrich `new_nodes` count — whether those
  rows carry NULL/unclassified locators is a first audit question.
- `sources` map: 644 entries, 644 distinct ids, **644 distinct
  normalized titles — zero duplicate-title saving available**; title text
  137,449 bytes total (avg 213). Source-title dedupe is a dead end.
- `source_id` values are `src-` + 10 hex = 14 bytes; repeated over
  118,227 provenance rows that is ≈1.66 MB of text keys. An integer
  source key (4 bytes/row ≈ 0.47 MB) nets ≈1.18 MB before index/page
  effects — real but ~0.8% of the DB. Locator interning is the unknown
  that could be larger; only the audit run on the packaged DB sizes it.

Conclusion so far: provenance text keys are not the 166 MB problem by
themselves. The bulk stays path/facet/FTS/index weight (117,768 nodes,
107,990 facets, 91,590 node keys, 71,270 edges) — `dbstat` from the
audit run names the top objects before any reduction is designed.

## M6.2 — proposal for Yamamoto's spec decision

Options, in increasing invasiveness; each keeps every node traceable to
source + locator and leaves needs-review status untouched:

1. **Exact-duplicate collapse only.** Drop `(node_id, source_id,
   locator)` repeats at build time. Zero traceability loss by
   construction. Saving = whatever `exact_duplicate_rows_extra` measures.
2. **Integer source key.** `path_node_source.source_id` text → integer
   FK into `source`. ≈1.18 MB text saving + smaller indexes; app query
   layer joins for the string id. Schema change, needs migration care.
3. **Locator dictionary.** Distinct locators stored once, 4-byte
   `locator_id` per row. Worth it only if the audit's
   `locator_dictionary_net` is clearly positive at scale.
4. **Not proposed:** collapsing repeated `(source_id, locator)` pairs
   across nodes, or trimming source titles — that deletes traceability
   or citation detail for negligible bytes (titles total 137 KB).

Invariants any approved option must prove in CI: provenance row count
per node unchanged (option 1: minus exact duplicates only),
`nodes_missing_provenance` stays 0, every node still resolves to the
same source title + locator string, needs-review/dose-validation rows
byte-identical, and the packaged DB byte delta reported in the build
report so the saving is measured, not estimated.

**Decision needed from Yamamoto:** approve option 1 (+2/3 if the audit
numbers justify), or supply the reduction spec. Until then this branch
only measures and proposes; no pipeline change.
