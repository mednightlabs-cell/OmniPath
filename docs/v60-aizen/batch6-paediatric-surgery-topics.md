# Batch 6 — Paediatric Surgery: proposed topic list (balanced)

Date: 2026-12-16. Balanced target: **11 new entries**
(worklist branch `paed-surgery`, existing usable 29 = 27 re-tag +
2 needs-block; taxonomy subspecialty `paediatric-surgery`,
parent specialty `surgery`, status `to-build` per
`files/subspecialty-id-mapping.md`; age_group `paediatric`).
Note the worklist counts these 11 under Paediatrics in its
per-specialty total and under Surgery in its branch table — do
not double-count.

Reconciled against the Phase 0b worklist
(`hidden_files/omnipath-specialty-explore-phase0b-worklists.md`,
Paediatric Surgery section) and `files/worklist-delta.md`. The
worklist names existing topics only, so the new-topic names
below are proposed here and every one was checked against the
branch re-tag and needs-block lists and against all worklist IDs
for near-name entities.

**Not drafted, existing entities:** the 27 re-tags (including
`CON:anorectal-malformations`, `CON:biliary-atresia`,
`CON:choledochal-cyst`, `CON:congenital-diaphragmatic-hernia`,
`CON:gastroschisis`, `CON:hirschsprung-disease`,
`CON:hypospadias`, `CON:inguinal-hernia`, `CON:intussusception`,
`CON:omphalocele`, `CON:pyloric-stenosis`,
`CON:umbilical-hernia`), the appendicitis pair
`CON:appendicitis` (paediatric) and `CON:acute-appendicitis`
(adult) which is a cross-link decision and gets no new entry,
and the 2 must-write needs-block entities `CON:clubfoot` and
`CON:hirschsprung-associated-enterocolitis` — those two get
scoped blocks on the existing entities, not new entries.

Marking: **likely-new** = pathway topic with no matching or
near-name worklist ID; **duplicate-check** = adjacent existing
entity exists elsewhere in the worklist, so pathway framing and
cross-linking are essential and Soi Fon QA must confirm it is not
a same-entity duplicate. No doses anywhere.

## Proposed 11

1. Acute scrotum in children assessment pathway —
   **likely-new** (no testicular torsion or acute scrotum ID in
   the worklist) — EAU Guidelines on Paediatric Urology, acute
   scrotum chapter. **Drafted**
   `CON:acute-scrotum-in-children-assessment-pathway`.
2. Undescended testis referral and orchidopexy pathway —
   **likely-new** (no cryptorchidism or undescended testis ID
   in the worklist) — NICE CKS Undescended testes (reviewed
   December 2024); BAPS commissioning guide on paediatric
   orchidopexy; EAU paediatric urology. **Drafted**
   `CON:undescended-testis-referral-and-orchidopexy-pathway`.
3. Short bowel syndrome and intestinal failure in children
   pathway — **likely-new** (no short bowel or intestinal
   failure ID in the worklist) — ESPGHAN short bowel syndrome
   associated intestinal failure guide; ESPGHAN/ESPEN/ESPR/CSPEN
   paediatric parenteral nutrition guidelines (2018). **Drafted**
   `CON:short-bowel-syndrome-and-intestinal-failure-in-children-pathway`.
4. Congenital lung malformation assessment and surgical pathway
   — **likely-new** (no congenital pulmonary airway
   malformation or sequestration ID in the worklist; check
   respiratory catalogue at QA) — BAPS and paediatric
   respiratory guidance; verify current source before drafting.
5. Ovarian torsion in children and adolescents pathway —
   **duplicate-check** (ovarian entities exist under
   gynaecology; paediatric presentation, ovarian conservation
   and detorsion framing only) — paediatric surgery and
   adolescent gynaecology guidance.
6. Hydrocele in children assessment pathway —
   **duplicate-check** (no hydrocele ID in the worklist, but
   adult urology content may exist; communicating versus
   non-communicating and timing of surgery framing) — EAU
   paediatric urology.
7. Thyroglossal duct cyst assessment and excision pathway —
   **duplicate-check** (adjacent to re-tag
   `CON:branchial-cleft-cyst`; ENT overlap to confirm) —
   paediatric ENT and BAPS guidance.
8. Gastrostomy decision and care pathway in children —
   **likely-new** (no gastrostomy ID in the worklist) — NICE
   guidance on nutrition support and cerebral palsy where
   relevant; verify current source before drafting.
9. Necrotising enterocolitis surgical pathway —
   **duplicate-check** (no necrotising enterocolitis ID in the
   worklist, but a neonatology entity is plausible; surgical
   indications, drain versus laparotomy and stricture framing
   only) — BAPS and neonatal guidance.
10. Anorectal malformation and Hirschsprung disease bowel
    management and follow-up pathway — **duplicate-check**
    (scoped follow-up on re-tags `CON:anorectal-malformations`
    and `CON:hirschsprung-disease`; must not duplicate the
    `CON:hirschsprung-associated-enterocolitis` must-write
    block) — BAPS colorectal guidance.
11. Paediatric solid organ injury non-operative management
    pathway — **duplicate-check** (`CON:abdominal-trauma` and
    `CON:splenic-rupture` exist elsewhere in the worklist;
    grade based observation, transfusion and return to activity
    framing only) — paediatric trauma guidance.

Count: **11 balanced**. Drafted so far: **3 of 11** (nos. 1–3,
the likely-new topics with the strongest current sources).
Remaining: **8** (2 likely-new, 6 duplicate-check).

## Drafted entries

`CON:acute-scrotum-in-children-assessment-pathway`,
`CON:undescended-testis-referral-and-orchidopexy-pathway`,
`CON:short-bowel-syndrome-and-intestinal-failure-in-children-pathway`
— in `files/part-b/`, specialties `["surgery"]`, subspecialty
`paediatric-surgery`, age_group `paediatric`, cross_links to
existing worklist entities and to each other where relevant,
7 core blocks each (definition, aetiology, clinical-features,
investigations, treatment, red-flags, follow-up), every block
sourced + needs-review + updated 2026-12-16, no dose quantities.

Sources verified by web search 2026-12-16: EAU Guidelines on
Paediatric Urology acute scrotum chapter (torsion as emergency,
Doppler must not delay intervention, appendix testis torsion
managed conservatively); NICE CKS Undescended testes reviewed
December 2024 (referral at four to five months, seen by six
months, urgent senior review for bilateral impalpable testes);
BAPS commissioning guide on paediatric orchidopexy (surgery
between six and eighteen months); ESPGHAN medical management of
short bowel syndrome associated intestinal failure (multidisciplinary
care, home parenteral nutrition, lengthening surgery for dilated
segments); ESPGHAN/ESPEN/ESPR/CSPEN paediatric parenteral
nutrition guidelines (2018). Nothing pushed; coordinator pushes
after approval in Goti 13.

## Tranche update 2026-12-16 (5/11 → 7/11)

Drafted nos. 5–6:
`CON:ovarian-torsion-in-children-and-adolescents-pathway`
(cross-links `CON:appendicitis`, `CON:acute-abdomen`) and
`CON:hydrocele-in-children-assessment-pathway`
(cross-links `CON:inguinal-hernia`,
`CON:acute-scrotum-in-children-assessment-pathway`,
`CON:undescended-testis-referral-and-orchidopexy-pathway`)
— in `files/part-b/`, specialties `["surgery"]`, subspecialty
`paediatric-surgery`, age_group `paediatric`, 7 core blocks
each, every block sourced + needs-review + updated 2026-12-16,
no dose quantities.

Sources verified by web search 2026-12-16: ACOG Committee
Opinion No. 783 Adnexal torsion in adolescents (2019,
reaffirmed 2021, endorsed by NASPAG — no clinical or imaging
criterion confirms torsion, Doppler flow alone must not guide
decisions, timely laparoscopy with detorsion and ovarian
preservation regardless of appearance); EAU Guidelines on
Paediatric Urology (2025 update), Hydrocele chapter (observe
most infants for twelve months before considering surgery,
early surgery if concomitant inguinal hernia or testicular
pathology suspected, inguinal ligation of patent processus
vaginalis, no sclerosing agents). Nothing pushed; coordinator
pushes after approval in Goti 13.
