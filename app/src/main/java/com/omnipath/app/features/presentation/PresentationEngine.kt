package com.omnipath.app.features.presentation

/**
 * Presentation layer of the mind-map three-layer split (pathway / presentation /
 * theme).
 *
 * The presentation engine carries all three views — chain, mind map and graph —
 * on the same pathway data (see the pathway layer's PathwayGraph). This slice
 * registers the three layouts and their availability; the mind map stays the
 * presentation for now. Chain and graph plug in on this same interface once the
 * timing gate lifts (the new views are taken once the investigation data is
 * complete), so no view is built here and no layout is reachable before then:
 * [PathwayPresentationEngine.resolve] falls back to the mind map for any layout
 * that is not yet available.
 */

/** The three presentations of one pathway, all centred on the same condition. */
internal enum class PathwayLayout {
    /** Follow-the-chain: connected conditions in order, most-sharing first. */
    CHAIN,

    /** The mind tree: the centre condition's care-path tree, as today. */
    MIND_MAP,

    /** Circular graph: centre condition in the middle, related around it. */
    GRAPH
}

/** Layout geometry each presentation owns; pathway data carries none of this. */
internal enum class PathwayGeometry { LINEAR, TREE, CIRCULAR }

/** Interaction each presentation owns (expand, tap, zoom); no data, no styling. */
internal enum class PathwayInteraction { EXPAND, TAP, ZOOM }

/**
 * One registered presentation. [available] is false while its timing gate stands;
 * [gateReason] says what it waits on, for display and for QA evidence.
 */
internal data class PathwayPresentation(
    val layout: PathwayLayout,
    val geometry: PathwayGeometry,
    val interactions: Set<PathwayInteraction>,
    val available: Boolean,
    val gateReason: String? = null
)

/**
 * A renderer for one layout, fed pathway data by its host. The existing mind-tree
 * renderer is the MIND_MAP implementation; chain and graph renderers implement
 * this same interface when their gate lifts, without touching pathway or theme.
 */
internal interface PathwayRenderer {
    val layout: PathwayLayout
}

internal object PathwayPresentationEngine {

    private const val INVESTIGATION_GATE =
        "Waits on complete investigation data (timing gate); the split is built so this view plugs in."

    /** Every layout the engine carries, in display order. */
    private val ALL_INTERACTIONS = setOf(
        PathwayInteraction.EXPAND, PathwayInteraction.TAP, PathwayInteraction.ZOOM
    )

    internal val presentations: List<PathwayPresentation> = listOf(
        PathwayPresentation(
            PathwayLayout.CHAIN, PathwayGeometry.LINEAR, ALL_INTERACTIONS,
            available = false, gateReason = INVESTIGATION_GATE
        ),
        PathwayPresentation(
            PathwayLayout.MIND_MAP, PathwayGeometry.TREE, ALL_INTERACTIONS,
            available = true
        ),
        PathwayPresentation(
            PathwayLayout.GRAPH, PathwayGeometry.CIRCULAR, ALL_INTERACTIONS,
            available = false, gateReason = INVESTIGATION_GATE
        )
    )

    /** The presentation in use until the timing gate lifts. */
    internal val current: PathwayLayout = PathwayLayout.MIND_MAP

    internal fun presentation(layout: PathwayLayout): PathwayPresentation =
        presentations.first { it.layout == layout }

    internal fun isAvailable(layout: PathwayLayout): Boolean = presentation(layout).available

    /**
     * The presentation to actually render for a requested [layout]: the request
     * itself when available, otherwise the current mind map. Callers can ask for
     * chain/graph today and get the mind tree, never a half-built view.
     */
    internal fun resolve(layout: PathwayLayout): PathwayPresentation =
        presentation(layout).takeIf { it.available } ?: presentation(current)
}
