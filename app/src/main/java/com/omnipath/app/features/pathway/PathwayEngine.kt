package com.omnipath.app.features.pathway

import com.omnipath.app.data.PathStep
import com.omnipath.app.features.PathModel

/**
 * Pathway layer of the mind-map three-layer split (pathway / presentation / theme).
 *
 * This layer owns the relation data every presentation needs, as plain data that is
 * not tied to the mind tree: the care-path steps as nodes, containment and ordering
 * between them, and the entity references they carry (shared findings, tests,
 * treatments and organisms). The chain, mind-map and graph presentations all read
 * the same [PathwayGraph]; none of them re-derives relations from the raw model.
 *
 * Pure derivation only: no clinical content is created, changed or reclassified
 * here. Reference kinds below describe where a reference came from in the stored
 * model (a finding row, a dose row, or the step's own entity reference), never a
 * clinical judgement about it.
 */

/** How a referenced entity is used by the step that references it. */
internal enum class PathwayRefKind {
    FINDING, TEST, TREATMENT, ORGANISM, CONDITION, OTHER
}

/** Relation between two pathway nodes, or between a node and a referenced entity. */
internal enum class PathwayRelationType {
    /** Parent step contains a child step. */
    CONTAINS,

    /** Next sibling (or next root) in timing order: the chain presentation's spine. */
    NEXT,

    /** A step references an entity (finding / test / treatment / organism / condition). */
    REFERENCES,

    /** Two steps reference the same entity: the graph presentation's shared edges. */
    SHARED_REFERENCE
}

/**
 * One care-path step as pathway data. [key] is layer-qualified ("shipped:<id>" or
 * "local:<id>") because shipped and local step ids are only unique within their
 * own layer. Presentation concerns (stage kind, colours, layout) are deliberately
 * absent; they belong to the presentation and theme layers.
 */
internal data class PathwayNode(
    val key: String,
    val stepId: Long,
    val parentKey: String?,
    val shipped: Boolean,
    val kind: String,
    val title: String,
    val domain: String,
    val category: String,
    val timingSort: Double,
    /** Hidden steps stay in the graph; presentations filter them out. */
    val hidden: Boolean,
    val refEntityId: String?,
    val refRelation: String,
    /**
     * This step's own stored confidence (path_attr 'confidence', 0..1), or null
     * when absent, unparseable or out of range. Never aggregated from other
     * steps and never invented; local steps have no stored attrs, so a local
     * step sharing a shipped id never inherits that shipped step's score.
     */
    val confidence: Double? = null
)

internal data class PathwayRelation(
    val fromKey: String,
    val toKey: String,
    val type: PathwayRelationType,
    val refEntityId: String? = null,
    val refKind: PathwayRefKind? = null
)

/**
 * The full relation data for one condition's care path, shared by all three
 * presentations. [sharedReferences] maps an entity id referenced by more than one
 * step to the keys of those steps — the cross-links a graph layout draws and a
 * chain layout can annotate, derived once here instead of per presentation.
 */
internal data class PathwayGraph(
    val conditionId: String,
    val nodes: List<PathwayNode>,
    val relations: List<PathwayRelation>,
    val sharedReferences: Map<String, List<String>>
) {
    val roots: List<PathwayNode> get() = nodes.filter { it.parentKey == null }

    fun childrenOf(key: String): List<PathwayNode> =
        relations.filter { it.type == PathwayRelationType.CONTAINS && it.fromKey == key }
            .mapNotNull { rel -> nodes.firstOrNull { it.key == rel.toKey } }

    fun nextOf(key: String): PathwayNode? =
        relations.firstOrNull { it.type == PathwayRelationType.NEXT && it.fromKey == key }
            ?.let { rel -> nodes.firstOrNull { it.key == rel.toKey } }

    fun referencesOf(key: String): List<PathwayRelation> =
        relations.filter { it.type == PathwayRelationType.REFERENCES && it.fromKey == key }
}

internal object PathwayEngine {

    private fun keyOf(step: PathStep): String =
        (if (step.shipped) "shipped:" else "local:") + step.id

    /**
     * Parent key, resolved against the steps actually present. Parents normally
     * live in the child's own layer (shipped steps parent shipped steps, the
     * local table's parent_id references local rows), so the same-layer key is
     * preferred; a cross-layer parent still resolves instead of dangling, and
     * an absent parent keeps the same-layer key so the gap stays visible.
     */
    private fun parentKeyOf(step: PathStep, knownKeys: Set<String>): String? =
        step.parentId?.let { parentId ->
            val sameLayer = (if (step.shipped) "shipped:" else "local:") + parentId
            val otherLayer = (if (step.shipped) "local:" else "shipped:") + parentId
            when {
                sameLayer in knownKeys -> sameLayer
                otherLayer in knownKeys -> otherLayer
                else -> sameLayer
            }
        }

    /** Own-step stored confidence only; see [PathwayNode.confidence]. */
    internal fun storedConfidence(model: PathModel, step: PathStep): Double? {
        if (!step.shipped) return null
        val raw = model.attrs[step.id]?.firstOrNull { it.key == "confidence" }?.value ?: return null
        val value = raw.trim().toDoubleOrNull() ?: return null
        return value.takeIf { it.isFinite() && it in 0.0..1.0 }
    }

    /** Reference kind from the entity id prefix; unknown prefixes stay OTHER. */
    internal fun refKindOf(refEntityId: String): PathwayRefKind = when {
        refEntityId.startsWith("DRG:") -> PathwayRefKind.TREATMENT
        refEntityId.startsWith("ORG:") -> PathwayRefKind.ORGANISM
        refEntityId.startsWith("CON:") -> PathwayRefKind.CONDITION
        else -> PathwayRefKind.OTHER
    }

    /**
     * Derives the pathway graph for [model]. Deterministic: nodes and sibling
     * order follow (timingSort, id) within each layer, shipped before local.
     * Findings and dose agents contribute REFERENCES relations from their step,
     * so shared findings/treatments are visible to every presentation even when
     * the step itself carries no entity reference.
     */
    internal fun build(model: PathModel): PathwayGraph {
        val steps = (model.shipped + model.local)
            .sortedWith(compareBy<PathStep> { !it.shipped }.thenBy { it.timingSort }.thenBy { it.id })
        val knownStepKeys = steps.map { keyOf(it) }.toSet()
        val nodes = steps.map { step ->
            PathwayNode(
                key = keyOf(step),
                stepId = step.id,
                parentKey = parentKeyOf(step, knownStepKeys),
                shipped = step.shipped,
                kind = step.kind,
                title = step.title,
                domain = step.domain,
                category = step.category,
                timingSort = step.timingSort,
                hidden = step.isHidden,
                refEntityId = step.refEntityId,
                refRelation = step.refRelation,
                confidence = storedConfidence(model, step)
            )
        }
        val knownKeys = nodes.map { it.key }.toSet()
        val relations = mutableListOf<PathwayRelation>()

        // Containment + chain order (NEXT among roots and among siblings).
        val byParent = nodes.groupBy { it.parentKey }
        for ((parentKey, siblings) in byParent) {
            if (parentKey != null && parentKey in knownKeys) {
                siblings.forEach { child ->
                    relations += PathwayRelation(parentKey, child.key, PathwayRelationType.CONTAINS)
                }
            }
            siblings.zipWithNext { a, b ->
                relations += PathwayRelation(a.key, b.key, PathwayRelationType.NEXT)
            }
        }

        // Entity references: the step's own reference, its findings, its dose agents.
        // Findings/doses are shipped-layer child rows: loadPathModel loads them by
        // shippedIds only, and their maps are keyed by bare shipped step id. A local
        // step sharing that id must never inherit them, or the collision fabricates
        // REFERENCES and SHARED_REFERENCE edges, so only shipped steps look them up.
        // The originating kind travels with each user, so a shared finding keeps
        // FINDING instead of being relabelled from its CON: prefix.
        val refUsers = LinkedHashMap<String, MutableList<Pair<String, PathwayRefKind>>>()
        fun reference(fromKey: String, refEntityId: String?, kind: PathwayRefKind) {
            if (refEntityId.isNullOrBlank()) return
            relations += PathwayRelation(
                fromKey = fromKey,
                toKey = refEntityId,
                type = PathwayRelationType.REFERENCES,
                refEntityId = refEntityId,
                refKind = kind
            )
            val users = refUsers.getOrPut(refEntityId) { mutableListOf() }
            if (users.none { it.first == fromKey }) users += fromKey to kind
        }
        for (step in steps) {
            val key = keyOf(step)
            step.refEntityId?.let { reference(key, it, refKindOf(it)) }
            if (step.shipped) {
                model.findings[step.id].orEmpty().forEach { finding ->
                    reference(key, finding.refEntityId, PathwayRefKind.FINDING)
                }
                model.doses[step.id].orEmpty().forEach { dose ->
                    reference(key, dose.agentRef, PathwayRefKind.TREATMENT)
                }
            }
        }

        // Shared references: every pair of steps referencing the same entity.
        // Kind comes from the originating references (first user in step order),
        // never re-derived from the entity id prefix.
        val shared = refUsers.filterValues { it.size > 1 }
        for ((refEntityId, users) in shared) {
            for (i in users.indices) {
                for (j in i + 1 until users.size) {
                    relations += PathwayRelation(
                        fromKey = users[i].first,
                        toKey = users[j].first,
                        type = PathwayRelationType.SHARED_REFERENCE,
                        refEntityId = refEntityId,
                        refKind = users[i].second
                    )
                }
            }
        }

        return PathwayGraph(
            conditionId = model.e.id,
            nodes = nodes,
            relations = relations,
            sharedReferences = shared.mapValues { entry -> entry.value.map { it.first } }
        )
    }
}
