# QA Yoruichi 6B resubmissions seq1051-1052 — 2026-12-26

Verdict: HOLD integration/merge — needs-review record, no PASS, no merge.
Four fixes verified; synthesis comparisons still await clinician check (none done).

Verified:
- Counts exact: next five 175 items, 27 synthesis differentials, investigations 38 = 15 linked/23 gaps, linked 6A lines 98 (72 with sentence); pilot 215 items, 43 differentials, investigations 40 = 8 linked/32 gaps, lines 64 (47 with sentence). Needs-review throughout.
- Four fixes: (1) CLINICIAN-CHECK.md lists all 70 synthesis comparisons (27 next-five + 43 pilot), ids exact vs graphs, distinguishing text matches, none clinician-checked declared. (2) ACS:33 prasugrel 75+ bleeding caution restored, saved NICE sentence supports it incl. ticagrelor/clopidogrel alternatives. (3) Pancreatitis:28 structured counselling now backed by added saved sentence. (4) Pre-eclampsia:20 baby-outcome sentence saved ("fullPIERS and PREP-S models do not predict outcomes for babies").
- Declared changes verified in diff vs seq1038-1044: asthma-children:13-16 ages 5-16, :16 now NG245 1.2.9 paediatric specialist (not adult 1.2.4); pancreatitis:11 non-tender pulsatile mass; synthesis revisions asthma:08/:09/:12, pancreatitis:08/:11, pre-eclampsia:11, malaria:08/:11; pancreatitis:33 fluid-dose quote removed, evidence now moderate-resuscitation sentence only.
- Pilot diff vs seq1042 locator-fixed set: exactly the 13 declared entries changed, all narrowing to saved sentences or added evidence; no other item changed.
- Next-five diff is wider than declared list: 47 items changed (ACS 10, pancreatitis 8, asthma 11, malaria 9, pre-eclampsia 9). Undeclared changes read as evidence additions and wording narrowed to saved sentences (e.g. ACS:30 DAPT anticoagulation exception, malaria:28 artesunate until oral tolerated, pre-eclampsia:22/23 late-preterm qualifier). No widening found in diff read; declare full change list next resubmission.
- Byte-for-byte rebuild sandboxed: both build packages vs 6A singles-closed, all 10 graphs sha256-identical to delivered files.
- Validator: pilot 0 errors. Next five 0 errors with seq1044 validator (dose check excludes quoted evidence). BUT pilot-build zip's validate_6b.py regressed vs seq1044: evidence-exclusion line removed, so it flags 7 dose-like hits in quoted NICE sentences (aspirin 300 mg ACS; pre-eclampsia 30/8/75/150 mg) on next five. Claim "validator 0 errors" holds only with seq1044 validator; restore that line in pilot package. No dose in own wording outside investigations thresholds.

Remaining:
- 70 synthesis comparisons clinician check; 23+32 investigation gaps; prior declared source gaps unchanged (asthma acute guideline, pancreatitis fluids/analgesia, Sudan malaria protocol, StatPearls-only core).
- Pilot check covered only 95/215 items with saved sentences (sender-declared); 120 unchecked.
- Quoted evidence carries doses — integration must not surface evidence as dosing text.
