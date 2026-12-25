# Changelog

## v61 (in progress, app 9.23.0, versionCode 123) - clinical gate and Phase 5 documentation/testing

The v61 clinical validation gate landed on main (Phase 2a + D1 step 1 + R-D1), then was adjusted so development mode is the default: the calculator works with a development-only warning on unverified doses, and only in review mode (-PclinicalReviewMode=true) do only verified_structured doses calculate. Phase 5 corrects the README catalogue counts to the verified current database (4,622 conditions, 2,000 drugs, 405 organisms, 1,179 drug classes, 8,206 linked entities), rewrites KNOWLEDGE.md for schema v11, fixes the schema version in docs/EXTENDING.md, and adds a documentation-number guard test so catalogue counts cannot drift silently again. The Phase 5 remainder addsinstrumentation/UI test coverage for the main flows beyond the launch smoke test, backfills the v53-v60 records below, adds content-addressed incremental caching to the database builders (unchanged inputs skip regeneration; any input change rebuilds from scratch), and separates production signing from the debug signing configuration (release credentials come from the environment or an untracked keystore.properties, never from the committed debug key). No version bump and no release yet.

## v60 follow-ups (app 9.23.0, versionCode 123) - detail spacing, specialty icons, themes, paediatric split and paediatric-emergency branch

Post-release follow-ups on the v60 version: detail pages use continuous text within sections with a small gap between sections and the Summary-row timing below the title, matched to the approved clean demo spacing. Specialty and subspecialty buttons gain exact Iconify vector icons (health icons on the main specialty buttons at 44dp with theme Accent tint), the fast-scroll rail is pinned right, and detail-page section collapse/expand toggles in place without reload. The 9 theme presets are replaced with the approved researched palettes (GitHub, Material 3, Nord, Ayu, Monokai Pro, Flexoki, Kanagawa, Horizon, Shades of Purple), GitHub becoming the default. The paediatric split is loader-only: 1,122 twin pairs split into adult/paediatric twins (4,611 entities) with a hybrid age+system rule, 300 staged frozen ids and a two-group age model in the app. The paediatric-emergency branch flips live (176 entities) with 11 new part-b entries.

## v60 (app 9.23.0, versionCode 123) - specialty Explore: taxonomy, 489 wired entries and mind maps

Specialty-based Explore lands: a specialty/subspecialty taxonomy with tagging tool and block registry, worklists for the new entries, and batch-by-batch authoring (obstetrics and urogynaecology, surgery branches, paediatric branches, fetal/family, palliative, geriatrics and more) until the balanced target is met — 489/489 part-b entries wired, 3,489 conditions, with the 34 must-write scoped blocks and scoped-block handling for overlapping drafts. New entries are needs-review and carry no doses. Integration adds the specialty Explore UI and mind maps; the release UI uses text-only specialty buttons and clean collapsible detail pages with timing below titles.

## v59 (app 9.22.0, versionCode 122) - dosing harnesses all formulations and strengths

Dosing now harnesses every formulation and strength in the catalogue: the condition picker is optional, with conditions narrowed by the chosen drug. Dosing routes for injection-only drugs are corrected. Build reports and the knowledge version are regenerated for the release.

## v58 (app 9.21.0, versionCode 121) - drug formulations and strengths enrichment

Formulations and strengths are enriched across all four pharma source files in batches, with dosing-route corrections, bringing the v57 formulation data to release quality. Build reports and the knowledge version are regenerated.

## v57 (app 9.20.0, versionCode 120) - 2,000-drug catalogue with formulations schema

The drug catalogue expands to 2,000 drugs. A formulations schema with strengths is added to the build, the pharma source is split into chunks (pharma.json to pharma_4.json) so loaders read all chunks, and the dose calculator becomes a compact clinician layout with optional age, typed caps and label strengths.

## v56 (app 9.19.0, versionCode 119) - dosing, mind-map loading and panel caching iteration

An iteration pass: accent dosing selections and a drug-first dose calculator with formulation and weight calculation; a mind-map loading placeholder; the Emergency field merged and the card age tag moved into the header; Tools and Settings panels cached for fast transitions. A Kidney failure general topic with search aliases is added.

## v55 (app 9.18.0, versionCode 118) - iteration fixes: guides, links, sharing and dosing

Sixteen iteration problems fixed: page guides move to Settings with page visuals; scores and calculators link into related topics and back; detail containers and link buttons below the title with no clipped text; card category and title below the compare and bookmark icons; the small search button removed from the Explore header; Browse by and Filters arrows aligned; dynamic explanations for Conditions, Organisms and Drugs; effective pinch zoom with connector lines staying visible; mind maps shareable as interactive HTML, image or outline; dosing colours, frequency recalculation, renal dose and clear-result; and an Emergency quick-reference replacing Bedside, with ABG and fluids moving to Calculators.

## v54 (app 9.17.0, versionCode 117) - 3,000-condition catalogue expansion

The condition catalogue expands in nine steps across every system (infectious diseases and general paediatrics first, then CNS, GIT, haematology, endocrine, respiratory, cardiovascular, MSK, skin, female/male reproductive, renal, rheumatology, emergency, psychiatry, ENT, eye, dental, nutrition and immune), each step landing its manifest, severity/timing profiles, tests and build reports, reaching 3,000 conditions for the final release.

## v53 (app 9.16.0, versionCode 116) - Guided Start Explore and walkthroughs

Explore gains a Guided Start: Suggested-first sort, a first-run demo and per-page walkthroughs so a new user is shown how each page works before browsing the catalogue.

## v52 (app 9.15.0, versionCode 115) - alternating tree layout, tap cycle, auto-fit, clear map and emblem correction

The mind map now shifts orientation through the hierarchy: vertical trunk and numbered blocks, horizontal branches, vertical sub-branches, then horizontal again at the next level, alternating by depth while keeping the AKI guideline blocks, universal Definition, class-first treatment, investigation details and wrong-context safeguards. Tapping any cell follows one cycle: collapsed cells expand their daughter cells automatically into detail, the next tap collapses the daughters while keeping the detail, and another tap collapses the detail itself; a daughter whose detail was opened by its parent expands its own daughters on its next tap. The map fits automatically when returning to it from settings or another page, while manual zoom and pan are preserved during internal rebuilds. A Clear map option clears the selected condition and map state back to the empty select state without deleting clinical or local path data. The toolbar emblem is redrawn from the supplied emblem geometry with sharper four-point compass fins, broken ring and central pin, following theme highlight and background colours instead of resembling a flower.

## v51 (app 9.14.0, versionCode 114) - AKI-style vertical mind tree, filter grid and theme emblem

The mind map is replaced completely with an AKI-style vertical top-down numbered tree: condition root at the top, then Definition, Causes, Pathophysiology, Clinical assessment, Investigations, Management, Complications & escalation, and Recovery & follow-up blocks, with subcategory lanes beneath each block and detail chains beneath each lane; Your path remains separate at the end. The structure adapts or omits blocks where the stored guideline pathway genuinely differs, and Definition is universal to all conditions from the stored summary plus classification/staging where present. Investigations carry stored guideline details grouped as gold standard, immediate/serial, laboratory, urine, imaging, targeted tests, criteria and differentials. Management names the drug class first with each drug's one-line dosage regimen beneath it, and non-drug pathways are named by what they entail (Surgical, Procedural, Supportive care, Rehabilitation, Psychological, Monitoring, Referral & escalation and similar), never "Non-medical"; stop/avoid/precipitant mentions remain unranked Cautions/Precipitants. Theme Studio adds cell shapes (Leaf, Rounded, Pill, Sharp, Diamond) and line shapes (Orthogonal, Curved, Straight, Soft) alongside line style, weight and match-step/custom line colour. Main category and subclass filters (condition systems and age, organism groups and subcategories, drug classes and subclasses) now sit in a rectangular container with 3-4 options per row and 3 rows visible, scrolling vertically inside the rectangle. The main-page emblem is redrawn with theme highlight colours on a theme-background ground instead of a solid image, keeping tap-to-cycle-theme and long-press Theme Studio.

## v50 (app 9.13.0, versionCode 113) - guideline-based mind-map structure

The OmniPath mind map now follows canonical decision-ordered blocks (Cause, Presentation, Diagnosis, Treatment, Complications, Follow-up, Your path), omitting empty blocks and ordering treatment as Immediate, First-line, Alternatives, Options, Supportive, Prophylaxis and Cautions where the stored path supports it. The redundant drug field layer is removed: each drug branch carries population, route, dose, frequency, duration and maximum in one concise regimen line instead of separate Population/Route/Dose/Frequency/Duration/Maximum sub-branches. Meaningful sub-branches are added across all blocks from stored full-tree information only (organisms, precipitants, risk factors, mechanism, red flags, gold standard, criteria, differentials, staging, complication cause/management, prognosis, monitoring, prevention and safety-net), with central de-duplication and no auto-filled sentences. Drugs or classes mentioned in stop, avoid, withhold, contraindicated or precipitant contexts are routed unranked to Cause precipitants or Treatment cautions with their evidence sentence and no dose line, so they never render as ranked treatment options. The mirrored shape, curved connectors, trunk control below the trunk cell, side +/− circles, zoom/pan, selectable perspectives, Reference details and local Your path are preserved, and the main-page emblem remains interactive for changing themes.

## v49.1 (app 9.12.1, versionCode 112) - emblem and deeper OmniPath tree layers

The supplied white four-point circular emblem on dark navy is now the launcher icon and the main-page toolbar logo; the animated splash already uses the same emblem geometry. The OmniPath mind tree now renders recursive layers where the underlying path has them: child steps, expected findings, structured dose fields, timing, severity, population and non-hidden attributes can expand beneath their parent branch, each with its own side +/− circle and curved connector. The mirrored shape, trunk control below the trunk cell, zoom/pan behaviour, short structured cards and local Your path recursion are preserved.

## v49 (app 9.12.0, versionCode 111) - readability, ranked treatments and sliding filters

Condition pages now lead with the care path; selectable perspectives are retained and prose sits behind Reference details, with References at the end of detail pages. Generated filler, provenance sentences and raw review braces are removed from rendered clinical text and packed into structured reference/review metadata instead. Class-only treatment cards are expanded into ranked specific drugs with structured dose, route, frequency, duration/maximum and population where catalogue data exists. Drug records are completed across all fields, including 20 condition-mentioned drugs added to the catalogue, bringing the catalogue to 1,556 conditions, 1,170 drugs, 405 organisms and 691 drug classes. Filters are rebuilt as sliding dynamic containers: Conditions System > Age, Organisms Bacteria/Viruses/Fungi/Parasites > suboptions, and Drugs Classes > Subclasses, with only related non-zero options and shared conditions retained under both Adult and Paediatric. Acute Rheumatic Fever is updated as the acceptance example with ranked eradication, aspirin, prednisone and prophylaxis steps.

## v48 (app 9.11.0, versionCode 110) - depth, data structure and filtering rebuild

Audits and normalizes the full catalogue structure across 1,556 conditions, 1,150 drugs and 405 organisms: canonical condition tags, population/system facets, drug class/subclass hierarchy facets, organism type/category hierarchy facets, and improved route/resistance/replication indexing without changing entity IDs. Filtering is rebuilt as contextual hierarchies with selected-path bars and nonzero relevant options: grouped condition systems with live Adult/Paediatric counts, organism pathogen group before subcategory, and drug class before subclass. Adds curated emergency timelines for sepsis, septic shock, DKA, STEMI, NSTEMI, cardiac arrest, tension pneumothorax, anaphylaxis, eclampsia, postpartum haemorrhage, meningococcal disease and febrile neutropenia; authored text remains dotted needs-review and dosing reference-only.

## v47 (app 9.10.0, versionCode 109) - catalogue expansion step

Adds 245 catalogue entries selected by clinical worth: 148 conditions, 49 drugs and 48 organisms. Newly authored clinical text is marked needs-review; context-dependent dosing is reference-only and must be checked against current local guidance. Every new condition has an explicit severity/timing profile, and a manifest test guards the v47 counts and profiles.

## v46 (app 9.9.0, versionCode 108) - catalogue expansion step

Adds 241 catalogue entries selected by clinical worth: 170 conditions, 45 drugs and 26 organisms. Newly authored clinical text is marked needs-review; context-dependent dosing is reference-only and must be checked against current local guidance. Every new condition has an explicit severity/timing profile, and a manifest test guards the v46 counts and profiles.

## v45 (app 9.8.0, versionCode 107) - catalogue expansion step

Adds 240 catalogue entries selected by clinical worth: 170 conditions, 45 drugs and 25 organisms. Newly authored clinical text is marked needs-review; context-dependent dosing is reference-only and must be checked against current local guidance. Every new condition has an explicit severity/timing profile, and a manifest test guards the v45 counts and profiles.

## v44 (app 9.7.0, versionCode 106) - P1 common-entries expansion

Adds 240 priority-1 entries selected by clinical worth: 150 conditions, 77 drugs and 13 organisms. New psychiatry, ENT, eye, dental and emergency/toxicology/trauma system codes are introduced. Newly authored clinical text is marked needs-review; context-dependent dosing is reference-only and must be checked against current local guidance. Every new condition has an explicit severity/timing profile, and a manifest test guards the v44 counts and profiles.

## v43 (app 9.6.0, versionCode 105) - clinical tools overhaul

Tools are reorganised into five tabs: Scores, Calculators, Dosing, Interactions and Bedside. Dose and Infusion are merged into segmented Dosing, Procedures is replaced, and its four procedure texts are preserved in Bedside. The new Interactions checker uses class membership, verbatim Interactions/Contraindications text, name matches and mention-labelled links with runtime-measured coverage; no severity grades are invented.

Calculators gain CKD-EPI 2021 race-free eGFR, Bazett and Fridericia QTc shown together, explicit Cockcroft-Gault weight choice, sodium correction ceilings, named input errors and formula/method labels. The dose parser classifies stored text as parsed, range or not parsed, computes both range ends, caps at stated maxima and inherits dotted needs-review marking. Infusion uses explicit selectable units with a reverse check, drip factors are 15/20/60, and Bedside adds ABG/VBG interpretation and a fluid/electrolyte planner. Scores gain provenance, structured bands for curated scores and do-not-use cautions, with plain JVM tests for the new logic.

## v42 (app 9.5.0, versionCode 104) - whole-interface refresh

A visual refresh across the whole app, not only the mind map: splash and loading states, toolbar and bottom navigation, Explore hero, category navigator, filters and result cards, Search, Symptoms and Compare modes, entity detail/profile/connections, care-path workbench, Summary, Full tree, step editor and menus, the Omni path panel and mind-map styling, Tools, clinical modules, calculators, score cards and lists, Saved and Settings, Theme Studio, overlays, dialogs, empty states, inputs, chips, buttons, badges, tags, tables and the fast-scroll rail.

The refresh introduces a named type scale covering every existing text size, stronger surface and selected-state contrast, more consistent corners and elevation, larger touch targets where dense clinical layouts allow, improved line spacing, and dark-mode legibility fixes for entity types, severity tones and the dotted needs-review marker. Night theme resources prevent a light cold-start flash in dark mode. Existing palettes and Theme Studio customization remain in control of colour; the mirrored mind-map shape, curved connectors, trunk control below the trunk cell, grey sub-branch circles, zoom/pan behaviour, local "Your path" stage and dotted marking are preserved.

No clinical data, database schema, data sources, navigation logic or features were changed.

## v41 fix (app 9.4.2, versionCode 103) - shared debug signing key

All CI debug builds now sign with one shared debug keystore (app/debug.keystore) instead of a fresh key per runner, so a new debug APK installs over the previous one instead of failing as "package invalid" with a signature mismatch. One uninstall is still needed once to move from the old per-run keys onto the shared key; after that, updates install normally.

## v41 fix (app 9.4.1, versionCode 102) - local steps in the mind map

The user's own steps (paths.db) now draw in the mind map as their own "Your path" stage, after the six shipped stages — previously they showed in Full tree only, because buildMindStages() read model.shipped and never model.local.

Local steps are not merged into the shipped tree: shipped path_step ids run 1..18115 and local ids start at 1, so merging would let a local step inherit the wrong findings, doses and attributes through the id-keyed maps. The "Your path" stage is built only from each local step's own fields (title, detail, timing).

The v40 stages cache is now invalidated on every PathStore write (addStep, setText, setReview, move, delete, replaceDraft), so a saved step appears in the mind map without restarting the app. Two new unit tests cover the stage and the id-collision case.

## v41 waves 1-2 (app 9.4.0, versionCode 101) - first clinical-depth set

Added nine new curated condition-timeline blocks: myocardial infarction, pulmonary embolism,
community-acquired bacterial pneumonia, infective endocarditis, acute pancreatitis,
tuberculosis, type 1 diabetes mellitus, type 2 diabetes mellitus and focal cerebral
ischaemia. The diabetes timelines contain explicitly scoped acute diabetic-ketoacidosis
branches; the focal cerebral ischaemia timeline covers anterior and posterior focal
ischaemic stroke.

The existing acute bacterial meningitis timeline was deepened in place with meningococcal
recognition, immediate-treatment, public-health and complication content.

Generic sepsis and standalone drug-induced diabetic ketoacidosis were deferred because the
918-condition catalogue contains no clinically valid entity for either topic. No substitute
or invented entity ID was used.

Every condition_timeline.json key is checked against the real built condition entities.
All added clinical material remains unreviewed, marked needs-review and rendered with dotted
presentation. No condition, drug, organism or existing source record was deleted.

### Explicit decisions recorded
- Penicillin V child dose. The shipped BNFC 2022-2023 dose of phenoxymethylpenicillin
  12.5 mg/kg every 6 hours for 10 days is the eradication dose for Group A streptococcal
  pharyngitis; 250 mg twice daily is the secondary prophylaxis dose for rheumatic fever. The
  two were conflated in the old demo. Both are correct for their own indication, neither is
  deleted, and each now appears in the condition it belongs to.
- Measles encephalitis duplicate. The curated complication previously titled "Measles
  encephalitis" is renamed "Encephalitis (1 in 1000 cases)" so that enrich_paths matches and
  enriches the existing source-derived node instead of adding a second one. No source data
  removed.
- Stray pharma formulations. All 166 standalone formulation groups in
  pharma_stray_triage.json are dropped rather than recreated: formulation and route already
  live inside each dosing[] row, the schema has no slot for a bare formulation list, and the
  post-migration content hash was verified identical without them. Every decision is recorded
  per group in docs/v41_stray_triage_decisions.json. Two exceptions (adrenaline auto-injector,
  rectal GTN) are flagged for conditional handling in wave 3.

### Pipeline
- enrich_paths.py now fails the build if condition_timeline.json contains a CON: key that
  matches no condition. Previously such a key was ignored silently and the timeline simply
  never appeared.
- enrich_paths source tag moves from omni-fill-v38 to omni-fill-v41.
- New read-only tool tools/v41_worklist.py ranks all 918 conditions, 934 drugs and 293
  organisms by clinical priority and writes docs/v41_worklist.json, so v41 coverage is a
  measured number rather than an estimate. It sits outside the build and outside all gates.

### Not changed
Database schema, mind-map rendering, all Kotlin sources, build_knowledge.py, build_v11.py,
verify_release.py, GitHub Actions workflows, and every data-src/json system file.

## v40 (app 9.3.0) — performance, architecture and content confidence

- **Mind-tree rendering.** `MtCanvas` caches wire geometry once per layout pass (O(1) anchor lookups, one reused `Path`) instead of walking the view tree on every draw; `DottedWordSpan` builds its `Paint`/`DashPathEffect` once at construction. Drawing output is unchanged; the trunk +/− circle below the trunk cell and the mirrored shape are untouched.
- **Model/view split.** `DottedWordSpan` and `mtText()` moved out of `MindTreeModel.kt` into `MindTreeSpans.kt`, so the model layer no longer imports `android.graphics`. `MtBranch`/`MtStage` are now data classes. The 520-char card-body cap is named `MT_CARD_BODY_MAX_CHARS`.
- **Crash guards.** `KnowledgeDb.inflate()` catches corrupt/truncated blobs (`IOException`, incl. `ZipException`) and shows `CONTENT_UNAVAILABLE` instead of crashing; `TextPack.unpack()` returns partial text or the same notice on a corrupt pack; the organism-doc JSON parse is guarded the same way. The hand-rolled doc LRU is now `android.util.LruCache`.
- **Tests & build.** Robolectric unit tests (`TextPackTest`, clinical calculator tests, a `buildMindStages` structural test), an Espresso search smoke test, `targetSdk` 35, R8 release shrinking, and CI now runs the JVM unit tests. `tools/verify_release.py` adds care-path coverage, zero-dose, redirect-chain and derived-content gates, and tolerates the FTS5 integrity-check notice as well as FTS4.
- **Search & data layer.** Full-text search migrated FTS4 → FTS5 (contentless, unicode61 with diacritic folding, prefix 2/3) with bm25 relevance as the sort tiebreaker; the external key is now rowid (rule R7 updated, docid → rowid). Requires a clean asset rebuild. Blank queries short-circuit at the data layer (browse/count return empty) and the Search tab shows bookmarks and history.
- **Architecture.** Per-screen ViewModels (Search, Explore, Compare, MindTree, Tools, Options) each own their state as a StateFlow; MainActivity delegates the Search screen's state to its ViewModel (remaining screens follow the same pattern). The Search results list is a recycling RecyclerView with one view type per entity type, keeping the 200-result cap and paging. The last 3 conditions' derived stage lists are cached by condition id (stages LruCache). buildMindStages() is split into one top-level function per phase over a shared MtBuildCtx, moved to MindTreeStages.kt.
- **Content confidence.** Every gap-filled care-path node carries a confidence score (0–1) and a source-quality tag, packed into path_node_attr (no schema change). build_v11.py fails the release if derived content exceeds 20% of any condition's path, or if an added node with timing lacks a confidence score. verify_release.py carries the same read-side gates.
- **Cleanup.** Remaining java.util ArrayList/HashMap/HashSet replaced with Kotlin builders in PathStore.kt, MindTreeView.kt and MainActivity (ArrayDeque left intentionally). Clinical calculator unit tests, a buildMindStages structural test, and an Espresso search smoke test added.
- **FTS5 availability note (addendum 5d).** The schema uses `tokenize = "unicode61 remove_diacritics 1"`, not `2` (`remove_diacritics 2` needs SQLite ≥ 3.27 and is not safe on older Android). Some Android builds ship SQLite without FTS5; the app must probe at startup and fall back to the alias-`LIKE` path if `MATCH` is unavailable, rather than crashing.
- Not compiled or run here: build the APK and send any compiler output.

## v39.1 (app 9.2.1) — curated timelines for 10 more conditions

- `data-src/condition_timeline.json` now holds curated per-symptom timelines (onset, peak, recovery) and timed complications with cause and best treatment for: streptococcal and bacterial pharyngitis, measles, varicella, influenza, infectious mononucleosis, malaria, acute appendicitis, acute and plain bacterial meningitis (plus acute rheumatic fever from v38). Added rows show with dotted underline.
- Where the database already had a complication of the same name it is updated in place; where it used a different name (for example "Encephalitis (1 in 1000 cases)" next to "Measles encephalitis") both remain.
- Rebuilt database `s11-1091d441fcc9039f623c5285`; release checks and path tests pass. All curated text is a draft for clinician review.


## v39 "Claude version" (app 9.2.0) — full release

Everything in v38 and v38.1, plus:
- **The Omni path tab opens the map straight away.** A search bar sits at the top of the tab with the mind map loaded directly below it: the last condition you viewed (else the first selected one, else acute rheumatic fever). Typing in the bar lists matching conditions over the map; choosing one loads its map in place. No separate picker page.
- Omni path tab = search bar + mind map only. Compare is the third option of the Search tab (Search, Symptoms, Compare). Mind-map wires never share a stretch of line (trunk spine, one horizontal branch per cell, bus plus stubs for sub-branches).
- v38 content stays: Omni path as a mind tree, per-condition timing for every phase, 3,518 timed presentation steps, 557 added treatment options with doses and roles, dotted added text, search index fix, Theme Studio "Omni path tree" (cell shape, line corners, style, weight, step colours, line colour).
- Changed in this release: `OmniPathTab.kt`, `app/build.gradle.kts` (versionCode 98), `CHANGELOG.md`.
- Added and derived database content is an unreviewed draft layer; only acute rheumatic fever has a curated per-symptom timeline (`data-src/condition_timeline.json`).


## v38.1 (app 9.0.1) — mind map in the Omni path tab only, Compare moved to Search

- **Omni path tab = the mind map and nothing else.** A condition header (Change / Open page), a compact toolbar, and the map filling the rest of the screen. Choosing a condition anywhere in the app (condition page button, compare bar) opens it here. The condition page keeps Summary and Full tree.
- **Compare moved to the Search tab** as the third option after Symptoms (Search, Symptoms, Compare). The selection count badge now sits on the Search tab.
- **Wires no longer overlap**: one straight trunk spine; every branch leaves the spine at its own height and runs horizontally to its cell; sub-branches leave the circle to a bus beside the sub column with one stub each. Theme Studio "Line corners": Curved, Soft, Sharp.
- Files: `OmniPathTab.kt` (new), `MindTreeView.kt`, `Tabs.kt`, `PathScreen.kt`, `Compare.kt`, `EntityScreen.kt`, `MainActivity.kt`, `ThemeStudio.kt`, `CHANGELOG.md`, `app/build.gradle.kts`. No database change.
- Not compiled here: build the APK and send any compiler output.

## v38 (app 9.0.0) — Omni path mind tree, gap-filled timing and doses, search fix

### Omni path is now a mind tree
- Vertical trunk of numbered stage medallions (cause → presentation → diagnosis → treatment stages → complications → follow-up). Each stage has left and right branches; each branch has sub-branches (+/− circle on its outer side); tapping a name opens its card in place. Several cells can be open at once. A circle under every stage hides or shows its branches; toolbar: zoom −/+, Fit, Expand all, Collapse all, Trunk only. Pinch to zoom, drag to pan.
- Structure follows `omnipath_demo.html`: arc wires (drawn from the laid-out geometry in `MtCanvas`), leaf-shaped cells, density steps as more cells open, dotted underline on added text. The tree is built from the care-path rows of every condition (`MindTreeModel.kt`: stage mapping; `MindTreeView.kt`: views, wires, zoom/pan).
- Condition page and the Omni path tab both show it (segmented control: **Mind map**, Summary, Full tree). Summary and Full tree now also show dose frequency and hide the new bookkeeping attributes.
- **Theme Studio → Omni path tree**: cell shape (leaf/rounded, radius follows Containers & cards), line shape (curved/straight/elbow), line style (solid/dashed/dotted), line weight, step colours (per step type, or one unified colour), custom line colour.

### Database (build_v11.py + tools/enrich_paths.py + data-src/condition_timeline.json)
- **Search fixed.** `entity_fts` / `organism_fts` used the intermediate row ids as docids while `k_entity` is inserted ordered by id, so every hit pointed at another entity ("acute rheumatic fever" returned "Intradermal Nevus"). Docids now come from the final `k_entity` rowid; verified that all 2,637 entities are found by their own name.
- **Timing everywhere.** Every phase of every condition (918) carries a condition-specific label derived from its profile (onset, urgency, window, course) instead of one generic window; 1,947 complications with the generic "Course of illness" label got a specific, keyword-derived timing; derived timings are flagged (`timing_src=derived`) and shown dotted.
- **Presentation phase** added to every condition (3,518 timed feature steps from the recorded clinical features; acute rheumatic fever has a curated timeline: arthritis week 3, carditis weeks 3–4, chorea weeks 8–12, skin signs from week 4, major/minor groups).
- **All treatment options.** 557 TREATS relationships that were missing from the paths are now steps; doses are copied from the same drug's other entries (267 rows); every treatment step has a role (first-line / alternative / option) and switch text; acute rheumatic fever gets prednisone, oral penicillin V and prophylaxis durations with doses.
- Added text is marked `{{…}}` (and `added=1`) so it is shown with a dotted underline until reviewed; added rows carry the source `omni-fill-v38`.
- Build gates: v7 parity checks exclude added rows; `tests/test_paths.py` updated (stale phase title, allowed new attr keys).
- **Not clinically reviewed.** Added and derived content is a draft layer. Conditions other than acute rheumatic fever have rule-derived timing and no curated per-symptom timeline yet: extend `data-src/condition_timeline.json`.
- Not compiled here: build the APK and send any compiler output.

## v34 (app 8.9.6) — one database, packed text, condition severity and timing

### Database (schema v11 is now the shipped asset)
- **29.7 MB to 23.5 MB** while adding data. The layered v10 model is the shipped schema; `tools/build_v11.py` packages the intermediate v7 database that `tools/build_knowledge.py` still builds from `data-src/`.
- **Section text is packed**: one zlib stream per entity with a shared preset dictionary (`section_pack`, `text_dict`; format documented once in `tools/textpack.py`), 4.8 MB down to 2.6 MB. Blob tables are rowid tables (WITHOUT ROWID spilled every blob over 1 KB to overflow pages, about 35% waste).
- **Care paths drop stored duplicates**: 18,115 per-step `summary` rows and the 17,457 verbatim source quotes are gone; the app derives the summary line and `path_source` keeps only source and locator.
- **New per-condition profile** (`data-src/condition_profile.txt`, written fresh, not recalled from the database): severity (mild, moderate, severe, life-threatening), onset (hyperacute to congenital), treatment urgency (immediate, urgent, soon, routine), course, and a short time target for time-critical conditions. 863 conditions are graded; 55 pure concepts (apoptosis, tumour markers, hypersensitivity types) are marked ungraded on purpose. A life-threatening condition must be immediate or urgent (build gate). **AI-drafted and not clinically reviewed.**
- Build gates: every condition is graded or ungraded, the fixed app-query suite replays, text packs round-trip. `tools/verify_release.py` and `tests/test_paths.py` were updated for v11.

### App
- `TextPack.kt` reads the packed text; `KnowledgeDb` loads sections through one function (two near-identical queries merged).
- Condition page: a **Severity and timing** card; Conditions list: new filters for severity, urgency, onset and course.
- Removed about 100 lines of runtime DDL from `KnowledgeDb` (the v11 asset already carries every path table).
- Duplicate code removed: calculator and score cards share one card and list builder (`ClinicalLists.kt`); organism and entity result cards share one shell; the care-path loader exists once (`loadPathModel`); the category label map, `savedRow`, the scroll-rail container, the file-picker launch and the filter search box each exist once; the unused `ClinicalScores.kt` library was folded into the two local-chart references it still fed.

### Pipeline
- `build_knowledge.py` writes `data-build/knowledge.db`; `build_v11.py` writes the asset and `knowledge.version`; CI runs both, the verifier and the Python tests.
- v10 files moved to `docs/archive/v10/`.
- Not compiled here: build the APK and send any compiler output.

# CHANGELOG — Omni Path (Kotlin)

One changelog for the whole project. Recent releases are summarized in place; older per-version
files live in `docs/archive/changelog/` and are listed only by version, date and headline —
read them only when you need the full text of a historical release. **New entries go in this
file, under a new version heading — never as a new `CHANGES-vNN.md` file.**

## v33.1 — data-layer release (database schema v10, app 8.9.5)

**Theme: a layered, continuously updatable database. The v9 base is frozen; all growth —
layers, corrections, new fields, new orderings, whole new domains, delta shipping — is
now rows, never migrations.**

### Database
- **`docs/schema_v10.sql` is now THE canonical schema.** §0–§8 carry the v9 physical model
  and the v7 reader surface verbatim (frozen surface, rule R8); §10–§17 add the layered
  extensibility superstructure: `k_layer` precedence registry, typed overlay tables
  (`o_entity`, `o_section`, `o_facet`, `o_edge`, `o_path_node`, `o_organism_doc` — NULL
  column = keep base, `deleted = 1` = tombstone), resolution views (`v_*_resolved`, the
  merged current-truth surface), the entity-kind registry + JSON document store
  (`k_entity_type`, `k_document`), orders as data (`k_order_system` + `k_entity_order`),
  the delta ledger (`k_change_log`) and the self-documenting field registry
  (`k_field_registry`). Table classes are documented in the schema header: REGISTRY /
  CONTENT / OVERLAY / LEDGER.
- New target database **`docs/knowledge_v10.db`** (build id `s10-3baaeeed7f3c6dd3b000248b`),
  built by **`tools/build_v10.py`** from the same shipped v7 asset. Gate results: 0
  foreign-key violations; path forest clean (0 cycles, 0 steps without summary or
  provenance); frozen-surface row counts identical to the shipped asset (2,637 entities /
  22,144 sections / 26,081 facets / 30,646 links / 18,115 steps / `path_link` and
  `path_meta` still empty); 0 full-scan plans on the frozen hot queries; deterministic
  rebuild verified (identical build id and row-for-row equality across two builds).
- **Compatibility suite against the real app reader.** The builder extracts the reader SQL
  from `KnowledgeDb.kt` and replays every extractable query against the v10 build and the
  v7 asset: 22/22 portable queries return identical row counts; the 13 Kotlin-templated
  variants cannot be instantiated outside the app and fail identically on v7, and every
  table/view they touch is covered by the frozen-surface checks. **The suite caught a
  latent v9 break**: the app reads `SELECT id, name FROM system ORDER BY ord` while the
  v9 physical table had renamed the column to `system_id`; v10 restores the exact column
  through a `system` compatibility view over physical `k_system`. The empty v7
  `path_link` table is likewise exposed as a compatibility view over `path_node_link`.
- **Deterministic step identity**: every care-path node gains a content-derived `node_key`
  (sha1 of path|timing|title|detail), so overlay edits address steps stably across
  rebuilds; the legacy integer id stays for the frozen surface. `path_node` and `k_entity`
  also gain an `attrs` JSON sidecar (CHECK json_valid) for future fields without DDL.
- **`docs/EXTENDING.md`** — the extension playbook: six tiers (new rows → overlay
  corrections/tombstones → attrs JSON fields → orders as data → JSON document domains →
  full/delta/overlay packs), each with the exact SQL, none requiring a schema change.
- The builder proves all of this at build time by replaying six extension scenarios
  (new condition in a layer, field override + new field, safety tombstone, new order
  system, new LAB domain, delta emission = 15 changed rows vs a ~35.5 MB full pack) on a
  throwaway copy and asserting the frozen surface and DDL digest never move.
- v9 artifacts archived to `docs/archive/schema-v9/` (`schema_v9.sql`, `build_v9.py`,
  `build_report_v9.json`, `knowledge_v9.db`).

## v33 — structure release (this release, app 8.9.5)

**Theme: remove the patch-on-patch structure. One canonical schema, one changelog, one file
per clinical library, one slider. No content changes; `knowledge.db` (schema v7) is untouched.**

### Database
- **`docs/schema_v9.sql` is now THE canonical schema** (single source of truth). It replaces
  `schema_v4_additions.sql`, `schema_v5_additions.sql`, `schema_v6_additions.sql`,
  `schema_v7_additions.sql` and `schema_v8_target.sql` (all moved to `docs/archive/schema/`).
- New target database **`docs/knowledge_v9.db`**, built by **`tools/build_v9.py`** from the
  shipped v7 asset: foreign keys on every reference, provenance-first (`source`, `assertion`
  fact ledger), stable identity (`entity_redirect`, `external_identity`), content-addressed
  section bodies (`content_blob`, 334 KB deduped on the shipped content), controlled
  vocabulary (`term`, seeded from facet values), pack-versioned content (`content_pack`),
  care paths owned by pack vs user (`care_path`/`path_node`), and a migration ledger
  (`schema_migration`).
- The v32 app runs against v9 **unchanged**: §8 of the schema exposes the v7 reader surface
  (entity, section, alias, link, facet, edge, path_step family, path_pack) as compatibility
  views with the exact v7 columns. 21/21 of the app's hot queries verified on the built v9
  database; build self-validates (FK check, cycles, provenance coverage, plan scans).
- Rebuild reproducibility fixed at the model level: `content_hash`/`build_id` no longer absorb
  the build date or row-allocation order (v7's `path_pack.built` leaked into the hashed table,
  so the same content produced a different build id every day).

### Code structure
- `ClinicalScoresA.kt`–`ClinicalScoresD.kt` merged into **`ClinicalScoreLibrary.kt`** (one
  reviewed file, sectioned by release; property names preserved, so `ClinicalScoreCards.kt`
  compiles unchanged).
- `ClinicalCalcLib.kt` + `ClinicalCalcLibExtra.kt` merged into **`ClinicalCalculators.kt`**
  (base + extension in one file; registry names preserved).
- Rule recorded in both files: new scores/calculators go inside the matching section — no more
  letter/patch files.

### UI
- **Fast-scroll rail reworked** (`Ui.kt`): the ↑/↓ end buttons are gone; one track, two
  gestures — **tap any point to glide there with quick motion**, drag to scrub directly; the
  rail hides itself when the page fits the viewport.
- **The rail is now also on the main page** (Explore tab home list, `MainActivity.kt` +
  `scrollRail(RecyclerView)` overload): tap-to-glide with a fast smooth scroller, drag-scrub
  by item position, hidden with the list when a tab panel covers it.
- Comments and README updated to match the new gesture model.

### Docs
- This `CHANGELOG.md` replaces the eleven `CHANGES-v21…v32.md` files (archived under
  `docs/archive/changelog/`); `README.md` updated (code layout, database section, rail).

## v32 (app 8.9.4, 2026-11-27) — the condition page opens up, the tree is fully timed

- Condition page: the care path renders **unboxed** (no outer card) and leads the page; the
  prose section cards (clinical features … morphology) are restored **with their inline hot
  links** (v31 had replaced prose with the path and dropped the 17,671 links); top navigation
  chips jump to the care path and to each section; Connections stays last.
- Timing on every step (`effectiveTiming`: own label → structured onset → nearest ancestor);
  the **Summary view groups steps by time window** (chronological, phases sharing a window
  merge) instead of mirroring the tree order.
- Organism chips keep the **full universe** visible under any selection (counts follow the
  live filters; zero-count chips stay tappable).
- `TreeNetworkIconView` redrawn as a downward trident; fast-scroll rail added to entity pages
  and the path workbench (slider + jump buttons — superseded in v33).
- No schema change, no data rebuild. Details: `docs/archive/changelog/CHANGES-v32.md`.

## v31 (app 8.9.3) — the condition page IS the care path; "Compare" becomes "Omni path"

- Tapping a condition card lands on the care path itself (embedded dual-view block);
  the Compare tab is renamed **Omni path** with the drawn trident icon.
- `carePathContent` becomes the single shared renderer for the workbench and the condition
  page; the view choice (Summary ↔ Full) is shared across all hosts.
- Details: `docs/archive/changelog/CHANGES-v31.md`.

## v30 (app 8.9.2) — per-step summaries in the path

- Every step and phase ships a one-line `summary` attribute (`path_attr` key `summary`,
  derived from the same grounded content — dosing rows for treatment steps, lead sentence
  otherwise); the Omni path view becomes **per-step summaries ↔ full tree**.
- Multi-condition comparison switches to one row per timed phase, one column per condition.
- Details: `docs/archive/changelog/CHANGES-v30.md`.

## v21–v29 (app 8.0.0 – 8.9.0, 2025–2026) — archive

| Version | Headline |
| --- | --- |
| v29 | Care paths derived in the build pipeline and compiled into `knowledge.db` (`path_*` tables, schema v5–v7); the 918 per-condition JSON snapshots are removed |
| v28.2 | Performance/threading/accessibility patch set (card view cache, off-main-thread chip counts, debounce) |
| v28 | Animated splash; +20 scores, +20 calculators |
| v27 | 135-score library (110 new) with search and specialty chips |
| v26 | Clinical tools reorder: Scores → Calculators → Dose → Infusion → Procedures; 25 interactive scores |
| v25 | Dynamic multi-select filters with live counts; compare-everything scope chips |
| v23 | Bottom-tab reorder; Compare rebuilt as inline search-and-select |
| v22 | Five bottom tabs (no side menu); search moved to its own tab |
| v21 | Scaling release: one reproducible database (`link` view, FTS4, compressed text), paged home list, background load |

Full text of each: `docs/archive/changelog/CHANGES-v<version>.md`.

## House rules for future releases

1. Record changes under a new heading **in this file** — one entry per release, no new
   per-version documents.
2. Schema changes happen **only in `docs/schema_v9.sql`**, once, with a `schema_migration`
   row and a rebuilt target database — never as additive SQL side files.
3. New clinical scores/calculators go **inside** `ClinicalScoreLibrary.kt` /
   `ClinicalCalculators.kt`, in the matching section.
4. UI behaviour that lives in `Ui.kt` stays there; screens host state, `Ui.kt` hosts widgets.
