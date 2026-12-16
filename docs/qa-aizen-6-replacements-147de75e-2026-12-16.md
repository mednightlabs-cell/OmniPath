# QA — 6 replacement entries — aizen/v60-drafts 147de75e — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1351).
Parent 37d94aa5 verified; branch head = 147de75e; main at 4c966992.
Part-b on branch = 383, as claimed. 6 files added, nothing else touched.

## Verdict: PASS WITH CONDITIONS

All 6 entries verified directly from the commit:
- palliative-care-in-advanced-kidney-disease-pathway
- palliative-care-in-advanced-liver-disease-pathway
- safeguarding-older-adults-and-elder-abuse-recognition-pathway
- sensory-impairment-assessment-and-support-in-older-people-pathway
- hearing-and-vision-impairment-developmental-impact-and-referral-pathway
- sleep-problems-and-delayed-sleep-phase-in-adolescents-pathway

Checks, all pass:
- Valid JSON; id matches filename; correct subspecialty/age_group per slug check.
- 7 core blocks each (definition, aetiology, clinical-features,
  investigations, treatment, red-flags, follow-up), all scope core,
  all review: needs-review, updated 2026-12-16.
- All sources dated (NICE NG142/NG203/NG50/NG189/NG77/NG97/NG98,
  EASL 2018, Care Act guidance upd 2024, WHO hearing 2021 / vision 2019,
  AASM ICSD-3 2014, Auger et al. 2015). No undated sources.
- No dose quantities anywhere; no numeric values in bodies.
- All 29 cross_links resolve to existing part-b entries on the branch.
- Clinical spot-check: content is pathway-framed, red flags appropriate
  (sudden sensory loss, white red reflex, variceal bleed, safeguarding
  escalation, self-harm), no unsafe claims, no duplication of existing
  entries (distinct from COPD/dementia/heart-failure palliative pathways,
  CGA, neurodevelopmental sleep entry).

## Conditions (wiring/merge, Yamamoto)
1. At integration add the catalogue cross-links from the slug check
   (renal39/V56-kidney-failure/renal43, gastro46/EXP1-acute-on-chronic-
   liver-failure, V45 hearing/vision PAEDS IDs, V47-insomnia-disorder-PAEDS)
   as catalogue IDs, not CON: placeholders.
2. Preserve needs-review on all blocks through merge.
3. Merge sequentially after the fetal/family set; total stays 489 only
   with the 6 folds applied as Ahmed confirmed.
