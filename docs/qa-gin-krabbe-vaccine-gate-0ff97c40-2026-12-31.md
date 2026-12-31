# Re-QA Gin Krabbe vaccine gate @ 0ff97c40 — PASS (both leaks fixed; needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2026-12-31. Handed via Yamamoto/Gin, Pachat Gotei 13 seq 1981 (Gin updated head). No merge by Soi Fon; PR opening and merge are Yamamoto's after this PASS.
- Branch: `gin/v61-krabbe-vaccine-gate` @ `0ff97c40b150ef00687bb36e6b78ef48659b34e2`, updated onto current main `223e74f37b6230519a9fb5c6f72f8f8e8682c0c9` (PR #41 POI fold merged). Compare main...head: ahead 2, behind 0, 6 files, all Kotlin code/test — matches Gin's seq 1981 report; no overlap with PR #41.
- CI green on exact head: Android CI run 53001858759 completed/success, head_sha `0ff97c40...`, branch `gin/v61-krabbe-vaccine-gate`; check-run `verify` completed/success on `0ff97c40`.

## Leak 1 — entity export outline (entityPlainText): FIXED

- `entityPlainText` (EntityScreen.kt) now runs `k.pathSteps(e.id)` through `gateKrabbeShippedSteps` and `k.pathAttrs(...)` through `gateKrabbeAttrs` before printing titles and per-step `summary` attrs, so the care-path outline in export/share/print no longer re-shows the unsigned caution via the summary lead sentence. Section bodies in the same export were already gated and remain so.
- Test `unsigned warning suppressed from entity export outline summary` covers gated titles/summary, oversedation text retained, stored rows untouched, signed-off verbatim restore, other-entity exemption.

## Leak 2 — source quotes (pathSources in loadPathModel): FIXED

- New `gateKrabbeSources` in `HumanSignOffGate.kt`; `loadPathModel` (PathScreen.kt) now gates `k.pathSources(shippedIds)` alongside steps/findings/attrs. Quote text is suppressed, source name/locator kept, a caution-only quote becomes blank.
- Both quote renderers omit blank quotes (`quote?.takeIf { it.isNotBlank() }`): full-tree/compare full-detail cell (`quote.take(160)`) and care-path export (full quote), both reading `model.sources` from the gated model. Compare builds its models via `loadPathModel`, so it inherits the gate.
- Test `unsigned warning suppressed from source quotes` covers full + 160-char renderings, blank/null quote handling, stored retention, signed-off verbatim, other-entity exemption.

## Stored data unchanged, needs-review

- No `data-src` (or any data) file in the 6-file diff. `data-src/v60/part-b/CON:krabbe-disease.json` blob `a94b49b68ac202c696254b1344f98e51cc9079fa` identical on main `223e74f3` and head `0ff97c40`; stored red-flags body still carries the caution verbatim and `draft_notes` vaccination note retained.
- All 7 blocks still `review: needs-review`; caution appears only in the red-flags body (plus draft_notes). No dose/clinical promotion, no new clinical claims in the diff.
- Sign-off owner still null (`KRABBE_VACCINE_WARNING_SIGN_OFF_OWNER = null`), no invented name; gate helpers take optional `signedOff` (default real state) so tests prove verbatim restore once a named human signs.

## Independent leak hunt

- Regex simulation on stored forms: full sentence → "Antipsychotics of the atypical group and several seizure medicines together can oversedate."; bare title and standalone sentence → empty. Oversedation caution retained throughout.
- Other direct readers checked at head: `ClinicalDose.kt` uses `pathSteps` only for dose duration text and `allSections` only for the chosen drug row — neither surfaces Krabbe section/step text. `.sections(` callers are Compare and EntityScreen (both gated) plus a test. Mind-map `cleanBranches` gate and condition-page/compare section gates from the first commit remain in place.

## Verdict

PASS for merge by Yamamoto (needs-review only; display suppression stays until a named human signs off). PR creation on `0ff97c40` is Yamamoto's (Gin token lacks Pull requests write, seq 1981). Any new head needs fresh CI + re-QA on the exact head.
