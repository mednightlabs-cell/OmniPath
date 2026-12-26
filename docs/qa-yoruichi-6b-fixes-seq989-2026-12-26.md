# QA Yoruichi 6B fixes seq989/990 — 2026-12-26

Verdict: HOLD integration/merge — fixes verified mechanically, needs-review pilot of record. No PASS, no merge.

Verified independently from the 10 attachments:
- 208 items exact (appendicitis 41, meningitis 39, bronchiolitis 38, CHF 55, ectopic 35); differentials 36 (8/5/8/8/7); all needs-review.
- Validator rerun by QA (sandboxed) against final 6A singles-closed package: 0 errors. Totals causes 22, presentation 24, differentials 36, investigations 40 (8 linked, 32 gaps), scores 7, complications 19, prognosis 17, treatment 43; linked lines 64, 47 with saved sentence; items_with_evidence 52.
- Lengthened: 52/52 evidence items exact per graph (11/13/12/9/7), no explanation under 80 chars remains. Sample 12 (seed 20261226): explanations faithful narrowings of saved sentences. Ectopic items 07 and 32 evidence URLs are the NG126 PDF while references list the guidance page — same guideline, align URL form at integration.
- Split: 3 grouped entries now 9 separate (appendicitis Crohn ileitis + caecal diverticulitis, other causes to gaps; bronchiolitis reflux/aspiration/anaphylaxis; CHF renal/pericardial/fibrosis/valve), new ids at end, no existing id moved. But 8 of 9 carry placeholder features ("records no features of its own") and thin distinguishing lines — split in form, not yet explained (detail-lists). Source real features for each before integration, or mark explicitly as listed-only differentials.
- Remaining grouped: meningitis "Other listed causes of altered mental state" and ectopic "Urinary infection, ureteric stone or gastrointestinal illness" — split or explicitly accept as grouped before integration.
- Unchanged blockers from seq987: 17 linked lines no saved sentence, 59/202 originally no NICE/CKS/WSES, 5/8 linked nodes no INV id, string-match links, registry empty.
