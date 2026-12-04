# Omni Path v25 (8.6.0) — dynamic multi-select filters, compare everything, live symptoms

## Filters (Conditions, Drugs, Organisms)
- Refine selections now stack: options inside one group match ANY, different groups must ALL match. The old "replace every other facet" behaviour in `renderKbFilters` is gone.
- Every option, group, system, age, drug class/subclass, pathogen type and category chip shows a live count under the other active constraints. Anything with 0 results is hidden (a selected value is kept so it can be unticked), so combinations cannot lead to "no match".
- `pruneSelections()` (run at the start of `renderHome`) drops selected values that another change made impossible.
- Organism "Refine results" now only lists groups/options with live matches, like Conditions and Drugs.

## Compare
- Compare tab has Conditions / Organisms / Drugs buttons above the search box. Search runs against the chosen category (`compareScope`); the first selected item locks the category (comparisons still cannot mix categories). Condition and drug rows use the new `compareEntityRow`.

## Symptoms search
- Symptoms are chips (max 3, `MAX_SYMPTOMS`). Enter or comma adds one; the typed symptom is also searched live while there is room. Results update with every add/remove, including the first symptom.
- Matching now also uses each condition's clinical-feature facet values (e.g. "fever" 90 conditions, previously 8 from summaries only), plus name, tags and summary. UK/US spellings are normalised (dyspnoea/dyspnea).
- Conditions matching all symptoms are listed first; if none do, the best partial tier is shown with a header saying so.
- Conditions are indexed once and patterns precompiled, which removes the per-keystroke lag.

## Not done
- Not compiled here (no Gradle/kotlinc available). Import into CodeAssist/Android Studio and build; treat compiler output as the next step.
- The floating compare bar was not changed (category switching lives in the Compare tab).
