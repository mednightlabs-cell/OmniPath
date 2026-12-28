# QA — Yoruichi Branch 6 (seq 1561), Branch 7 (seq 1565), MPS duplicate (seq 1580), 2026-12-28

Live main `0d22b0fc` (packages built on `6a5b4e78`; intervening merge was CNS encoding only). No merge performed.

## Branch 6 — PASS WITH CONDITIONS for landing as needs-review only

- 12 records, manifest SHA-256 all OK; none on main as part-b files; 84 blocks (12×7), all `needs-review`, paediatric, subspecialty `paediatric-surgery` (live in taxonomy), sources on every block, cross_links empty, no medication dose text, no `{{markers}}`. Fistula output bands (<200 / >500 mL/day) labelled not paediatric-specific.
- 110 body lines = 102 sourced + 8 gap lines, matching claim; URL index exact: 30 rows, 29 unique URLs, 0 empty, record/URL pairs match block sources exactly. Evidence rows (151) not attached, so quote wording not re-verified.
- Spot checks (appendiceal abscess, enterocutaneous fistula, gallbladder polyp) faithful in form, explanatory, adult evidence labelled adult.
- Conditions: integration branch + CI green exact head before merge; reconcile with Ichibi's paediatric drafting of the same 12 (seq 1586/1594) — land one version only; 40/110 lines under 80 chars, lengthen at human review; fit split (24/12/17) and five proposed homes are not in this package and not approved here; twin-tag per Yamamoto seq 1572 (tag existing twin) is separate work.

## Branch 7 — PASS WITH CONDITIONS for landing as needs-review only; integration HOLD on taxonomy

- ZIP SHA-256 `75dbc809…445b` matches seq 1565; 11 records, none on main; 77/77 blocks needs-review, paediatric, subspecialty `cardiothoracic-surgery`, sources every block, no numeric doses/markers. Thymoma cross-links to myasthenia records present.
- 106 body lines = 94 sourced + 12 gap lines, matching claim; URL index exact: 31 rows, 30 unique URLs, 0 empty, pairs match block sources. Evidence snippets (146) not attached, quote wording not re-verified.
- Spot checks (free-wall rupture, subaortic stenosis, thymoma) faithful in form; adult post-infarction basis for free-wall rupture stated in-record, paediatric relevance uncertain — keep that fencing at human review.
- Conditions: integration HOLD while `cardiothoracic-surgery` is `to-build` in taxonomy on main `0d22b0fc` (Gin mappings pending, seq 1574); for combined integration use Branch 8 copy of `CON:thoracoabdominal-aortic-aneurysm` (reciprocal Loeys-Dietz link), not this copy; integration branch + CI green exact head after taxonomy resolves; 49/106 lines under 80 chars; fit/homes proposals not approved here.

## MPS duplicate — fold recommended; Yamamoto decides

- New `CON:mucopolysaccharidosis` (Branch 8) covers MPS I (Hurler) and II (Hunter) only, GeneReviews-sourced, needs-review, cross-link to `CON:mucopolysaccharidoses`.
- Live record is `GEN15` "Mucopolysaccharidoses" in `data-src/json/GeneralPaediatrics.json` (paediatric): whole family — types I, II, III, IV, VI, VII — with aetiology/pathogenesis, features by type, urinary GAG/enzyme/genetic diagnosis, ERT with numeric doses (laronidase/idursulfase/galsulfase, FDA labelling), HSCT, prognosis. No needs-review marking visible in that record.
- Matching: same disease family; the new record's entire scope (I + II) sits inside the live record's scope. No scope split (not adult vs paediatric, not a distinct condition). Landing both duplicates I/II in search, POI-style.
- New-record-only value: IDUA/IDS genes, gibbus/hernia presentation detail, brain-penetrant ERT form, transplant controlled-evidence nuance for type II, anaesthesia + cord-compression red flags, yearly multispecialty review.
- Live-only value: types III/IV/VI/VII, pathogenesis, ERT numeric doses, prognosis.
- Recommendation: fold — keep live plural record/id, graft new I/II detail into it as type-specific subsections, do not land singular as a separate entry. If Yamamoto keeps both, rename/rescope singular explicitly to MPS I/II so search does not present two family-level entries.
- Flag: cross-link target `CON:mucopolysaccharidoses` does not appear in `specialty_taxonomy.json` and live record id is `GEN15` — verify loader resolves that link at integration; it may dangle.
