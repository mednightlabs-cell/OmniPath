package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    private fun model(
        steps: List<PathStep>,
        local: List<PathStep> = emptyList(),
        findings: Map<Long, List<KnowledgeDb.PathFinding>> = emptyMap(),
        attrs: Map<Long, List<KnowledgeDb.PathAttr>> = emptyMap(),
        doses: Map<Long, List<KnowledgeDb.PathDose>> = emptyMap()
    ): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", "", ""),
        shipped = steps, local = local, names = emptyMap(), draftN = 0,
        findings = findings, doses = doses, attrs = attrs
    )

    private fun allBodies(b: MtBranch): List<String> =
        listOf(b.body) + b.subs.flatMap { allBodies(it) }

    private fun allBranches(b: MtBranch): List<MtBranch> =
        listOf(b) + b.subs.flatMap { allBranches(it) }

    private fun branchDepth(b: MtBranch): Int =
        if (b.subs.isEmpty()) 0 else 1 + (b.subs.maxOfOrNull { branchDepth(it) } ?: 0)

    @Test fun `display cleaning removes filler and raw review braces`() {
        val cleaned = cleanDisplayText(
            "Recorded clinical feature: {{Fever}} Listed in the database as used; not established"
        )
        assertFalse(cleaned.contains("{{"))
        assertFalse(cleaned.contains("}}"))
        assertFalse(cleaned.contains("Recorded clinical feature"))
        assertFalse(cleaned.contains("Listed in the database"))
        assertFalse(cleaned.contains("not established"))
        assertTrue(cleaned.contains("Fever"))
        assertTrue(MT_CARD_BODY_MAX_CHARS <= 300)
    }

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

    // v41: local steps (paths.db) are drawn as their own "Your path" stage, after the
    // six shipped stages, so a step the user adds shows in the mind map as well as
    // in Full tree.
    @Test fun `local steps appear as a Your path stage`() {
        val local = listOf(
            step(1, null, "phase", "My plan").copy(shipped = false),
            step(2, 1, "step", "Give fluids", "Oral rehydration salts").copy(shipped = false)
        )
        val stages = buildMindStages(model(emptyList(), local))
        val yours = stages.singleOrNull { it.typeLabel == "Your path" }
        assertTrue("expected a Your path stage", yours != null)
        val branches = yours!!.left + yours.right
        assertTrue("expected the local phase as a branch", branches.any { it.label == "My plan" })
        assertTrue(
            "expected the local step as a sub-branch",
            branches.flatMap { it.subs }.any { it.label == "Give fluids" }
        )
    }

    // v41: shipped path_step ids run 1..18115 and local ids start at 1, so a local
    // step can share an id with a shipped step. The local stage must be built only
    // from the step's own fields — it must never inherit the shipped step's
    // findings, doses or attributes through the id-keyed maps.
    @Test fun `local step with a colliding id does not inherit shipped findings`() {
        val shipped = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical")
        )
        val findings = mapOf(2L to listOf(KnowledgeDb.PathFinding(2L, 0, "Shipped finding text", null)))
        val local = listOf(
            step(2, null, "step", "My note", "Local detail only").copy(shipped = false)
        )
        val stages = buildMindStages(model(shipped, local, findings))
        val yours = stages.single { it.typeLabel == "Your path" }
        val localBodies = (yours.left + yours.right).flatMap { allBodies(it) }
        assertTrue("local branch must carry its own detail", localBodies.any { it.contains("Local detail only") })
        assertTrue(
            "local branch must not inherit shipped findings",
            localBodies.none { it.contains("Shipped finding text") }
        )
        val pat = stages.single { it.kind == "pat" }
        val shippedBodies = (pat.left + pat.right).flatMap { allBodies(it) }
        assertTrue("shipped stage must keep its finding", shippedBodies.any { it.contains("Shipped finding text") })
    }

    @Test fun `child steps findings and attributes become deeper layers`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical"),
            step(3, 2, "step", "Rigors", "Shaking chills", domain = "clinical"),
            step(4, 3, "step", "Sweating", "After the rigor", domain = "clinical")
        )
        val findings = mapOf(2L to listOf(KnowledgeDb.PathFinding(2L, 0, "Temperature 39.5 C", null)))
        val attrs = mapOf(2L to listOf(KnowledgeDb.PathAttr(2L, "accuracy", "quoted 90%")))
        val pat = buildMindStages(model(steps, findings = findings, attrs = attrs)).single { it.kind == "pat" }
        val branches = (pat.left + pat.right).flatMap { allBranches(it) }
        assertTrue(branches.any { it.label == "Rigors" })
        assertTrue(branches.any { it.label == "Sweating" })
        assertTrue(branches.any { it.label == "Expected finding" && it.body.contains("39.5") })
        assertTrue(branches.any { it.label == "Accuracy" })
        assertTrue((pat.left + pat.right).maxOf { branchDepth(it) } >= 3)
    }

    @Test fun `dose rows expose structured field layers`() {
        val steps = listOf(
            step(1, null, "phase", "Treat"),
            step(2, 1, "step", "Example drug", domain = "treatment", category = "antibiotic")
        )
        val doses = mapOf(2L to listOf(KnowledgeDb.PathDose(
            stepId = 2L, agentRef = "DRG:example", population = "adult", route = "Oral",
            doseText = "500 mg", doseMin = 500.0, doseMax = 500.0, doseUnit = "mg",
            frequencyText = "twice daily", durationText = "7 days",
            maxDaily = 1000.0, maxUnit = "mg/day", sourceTag = "BNF"
        )))
        val tx = buildMindStages(model(steps, doses = doses)).single { it.kind == "tx" }
        val branches = (tx.left + tx.right).flatMap { allBranches(it) }
        assertTrue(branches.any { it.label == "Adult" })
        assertTrue(branches.any { it.label == "Route" && it.body == "Oral" })
        assertTrue(branches.any { it.label == "Frequency" && it.body == "twice daily" })
        assertTrue(branches.any { it.label == "Duration" && it.body == "7 days" })
        assertTrue(branches.any { it.label == "Maximum" && it.body == "1000 mg/day" })
    }

    @Test fun `local path keeps nested layers`() {
        val local = listOf(
            step(1, null, "step", "Plan"),
            step(2, 1, "step", "Step"),
            step(3, 2, "step", "Detail"),
            step(4, 3, "step", "Nested detail")
        ).map { it.copy(shipped = false) }
        val yours = buildMindStages(model(emptyList(), local)).single { it.typeLabel == "Your path" }
        assertTrue((yours.left + yours.right).maxOf { branchDepth(it) } >= 3)
    }
}
