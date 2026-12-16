# QA main c2e110a7 — 6 replacement alternatives merge — 2026-12-16

Verdict: PASS

One commit since 429a8d62 (part-b 365): c2e110a7 merges the 6 replacement
entries QA'd at aizen 147de75e (PASS WITH CONDITIONS). Part-b on main: 371,
no duplicate IDs.

Verified:
- All 6 entries byte-identical in content to the QA'd 147de75e versions
  except cross_links: the 9 catalogue IDs from the slug check were added
  directly as catalogue IDs (renal39, V56-kidney-failure, renal43,
  gastro46, EXP1-acute-on-chronic-liver-failure,
  V45-conductive-hearing-loss-PAEDS, V45-sensorineural-hearing-loss-PAEDS,
  V45-refractive-error-PAEDS, V47-insomnia-disorder-PAEDS), closing QA
  condition 1. Map recorded in
  docs/v60-aizen/replacements6-catalogue-crosslink-map.md.
- 42 blocks (7 per entry): all `review: needs-review`, all sources dated,
  no doses, no `{{...}}` templates.
- All CON: cross_links resolve to existing part-b entries on main.
- Subspecialties live in taxonomy (palliative-medicine, geriatrics,
  developmental-medicine, adolescent-medicine); taxonomy copies in
  data-src/ and app assets updated together.
- CI `verify` on c2e110a7: completed, success.
- Aizen head 1dbc6fe8 and Yamamoto head 01298e9b unchanged, already QA'd.

Conditions carried to integration: total stays 489 only with the 6 folds
applied; needs-review must survive until clinical sign-off.
