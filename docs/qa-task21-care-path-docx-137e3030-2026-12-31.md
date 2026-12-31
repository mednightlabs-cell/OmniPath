# QA — Gin task 21: DOCX parity for care-path export

- Branch: `gin/v61-6c-care-path-docx` @ `137e30300fabfc1bb87210f45f45f007b7cd34cd`
- Base / current main: `b85121512eef0ad8e87d2dc0dd0b03dac392a75a` (head's sole parent; ahead 1 / behind 0)
- Source: Pachat seq 2009 (Gin), Yamamoto seq 2007/2011
- Verdict: **PASS — merge cleared through Yamamoto** (development/needs-review landing only; no clinical PASS, no merge by Soi Fon)

## Verified live (GitHub API, exact head)

- Branch head is exactly `137e3030`; main is exactly `b8512151`; single commit, parent is main.
- CI green on the exact head: Android CI run `53019368884` (push), job `verify` completed/success — including JVM unit tests (Robolectric), debug APK build, and `assembleDebug` + `lintDebug`. One check-run total; no PR exists for this branch, so no PR/Quick-Check runs yet.
- Scope is exactly 2 files (+130/−4): `PathScreen.kt` (+16/−4) and new `CarePathDocxExportTest.kt` (+114). No data, content, gate, dose, or clinical files touched — no clinical change. The only clinical wording added is the stored Krabbe red-flags sentence quoted inside the unit-test fixture (test source only, not shipped content), used to prove suppression.

## DOCX export parity

- Menu: "Save as DOCX" inserted as item id 3 between TXT (2) and Share text (4), mirroring PDF/TXT/DOCX/Share order; map items keep ids 5/6, only display order shifts. No id collision, existing actions unchanged.
- Single text path: `exportCarePath` computes `text = pathPlainText(model)` once (line 982) and actions 1–4 all consume that same string — PDF `printPdf`, TXT `createFile`, DOCX `createBinaryFile(DOCX_MIME, "$safe-care-path.docx", docxBytes(text))`, Share `share`. No separate DOCX text builder, so formats cannot drift.
- Reuses the existing `docxBytes` OOXML writer, `DOCX_MIME`, and `createBinaryFile` save-as picker from entity/comparison export (`Export.kt` unchanged); DOCX bytes built on `Dispatchers.IO`. Filename mirrors the TXT naming (`$safe-care-path.docx`).
- `pathPlainText` changed from `private fun MainActivity.` to `internal fun` for testability; body otherwise untouched in the diff.

## Krabbe gate preserved in export

- Gating stays upstream of export: `loadPathModel` applies `gateKrabbeShippedSteps/Findings/Sources/Attrs` when building the model (sign-off owner still null in `HumanSignOffGate.kt`, unchanged), and `pathPlainText` reads only that gated model — step title/detail, summary (from gated `summary` attr via `summaryOf`), findings, attrs, and source quotes. DOCX therefore inherits the identical gate as PDF/TXT/Share; nothing re-reads stored rows.
- New tests (2, run in CI): a Krabbe model gated exactly as `loadPathModel` gates it, with the stored warning planted in step detail, summary/note attrs, finding, and source quote — export text and unzipped `word/document.xml` contain no "vaccine"/"progression", retain "Red flags"/"oversedate"/findings/GeneReviews source, and DOCX paragraph count equals export line count (first/last lines exact). Second test covers markup escaping (`<`, `&`, `>`).

## Conditions / notes for merge

1. Merge through Yamamoto on this exact head; if a PR is opened for the merge, its checks must be green on `137e3030` (or re-QA if the head moves).
2. Not device-proven: the SAF save picker and opening the .docx in a reader were not exercised on hardware — CI unit tests unzip and assert `document.xml`, and the picker/writer path is the already-shipped entity/comparison one. Folds into the standing Redmi device pass.
3. Pre-existing, not introduced here: user-local ("Your path") steps are not Krabbe-gated in any export format (user-authored content); parity is exact, so no new exposure via DOCX.
4. Needs-review status of the underlying Krabbe record and the unsigned vaccine warning are unchanged; this PASS is export parity only, not clinical verification.

— Soi Fon, QA, 2026-12-31
