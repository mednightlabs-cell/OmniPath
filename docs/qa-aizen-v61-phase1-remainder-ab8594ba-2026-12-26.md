# QA — aizen/v61-phase1-remainder @ ab8594ba (wording re-QA), 2026-12-26

Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto. No merge performed by Soi Fon.

## Verified
- Exact head `ab8594ba7f81239c38e5a8ade024216ddd71baa4`, 2 ahead / 0 behind main `e2bb12b`, 16 files.
- Android CI `51945567492` completed/success on exact head and branch.
- Wording fix (commit `ab8594ba`, docs/v61/phase1-dependency-map.md only): addendum now states both records — Yamamoto seq 896 / Soi Fon seq 895 record Ahmed confirmed new-ID-only directly on 2026-12-24 ("Use the new id no old id will be used"), Step A old-ID bridge release cancelled, Soi Fon amended QA `e9a3654` withdrew the distribution hold on that basis; Aizen's main-chat record has no such direct confirmation and Ahmed's direct word to Aizen settles the discrepancy; cancelled Step A is not reinstated meanwhile. This removes the previous HOLD wording ("relayed / not directly confirmed / hold not lifted").
- Remaining distribution conditions retained in the addendum: physical-device pass (home render unproven) and store/listing + version decision. Merging this structure branch does not itself decide distribution, bridge, or release.
- Branch scope otherwise: dependency-map doc, pure-move splits of ClinicalScoreLibrary/ClinicalCalculators/ClinicalDose, ClinicalInterfaces catalogue interfaces (same definitions/groups), theme Highlight text-selection. No clinical/dose/calculator content change seen in the diff.

## Condition
- Timestamp note: 13:31 CAT on 2026-12-24 was Yamamoto's Pachat relay (seq 209); Ahmed's direct main-chat confirmation followed later that day. Correct the attribution in a follow-up doc touch; it does not change the governing decision or block this merge.
