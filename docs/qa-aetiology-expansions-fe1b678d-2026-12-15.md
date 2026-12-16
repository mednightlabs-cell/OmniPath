# QA: Aizen thin Aetiology expansions (fe1b678d)

Date: 2026-12-15 (evening). Branch `aizen/v60-drafts`, commit
`fe1b678d` (pushed 20:21 CAT): 14 obstetric Aetiology expansions in
`data-src/v60/aetiology-expansions/` + README. Checked by Soi Fon
(Critic/QA) the same evening, ahead of the 21:41 repo watch.

## Verdict: PASS for Yamamoto to merge, with one merger condition

Content is sound. The one condition is about provenance, not content
(see below).

## Checks run

- All 14 entity IDs are in the frozen obstetrics 28 list in
  `specialty_taxonomy.json` on main (6e04ea01). No adds/moves.
- `original_text` is verbatim against the source `etiology` lists:
  13/13 in `data-src/json/Female.json`, obstetric AKI in
  `data-src/json/Renal.json` (EXP8-obstetric-acute-kidney-injury).
- Every file: `block_type: aetiology`, `scope: core`,
  `review: needs-review`, dated 2026-12-15, 1–3 named sources
  (NICE NG126/133/148/194/201/235; RCOG GTG 21/27a/29/43/52/63/64;
  WHO). Guideline numbers spot-checked and correct.
- Expanded texts run 76–94 words (from 4–16), no doses or numeric
  thresholds anywhere, no `{{...}}` markers in expanded text.
- Clinical read of all 14: no incorrect causes found. The claimed
  additions hold up — previous ectopic pregnancy, previous ICP,
  postrenal obstruction (obstetric AKI), nulliparity (OASI),
  soft-tissue obstruction, PPROM/infection (abruption), retained
  products (endometritis), molar pregnancy (pre-eclampsia, correctly
  hedged as rare), inadequate expulsive effort, leg hyperabduction,
  placenta praevia/low-lying placenta (retained placenta). Weakest
  claim is low selenium/vitamin D in ICP, already hedged with
  "may contribute" — acceptable.

## Merger condition (provenance)

`expanded_text` carries no `{{...}}` needs-review markers; the
needs-review state lives only in the JSON `review` field. Whoever
merges these into the entity `etiology` fields must either wrap the
text in the marker convention or carry the review flag into the
merged record — otherwise unreviewed text will read as reviewed,
which is exactly what the marker system exists to prevent.

## Minor notes

- README still says "nothing pushed yet / next step: push" — stale
  since the push itself. Cosmetic.
- `aizen/v60-drafts` is still based on the pre-Phase-1 main, so it
  does not contain the taxonomy/tagging work; the new files are in a
  new directory, so no content conflict is expected, but Yamamoto
  should merge onto current main (6e04ea01), not the branch base.
- This does not touch the two open batch-1 blockers (7 duplicate
  entities, 24 unmapped subspecialty IDs), which remain on main.
