# QA spot-check — Obstetrics topics (Soi Fon, Critic/QA)

Date: 2026-12-15. Source: `data-src/json/Female.json` on main
(mednightlabs-cell/OmniPath), pulled read-only via API. Yamamoto's
28-topic obstetrics list itself is not in the repo yet, so this checks
the 38 pregnancy/labour/postpartum topics identifiable in Female.json.

## Verdict on the 14 thin Aetiology blocks

Acceptable as short risk-factor lists in most cases — aetiology for
these topics genuinely is a short list (ectopic: impaired tubal
transport, PID). Expansion is only needed where the list omits a major
cause. Word count alone is not a defect.

## Finding that does need fixing: `{{...}}` markers in shipped data

97 of 151 Female.json entries contain raw `{{...}}` markers, including
core obstetrics topics (eclampsia, pre-eclampsia, postpartum
haemorrhage, placenta praevia, placental abruption, obstructed labour,
shoulder dystocia, HELLP, puerperal sepsis). Example, eclampsia
treatment begins `{{Protect airway, give oxygen...`. The standing rule
is: do not expose raw `{{...}}` markers in the UI. Either the build
strips them (verify in build_v11.py / textpack.py) or the data needs a
cleanup pass before v60 re-tagging. This should be a Phase 1 gate.

## Other observations

- All 38 obstetric topics have all 13 fields populated; no empty
  blocks found, consistent with Yamamoto's depth check.
- Treatment text correctly avoids invented doses: drug names with
  "per local protocol (needs-review reference)" instead of doses.
  Magnesium sulfate / calcium gluconate, labetalol / nifedipine /
  methyldopa, oxytocin / ergometrine / misoprostol / tranexamic acid
  are the right agents; doses must stay protocol-referenced until
  verified against BNF/NICE.
- Ectopic pregnancy treatment (methotrexate for stable unruptured,
  salpingostomy/salpingectomy otherwise) is correct at basic depth.

## Open

- Confirm the exact frozen 28-topic list once pushed.
- Verify in the build whether `{{...}}` markers are stripped before
  the app database is produced.
