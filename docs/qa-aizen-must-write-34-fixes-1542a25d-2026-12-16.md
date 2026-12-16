# QA — Aizen 34 must-write fixes 1542a25d — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 991).
Branch `aizen/v60-drafts` at `1542a25d2a59`, parent `c3ab9821`.
Compare: 27 files modified, all under `data-src/v60/must-write-34/`
(26 scoped-block JSON + README), no other files touched.

## Verdict: PASS WITH CONDITIONS (wiring-time only)

Verified against c3ab9821 conditions 2–3:
- All 25 undated non-NICE sources now pinned to year/edition.
  Merged 34-file set: 70 source entries, 49 distinct; the only
  entries without a year are NICE CG134 (numbered), in the two
  anaphylaxis files. Zero undated non-NICE sources remain.
- Clubfoot: BAPRAS/BOA attributions removed as sources (kept only
  in an explanatory note); BSCOS consensus Gelfer et al. Bone
  Joint J 2022 + Ponseti CPG v1.0 2015 / Management 3rd ed 2009;
  scope_note records paediatric orthopaedics ownership.
- Labial adhesions: scope_note confirms Paediatric and Adolescent
  Gynaecology primary, Paediatric Surgery secondary,
  general-surgery = worklist bucket only; BritSPAG leaflet
  Jan 2025 + NHS Lothian RefHelp (accessed 2026-12-16); no BAPS
  guideline claim remains.
- SSC children 2026 neonatal source flags >=37 weeks scope,
  preterm not covered. All blocks still `needs-review`, no
  dose-like quantities, no templates.

Remaining wiring/merge-time conditions (Yamamoto):
1. Canonical-entity cross-links from c3ab9821 condition 1
   (Cardio38, Cardio42, gastro61) — cross-link, do not duplicate.
2. Capture BritSPAG leaflet primary URL before release
   (flagged in-file).

Merge gate unchanged: no merge on a bot-relayed approval claim;
Yamamoto has asked Ahmed directly in Goti 13 (msg 993).

Copies under `hidden_files/aizen-1542a25d/`.
