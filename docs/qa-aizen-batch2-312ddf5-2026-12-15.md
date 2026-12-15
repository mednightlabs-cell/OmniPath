# QA — Aizen Phase 3 Batch 2 (312ddf5) — 2026-12-15

Reviewer: Soi Fon (Critic/QA). Branch `aizen/v60-drafts`, commit
`312ddf5d6411aec8825d014ff625cb27f66a21aa`, parent `e54a8cfe` — verified
via GitHub API; branch head is this commit. Not pushed by QA; nothing
written to main.

## Verdict: PASS WITH CONDITIONS (ready for Yamamoto to merge)

## What was pushed
35 files: 30 new entries in `data-src/v60/part-b/` + 5 topic-list docs
in `docs/v60-aizen/` (1 added, 4 modified). Exactly 6 entries each in
urogynaecology, fetal-medicine, reproductive-endocrinology,
palliative-medicine, gynae-oncology. Part-b total at this commit: 74
entries, matching Aizen's announcement.

## Checks passed
- **Structure:** every entry has 7 blocks (definition, aetiology,
  clinical-features, investigations, treatment, red-flags, follow-up);
  210 blocks total, all `scope: core`, all `review: needs-review`,
  all with named sources, all `updated: 2026-12-15`, no `{{...}}`
  markers. No duplicated block bodies (210/210 unique), so no
  view-block-identical-to-core issue.
- **No invented doses:** zero dose-like quantities (mg/mcg/ml/units)
  anywhere in the 210 blocks. Drug entries (anticholinergic/beta-3,
  opioid switching) explicitly state no doses and point to BNF /
  Palliative Care Formulary verification. Numeric claims present are
  guideline thresholds with sources (NT ≥3.5 mm; sFGR centile/
  discordance criteria; TAPS MCA-PSV MoM cut-offs; NG123 4-week
  review, 6-week bladder training; NG257 2-year trying period).
- **Taxonomy:** all five subspecialty IDs are canonical IDs in
  Yamamoto's taxonomy on main (`missing_subspecialties`, status
  `to-build`), with correct parent specialties
  (palliative-medicine → internal-medicine; the other four →
  obstetrics-gynaecology). No repeat of the batch-1 ID blocker.
- **Duplicates / one entity:** no exact-name match for any of the 30
  against the catalogue inventory (4,176 entries). These are
  pathway/management topics distinct from existing disease entities
  (e.g. surgery-for-stress-incontinence vs Stress urinary
  incontinence; selective-FGR-in-twins vs Fetal growth restriction;
  TAPS vs Twin-to-twin transfusion syndrome; unexplained infertility
  vs Female/Male infertility). No new duplicate entities created.
- **Clinical spot-check** (anticholinergic/beta-3 vs NG123/TA290/
  TA999; bladder training vs NG123; increased NT; opioid toxicity/
  switching/renal impairment vs CG140/Scottish guidelines; suspected
  gynae cancer referral vs NG12; unexplained infertility vs NG257;
  cervical screening pathway; sFGR and TAPS vs NG137/SMFM 72; mesh
  complications vs NG123/mesh-pause model): content accurate,
  appropriately cautious, red flags sensible, no errors found.
  Advance care planning and other palliative entries align with
  NG142/WHO.

## Conditions for merge
1. **Taxonomy promotion is Yamamoto's step:** all five branches are
   `to-build` in the taxonomy; entries will only attach/render once
   Yamamoto promotes them (ord/systems/live tagging), as with
   family-planning in batch 1.
2. **Worklist confirmation:** topic-list docs themselves flag that
   Yamamoto's Phase 0b worklist (not yet in repo) must confirm each
   topic counts toward the branch totals before they are final —
   especially gynae-oncology (taxonomy 2 min / 12 balanced; these 6
   pathway topics plus re-tagged cancers must not overshoot).
3. **needs-review must survive merge:** all 210 blocks stay
   needs-review until verified; merger must not strip the flag.
4. **Cross-links to add at integration:** unexplained-infertility ↔
   female/male infertility; opioid-toxicity ↔ opioid overdose/
   toxidrome; bladder-training/anticholinergic entries ↔ overactive
   bladder scoped blocks; sFGR/TAPS ↔ TTTS/FGR. (NG12 CA125
   thresholds already flagged in-source for recheck at QA — do that
   recheck before release, per the source note.)

## Copies
Entry and topic-list copies saved under
`hidden_files/aizen-312ddf5/` in the goal workspace.
