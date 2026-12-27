package com.omnipath.app.features.theme

import com.omnipath.app.core.MainActivity
import com.omnipath.app.features.treeColor
import com.omnipath.app.features.treeLineColor

/**
 * Theme layer of the mind-map three-layer split (pathway / presentation / theme).
 *
 * One shared theme serves all three presentations (chain, mind map, graph): stage
 * and connector colours come from the existing Theme Studio accessors, so a colour
 * change applies to every layout at once and no presentation keeps its own palette.
 * This slice introduces the shared interface and its adapter over the current
 * accessors; migrating the mind tree's existing colour call sites onto it is a
 * follow-up slice, so rendering is unchanged here.
 */
/**
 * Style tokens: the only thing crossing presentation -> theme. A presentation
 * asks for tokens by role and draws with them; it never picks colours itself,
 * and the theme never sees layout or data.
 */
internal data class PathwayStyleTokens(
    val stageColor: Int,
    val lineColor: Int
)

internal interface PathwayTheme {
    /** Colour of a stage kind ("def", "exp", "pat", "dx", "tx", "cmp"). */
    fun stageColor(kind: String): Int

    /** Colour of the connectors leaving a stage of [kind]. */
    fun lineColor(kind: String): Int

    /** Style tokens for a stage [kind], shared by chain, mind map and graph. */
    fun tokens(kind: String): PathwayStyleTokens =
        PathwayStyleTokens(stageColor = stageColor(kind), lineColor = lineColor(kind))
}

/** [PathwayTheme] backed by two colour lookups, shared by every presentation. */
internal class SharedPathwayTheme(
    private val stage: (String) -> Int,
    private val line: (String) -> Int
) : PathwayTheme {
    override fun stageColor(kind: String): Int = stage(kind)
    override fun lineColor(kind: String): Int = line(kind)
}

/** The shared theme over the activity's current Theme Studio state. */
internal fun MainActivity.pathwayTheme(): PathwayTheme =
    SharedPathwayTheme(stage = { treeColor(it) }, line = { treeLineColor(it) })
