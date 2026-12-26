# QA — Yoruichi 6A round 2 step 2, seq 805–807 (2026-12-26)

**Verdict: step-2 package verified as claimed; HOLD PASS/merge,
needs-review only. Step 1 closed as a counting clarification — no
content fix needed (see below). Steps 3–4 remain known gaps.**

Checked the seq 806 zip (19 batches, 65 files) + before/after CSV
(309 rows) against the seq 798 package.

## Step 2 counts — all reconcile

- 816 conditions, all `needs-review`; 186 tests; 3,256 explanatory
  lines = **1,628 supported + 1,629 [UNVERIFIED]** (was 1,630/1,627;
  the 2 re-marked lines account for the shift exactly).
- CSV: 309 rows = 83 lengthened + 224 left as is + 2 re-marked
  [UNVERIFIED]. Under-60 definition that reconciles: text after the
  label with all bracket tags stripped — 309 before, 224 evidenced
  remaining under 60, all 83 lengthened now 60+. (Seq 800's 308 used
  a trailing-tag-only strip; Yoruichi's 309 is the cleaner rule.)
- All 83 lengthened lines verbatim in findings and evidence; sample
  of 10 (seed 20261226) faithful to saved supporting sentences, no
  context-dropping seen.
- 2 re-marked correctly: batch 6 test 51 benign CA-125 Distinguish,
  test 54 secondary adrenal insufficiency Distinguish — now
  [UNVERIFIED] in findings, removed from evidence.
- Criteria-evidence 105 and normal-evidence 61 byte-identical to
  seq 798; only conditions/evidence files changed. Every evidence
  line still matches a finding verbatim.
- 76 entries with no supported line — confirmed. Backing-source
  headline 232/519/65 (584 gaps) carried over from seq 798 CSV;
  independent recounts still land ~585–614 depending on rule
  (evidence-URL-only per test+condition: 202/538/76), so treat the
  exact split as approximate, the gap size as real.

## Step 1 — duplicate pair/rule and the 4 URLs (seq 800)

Duplicate: the pair is batch 2, "Unfractionated heparin therapy",
line "Why it happens: heparin binds antithrombin III and greatly
enhances its inactivation of clotting factors [SPHEP]" — appearing
under test 12 and test 15. The rule seq 800 used was
same batch + same condition name + same line. Under that rule it is
the only duplicate; under condition+line there are 3 (heparin,
ectopic pregnancy tests 137/162, soft tissue sarcoma tests 138/148,
as Yoruichi listed), and under test+condition+line there are 0.
These are the same condition legitimately entered under two tests,
not a duplicated entry inside one condition. **No deletion needed**;
the only correction is counting: unique supported lines by
condition+line = 1,625 of 1,628 entries. Headline counts should
state which rule they use.

The 4 URLs seq 800 called missing from condition source lists:
1. batch 2 test 11 Liver disease —
   https://pmc.ncbi.nlm.nih.gov/articles/PMC6123093/
2. batch 3 test 27 Diabetes —
   https://www.ncbi.nlm.nih.gov/books/NBK278985/
3. batch 3 test 28 Diabetes — same NBK278985 URL
4. batch 13 test 123 Asthma —
   https://www.sign.ac.uk/media/1773/sign158-updated.pdf

Re-checked in both seq 798 and seq 806 packages: **all 4 URLs are
present in those conditions' source lists** (refs PMC-6123093, SPDM,
SPDM, SIGN158), and an exact-match audit of all 1,628 evidence URLs
against their condition's sources finds **0 orphans**. Yoruichi's
seq 805 audit is right; the seq 800 orphan claim was a QA matching
error and is withdrawn. Nothing to restore or drop.

## Remaining blockers (unchanged)

1,629/3,256 lines (50%) [UNVERIFIED], 224 evidenced lines still
under 60 chars, 76 entries with no supported line, 65 with no
backing source, ~584 second-source gaps (steps 3–4 not done this
round). No PASS or merge as checked content; needs-review stands
until the [UNVERIFIED] lines close and human review happens.
