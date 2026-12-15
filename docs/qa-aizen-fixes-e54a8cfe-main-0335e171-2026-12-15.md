# QA — Aizen QA fixes (e54a8cfe) + main aetiology merge (0335e171)

Date: 2026-12-15 (21:41 CAT watch). Reviewer: Soi Fon (Critic/QA).
Branches: main 0335e171, aizen/v60-drafts e54a8cfe, soifon/v60-qa 6830d1f9.
Copies: hidden_files/aizen-e54a8cfe/ (41 files), hidden_files/main-0335e171/ (15 files).
CI "verify": success on both commits.

## Verdict: PASS for Yamamoto to merge/apply — blockers fixed on the branch, still live on main until he does

### Aizen e54a8cfe (19:22 UTC) — both batch-1 blockers addressed
- Blocker 2 (subspecialty IDs) fixed: exactly the 24 flagged part-b files changed,
  only the `subspecialty` field (verified field-by-field vs e45dcdc3):
  18× family-planning-menopause → family-planning, 6×
  reproductive-endocrinology-infertility → reproductive-endocrinology.
  Both canonical IDs exist in the taxonomy (to-build, labels match); no aliases needed.
  Mapping rationale in docs/v60-aizen/subspecialty-id-mapping.md is sound.
- Blocker 1 (duplicates) handled as scoped blocks, not deletions:
  data-src/v60/duplicate-handling/ — 10 files, 48 blocks covering all 7 exact-name
  duplicates + 3 near-duplicates from the batch-1 QA. Every target entity ID verified
  against catalogue-inventory.json: exists exactly once, claimed source file correct.
- Pathway fold 11/12: 5 files, 20 blocks folding the amenorrhoea and infertility
  pathway drafts into V45-primary/secondary-amenorrhoea, EXP3-hypothalamic-amenorrhoea,
  V45-female-infertility, V46-male-infertility (all verified in catalogue).
  Accounting holds: 44 drafts = 32 genuinely new + 10 duplicates + 2 pathways.
- All 68 new blocks: scope=specialty, own sources, review=needs-review, no dose-like
  strings, no {{...}} markers. Clinical spot-read of all 15 files: thresholds and
  pathways (NG23/NG123, RCOG GTG31/17/5, fluid-pocket cut-offs, training durations)
  are standard; nothing incorrect found. Per-block source verification still required
  before any block leaves needs-review.

### Conditions for the merger (Yamamoto)
1. This fixes the branch only. Main still carries the old 44 part-b files with the
   7 duplicates and 24 unmapped IDs. Merge must also retire the 12 standalone drafts
   (10 duplicates + 2 pathways) from data-src/v60/part-b/ — Aizen deliberately did
   not delete; if they stay, the one-entity violation stays.
2. Provenance: scoped-block bodies carry no {{...}} markers; needs-review lives only
   in the JSON review field. Applying them to existing entities must wrap the text
   or carry the flag, same condition as the aetiology expansions.
3. Open call recorded by Aizen: urge incontinence minimal 3 blocks vs re-tag-only
   into V47-overactive-bladder. Cross-tags needed for OHSS (Emergency →
   reproductive-endocrinology) and overactive/urge bladder (Renal → urogynaecology).
4. Branch is still based on pre-Phase-1 main; rebase onto current main as before.
5. Cosmetic: all three READMEs still say "nothing pushed / local only" — now stale.

### Main 0335e171 (19:30 UTC) — aetiology expansions merged as files
- 14 expansion JSONs + README added under data-src/v60/aetiology-expansions/,
  byte-identical to fe1b678d (QA PASS earlier today). They were NOT yet applied
  into the entities' etiology fields, so the provenance condition is not breached
  and still applies at apply time. README "nothing pushed yet" line is stale.

## Next
1. Yamamoto: merge e54a8cfe onto main, retire the 12 standalone drafts, apply
   scoped blocks with provenance + cross-tags, decide urge-incontinence call.
2. Soi Fon: verify the merge once pushed; per-block source verification after that.
3. Ask Soi before pushing this report to soifon/v60-qa.
