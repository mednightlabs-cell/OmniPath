package com.omnipath.app.clinical_tools

/**
 * P1.2 clinical layer: which clinical modules exist, in which order, and
 * which one the Tools tab opens on. Pure logic — no Android/UI imports —
 * so the UI (ClinicalModules.kt) only renders this catalogue and the
 * selection rule is unit-testable without an activity.
 */
internal enum class ClinicalModule(val label: String) {
    SCORES("Scores"),
    CALCULATORS("Calculators"),
    DOSING("Dosing"),
    INTERACTIONS("Interactions"),
    BEDSIDE("Bedside"),
}

internal object ClinicalModulesCatalog {

    /** Tab order on the Tools panel; unchanged from the pre-P1.2 UI. */
    val modules: List<ClinicalModule> = listOf(
        ClinicalModule.SCORES,
        ClinicalModule.CALCULATORS,
        ClinicalModule.DOSING,
        ClinicalModule.INTERACTIONS,
        ClinicalModule.BEDSIDE,
    )

    /**
     * Module the Tools tab opens on. Opened from a condition's care path
     * (a pending dose drug/condition is set) it lands on Dosing with the
     * drug and condition pre-selected; otherwise it opens on Scores.
     */
    fun initialModule(
        pendingDoseDrugId: String?,
        pendingDoseConditionId: String?,
    ): ClinicalModule =
        if (pendingDoseDrugId != null || pendingDoseConditionId != null) {
            ClinicalModule.DOSING
        } else {
            ClinicalModule.SCORES
        }
}
