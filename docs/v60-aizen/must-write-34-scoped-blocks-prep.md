# OmniPath v60 — 34 must-write scoped blocks: preparation

Date: 2026-12-16. IDs verified verbatim against Phase 0b worklist
`hidden_files/omnipath-specialty-explore-phase0b-worklists.md`
("Needs one new specialty-scoped block" tables; total 34 = anaesthesia 17,
general surgery 6, upper GI/HPB 4, vascular 3, cardiothoracic 2,
paediatric surgery 2). Format precedent: `files/duplicate-handling/*.scoped-blocks.json`
(entity_id, entity_name, existing_source_file, handling, folding,
adds_beyond_existing, blocks[] with block_id/type/scope=specialty/body/
sources/review=needs-review/updated). One specialty-scoped block per entity,
no doses, no entity created/deleted/merged. Existing source file per entity
must be confirmed from catalogue at drafting (Yamamoto wiring).

## Anaesthesia & Critical Care (17) — scope: anaesthesia/critical-care angle
Sepsis family cite NICE NG253 (16+), NG254 (under 16), NG255 (pregnancy),
all 2025-11-19 successors to NG51 — never NG51.
- CON:sepsis, CON:septic-shock, CON:neutropenic-sepsis, CON:puerperal-sepsis,
  CON:neonatal-sepsis, CON:sepsis-induced-cardiomyopathy — NG253/254/255;
  Surviving Sepsis Campaign; neutropenic: NICE NG151.
- CON:anaphylaxis, CON:biphasic-anaphylaxis — Resuscitation Council UK
  anaphylaxis guideline (2021); NICE CG134.
- CON:airway-obstruction, CON:foreign-body-airway-obstruction — Difficult
  Airway Society; Resuscitation Council UK choking guidance.
- CON:acute-respiratory-failure, CON:hypercapnic-respiratory-failure,
  CON:acute-respiratory-distress-syndrome — BTS emergency oxygen guideline;
  ARDSNet/ESICM ARDS guideline (2023).
- CON:cardiogenic-shock — ESC heart failure guideline (2021, update 2023).
- CON:local-anaesthetic-systemic-toxicity — AAGBI/Association of
  Anaesthetists LAST guideline.
- CON:malignant-hyperthermia — Association of Anaesthetists MH guideline.
- CON:respiratory-distress-syndrome-of-the-newborn — European Consensus
  Guidelines on RDS (2022 update); NICE NG124.

## General Surgery (6)
- CON:spontaneous-bacterial-peritonitis — EASL decompensated cirrhosis
  guideline; BSG ascites guidance.
- CON:peritoneal-dialysis-peritonitis — ISPD peritonitis guideline (2022).
- CON:perinephric-abscess, CON:prostatic-abscess — EAU urological
  infections guideline (2025).
- CON:overwhelming-post-splenectomy-infection — BSH splenectomy guidance;
  Green Book immunisation.
- CON:labial-adhesions — BSPAG/BAPS guidance (paediatric angle).

## Upper GI / HPB (4)
- CON:acute-pancreatitis — NICE NG104; IAP/APA guideline.
- CON:gastric-ulcer, CON:duodenal-ulcer — NICE NG184 (GORD/dyspepsia);
  BSG dyspepsia guidance; surgical angle: perforation/bleeding referral.
- CON:biliary-ascariasis — WSES biliary infection guidance; endoscopic
  extraction angle.

## Vascular (3)
- CON:peripheral-arterial-disease — NICE NG147; ESC peripheral arterial
  guideline.
- CON:thromboangiitis-obliterans — flag: CON:buerger-disease re-tag is same
  disease; cross-link, do not duplicate (Yamamoto decision).
- CON:thrombophlebitis-deep-vein-thrombosis — flag vs CON:deep-vein-thrombosis
  re-tag; NICE NG158; cross-link decision needed.

## Cardiothoracic (2)
- CON:tension-pneumothorax — BTS pleural disease guideline (2023); ATLS.
- CON:spontaneous-coronary-artery-dissection — ESC ACS guideline (2023);
  AHA SCAD scientific statement.

## Paediatric Surgery (2)
- CON:clubfoot — Ponseti pathway; BAPRAS/BOA guidance.
- CON:hirschsprung-associated-enterocolitis — APSA/ERNICA Hirschsprung
  guidance.

## Drafting order / blockers
1. Anaesthesia sepsis family first (guideline currency), then airway/
   anaphylaxis/LAST/MH.
2. Confirm existing_source_file + current block IDs per entity from main
   catalogue before writing (avoid block_id collision).
3. Two vascular same-disease flags need Yamamoto merge/cross-link call
   before their blocks are finalised.
