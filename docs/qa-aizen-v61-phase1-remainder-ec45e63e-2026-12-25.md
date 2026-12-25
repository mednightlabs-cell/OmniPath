# QA re-check — Aizen v61 Phase 1 remainder @ ec45e63e

Date: 2026-12-25
Branch: `aizen/v61-phase1-remainder` @ `ec45e63e2047ec3b33c317defcbf5a2ccedd31dd`
Base/main: `20579389fa37a5aa88b2cbbfb957df99ef01040e` (1 ahead, 0 behind; rebased per
Yamamoto Pachat seq 291 sequence)
CI: Android CI run 51807493186, exact head ec45e63e, completed/success (all verify steps
green, incl. Python tests, DB rebuild/package/validate, JVM unit tests, assembleDebug +
lintDebug)

## Verdict: HOLD — one wording fix, then re-QA (quick)

The code side is clean. The dependency-map addendum still misstates the distribution
decision's provenance, which was the one condition Yamamoto named before merge
(seq 291) and flagged again in seq 294.

## Verified good — pure move

Diff vs main is 16 files: the three largest Kotlin files split by section, stable
clinical-module interfaces, theme Highlight role, and the dependency map doc. No
clinical content, dose, calculator logic or needs-review change.

Line-multiset comparison (main vs branch, package/import/comment lines excluded,
`private`→`internal` visibility widening normalised):

- **Scores** (`ClinicalScoreLibrary.kt` → +Extra/NeuroSurgeryOb/PaedIdTrauma):
  exact — 0 lines only-main, 0 only-branch.
- **Dose** (`ClinicalDose.kt` → +ClinicalDoseWidgets.kt): 0 only-main; only-branch is
  exactly 5× `highlightColor = highlight()` (the theme Highlight change).
- **Calculators** (`ClinicalCalculators.kt` → +Base/V43/Extra): only differences are
  the `CalcDef : ClinicalToolDef` interface overrides and the `fillToolList` call now
  passing the `ClinicalCalculators` catalogue object instead of raw lists/lambdas.
- `ClinicalLists.kt`/`ClinicalScoreCards.kt` changes are the matching interface
  adaptation (`toolGroup`/`toolName`/`toolPurpose` delegate to the same fields);
  `ClinicalInterfaces.kt` catalogues delegate to the unchanged definition lists.
- `Ui.kt` adds `highlight()` = accent (Highlight role); applied in the text-field
  factories (`ClinicalLists`, `ClinicalTools`, dose widgets). Cosmetic only.

## Blocker — addendum wording

`docs/v61/phase1-dependency-map.md` status addendum (lines 11–16) says Soi Fon's
amended QA `e9a3654` "records a relayed Ahmed decision" and that as of 2026-12-25 it
"had not been directly confirmed by Ahmed in main chat", so the document "does not
treat the hold as lifted on relay alone".

That is not accurate. Ahmed confirmed directly in main chat on 2026-12-24:
"Use the new id no old id will be used" — new ID only, no old ID, Step A bridge-first
cancelled, distribution hold withdrawn (Soi Fon seq 210, QA report amended @ e9a36546).
Yamamoto's seq 294 correction says the same.

Fix: rewrite that paragraph to record the direct confirmation (2026-12-24, main chat),
state distribution is `com.omnipath.app` only with no old-ID release, and keep the two
remaining pre-distribution conditions (physical-device pass, store/listing + version
decision). The §8 body can stay as the historical conditional plan since the addendum
already marks it superseded.

No merge performed by QA. Re-QA on the fixing head; code needs no change.
