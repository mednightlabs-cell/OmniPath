# OmniPath data refresh — December 2026

The clinical database build was corrected to remove synthetic catalog extensions. The former extensions created names such as “Inflammatory Cardiovascular Variant 0001 Syndrome,” fabricated drug stems, generic “requires review” fields, and a 707-record bacteria-only organism block. Those files remain in `data-src/` for provenance, but the production build now ignores them and the generator scripts refuse to recreate them.

## Shipped data

The rebuilt asset contains 918 conditions, 934 drugs, 293 organisms, and 492 drug classes. Organisms are distributed as 99 bacteria, 80 fungi, 60 viruses, and 54 parasites. All organisms come from the detailed mixed-taxonomy `data-src/organisms.json` source rather than the former bacteria-only extension.

The condition and drug totals are intentionally lower than the previous 5,000 and 3,000 counts. The removed records were not clinically usable records: they had synthetic names or placeholder clinical fields. The remaining conditions and medicines are the supplied detailed source records, including their existing pharmacology, dosing, diagnosis, management, and cross-links.

## Timing and care-path changes

The timing importer now ignores stale profile rows for retired synthetic IDs and backfills real conditions that lack a profile with explicit clinical bands: hyperacute conditions use minutes-to-1-hour action, acute conditions use hours-to-24-hour assessment, subacute conditions use days-to-7-day review, and chronic or congenital conditions use months-to-years or birth-onset categories as appropriate to the name. These automatically generated bands are marked in the build warnings as provisional and require condition-specific editorial confirmation.

Care-path labels no longer use ambiguous “Hour 0–1” or “Day 0–1” text. Recognition is “at presentation to within 1 hour,” emergency diagnosis and treatment are within 1 hour, non-emergency diagnosis and treatment are within 24 hours, complication timing is expressed as hours to 7 days unless a later interval is stated, and follow-up is 7–30 days unless deterioration requires earlier review.

## Validation

The release build passed with zero foreign-key violations, zero dangling edges, zero missing inverse edges, zero missing path provenance, zero bad path references, zero orphan path parents, zero section-pack mismatches, and zero conditions without a timing profile. The application query suite passed all 21 portable checks.

One existing pharmacology warning remains: 229 stray statement groups in the supplied `Combined pharma.sql` require clinical/editorial reconciliation. They were not expanded or fabricated during this refresh.

## Source policy

The intended editorial hierarchy is Current Medical Diagnosis & Treatment 2026 for system coverage, NICE/BNF for prescribing and monitoring, CDC for infectious disease and pathogen coverage, and relevant specialty guidelines for condition-specific timing and treatment escalation. CMDT 2026 explicitly separates viral, bacterial/chlamydial, spirochetal, protozoal/helminthic, and mycotic infections, in addition to cardiovascular, renal, neurologic, endocrine, gastrointestinal, hematologic, reproductive, orthopedic, psychiatric, and other system sections. NICE antimicrobial stewardship emphasizes evidence-based syndrome-specific guidance and responsible antimicrobial use. CDC’s fungal and parasitic indexes provide organism/disease coverage.

References:

- [1] https://accessmedicine.mhmedical.com/book.aspx?bookid=3594 "Current Medical Diagnosis & Treatment 2026"
- [2] https://www.nice.org.uk/guidance/conditions-and-diseases/infections/antimicrobial-stewardship "NICE antimicrobial stewardship"
- [3] https://bnf.nice.org.uk/ "British National Formulary"
- [4] https://www.cdc.gov/fungal/index.html "CDC Fungal Diseases"
- [5] https://www.cdc.gov/parasites/listing/index.html "CDC A-Z Index of Parasitic Diseases"
