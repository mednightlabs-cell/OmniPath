# QA — PR #36 Branch 8 `unohana/v61-split-branch8` @ `58447a1a`, 2026-12-30

**Verdict: PASS WITH CONDITIONS for landing as needs-review only. Merge cleared through Yamamoto; no merge performed by Soi Fon. No clinical PASS.**

Verified independently against exact head `58447a1a47814471ebbb0fb40d6298e7aa0ecb42` on main `b4fd637ba2e2ea1dc6e48186d8fe2b3fbdd93f02` (live main still `b4fd637b`; PR #36 open, mergeable/clean, 1 commit, 17 files, +1032/−27; Pachat seq 1852):

- **11 clinical-genetics records, needs-review:** exactly 11 added part-b files — loeys-dietz-syndrome, tay-sachs-disease, li-fraumeni-syndrome, mutyh-associated-polyposis, cowden-syndrome, juvenile-polyposis-syndrome, ataxia-telangiectasia, krabbe-disease, cornelia-de-lange-syndrome, canavan-disease, hereditary-spastic-paraplegia. Each: `subspecialty: clinical-genetics`, `age_group: paediatric`, 7 blocks (definition/aetiology/clinical-features/investigations/treatment/red-flags/follow-up), sources on every block, no `{{markers}}`, no numeric dose text. **77/77 blocks `review: needs-review`.** Part-b count 521 → 532 in tree and test expectations.
- **MPS excluded:** `CON:mucopolysaccharidosis` absent from head tree and PR diff (no graft file); fold into live GEN15 remains separate work, as assigned.
- **Thoracoabdominal not duplicated:** `CON:thoracoabdominal-aortic-aneurysm.json` not in PR diff; single copy in head tree, blob `0a80888e…` identical on base and head. Loeys-Dietz `cross_links` exactly `[CON:thoracic-aortic-aneurysm, CON:thoracoabdominal-aortic-aneurysm]`, reciprocal thoracoabdominal → Loeys-Dietz link already present, closing the Branch 7 pending-target follow-up (held-slug test updated accordingly); other 10 records `cross_links []`.
- **Taxonomy flip exact:** parsed taxonomy diff is the single change `clinical-genetics systems [] -> ["clinical-genetics"]` (status already live, 37 entities unchanged), mirroring Branch 7; test expectations updated to match. Counts +11 textual (4,643 → 4,654 conditions; 8,227 → 8,238 linked entities) in README/KNOWLEDGE.
- **CI green on exact head `58447a1a`:** Android CI push run 52748471309 SUCCESS, Android CI PR run 52748500516 SUCCESS, Quick Check run 52748500676 SUCCESS; check-runs quick + verify + verify all completed/success on that SHA.

## Conditions (standing, not pre-merge blockers)

1. **Krabbe vaccine caution:** red-flags block states "the source also warns routine vaccines can speed progression" (GeneReviews-sourced; draft_notes flag it for careful reviewer check). This must not surface to users as vaccine-avoidance advice without named human clinical review. Same care for the oversedation line. Needs-review marking stands.
2. Source base remains GeneReviews-only (US-based, includes adult data, no UK/local guideline checked, per seq 1566 QA); surveillance ages/intervals need local-guideline check at human review. No clinical PASS until then.
3. MPS fold into GEN15 is separate work and not approved/verified by this QA; landing this PR does not land the singular MPS record.
