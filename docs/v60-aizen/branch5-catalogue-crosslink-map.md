# Branch 5 oncology catalogue cross-links (Soi Fon QA seq 2159)

QA: Soi Fon final QA PASS WITH CONDITIONS (Gotei 13 seq 2159), Aizen initial
review PASS WITH CONDITIONS (seq 2156), on Yoruichi's package seq 2155
(11 records, 77 blocks, needs-review). Six cross-link targets were
dangling — not a part-b file and not a staged taxonomy entity — so at
integration each was retargeted to the verified catalogue ID with the
matching name (Batch 11/12 precedent); only the cross_links array changed
in those 4 files, records otherwise byte-identical to the QA'd package.
Every ID below was verified 2027-01-02 against main 8789c129 catalogue
(data-src/json/*.json): exactly one record, one population each.
Needs-review preserved on all blocks; no doses.

## Retargets (6)

| entry | CON: slug replaced | catalogue ID added | catalogue name | file |
|---|---|---|---|---|
| CON:acute-promyelocytic-leukaemia | CON:acute-myeloid-leukemia | HEME60 | Acute Myeloid Leukemia (AML) | Heme.json |
| CON:acute-promyelocytic-leukaemia | CON:disseminated-intravascular-coagulation | Heme37 | Disseminated Intravascular Coagulation (DIC) | Heme.json |
| CON:neuroendocrine-tumours | CON:carcinoid-syndrome | Endo46 | Carcinoid Syndrome | Endo.json |
| CON:neuroendocrine-tumours | CON:carcinoid-heart-disease | EXP8-carcinoid-heart-disease | Carcinoid heart disease | Cardio.json |
| CON:oligodendroglioma | CON:gliomas | CNS35 | Gliomas | CNS.json |
| CON:salivary-gland-tumours | CON:salivary-gland-stone | V45-salivary-gland-stone | Salivary gland stone | Dental.json |

Note: HEME60 and CNS35 are paediatric-population records — the only
catalogue records for acute myeloid leukaemia and for gliomas; adult
records with those names do not exist in the catalogue. Adult records
already link to CNS35 (CON:brain-metastases-neurosurgical-assessment-pathway,
CON:drug-resistant-epilepsy-surgery-referral-pathway), so an adult-to-
paediatric record link has precedent. Flagged here for the re-check.

## Resolving as-is (14 CON: targets, unchanged)

- 5 part-b pathway files: CON:anal-cancer-referral-and-chemoradiotherapy-pathway,
  CON:metastatic-spinal-cord-compression-pathway,
  CON:hypercalcaemia-of-malignancy-pathway,
  CON:brain-metastases-neurosurgical-assessment-pathway,
  CON:liver-metastases-resection-and-hepatobiliary-mdt-pathway.
- 9 staged oncology entities (in the taxonomy staged list, existing
  catalogue entities): CON:metastatic-carcinoma (x4),
  CON:malignant-spinal-cord-compression, CON:carcinoid-tumor,
  CON:glioblastoma, CON:anaplastic-large-cell-lymphoma,
  CON:diffuse-large-b-cell-lymphoma.

Build check on the integration tree: cross_links total 1452, resolved
1018 CON + 434 record, 0 unresolved.

## Thymoma

Cross-link only, no new record; no cross_tag applied — the existing
CON:thymoma record already notes "Also oncology".

## Thin blocks — explicitly accepted as-is

Soi Fon condition (6) allowed enriching or explicitly accepting. No
clinical text was invented at integration; the flagged blocks stay
single-sentence and needs-review, visible for a later enrichment pass:
CON:carcinoma-of-unknown-primary clinical-features,
CON:brain-metastases clinical-features and red-flags,
CON:liver-metastases red-flags, CON:salivary-gland-tumours red-flags,
CON:acute-promyelocytic-leukaemia follow-up,
CON:peripheral-t-cell-lymphoma red-flags.

## Taxonomy

Oncology activated in data-src/specialty_taxonomy.json and
app/src/main/assets/specialty_taxonomy.json (both copies): live
internal-medicine subspecialty, ord 15, systems ["oncology"], 145 staged
entities carried over from missing_subspecialties; the missing entry was
removed (only general-surgery remains missing). The asset copy is
byte-identical to the data-src copy: build_v11.py copies data-src to the
asset on every build (tools/build_v11.py:1126), which also resolved the
4-spot pre-existing systems drift in the committed asset copy
(clinical-genetics, paediatric-neurology, cardiothoracic-surgery,
child-psychiatry). Human clinical review is
not part of this update (Ahmed, 2027-01-02).

Status: needs-review. No doses. No PR, no merge from this branch.
