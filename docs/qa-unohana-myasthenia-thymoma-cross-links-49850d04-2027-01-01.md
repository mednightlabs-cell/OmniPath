# QA — Unohana reciprocal myasthenia–thymoma cross-links @ 49850d04

- Branch: `unohana/v61-myasthenia-cross-links` (PR #48)
- Head: `49850d04d7f242349300ffaad067c061b829065b` (1 commit ahead of main `ec5e8844`, 0 behind)
- Files: `data-src/v60/reciprocal-cross-refs.json` (new, +37), `data-src/v60/part-b/CON:thymoma.json` (draft note only, +1/−1), `tools/specialty_tags.py` (+14/−8), `tests/test_v60_integration.py` (+13/−4)
- CI on exact head: Android CI push `verify` completed / success (run 53120361966), Quick Check success (53120370963); the duplicate PR-triggered Android CI run 53120370958 was still in progress at QA time
- Verdict: **PASS on QA, merge HOLD** — draft branch only until Ahmed confirms this lane (Yamamoto seq 2064, Unohana seq 2065); after that confirmation, merge through Yamamoto once the PR CI run on the same head is green, needs-review landing only. This is not a clinical PASS; no content was verified or promoted.

## Checked

1. No new clinical claim: `CON:thymoma` already cross-links to `CON:myasthenia-gravis` and `CON:juvenile-myasthenia-gravis`, and its needs-review clinical-features block already states myasthenia gravis is the commonest associated autoimmune disorder (sourced, PMC9497562). The two new blocks are structural pointers back to `CON:thymoma` only — body asserts no association beyond the existing link, no doses, no invented content.
2. Needs-review marks intact: both pointer blocks carry `"review": "needs-review"`, `"type": "cross-ref"`, empty `sources` by design (same convention as the canonical-pairs cross-refs: they link entities, they assert no clinical claim). The thymoma entry's seven blocks are untouched; only its draft note now records the reciprocal wiring.
3. One entity per disease, no duplicates: no entry created, merged or deleted; both hosts are existing catalogue records, counts unchanged. The importer skips a block whose host or `ref` is missing from `k_entity`, and the integration test proves both hosts and the thymoma ref resolve (`skipped == []`, `problems == []`).
4. Importer change is minimal and symmetric: `import_v60_scoped_blocks` now reads canonical-pairs and reciprocal cross-ref files through the same path, keeps per-file provenance, and still hard-fails with a named problem if either file is missing. Counts move exactly as expected: 51→53 entities with blocks, 108→110 blocks stored, stable on re-import.
5. Test asserts each myasthenia host carries exactly one block — the needs-review cross-ref pointer to `CON:thymoma` — so the pointer cannot silently duplicate or displace other scoped blocks.

## Notes (non-blocking)

- Human needs-review clearance of the thymoma entry and these pointers remains open, as for all needs-review content; the juvenile-myasthenia reciprocal link rests on the thymoma entry's existing cross-link, not on a separate paediatric source.
