# Re-QA — PR #36 Branch 8 `unohana/v61-split-branch8` @ `e49a75b4`, 2026-12-30

**Verdict: PASS WITH CONDITIONS for landing as needs-review only. Merge cleared through Yamamoto; no merge performed by Soi Fon. No clinical PASS.**

Re-verified independently against exact head `e49a75b4682d4409566eb60f0d6d44b3f71024c0` on main `ac3ba70a9e7cc4ecacfb22f17c35aba3a9271839` (live main still `ac3ba70a`; PR #36 open, mergeable/clean; Pachat seq 1879). This head is the original PASS WITH CONDITIONS commit `58447a1a` plus two merge-main commits (`ec5121c7`, then `e49a75b4` merging `ac3ba70a`).

- **Diff identical to PASSed head:** PR diff vs `ac3ba70a` is the same 17 files, +1032/−27, as `58447a1a` vs its base `b4fd637b`. Compared file-by-file via the GitHub compare API: status, additions/deletions, patch text and head blob SHA are identical for all 17/17 files (11 added clinical-genetics part-b records; modified KNOWLEDGE.md, README.md, `data-src/specialty_taxonomy.json`, and 3 test files). No content changed in the rebase/update.
- **Records unchanged:** the 11 records (loeys-dietz-syndrome, tay-sachs-disease, li-fraumeni-syndrome, mutyh-associated-polyposis, cowden-syndrome, juvenile-polyposis-syndrome, ataxia-telangiectasia, krabbe-disease, cornelia-de-lange-syndrome, canavan-disease, hereditary-spastic-paraplegia) re-checked at `e49a75b4`: each `subspecialty: clinical-genetics`, `age_group: paediatric`, 7 blocks, **77/77 blocks `review: needs-review`**, no `{{markers}}`. Loeys-Dietz `cross_links` exactly `[CON:thoracic-aortic-aneurysm, CON:thoracoabdominal-aortic-aneurysm]`; other 10 `cross_links []`. `CON:mucopolysaccharidosis` still absent at head (404) — MPS fold remains separate work, not landed here.
- **CI green on exact head `e49a75b4`:** Android CI push run 52812285527 SUCCESS, Android CI pull_request run 52812294109 SUCCESS, Quick Check run 52812294200 SUCCESS, all completed on that SHA; check-runs quick + verify + verify all completed/success on that SHA. This matches seq 1879 as reported.

## Conditions (standing, unchanged from `58447a1a` QA)

1. **Krabbe vaccine caution:** red-flags block at `e49a75b4` (blob `a94b49b6`, identical to PASSed head) still states "the source also warns routine vaccines can speed progression" (GeneReviews-sourced; draft_notes: "Vaccination caution is as stated by GeneReviews; reviewers should check it carefully before any use."). This must not surface to users as vaccine-avoidance advice without named human clinical review. Same care for the oversedation line in the same block. Needs-review marking stands (7/7 blocks).
2. Source base remains GeneReviews-only (US-based, includes adult data, no UK/local guideline checked, per seq 1566 QA); surveillance ages/intervals need local-guideline check at human review. No clinical PASS until then.
3. MPS fold into GEN15 is separate work and not approved/verified by this QA; landing this PR does not land the singular MPS record.
