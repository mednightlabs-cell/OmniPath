# Omni Path v23 — navigation, comparison and clinical tools update

## Navigation
- Reordered the bottom actions so the requested right-to-left order is Explore, Search, Compare, Tools, Settings (Explore is at the right edge).
- Replaced the selected-tab top border with a rounded, theme-accent translucent selection card; increased icon size and boldness.

## Compare
- Rebuilt the Compare tab as an inline search-and-selection experience. Organism search and result rows now render directly below the selected-item list rather than relying on the old overlay picker.
- Added explicit empty/no-result states, selected chips/rows, a live compare action when at least two items are selected, and same-category protection.

## Search
- Renamed the Differential mode to Symptoms and clarified the expected input.
- Tightened matching to token-boundary matches in condition names, tags and short summaries, with greater weight for names/tags. Requires at least two distinct clinical terms and ranks matches by relevance to reduce unrelated results.
- Added clearer no-match guidance and a reminder that this is not a diagnostic rule.

## Clinical tools
- Reorganised tools into Scores + calculations, Dose + infusion, Emergencies and Procedures.
- Moved bedside calculations (including anion gap, corrected calcium and corrected sodium) into Scores + calculations.
- Kept medication-dose arithmetic with the drug reference and added a volume/time infusion pump-rate calculator under Dose + infusion.
- Removed the old Pathways tab. Emergency reference material is now in Emergencies, with an adult/paediatric switch and a body-system emergency map.
- Added an Emergencies shortcut beside the condition-system chips; it opens the Tools tab directly on Emergencies.
- Added a Procedures reference section for common bedside procedure preparation and safety checks.
- Fixed a drug-search selection issue where setting the selected drug name could trigger the search watcher and clear the selected record.

## Validation note
This source update has not been built with Gradle in this environment. Import into CodeAssist and compile; treat any new compiler output as the next verification step. Clinical emergency and procedure content is an offline educational framework and must be checked against current local protocols.

## Emergency map and relevance-filter correction

- Replaced the separate emergency reference list with a Conditions-category emergency index. Adult/Paediatric and system selections now filter the existing `CON` entity IDs, so the ordinary condition cards, bookmarks, and condition detail pages are used.
- Emergency system entries are restricted to IDs present in `knowledge.db`; empty system groups are not shown. The selected age group is applied using the database `age` facet.
- Removed the Emergencies tab and its standalone emergency-protocol cards from Clinical Tools. Tools now contains Scores + calculations, Dose + infusion, and Procedures only.
- Condition filter groups are recalculated against the currently matching dataset. Groups/options with no matches are hidden; option counts are live counts after the other active constraints; the initial option list is reduced to 18 relevant choices.
- Selecting a condition filter now replaces prior condition facet selections rather than stacking unrelated etiology/clinical/diagnosis/treatment filters. This avoids impossible combinations while retaining the independent age selection.
- Validation performed: all 32 emergency-map IDs exist in the bundled condition database. A Gradle build could not be run because this source archive does not include `gradlew` and no system Gradle wrapper was available in the environment.
