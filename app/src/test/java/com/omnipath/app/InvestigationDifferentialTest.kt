package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * M8 task 17 UI slice: investigationDifferentialLanes groups the Diagnose
 * phase's stored steps into the mind-map lanes with expected findings,
 * without reading any 6A/6B registry data.
 */
class InvestigationDifferentialTest {

    private fun step(
        id: Long, parent: Long?, kind: String, title: String,
        category: String = "", reviewStatus: Int = 0
    ) = PathStep(
        id = id, entityId = "CON:test", parentId = parent, kind = kind, title = title,
        detail = "", refEntityId = null, refRelation = "", timingLabel = "",
        timingSort = id.toDouble(), line = "", reviewStatus = reviewStatus, shipped = true,
        domain = "", category = category, population = "any",
        onsetMin = null, onsetMax = null, timeUnit = "", severity = ""
    )

    private fun model(steps: List<PathStep>): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", "", "Summary."),
        shipped = steps, local = emptyList(), names = emptyMap(), draftN = 0,
        findings = mapOf(
            3L to listOf(KnowledgeDb.PathFinding(3L, 0, "Raised CRP", null))
        )
    )

    @Test fun `diagnose steps group into lanes with findings and needs-review flag`() {
        val lanes = investigationDifferentialLanes(
            model(
                listOf(
                    step(1, null, "phase", "Diagnose"),
                    step(2, 1, "step", "Blood culture before antibiotics"),
                    step(3, 1, "step", "Serum CRP"),
                    step(4, 1, "step", "Differential diagnosis includes sepsis"),
                    step(5, null, "phase", "Treat"),
                    step(6, 5, "step", "Blood transfusion")
                )
            )
        )
        assertEquals(listOf("Laboratory & blood", "Differentials"), lanes.map { it.name })
        val lab = lanes.first().items
        assertEquals(2, lab.size)
        assertEquals(listOf("Raised CRP"), lab.first { it.title == "Serum CRP" }.findings)
        assertTrue(lab.all { it.needsReview })
        assertEquals(1, lanes.last().items.size)
    }

    @Test fun `no model or no diagnose phase yields no lanes`() {
        assertTrue(investigationDifferentialLanes(null).isEmpty())
        assertTrue(
            investigationDifferentialLanes(
                model(listOf(step(1, null, "phase", "Treat")))
            ).isEmpty()
        )
    }

    @Test fun `diagnosis headings are recognised for the block`() {
        assertTrue(isDiagnosisHeading("Diagnosis"))
        assertTrue(isDiagnosisHeading(" diagnostic  approach "))
        assertTrue(isDiagnosisHeading("Laboratory Diagnosis"))
        assertFalse(isDiagnosisHeading("Management"))
        assertFalse(isDiagnosisHeading("Clinical features"))
    }
}
