# QA — Yamamoto v60 paediatric-emergency branch (`yamamoto/v60-branch-paediatric-emergency` @ d59c9cb9)

Date: 2026-12-20. Reviewer: Soi Fon (Critic/QA).
Scope: branch flip live + 11 new part-b entries, base main 0dbfde03
(the paediatric split, merged after the 9051ba81 PASS WITH CONDITIONS;
main CI #427 success on 0dbfde03). Stop order lifted by Ahmed
2026-12-20; standing review-and-push delegation applies.

## Verdict: PASS WITH CONDITIONS — merge cleared for Yamamoto

- CI verified on exact head d59c9cb9: Android CI #428 (run
  50670631163) completed, conclusion **success**; `verify` check-run
  success. Branch 1 ahead / 0 behind main.
- Taxonomy flip correct: `paediatric-emergency` live under Paediatrics
  (ord 6, own system id, 15 Appendix B frozen exception entities
  carried on the live entry), removed from `missing_subspecialties`
  (8 → 7 to-build remain). Branch size 176 = 165 existing + 11 new.
- Accounting exact in regenerated build reports: conditions
  4,611 → **4,622** (+11, all paediatric; adult-only 2,939 unchanged,
  paediatric-only 1,672 → 1,683, shared 0); part-b 489 → **500 files,
  499 wired** (POI still the single id collision, excluded unchanged);
  v60 blocks 3,530 → 3,607 (+77); specialty coverage 4,622/4,622,
  con_without_specialty 0, validation problems [], dangling edges /
  inline links 0.
- All 11 entries read in full: acute-cannabis-toxicity,
  acute-nicotine-poisoning, arterial-ischaemic-stroke-in-children,
  cerebral-oedema, clonidine-poisoning, foreign-body-ingestion,
  haematuria (primary paediatric-nephrology, paediatric-emergency
  cross-tag), hair-tourniquet-syndrome, magnet-ingestion,
  orbital-blowout-fracture, severe-dengue. Each: 7 core blocks
  (definition → follow-up), **all 77 blocks `review: needs-review`**,
  every block sourced (APLS 7e / NPIS TOXBASE, RCPCH + AHA stroke,
  BSPED DKA, NASPGHAN/ESPGHAN, WHO Dengue 2009 + ETAT, Nelson).
- No invented drug doses: dose scan finds no mg/mcg drug doses;
  treatments name agents with "no dose stated here" / TOXBASE or
  formulary verification. The only numeric rates are the WHO dengue
  fluid rates, verified against WHO Dengue guidelines (2009):
  compensated shock crystalloid 5–10 mL/kg/hour over 1 hour,
  hypotensive shock 20 mL/kg over 15 minutes, urine output target
  ≥0.5 mL/kg/hour — all correct, with aspirin/NSAID avoidance stated.
  The test-suite dose-allowlist addition (`urine output`,
  `crystalloid`) is justified on that basis.
- Clinical spot-checks sound: button-battery/sharp/secretion
  endoscopy ≤2 h and oesophageal coin ≤24 h, honey avoided <12 months;
  clonidine/cannabis/nicotine supportive ABCDE + TOXBASE, no emetics;
  cerebral oedema hyperosmolar therapy + fluid reduction in DKA,
  treatment before imaging on red flags; white-eye trapdoor /
  oculocardiac reflex urgent release; hair-tourniquet depilatory
  contraindicated on broken skin.
- Duplicate check (catalogue inventory + main tree): no id collisions,
  no same-disease duplicates. Nearest neighbours are distinct entities
  (cannabis use disorder / induced psychosis, nicotine dependence,
  dengue fever, foreign-body airway/aspiration, HACE) — see condition 1.
- Stroke draft flag answered: **keep as a new paediatric entry, do not
  fold** into adult-labelled neuro15 (Focal Cerebral Ischemia) —
  paediatric aetiologies (arteriopathy, dissection, sickle cell,
  cardiac) and RCPCH/AHA management differ; cross-link instead.

## Conditions (not merge-blocking)

1. `cross_links` is empty on all 11 entries. Add cross-refs:
   severe-dengue ↔ dengue fever; arterial-ischaemic-stroke-in-children
   ↔ neuro15; acute-cannabis-toxicity ↔ cannabis use disorder;
   acute-nicotine-poisoning ↔ nicotine dependence;
   foreign-body-ingestion ↔ foreign-body aspiration/airway obstruction
   and magnet-ingestion; cerebral-oedema ↔ DKA / high-altitude cerebral
   oedema.
2. Haematuria's primary branch (paediatric-nephrology) is still
   to-build; its nephrology facet must join (not double-count) when
   that branch flips — the added test guards this, keep it.
3. Standing: POI id-collision decision still open (499/500 wired);
   human needs-review clearance before release — all 77 new blocks
   stay needs-review until cleared.
