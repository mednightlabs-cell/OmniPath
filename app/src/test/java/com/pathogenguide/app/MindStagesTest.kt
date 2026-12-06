package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v40 (item 7 + 9): buildMindStages() and the per-phase functions are testable now that the model
 * layer no longer imports android.graphics (DottedWordSpan/mtText moved to MindTreeSpans.kt in v40
 * Part 1). These tests build a tiny PathModel fixture and assert the stage structure, with no device.
 */
class MindStagesTest {

    private fun step(
        id: Long, parent: Long?, kind: String, title: String, detail: String = "",
        sort: Double = id.toDouble(), domain: String = "", category: String = ""
    ) = PathStep(
        id = id, entityId = "CON:test", parentId = parent, kind = kind, title = title,
        detail = detail, refEntityId = null, refRelation = "", timingLabel = "", timingSort = sort,
        line = "", reviewStatus = 1, shipped = true, domain = domain, category = category,
        population = "any", onsetMin = null, onsetMax = null, timeUnit = "", severity = ""
    )

    // v40: fixture adapted to the real PathModel constructor in PathScreen.kt —
    // PathModel(e, shipped, local, names, draftN, findings, doses, sources, attrs);
    // the doc's assumed PathModel(e, shipped, attrs, findings, names) omits the required
    // local/names/draftN parameters and does not compile against the real signature.
    private fun model(steps: List<PathStep>): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", "", ""),
        shipped = steps, local = emptyList(), names = emptyMap(), draftN = 0,
        findings = emptyMap(), attrs = emptyMap()
    )

    @Test fun `empty path yields no stages`() {
        assertTrue(buildMindStages(model(emptyList())).isEmpty())
    }

    @Test fun `presentation phase becomes a pat stage`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical"),
            step(3, 1, "step", "Rash", "Maculopapular rash", domain = "clinical")
        )
        val stages = buildMindStages(model(steps))
        assertTrue("expected a presentation stage", stages.any { it.kind == "pat" })
    }

    @Test fun `stages are ordered cause presentation diagnosis treatment`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", domain = "clinical"),
            step(10, null, "phase", "Diagnose"),
            step(11, 10, "step", "Blood film", "Thick and thin films", domain = "diagnosis"),
            step(20, null, "phase", "Treat"),
            step(21, 20, "step", "Artesunate", domain = "treatment", category = "antiparasitic")
        )
        val kinds = buildMindStages(model(steps)).map { it.kind }
        assertEquals(kinds.filter { it in setOf("pat", "dx", "tx") },
            listOf("pat", "dx", "tx"))
    }
}
