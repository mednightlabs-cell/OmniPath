# Re-QA Gin Krabbe vaccine gate @ 8b0fb396 — HOLD (two ungated display leaks)

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Handed by Yamamoto, Pachat Gotei 13 seq 1962 (Gin report seq 1961). No merge by Soi Fon.
- Branch: `gin/v61-krabbe-vaccine-gate` @ `8b0fb39688c5f6c3edc2ced1550983c773d289fd`, single commit, parent = current main `886f46a644690115f99629e693ee7232a2eeebfc`. Compare: ahead 1, behind 0, 6 files +245/-7 — matches Gin's report.
- Main has NOT moved since the branch was cut (still `886f46a6` at QA time). PR #41 (POI fold @ `3a90054b`) is still open/unmerged, mergeable, base `886f46a6`; its 5 files (`data-src/json/Female.json`, `tests/test_v60_integration.py`, `tools/build_knowledge.py`, `tools/build_v11.py`, `tools/specialty_tags.py`) do not overlap this branch's 6 files, so no textual conflict is expected if #41 lands first — but any new head after a fix/rebase needs fresh CI + re-QA on the exact head.
- CI green on exact head: Android CI run 52995058764 completed/success, head_sha `8b0fb396...`, branch `gin/v61-krabbe-vaccine-gate`; check-run `verify` completed/success on `8b0fb396`.

## Verified good

- Temporary display suppression only: `HumanSignOffGate.kt` owner `KRABBE_VACCINE_WARNING_SIGN_OFF_OWNER = null`, no invented name; `signedOff=true` returns text verbatim (test-asserted), so recording a named owner restores display.
- Stored data untouched: no `data-src` file in diff; `data-src/v60/part-b/CON:krabbe-disease.json` blob `a94b49b68ac202c696254b1344f98e51cc9079fa` identical on base and head; stored red-flags body and `draft_notes` vaccination note retained; every block still `review: needs-review`. No dose/clinical promotion anywhere in the diff.
- Gate logic: entity-scoped to `CON:krabbe-disease` only (other entities return text unchanged, test-asserted); regex simulation on the stored sentence yields "Antipsychotics of the atypical group and several seizure medicines together can oversedate." — vaccine clause gone, oversedation caution retained, closing period restored. Bare title/sentence forms suppress to empty.
- Surfaces correctly gated: condition page section bodies at load (`loadEntityPageData`, incl. collapsible Red flags), entity export/share/print section bodies (`entityPlainText` sections loop), compare section columns (`Compare.kt`), care-path model at load (`loadPathModel`: shipped step title/detail, findings, attrs incl. `summary`), and mind-map `cleanBranches` label/body regardless of caller. Search cards unchanged (summary/definition only; no snippet surface found in app code).
- Tests: 5 tests in `HumanSignOffGateTest.kt` cover both named surfaces, stored-text retention, signed-off verbatim restore, other-entity exemption, bare forms, and mind-map derivation from gated and ungated models. CI green includes them.

## HOLD — two leaks defeat the suppression while unsigned

Ahmed's decision (seq 1953) is that the caution must not show in patient-facing views until a named human signs it. Two display paths still carry it verbatim:

1. **Entity export/share/print care-path outline** (`EntityScreen.kt` `entityPlainText`, ~L1084-1110): reads `k.pathSteps(e.id)` and `k.pathAttrs(...)` directly, bypassing `loadPathModel`'s gate, and prints each step's `summary` attr. Per `tools/carepath.py` `step_summary`/`set_summaries`, a step's summary is the lead sentence of its detail (cap 170) — for the Red flags step that is the full stored sentence including "routine vaccines can speed progression" (153 chars). So export/share/print still shows the unsigned caution in the outline even though the sections below it are gated. Fix: gate titles and summary attrs here (reuse `gateKrabbeShippedSteps`/`gateKrabbeAttrs`, or `suppressUnsignedKrabbeVaccineWarning` on title/summary).
2. **Verbatim source quotes** (`PathScreen.kt`): `loadPathModel` gates steps/findings/attrs but not `k.pathSources(...)`. Per `tools/carepath.py` `prov_for`, the Red flags step's provenance quote is the full segment text (the stored sentence). It renders in the full-tree/compare full-detail cell (`pathPhaseCell`, `ps.first().quote.take(160)` — the sentence is 153 chars, so it shows whole) and in care-path export (`pathPlainText`, full quote). Fix: gate source quotes at load (e.g. `gateKrabbeSources` applying the same suppression to `quote`), keeping source name/locator.

Add tests asserting both paths carry no vaccine text while unsigned (export outline summary; source quote in full cell/export), keeping the oversedation text.

## Verdict

HOLD — do not merge `8b0fb396` as-is. The gate core, scope, stored-data retention and CI are right; the two leaks above must be closed first, then fresh CI on the new exact head + Soi Fon re-QA, merge through Yamamoto only after PASS. Needs-review only throughout; no clinical PASS implied.
