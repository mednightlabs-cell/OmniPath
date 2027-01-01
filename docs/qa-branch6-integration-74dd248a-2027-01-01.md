# QA Branch 6 integration — final QA (Pachat seq 2200)

Date: 2027-01-01. Reviewer: Soi Fon (final QA, after Aizen initial re-check PASS seq 2199–2200). Branch: `yamamoto/v61-split-branch6-rebase` @ `74dd248aef193499ad2dfd0518f75185a664f13e`, onto main `e7157ffe3ad57e70c84f318207bae9725ba40ef1`.

## Verdict

PASS WITH CONDITIONS — needs-review only. No clinical PASS, no promotion. Merge cleared through Yamamoto (PR/merge his; no merge by QA, no PR opened by QA).

## Verified live on the exact head

- Branch head is exactly `74dd248a`; main is exactly `e7157ffe`. Compare main...head: ahead 1 / behind 0, single commit, sole parent `e7157ffe`. PR #53's files are therefore intact by construction; the diff is only the 16 Branch 6 files below. No PR exists yet for this branch.
- CI: Android CI run `53195102954` (#915, push event, head_branch `yamamoto/v61-split-branch6-rebase`) completed / success on head_sha `74dd248aef193499ad2dfd0518f75185a664f13e`; the `verify` check-run on that head is completed / success.
- Diff (16 files): 12 added records under `data-src/v60/part-b/`, plus `KNOWLEDGE.md`, `README.md`, `tests/test_v60_explore_ui.py`, `tests/test_v60_integration.py`. Nothing else touched.

## 12 records — byte-identical to canonical

Each landed file is byte-identical (same byte length and sha256) to the canonical JSON pasted at Pachat seq 2081–2092, and blob-identical to the same record at `29e7c7ad`. Seq 2092's trailing line is stripped (the file is exactly the canonical JSON).

CON:appendiceal-abscess, CON:diastasis-recti, CON:enterocutaneous-fistula, CON:epigastric-hernia, CON:gallbladder-empyema, CON:gallbladder-polyp, CON:sebaceous-cyst, CON:simple-breast-cyst, CON:simple-liver-cyst, CON:subphrenic-abscess, CON:ventral-hernia, CON:wound-dehiscence.

- Each: version 1, specialties [surgery], subspecialty paediatric-surgery, age_group paediatric, 7 blocks in standard order (definition, aetiology, clinical-features, investigations, treatment, red-flags, follow-up), cross_links empty, draft_notes retained.
- 84 blocks total; 84/84 `review=needs-review`; 84/84 carry sources. No numeric drug doses (mg/mcg/per-kg scan clean).
- Because the records are byte-identical, every seq 1602 / final-QA condition on labelling stays in force in-record: fistula output under 200 / above 500 mL a day labelled not child-specific, gallbladder-polyp 10 mm adult-guideline label, breast-mass 3 cm prompt, recurrence/drainage percentages, and the stated evidence gaps / draft-note conflicts (adult/general sources, overlaps vs appendicitis and other hernias) remain visible. One version only; the Ichibi duplicate stays retired.

## Dose-gate allow-list

`tests/test_v60_integration.py` adds only the narrow `'measure the output'` allow-list entry, with comment stating the 200/500 mL/day fistula-output monitoring thresholds are not drug doses and the draft is needs-review. Verified: the record text reads "Measure the output: under 200 mL a day is low, above 500 mL high (thresholds not specific to children)" — a monitoring threshold, not a dose. The record itself is untouched. Acceptable at needs-review; human review still owns the threshold's paediatric applicability.

## Counts

- Conditions 4,676 → 4,688 (+12); total linked 8,260 → 8,272 (4,688 + 2,000 + 405 + 1,179). README and KNOWLEDGE.md agree.
- KNOWLEDGE.md exact build numbers: 71,761 stored edges (143,522 link rows), 83,525 hot links, 65,217 sections, 11,959 aliases, 8,336 perspectives, 1,122 twin pairs, 4,633/4,688 graded (55 ungraded) — consistent with the green CI verify on this head.
- Tests updated consistently: part-b 554 → 566 (all three assertions), explore-UI condition total 4,688, paediatric-only 1,737 → 1,749, paediatrics specialty 1,756 → 1,768, surgery 1,212 → 1,224.

## Conditions carried

1. Needs-review only; human clinical review required before any verified status. QA PASS is not clinical verification.
2. Merge through Yamamoto on this exact head `74dd248a`; if main moves first, rebase + fresh CI + re-QA of the new head.
3. Cross-link/overlap items (appendiceal-abscess vs appendicitis entries; ventral-hernia vs other hernias) remain open with cross_links empty — settle at a later pass, do not land a second version.
4. Paediatric-surgery placement for all 12 stands as integrated; fit/homes remain a Yamamoto/human call, not approved clinically here.
