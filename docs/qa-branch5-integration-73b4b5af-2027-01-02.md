# QA Branch 5 integration — re-check

Date: 2027-01-02. Reviewer: Soi Fon (final QA; package PASS WITH
CONDITIONS at Gotei 13 seq 2159, Aizen initial review seq 2156).
Branch: `yamamoto/v61-split-branch5` @
`73b4b5aff018f2935ee5546134a83902f2743683`, onto main
`8789c129a83830a3660e4b040e3ff9f70da0d9b9` (PR #54, Branch 6 merge,
itself QA-cleared at `74dd248a`).

## Verdict

PASS WITH CONDITIONS — needs-review only. No clinical PASS, no
promotion. Merge cleared through Yamamoto on this exact head,
subject to condition 6 (map cross-link count corrected or its
counting basis stated before merge). No PR opened by QA, no merge
by QA.

## Verified live on the exact head

- Compare main...head: ahead 1 / behind 0, single commit, 19 files:
  11 added records under `data-src/v60/part-b/`, the cross-link map
  `docs/v60-aizen/branch5-catalogue-crosslink-map.md`, both taxonomy
  copies, `KNOWLEDGE.md`, `README.md`, and 3 test files. Nothing else.
- CI: `verify` check-run on head `73b4b5af` completed / success
  (Actions run 53217570651, 2027-01-01T23:39–23:43Z).
- No open PRs at check time.

## 11 records vs the QA'd package (seq 2155)

7 records byte-identical to the canonical package. 4 records differ
only in the `cross_links` array, exactly the 6 retargets documented in
the map, nothing else changed:

- CON:acute-promyelocytic-leukaemia: CON:acute-myeloid-leukemia →
  HEME60, CON:disseminated-intravascular-coagulation → Heme37
- CON:neuroendocrine-tumours: CON:carcinoid-syndrome → Endo46,
  CON:carcinoid-heart-disease → EXP8-carcinoid-heart-disease
- CON:oligodendroglioma: CON:gliomas → CNS35
- CON:salivary-gland-tumours: CON:salivary-gland-stone →
  V45-salivary-gland-stone

Each record: specialties [internal-medicine], subspecialty oncology,
age_group adult, 7 blocks in standard order. 77 blocks total, 77/77
`review=needs-review`, 98 source citations across blocks, no numeric
drug doses (mg/mcg/per-kg scan clean). No ID duplicates a part-b file
on main (the anal-cancer / brain-metastases / liver-metastases
near-names on main are distinct pathway records, cross-linked), and
none of the 11 is in the 145 staged oncology entities.

## Taxonomy and counts

- Oncology live in both taxonomy copies (byte-identical, 29,611
  bytes): internal-medicine subspecialty, ord 15, systems
  ["oncology"], 145 staged entities carried over, no overlap with the
  11 new IDs. missing_subspecialties now only general-surgery (53).
- Conditions 4,688 → 4,699 (+11); total linked 8,272 → 8,283.
  README and KNOWLEDGE.md agree; KNOWLEDGE.md build numbers updated
  (71,843 stored edges, 65,294 sections, 11,970 aliases, 4,644/4,699
  graded, 55 ungraded).
- Tests updated consistently: part-b 566 → 577, record-id cross-link
  targets 199 → 204, oncology live count 156 = 145 + 11.

## Conditions carried

1. Needs-review only; human clinical review required before any
   verified status. QA PASS is not clinical verification.
2. Merge through Yamamoto on this exact head `73b4b5af`; if main
   moves first, rebase + fresh CI + re-QA of the new head.
3. HEME60 (AML) and CNS35 (gliomas) are paediatric-population
   catalogue records linked from adult entries — the only catalogue
   records under those names, flagged in the map for this re-check.
   Accepted at needs-review with precedent (adult records already
   link CNS35); adult AML/glioma records remain a catalogue gap for
   a later pass, not a blocker here.
4. Thin blocks accepted as-is per seq 2159 condition (6), listed in
   the map; no clinical text was invented at integration. They stay
   single-sentence and needs-review for a later enrichment pass.
5. Thymoma stays cross-link only, no cross_tag — as integrated.
6. Cross-link count discrepancy (Aizen re-check, seq 2212): the map
   doc states "cross_links total 1452, resolved 1018 CON + 434
   record, 0 unresolved", while the updated test
   (`test_con_targets_count`, part-b docs) asserts 1,430 total =
   977 to part-b + 19 to old catalogue + 434 record-id. The 434
   record-id count agrees; the 22-instance CON difference has no
   stated counting basis in the branch. Before merge, Yamamoto to
   correct the map number or state its basis (e.g. a wider build
   scope than part-b docs). If that lands as a docs-only commit on
   the branch, the new head needs a fresh CI run and a re-check of
   the exact head; the 11 records are unaffected either way. This
   does not block the records, taxonomy, or counts above.
