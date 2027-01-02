package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.features.pathway.ConditionReference
import com.omnipath.app.features.pathway.PathwayEngine
import com.omnipath.app.features.pathway.PathwayRefKind
import com.omnipath.app.features.pathway.PathwayRelationType
import com.omnipath.app.features.pathway.RelationRanking
import com.omnipath.app.features.pathway.TreatmentLine
import com.omnipath.app.features.presentation.PathwayGeometry
import com.omnipath.app.features.presentation.PathwayLayout
import com.omnipath.app.features.presentation.PathwayPresentationEngine
import com.omnipath.app.features.theme.SharedPathwayTheme
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mind-map three-layer split tests (pathway / presentation / theme), first slice:
 * the pathway layer derives relation data once for chain, mind map and graph; the
 * presentation engine registers all three layouts with chain/graph behind the
 * investigation-data timing gate; the theme is one shared interface. No device.
 */
class PathwaySplitTest {

    private fun step(
        id: Long, parent: Long?, kind: String, title: String,
        sort: Double = id.toDouble(), domain: String = "", category: String = "",
        ref: String? = null, shipped: Boolean = true, hidden: Boolean = false
    ) = PathStep(
        id = id, entityId = "CON:test", parentId = parent, kind = kind, title = title,
        detail = "", refEntityId = ref, refRelation = "", timingLabel = "", timingSort = sort,
        line = "", reviewStatus = if (hidden) 2 else 1, shipped = shipped,
        domain = domain, category = category,
        population = "any", onsetMin = null, onsetMax = null, timeUnit = "", severity = ""
    )

    private fun model(
        steps: List<PathStep>,
        local: List<PathStep> = emptyList(),
        findings: Map<Long, List<KnowledgeDb.PathFinding>> = emptyMap(),
        doses: Map<Long, List<KnowledgeDb.PathDose>> = emptyMap(),
        attrs: Map<Long, List<KnowledgeDb.PathAttr>> = emptyMap()
    ): PathModel = PathModel(
        e = KnowledgeDb.Entity("CON:test", "CON", "Test condition", "", "", "Summary."),
        shipped = steps, local = local, names = emptyMap(), draftN = 0,
        findings = findings, doses = doses, attrs = attrs
    )

    @Test fun `pathway graph carries containment, chain order and shared references`() {
        val graph = PathwayEngine.build(
            model(
                steps = listOf(
                    step(1, null, "phase", "Assessment", domain = "diagnosis"),
                    step(2, 1, "step", "Culture", ref = "ORG:ecoli"),
                    step(3, 1, "step", "Antibiotic", ref = "DRG:ceftriaxone"),
                    step(4, null, "phase", "Management", domain = "treatment"),
                    step(5, 4, "step", "Continue antibiotic", ref = "DRG:ceftriaxone")
                ),
                findings = mapOf(2L to listOf(KnowledgeDb.PathFinding(2L, 0, "Fever", "CON:fever")))
            )
        )

        assertEquals("CON:test", graph.conditionId)
        assertEquals(listOf("shipped:1", "shipped:4"), graph.roots.map { it.key })
        assertEquals(listOf("shipped:2", "shipped:3"), graph.childrenOf("shipped:1").map { it.key })
        // Chain spine: roots in order, siblings in order.
        assertEquals("shipped:4", graph.nextOf("shipped:1")?.key)
        assertEquals("shipped:3", graph.nextOf("shipped:2")?.key)
        // The same treatment referenced by two steps is one shared reference.
        assertEquals(listOf("shipped:3", "shipped:5"), graph.sharedReferences["DRG:ceftriaxone"])
        assertTrue(
            graph.relations.any {
                it.type == PathwayRelationType.SHARED_REFERENCE &&
                    it.fromKey == "shipped:3" && it.toKey == "shipped:5" &&
                    it.refKind == PathwayRefKind.TREATMENT
            }
        )
        // Organism and finding references keep their kinds for the graph view.
        assertTrue(
            graph.referencesOf("shipped:2").any {
                it.refEntityId == "ORG:ecoli" && it.refKind == PathwayRefKind.ORGANISM
            }
        )
        assertTrue(
            graph.referencesOf("shipped:2").any {
                it.refEntityId == "CON:fever" && it.refKind == PathwayRefKind.FINDING
            }
        )
    }

    @Test fun `shipped and local ids do not collide in pathway keys`() {
        val graph = PathwayEngine.build(
            model(
                steps = listOf(step(1, null, "phase", "Shipped phase")),
                local = listOf(step(1, null, "phase", "Local phase", shipped = false))
            )
        )
        assertEquals(listOf("shipped:1", "local:1"), graph.nodes.map { it.key })
    }

    @Test fun `local step does not inherit shipped findings or doses on id collision`() {
        val graph = PathwayEngine.build(
            model(
                steps = listOf(step(1, null, "step", "Shipped step")),
                local = listOf(step(1, null, "step", "Local step", shipped = false)),
                findings = mapOf(1L to listOf(KnowledgeDb.PathFinding(1L, 0, "Fever", "CON:fever"))),
                doses = mapOf(
                    1L to listOf(
                        KnowledgeDb.PathDose(
                            stepId = 1L, agentRef = "DRG:ceftriaxone", population = "adult",
                            route = null, doseText = "", doseMin = null, doseMax = null,
                            doseUnit = null, frequencyText = null, durationText = null,
                            maxDaily = null, maxUnit = null, sourceTag = null
                        )
                    )
                )
            )
        )
        // Findings/doses are shipped child rows keyed by bare shipped id; the
        // local step with the same id gets none of them and no shared edge.
        assertEquals(
            setOf("CON:fever", "DRG:ceftriaxone"),
            graph.referencesOf("shipped:1").mapNotNull { it.refEntityId }.toSet()
        )
        assertTrue(graph.referencesOf("local:1").isEmpty())
        assertTrue(graph.sharedReferences.isEmpty())
        assertFalse(
            graph.relations.any { it.type == PathwayRelationType.SHARED_REFERENCE }
        )
    }

    @Test fun `shared finding keeps finding kind, not its prefix kind`() {
        val graph = PathwayEngine.build(
            model(
                steps = listOf(
                    step(1, null, "step", "First"),
                    step(2, null, "step", "Second")
                ),
                findings = mapOf(
                    1L to listOf(KnowledgeDb.PathFinding(1L, 0, "Fever", "CON:fever")),
                    2L to listOf(KnowledgeDb.PathFinding(2L, 0, "Fever", "CON:fever"))
                )
            )
        )
        assertEquals(listOf("shipped:1", "shipped:2"), graph.sharedReferences["CON:fever"])
        assertTrue(
            graph.relations.any {
                it.type == PathwayRelationType.SHARED_REFERENCE &&
                    it.refEntityId == "CON:fever" &&
                    it.refKind == PathwayRefKind.FINDING
            }
        )
    }

    @Test fun `cross layer parent resolves instead of dangling`() {
        val graph = PathwayEngine.build(
            model(
                steps = listOf(step(1, null, "phase", "Shipped phase")),
                local = listOf(step(2, 1, "step", "Local child", shipped = false))
            )
        )
        assertEquals("shipped:1", graph.nodes.first { it.key == "local:2" }.parentKey)
        assertEquals(listOf("local:2"), graph.childrenOf("shipped:1").map { it.key })
    }

    @Test fun `presentation engine carries chain, mind map and graph behind the timing gate`() {
        assertEquals(
            listOf(PathwayLayout.CHAIN, PathwayLayout.MIND_MAP, PathwayLayout.GRAPH),
            PathwayPresentationEngine.presentations.map { it.layout }
        )
        assertTrue(PathwayPresentationEngine.isAvailable(PathwayLayout.MIND_MAP))
        assertFalse(PathwayPresentationEngine.isAvailable(PathwayLayout.CHAIN))
        assertFalse(PathwayPresentationEngine.isAvailable(PathwayLayout.GRAPH))
        // Gated layouts resolve to the mind tree, never a half-built view.
        assertEquals(
            PathwayLayout.MIND_MAP,
            PathwayPresentationEngine.resolve(PathwayLayout.CHAIN).layout
        )
        assertEquals(
            PathwayLayout.MIND_MAP,
            PathwayPresentationEngine.resolve(PathwayLayout.GRAPH).layout
        )
        assertEquals(PathwayLayout.MIND_MAP, PathwayPresentationEngine.current)
    }

    @Test fun `shared theme delegates stage and line colours`() {
        val theme = SharedPathwayTheme(stage = { it.length }, line = { it.length + 100 })
        assertEquals(3, theme.stageColor("def"))
        assertEquals(102, theme.lineColor("tx"))
        assertEquals(3, theme.tokens("def").stageColor)
        assertEquals(103, theme.tokens("def").lineColor)
    }

    @Test fun `presentation geometries are linear, tree and circular`() {
        assertEquals(
            listOf(PathwayGeometry.LINEAR, PathwayGeometry.TREE, PathwayGeometry.CIRCULAR),
            PathwayPresentationEngine.presentations.map { it.geometry }
        )
    }

    @Test fun `hidden nodes stay in graph but out of mind map structure`() {
        val m = model(
            steps = listOf(
                step(1, null, "phase", "Assessment"),
                step(2, 1, "step", "Visible child"),
                step(3, 1, "step", "Hidden child", hidden = true),
                step(4, null, "phase", "Hidden phase", hidden = true)
            ),
            local = listOf(
                step(1, null, "phase", "My plan", shipped = false),
                step(2, 1, "step", "Hidden local", shipped = false, hidden = true)
            )
        )
        val graph = PathwayEngine.build(m)
        // Graph keeps full data, flagged hidden, in both layers.
        assertEquals(
            setOf("shipped:3", "shipped:4", "local:2"),
            graph.nodes.filter { it.hidden }.map { it.key }.toSet()
        )
        // Mind-map structure filters them out.
        val ctx = MtBuildCtx(m, graph)
        assertEquals(listOf(1L, 2L), ctx.all.map { it.id })
        assertEquals(listOf(1L), ctx.roots.map { it.id })
        assertEquals(listOf(2L), ctx.kids[1L]?.map { it.id })
        assertEquals(listOf(1L), ctx.localAll.map { it.id })
        assertEquals(listOf(1L), ctx.localRoots.map { it.id })
        assertTrue(ctx.localKids.isEmpty())
    }

    @Test fun `mind map structure separates shipped and local id collisions`() {
        val m = model(
            steps = listOf(
                step(1, null, "phase", "Shipped phase"),
                step(2, 1, "step", "Shipped child")
            ),
            local = listOf(
                step(1, null, "phase", "Local phase", shipped = false),
                step(2, 1, "step", "Local child", shipped = false)
            )
        )
        val ctx = MtBuildCtx(m)
        assertEquals(listOf("Shipped phase"), ctx.roots.map { it.title })
        assertEquals(listOf("Shipped child"), ctx.kids[1L]?.map { it.title })
        assertEquals(listOf("Local phase"), ctx.localRoots.map { it.title })
        assertEquals(listOf("Local child"), ctx.localKids[1L]?.map { it.title })
        assertTrue(ctx.all.all { it.shipped })
        assertTrue(ctx.localAll.none { it.shipped })
    }

    @Test fun `cross layer parent stays out of the other layer tree`() {
        // Local child whose parent exists only as a shipped step, and shipped
        // child whose parent exists only as a local step.
        val m = model(
            steps = listOf(
                step(1, null, "phase", "Shipped phase"),
                step(5, 9, "step", "Shipped child of local")
            ),
            local = listOf(
                step(9, null, "phase", "Local phase", shipped = false),
                step(6, 1, "step", "Local child of shipped", shipped = false)
            )
        )
        val ctx = MtBuildCtx(m)
        // Neither cross-layer child becomes a root or a kid in either tree,
        // matching the pre-slice derivation from the raw model.
        assertEquals(listOf(1L), ctx.roots.map { it.id })
        assertTrue(ctx.kids.isEmpty())
        assertEquals(listOf(9L), ctx.localRoots.map { it.id })
        assertTrue(ctx.localKids.isEmpty())
        // Both steps are still visible members of their own layer.
        assertEquals(setOf(1L, 5L), ctx.all.map { it.id }.toSet())
        assertEquals(setOf(9L, 6L), ctx.localAll.map { it.id }.toSet())
    }

    @Test fun `relation ranking is rarity weighted, first line counts more, sparse stays sparse`() {
        fun ref(id: String, kind: PathwayRefKind, line: TreatmentLine = TreatmentLine.UNSPECIFIED) =
            ConditionReference(id, kind, line)
        val corpus = mapOf(
            "CON:centre" to listOf(
                ref("ORG:rare", PathwayRefKind.ORGANISM),
                ref("DRG:first", PathwayRefKind.TREATMENT, TreatmentLine.FIRST),
                ref("DRG:second", PathwayRefKind.TREATMENT, TreatmentLine.SECOND),
                ref("CON:fever", PathwayRefKind.FINDING)
            ),
            // Shares the rare organism (fever is in every condition: IDF 0).
            "CON:rare-sharer" to listOf(
                ref("ORG:rare", PathwayRefKind.ORGANISM),
                ref("CON:fever", PathwayRefKind.FINDING)
            ),
            // Shares first-line treatment; also carries the ubiquitous finding.
            "CON:first-line" to listOf(
                ref("DRG:first", PathwayRefKind.TREATMENT, TreatmentLine.FIRST),
                ref("CON:fever", PathwayRefKind.FINDING)
            ),
            // Shares second-line treatment only.
            "CON:second-line" to listOf(
                ref("DRG:second", PathwayRefKind.TREATMENT, TreatmentLine.SECOND),
                ref("CON:fever", PathwayRefKind.FINDING)
            ),
            "CON:unrelated" to listOf(
                ref("ORG:other", PathwayRefKind.ORGANISM),
                ref("CON:fever", PathwayRefKind.FINDING)
            ),
            "CON:filler1" to listOf(ref("CON:fever", PathwayRefKind.FINDING)),
            "CON:filler2" to listOf(ref("CON:fever", PathwayRefKind.FINDING))
        )
        val ranked = RelationRanking.rankRelated("CON:centre", corpus)

        // Sparse stays sparse: unrelated omitted, never padded to top-20.
        assertEquals(
            setOf("CON:rare-sharer", "CON:first-line", "CON:second-line"),
            ranked.map { it.conditionId }.toSet()
        )
        assertTrue(ranked.all { it.needsReview })
        val byId = ranked.associateBy { it.conditionId }
        // First-line shared treatment outweighs second-line at equal rarity.
        assertTrue(byId.getValue("CON:first-line").score > byId.getValue("CON:second-line").score)
        // Chain order is the same ranking read linearly, most-sharing first.
        assertEquals(
            ranked.map { it.conditionId },
            RelationRanking.chainOrder("CON:centre", corpus).map { it.conditionId }
        )
        assertEquals(ranked.first().conditionId, ranked.maxByOrNull { it.score }?.conditionId)
    }

    @Test fun `confidence is own-step stored only, invalid or absent is null`() {
        fun attr(id: Long, v: String) = KnowledgeDb.PathAttr(id, "confidence", v)
        val graph = PathwayEngine.build(model(
            steps = listOf(
                step(1, null, "phase", "Assessment"),
                step(2, 1, "step", "Scored"),
                step(3, 1, "step", "Unscored"),
                step(4, 1, "step", "Bad text"),
                step(5, 1, "step", "Out of range"),
                step(6, 1, "step", "Not a number")
            ),
            local = listOf(step(2, null, "step", "Local twin", shipped = false)),
            attrs = mapOf(
                2L to listOf(attr(2, "0.9")), 4L to listOf(attr(4, "high")),
                5L to listOf(attr(5, "1.5")), 6L to listOf(attr(6, "NaN"))
            )
        ))
        val byKey = graph.nodes.associateBy { it.key }
        assertEquals(0.9, byKey.getValue("shipped:2").confidence!!, 0.0)
        assertEquals(null, byKey.getValue("shipped:1").confidence)
        assertEquals(null, byKey.getValue("shipped:3").confidence)
        assertEquals(null, byKey.getValue("shipped:4").confidence)
        assertEquals(null, byKey.getValue("shipped:5").confidence)
        assertEquals(null, byKey.getValue("shipped:6").confidence)
        // Local id collision never inherits the shipped score.
        assertEquals(null, byKey.getValue("local:2").confidence)
        assertEquals("Confidence 90%", mtConfidenceLabel(0.9))
        assertEquals("Confidence 45%", mtConfidenceLabel(0.45))
    }
}
