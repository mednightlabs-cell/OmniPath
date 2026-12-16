# Batch 2 — Reproductive Endocrinology & Infertility: proposed topic list

Date: 2026-12-15. Branch size per Yamamoto's updated plan:
**20 new entries minimum / 30 balanced.**

> **Not final.** Yamamoto's Phase 0b worklists file
> (`omnipath-specialty-explore-phase0b-worklists.md`, 1,022 rows) is not
> yet in the GitHub repo, so exact per-branch topic lists are
> unavailable. This is Aizen's proposed list to start drafting safely.
> **Yamamoto's worklist must confirm every topic before it counts as
> final** — any topic already in the 3,001-condition catalogue must
> become a re-tag or a scoped block on the existing entity, not a new
> entry (one entity per disease).

Marking: **likely-new** = a pathway topic a condition catalogue
plausibly lacks; **possible-duplicate-check-needed** = a condition
topic that may already exist under Female reproductive, Endocrine,
Male reproductive/Urology or another system. **Duplicate risk HIGH**
= a classic named condition that almost certainly already exists;
do not draft as a new entity until the worklist proves otherwise.

Source note (confirmed 2026-12-15): fertility guidance is now
**NICE NG257** *Fertility problems: assessment and treatment*
(published 31 March 2026, replaces CG156). Draft citations updated;
content still to be rechecked against NG257 at QA (NG257 removed
PCOS ovulation-induction recommendations pending a separate PCOS
guideline, so do not cite NG257 for letrozole-vs-clomifene). Ectopic pregnancy and miscarriage is **NICE NG126**,
not NG226. Recurrent miscarriage: RCOG Green-top Guideline No. 17
(2023) and ESHRE Recurrent Pregnancy Loss guideline (2022). PCOS:
International Evidence-based Guideline (2023). Ovarian stimulation /
OHSS prevention: ESHRE ovarian stimulation for IVF/ICSI guideline
(2019, updated 2025). Hyperprolactinaemia: Endocrine Society
guideline (2011).

## Minimum pass (20)

### Pathways — safest to draft first

1. Infertility assessment pathway — **likely-new** — couple-based
   assessment/referral pathway, not a disease. Drafted as
   `CON:infertility-assessment-pathway`.
2. Ovulation induction pathway — **likely-new** — treatment pathway
   by anovulation cause. Drafted as `CON:ovulation-induction-pathway`.
3. Assisted conception overview (IUI/IVF/ICSI) — **likely-new** —
   overview pathway. Drafted as `CON:assisted-conception-overview`.
4. Recurrent miscarriage assessment — **likely-new** as an
   *assessment pathway*; note the condition "recurrent miscarriage"
   itself may already exist — worklist must decide entry vs scoped
   blocks. Drafted as `CON:recurrent-miscarriage-assessment`.
5. Ovarian hyperstimulation syndrome — **possible-duplicate-check-needed**
   — named complication, but a stimulation-safety topic a condition
   catalogue plausibly lacks in this branch. Drafted as
   `CON:ovarian-hyperstimulation-syndrome` (swap, see below).
6. Amenorrhoea assessment pathway — **likely-new** as a presentation
   pathway; causes stay separate entities. Drafted as
   `CON:amenorrhoea-assessment-pathway` (swap, see below).
7. Unexplained infertility — **likely-new** — diagnosis of exclusion
   with its own management timing; may be a block on the assessment
   pathway instead. Drafted tranche C as `CON:unexplained-infertility`.
8. Fertility preservation (cancer treatment, gonadotoxic therapy) —
   **likely-new** — pathway bridging oncology; check overlap with
   Internal Medicine/oncology re-tagging. Drafted tranche C as
   `CON:fertility-preservation`.
9. Donor gametes, donor embryos and surrogacy counselling —
   **likely-new** — counselling/legal pathway; jurisdiction-dependent.
   Drafted tranche C as `CON:donor-gametes-and-surrogacy-counselling`.
10. Intrauterine insemination (IUI) pathway — **likely-new** — may
    instead be a block on assisted conception overview; worklist decides.
    Drafted tranche C as `CON:intrauterine-insemination-pathway`.

### Conditions — duplicate check before drafting

11. Polycystic ovary syndrome — **duplicate risk HIGH** — classic
    endocrine/female-reproductive condition; almost certainly in the
    3,001 catalogue. **Not drafted** (see swap note). If it exists,
    this branch needs only a re-tag plus any missing scoped blocks
    (e.g. fertility management), sourced to the 2023 International
    PCOS Guideline.
12. Hyperprolactinaemia / prolactinoma — **duplicate risk HIGH** —
    classic pituitary/endocrine condition. **Not drafted** (see swap
    note). Likely re-tag + scoped fertility/pregnancy blocks only.
13. Premature ovarian insufficiency — **possible-duplicate-check-needed**
    — also listed in the Family Planning & Menopause topic list
    (item 3); **cross-tranche duplicate risk** — assign to one branch
    only, re-tag the other.
14. Anovulation / ovulatory disorders classification —
    **possible-duplicate-check-needed** — may overlap the ovulation
    induction pathway; could be a block there.
15. Functional hypothalamic amenorrhoea / hypogonadotropic
    hypogonadism — **possible-duplicate-check-needed** — may exist
    under Endocrine; also overlaps amenorrhoea pathway.
16. Male-factor infertility assessment — **possible-duplicate-check-needed**
    — may exist under Male reproductive/Urology; couple-based
    assessment blocks may be all this branch needs.
17. Tubal-factor infertility — **possible-duplicate-check-needed** —
    tubal disease may exist under Female reproductive.
18. Endometriosis-related infertility — **duplicate risk HIGH** for
    endometriosis itself; only a scoped fertility block is likely
    needed, not a new entity.
19. Hirsutism / hyperandrogenism assessment —
    **possible-duplicate-check-needed** — presentation may exist;
    overlaps PCOS entity.
20. IVF/ICSI pathway in detail — **likely-new** but may duplicate
    the assisted conception overview; draft only if the worklist
    separates overview from procedural pathway. Drafted balanced
    tranche C as `CON:ivf-and-icsi-pathway`, scoped as the procedural
    pathway beneath the overview; worklist to confirm separation.

## Balanced pass (+10 to reach 30, if Ahmed chooses balanced)

21. Diminished ovarian reserve / ovarian reserve testing —
    **possible-duplicate-check-needed**; may be a block on the
    assessment pathway.
22. Uterine-factor infertility (fibroids, adhesions, congenital
    anomaly) — **possible-duplicate-check-needed**; component
    conditions likely exist.
23. Cervical-factor infertility — **likely-new**, niche. Drafted
    balanced tranche C as `CON:cervical-factor-infertility`.
24. Recurrent implantation failure — **likely-new**, contested
    definition; needs-review caution. Drafted tranche C as
    `CON:recurrent-implantation-failure` (ESHRE 2023 predicted-chance
    definition).
25. Secondary infertility — **likely-new**; may be a block on the
    assessment pathway. Drafted balanced tranche C as
    `CON:secondary-infertility` (presentation pathway).
26. Preimplantation genetic testing — **likely-new**; check overlap
    with Clinical Genetics re-tagging (Batch 5). Drafted tranche C as
    `CON:preimplantation-genetic-testing`.
27. Elective egg/sperm freezing — **likely-new**; may merge with
    fertility preservation. Drafted balanced tranche C as
    `CON:elective-egg-and-sperm-freezing`, scoped distinct from
    medical fertility preservation (no immediate gonadotoxic threat).
28. Thyroid disease and fertility — **possible-duplicate-check-needed**;
    thyroid conditions likely exist, scoped block probable.
29. Obesity, weight and fertility optimisation —
    **possible-duplicate-check-needed**; overlaps preconception care
    in the Family Planning & Menopause list (item 29).
30. Late-onset congenital adrenal hyperplasia / androgen-excess
    differential — **duplicate risk HIGH**; endocrine entity likely
    exists.

Several balanced items are probably blocks, not entries — worklist
decides.

### Added balanced tranche C (distinct pathway/counselling topics)

Rationale: remaining listed items were duplicate-flagged
(possible-duplicate-check-needed or HIGH), so two clearly distinct
pathway/counselling topics were added rather than drafting flagged
conditions (PCOS, hyperprolactinaemia, amenorrhoea entities and
female/male infertility entities remain not drafted).

31. Psychological support in infertility — **likely-new** care
    pathway (ESHRE psychosocial care guideline, 2015). Drafted as
    `CON:psychological-support-in-infertility`.
32. Fertility treatment funding and eligibility counselling —
    **likely-new** access/counselling pathway; jurisdiction- and
    commissioner-dependent, local policy must be checked. Drafted as
    `CON:fertility-treatment-funding-and-eligibility-counselling`.

## Drafted so far (18 of 30 balanced; all needs-review, worklist check pending)

First six: `CON:infertility-assessment-pathway`,
`CON:ovulation-induction-pathway`, `CON:assisted-conception-overview`,
`CON:recurrent-miscarriage-assessment`,
`CON:ovarian-hyperstimulation-syndrome`,
`CON:amenorrhoea-assessment-pathway`.

Tranche C (2026-12-15, next likely-new six; items 7–10, 24, 26):
`CON:unexplained-infertility`, `CON:fertility-preservation`,
`CON:donor-gametes-and-surrogacy-counselling`,
`CON:intrauterine-insemination-pathway`,
`CON:preimplantation-genetic-testing`,
`CON:recurrent-implantation-failure`. PCOS and hyperprolactinaemia
still not drafted (duplicate risk HIGH). Remaining minimum-pass
candidates are all possible-duplicate-check-needed or HIGH (items
11–19) plus item 20 (IVF/ICSI detail, may duplicate the overview) —
worklist must clear them before further drafting.

Balanced tranche C (2026-12-15, next six; items 20, 23, 25, 27 plus
new items 31–32): `CON:ivf-and-icsi-pathway`,
`CON:cervical-factor-infertility`, `CON:secondary-infertility`,
`CON:elective-egg-and-sperm-freezing`,
`CON:psychological-support-in-infertility`,
`CON:fertility-treatment-funding-and-eligibility-counselling`.
Duplicate-risk flags: IVF/ICSI detail may duplicate the assisted
conception overview (scoped as procedural pathway beneath it);
secondary infertility may be a block on the assessment pathway;
elective freezing may merge with medical fertility preservation
(scoped distinct); cervical-factor is niche likely-new; the two new
counselling pathways are distinct but worklist must confirm they are
entries, not scoped blocks. No duplicate-flagged condition drafted.

## Yamamoto Batch 1 — 2026-12-16 (parallel split, first batch; local only, not pushed)

Ahmed approved splitting the remaining entries between Aizen and
Yamamoto to finish faster. Yamamoto's share includes reproductive
endocrinology (13 of its 16 remaining; 3 left for the next batch).
Every candidate was checked against the catalogue
(`data-src/json/*.json`) before drafting.

**Drafted from this list (4 items):** item 14
`CON:anovulation-and-ovulatory-disorders-classification`, item 17
`CON:tubal-factor-infertility`, item 21
`CON:diminished-ovarian-reserve-and-ovarian-reserve-testing`, item 22
`CON:uterine-factor-infertility`.

**Drafted in addition to this list (9 topics)** — the list's remaining
items proved to be existing catalogue entities (see skipped below),
so these guideline-grounded topics were added instead, all verified
absent from the catalogue: `CON:luteal-phase-deficiency`,
`CON:hyperandrogenism` (syndrome/differential — flagged for QA as
overlapping hirsutism/PCOS, which exist as separate entities),
`CON:sperm-dna-fragmentation`, `CON:antisperm-antibodies`,
`CON:septate-uterus`, `CON:hydrosalpinx`,
`CON:chronic-endometritis`,
`CON:ejaculatory-dysfunction-and-retrograde-ejaculation`,
`CON:y-chromosome-microdeletion`.

**Skipped as duplicates (existing catalogue entities — to become
scoped blocks, not entries):** polycystic ovary syndrome
(`V45-polycystic-ovary-syndrome`), hyperprolactinaemia/prolactinoma
(`EXP1-hyperprolactinaemia`, `Endo1` Prolactinoma), premature ovarian
insufficiency (`V45-premature-ovarian-insufficiency`), functional
hypothalamic amenorrhoea (`EXP3-hypothalamic-amenorrhoea`),
male-factor infertility (`V46-male-infertility`),
endometriosis-related infertility (`EXP2-endometriosis`),
hirsutism (`V45-hirsutism`), thyroid disease and fertility (thyroid
entities exist), obesity and fertility (`ENDO48`/`NUT13` Obesity),
late-onset congenital adrenal hyperplasia (`Endo32` CAH).

All 13 files: 7 blocks each, all needs-review, no numeric doses.
Count now 27 of 30 balanced for this branch (14 on main + 13 here,
local only); 3 remain, of which `CON:endometrial-receptivity-testing`
is a verified-absent named candidate and 2 more are to be sourced.

All 18 in `files/part-b/`, all blocks sourced + needs-review, no doses
stated, subspecialty `reproductive-endocrinology` (canonical taxonomy
ID, verified on main 2026-12-15; label "Reproductive Endocrinology &
Infertility", 20 min / 30 balanced, status to-build).

**Swap note:** the brief suggested PCOS and hyperprolactinaemia as
two of the six. Both are classic named conditions with HIGH
duplicate risk in a 3,001-condition catalogue, so drafting them as
new entities would likely breach one-entity-per-disease. They were
swapped for OHSS (stimulation-safety complication, core to this
branch) and the amenorrhoea assessment pathway (covers the
PCOS/hyperprolactinaemia differential without redefining either
entity). If the worklist shows PCOS/hyperprolactinaemia are genuinely
absent, draft them next, sourced to the 2023 International PCOS
Guideline and the Endocrine Society hyperprolactinemia guideline
respectively. Even the six drafted entries need the worklist
duplicate check before push.
