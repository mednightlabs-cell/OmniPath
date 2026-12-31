package com.omnipath.app

import com.omnipath.app.clinical_tools.*

import org.junit.Assert.assertEquals
import org.junit.Test

class ClinicalModuleCatalogTest {

    @Test fun moduleOrderAndLabelsUnchanged() {
        assertEquals(
            listOf("Scores", "Calculators", "Dosing", "Interactions", "Bedside"),
            ClinicalModulesCatalog.modules.map { it.label },
        )
    }

    @Test fun opensOnScoresWithoutPendingDose() {
        assertEquals(
            ClinicalModule.SCORES,
            ClinicalModulesCatalog.initialModule(null, null),
        )
    }

    @Test fun opensOnDosingWithPendingDoseDrugOrCondition() {
        assertEquals(
            ClinicalModule.DOSING,
            ClinicalModulesCatalog.initialModule("DRG:amoxicillin", null),
        )
        assertEquals(
            ClinicalModule.DOSING,
            ClinicalModulesCatalog.initialModule(null, "CON:malaria"),
        )
    }
}
