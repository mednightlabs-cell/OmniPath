# OmniPath v60 — Parallel tranche F: Neonatology + Critical Emergency (TOPIC LIST ONLY)

Date: 2026-12-15. Planner: Aizen. Status: **topic list only — no entries
drafted, no JSON, nothing pushed.** Paediatric/neonatal content is held
until the Phase 0b worklist is available and a BNFC verification route is
confirmed (see Blockers).

## Basis and assumptions

- Updated plan (Yamamoto, 2026-12-15): Neonatology and critical emergency
  are built **in parallel from the start** (Aizen's exception), not held
  until Paediatrics' turn in Batch 4. Emergency is a **cross-cutting
  facet** with one primary home + tags, never duplicated copies.
- 103 existing topics already carry a Neonate facet in the old data, and
  paediatric emergency already has 165 existing topics filling that
  branch. **Re-tagging first** is therefore the default assumption: most
  "core" neonatal/emergency diseases probably already exist as entities
  and need a branch view / scoped block, not a new entry.
- One entity per disease; separate entry only when Definition +
  Aetiology + Diagnosis all differ. Adult vs paediatric (and neonatal)
  management must be clearly separated inside blocks where it differs.
- Every block: own sources, `needs-review`, no invented doses, ever.
- Markings below are **provisional planner judgements**, to be reconciled
  row-by-row against the Phase 0b worklist (1,022 rows, not yet pushed)
  before any drafting:
  - **likely-new** — probably no existing entity; candidate new entry.
  - **re-tag-existing** — probably already in the 3,001; needs branch
    tagging and possibly a scoped specialty block, not a new entry.
  - **duplicate-check** — high chance an entity exists under another
    specialty/age facet, or the topic straddles two branches; must be
    checked against the catalogue/worklist before deciding new vs
    re-tag vs cross-link. These are the highest-risk rows.

## Guideline landscape (checked 2026-12-15, verify again before drafting)

- **NICE NG194 Postnatal care** — routine care of the baby, newborn
  examination within 72 hours and at 6–8 weeks, vitamin K, screening,
  feeding support, infant red flags. Anchor for routine newborn topics.
- **NICE NG195 Neonatal infection** (antibiotics for prevention and
  treatment) — early- vs late-onset neonatal infection; this, not the
  general sepsis guideline, is the primary source for neonatal sepsis
  topics. Note: search results indicate NG195 was amended in 2026
  (oral switch / amoxicillin licensing note, BNFC dosage under review) —
  re-check current text at drafting time.
- **Sepsis guideline numbering confirmed (2026-12-15):** NICE NG51 was
  replaced 19 November 2025 by NG253 (16+, not pregnant), NG254
  (under 16s) and NG255 (pregnant/recently pregnant). **Cite
  NG253/254/255 in new drafts, never NG51** — existing entries citing
  NG51 still need a sweep decision from Ahmed/Yamamoto.
- **Resuscitation Council UK newborn life support** — current guideline
  generation (2025, taught from 2026 per search results) supersedes the
  2021 algorithm many secondary sources still show. Any resuscitation
  topic must be drafted from the current RCUK text directly, never from
  memory or a summary site.
- **BNFC (BNF for Children, bnfc.nice.org.uk)** — the dosing authority
  for all neonatal/paediatric drug content. Neonatal doses are
  gestation-, postnatal-age- and weight-banded; a dose copied from an
  adult BNF entry or a paediatric entry is wrong by default. Access
  route for Aizen/Soi Fon verification is not yet confirmed (Blocker 2).

---

## A. Neonatology — proposed topics (26)

Branch home: Paediatrics → Neonatology. Age facet: **neonate (0–28 days)**
unless stated; several topics extend into infancy (ex-preterm follow-up)
and should carry neonate + paediatric facets rather than being split.

| # | Topic | Marking | Rationale | Age facet | BNFC / sourcing note |
|---|---|---|---|---|---|
| N1 | Routine newborn care and newborn examination (NIPE) | likely-new | Service/process topic, unlikely to exist as a disease entity; anchors the branch landing page; NG194-based | Neonate; 6–8 week check extends to infant (paediatric facet too) | No drug doses; NG194 + NIPE programme standards; vitamin K cross-ref N4 |
| N2 | Newborn screening (blood spot, hearing, physical examination screening) | likely-new | Programme topic, not a disease; parents/clinicians look it up as one page | Neonate → infant | No doses; NHS screening programme + NG194; condition list must be checked current (panel changes) |
| N3 | Thermoregulation and hypothermia in the newborn | likely-new | Core neonatal physiology/process; may exist only inside resuscitation/preterm entries | Neonate (preterm emphasis) | No doses; RCUK NLS thermal care + NG194; thresholds from source, not memory |
| N4 | Vitamin K prophylaxis and vitamin K deficiency bleeding | duplicate-check | May exist under haematology/paediatrics; prophylaxis (process) vs VKDB (disease) may be one entity or two | Neonate → infant (late VKDB to ~6 months) | BNFC for phytomenadione regimens by route/weight; NG194 for offer/consent |
| N5 | Care of the preterm infant (overview: gestation bands, viability, unit care) | re-tag-existing | Almost certainly among the 103 Neonate-facet topics; needs branch view, not a copy | Neonate; ex-preterm follow-up paediatric | BNFC only for named drugs cross-referenced; NICE NG25 preterm labour/birth interface with obstetrics |
| N6 | Respiratory distress syndrome (surfactant deficiency) | re-tag-existing | Classic neonatal entity, very likely already present | Neonate (preterm) | BNFC for surfactant/caffeine etc.; doses gestation/weight-banded — verify each |
| N7 | Transient tachypnoea of the newborn | re-tag-existing | Common, likely present; differential vs RDS/sepsis makes branch placement valuable | Neonate (term/late preterm) | Supportive care, few doses; source thresholds for escalation |
| N8 | Meconium aspiration syndrome | re-tag-existing | Likely present; intrapartum interface with obstetrics | Neonate (term/post-term) | BNFC for any drug therapy; RCUK NLS for delivery-room steps — do not duplicate NLS algorithm here |
| N9 | Persistent pulmonary hypertension of the newborn | re-tag-existing | Likely present under cardiology/respiratory; neonatal scoped block may be needed | Neonate | BNFC essential (inhaled nitric oxide, inotropes — specialist-only); flag tertiary content |
| N10 | Apnoea of prematurity | duplicate-check | May exist inside preterm/RDS entries rather than standalone; check before creating | Neonate (preterm) → infant | BNFC for caffeine citrate (loading/maintenance, gestation bands) |
| N11 | Bronchopulmonary dysplasia / chronic lung disease of prematurity | re-tag-existing | Likely present; long-term follow-up crosses into paediatric respiratory | Neonate → paediatric (ex-preterm child) | BNFC for diuretics/steroids if mentioned; oxygen targets from current guideline, not memory |
| N12 | Early-onset neonatal infection / sepsis (<72 h) | duplicate-check | **Highest duplicate risk in this list:** adult/paediatric sepsis entities + NG195 pathway + obstetric GBS prophylaxis all overlap | Neonate only; do not merge with paediatric sepsis block | NG195 primary; BNFC antibiotic doses by gestation/age — **no drafting until BNFC route confirmed** |
| N13 | Late-onset neonatal infection (≥72 h, incl. line infection) | likely-new | Often folded into generic sepsis; distinct organisms/setting (NICU) may justify own entity or scoped block on N12 | Neonate (mainly preterm/inpatient) | NG195 late-onset section + local antimicrobial policy caveat; BNFC doses |
| N14 | Neonatal meningitis | duplicate-check | Paediatric neurology (114 existing) and meningitis entities likely cover older infants; neonatal organisms/regimens differ | Neonate; separate block from infant/child meningitis | NG195 + BNFC (meningitis doses ≠ sepsis doses); NG240 interface |
| N15 | Necrotising enterocolitis | re-tag-existing | Classic entity, likely present; surgical interface (paediatric surgery must-write blocks) | Neonate (preterm) | BNFC antibiotics/fluids; surgical indications as typed fields, sourced |
| N16 | Neonatal jaundice / hyperbilirubinaemia | re-tag-existing | Almost certainly present; NICE CG98 thresholds are gestation/age-specific charts | Neonate (<28 days per CG98) | No drug doses mainly; phototherapy/exchange thresholds must be transcribed from CG98 charts, never approximated |
| N17 | Haemolytic disease of the newborn (Rh/ABO incompatibility) | duplicate-check | Fetal Medicine branch (23/33 new) and haematology may both claim it; one entity, scoped blocks | Neonate; antenatal part is obstetric/fetal facet | BNFC for IVIG etc. if included; anti-D prophylaxis belongs to obstetric block |
| N18 | Neonatal hypoglycaemia | duplicate-check | May exist under diabetes/endocrine; neonatal thresholds and management differ completely from older children | Neonate (at-risk groups: preterm, IDM, growth-restricted) | BNFC for IV glucose regimens; threshold values from current guidance — contested area, source carefully |
| N19 | Hypoxic–ischaemic encephalopathy and therapeutic hypothermia | re-tag-existing | Likely present; cooling criteria are time-critical and centre-specific | Neonate (term) | Eligibility criteria from current national guidance; BNFC for anticonvulsants/sedation cross-refs |
| N20 | Neonatal seizures | duplicate-check | Paediatric neurology slice (114 topics) likely has seizures; neonatal causes/EEG/drugs differ | Neonate; separate block from paediatric epilepsy | BNFC first-line agents/doses by gestation; do not copy paediatric status epilepticus doses |
| N21 | Intraventricular haemorrhage and periventricular leukomalacia | likely-new | Preterm brain injury often only mentioned inside preterm overview; grading/prognosis may warrant own entity | Neonate (preterm) → paediatric neurodevelopmental follow-up | Few doses; imaging/grading from source; prognosis wording needs Soi Fon QA |
| N22 | Retinopathy of prematurity | duplicate-check | Ophthalmology likely owns an entity; screening programme aspect is neonatal | Neonate (preterm) → paediatric ophthalmology | Screening criteria/timing from current programme guidance; treatment (laser/anti-VEGF) specialist content |
| N23 | Patent ductus arteriosus in the preterm infant | duplicate-check | Cardiology congenital-heart entity probably exists; preterm PDA management (incl. conservative) differs from term PDA | Neonate (preterm) vs paediatric cardiology block | BNFC for ibuprofen/paracetamol/indometacin regimens — high verification burden |
| N24 | Neonatal feeding, growth and parenteral nutrition (incl. poor weight gain / faltering growth in the newborn period) | likely-new | Process/nutrition topic unlikely to exist as entity; daily-use branch content | Neonate → infant | BNFC for supplements (vitamins, iron, phosphate); NG194 feeding support; growth-chart use sourced |
| N25 | Infant of a diabetic mother | duplicate-check | Diabetes-in-pregnancy obstetric entity likely exists; neonatal complications block may suffice | Neonate | Cross-ref N18 hypoglycaemia; few own doses; NICE NG3 interface |
| N26 | Neonatal abstinence syndrome (drug withdrawal in the newborn) | likely-new | Unlikely standalone in catalogue; safeguarding + scoring + maternal interface | Neonate → infant | BNFC for morphine/other regimens if included — specialist, verify; scoring tool from source |

**Neonatology counts:** 26 topics — likely-new 7 (N1, N2, N3, N13, N21,
N24, N26), re-tag-existing 9 (N5–N9, N11, N15, N16, N19),
duplicate-check 10 (N4, N10, N12, N14, N17, N18, N20, N22, N23, N25).

Notes:
- Congenital infection (CMV, toxoplasmosis, syphilis, etc.), birth
  trauma, and congenital anomalies are deliberately **not** listed as
  separate new topics here: they are near-certain existing entities
  under infection/genetics/surgery and should enter Neonatology by
  re-tagging from the 103 Neonate-facet set once the worklist shows
  them. If the worklist shows gaps, add them in tranche F2.
- Safe-sleep / sudden unexpected death in infancy is paediatric
  (post-neonatal peak) — belongs to Paediatrics with a neonate
  cross-tag, not as a Neonatology-primary topic. Flag for Ahmed.

## B. Critical emergency — proposed topics (18)

Emergency is a **cross-cutting facet**: each topic keeps one primary
home (named below) and carries the Emergency tag; this list is the
critical/time-critical subset to prioritise in parallel, not a new
specialty branch. Paediatric emergency already has 165 existing topics,
so the default here is re-tag/duplicate-check, with adult vs paediatric
management separated inside blocks.

| # | Topic | Marking | Primary home / rationale | Adult vs paediatric separation | Sourcing note |
|---|---|---|---|---|---|
| E1 | Adult cardiac arrest and advanced life support | re-tag-existing | Anaesthesia & Critical Care / Emergency facet; certainly exists; check against current RCUK ALS | Adult only; paediatric = E2, newborn = E3 — three separate algorithms, never merged | RCUK current ALS text directly; BNF for drugs |
| E2 | Paediatric cardiac arrest and paediatric life support | duplicate-check | Within the 165 paediatric-emergency topics almost surely; confirm entity and currency | Paediatric only (infant/child bands); weight-based everything | RCUK paediatric life support; BNFC doses by weight — verify each |
| E3 | Newborn life support (resuscitation at birth) | duplicate-check | **Highest duplicate risk overall:** Neonatology (N-list), obstetrics and emergency all claim it; recommend primary home Neonatology, Emergency facet tag only | Neonate only; distinct from E1/E2 | RCUK newborn life support current generation; BNFC for adrenaline/glucose |
| E4 | Sepsis recognition and early management — adults (16+) | duplicate-check | Internal Medicine / Emergency; existing sepsis entity likely, but guideline renumbering (NG51 → NG253, confirmed) forces a content check | Adult block; pregnancy = NG255 pathway, separate block | NG253 confirmed; BNF antibiotics |
| E5 | Sepsis recognition and early management — under 16s | duplicate-check | Paediatric emergency 165; neonatal sepsis is N12/N13, not this topic | Paediatric block, age-banded observations; neonate excluded explicitly | NG254 confirmed + BNFC; red-flag tables transcribed, not paraphrased from memory |
| E6 | Anaphylaxis | re-tag-existing | Allergy/immunology or Emergency; certainly exists; age-banded adrenaline doses are the classic error source | Adult and paediatric dose bands in clearly separated block sections | RCUK anaphylaxis guideline; BNF + BNFC dose bands side-by-side checked by Soi Fon |
| E7 | Status epilepticus | duplicate-check | Neurology + paediatric neurology (114) both likely hold entities; one entity, scoped blocks | Adult vs paediatric first/second-line sequences differ — separate blocks mandatory | NICE NG217 interface; BNF/BNFC doses by weight/age |
| E8 | Life-threatening acute asthma | duplicate-check | Respiratory + paediatric respiratory entities likely; severity criteria differ by age | Adult vs paediatric severity tables and drug doses separated | BTS/NICE asthma guidance current version; BNFC for paediatric doses |
| E9 | Diabetic ketoacidosis | duplicate-check | Endocrine + paediatric endocrine; paediatric fluid/cerebral-oedema rules differ fundamentally | Adult and paediatric protocols in separate blocks; never a blended table | JBDS (adult) / BSPED-NICE NG18 (paediatric); BNF/BNFC |
| E10 | Major haemorrhage and hypovolaemic shock (incl. major haemorrhage protocol) | likely-new | Process/protocol topic may not exist as entity; interfaces surgery, obstetrics (PPH), trauma | Adult primary; paediatric transfusion volumes weight-based block; obstetric PPH cross-ref, not copy | NICE NG24 blood transfusion; local-protocol caveat; BNF/BNFC for TXA etc. |
| E11 | Major trauma — primary survey and initial management | likely-new | Framework topic (ABCDE/ATLS-style) unlikely to exist as a disease entity; high browsing value | Adult primary; paediatric trauma differences (weight, physiology, safeguarding) as scoped block | NICE NG39 major trauma; imaging/transfer criteria sourced |
| E12 | Acute head injury and raised intracranial pressure | duplicate-check | Neurosurgery/neurology + paediatric emergency overlap; GCS age variants | Adult vs paediatric GCS and CT criteria separated | NICE NG232 head injury; BNFC for hyperosmolar therapy if included |
| E13 | Acute upper-airway obstruction (croup, epiglottitis, foreign body, angioedema) | duplicate-check | ENT + paediatric emergency; may be several entities already — check whether an umbrella topic helps or duplicates | Predominantly paediatric; adult angioedema/foreign body block separate | BNFC for adrenaline (nebulised)/steroids; do-not-examine warnings sourced |
| E14 | Poisoning and overdose — general approach | likely-new | Toxicology may be thin in catalogue; umbrella approach topic + specific agents cross-linked | Adult and paediatric (weight-based, safeguarding, smaller toxic doses) separated | TOXBASE is the UK authority — access/licensing for drafting must be confirmed (Blocker); BNF/BNFC antidotes |
| E15 | Major burns — initial assessment and resuscitation | duplicate-check | Plastic Surgery branch (21/31 new) will claim burns; emergency facet tag + scoped first-hours block | Adult vs paediatric TBSA charts and fluid formulae separated | BBA/NICE guidance; BNFC analgesia/fluids; safeguarding note for children |
| E16 | Drowning and accidental hypothermia | likely-new | Environmental emergency, unlikely standalone entity; RCUK special-circumstances content | Adult and paediatric rewarming/CPR modifications separated | RCUK special circumstances; few drug doses |
| E17 | Acute stroke — hyperacute pathway (thrombolysis/thrombectomy windows) | duplicate-check | Neurology entity certainly exists; emergency facet + time-window block may be all that is needed | Adult primary; paediatric stroke is a different entity — cross-link only | NICE NG236; time windows/thresholds transcribed from source |
| E18 | Acute coronary syndrome / STEMI — emergency pathway | duplicate-check | Cardiology entity certainly exists; as E17, likely facet + pathway block only | Adult only (paediatric chest pain is a separate paediatric topic) | NICE NG185/CG167 successors — confirm current; BNF antiplatelet/anticoagulant doses |

**Critical emergency counts:** 18 topics — likely-new 4 (E10, E11, E14,
E16), re-tag-existing 2 (E1, E6), duplicate-check 12 (E2–E5, E7–E9,
E12, E13, E15, E17, E18).

Deliberately excluded from this tranche: obstetric emergencies
(eclampsia, PPH, ruptured ectopic — existing obstetrics content,
Emergency facet tag only), acute abdomen/surgical emergencies (Batch 3
surgery + must-write blocks), and mental-health crisis (Psychiatry
primary home). All should receive the Emergency facet in Phase 1
tagging rather than new entries here.

## C. Blockers before any drafting

1. **Phase 0b worklist not pushed.** `omnipath-specialty-explore-
   phase0b-worklists.md` (1,022 rows) was not in the repo at last check
   (2026-12-15 17:06 CAT). Without it, every marking above is provisional:
   the 103 Neonate-facet topics and 165 paediatric-emergency topics
   cannot be matched to N/E rows, and drafting risks creating duplicate
   entities — the exact failure the one-entity rule exists to prevent.
   **Needed:** Yamamoto pushes the worklist (or the Neonatology +
   Emergency slices); Aizen reconciles this list row-by-row and
   re-issues markings as confirmed new / re-tag / block-only.
2. **BNFC verification route unconfirmed.** Neonatal/paediatric doses
   must be checked against BNFC by both drafter and Soi Fon (QA gate).
   BNFC web access (bnfc.nice.org.uk) exists, but whether Aizen/Soi Fon
   can reliably read full monographs (vs summaries) at drafting pace,
   and whether Ahmed wants doses included at all in v60 neonatal
   entries or deferred, is undecided. Tavily/Z.AI are not connected
   here, so verification is direct-source only. **Needed:** Ahmed
   confirms (a) doses in scope, (b) BNFC as the authority, (c) who
   verifies when BNFC and NICE disagree (e.g. the NG195 amoxicillin
   note says BNFC dosage is under review).
3. **Guideline currency decisions.** (a) Sepsis: NG51 → NG253/NG254/NG255
   confirmed 2026-12-15; remaining decision is whether existing
   NG51-citing entries get a correction sweep in v60. (b) RCUK: confirm drafting
   from the current (2025) life-support guidelines for E1–E3/N3/N8.
   (c) TOXBASE access/licensing for E14, or draft E14 from BNF/BNFC
   only with an explicit "check TOXBASE" caveat.
4. **Ahmed decisions already open that touch this tranche:** appendicitis
   merge-vs-cross-link (precedent for adult/paediatric split entities —
   directly affects E5/E7/E9 block design); postpartum mental health
   placement (facet precedent); minimum (289) vs balanced (489) target
   (decides whether likely-new rows beyond the first tranche are in
   v60 at all); approval of tree/order/timeline/roles.
5. **Branch/facet mechanics (Phase 1/1b, Yamamoto):** Neonatology branch
   definition (age cut-off 28 days vs corrected gestation for
   ex-preterm topics N11/N21/N22), Emergency facet implementation, and
   block-registry types for age-scoped management blocks must exist
   before drafts can be structured correctly. Drafting before Phase 1b
   risks rework of every block.

## D. Suggested first drafting tranche (6 topics, once unblocked)

Chosen for: likely-new (low duplicate risk), low drug-dose burden
(minimal BNFC exposure while the verification route beds in), stable
guideline sources, and branch-landing value. All still `needs-review`,
all subject to worklist confirmation that no entity exists.

1. **N1 Routine newborn care and newborn examination (NIPE)** — NG194
   anchored, no doses, defines the Neonatology branch for browsers.
2. **N2 Newborn screening** — programme facts, no doses; pairs with N1
   as the "well baby" pair every user looks up first.
3. **N24 Neonatal feeding, growth and parenteral nutrition** — daily-use
   content, supplement doses only (small, checkable BNFC surface).
4. **N3 Thermoregulation and hypothermia in the newborn** — physiology/
   process, thresholds from RCUK/NG194; prerequisite reading for N5/N6
   later.
5. **E11 Major trauma — primary survey and initial management** —
   framework topic, NICE NG39, few doses; establishes the Emergency
   facet pattern (primary home + tag + paediatric scoped block).
6. **E16 Drowning and accidental hypothermia** — self-contained,
   RCUK special-circumstances sourced, minimal dosing; tests adult vs
   paediatric block separation on low-risk content.

Explicitly **not** in the first tranche, despite importance: N12/N13
neonatal infection and E3/E4/E5 (sepsis/resuscitation) — highest
duplicate risk, heaviest BNFC/guideline-currency burden, and the topics
where an error does most harm. They should be drafted only after the
worklist reconciliation, BNFC route, and NG-numbering/RCUK-version
decisions are settled, with Soi Fon QA on every dose.

## Summary counts

- Neonatology: 26 proposed (7 likely-new, 9 re-tag-existing,
  10 duplicate-check).
- Critical emergency: 18 proposed (4 likely-new, 2 re-tag-existing,
  12 duplicate-check).
- Combined: 44 topics; only 11 are candidate new entries — the rest is
  re-tagging/scoped blocks, consistent with 103 Neonate-facet and 165
  paediatric-emergency topics already existing.
- Highest duplicate risks: E3 newborn life support (three branches
  claim it), N12 early-onset neonatal sepsis (sepsis entities + NG195 +
  obstetric GBS), E4/E5 sepsis (guideline renumbering), N17/N23/N25
  (fetal-medicine/cardiology/diabetes entities), E7/E9 (adult vs
  paediatric entity-split precedent pending Ahmed's appendicitis call).
