# QA — demo lanes (watch 2027-01-02 09:41 CAT)

Verdict: **HOLD both — needs-review only, do not merge yet.**
Base: main `d08d8b14` (unchanged since previous snapshot; 1,109 tree paths). No other branch moved. Open PRs: #57 only.

## 1. byakuya/v61-mindmap-slice1-confidence @ d701cb25 (PR #57)
CI on exact head: verify success, quick success.
Sound: own-step stored confidence only; absent/unparseable/out-of-range/NaN -> null; local id collision never inherits; merged duplicates keep a score only when both agree; no invented aggregate; confidence stays suppressed in attr detail lists. Tests cover these.
Hold reasons:
- PR itself states: hold for demo visual-match check before Soi Fon QA; chip format is demo-blind. A diff cannot pass visual/demo match — screenshot/device evidence required.
- `groupBranch` single-generic-lane path puts the step's chip on the lane label (e.g. a lane name), so it can read as lane-level confidence, contradicting own-step-only presentation. Suppress there or label the step; add a test for this path (current test only proves top branches null in its fixture).
- Chip shows a bare percent with no meaning/source/needs-review cue; confirm against demo spec before merge.

## 2. gin/v61-demo-dosing-route-course @ b4ab17de (no PR)
CI on exact head: verify success.
Sound: route derived from stored formulation labels; course total only from entered days (blank assumes nothing); summary keeps needs-review header and arithmetic-only warning; stored-text-only lines copy no calculated dose.
Hold reasons (fix + tests before merge):
- Stale copyable summary: `calculate()` early returns (no picked line; manual dose null -> panel hidden) do not clear `lastDosingSummary`, and editing the drug search text leaves the old summary copyable. Clear it on every invalidating change/early return.
- Detached summary lacks guaranteed context: route/formulation/population/indication/frequency (and weight/age when used) are not explicitly included, so a copied summary can be ambiguous — especially now route is selectable. Add explicit context rows.
- Course total wording: with PRN or frequency ranges it presents a definite whole-course range; the low end assumes doses actually taken at the minimum frequency. Label as conditional/maximum for PRN, or suppress for PRN.
- Pure-logic guards: `courseTotalRange`/`dailyRangeFromPerDose` accept non-finite values (NaN/Infinity pass `<= 0` checks) and inverted frequency ranges; course days accept fractions. Add finite/order guards and tests; decide fractional-day policy.
- Route filter fallback: `formulationLabelsForRoute(...).ifEmpty { allForms }` silently shows other routes' formulations under a selected route. Show empty/not-stated state instead of masking mismatch.
- Route vocabulary: derivation only recognises full route words in labels (no IV/IM/SC/PO/buccal/otic/intrathecal etc., and "injection" is a form, not a route). Verify against the stored formulation-label vocabulary, or derive from a structured route field if present.

## Gate note
Demo-lane QA-gate ownership was reversed by Yamamoto and left pending Ahmed's decision (recorded 2027-01-02). This report is a checkpoint only: nothing merged, no PASS issued. Yamamoto/Ahmed to confirm gate + demo visual match before either lane merges.
