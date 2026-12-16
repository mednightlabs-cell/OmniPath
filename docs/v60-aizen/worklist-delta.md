# OmniPath v60 — Phase 0b Worklist Delta (reconciliation)

Date: 2026-12-16. Source: `docs/v60/omnipath-specialty-explore-phase0b-worklists.md`
on main `522cc837` (worklists commit `ee0a1a7a` per handoff; file blob
`4c2abaf6`, 100,334 bytes, 1,511 lines), fetched via the GitHub helper and
saved to `hidden_files/omnipath-specialty-explore-phase0b-worklists.md`
(byte-identical to the copy already there). Reconciled against the 164
local `files/part-b/*.json` entries and the 12 topic-list files in `files/`.
No drafting, no push in this step.

## Headline

- Worklist confirms the balanced arithmetic exactly: **489 new entries**
  (289 minimum), **34 must-write blocks**, 1,022 branch rows
  (988 re-tag + 34 needs-block), 864 unique existing topics.
- **Critical caveat:** the worklist does **not** name the new-entry topics.
  §3 lists only existing topics (re-tag / needs-block); new entries are
  counts only ("Phase 3 drafts them from the branch's missing-topic list").
  So our topic lists remain the source of new-topic names; the worklist
  validates counts and tells us which existing entities must NOT be
  re-drafted. Every drafted topic below was checked against all 843 unique
  re-tag IDs and 34 needs-block IDs in the worklist.
- Drafted: **164** part-b entries, of which **12 are the known overlapping
  drafts** already handled as scoped blocks / pathway folds and retired on
  main. Genuinely-new toward balanced: **152**. Remaining: **337 entries**
  + **34 must-write blocks**. This matches the pre-worklist estimate
  (~337) exactly — the worklist changes no totals, it confirms them.

## Per-branch remaining (balanced)

Branches Aizen has drafted in (worklist branch ID in brackets where it
differs from our taxonomy/entry ID — see ID note below):

| Branch (entry ID) | Existing usable | Balanced new | Drafted | Overlapping (not counting) | Genuinely new | Remaining |
|---|---:|---:|---:|---:|---:|---:|
| obstetrics | 28 | 12 | 2 | 0 | 2 | **10** |
| gynae-oncology | 28 | 12 | 6 | 0 | 6 | **6** |
| reproductive-endocrinology (`repro-endo`) | 10 | 30 | 18 | 4 | 14 | **16** |
| urogynaecology (`urogynae`) | 7 | 33 | 20 | 4 | 16 | **17** |
| fetal-medicine (`fetal`) | 7 | 33 | 20 | 3 | 17 | **16** |
| family-planning | 1 | 39 | 24 | 1 | 23 | **16** |
| plastic-surgery (`plastic`) | 9 | 31 | 12 | 0 | 12 | **19** |
| breast-surgery (`breast`) | 9 | 31 | 12 | 0 | 12 | **19** |
| developmental-medicine (`developmental`) | 6 | 34 | 8 | 0 | 8 | **26** |
| adolescent-medicine (`adolescent`) | 9 | 31 | 8 | 0 | 8 | **23** |
| geriatrics | 15 | 25 | 14 | 0 | 14 | **11** |
| palliative-medicine (`palliative`) | 0 | 40 | 20 | 0 | 20 | **20** |
| **Subtotal drafted branches** | | **351** | **164** | **12** | **152** | **199** |

Branches with balanced new entries but **nothing drafted yet** (138):

| Branch (worklist ID) | Existing usable | Balanced new | Needs-block |
|---|---:|---:|---:|
| Neurosurgery (`neurosurgery`) | 22 | 18 | 0 |
| Vascular Surgery (`vascular`) | 20 | 20 | 3 |
| Anaesthesia & Critical Care (`anaesthesia`) | 19 | 21 | 17 |
| Colorectal Surgery (`colorectal`) | 16 | 24 | 0 |
| Upper GI / HPB (`upper-gi-hpb`) | 30 | 10 | 4 |
| Paediatric Surgery (`paed-surgery`) | 29 | 11 | 2 |
| Neonatology (`neonatology`) | 29 | 11 | 0 |
| Paediatric Oncology (`paed-oncology`) | 17 | 23 | 0 |
| **Subtotal untouched** | | **138** | **26** |

Zero-new branches (re-tag only, no drafting): general-surgery (58 usable,
6 needs-block), cardiothoracic (40, 2 needs-block), paed-nephrology (61),
paed-neurology (114), paed-emergency (165), oncology (157), genetics (54),
child-psychiatry (62).

Check: 199 + 138 = **337 remaining**; 152 + 337 = **489**. ✓
Per specialty balanced: OBS&GYN 159, Surgery 155, Paediatrics 110
(paed-surgery counted under Paediatrics in worklist per-specialty table),
Internal Medicine 65. Note paed-surgery's 11 sits under Surgery in the
branch table but Paediatrics in the specialty total — do not double-count.

## Drafted topics vs worklist: match / extra / duplicate

**Exact-ID duplicates (5)** — drafted ID is itself a worklist re-tag entity,
confirming the earlier duplicate handling:
`CON:menopause` (family-planning's sole existing topic),
`CON:oligohydramnios`, `CON:polyhydramnios` (fetal re-tag),
`CON:stress-urinary-incontinence` (urogynae + geriatrics re-tag),
`CON:urge-urinary-incontinence` (geriatrics re-tag; notably **not** in
urogynae's 7 re-tags).

**Same-entity / pathway overlaps (7 more, total 12)** — drafted angle on an
existing entity, already folded to scoped blocks:
`ovarian-hyperstimulation-syndrome`, `overactive-bladder` (not in any
worklist re-tag list — catalogue entity outside the keyword sweep),
`fetal-growth-restriction-surveillance` (vs re-tag
`CON:fetal-growth-restriction`, obstetrics + fetal),
`pelvic-organ-prolapse-assessment-and-management` (vs urogynae re-tag
`CON:pelvic-organ-prolapse`), `recurrent-miscarriage-assessment` (vs
repro-endo re-tag `CON:recurrent-miscarriage`),
`amenorrhoea-assessment-pathway` (vs repro-endo re-tags primary/secondary
amenorrhoea), `infertility-assessment-pathway` (vs female/male infertility
re-tags).

**All other 152 drafted entries:** no exact or same-entity match in any
worklist re-tag/needs-block list — they count as new-entry candidates
within their branch's balanced quota, subject to Soi Fon QA and the
worklist's own warning that keyword lists are a first pass (a topic absent
from the worklist may still exist in the catalogue under another name;
e.g. overactive bladder above).

**Near-name pathway entries to keep an eye on at QA** (distinct pathway,
but adjacent to a re-tag entity — cross-link, do not merge without decision):
breast-cancer follow-up/survivorship (vs `CON:breast-cancer`),
delirium prevention/screening (vs `CON:delirium`), frailty
identification/assessment (vs `CON:frailty`), falls risk assessment (vs
`CON:falls-in-older-adults`), twin/triplet surveillance (vs
`CON:multiple-pregnancy` / `CON:twin-to-twin-transfusion-syndrome`),
menopause satellite topics (cardiovascular, cognition/mood, GSM, HRT,
testosterone, after gynae cancer — all vs the single `CON:menopause`).

**Topic lists:** 11 branch topic lists + neonatology/emergency list exist.
Balanced-sized lists already cover plastic (31), breast (31),
developmental (34), adolescent (31), geriatrics (25), gynae-oncology (12).
Minimum-sized lists now need balanced extension before drafting the
remainder: family-planning (29 listed vs 39 balanced), fetal (23 vs 33),
urogynaecology (34 listed incl. duplicates vs 33), reproductive (32 vs 30,
incl. duplicate-flagged), palliative (30 vs 40). No topic lists yet for
the 8 untouched branches (138 entries) — neurosurgery, vascular,
anaesthesia, colorectal, upper-gi-hpb, paed-surgery, neonatology
(partial list exists), paed-oncology. Obstetrics +10 balanced topics also
not yet listed (only antenatal care + normal labour drafted).

## 34 must-write blocks — targets (all on existing entities)

None drafted yet. By branch (worklist IDs verbatim):

- **Anaesthesia & Critical Care (17):** `CON:acute-respiratory-distress-syndrome`,
  `CON:acute-respiratory-failure`, `CON:airway-obstruction`, `CON:anaphylaxis`,
  `CON:biphasic-anaphylaxis`, `CON:cardiogenic-shock`,
  `CON:foreign-body-airway-obstruction`, `CON:hypercapnic-respiratory-failure`,
  `CON:local-anaesthetic-systemic-toxicity`, `CON:malignant-hyperthermia`,
  `CON:neonatal-sepsis`, `CON:neutropenic-sepsis`, `CON:puerperal-sepsis`,
  `CON:respiratory-distress-syndrome-of-the-newborn`, `CON:sepsis`,
  `CON:sepsis-induced-cardiomyopathy`, `CON:septic-shock`.
  Note sepsis family: cite NG253/254/255 successors, not NG51.
- **General Surgery (6):** `CON:labial-adhesions`,
  `CON:overwhelming-post-splenectomy-infection`, `CON:perinephric-abscess`,
  `CON:peritoneal-dialysis-peritonitis`, `CON:prostatic-abscess`,
  `CON:spontaneous-bacterial-peritonitis`.
- **Upper GI / HPB (4):** `CON:acute-pancreatitis`, `CON:biliary-ascariasis`,
  `CON:duodenal-ulcer`, `CON:gastric-ulcer`.
- **Vascular (3):** `CON:peripheral-arterial-disease`,
  `CON:thromboangiitis-obliterans` (note: `CON:buerger-disease` is a
  separate vascular re-tag — same disease, flag for merge/cross-link),
  `CON:thrombophlebitis-deep-vein-thrombosis` (vs re-tag
  `CON:deep-vein-thrombosis` — same flag).
- **Cardiothoracic (2):** `CON:spontaneous-coronary-artery-dissection`,
  `CON:tension-pneumothorax`.
- **Paediatric Surgery (2):** `CON:clubfoot`,
  `CON:hirschsprung-associated-enterocolitis`.

## Other deltas / decisions surfaced by the worklist

1. **Branch ID mismatch:** worklist uses short IDs (`repro-endo`,
   `urogynae`, `fetal`, `plastic`, `breast`, `developmental`,
   `adolescent`, `palliative`, `paed-*`) that differ from taxonomy/entry
   IDs (`reproductive-endocrinology`, `urogynaecology`, `fetal-medicine`,
   `plastic-surgery`, `breast-surgery`, `developmental-medicine`,
   `adolescent-medicine`, `palliative-medicine`). Entries must keep
   taxonomy IDs; Yamamoto to confirm worklist IDs are audit shorthand,
   not a taxonomy rename.
2. **Appendicitis pair:** worklist §4/§7 flags `CON:acute-appendicitis`
   (adult) + `CON:appendicitis` (paediatric) as one disease, two entries —
   merge vs cross-link still Ahmed's decision; both are general-surgery /
   paed-surgery re-tags, no new entry either way.
3. **Postpartum mental health:** 4 psychiatry entities
   (blues/depression/psychosis/OCD) not counted in obstetrics or
   child-psychiatry — cross-list decision still open (default: Psychiatry
   primary + obstetrics cross-tag).
4. **'X in pregnancy' rule:** 36 such entities stay in home systems, not
   obstetrics — our obstetrics +10 balanced topics must not be drawn from
   that set.
5. **Neonatology:** no Neonate facet exists in v59 (only Adult/Paediatric);
   branch is name-based 29 re-tags + 11 balanced new. Our parallel
   neonatology topic list assumed 103 Neonate facets — that assumption is
   wrong and the list needs rework against the 29 named re-tags.
6. **Upper bounds:** branch sums double-count topics serving two branches;
   489 is an upper bound, real unique new entries may be fewer if a new
   topic serves two branches (e.g. paediatric neurosurgery).
7. Worklist keyword false positives (§5) already removed — e.g. gynae
   oncology 34→28, geriatrics 18→15 — counts above are post-review.

## Recommended next drafting order (awaiting go-ahead)

1. Finish drafted branches' remainders where topic lists are balanced-ready:
   plastic 19, breast 19, developmental 26, adolescent 23, geriatrics 11,
   gynae-oncology 6.
2. Extend minimum-sized topic lists to balanced, then draft:
   family-planning 16, fetal 16, urogynaecology 17, reproductive 16,
   palliative 20, obstetrics 10.
3. New topic lists + drafting for untouched 138: colorectal 24,
   paed-oncology 23, anaesthesia 21, vascular 20, neurosurgery 18,
   neonatology 11, paed-surgery 11, upper-gi-hpb 10.
4. 34 must-write scoped blocks (anaesthesia 17 first — largest, and
   sepsis-guideline currency matters).
