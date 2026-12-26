# QA Yoruichi 6B pilot seq983/984 — 2026-12-26

Verdict: HOLD integration/merge — accepted as needs-review pilot of record. No PASS, no merge.

Verified independently from the 9 attachments:
- 5 graphs, 202 items exact (appendicitis 40, bronchiolitis 36, CHF 52, ectopic 35, meningitis 39); all needs-review.
- Validator rerun by QA against final 6A singles-closed package: 0 errors. Totals: causes 22, presentation 24, differentials 30, investigations 40 (8 linked, 32 gaps), scores 7, complications 19, prognosis 17, treatment 43; linked lines 64, 47 with saved sentence.
- Differentials: all 30 basis synthesis as declared. Spot-read all 30 distinguishing lines: clinically sound direction (e.g. meningitis vs viral CSF, bronchiolitis fever >39/focal crackles, ectopic pregnancy-test separation). Weakness: 3 grouped entries (Crohn/diverticulitis/other; reflux/aspiration/anaphylaxis; CHF renal/pericardial/fibrosis/valve) and 2 "not spelled out in source" — grouped comparisons must split before integration (detail-lists).
- Linked rows: 64 lines, 47 with sentence+URL, 17 without — exactly as declared; validator proves findings/evidence byte-match 6A package, but copied rows not re-verified line-by-line against live sources.
- Sources: 59/202 items cite no NICE/CKS/WSES (recount exact), mostly StatPearls last-update only. References dated/accessed; NG126 in appendicitis graph is for ectopic differential/pregnancy test, correct use.
- INV ids: 5/8 linked nodes inv_id null (appendicitis x2, bronchiolitis RSV, ectopic x2); links are string matches, registry empty on v2 branch — integration needs condition_id + INV for every test (shape doc fields 1-2), plus applies_to and score components if calculated.
- Detail-lists: 52 explanations under 80 chars (e.g. "Present in about 40%.", "Less common causes of obstruction.") — evidenced naming, not explaining; lengthen before integration.
- No dose-like text outside investigations (validator regex); drug items defer dosing to BNF/BNFC/NG126 appropriately. Methotrexate/anti-D thresholds match NG126 pattern as stated, needs-review.

Emulator Smoke run 51967478306 (unohana/v61-tasks5-11-tests-v2 @ 573f1562): in_progress at QA time, no conclusion yet — HOLD on PR #14 unchanged until connectedDebugAndroidTest green.
