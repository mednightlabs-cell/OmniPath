# QA — Yoruichi investigations schema-v2 resubmission (Pachat seq1239–1240), 2026-12-27

Verdict: **HOLD integration/rollout — structural blocker closed; accepted as needs-review draft of record. No PASS, no merge.**

## Verified independently

- Attachments: `6A-additions-schema-v2-190e32d1.json`, `records-7-c9469811.json`, `pilot-all20-schema-v2-source-index.json`. 13-record pilot unchanged per seq1239 (not re-attached).
- Validator at main `c4ce93ba` rerun sandboxed on the additions: **7 investigations, 0 errors** (the seq1223 rework's 141 schema-v1-vs-v2 errors are gone). JSON Schema validation also passes.
- Counts exact as claimed: 69 detail lines, 13 categorical findings, 7 conditions, 3 criteria variants, 18 fencing lines; units "not applicable" on all 7; reference_ranges and thresholds empty; TB one categorical finding (negative culture); all needs-review; no `[UNVERIFIED]`, no dose-like text, no detail line under 60 chars.
- Seven records: `method` present and modality-specific on all 7 (culture only, aspirate microscopy, chlamydia NAAT, MRI cauda equina, colonoscopy+histology, non-contrast CT stones, duodenal biopsy). Colorectal sensitivity now **null** with biopsy-yield reason; specificity null (cancer-only cohort). Only numeric accuracy left is low-dose CT stones 96.6/94.9 with population/cutoff/source.
- Index: 61 source URLs, 20 condition records, 7 registry additions; every URL in the two attached files appears in the index (0 orphans).

## Remaining blockers / conditions

1. Sentence-level evidence file (102 entries, 130 sentences, 9/18 fencing lines mapped) **not attached** — line-level support cannot be re-verified from this package; attach it (any form) before integration.
2. `method` enforcement in repository schema/validator/UI still pending (accepted seq1229, not yet implemented) — gold_standard badge must not render for bundled test_ids without method.
3. Declared caveats stand: active-vs-latent TB fencing partly inferred; colonoscopy surveillance US provenance not in cited sentence (fencing line states it, correctly).
4. Everything needs-review, self-reviewed only; clinician check before any verified status. No clinical PASS implied by 0 structural errors.

Next: attach evidence file; implement method enforcement; then re-QA for integration as needs-review.
