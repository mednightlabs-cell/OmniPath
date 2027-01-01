# QA — Gin v61 6C task 20 specialty membership / sibling jump @ fba53211

- Branch: `gin/v61-6c-specialty-siblings`
- Head: `fba532115a4d8bedd344a5052a13b77522be62bf` (1 commit ahead of main `ec5e8844`, 0 behind)
- Files: `KnowledgeDb.kt` (+20), `KnowledgeRepository.kt` (+2), `SpecialtyExplore.kt` (+157), `Categories.kt` (+25/−1), `EntityScreen.kt` (+98/−2), `SpecialtyExploreTest.kt` (+108)
- CI on exact head: Android CI `verify` completed / success (run 53117967825)
- Verdict: **PASS** — merge cleared for Yamamoto, needs-review landing only. This is not a clinical PASS; no content was verified or promoted.

## Checked

1. Membership is stored data only: `specialtyFacets` reads `specialty`/`subspecialty` facets through `v_facet_resolved` (the `specialty-v60` overlay, same view as the Explore branch browse), deduped, and a database without the resolved view yields no membership instead of failing the detail page. Conditions only (`e.type == "CON"`); other types get empty lists.
2. Resolution is taxonomy-faithful: each branch facet resolves under its taxonomy parent in taxonomy order, cross-cutting branches stand alone on the chip, a specialty facet with no branch under it stays specialty-only, to-build branches resolve with parent + `toBuild` flag, and an unknown facet value is shown prettified as stored rather than silently dropped (data-bug guard; the build validates facet values). Labels come from the taxonomy, never invented.
3. Siblings make no clinical claim: same-branch topics browsed A–Z in the topic's own age group (so adult/paediatric twins do not duplicate), self excluded, deduped across groups, capped at 12 per group and 4 groups, empty groups dropped, heading is the neutral "More in this specialty" with the full branch total and a "Browse all N" jump when capped. One extra row is fetched (`cap + 1`) so self in the first page does not shrink the group.
4. Jumps reuse existing routes: chips and browse-all go through `openSpecialtyMembership` → the same `selectSpecialtyBranch` as the Explore cards, including the merged emergency field for the two emergency branches; specialty-only membership lands at specialty level with the stale age filter cleared. Flat `categoryChip`/`relChip`, no new colours, gradients or motion.
5. Tests cover the resolver (parent resolution, taxonomy order + dedupe, standalone branch, specialty-only, to-build flag, unknown values shown, empty facets) and the sibling grouping (self excluded with full total, cap + cross-group dedupe, empty groups dropped + group cap). No doses, no clinical content, no needs-review marks touched.

## Notes (non-blocking)

- Merge mechanics (Pachat seq 2057/2067): PASS was posted at seq 2054, but no PR exists for this branch and Gin's token cannot create one (403, no Pull requests write); Yamamoto to open the PR and merge. QA verdict is unaffected.

- Candidate rows are fetched per membership before the 4-group cap, and cross-group dedupe can leave a later group below cap when its first 13 rows overlap an earlier group; "Browse all" still reaches the full branch. Cosmetic only.
- The sibling total subtracts self from the browse count; that holds while the build guarantee of exactly one age facet per condition stands (a both-ages data bug would undercount by one, floored at the shown count).
- Device check of chip wrap and the Explore landing remains part of Ahmed's pre-release device pass; CI + unit tests cover the resolver/grouping contract only.
