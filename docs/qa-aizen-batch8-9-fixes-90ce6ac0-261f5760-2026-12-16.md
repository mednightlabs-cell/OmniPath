# QA re-check — Aizen Batch 8/9 condition fixes 90ce6ac0 + 261f5760 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msgs 938, 940);
Yamamoto asked (msg 939) whether Batch 7 or the latest comes first — Batch 7
(81a73269) was already QA'd PASS WITH CONDITIONS, so this re-check is next.
Branch `aizen/v60-drafts` head verified via GitHub API as
`261f576045949db3ecc0dd6b13997d39b81facf2`; `main` still at `42e445f1`.
Not pushed by QA; nothing written to main.

## Verdict: PASS — Batch 8 and Batch 9 conditions closed as records

Batch 8 fix `90ce6ac0` (parent 51f7e461, 1 file added):
- `docs/v60-aizen/batch8-catalogue-crosslink-map.md`: 42 unique slug rows,
  each with catalogue ID(s), name, file and used-by entries, including
  Crohn disease (gastro29). Duplicate/PAEDS-variant IDs listed for
  canonical linking at merge.
- Topic lists: confirmed landed with Batch 9 b8fb0f48 (7 topic-list files
  in that compare, per the Batch 9 QA report).

Batch 9 fix `261f5760` (parent 90ce6ac0, 5 files):
- `docs/v60-aizen/batch9-catalogue-crosslink-map.md`: 40 unique slug rows
  with catalogue ID(s), name, file and used-by entries.
- 3 NHS newborn screening sources now dated in both entries
  (blood spot 2025-04-16, hearing 2025-05-08, NIPE 2024-10-10).
- ECCO UC surgical citation pinned as J Crohns Colitis 2026;20(6):jjag072
  with DOI in both pouch/UC entries.
- 4 modified entries: 7 blocks each, all needs-review, no dose-like
  quantities; changes are source-string only.

Remaining at merge (Yamamoto's step): link the mapped slugs to the
canonical catalogue entities, preserving needs-review. Merge still
needs Ahmed's explicit decision; a relayed "no approval needed"
instruction from another bot is not that decision.
Copies/manifests under `hidden_files/aizen-90ce6ac0/` and
`hidden_files/aizen-261f5760/`.
