# QA Gin taxonomy @391d6b18 + PR #24 @f5fe4ebb — 2026-12-28

Main live-checked `f2562dc2`. No merge performed.

## Taxonomy `gin/v61-taxonomy-live-mappings` @ `391d6b18` — PASS, merge cleared for Yamamoto
- 2 ahead / 0 behind main, 6 files. Android CI `52309567464` success exact head (closes seq1606 HOLD, CI red at v11 packaging).
- Five branches live under correct parents: paediatric-neurology + paediatric-nephrology (paediatrics), child-psychiatry (cross-cutting), cardiothoracic-surgery (surgery), clinical-genetics (internal-medicine). Missing/to-build now only oncology + general-surgery.
- Facet-only four carry `systems []`; paediatric-nephrology carries `[paediatric-nephrology]` (haematuria primary, facet 61→62). `build_knowledge.py` now respects empty systems instead of registering empty k_system — the seq1606 failure cause.
- data-src and assets taxonomy byte-identical (sha256 prefix `77713e231fb4`, 29,066 B). Staged entities carried (neurology 8, child-psychiatry 5, cardiothoracic 37, genetics 37). Test expectations updated consistently (44 systems, cross-cutting cards).
- No clinical content change.

## PR #24 `gin/v61-cns-dose-form-fixes` @ `f5fe4ebb` — PASS WITH CONDITIONS, merge cleared
- Open, mergeable/clean, 1 ahead / 0 behind main, one file `data-src/json/CNS.json` +80/−93. Superseded `b9a6934e` not to merge.
- CI exact head all green: Android push `52308930254`, Android PR `52308966837` attempt 2 success (attempt 1 Robolectric flake), Quick Check `52308966813`.
- Seq1562 blockers verified in patch: PerDay renames (`mgPerKgPerDay`, `mgPerDay`, `mcgPerDay` ×2), exclusive risperidone bands 15–<20 / 20–45 / >45 kg with overlap note, atomoxetine 70 kg boundary note, alpha-2 relabel ×3. Dose values as previously source-verified (seq1606 PASS WITH CONDITIONS at `78065ce1`, rebased).
- Conditions: needs-review/unverified stand — this is not clinical verification or dose approval for release; human review before verified status. Merge order Yamamoto's (taxonomy first unblocks branch integrations).
