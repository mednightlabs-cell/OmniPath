# QA — Gin v61 6C task 18 comparison export parity @ aaf4f82b

- Branch: `gin/v61-6c-comparison-export`
- Head: `aaf4f82b45d67b55297ae38e5c27c65a7c45d7f7` (1 commit ahead of main `035c47cd`, 0 behind)
- Files: `Compare.kt` (+37/−9), new `EntityComparisonExportTest.kt` (+91)
- CI on exact head: Android CI `verify` completed / success (run 53106949182)
- Verdict: **PASS** — merge cleared for Yamamoto, needs-review landing only. This is not a clinical PASS; no content was verified or promoted.

## Checked

1. Parity is real: entity (drug / drug-class) comparison now offers Print/PDF, TXT, DOCX, Share in the same order as the organism comparison (Compare.kt:192-195) and care-path comparison (612-615), via the same `printPdf` / `createFile` / `createBinaryFile(DOCX_MIME, …, docxBytes(…))` / `share` routes. No new palette, gradient or animation code.
2. One shared text: all four actions consume the single `shareText` from the new pure `entityComparisonText(...)`; no format can drift from the others.
3. Krabbe gate preserved: section bodies are still passed through `suppressUnsignedKrabbeVaccineWarning(e.id, it.body)` at load (line 473) before becoming rows, so exports inherit the gated text. The new test proves the unsigned vaccine/progression warning is absent from both the export text and the DOCX `word/document.xml`, while the gated remainder ("oversedate") survives.
4. Needs-review labelling: the export text now ends "Needs-review content — verify before clinical use." — Share previously carried no such label, so this also closes that gap.
5. Robustness: `cells.getOrNull(i) ?: "—"` replaces the old direct `cells[i]` indexing, so a short row renders a dash instead of crashing.
6. Export filename is safe: `categoryPlural` returns only conditions/drugs/drug classes/organisms, spaces replaced, e.g. `omni-path-drug-classes-comparison.docx`.
7. Test quality: DOCX parity asserted paragraph-for-paragraph in order against the export text; second test covers names/rows for drug classes. No invented doses or clinical content added; stored Krabbe text in the test is quoted verbatim as a fixture.

## Notes (non-blocking)

- Conditions reach `showEntityComparison` only via non-`startCompare` paths (conditions normally route to care-path comparison); the export works the same there, no issue.
- Device check of the four chips (print sheet, file picker, share sheet) remains part of Ahmed's pre-release device pass; CI + unit test cover the text/DOCX contract only.
