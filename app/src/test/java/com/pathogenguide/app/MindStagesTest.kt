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
        sort: Double = id.toDouble(), domain: String = "", category: String = "",
        ref: String? = null, severity: String = ""
    ) = PathStep(
        id = id, entityId = "CON:test", parentId = parent, kind = kind, title = title,
        detail = detail, refEntityId = ref, refRelation = "", timingLabel = "", timingSort = sort,
        line = "", reviewStatus = 1, shipped = true, domain = domain, category = category,
        population = "any", onsetMin = null, onsetMax = null, timeUnit = "", severity = severity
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
        doses: Map<Long, List<KnowledgeDb.PathDose>> = emptyMap(),
        classNames: Map<String, List<String>> = emptyMap(),
        names: Map<String, String> = emptyMap()
    ): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", "", ""),
        shipped = steps, local = local, names = names, draftN = 0,
        findings = findings, doses = doses, attrs = attrs, classNames = classNames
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
        val localText = (yours.left + yours.right).flatMap { allBranches(it) }
            .flatMap { listOf(it.label, it.body) }
        assertTrue("local branch must carry its own detail", localText.any { it.contains("Local detail only") })
        assertTrue(
            "local branch must not inherit shipped findings",
            localText.none { it.contains("Shipped finding text") }
        )
        val pat = stages.single { it.kind == "pat" }
        // A short finding is the branch label itself, with an empty body so the
        // same sentence is not repeated in the cell (v50 no-repetition rule).
        val shippedText = (pat.left + pat.right).flatMap { allBranches(it) }
            .flatMap { listOf(it.label, it.body) }
        assertTrue("shipped stage must keep its finding", shippedText.any { it.contains("Shipped finding text") })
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
        assertTrue(branches.any { it.label.contains("39.5") })
        assertTrue(branches.any { it.label == "Accuracy" })
        assertTrue((pat.left + pat.right).maxOf { branchDepth(it) } >= 2)
    }

    @Test fun `drug branch carries one line regimen without field layers`() {
        val steps = listOf(
            step(1, null, "phase", "Treat"),
            step(2, 1, "step", "Example drug", domain = "treatment", category = "antibiotic", ref = "DRG:example")
        )
        val doses = mapOf(2L to listOf(KnowledgeDb.PathDose(
            stepId = 2L, agentRef = "DRG:example", population = "adult", route = "Oral",
            doseText = "500 mg", doseMin = 500.0, doseMax = 500.0, doseUnit = "mg",
            frequencyText = "twice daily", durationText = "7 days",
            maxDaily = 1000.0, maxUnit = "mg/day", sourceTag = "BNF"
        )))
        val tx = buildMindStages(model(steps, doses = doses)).single { it.kind == "tx" }
        val branches = (tx.left + tx.right).flatMap { allBranches(it) }
        val drug = branches.single { it.label == "Example drug" }
        assertTrue(drug.body.contains("Adult"))
        assertTrue(drug.body.contains("Oral"))
        assertTrue(drug.body.contains("500 mg"))
        assertTrue(drug.body.contains("twice daily"))
        assertTrue(drug.body.contains("7 days"))
        assertTrue(drug.body.contains("max 1000 mg/day"))
        assertTrue(branches.none {
            it.label in setOf("Population", "Route", "Dose", "Frequency", "Duration", "Maximum")
        })
    }

    @Test fun `stop context drug is unranked caution without dose line`() {
        val steps = listOf(
            step(1, null, "phase", "Treat"),
            step(2, 1, "step", "Cardiovascular drugs", "Stop ACE inhibitor permanently.", domain = "treatment", category = "cardiovascular"),
            step(3, 1, "step", "1. Fosinopril Sodium", domain = "treatment", category = "option", ref = "DRG:fosinopril-sodium")
        )
        val attrs = mapOf(3L to listOf(
            KnowledgeDb.PathAttr(3L, "expanded_from_class", "CLS:ace-inhibitor"),
            KnowledgeDb.PathAttr(3L, "rank", "1")
        ))
        val doses = mapOf(3L to listOf(KnowledgeDb.PathDose(
            stepId = 3L, agentRef = "DRG:fosinopril-sodium", population = "adult", route = "Oral",
            doseText = "10 mg", doseMin = 10.0, doseMax = 10.0, doseUnit = "mg",
            frequencyText = "once daily", durationText = "long term",
            maxDaily = 40.0, maxUnit = "mg/day", sourceTag = "BNF"
        )))
        val stages = buildMindStages(model(steps, attrs = attrs, doses = doses))
        val cautions = stages.single { it.title == "Cautions" }
        val branches = (cautions.left + cautions.right).flatMap { allBranches(it) }
        val drug = branches.single { it.label == "Fosinopril Sodium" }
        assertTrue(drug.warn)
        assertTrue(drug.body.contains("Stop ACE inhibitor"))
        assertFalse(drug.body.contains("10 mg"))
        assertTrue(stages.filter { it.title != "Cautions" }
            .flatMap { it.left + it.right }.flatMap { allBranches(it) }
            .none { it.label.contains("Fosinopril") })
    }

    @Test fun `precipitant class drug routes to cause precipitants`() {
        val steps = listOf(
            step(1, null, "phase", "Recognise · at presentation"),
            step(2, 1, "step", "Aetiology", "SGLT2 inhibitor use can precipitate euglycaemic ketoacidosis.", domain = "etiology"),
            step(10, null, "phase", "Treat"),
            step(11, 10, "step", "Hormonal therapy", "Review SGLT2-inhibitor and other diabetes medicines; treat precipitants.", domain = "treatment", category = "hormone"),
            step(12, 11, "step", "1. Canagliflozin", domain = "treatment", category = "hormone", ref = "DRG:canagliflozin")
        )
        val stages = buildMindStages(model(
            steps,
            classNames = mapOf("DRG:canagliflozin" to listOf("Sodium-Glucose Cotransporter 2 (SGLT2) Inhibitor"))
        ))
        val cause = stages.single { it.typeLabel == "Cause" }
        val branches = (cause.left + cause.right).flatMap { allBranches(it) }
        assertTrue(branches.any { it.label == "Precipitants" })
        assertTrue(branches.any { it.label == "Canagliflozin" && it.warn })
        assertTrue(stages.filter { it.typeLabel == "Treatment" }
            .flatMap { it.left + it.right }.flatMap { allBranches(it) }
            .none { it.label.contains("Canagliflozin") })
    }

    @Test fun `canonical blocks omit empty and dedupe self duplicate branches`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "Fever", domain = "clinical"),
            step(3, 1, "step", "Fever", "Fever", domain = "clinical"),
            step(10, null, "phase", "Diagnose"),
            step(20, null, "phase", "Treat"),
            step(21, 20, "step", "Supportive care", "Rest and fluids.", domain = "treatment", category = "supportive")
        )
        val stages = buildMindStages(model(steps))
        assertEquals(listOf("Presentation", "Treatment"), stages.map { it.typeLabel })
        val patBranches = stages.first().let { (it.left + it.right).flatMap { b -> allBranches(b) } }
        assertEquals(1, patBranches.count { it.label == "Fever" })
    }

    @Test fun `meaningful sub branches appear in cause diagnosis and follow up`() {
        val steps = listOf(
            step(1, null, "phase", "Recognise · at presentation"),
            step(2, 1, "step", "Aetiology", "• Organism A infection\n• Genetic predisposition in families", domain = "etiology"),
            step(3, 1, "step", "Pathogenesis", "Immune injury to valves.", domain = "pathogenesis"),
            step(10, null, "phase", "Diagnose"),
            step(11, 10, "step", "Echocardiography", "Gold standard for carditis.", domain = "diagnosis", category = "gold_standard"),
            step(12, 10, "step", "Jones criteria", "Major and minor criteria.", domain = "diagnosis"),
            step(13, 10, "step", "Differential diagnosis", "Septic arthritis.", domain = "diagnosis"),
            step(20, null, "phase", "Follow-up & prognosis"),
            step(21, 20, "step", "Prognosis", "Depends on carditis severity.", domain = "followup"),
            step(22, 20, "step", "Monitoring", "Monitor ESR and CRP.", domain = "followup")
        )
        val stages = buildMindStages(model(steps))
        val labels = stages.flatMap { it.left + it.right }.flatMap { allBranches(it) }.map { it.label }
        assertTrue(labels.any { it.contains("Organism A") })
        assertTrue(labels.contains("Mechanism"))
        assertTrue(labels.contains("Gold standard"))
        assertTrue(labels.contains("Criteria and scores"))
        assertTrue(labels.contains("Differentials"))
        assertTrue(labels.contains("Prognosis"))
        assertTrue(labels.contains("Monitoring"))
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
