# Re-QA — Gin v61 dosing weight dial @ 61dee12f (HOLD fix)

- Branch: `gin/v61-dosing-weight-dial`
- Head: `61dee12fe2babfb48c1d86d7ae85014321204203` (fix commit additive on `d200031a`; branch 2 ahead / 0 behind main `eadf6ee2d98ed50cc7ef8e1efb89e4c84d98da36`; branch, main and parentage all re-read live)
- Fix commit: 3 files, +107/−8 (`ClinicalDose.kt` +29/−5, `ClinicalWeightDial.kt` +32/−3, `WeightDialTest.kt` +46/−0). Whole branch vs main is still exactly those 3 files; no dose parsing, `calculate()`, calculator gate, or stored content touched — no clinical logic, nothing verified or promoted.
- CI on exact head: Android CI run `53113065498`, head_sha `61dee12f…`, `verify` completed / success, every step green including JVM unit tests (Robolectric), `assembleDebug` and `lintDebug` (re-read live, not taken on report).
- Verdict: **PASS — merge cleared through Yamamoto, needs-review landing only.** All three HOLD items from the `d200031a` report are fixed and tested. This is not a clinical PASS.

## HOLD items re-checked

1. **Typed grams seed the dial.** The typed-field watcher now syncs from either unit: `g` mode calls new `weightDialTenthsFromGrams` (grams/100, rounded to nearest tenth, clamped 0–3000, null/NaN/infinite/negative → 0). 3500 g seeds 35 tenths (3.5 kg), so the first step moves to 3.6 up / 3.4 down instead of overwriting with 0.1. `typedGramsSeedTheDial` asserts exactly that, plus 140 g → 1, null/−500 g → 0, and the 300.0 kg clamp.
2. **Unit-listener guard.** The dial callback sets `dialForcingKg` before `weightUnit.setSelection(0)`; the listener routes through new `convertedWeightOnUnitChange`, which returns null (leave field text, only track the unit) when the switch was dial-forced, and clears the flag on every path including the `sel == lastWeightUnit` early return — so the dial's kg value is never re-converted as grams, and no stale flag can swallow a later manual switch. Manual kg↔g switches still convert via the existing `convertMeasuredUnit`. `dialForcedKgIsNotReconvertedByUnitListener` covers forced (3.6 stays), manual both directions (3500 g ↔ 3.5 kg), and null.
3. **`setTenths` always reaches the controller.** `WeightDialView.setTenths` no longer early-returns on an unchanged value; it always calls `controller.setTenths` (which zeroes accumulated rotation) and only skips the redraw when unchanged. The watcher also syncs even when the typed value matches the dial, so same-tenth typing drops any pending drain. Dial-written text is flagged (`settingWeightFromDial`) so it is not mistaken for typing and cannot drop the dial's own waiting rotation mid-drain. `syncingSameTenthDropsPendingDrain` asserts the pending step is dropped and `poll` stays at the typed value.
4. **Tests:** 3 new tests, 11 total in `WeightDialTest`, all inside the green CI run on the exact head.

## Notes (non-blocking)

- The new tests cover the pure helpers and controller; the view/listener wiring itself (the two guard flags) is verified by code inspection against both listener-delivery orders, not by a Robolectric UI test. Final state is correct either way; during a dial-forced g→kg switch `calculate()` can run once against the pre-write field text inside the same call stack, then the dial write re-triggers it with the correct kg value before any frame renders.
- On-device feel (drag sensitivity, drain after finger lift, landscape/portrait at 132 dp) and the g-mode first-step behaviour on a real device stay part of Ahmed's pre-release device pass; CI does not cover them.
- Sequencing unchanged: task 20 `gin/v61-6c-specialty-siblings @ a45c3dc3` rebases onto new main only after this merges, then fresh CI + QA. Not QA'd here on its stale base.
