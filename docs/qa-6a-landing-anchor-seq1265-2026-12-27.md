# QA — 6A final files landing anchor (Pachat seq1265), 2026-12-27

Verdict: **PASS for landing as needs-review record only — Yamamoto may branch, push and merge the anchored package as needs-review. No clinical PASS, no verified promotion. No merge performed by QA.**

Ahmed accepted 6A as a needs-review record with reduced coverage known (seq1265; coverage confirmation direct 2026-12-26). This closes the seq964 HOLD, whose only blocker was that confirmation.

## Anchored package (land exactly this)
- `6A-19-batches-singles-closed-e9476b20.zip` (seq964), 740,244 bytes, 65 members,
  sha256 `912cfd243723b91409609be5eae0f76ea7cfeb4163bc1bb6f1709f006fa08d44`.
- If the files Yamamoto holds hash differently, stop — that is a different package and needs its own QA.

## Re-verified fresh 2026-12-27
- 19 batches, all `review_status: needs-review`; 186 tests, 816 conditions.
- Labelled lines 3,234 (Diagnosis basis 976, What it means 883, Why it happens 742, Distinguish 633); evidence rows 3,251; 0 `[UNVERIFIED]`.
- Coverage gaps as accepted: Distinguish missing 258/816, Why 158, What 82, Diagnosis basis 79; 73 topic-specific `GAP:` findings retained.
- Prior verification stands (seq964 report, soifon/v60-qa @cd53c5ed): every condition 2+ distinct backing documents (682×2, 123×3, 11×4), 8 singles-closed lines live-checked 7/8 verbatim.
- Caveats ride with the record: Anti-c sentence not live re-verified (403); Gloucestershire guideline past Oct 2024 review; RM Partners Mar 2022 association-only.

## Landing conditions
1. Land verbatim as needs-review; do not promote any line/condition to verified, do not strip GAP/coverage markers.
2. This package is batch conditions/evidence format, not schema-v2 registry format — any conversion into `data-src/v61/investigations/registry.json` is a separate change needing QA on the exact branch head + CI green before merge of that conversion.
3. Human clinical review (D3/D5/D6) still required before any verified status or public-release claim.
