# v61 sections 1–7 — M6 database-size audit (read-only first slice)

Ahmed confirmed directly 2026-12-25: "Yes — start sections 1–7 including
medical work 6A/6B". This branch is the safe first slice while Yamamoto
confirms the plan-doc location, Aizen's assigned slice/sequence, and merge
order vs `aizen/v61-phase1-remainder` (`899b301`). Branch only; Yamamoto
merges; Soi Fon QA.

Guardrails kept: needs-review flags preserved exactly; no dose
verification/promotion; calculator/doses dev mode unchanged; no clinical
content deleted; no build-pipeline change in this slice. The Unohana 6D
delta safety fix (`5337078`) was merged to main `82429a1` via PR #3
after Soi Fon QA PASS WITH CONDITIONS (the earlier HOLD on the unguarded
`clinical_review` / `clinical_review_event` / `dose_validation` delta
is closed); its remaining conditions (size limits before advertising
delta import, trusted-channel authenticity, gate backfill rerun when dose
rows change, device check) are not replicated or bypassed here.

## What is in this branch

- `tools/m6_db_size_audit.py` — read-only audit (SQLite `mode=ro`, context
  managers throughout): file/freelist bytes, `dbstat` per table/index when
  compiled in, row counts, and exact-duplicate stats with an upper-bound
  reclaimable-bytes figure for `path_node.detail/title/line`,
  `assertion.raw_text`, `k_section.heading`, `k_entity_facet.value`,
  `source.title`, and `path_node_source` locator / (source_id, locator).
- `tests/test_m6_db_size_audit.py` — synthetic-DB test proving read-only
  behaviour and duplicate counting.

Run against a built DB (not in repo):
`python3 tools/m6_db_size_audit.py <knowledge.db> --json m6.json`

## Baseline from `docs/build_report_v11.json` on main `82429a1`

(Rebased onto `82429a1` per Soi Fon QA 2026-12-25; the build-report
figures below are unchanged from `b15ee45`.)

- `db_bytes`: 142,233,600 (~135.7 MiB). Yamamoto relayed "166 MB
  uncompressed" — that figure does not match the in-repo build report;
  the audit run on the actual built DB settles which artefact it was.
- Section text is already packed: 64,748 sections, 22,946,248 text bytes
  → 7,874,495 pack bytes (+28,518 dict). Section text is not the bulk.
- Large row sets: `path_nodes` 117,768; `path_sources` 118,227;
  `facets` 107,990; `path_node_keys` 91,590; `edges` 71,270;
  `locators_relative` 62,892 + `locators_absolute` 29,157;
  `path_doses` 46,031; `terms` 24,903; `aliases` 11,888;
  `assertions` 10,004; entities 8,206.
- So M6 is mostly path/provenance/facet/FTS/index weight, not section
  prose. `dbstat` output from the audit identifies the real top objects
  before any reduction is designed.

## Provenance caution

`path_node_source` rows are traceability. Repeated (source_id, locator)
pairs may be compressible (dictionary/interning of locator strings,
integer source keys) without losing traceability, but deleting or
collapsing provenance records needs a Yamamoto-approved spec first, with
a check that every node stays traceable to source + locator and
needs-review status is untouched. This branch only measures.

## Python ResourceWarnings — static scan at `b15ee45` (rebase base `82429a1`)

Unclosed `open(...)` / `sqlite3.connect(...)` candidates (no `with`) are
widespread in build/test tooling, e.g. `tools/build_knowledge.py`
(lines 124, 366, 375, 492, 523, 586, 764, 906, 1340, 1396, 1461, 1464),
`tools/build_v11.py` (104, 167, 210, 356, 913, 1017–1064, 1117),
`tools/data_audit.py`, `tools/dedupe_audit.py`, `tools/enrich_paths.py`,
`tools/specialty_tags.py`, `tools/verify_release.py`,
`tools/verify_clinical_gate.py`, and manifest tests
(`tests/test_v44/v45/v46/v47_manifest.py`, `test_expansion_manifests.py`,
`test_clinical_gate.py:17`). Fixing them is mechanical but touches the
build pipeline, so it is sequenced after Yamamoto confirms order; the
new audit tool itself is warning-clean by construction.

## Medical 6A/6B — structure first, no content yet

Per Ahmed's confirmation, medical work is in scope. First batch should be
structure + a small sourced batch, needs-review, no doses:
investigations/lab reference profiles (test, specimen, reference ranges
by age/sex/pregnancy where sourced, interpretation, alarm values,
follow-up), condition follow-up tables, complications linked to their
management, stronger guideline references with update tracking, and a
clinical graph traceable to references. No lab values are invented in
this slice; content starts once Yamamoto assigns the slice and sources.

## Open questions for Yamamoto

1. Sections 1–7 plan/audit doc location — `docs/v61/` on main
   `82429a1` (Unohana sections1-7 merged via PR #3) still contains only
   `phase1-implementation.md`. Draft it, or point to the file/branch?
2. Aizen's assigned slice and sequence (sections 1–7, M6, ResourceWarnings,
   medical 6A/6B)?
3. Merge order vs `aizen/v61-phase1-remainder` (`899b301`, Soi Fon PASS
   WITH CONDITIONS)?
4. Which artefact is "166 MB uncompressed", and may the audit run in CI
   against the packaged DB so `dbstat` numbers land in the build report?
