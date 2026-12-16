# 34 must-write scoped blocks

All 34 Phase 0b must-write specialty-scoped blocks drafted 2026-12-16,
one per existing entity (entity IDs and source files verified against main
catalogue `data-src/json/*.json`, primary non-PAEDS entities). Anaesthesia 17
(sepsis family cites NICE NG253/NG254/NG255, never NG51), general surgery 6,
upper GI/HPB 4, vascular 3, cardiothoracic 2, paediatric surgery 2.
Every block sourced, `needs-review`, no doses. No entity created/deleted/merged.

Flags for Yamamoto at wiring: Cardio38 thromboangiitis obliterans = same
disease as EXP2-buerger-disease (cross-link, do not duplicate); Cardio42
thrombophlebitis & DVT vs EXP2-deep-vein-thrombosis (cross-link decision);
gastro61 acute pancreatitis duplicate of GIT29 (canonical entity decision);
labial adhesions scoped general-surgery per worklist, paediatric-angled body;
clubfoot BAPRAS attribution to verify (paediatric orthopaedics expected).

QA conditions fixed 2026-12-16 (Soi Fon e1763e74): all 25 undated non-NICE
sources pinned to year/edition (26 files changed; zero undated non-NICE
sources remain). Notable corrections: ATLS 11th ed 2025; DAS 2025 guidelines
(Br J Anaesth 2026); Surviving Sepsis Campaign 2026 adult, children 2026 for
neonatal sepsis (preterm <37 weeks out of scope); RCUK 2025 BLS + First Aid
choking; ESC peripheral/aortic 2024; IAP pancreatitis revised 2025; ERNICA
2025 update + 2020; APSA HAEC guideline 2017 (no generic APSA Hirschsprung
guideline); LAST QRH 3-10 v2 June 2023 (2010 laminate withdrawn); Green Book
ch7 Jan 2020 cross-pinned ch25 Nov 2026; WSES 2020 + Tokyo 2018.
Clubfoot: BAPRAS attribution verified WRONG (no BAPRAS clubfoot guidance),
no standalone BOA clubfoot guideline; replaced with BSCOS consensus
(Gelfer et al., Bone Joint J 2022) + Ponseti International CPG v1.0 2015 /
Ponseti Management 3rd ed 2009. Clinical ownership paediatric orthopaedics.
Labial adhesions scope confirmed: Paediatric & Adolescent Gynaecology
primary, Paediatric Surgery secondary; general-surgery is worklist bucket
only. No BAPS guideline; BritSPAG Labial Fusion leaflet Jan 2025 (patient
leaflet; primary URL to capture before release).
