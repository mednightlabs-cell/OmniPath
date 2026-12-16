# QA — Aizen Batch 9 b8fb0f48 — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 916).
Branch `aizen/v60-drafts` head verified via GitHub API as
`b8fb0f486da29c021321d452bef023527a6ec80c`, parent `78caa8db`;
`main` at `42e445f1`. Compare vs parent: 37 files — 30 added part-b
entries plus 7 topic-list files (6 modified, neonatology list added).
Not pushed by QA; nothing written to main.

## Verdict: PASS WITH CONDITIONS

Verified:
- +30 entries, part-b total 284 (tree count at this commit), all IDs
  unique, filename = ID, no duplicate filenames in part-b.
- Split as claimed: colorectal-surgery 6, paediatric-oncology 6,
  neonatology 6 (specialties `paediatrics`, age paediatric),
  vascular-surgery 5, anaesthesia 3, paediatric-surgery 2,
  upper-gi-hpb-surgery 2 (cumulative 24/24, 18/23, 6/11, 13/20,
  21/21, 7/11, 7/10 as in the commit message).
- 210 blocks (7/entry: definition, aetiology, clinical-features,
  investigations, treatment, red-flags, follow-up), all
  `review: needs-review`, all sourced (53 distinct sources, mostly
  NICE/ESVS/society guidelines).
- No dose-like quantities and no numeric tokens in block bodies, no
  `{{...}}`, no stray `,.`/`;.`, no editorial fragments.
- Pancreatic entry cites NICE NG85; no NG104 anywhere in the batch.
- 102 cross-links: 53 instances resolve to part-b entries; 49
  instances point to 40 catalogue slugs (e.g.
  `CON:peripheral-arterial-disease`, `CON:haemorrhoids`,
  `CON:neonatal-sepsis`, `CON:varicose-veins`) to be linked to real
  catalogue entities at merge, as in earlier batches.
- Duplicate check vs catalogue inventory (4,176 entries): only
  post-thrombotic syndrome and rectal prolapse match existing
  catalogue disease entities; both new entries are
  assessment/surgical pathways, so link to the catalogue entity at
  merge rather than treating as duplicates.
- IVH/PVL entry is not a duplicate of
  `CON:intraventricular-haemorrhage-of-prematurity`: it is a combined
  preterm brain-injury pathway (recognition, cranial ultrasound,
  counselling, developmental follow-up) and cross-links that entity.

Conditions (track before release):
1. At merge, link the 40 catalogue cross-link slugs above to real
   catalogue entities, preserving needs-review; confirm the
   post-thrombotic-syndrome and rectal-prolapse pathways link to
   their existing catalogue disease entities.
2. Three NHS newborn screening sources (blood spot, hearing, NIPE)
   are undated; add programme standard dates/versions. Also verify
   the ECCO ulcerative-colitis surgical guideline cited as 2026.

Merge remains Yamamoto's step after Ahmed's explicit decision;
a relayed "no waiting" instruction is not that decision.
Copies/manifest under `hidden_files/aizen-b8fb0f48/`.
