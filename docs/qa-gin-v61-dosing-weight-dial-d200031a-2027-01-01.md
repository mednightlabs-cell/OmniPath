# QA — Gin v61 dosing weight dial @ d200031a

- Branch: `gin/v61-dosing-weight-dial`
- Head: `d200031ab4d497a22d9e762fdf341f7cf1db0630` (1 commit ahead of main `eadf6ee2d98ed50cc7ef8e1efb89e4c84d98da36`, 0 behind; both re-read live)
- Files: `ClinicalDose.kt` (+32/−0), new `ClinicalWeightDial.kt` (+324), new `WeightDialTest.kt` (+112). Nothing else.
- CI on exact head: Android CI run 53110535951, `verify` completed / success.
- Verdict: **HOLD — one fix before merge.** The dial logic itself is correct and the calculator gate is untouched, but turning the dial while the weight unit is `g` discards the typed weight instead of syncing from it (item 6). Fix that, add a test, and this is a PASS for Yamamoto to merge, needs-review only. This is not a clinical PASS; no content was verified or promoted.

## Checked

1. Scope: exactly the three files above, one commit. `ClinicalDose.kt` changes are additions only inside `fillDoseTool` (dial view + typed-field watcher + caption). No dose parsing, `calculate()`, `ClinicalDosingLogic.kt`, verified/needs-review gate, or stored content is touched — the calculator gate is unchanged. A dial value of 0.0 is also safe downstream: `weightInKg` returns null for value <= 0, and the dial writes nothing to the field until it actually steps, so a blank weight stays blank.
2. 0.1 steps, all decimals: integer tenths throughout (`WEIGHT_DIAL_DEGREES_PER_STEP = 12f`, one turn = 3.0 kg), text built from tenths, so 0.1–0.9 are all reachable and there is no float drift. `everyDecimalStepIsReachableNotJustHalf` and `turningDownStepsThroughDecimals` assert the exact sequences.
3. Steady rate: `WeightDialController.poll` releases at most one step per `WEIGHT_DIAL_STEP_INTERVAL_MS = 60` ms however fast rotation arrives; the view drains waiting steps via `postDelayed(60)`. Touch `eventTime` and `SystemClock.uptimeMillis()` are the same clock base, so the touch and drain paths agree.
4. Cap: accumulated rotation is coerced to ±10 steps (`WEIGHT_DIAL_MAX_PENDING_STEPS`), so a fast spin drains for at most ~600 ms and then stops. Covered by `fastSpinReleasesOneStepPerIntervalSteadily` (360° at once → 1 immediate + 9 drained, then no pending) and `repeatedFastEventsCannotOutrunTheRate`.
5. Rests at 0.0: rotation past either end is discarded in `poll`, never accumulated, so the number cannot flicker or shake at 0.0 (or 300.0); first step up from rest is a clean 0.1. Covered by `zeroRestsInsteadOfShaking`. Range is 0.0–300.0 kg on the dial; typed entry is uncapped (typed > 300 clamps only the dial display, the field keeps its value). Flat shared palette only (`surfaceSoft`/`lineColor`/`muted`/`primary`/`fg`), no gradients, no new easing/animation. 8 tests in `WeightDialTest`, all in the green CI run.
6. **Blocking — `g` unit sync:** the typed-field watcher only syncs the dial when the unit is `kg` (`ClinicalDose.kt:183`), so with a typed gram weight (e.g. 3500 g, the neonatal case) the dial still sits at 0.0. The first dial step then forces the unit to kg (`setSelection(0)`, line 172) and writes the dial's own value (`0.1`) into the field — the typed 3.5 kg is silently replaced rather than stepped from, contradicting "typed field stays source of truth, sync both ways". The existing unit-change listener (lines 1055–1070) also converts the field value on that programmatic `setSelection`, so depending on delivery order it can convert the dial's 0.1 as if it were grams; either way the result is wrong. Fix: seed/sync the dial from the typed value in `g` mode too (typed/1000 → tenths), and guard the unit-change listener so a dial-forced kg switch does not re-convert the dial-written value. Add a test for the seeding conversion.
7. Minor, same area: `WeightDialView.setTenths` returns early when the value is unchanged, which leaves any pending drain steps alive to overwrite a just-typed value that rounds to the same tenth. Clearing pending rotation on every typed sync (always call `controller.setTenths`) closes it.

## Notes (non-blocking)

- Dial is touch-only (focusable, with a content description, but no key/accessibility increment actions); the typed field remains the accessible alternative. Worth a follow-up, not a blocker.
- On-device feel (drag sensitivity, drain after finger lift, landscape/portrait layout at 132 dp) is not covered by CI/unit tests and stays part of Ahmed's pre-release device pass.
