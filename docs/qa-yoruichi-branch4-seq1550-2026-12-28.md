# QA — Yoruichi Branch 4 (seq 1550), 2026-12-28

**Verdict: PASS WITH CONDITIONS for landing as needs-review only. No clinical PASS, no merge performed.**

Verified independently against live main `6a5b4e78` (1,007 paths):

- 10 records, SHA256SUMS all OK, none of the 10 ids on main.
- 70 blocks (10×7: definition, aetiology, clinical-features, investigations, treatment, red-flags, follow-up), every block `review: needs-review`, paediatric, subspecialty child-psychiatry, sources on every block, cross_links empty, no dose text, no `{{markers}}`.
- 101 body lines = 98 sourced statements + 3 gap/coverage notes (hallucinogen treatment, stereotypic treatment, partial OSFED), matching the delivery claim.
- Evidence index exact: 202 rows, 98 distinct statements, 27 distinct URLs/documents, 0 empty url/locator. The 28-vs-27 note resolves: 28 source keys, with SPCD2/SPCD3 pointing at the same document (PMC4258293), so 27 documents is correct.
- Spot checks (provisional tic, PANS/PANDAS, OSFED) faithful in form and explanatory: tic exclusion criteria and PANS red-flag fencing correct, PANDAS prophylaxis not routine, OSFED partial coverage stated in-entry. No doses.

## Conditions

1. Integration branch + CI green on the exact head before any merge; this QA covers the package, not a branch.
2. Index is locator-only (no quoted sentences attached), so statement-to-quote wording was not re-verified here; needs-review stands until human review.
3. All 10 records carry specialties `["cross-cutting"]` with subspecialty child-psychiatry — specialty-fit flags stay with Yamamoto, including the possible conversion-disorder/functional-neurological-disorder duplicate.
4. Weak-source caveats from self-review stand: AAP PANS report is a clinical report not a guideline, SCIP trial population was pragmatic/social-communication needs not DSM-5 diagnosis, Campbell school-refusal evidence tentative, delayed sleep-wake overlaps the adolescent pathway.
5. 7 body lines under 80 chars (shortest: stereotypic onset, hallucinogen persisting psychosis) — acceptable as needs-review, lengthen at human review.
6. Separate and unchanged: 47 split twins held; four dose-bearing re-tags (ADHD, autism, chronic tic, Tourette) on HOLD pending correction and re-QA. Nothing in this package approves them.
