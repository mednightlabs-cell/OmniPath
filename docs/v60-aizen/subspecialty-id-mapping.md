# Subspecialty ID mapping — tranche A fix (2026-12-15)

Status: local only, NOT pushed. Taxonomy not edited. No taxonomy-additions proposal needed (see rationale).

## QA finding

Source: `docs/qa-main-6e04ea01-2026-12-15.md` on branch `soifon/v60-qa` (blob `8419f8d0074df7bffb4017c154aa68c594b80734`), Blocker 2: 24/44 part-b entries use subspecialty IDs absent from the taxonomy — `family-planning-menopause` ×18, `reproductive-endocrinology-infertility` ×6; taxonomy has `family-planning` / `reproductive-endocrinology`; no aliases added.

Taxonomy source: `data-src/specialty_taxonomy.json` on `main` (blob `ccf12c1fda8f24f4f67b31394814f30dd5e20f5b`, version 1).

## Mapping chosen

Both branches already exist in the taxonomy under shorter IDs, with labels identical to the names Aizen used and with the plan's new-entry counts. So the entries were fixed to the canonical taxonomy IDs; no alias and no new branch is required.

| Old entry ID (absent) | Canonical taxonomy ID | Taxonomy label | Parent specialty | Where in taxonomy | Status | new_entries min/balanced | Entries fixed |
|---|---|---|---|---|---|---|---|
| `family-planning-menopause` | `family-planning` | Family Planning & Menopause | `obstetrics-gynaecology` | `missing_subspecialties` | `to-build` | 29/39 | 18 |
| `reproductive-endocrinology-infertility` | `reproductive-endocrinology` | Reproductive Endocrinology & Infertility | `obstetrics-gynaecology` | `missing_subspecialties` | `to-build` | 20/30 | 6 |

Rationale: the taxonomy is the single source of truth for the specialty tree (its own notes). Inventing aliases or duplicate branches for the longer IDs would split one branch into two. The `to-build` status is expected: per taxonomy notes, a `to-build` sub-specialty has no live tagging yet, renders as an empty branch, and becomes live when its first topic ships in Phase 3. Referencing the canonical ID now is what lets these entries attach to the branch at that point. Promotion of the branch (ord/systems/live tagging) remains Yamamoto's taxonomy step, not an entry fix.

## All 44 entries checked — other IDs

| Subspecialty ID in entries | Count | In taxonomy? | Parent | Status | Action |
|---|---|---|---|---|---|
| `family-planning` (after fix) | 18 | yes, `missing_subspecialties` | `obstetrics-gynaecology` | `to-build` | renamed from `family-planning-menopause` |
| `reproductive-endocrinology` (after fix) | 6 | yes, `missing_subspecialties` | `obstetrics-gynaecology` | `to-build` | renamed from `reproductive-endocrinology-infertility` |
| `urogynaecology` | 6 | yes, `missing_subspecialties` | `obstetrics-gynaecology` | `to-build` (23/33) | none — already canonical |
| `fetal-medicine` | 6 | yes, `missing_subspecialties` | `obstetrics-gynaecology` | `to-build` (23/33) | none — already canonical |
| `palliative-medicine` | 6 | yes, `missing_subspecialties` | `internal-medicine` | `to-build` (30/40) | none — already canonical; entry specialty `internal-medicine` matches parent |
| `obstetrics` | 2 | yes, live tree | `obstetrics-gynaecology` | `live`, ord 1, frozen 28-entity list | none — antenatal-care + normal-labour correctly sit outside the frozen 28 as Phase 3 additions |

Every entry's `specialties` value also matches its subspecialty's taxonomy parent. Remaining unknown IDs after the fix: **none**.

## Files changed (24, local `files/part-b/` only)

Only the `"subspecialty"` field changed in each file; formatting and all block content untouched.

`family-planning-menopause` → `family-planning` (18):
- `CON:barrier-contraception.json`
- `CON:combined-hormonal-contraception.json`
- `CON:contraception-and-enzyme-inducing-drugs.json`
- `CON:contraception-over-40-and-when-to-stop.json`
- `CON:contraceptive-counselling-and-method-choice.json`
- `CON:contraceptive-implant.json`
- `CON:contraceptive-injectable.json`
- `CON:emergency-contraception.json`
- `CON:fertility-awareness-methods.json`
- `CON:genitourinary-syndrome-of-menopause.json`
- `CON:intrauterine-contraception.json`
- `CON:lactational-amenorrhoea-method.json`
- `CON:menopause.json`
- `CON:perimenopause.json`
- `CON:postpartum-contraception.json`
- `CON:progestogen-only-pill.json`
- `CON:testosterone-therapy-for-low-sexual-desire-in-menopause.json`
- `CON:unscheduled-bleeding-on-hormonal-contraception.json`

`reproductive-endocrinology-infertility` → `reproductive-endocrinology` (6):
- `CON:amenorrhoea-assessment-pathway.json`
- `CON:assisted-conception-overview.json`
- `CON:infertility-assessment-pathway.json`
- `CON:ovarian-hyperstimulation-syndrome.json`
- `CON:ovulation-induction-pathway.json`
- `CON:recurrent-miscarriage-assessment.json`

## Validation (all 44 local part-b entries, after fix)

- All 44 JSON files parse.
- 308 blocks total, exactly 7 per entry.
- Every block has a non-empty `sources` list and `review: needs-review` (308/308).
- No dose quantities found: regex scan of all block bodies for number + dose unit (mg/mcg/µg/g/ml/units/IU/mmol/micrograms etc.) returned 0 hits.
- Every `specialties` ID and every `subspecialty` ID exists in the taxonomy (live tree or `missing_subspecialties`); parent-specialty match verified for all 44.
- Remaining unknown IDs: none, so no `taxonomy-additions-proposal.md` was written — both branches, with the plan counts (Family Planning & Menopause 29/39, Reproductive Endocrinology & Infertility 20/30), are already in the taxonomy as `to-build`.

## Taxonomy IDs extracted (main, for reference)

Specialties (5): `internal-medicine`, `paediatrics`, `surgery`, `obstetrics-gynaecology`, `cross-cutting`

Live-tree subspecialties:
- `internal-medicine`: `cardiology`, `respiratory`, `gastroenterology`, `endocrinology`, `nephrology`, `haematology`, `infectious-diseases`, `rheumatology`, `neurology`, `immunology`, `general-internal-medicine`
- `paediatrics`: `general-paediatrics`
- `surgery`: `ent`, `orthopaedics`, `ophthalmology`, `urology`, `oral-maxillofacial`, `emergency-surgery`
- `obstetrics-gynaecology`: `obstetrics`, `gynaecology`
- `cross-cutting`: `dermatology`, `psychiatry`, `emergency-medicine`

`missing_subspecialties` (all `to-build`):
- `internal-medicine`: `oncology`, `geriatrics`, `palliative-medicine`, `clinical-genetics`
- `paediatrics`: `neonatology`, `paediatric-nephrology`, `paediatric-oncology`, `paediatric-neurology`, `developmental-medicine`, `adolescent-medicine`, `paediatric-emergency`
- `surgery`: `general-surgery`, `neurosurgery`, `cardiothoracic-surgery`, `vascular-surgery`, `plastic-surgery`, `anaesthesia`, `breast-surgery`, `colorectal-surgery`, `upper-gi-hpb-surgery`, `paediatric-surgery`
- `obstetrics-gynaecology`: `gynae-oncology`, `reproductive-endocrinology`, `urogynaecology`, `fetal-medicine`, `family-planning`
- `cross-cutting`: `child-psychiatry`

Total subspecialty IDs in taxonomy: 50 (23 live-tree + 27 to-build).

## Residual dependency (not a blocker for this fix)

Five of the six subspecialties used by part-b (`family-planning`, `reproductive-endocrinology`, `urogynaecology`, `fetal-medicine`, `palliative-medicine`) are `to-build`: they have no `ord`/`systems` live tagging yet. That is the planned Phase 3 state, but Yamamoto still needs to promote each branch in the taxonomy when its first topics ship; until then they render as empty branches. No entry-side change can or should do that.

