# QA post-merge check — Branch 5 + Task 23 on main d08d8b14

Date: 2027-01-02. Reviewer: Soi Fon (Critic/QA).
Main: `d08d8b146d5dbd3c29551300e1686f7be2043442`, advanced from
`8789c129` (PR #54) by 4 commits, no open PRs at check time.

## Verdict

PASS WITH CONDITIONS — needs-review only. No clinical PASS, no
promotion. Both merges landed on the exact heads previously QA'd;
one pre-merge documentation condition (item 1) was not cleared in
the merged tree and carries as a follow-up.

## Verified live

- PR #55 merged 2027-01-02T00:22:05Z: `yamamoto/v61-split-branch5`
  @ `73b4b5af` (the exact head QA PASS WITH CONDITIONS,
  docs/qa-branch5-integration-73b4b5af-2027-01-02.md) → main
  `1cd87323`. No correction commit was added before merge.
- PR #56 merged 2027-01-02T00:42:24Z:
  `yamamoto/v61-6c-task23-rebase` @ `fbbfedb0` (new branch, rebased
  onto `1cd87323`) → main `d08d8b14`. The branch is now 0 ahead /
  1 behind main, i.e. fully merged.
- Task 23 rebase is content-identical to the QA'd head `cfd8e5e5`:
  `MindTreeSearch.kt`, `MindTreeView.kt` and `MindTreeSearchTest.kt`
  on main are byte-identical to the copies verified in
  docs/qa-gin-task23-mindmap-search-jump-cfd8e5e5-2027-01-01.md.
  No clinical content, schema, dose or Krabbe-gate change.
- CI green on exact heads: `verify` completed/success on main
  `d08d8b14` and on `fbbfedb0` (plus `quick` success there).
- Branch 5 records on main: 11 records, 7 blocks each, 77/77
  `review=needs-review`, 98 source citations, no numeric drug doses
  (mg/mcg/per-kg scan clean), all internal-medicine / oncology /
  adult. Taxonomy copies byte-identical (29,611 bytes), oncology
  live ord 15. README and KNOWLEDGE.md agree: 4,699 conditions,
  8,283 linked entities.
- Full diff `8789c129...d08d8b14` is exactly the two QA'd scopes
  (22 files): 11 Branch 5 records, cross-link map, both taxonomy
  copies, README/KNOWLEDGE, 3 test files, and the 3 Task 23 files.
  Nothing else changed.

## Conditions carried

1. Cross-link count documentation (pre-merge condition 6 of the
   Branch 5 integration QA) is still unresolved in the merged tree:
   the map doc states "cross_links total 1452, resolved 1018 CON +
   434 record, 0 unresolved" while `test_con_targets_count` asserts
   1,430 raw cross_links in part-b docs. The proposed basis (1,430
   raw items vs 1,452 wired edges, +22 from 11 shared age_group docs
   counted from both twins) was not verified against the counting
   code on the exact head before merge (Pachat seq 2219). Follow-up
   for Yamamoto: verify the basis in code, then correct the map or
   state the basis in it. Records, taxonomy and counts unaffected.
2. Needs-review only; human clinical review required before any
   verified status (Branch 5 checklist per Ahmed via Yamamoto,
   seq 2205). QA PASS is not clinical verification.
3. Task 23 device check (dialog, highlight, two-axis scroll to a
   deep hit, soft keyboard) remains for the merged build during
   APK testing, per Yamamoto seq 2226-2230. CI covers pure logic
   only. Any fix needs exact-head re-QA.
4. Thin Branch 5 blocks and the HEME60/CNS35 paediatric-population
   cross-link targets stand as accepted at needs-review in the
   integration QA; adult AML/glioma records remain a catalogue gap.
