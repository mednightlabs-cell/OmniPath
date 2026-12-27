# QA — Yoruichi sentence-support index (Pachat seq1273), 2026-12-27

Verdict: **Index accepted — evidence-file blocker from seq1250 closed in the agreed structured form. HOLD integration/rollout stands on remaining items. No PASS, no merge. Everything needs-review.**

## Verified independently
- File `sentence-support-index-1188d660.csv` (127,537 bytes) retrieved via Pachat attachment and parsed: **197 rows, 178 unique claim IDs S001–S178, none missing/extra, no duplicate rows.**
- Composition exact as claimed: 188 sourced rows = 102 `6A-additions-schema-v2.json` + 86 record rows (52 pilot + 34 records-7); 9 no-source fence rows (S170–S178), each explicitly labelled no-source (8 scope statements + S177 US-surveillance jurisdiction, correctly not sourced).
- 61 unique URLs, all present in the seq1240 source index (0 orphans either way). Every sourced row carries investigation id, claim id, JSON field, value supported, paraphrase, source title/publisher/version, URL, locator, accessed date — the seq1260 format. 27 versions "not stated", 3 rows no section heading, approximate block numbers: as declared.
- Cross-check vs seq1239 package: all 111 additions values present in `6A-additions-schema-v2.json` (categorical label + interpretation composites); 32/34 records-7 values present verbatim (S063/S064 are the 96.6/94.9 numeric values with population note). Pilot rows reference the 13 pilot investigations (3–5 rows each).
- Live spot-check: S001 locator resolves — NICE NG196 rec 1.1.2 supports the paraphrase and value. Paraphrases otherwise drafter's, unchecked line-by-line; S063/S064 paraphrase does not itself state the numbers (abstract locator does).

## Remaining (rollout HOLD unchanged)
1. `method` enforcement in schema/validator/UI pending — gold_standard badge must not render for bundled test_ids without method.
2. TB active-vs-latent fencing partly inferred; colonoscopy US-surveillance caveat stands (S177).
3. Needs-review, self-reviewed; clinician check before verified status. Index acceptance is not clinical verification.
