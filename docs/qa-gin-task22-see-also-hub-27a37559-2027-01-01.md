# QA Gin Task 22 See-also hub @ 27a37559 — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2027-01-01. Request: Gin, Pachat seq 2097.
- Branch: `gin/v61-6c-see-also-hub`, live head `27a37559efb84401366cfe18270b6db64374d80c`,
  sole parent = live main `e13e88990a8ffbef42727f2ab78d2cae9f84b359` (PR #48 merge).
  Ahead 1 / behind 0, 1 commit, 3 files +314/-1, no PR open for the branch.
  This verdict covers exact head `27a37559` only.
- CI green on exact head, verified live: Android CI push run 53123166668
  completed/success on `27a37559` (job `verify` incl. JVM unit tests (Robolectric),
  lint, debug APK, packaged-DB gates); 1/1 check-run completed/success.
- Verdict: **PASS WITH CONDITIONS** — merge cleared through Yamamoto. Soi Fon
  performed no merge. This is not a clinical PASS; no content was verified or promoted.

## Verified live

- Diff is exactly the claimed scope: `EntityScreen.kt` (+92/-1),
  `features/SeeAlsoHub.kt` (new, +119), `SeeAlsoHubTest.kt` (new, +103).
  No clinical content, schema, dose, theme or Krabbe-gate change; navigation only
  over existing stored links, card labelled needs-review.
- Audit gap is real at base: `relGroups` labelled MENTIONS "See also" (CON) vs
  "Mentions" (ORG/DRG), and the else/CLS group carried MENTIONED_IN but no
  MENTIONS, so drug classes never loaded outgoing mention links. The hub loads
  MENTIONS/MENTIONED_IN for every type (extra query only when not already loaded
  and count > 0) and `addConnections` now filters both relations out, so structured
  links stay in Connections with no duplication; a mentions-only page shows the
  hub and no empty Connections card.
- Aggregation (`seeAlsoHubGroups`, pure): dedupes by entity id across both
  directions, keeps the strongest link style (structured > indication > mention,
  matching `KnowledgeDb.related` ordering and `relChip` solid/light outline),
  records both directions for the chip content description, drops self/blank rows,
  groups by type in fixed Conditions/Drugs/Drug classes/Organisms/Other order,
  sorts documented-first then A-Z, caps per group (24, 500 expanded) keeping the
  loaded unique total. Hub sits after sibling topics, before Connections.
- Exclusions: the loaded twin counterpart and the shown specialty-sibling topics
  are excluded as already linked on the page (see scope note below).
- Expand: "Show all linked topics" appears when expanded, when the per-group cap
  truncates, or when stored mention links exceed the loaded lists; it sets both
  relation keys and reloads with scroll kept (`renderEntity(true)`), "Show fewer"
  clears both. Load cap is 24/relation, 500/relation expanded, as before.
- Tests: 7 new `SeeAlsoHubTest` cases cover both-direction dedupe, strongest-style
  wins, self/twin/sibling exclusion, group order + documented-first A-Z, cap with
  total preserved, blank/empty input, unknown type last. They ran green in the
  exact-head CI JVM unit-test step. No UI/device test of the card itself.

## Conditions

1. Needs-review landing only; no clinical PASS. Nothing here promotes any content
   to verified, and the card's needs-review label stays.
2. Follow-up fix for Gin/Yamamoto to schedule (not gating this merge; if fixed
   before merge, the new head needs exact-head re-QA):
   - Header/group totals are loaded-only: with the 24/relation load cap, an entity
     with more stored mention links shows the loaded unique count as if it were
     the total (the old Connections card showed true per-relation counts). Label
     it as showing/loaded, or surface the stored count, when loaded < stored.
   - If every loaded mention topic is excluded (twin/shown siblings) while stored
     links exceed the loaded lists, `addSeeAlsoHub` returns on empty groups before
     the expand button, so the remaining topics have no hub route. Keep an expand
     affordance in that case.
3. Merge through Yamamoto only; no merge by Soi Fon or Gin.

## Notes (non-blocking)

- Exclusion scope is narrower than "twin + siblings excluded" reads: only the
  loaded counterpart (single-perspective conditions; a multi-perspective twin has
  no counterpart button and can appear in the hub, which is its only link) and the
  shown sibling topics (12/group, max 4 groups) are excluded. Siblings beyond the
  shown cap can still appear in See also — a duplicate link, not a wrong one.
- Expanded state is keyed per relation but toggled as a pair; the 500/group cap
  matches the 500/relation load cap, so a relation with >500 stored links still
  truncates silently apart from the stored-vs-loaded button state.
- Device check of the hub card (chip wrap, expand reload) remains part of Ahmed's
  pre-release device pass; CI + unit tests cover the aggregation contract only.
