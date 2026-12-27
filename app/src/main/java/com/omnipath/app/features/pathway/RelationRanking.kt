package com.omnipath.app.features.pathway

import kotlin.math.ln

/**
 * Cross-condition relation ranking, owned by the pathway layer.
 *
 * Graph and Chain read this ranking, Map reads the centre condition's care-path
 * structure ([PathwayGraph]); all three share the same centre condition and
 * switching views never changes the clinical meaning. Relations are computed,
 * not authored, from shared findings/tests/treatments/organisms, rarity-weighted
 * (IDF), top-20 related per condition. A shared first-line treatment counts more
 * than a shared second-line one. Sparse stays sparse: a condition with few real
 * relations returns few, never padded. Computed relations are needs-review until
 * the investigation data is complete — [RelatedCondition.needsReview] carries
 * that marker into every presentation.
 *
 * This file is the computation and its data shape only. Feeding it the whole
 * corpus (every condition's reference set) and rendering Graph/Chain plug in
 * later, behind the same timing gate; no layout or styling lives here.
 */

/** Treatment line for weighting: shared first-line counts more than second-line. */
internal enum class TreatmentLine { FIRST, SECOND, UNSPECIFIED }

/** One entity reference a condition carries, with its kind and treatment line. */
internal data class ConditionReference(
    val refEntityId: String,
    val kind: PathwayRefKind,
    val line: TreatmentLine = TreatmentLine.UNSPECIFIED
)

/** Why two conditions are related: one shared reference and its weighted score. */
internal data class SharedReferenceScore(
    val refEntityId: String,
    val kind: PathwayRefKind,
    val line: TreatmentLine,
    val idf: Double,
    val score: Double
)

/**
 * One related condition, ranked for Graph (closer to the centre = higher score)
 * and Chain (most-sharing first). [shared] is the evidence, strongest first.
 */
internal data class RelatedCondition(
    val conditionId: String,
    val score: Double,
    val shared: List<SharedReferenceScore>,
    val needsReview: Boolean = true
)

internal object RelationRanking {

    /** Related conditions kept per centre condition. */
    internal const val TOP_RELATED = 20

    /** Shared first-line treatment outweighs second-line (Ahmed's rule). */
    internal const val FIRST_LINE_WEIGHT = 2.0
    internal const val SECOND_LINE_WEIGHT = 1.0
    internal const val UNSPECIFIED_LINE_WEIGHT = 1.0

    private fun lineWeight(line: TreatmentLine): Double = when (line) {
        TreatmentLine.FIRST -> FIRST_LINE_WEIGHT
        TreatmentLine.SECOND -> SECOND_LINE_WEIGHT
        TreatmentLine.UNSPECIFIED -> UNSPECIFIED_LINE_WEIGHT
    }

    /** The stronger (earlier) of two treatment lines for the same shared drug. */
    private fun strongerLine(a: TreatmentLine, b: TreatmentLine): TreatmentLine =
        if (lineWeight(a) >= lineWeight(b)) a else b

    /**
     * Ranks conditions related to [centreId] from [referencesByCondition]
     * (condition id -> its references). Score is the sum over shared references
     * of IDF * line weight, IDF = ln(corpusSize / conditionsCarryingTheReference),
     * so a rare shared organism outweighs a ubiquitous shared finding. Returns
     * at most [limit] conditions, strongest first, ties broken by condition id
     * for determinism. Conditions sharing nothing are omitted — never padded.
     */
    internal fun rankRelated(
        centreId: String,
        referencesByCondition: Map<String, List<ConditionReference>>,
        limit: Int = TOP_RELATED
    ): List<RelatedCondition> {
        val centre = referencesByCondition[centreId].orEmpty()
        if (centre.isEmpty() || referencesByCondition.size < 2) return emptyList()
        val corpusSize = referencesByCondition.size.toDouble()

        // Document frequency per reference, and the centre's own reference index.
        val documentFrequency = HashMap<String, Int>()
        for ((_, refs) in referencesByCondition) {
            refs.map { it.refEntityId }.toSet().forEach { ref ->
                documentFrequency[ref] = (documentFrequency[ref] ?: 0) + 1
            }
        }
        val centreByRef = centre.groupBy { it.refEntityId }

        val ranked = mutableListOf<RelatedCondition>()
        for ((conditionId, refs) in referencesByCondition) {
            if (conditionId == centreId) continue
            val shared = mutableListOf<SharedReferenceScore>()
            for ((refEntityId, theirs) in refs.groupBy { it.refEntityId }) {
                val ours = centreByRef[refEntityId] ?: continue
                val df = documentFrequency[refEntityId] ?: continue
                val idf = ln(corpusSize / df)
                if (idf <= 0.0) continue
                val line = strongerLine(
                    ours.maxByOrNull { lineWeight(it.line) }?.line ?: TreatmentLine.UNSPECIFIED,
                    theirs.maxByOrNull { lineWeight(it.line) }?.line ?: TreatmentLine.UNSPECIFIED
                )
                shared += SharedReferenceScore(
                    refEntityId = refEntityId,
                    kind = ours.first().kind,
                    line = line,
                    idf = idf,
                    score = idf * lineWeight(line)
                )
            }
            if (shared.isEmpty()) continue
            val sortedShared = shared.sortedWith(
                compareByDescending<SharedReferenceScore> { it.score }.thenBy { it.refEntityId }
            )
            ranked += RelatedCondition(
                conditionId = conditionId,
                score = sortedShared.sumOf { it.score },
                shared = sortedShared
            )
        }
        return ranked
            .sortedWith(compareByDescending<RelatedCondition> { it.score }.thenBy { it.conditionId })
            .take(limit)
    }

    /**
     * The chain order for [centreId]: every connected condition, most-sharing
     * first, each step walking to its closest next. Same ranking as Graph —
     * one pathway data, two layouts — so this is [rankRelated] read linearly.
     */
    internal fun chainOrder(
        centreId: String,
        referencesByCondition: Map<String, List<ConditionReference>>,
        limit: Int = TOP_RELATED
    ): List<RelatedCondition> = rankRelated(centreId, referencesByCondition, limit)
}
