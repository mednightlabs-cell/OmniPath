# OmniPath v60 — Phase 3 Batch Plan (Aizen, Planner)

Date: 2026-12-15. Based on Yamamoto's updated plan (Phase 0 recount
verified, Phase 0b audit done). Per-branch exact topic lists are in
`omnipath-specialty-explore-phase0b-worklists.md`, not yet pushed to
the repo when this plan was written; batch sizes below use the
per-specialty and named per-branch counts from the updated plan and
will be reconciled row-by-row when the worklists land.

## Totals

| Specialty | New entries (min) | New entries (balanced) | Must-write blocks |
|---|---:|---:|---:|
| OBS&GYN | 99 | 159 | 0 |
| Surgery | 85 | 155 | 34 (shared with anaesthesia/paed surgery) |
| Paediatrics | 60 | 110 | 2 (paediatric surgery, counted above) |
| Internal Medicine | 45 | 65 | 0 |
| **Total** | **289** | **489** | **34** |

Catalogue: 3,001 → 3,290 (minimum) / 3,490 (balanced).

## Batches, in order

Order per updated plan: OBS&GYN first, then surgery, then paediatrics,
then Internal Medicine. Neonatology and critical emergency topics run
in parallel from the start (Aizen's exception, accepted).

### Batch 1 — Obstetrics completion (parallel-safe, smallest)
- Branch: Obstetrics. New entries: 2 to reach 30 (antenatal care,
  normal labour); +10 more to reach 40 in balanced pass.
- Blocks: 0 must-write. 14 thin aetiology blocks only if Ahmed/Soi Fon
  decide they need expanding.
- Estimate: 1 day drafting, needs-review. Status: started 2026-12-15.

### Batch 2 — OBS&GYN missing branches
- Family Planning & Menopause 29/39, Urogynaecology 23/33,
  Fetal Medicine 23/33, Reproductive Endocrinology 20/30,
  remainder of OBS&GYN 99/159 across gynae oncology and other
  branches per worklist.
- Estimate: 2–3 weeks at free-tier drafting pace, Soi Fon QA in
  parallel. Biggest single specialty batch; split per branch,
  one branch per push to `aizen/...`.

### Batch 3 — Surgery missing branches + 34 must-write blocks
- New entries 85/155 (Plastic Surgery 21/31, Breast Surgery 21/31,
  others per worklist). Zero-entry branches (General, Cardiothoracic,
  Upper GI/HPB) filled by re-tagging (Yamamoto) plus must-write blocks:
  Anaesthesia & Critical Care 17, General Surgery 6, Upper GI/HPB 4,
  Vascular 3, Cardiothoracic 2, Paediatric Surgery 2.
- Estimate: 2 weeks entries + 3–4 days blocks.

### Batch 4 — Paediatrics missing branches
- New entries 60/110 (Developmental Medicine 24/34, Adolescent
  Medicine 21/31, Neonatology in parallel from Batch 1, others per
  worklist). Zero-entry: Paediatric Nephrology/Neurology/Emergency,
  Child Psychiatry (re-tagging).
- Estimate: 1.5–2 weeks.

### Batch 5 — Internal Medicine missing fields
- New entries 45/65 (Palliative Medicine 30/40 — nothing exists yet;
  remainder per worklist). Zero-entry: Oncology (157 existing),
  Clinical Genetics (re-tagging).
- Estimate: 1 week.

## Rules every batch follows

- Dynamic typed blocks from day one; core blocks definition,
  aetiology, clinical features, investigations, treatment.
- Every block: own sources, review = needs-review, updated date.
- No invented doses, ever. Doses/staging/approach as typed fields.
- One entity per disease; separate entry only if definition +
  aetiology + diagnosis all differ.
- Free-tier drafting only: Gemini (verified gemini-3.1-flash-lite),
  Groq GPT-OSS-120B / Qwen3.8-27B fallback. Tavily/Z.AI not connected
  here; verification against BNF/BNFC/NICE/WHO directly until Ahmed
  decides otherwise. Soi Fon is QA gate.
- Push small batches to `aizen/...` only, never main. Yamamoto merges.
  No push without Ahmed confirming the first batch.

## Open decisions (Ahmed)

1. Freeze 28-topic obstetrics list; postpartum mental health placement.
2. Appendicitis: merge adult/paediatric entries or cross-link.
3. Expand 14 thin aetiology blocks or accept.
4. Approve tree, Phase 3 order, timeline/roles.
5. Minimum (289) or balanced (489) target.
