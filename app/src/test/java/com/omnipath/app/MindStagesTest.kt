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
 * buildMindStages() derivation tests (v51 AKI-style blocks). These build a tiny
 * PathModel fixture and assert the stage structure, with no device.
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
        names: Map<String, String> = emptyMap(),
        summary: String = "A stored summary defining the test condition.",
        system: String = ""
    ): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", system, summary),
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

    @Test fun `empty path yields universal definition only`() {
        val stages = buildMindStages(model(emptyList()))
        assertEquals(listOf("Definition"), stages.map { it.typeLabel })
        assertEquals("def", stages.single().kind)
        assertTrue(stages.single().branches.single().body.contains("stored summary"))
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

    @Test fun `stages are ordered definition assessment investigations management`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", domain = "clinical"),
            step(10, null, "phase", "Diagnose"),
            step(11, 10, "step", "Blood film", "Thick and thin films", domain = "diagnosis"),
            step(20, null, "phase", "Treat"),
            step(21, 20, "step", "Artesunate", domain = "treatment", category = "antiparasitic")
        )
        val stages = buildMindStages(model(steps))
        assertEquals(
            listOf("Definition", "Clinical assessment", "Investigations", "Management"),
            stages.map { it.typeLabel }
        )
    }

    // v41: local steps (paths.db) are drawn as their own "Your path" stage, after the
    // shipped stages, so a step the user adds shows in the mind map as well as
    // in Full tree.
    @Test fun `local steps appear as a Your path stage`() {
        val local = listOf(
            step(1, null, "phase", "My plan").copy(shipped = false),
            step(2, 1, "step", "Give fluids", "Oral rehydration salts").copy(shipped = false)
        )
        val stages = buildMindStages(model(emptyList(), local))
        val yours = stages.singleOrNull { it.typeLabel == "Your path" }
        assertTrue("expected a Your path stage", yours != null)
        val branches = yours!!.branches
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
        val localText = (yours.branches).flatMap { allBranches(it) }
            .flatMap { listOf(it.label, it.body) }
        assertTrue("local branch must carry its own detail", localText.any { it.contains("Local detail only") })
        assertTrue(
            "local branch must not inherit shipped findings",
            localText.none { it.contains("Shipped finding text") }
        )
        val pat = stages.single { it.kind == "pat" }
        // A short finding is the branch label itself, with an empty body so the
        // same sentence is not repeated in the cell (v50 no-repetition rule).
        val shippedText = pat.branches.flatMap { allBranches(it) }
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
        val branches = pat.branches.flatMap { allBranches(it) }
        assertTrue(branches.any { it.label == "Rigors" })
        assertTrue(branches.any { it.label == "Sweating" })
        assertTrue(branches.any { it.label.contains("39.5") })
        assertTrue(branches.any { it.label == "Accuracy" })
        assertTrue(pat.branches.maxOf { branchDepth(it) } >= 2)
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
        val branches = tx.branches.flatMap { allBranches(it) }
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
        val management = stages.single { it.typeLabel == "Management" }
        val cautions = management.branches.single { it.label == "Cautions" }
        val drug = allBranches(cautions).single { it.label == "Fosinopril Sodium" }
        assertTrue(drug.warn)
        assertTrue(drug.body.contains("Stop ACE inhibitor"))
        assertFalse(drug.body.contains("10 mg"))
        assertTrue(management.branches.filter { it.label != "Cautions" }
            .flatMap { allBranches(it) }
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
        val cause = stages.single { it.typeLabel == "Causes" }
        val branches = cause.branches.flatMap { allBranches(it) }
        assertTrue(branches.any { it.label == "Precipitants" })
        assertTrue(branches.any { it.label == "Canagliflozin" && it.warn })
        assertTrue(stages.filter { it.typeLabel == "Management" }
            .flatMap { it.branches }.flatMap { allBranches(it) }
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
        assertEquals(listOf("Definition", "Clinical assessment", "Management"), stages.map { it.typeLabel })
        val patBranches = stages[1].branches.flatMap { b -> allBranches(b) }
        assertEquals(1, patBranches.count { it.label == "Fever" })
    }

    @Test fun `meaningful sub branches appear in causes investigations and recovery`() {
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
        val labels = stages.flatMap { it.branches }.flatMap { allBranches(it) }.map { it.label }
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
        assertTrue((yours.branches).maxOf { branchDepth(it) } >= 3)
    }

    @Test fun `canonical AKI order with single management and complications stages`() {
        val steps = listOf(
            step(1, null, "phase", "Recognise · at presentation"),
            step(2, 1, "step", "Aetiology", "A stored cause.", domain = "etiology"),
            step(3, 1, "step", "Pathogenesis", "A stored mechanism.", domain = "pathogenesis"),
            step(10, null, "phase", "Presentation"),
            step(11, 10, "step", "Fever", "High fever", domain = "clinical"),
            step(20, null, "phase", "Diagnose"),
            step(21, 20, "step", "Blood culture", "Before antibiotics.", domain = "diagnosis"),
            step(30, null, "phase", "Treat"),
            step(31, 30, "step", "Supportive care", "Rest and fluids.", domain = "treatment", category = "supportive"),
            step(40, null, "phase", "Complications"),
            step(41, 40, "step", "Sepsis", "Stored complication.", domain = "complication"),
            step(42, 40, "step", "Abscess", "Another complication.", domain = "complication"),
            step(50, null, "phase", "Follow-up & prognosis"),
            step(51, 50, "step", "Prognosis", "Usually good.", domain = "followup")
        )
        val stages = buildMindStages(model(steps))
        assertEquals(
            listOf(
                "Definition", "Causes", "Pathophysiology", "Clinical assessment",
                "Investigations", "Management", "Complications", "Recovery & follow-up"
            ),
            stages.map { it.typeLabel }
        )
        assertEquals(1, stages.count { it.typeLabel == "Management" })
        val complications = stages.single { it.typeLabel == "Complications" }
        assertEquals(listOf("Sepsis", "Abscess"), complications.branches.map { it.label })
    }

    @Test fun `classification staging moves into definition and is not duplicated`() {
        val steps = listOf(
            step(1, null, "phase", "Diagnose"),
            step(2, 1, "step", "FIGO staging", "Stage by spread.", domain = "diagnosis"),
            step(3, 1, "step", "Blood test", "Stored result.", domain = "diagnosis")
        )
        val stages = buildMindStages(model(steps))
        val definition = stages.single { it.typeLabel == "Definition" }
        assertEquals("Definition & staging", definition.title)
        assertTrue(definition.branches.any { it.label == "Staging" })
        val investigations = stages.single { it.typeLabel == "Investigations" }
        assertTrue(investigations.branches.flatMap { allBranches(it) }
            .none { it.label.contains("FIGO") })
    }

    @Test fun `pathophysiology is separate from causes`() {
        val steps = listOf(
            step(1, null, "phase", "Recognise · at presentation"),
            step(2, 1, "step", "Aetiology", "Infection.", domain = "etiology"),
            step(3, 1, "step", "Pathogenesis", "Immune injury.", domain = "pathogenesis")
        )
        val stages = buildMindStages(model(steps))
        val causes = stages.single { it.typeLabel == "Causes" }
        assertTrue(causes.branches.flatMap { allBranches(it) }
            .none { it.body.contains("Immune injury") })
        val pathophys = stages.single { it.typeLabel == "Pathophysiology" }
        assertTrue(pathophys.branches.any { it.label == "Mechanism" && it.body.contains("Immune injury") })
    }

    @Test fun `investigations are grouped into lanes`() {
        val steps = listOf(
            step(1, null, "phase", "Diagnose"),
            step(2, 1, "step", "Biopsy", "Confirms it.", domain = "diagnosis", category = "gold_standard"),
            step(3, 1, "step", "Serial lactate", "Trend matters.", domain = "diagnosis"),
            step(4, 1, "step", "Full blood count", "Raised WCC.", domain = "diagnosis"),
            step(5, 1, "step", "Urinalysis", "Blood present.", domain = "diagnosis"),
            step(6, 1, "step", "CT abdomen", "Shows collection.", domain = "diagnosis"),
            step(7, 1, "step", "Jones criteria", "Major and minor.", domain = "diagnosis"),
            step(8, 1, "step", "Differential diagnosis", "Other causes.", domain = "diagnosis")
        )
        val investigations = buildMindStages(model(steps))
            .single { it.typeLabel == "Investigations" }
        assertEquals(
            listOf(
                "Gold standard", "Immediate / serial", "Laboratory & blood", "Urine",
                "Imaging", "Criteria and scores", "Differentials"
            ),
            investigations.branches.map { it.label }
        )
    }

    @Test fun `management is class first then surgical lane never non medical`() {
        val steps = listOf(
            step(1, null, "phase", "Treat"),
            step(2, 1, "step", "1. Amoxicillin", domain = "treatment", category = "antibiotic", ref = "DRG:amoxicillin"),
            step(3, 1, "step", "2. Co-amoxiclav", domain = "treatment", category = "antibiotic", ref = "DRG:co-amoxiclav"),
            step(4, 1, "step", "Surgery & procedures", "Drain the collection.", domain = "treatment", category = "surgical")
        )
        val management = buildMindStages(model(
            steps,
            classNames = mapOf(
                "DRG:amoxicillin" to listOf("Penicillin"),
                "DRG:co-amoxiclav" to listOf("Penicillin")
            )
        )).single { it.typeLabel == "Management" }
        assertEquals(listOf("Penicillin", "Surgical"), management.branches.map { it.label })
        assertEquals(
            listOf("1. Amoxicillin", "2. Co-amoxiclav"),
            management.branches.first().subs.map { it.label }
        )
        assertTrue(management.branches.flatMap { allBranches(it) }
            .none { it.label == "Non-medical" })
        assertTrue(management.branches.last().body.contains("Drain the collection"))
    }

    @Test fun `red flags lane is first and flagged as caution`() {
        // v60 Phase 2: the Red flags group (path_attr 'group', shipped to
        // the v11 DB by build_v11) is the caution lane inside Clinical
        // assessment — first lane, warning tint + ⚠ header.
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical"),
            step(3, 1, "step", "Sudden severe pain", "Needs urgent review", domain = "clinical")
        )
        val attrs = mapOf(
            2L to listOf(KnowledgeDb.PathAttr(2L, "group", "Clinical features")),
            3L to listOf(KnowledgeDb.PathAttr(3L, "group", "Red flags"))
        )
        val pat = buildMindStages(model(steps, attrs = attrs)).single { it.kind == "pat" }
        assertEquals("Red flags", pat.branches.first().label)
        assertTrue(pat.branches.first().warn)
        assertEquals("Clinical features", pat.branches.last().label)
        assertFalse(pat.branches.last().warn)
        val redFlagLabels = pat.branches.first().subs.map { it.label }
        assertTrue(redFlagLabels.any { it.contains("Sudden severe pain") })
        assertTrue(pat.branches.last().subs.none { it.label.contains("Sudden severe pain") })
    }

    @Test fun `without group attrs there is no red flags lane`() {
        // Documents the data contract: the loader groups Presentation steps
        // by path_attr 'group'. When the attr is missing (the pre-Phase-2
        // shipped state — build_v11 never copied path_attr), every step
        // falls into the Clinical features lane and the caution lane does
        // not exist. build_v11 now copies 'group' for v60 steps.
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical"),
            step(3, 1, "step", "Sudden severe pain", "Needs urgent review", domain = "clinical")
        )
        val pat = buildMindStages(model(steps)).single { it.kind == "pat" }
        assertEquals(listOf("Clinical features"), pat.branches.map { it.label })
        assertFalse(pat.branches.single().warn)
    }

    @Test fun `immediate lane first and cautions last in management`() {
        val steps = listOf(
            step(1, null, "phase", "Treat"),
            step(2, 1, "step", "Immediate airway support", "Secure the airway.", domain = "treatment", category = "supportive"),
            step(3, 1, "step", "Cardiovascular drugs", "Stop ACE inhibitor permanently.", domain = "treatment", category = "cardiovascular"),
            step(4, 1, "step", "1. Fosinopril Sodium", domain = "treatment", category = "option", ref = "DRG:fosinopril-sodium")
        )
        val attrs = mapOf(4L to listOf(
            KnowledgeDb.PathAttr(4L, "expanded_from_class", "CLS:ace-inhibitor")
        ))
        val management = buildMindStages(model(steps, attrs = attrs))
            .single { it.typeLabel == "Management" }
        assertEquals("Immediate management & escalation", management.title)
        assertEquals("Immediate / stabilise", management.branches.first().label)
        assertEquals("Cautions", management.branches.last().label)
    }

    @Test fun `confidence chip value is own-step only and stages otherwise unchanged`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Fever", "High fever", domain = "clinical"),
            step(3, 1, "step", "Cough", "Dry cough", domain = "clinical")
        )
        val attrs = mapOf(2L to listOf(KnowledgeDb.PathAttr(2L, "confidence", "0.9")))
        val plain = buildMindStages(model(steps))
        val scored = buildMindStages(model(steps, attrs = attrs))
        fun shape(stages: List<MtStage>) = stages.map { st ->
            st.typeLabel to st.branches.flatMap { allBranches(it) }.map { it.label to it.body }
        }
        assertEquals(shape(plain), shape(scored))
        val branches = scored.flatMap { it.branches }.flatMap { allBranches(it) }
        assertEquals(0.9, branches.single { it.label == "Fever" }.confidence!!, 0.0)
        // Branch head / lane with no stored score of its own: no chip value.
        assertEquals(null, branches.single { it.label == "Cough" }.confidence)
        assertTrue(scored.flatMap { it.branches }.all { it.confidence == null })
        // Confidence stays suppressed in attr detail lists.
        assertTrue(branches.none { it.label == "Confidence" })
    }
}
