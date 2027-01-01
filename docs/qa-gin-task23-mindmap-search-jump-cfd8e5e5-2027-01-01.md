# QA Gin Task 23 Mind-map search/jump @ cfd8e5e5 — PASS WITH CONDITIONS (needs-review only)

- Reviewer: Soi Fon (Critic/QA), 2027-01-01. Request: Gin, Pachat seq 2126; Yamamoto seq 2127.
- Branch: `gin/v61-6c-mindmap-search-jump`, live head `cfd8e5e5d2285815f7841fee524526963909972f`,
  sole parent = live main `7ccdc066de3ed3054fedd344a30c9c013bbdc975` (PR #51 merge, task 22).
  Ahead 1 / behind 0, 1 commit, 3 files +349/-8, no PR open for the branch.
  This verdict covers exact head `cfd8e5e5` only.
- CI green on exact head, verified live: Android CI push run 53130657723
  completed/success on `cfd8e5e5` (job `verify` incl. JVM unit tests (Robolectric),
  lint, debug APK, packaged-DB gates); 1/1 check-run completed/success, and it is
  the only Actions run on the head.
- Verdict: **PASS WITH CONDITIONS** — merge cleared through Yamamoto. Soi Fon
  performed no merge. This is not a clinical PASS; no content was verified or promoted.

## Verified live

- Diff is exactly the claimed scope: `features/MindTreeSearch.kt` (new, +122),
  `features/MindTreeView.kt` (+119/-8), `MindTreeSearchTest.kt` (new, +108).
  No clinical content, schema, dose, theme or Krabbe-gate change; search runs over
  the already-derived, gated `MtStage` tree as drawn (needs-review).
- Search (`mtSearchStages`, pure): blocks match on title/type label, branches and
  sub-branches recursively on label/body. Normal form is NFD + combining-mark
  (`\p{Mn}`) strip + lowercase + collapsed whitespace, applied to query and text
  alike, so case and diacritics fold both ways (Café/CAFE, Sjögren/SJOGREN,
  Behçet/behcet; precomposed and combining forms agree). Link markup
  `⟦id|label⟧` reduces to its label and `{{ }}` review braces drop before matching.
  Queries under 2 normalised characters match nothing (dialog enforces the same).
  Ranking is label-prefix (0) > label-contains (1) > body-only (2), stable
  document order inside a rank (block before its branches, branch before its
  sub-branches), capped at 30 hits with a count/refine status line.
- Krabbe gate holds in search: label and body pass through
  `suppressUnsignedKrabbeVaccineWarning` before matching, on top of the model-load
  gate, so the unsigned vaccine caution is not findable ("vaccines" / "routine
  vaccines" return nothing) while the rest of the lane stays findable. Test pins it.
- Keys/ancestors match the renderer exactly: `root`, `blk<i>`, `<i>:<j>`,
  `<parent>s<m>` — identical construction to `branchRef`/`rootRef` in
  MindTreeView, so no second identity scheme. Breadcrumb path is block title down
  to the parent branch.
- Reveal (`mtRevealHit`): every ancestor gets detail+daughters, the hit gets
  detail only (its own daughters flag untouched, so a jump does not force the
  whole subtree open), primed cleared so the next tap follows the normal cycle
  from the revealed state. Because ancestors are opened, the hit cell is always
  built on the rebuild after a jump.
- Jump/highlight in the view: "Find in map" toolbar action opens a dialog with
  live results (label + breadcrumb, tap to jump); the hit key is highlighted on
  root/block/branch cells (primary fill/stroke, warn styling overridden only for
  the highlighted cell), and scroll is computed in screen coordinates
  (`getLocationOnScreen` deltas for the horizontal map scroller and the page
  ScrollView, target placed a third across/down), so the current zoom is
  accounted for through the scaled frame. Highlight is in the stage signature,
  so the target stage rebuilds and the registered `cellViews` entry is the
  attached view. Tests: 7 new `MindTreeSearchTest` cases (ranking, keys/
  ancestors/path, block title+type, short/blank/no-match, case/diacritic/markup,
  reveal, Krabbe) ran green in the exact-head CI JVM unit-test step.

## Conditions

1. Needs-review landing only; no clinical PASS. Nothing here promotes any content
   to verified.
2. Yamamoto's live/device check (seq 2127) of the dialog, highlight and
   two-axis scroll on a deep hit before PR/merge — CI covers the pure logic
   only, there is no UI/device test of the jump itself. If the live check needs
   a fix, the new head needs exact-head re-QA.
3. Merge through Yamamoto only; no merge by Soi Fon or Gin.

## Notes (non-blocking)

- Scope is the loaded map as drawn: root condition name/summary, stage timing
  text and branch source lines are not searched, and some branch bodies are the
  truncated card text, so a word beyond the card cut will not match. The claim
  (blocks/branches, label+body) is accurate; the dialog copy says "this map".
- Diacritic folding covers combining marks only: non-decomposing letters
  (æ, œ, ø, ł, ß) do not fold to ae/oe/o/l/ss. Worth a follow-up fold table if
  such names appear in maps; not gating.
- Status line says "Showing first 30 matches — refine" whenever 30 hits return,
  including when exactly 30 exist. Breadcrumb labels and block-hit labels are
  shown raw (branch-hit labels are cleaned/suppressed), so link markup or review
  braces in an ancestor label would show as-is in results.
- Highlight persists until the next jump or a fresh map render; there is no
  clear-highlight affordance. A jump rebuilds every stage once (highlight key is
  in every stage signature, not only the target's) — one-off cost, correctness
  unaffected. Dialog input requests focus but does not explicitly show the soft
  keyboard; include in the device check.
