# QA — structured investigations pilot, seq1205-1209 (2026-12-27)

Verdict: HOLD integration/rollout — accepted as needs-review draft of record. No PASS, no merge.

Verified: 13 records, 12 gold_standard true + GDM false, sensitivity populated 2 (AF, Addison), specificity 1 (AF), rest null-with-reason, all needs-review, schema fields present, source index 86 pilot + 11 coeliac mappings, coeliac 169 addition 8 findings needs-review. Yamamoto decisions seq1209 applied (no forced split, 7 registry IDs approved as additions, paediatric counterparts later, named-method scope).

Live spot-checks: AF 97.1/100 exact in PMC6443120 but nurse-vs-cardiologist reading of same 12-lead ECG in Danish men 65-74 screening — reader accuracy, not ECG diagnostic accuracy; must not surface as test sens/spec (null or relabel reader study). Addison 92% exact in PubMed 26649617 (5 studies, 100 patients, high-dose) but cortisol cutoff not stated — schema requires cutoff, so obtain it or null. Malaria CDC gold-standard film wording exact; INV:peripheral-blood-film correctly excludes RDT.

Blockers before integration:
1. Bundled test_ids carry gold_standard for only one method: ambulatory-and-home BP (ABPM only, home explicitly not reference), sleep-study (PSG only, not oximetry/polygraphy), sterile-fluid-analysis (joint crystals only), csf-analysis-and-culture (culture only), morning-cortisol-and-synacthen (short ACTH only), spirometry-with-reversibility. Badge/graph weighting on the bundled ID would mislabel the other modalities. Split IDs or add explicit scoped-method field enforced in UI/graph.
2. AF sens/spec as above; Addison cutoff as above.
3. Gout basis single 2018 single-centre study — stronger guideline support still open; keep flagged weakest.
4. Hypertension reference claim abstract-only adult ABPM; AF basis commentary; CF 2008 consensus — acceptable needs-review with those caveats retained verbatim in basis.
5. Malaria record_population labelled paediatric for INF23 — confirm record population; basis itself is all-ages.
6. Coeliac addition sound in structure (8 findings, criteria variants, needs-review); registry ID still to be added per seq1209 before structured record.

All needs-review; clinician check still required before verified.
