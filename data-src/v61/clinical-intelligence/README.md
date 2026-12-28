# Clinical intelligence graphs (6B) — needs-review dev data

DRAFT README — proposed new file for the integration branch, not a Yoruichi delivery.
Main agent to review/edit before pushing.

15 condition graphs (540 items) drafted by Yoruichi, QA'd by Soi Fon
(report `docs/qa-yoruichi-6b-seq1097-1105-2026-12-26.md`, seq 1124):
conflict/missing-data completion verified, ready for development integration
**as needs-review only. No clinical PASS, no verified promotion, no merge
performed by QA.**

- Pilot (5 graphs, 232 items): acute appendicitis, bacterial meningitis,
  bronchiolitis, chronic heart failure, ectopic pregnancy.
- Next five (5 graphs, 175 items): acute coronary syndrome, asthma in children,
  acute pancreatitis, pre-eclampsia, malaria.
- Stage 2 (5 graphs, 133 items): acute cholecystitis, postpartum haemorrhage,
  neonatal jaundice, diabetic ketoacidosis, pulmonary tuberculosis.

Every item is marked `needs-review`. Every item carries saved evidence sentences;
differential comparisons are the drafter's synthesis from cited features and need
a clinician's check (see `CLINICIAN-CHECK.md`: 70 comparisons, none checked).
Source conflicts stay open for clinician decision — do not silently pick a side
(see `CONFLICTS-AND-GAPS.md`: 8 open; `CONFLICTS-AND-GAPS-next5b.md`: 5 conflicts
+ 9 scope differences). Investigation gaps stay declared (pilot 32, next-five 23,
stage-2 16); the per-graph gap lists inside the JSONs are the full record.

Quoted source sentences in evidence may contain medication doses. They are
verbatim evidence, not prescribing instructions, and must not surface as dosing
text in the app.

`validate_6b.py` runs the structural/traceability checks (form, not clinical
correctness). It needs `SIXA_DIR` pointed at the unzipped 6A-19-batches
singles-closed package, which is not in this repo. The 6A links in these graphs
are by pilot index number; `data-src/v61/investigations/registry.json` is empty,
so no link resolves inside the repo yet.

Shape: one file per condition; envelope follows 6A (`schema_version`,
`review_status`, `entries`); `graph_schema` is `6B-pilot-1`.
