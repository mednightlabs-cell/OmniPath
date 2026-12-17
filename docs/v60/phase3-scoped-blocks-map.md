# Phase 3 — Scoped blocks map (item 5)

Applied 2026-12-17 on `yamamoto/v60-integration-phase3`. Wires the
must-write 34, the duplicate-handling 10 and the pathway-fold 11/12 5
onto existing catalogue entities, plus the authored cross-ref blocks for
the two canonical pairs.

## Registry decision

Two real block types were added to `tools/specialty_tags.py::BLOCK_TYPES`
(registry now 16 types; `tests/test_specialty_tags.py` updated
14 → 16, rows 15 → 17):

- **`specialty-scoped`** — fields `{'subspecialty': 'text'}`.
  Specialty-angle block on an existing entity. One prose unit as authored
  and QA'd: it may cover definition, assessment and management together,
  so it is **not** split into typed blocks — the multi-aspect prose is the
  defined shape, and a future update may split it into typed blocks
  instead. Scope is the parent specialty; `fields.subspecialty` names the
  branch. Re-drafting 34 QA'd multi-aspect bodies into typed blocks
  would be new clinical content work requiring fresh QA, not a mechanical
  integration step.
- **`assessment`** — fields `{'subspecialty': 'text'}`. Assessment
  overview: definition plus assessment approach as one prose unit
  (folded pathway / duplicate-handling content whose draft definition,
  aetiology and clinical-features were condensed into this block). Scope
  is the parent specialty; `fields.subspecialty` names the branch.

Headings were added to `tools/build_knowledge.py::V60_BLOCK_HEADINGS`
(`specialty-scoped` → "Specialty view", `assessment` → "Assessment") so
the registry/heading coverage test stays green.

## Scope-vocabulary decision

Scope vocabulary is **not** extended to subspecialty-native scope in
this phase. Stored block `scope` = parent top-level specialty; stored
`fields.subspecialty` = branch/subspecialty ID. The parent lookup comes
from the taxonomy: live subspecialties under
`tax['specialties'][*]['subspecialties']`, plus `missing_subspecialties`
(which carry a parent `specialty` field). This is plan-compliant (stored
scope is a specialty, per plan §4.2 rule 2) while branch precision is
preserved losslessly in fields. Subspecialty-native scope is a possible
future refinement when to-build branches go live and Phase 2/4 rendering
supports it.

To-build branches therefore wire now:

| Branch (authored `scope_specialty`) | Parent scope | Files |
|---|---|---|
| general-surgery | surgery | 6 (incl. labial adhesions — see override) |
| cardiothoracic-surgery | surgery | 2 |

## Wiring sequence

Build pipeline only; `data-src/json/*.json` is **not** edited for the
scoped blocks and they are **not** folded into catalogue source records.

- New `tools/specialty_tags.py::import_v60_scoped_blocks(d, pack_seq,
  taxonomy_path)`, called from `tools/build_v11.py` immediately after
  `import_v60_blocks` and before `validate_blocks_in_db`.
- Stores normalized blocks by appending to host `k_entity.attrs['blocks']`
  (other attrs keys preserved; replace-in-place by `block_id`, so a
  re-import rewrites byte-identical attrs).
- Deterministic sorted file order; canonical JSON writing (`k_entity` is
  covered by the content hash / determinism check).
- Normalized blocks are validated with `validate_blocks` before writing;
  any problem fails the build loudly (as `import_v60_blocks` does).
- New build gate `v60_scoped_blocks_unexpected_skips` requires **0 skips**.
- No v7 sections are created for these old-entity blocks: the host
  entities already have their own sections, and a second section with the
  same heading would collide. The blocks render from the registry in the
  app-side phase (Phase 2/4).

## Host resolution

For each scoped file: the source record id (`entity_id`) is verified to
exist in the named `existing_source_file` (pathway-fold files lack it, so
all `data-src/json/*.json` are searched), its name must match the file's
`entity_name` after normalization (`tools/kb_common.py::mnorm` /
`strip_paren`), and the normalized name must map to exactly one **CON**
row in `k_entity`. The CON restriction matters: drug-class rows share
condition names (the first v11 build failed its zero-skip gate on
`V47-overactive-bladder`, whose name maps to both `CLS:overactive-bladder`
and `CON:overactive-bladder`; restricting the lookup to `type = 'CON'`
resolved it, and the regression is covered by a unit test that plants the
CLS row). Any missing / ambiguous / mismatched host is a recorded skip,
and the gate fails on any skip.
Canonical-pair cross-ref hosts resolve directly by `CON:` id in
`k_entity`, and their `ref` targets must exist too.

## Expected counts (verified by `tests/test_v60_integration.py`)

- Must-write blocks: 34. Duplicate-handling blocks: 48. Pathway-fold
  blocks: 20. Authored canonical-pair cross-ref blocks: 4.
- **Total appended blocks: 106. Distinct host entities: 51**
  (49 scoped-file entities + 4 canonical-pair hosts − 2 overlaps:
  both `CON:thromboangiitis-obliterans` and
  `CON:thrombophlebitis-deep-vein-thrombosis` carry a must-write block
  and a cross-ref block).
- Skips: 0.

## Must-write 34 — host table

| Host record | Entity | Branch | Stored scope |
|---|---|---|---|
| Cardio38 | CON:thromboangiitis-obliterans | vascular-surgery | surgery |
| Cardio42 | CON:thrombophlebitis-deep-vein-thrombosis | vascular-surgery | surgery |
| EXP1-hypercapnic-respiratory-failure | CON:hypercapnic-respiratory-failure | anaesthesia | surgery |
| EXP1-neutropenic-sepsis | CON:neutropenic-sepsis | anaesthesia | surgery |
| EXP1-prostatic-abscess | CON:prostatic-abscess | general-surgery | surgery |
| EXP2-malignant-hyperthermia | CON:malignant-hyperthermia | anaesthesia | surgery |
| EXP2-spontaneous-coronary-artery-dissection | CON:spontaneous-coronary-artery-dissection | cardiothoracic-surgery | surgery |
| EXP3-foreign-body-airway-obstruction | CON:foreign-body-airway-obstruction | anaesthesia | surgery |
| EXP5-biliary-ascariasis | CON:biliary-ascariasis | upper-gi-hpb-surgery | surgery |
| EXP6-sepsis-induced-cardiomyopathy | CON:sepsis-induced-cardiomyopathy | anaesthesia | surgery |
| EXP8-local-anaesthetic-systemic-toxicity | CON:local-anaesthetic-systemic-toxicity | anaesthesia | surgery |
| EXP9-biphasic-anaphylaxis | CON:biphasic-anaphylaxis | anaesthesia | surgery |
| EXP9-hirschsprung-associated-enterocolitis | CON:hirschsprung-associated-enterocolitis | paediatric-surgery | surgery |
| EXP9-labial-adhesions | CON:labial-adhesions | paediatric-surgery (override — see below) | obstetrics-gynaecology |
| EXP9-overwhelming-post-splenectomy-infection | CON:overwhelming-post-splenectomy-infection | general-surgery | surgery |
| Resp43 | CON:acute-respiratory-distress-syndrome | anaesthesia | surgery |
| Resp57 | CON:respiratory-distress-syndrome-of-the-newborn | anaesthesia | surgery |
| V44-acute-respiratory-failure | CON:acute-respiratory-failure | anaesthesia | surgery |
| V44-airway-obstruction | CON:airway-obstruction | anaesthesia | surgery |
| V44-anaphylaxis | CON:anaphylaxis | anaesthesia | surgery |
| V44-cardiogenic-shock | CON:cardiogenic-shock | anaesthesia | surgery |
| V44-neonatal-sepsis | CON:neonatal-sepsis | anaesthesia | surgery |
| V44-puerperal-sepsis | CON:puerperal-sepsis | anaesthesia | surgery |
| V44-sepsis | CON:sepsis | anaesthesia | surgery |
| V44-septic-shock | CON:septic-shock | anaesthesia | surgery |
| V44-tension-pneumothorax | CON:tension-pneumothorax | cardiothoracic-surgery | surgery |
| V45-peripheral-arterial-disease | CON:peripheral-arterial-disease | vascular-surgery | surgery |
| V46-clubfoot | CON:clubfoot | paediatric-surgery | surgery |
| V46-duodenal-ulcer | CON:duodenal-ulcer | upper-gi-hpb-surgery | surgery |
| V46-gastric-ulcer | CON:gastric-ulcer | upper-gi-hpb-surgery | surgery |
| V47-perinephric-abscess | CON:perinephric-abscess | general-surgery | surgery |
| V47-peritoneal-dialysis-peritonitis | CON:peritoneal-dialysis-peritonitis | general-surgery | surgery |
| gastro61 | CON:acute-pancreatitis | upper-gi-hpb-surgery | surgery |
| gastro65 | CON:spontaneous-bacterial-peritonitis | general-surgery | surgery |

Branch counts: anaesthesia 17, general-surgery 6, upper-gi-hpb-surgery
4, vascular-surgery 3, cardiothoracic-surgery 2, paediatric-surgery 2.

### Labial adhesions override

`EXP9-labial-adhesions.scoped-blocks.json` carries authored
`scope_specialty = general-surgery`, but the must-write README states
the confirmed scope is Paediatric & Adolescent Gynaecology primary /
Paediatric Surgery secondary, and `general-surgery` is only the worklist
bucket. Implemented as an explicit override in the loader
(`_LABIAL_ADHESIONS_SCOPE`): stored scope `obstetrics-gynaecology`,
stored `fields.subspecialty = paediatric-surgery`. Paediatric &
Adolescent Gynaecology has no taxonomy branch ID yet. The BritSPAG
Labial Fusion leaflet primary URL capture remains a pre-release item;
no URL was invented.

### Clubfoot attribution — verified, no edit

`V46-clubfoot.scoped-blocks.json` sources include Ponseti International
CPG v1.0 2015, Ponseti Management 3rd ed 2009, and BSCOS consensus
(Gelfer et al., Bone Joint J 2022). The file explicitly notes BAPRAS
attribution was verified incorrect; the correct body is BSCOS /
paediatric orthopaedics. Scope remains `paediatric-surgery`, normalized
to parent specialty with the branch preserved.

## Duplicate-handling 10 — branch map

All 10 hosts get scope `obstetrics-gynaecology` (5 blocks each, except
urge incontinence with 3; 48 blocks total).

| Host record | Entity | Branch (`fields.subspecialty`) |
|---|---|---|
| V45-menopause | CON:menopause | family-planning |
| V45-oligohydramnios | CON:oligohydramnios | fetal-medicine |
| V45-polyhydramnios | CON:polyhydramnios | fetal-medicine |
| EXP3-ovarian-hyperstimulation-syndrome | CON:ovarian-hyperstimulation-syndrome | reproductive-endocrinology |
| V47-overactive-bladder | CON:overactive-bladder | urogynaecology |
| V45-stress-urinary-incontinence | CON:stress-urinary-incontinence | urogynaecology |
| V47-urge-urinary-incontinence | CON:urge-urinary-incontinence | urogynaecology |
| V45-fetal-growth-restriction | CON:fetal-growth-restriction | fetal-medicine |
| V45-pelvic-organ-prolapse | CON:pelvic-organ-prolapse | urogynaecology |
| V45-recurrent-miscarriage | CON:recurrent-miscarriage | reproductive-endocrinology |

Draft definition/aetiology/clinical-features were condensed into the
`assessment` block; investigations/treatment/red-flags/follow-up carry
over directly.

### Cross-tags (taxonomy `cross_tags`, +3)

Requested by the duplicate-handling README for #4/#5/#7; cross-tag only,
primary home unchanged:

- `CON:ovarian-hyperstimulation-syndrome` →
  obstetrics-gynaecology / reproductive-endocrinology
- `CON:overactive-bladder` → obstetrics-gynaecology / urogynaecology
- `CON:urge-urinary-incontinence` → obstetrics-gynaecology / urogynaecology

The obstetrics gate counts only cross-tags whose subspecialty is exactly
`obstetrics`, so these do not disturb it (obstetrics stays 44 = 28 + 4 + 12).

### Pair #7 decision

The 3 minimal urge-incontinence blocks are kept and cross-tagged. No
merge of overactive bladder and urge incontinence into one entity: they
are related but distinct concepts, and the README itself says the 3
blocks carry NG123-specific points absent from the existing entry.

## Pathway-fold 11/12 — 5 files

All 5 hosts get scope `obstetrics-gynaecology` and
`fields.subspecialty = reproductive-endocrinology` (4 blocks each, 20
total): `EXP3-hypothalamic-amenorrhoea`, `V45-female-infertility`,
`V45-primary-amenorrhoea`, `V45-secondary-amenorrhoea`,
`V46-male-infertility`.

## Canonical pairs

Taxonomy precedent: `data-src/specialty_taxonomy.json` already carries a
`cross_links` entry for appendicitis (keep both entries; author cross-ref
blocks in Phase 3; DEFAULT pending Ahmed's confirmation — do not merge,
because merging deletes an entity and needs his explicit decision).
`compute_tags` validates that every `cross_links` entity exists. The
canonical-pair links therefore live in three places: taxonomy
`cross_links` (structured record), this map (human record), and authored
`cross-ref` blocks in `attrs.blocks` (rendered pointer). No entity is
merged or deleted in any pair without Ahmed's explicit decision.

### Pair 1 — Buerger disease

- `Cardio38`, "Thromboangiitis Obliterans (Buerger Disease)", adult.
  Shorter sections (pathogenesis 182 chars, treatment 144, management
  64, prognosis 90).
- `EXP2-buerger-disease`, "Buerger disease", adult. Fuller on essentially
  every section (pathogenesis 473, diagnosis 519, treatment 513,
  management 407, prognosis 378, notes 285; richer filters).
- **Canonical: `CON:buerger-disease` (`EXP2-buerger-disease`).** Keep both
  entities. `Cardio38` keeps its must-write vascular block and receives a
  cross-ref to the canonical entry; `CON:buerger-disease` receives the
  reciprocal cross-ref to the vascular-surgery view.

### Pair 2 — DVT / thrombophlebitis overlap

- `Cardio42`, "Thrombophlebitis & Deep Vein Thrombosis (DVT)", adult.
  Broader combined topic, shorter sections.
- `EXP2-deep-vein-thrombosis`, "Deep vein thrombosis", adult. DVT-only
  and fuller (diagnosis 399 chars incl. Wells scoring, treatment 388
  incl. DOAC/heparin/thrombectomy).
- **Canonical for DVT content: `CON:deep-vein-thrombosis`
  (`EXP2-deep-vein-thrombosis`).** `Cardio42` remains the home for
  thrombophlebitis / combined-topic content and cross-links to the
  canonical DVT entry. Keep both entities; this is a content split, not a
  merge. The must-write vascular block remains on `Cardio42`.

### Pair 3 — acute pancreatitis (no link needed)

- `gastro61`, "Acute Pancreatitis", adult, and `GIT29`, "Acute
  Pancreatitis", paediatric, are already **one built entity**:
  `CON:acute-pancreatitis`, with adult and paediatric
  perspectives/records. There are not two entities to cross-link.
- **Canonical: `CON:acute-pancreatitis`** as already merged by the build.
  The must-write block attached to `gastro61` wires to it correctly. No
  taxonomy cross-link entry and no authored cross-ref block are needed
  for this pair.

### Authored cross-ref blocks

New auditable source file
`data-src/v60/canonical-pairs-cross-refs.json` (4 blocks, one per pair
side; the loader reads it alongside the three scoped directories):

- `CON:thromboangiitis-obliterans` → `CON:buerger-disease`
  ("same disease — canonical entry")
- `CON:buerger-disease` → `CON:thromboangiitis-obliterans`
  ("same disease — specialty view")
- `CON:thrombophlebitis-deep-vein-thrombosis` →
  `CON:deep-vein-thrombosis` ("overlap — canonical DVT entry")
- `CON:deep-vein-thrombosis` →
  `CON:thrombophlebitis-deep-vein-thrombosis`
  ("overlap — thrombophlebitis home")

Each block: type `cross-ref`, scope `core`, one structural body line,
`fields {ref, relation}`, `sources []`, `review needs-review`,
`updated 2026-12-17`. Sourceless by design (structural same-disease
pointers, like the Batch 1 fold-pointers).

### Taxonomy edits

Both copies edited identically (`data-src/specialty_taxonomy.json` and
`app/src/main/assets/specialty_taxonomy.json`; the build copies data-src
into the asset on every build, but Phase 1 pushed both, so both stay
identical): `cross_links` 1 → 3 (Buerger pair, DVT pair; appendicitis
DEFAULT untouched), `cross_tags` 4 → 7 (the 3 above). No taxonomy
cross-link for gastro61/GIT29.

## Vasomotor fold (CI fix, 2026-12-17)

Soi Fon's host decision (Goti 13 message 1664): host remains
`CON:menopause`, as scoped blocks, needs-review. The 2 blocks from
`data-src/v60/fetal-family-folds/vasomotor-symptoms-of-menopause.scoped-blocks.json`
are wired onto `CON:menopause` by the scoped-block importer
(`tools/specialty_tags.py::import_v60_scoped_blocks`, which now also reads
the `fetal-family-folds` dir; host ids in `CON:` form resolve directly
against `k_entity`).

| Host record | Entity | Branch (`fields.subspecialty`) | Blocks |
|---|---|---|---|
| CON:menopause (direct) | CON:menopause | family-planning | vasomotor-symptoms-assessment (clinical-features), vasomotor-symptoms-treatment (treatment) |

Scope is `obstetrics-gynaecology` (parent of family-planning). The branch
matches the host's existing duplicate-handling scoped blocks, so one host
keeps one branch. The host now carries 7 scoped blocks (5
duplicate-handling + 2 vasomotor); scoped-block totals become 108 blocks
on 51 hosts. The fold file's `cross_links` (CON:non-hormonal-treatment-of-vasomotor-symptoms,
CON:hormone-replacement-therapy, from the file's own folding note) are
wired as MENTIONS edges by `tools/build_knowledge.py` (fold cross-links
pass, counted separately from the part-b totals).
