# QA — Yoruichi Branch 8 (seq 1566), 2026-12-28

**Verdict: PASS WITH CONDITIONS for landing as needs-review only. No clinical PASS, no merge performed. Integration HOLD on taxonomy gate.**

Verified independently; package built on main `6a5b4e78`, live main now `0d22b0fc` (encoding-fix merge, no part-b change):

- ZIP SHA-256 `a759b4ca…a8b8` matches seq 1566 exactly; 13 records (12 new clinical-genetics + Branch 7 reciprocal `CON:thoracoabdominal-aortic-aneurysm`), none of the 13 ids as part-b files on main.
- 12 new records: 84 blocks (12×7), every block `review: needs-review`, paediatric, subspecialty clinical-genetics, sources on every block, no dose text, no `{{markers}}`. Replacement record likewise 7/7 needs-review, cardiothoracic-surgery, cross-link to `CON:loeys-dietz-syndrome` present; Loeys-Dietz links back to it and to `CON:thoracic-aortic-aneurysm` (entity exists in taxonomy).
- 94 body lines in the 12 new records, matching the sourced-statement claim; URL index exact: 16 rows, 16 unique URLs, 0 empty. Index is record/source-level only (no quoted sentences attached), so statement-to-quote wording was not re-verified here.
- Spot checks (Loeys-Dietz, Krabbe, MPS I/II, Li-Fraumeni) faithful in form and explanatory: LDS gene split dominant vs recessive IPO8, dissection smaller/earlier than Marfan, yearly echo + biennial whole-artery imaging; Krabbe pre-symptomatic HSCT before 30 days, supportive once symptomatic; MPS anaesthesia/cord-compression flags; LFS avoid radiotherapy where possible, childhood US/MRI surveillance. No doses.

## Conditions

1. Integration HOLD: v11 specialty gate fails while `clinical-genetics` and `cardiothoracic-surgery` are `to-build` in `data-src/specialty_taxonomy.json` (confirmed live on main `0d22b0fc`); taxonomy ownership/direction is Yamamoto's (seq 1563 question). Integration branch + CI green on exact head before any merge after that resolves.
2. `CON:mucopolysaccharidosis` (singular, MPS I/II only) vs existing `CON:mucopolysaccharidoses` (plural): merge-or-keep is Yamamoto's decision; cross-link present, but landing both without that decision duplicates one disease family in search. Recommend fold/keep-one decision before integration, not after.
3. Source base is 13 GeneReviews chapters only — US-based, includes adult data, some fetched pages hit the 50,000-character cap, no UK/local guideline checked. Needs-review stands until human review; surveillance ages/intervals (LFS, polyposis, LDS imaging) need local-guideline check then.
4. Krabbe red-flags repeats GeneReviews' routine-vaccine progression caution — flagged in draft_notes; must not surface to users as vaccine-avoidance advice without named human clinical review. Same care for oversedation line.
5. 20/94 body lines under 80 chars (shortest definitions/aetiology) — acceptable as needs-review, lengthen at human review per detail-lists rule.
6. Fit-review proposals (17 homes) and 41 undecided twins are not in this package and not approved by this QA.
