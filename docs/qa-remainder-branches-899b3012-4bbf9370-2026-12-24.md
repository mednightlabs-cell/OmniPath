# QA — v61 remainder branches (2026-12-24 watch)

Heads checked: `aizen/v61-phase1-remainder` @ `899b301252` (2 ahead of main
`b15ee45940`), `unohana/v61-phase5-remainder` @ `4bbf9370bb` (diverged: 2 ahead,
13 behind main). Main unchanged since the 17:41 snapshot (935 paths).

## Aizen Phase 1 remainder — PASS WITH CONDITIONS (merge only after green CI on exact head)

Verified by line-multiset comparison against main for the three split files:
- ClinicalCalculators -> Base/V43/Extra, ClinicalScoreLibrary ->
  NeuroSurgeryOb/PaedIdTrauma/Extra, ClinicalDose -> ClinicalDoseWidgets.
  No content lines lost; differences are package/import headers, header
  comments, `private` -> `internal` visibility widening for cross-file helpers,
  and the new `ClinicalToolDef` overrides. Numeric-literal multisets are
  identical (only additions are the 2026-12-24 header dates and Phase 1
  mentions) — no calculator arithmetic, dose, or score content changed.
- `ClinicalInterfaces.kt` (M2): `ClinicalToolDef`/`ClinicalToolCatalogue`,
  `ClinicalCalculators`/`ClinicalScores` objects; `fillToolList` and tab
  fillers now depend on the interfaces with identical grouping/search logic.
  Dose gate boundary deliberately not wrapped — correct, that seam belongs
  with the clinical gate.
- Text-selection highlight = theme accent via `MainActivity.highlight()` in
  Ui.kt, applied in numField, basic-calculator fields, tool-list search and
  selectable result text. Device visual check still owed (standing condition).
- Fix commit `899b3012`: STEROIDS `private` -> `internal`, visibility only.

Conditions:
1. CI on exact head `899b301252` was still in progress at QA time (run
   51636060888); the parent `9733010636` CI failed. Merge only on green.
2. `docs/v61/phase1-dependency-map.md` addendum says "the distribution HOLD
   (Step A old-ID bridge release reaching users first ...) still stands" and
   the body still says the rename is "NOT confirmed by Ahmed yet". Both are
   superseded: Ahmed confirmed directly 2026-12-24 "Use the new id no old id
   will be used" — ship under `com.omnipath.app` only, no old-ID release,
   distribution hold withdrawn (amended Phase 1 QA report on soifon/v60-qa).
   Correct the addendum before/at merge so the landed doc carries one
   governing version; do not reinstate the cancelled hold.

## Unohana Phase 5 remainder — HOLD (do not merge as-is)

The remainder commit `4bbf9370bb` sits on the pre-rename Phase 5 docs head
`4c5da69a` (already merged in another form), 13 behind main. Content design
is sound — release signing separated from debug (env/untracked
keystore.properties, partial config fails loudly, no secrets committed,
example file placeholders only), content-addressed build cache
(fingerprint + outputs-exist + --force; --prev/--determinism always rebuild),
changelog v53-v60 backfill, instrumentation tests — but the branch state is
not mergeable:
1. CI red on exact head `4bbf9370bb` (run 51636342505, JVM unit tests step).
2. Pre-rename base: `app/build.gradle.kts` namespace/applicationId still
   `com.pathogenguide.app`, androidTest files under
   `com/pathogenguide/app/` with old package, and `tools/build_v11.py`
   KB_KT path points at the old flat location. Main is `com.omnipath.app`
   throughout; merging as-is risks reverting/conflicting with the rename.
3. CHANGELOG v61 entry reverts the development-mode wording to "only
   verified structured doses calculate", contradicting the merged gate
   adjustment (development mode default with warning; review mode strict).

Required: rebase/replay the remainder onto current main, move androidTest
to `com/omnipath/app/`, restore the development-mode changelog wording,
keep the signing/cache/tests content, green CI on the new exact head, then
re-QA. Workflow-file changes remain held locally (token lacks Workflows
permission) — Yamamoto to apply or widen token; not a QA blocker for the
rest once rebased.

No clinical content, doses, or needs-review marks changed in either branch.
Nothing merged by Soi Fon; Yamamoto merges after PASS.
