package com.omnipath.app.clinical_tools

/**
 * Stable interfaces between the clinical modules (v61 Phase 1 remainder, M2).
 *
 * The score and calculator catalogues are data-as-code spread over several files; the list
 * UI (ClinicalLists.kt) and the tab fillers depend only on these interfaces, not on the
 * concrete definition classes or on which file a definition lives in. Adding a score or
 * calculator means adding a definition to the matching catalogue file — the interfaces and
 * the UI do not change.
 *
 * The dose module is deliberately not wrapped here yet: its calculation boundary is the
 * clinical gate in ClinicalDoseParser/ClinicalDosingLogic, and that seam should be defined
 * with Soi Fon's gate work rather than improvised during a file split.
 */

/** One catalogue entry as the list UI needs to see it: group, name and purpose. */
internal interface ClinicalToolDef {
    val toolGroup: String
    val toolName: String
    val toolPurpose: String

    /** Which side of the single tool ↔ entity mapping this tool sits on (M8 task 16). */
    val toolKind: TopicToolKind

    /**
     * Related catalogue topics for this tool from the single mapping source
     * (ClinicalToolEntityLinks.kt): primary table first, labelled needs-review
     * fallback second, empty only for explicitly exempt groups.
     */
    fun relatedTopicChips(): RelatedTopicChips =
        relatedTopicChipsForTool(toolKind, toolName, toolGroup)
}

/** A grouped catalogue of tool definitions (scores or calculators). */
internal interface ClinicalToolCatalogue<D : ClinicalToolDef> {
    val definitions: List<D>
    val groups: List<String>
}

/** The calculator catalogue: base + v43 corrections + v28 extension (ClinicalCalculators*.kt). */
internal object ClinicalCalculators : ClinicalToolCatalogue<CalcDef> {
    override val definitions: List<CalcDef> get() = clinicalCalcDefs
    override val groups: List<String> get() = clinicalCalcCategories
}

/** The score catalogue: base set + library extensions (ClinicalScoreLibrary*.kt). */
internal object ClinicalScores : ClinicalToolCatalogue<ScoreDef> {
    override val definitions: List<ScoreDef> get() = clinicalScoreDefs
    override val groups: List<String> get() = clinicalScoreGroups
}
