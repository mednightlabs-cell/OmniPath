# Duplicate handling — 10 overlapping part-b drafts (v60 tranche B)

Date: 2026-12-15. Prepared locally by Aizen on Ahmed's go-ahead ("start now,
don't wait"); **nothing pushed to GitHub**, part-b originals untouched, no
entity deleted or merged.

## How the 10 were identified

Soi Fon's batch-1 QA (`docs/qa-aizen-batch1-e45dcdc3-2026-12-15.md` on
`soifon/v60-qa`, read 2026-12-15; the later
`docs/qa-main-6e04ea01-2026-12-15.md` names the same 7 exact-name duplicates
and refers to "3 near-duplicates" without naming them) lists all 10 pairs
explicitly — 7 exact-name duplicates and 3 near-duplicates whose existing
entity has the shorter name. Every target ID below was then verified against
the live catalogue on `main` @ `6e04ea01` (all 22 `data-src/json/*.json`
files, 4,176 entries): each ID exists exactly once, in the file shown, and
no other catalogue entry shares its name. Accounting: 44 part-b drafts =
32 genuinely new + these 10 + the 2 pathway drafts already folded in
`../pathway-fold-11-12/`.

## Mapping

| # | Draft (part-b) | Existing entity (real ID, source file) | Handling | Blocks | Rationale / what the draft adds |
|---|---|---|---|---:|---|
| 1 | CON:menopause | V45-menopause (`data-src/json/Female.json`) | Scoped blocks | 5 | Exact-name duplicate. Draft adds NG23 specifics: identification rules at 45+, tests not to use, FSH indications, CBT, do-not-offer-first-line list, HRT review timing. |
| 2 | CON:oligohydramnios | V45-oligohydramnios (`Female.json`) | Scoped blocks | 5 | Exact-name duplicate. Adds thresholds (deepest pocket / fluid index), anhydramnios, causative medicines, term-induction discussion, intrapartum monitoring. |
| 3 | CON:polyhydramnios | V45-polyhydramnios (`Female.json`) | Scoped blocks | 5 | Exact-name duplicate. Adds thresholds + twin caveat, amnioreduction/indomethacin positioning, mild-idiopathic reassurance (no surveillance/early birth). |
| 4 | CON:ovarian-hyperstimulation-syndrome | EXP3-ovarian-hyperstimulation-syndrome (`data-src/json/Emergency.json`) | Scoped blocks | 5 | Exact-name duplicate. Existing entry is emergency-management only; draft adds prevention (antagonist/agonist-trigger/freeze-all, cancellation), early vs late disease, risk factors, debrief. Reproductive-endocrinology scope — cross-tag at merge. |
| 5 | CON:overactive-bladder | V47-overactive-bladder (`data-src/json/Renal.json`) | Scoped blocks | 5 | Exact-name duplicate. Existing entry is all-adults/renal; draft is the NG123 women/urogynaecology pathway (bladder training ≥6 weeks, medicine sequencing/counselling, drugs not to offer, 4-week review). Cross-tag at merge. |
| 6 | CON:stress-urinary-incontinence | V45-stress-urinary-incontinence (`Female.json`) | Scoped blocks | 5 | Exact-name duplicate. Adds NG123 categorisation, diary/dipstick detail, pelvic-floor programme specification, duloxetine positioning, surgical set incl. procedures not to offer, decision aid. |
| 7 | CON:urge-urinary-incontinence | V47-urge-urinary-incontinence (`Renal.json`) | **Minimal scoped blocks** (re-tag alternative) | 3 | Exact-name duplicate, thinnest added value of the 10: existing entry already covers causes/investigations/training/drug classes, and the draft largely repeats the overactive-bladder pathway. Only NG123-specific points kept (mixed-incontinence predominant-first, 6-week training, drugs to avoid, containment/deprescribing). If Yamamoto prefers one urgency entity, re-tag/cross-link to V47-overactive-bladder and drop even these 3. |
| 8 | CON:fetal-growth-restriction-surveillance | V45-fetal-growth-restriction (`Female.json`) | Scoped blocks | 5 | Near-duplicate (surveillance framing). Adds RCOG GTG31 specifics: centile definitions, early/late split at 32+0, Doppler intervals/modalities, uterine-artery timing, birth-timing thresholds. |
| 9 | CON:pelvic-organ-prolapse-assessment-and-management | V45-pelvic-organ-prolapse (`Female.json`) | Scoped blocks | 5 | Near-duplicate (pathway framing). Adds NG123/NG210 pathway: symptom domains, POP-Q/compartment exam, do-nothing option, 16-week training for stage 1–2, pessary/mesh-MDT positioning. |
| 10 | CON:recurrent-miscarriage-assessment | V45-recurrent-miscarriage (`Female.json`) | Scoped blocks | 5 | Near-duplicate (assessment framing). Adds RCOG vs ESHRE definition discrepancy, test-by-test assessment, tests not to offer (thrombophilia/NK-cell), unexplained-loss supportive care. |

Total: 48 scoped blocks (9 files × 5 + 1 file × 3). No pair was pure
re-tag-only: even the thinnest (urge incontinence) carries a few
guideline-specific points absent from the existing entry; the re-tag
alternative for that pair is recorded above and in its JSON.

## Format

Follows `../pathway-fold-11-12/`: one JSON per target entity,
`<entity_id>.scoped-blocks.json`, with `entity_id`, `entity_name`,
`existing_source_file`, `source_draft`, `handling`, `folding`,
`adds_beyond_existing`, and `blocks[]` (`block_id`/`type`/`scope`/`body`/
`sources`/`review`/`updated`). Draft definition/aetiology/clinical-features
were condensed into the `assessment` block; investigations, treatment,
red-flags and follow-up carry over directly (urge incontinence: assessment,
treatment, follow-up only). Draft "duplicate risk" meta-sentences were
dropped as non-clinical; no other substance dropped. Every block reuses the
draft's own sources, `review: needs-review`, `updated: 2026-12-15`,
`scope: specialty`. No drug doses anywhere (thresholds, centiles, gestations
and training-programme numbers are guideline parameters, not doses).

## Next step on Ahmed's yes

Push these 11 files to `aizen/v60-drafts` under
`data-src/v60/duplicate-handling/` for Soi Fon QA; Yamamoto applies the
blocks to the existing entities (with cross-tags for #4 and #5/#7) and
retires the 10 standalone drafts in `data-src/v60/part-b/` at merge time
(Aizen does not delete). Open call for Yamamoto: pair #7 minimal blocks vs
re-tag-only into V47-overactive-bladder.
