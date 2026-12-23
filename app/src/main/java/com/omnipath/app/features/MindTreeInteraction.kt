package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

/**
 * v52 mind-map interaction + layout logic. Pure Kotlin (no Android imports) so the tap
 * state machine, alternating orientation, recursive design width, auto-fit trigger and
 * clear-map state are JVM-testable (MindTreeInteractionTest). The view layer
 * (MindTreeView.kt) only builds views from these decisions.
 *
 * ── Alternating orientation ──────────────────────────────────────────────────────────
 * Depth: root 0, block 1, branch/lane 2, sub-branch 3, next 4, …
 * The axis a node's daughters are arranged on alternates by the parent's depth:
 *   root (0)   → blocks stacked VERTICALLY down the spine
 *   block (1)  → branches in a HORIZONTAL row
 *   branch (2) → sub-branches in a VERTICAL column
 *   sub (3)    → its daughters in a HORIZONTAL row
 *   … shifting back and forth through the hierarchy ([mtChildAxis]).
 *
 * ── Tap state machine (every hierarchy cell: root, block, branch, sub-branch, leaf) ──
 * Each node carries three flags in the shared open-set: detail shown ("d:<key>"),
 * daughters shown ("c:<key>"), primed-by-parent ("p:<key>").
 *
 *   COLLAPSED         detail ✗  daughters ✗
 *   EXPANDED          detail ✓  daughters ✓   (daughters were opened into their detail)
 *   DAUGHTERS_ONLY    detail ✗  daughters ✓   (only the v51-style default root/blocks)
 *   DETAIL_BY_PARENT  detail ✓  daughters ✗  primed ✓
 *   DETAIL_ONLY       detail ✓  daughters ✗  primed ✗
 *
 * One tap ([mtTap]) cycles, for a node WITH daughters:
 *   COLLAPSED ──tap──▶ EXPANDED      daughters appear AND each daughter's detail is
 *                                    opened for it (daughter becomes DETAIL_BY_PARENT,
 *                                    unless its own daughters are already shown)
 *   EXPANDED / DAUGHTERS_ONLY ──tap──▶ DETAIL_ONLY
 *                                    daughters collapse, own detail stays/appears
 *   DETAIL_ONLY ──tap──▶ COLLAPSED   detail closes too; cycle repeats
 *   DETAIL_BY_PARENT ──tap──▶ EXPANDED
 *                                    a daughter whose detail the parent opened expands
 *                                    its OWN daughters next, instead of closing — this
 *                                    is what the primed flag distinguishes from
 *                                    DETAIL_ONLY, which looks identical on screen.
 * A LEAF (no daughters) is a two-state cycle: COLLAPSED ⇄ detail shown; a leaf whose
 * detail the parent opened closes on tap, having no daughters to expand.
 *
 * Collapsing a node never erases its daughters' flags: re-expanding restores a daughter
 * subtree the user had opened, while a daughter that was closed is re-primed into detail.
 *
 * The +/− indicator ([mtIndicator]) shows "−" when daughters are shown or when the next
 * tap closes the detail (DETAIL_ONLY / open leaf), and "+" when the next tap expands
 * something (COLLAPSED, or DETAIL_BY_PARENT with daughters still to show). The whole
 * cell and its indicator perform the same tap.
 */

// ───────────── orientation ─────────────

internal enum class MtAxis { VERTICAL, HORIZONTAL }

/** Axis [parentDepth]'s daughters are arranged on; alternates every level (see header). */
internal fun mtChildAxis(parentDepth: Int): MtAxis =
    if (parentDepth % 2 == 0) MtAxis.VERTICAL else MtAxis.HORIZONTAL

// ───────────── node references + flags ─────────────

/** A hierarchy node as the state machine sees it: stable [key] plus its daughter refs. */
internal data class MtNodeRef(
    val key: String,
    val daughters: List<MtNodeRef> = emptyList()
) {
    val hasDaughters: Boolean get() = daughters.isNotEmpty()
}

internal data class MtNodeFlags(
    val detail: Boolean = false,
    val daughters: Boolean = false,
    val primed: Boolean = false
)

internal enum class MtTapState { COLLAPSED, EXPANDED, DAUGHTERS_ONLY, DETAIL_BY_PARENT, DETAIL_ONLY }

internal fun MtNodeFlags.state(): MtTapState = when {
    daughters && detail -> MtTapState.EXPANDED
    daughters -> MtTapState.DAUGHTERS_ONLY
    detail && primed -> MtTapState.DETAIL_BY_PARENT
    detail -> MtTapState.DETAIL_ONLY
    else -> MtTapState.COLLAPSED
}

internal fun mtFlagsOf(open: Set<String>, key: String): MtNodeFlags = MtNodeFlags(
    detail = open.contains("d:$key"),
    daughters = open.contains("c:$key"),
    primed = open.contains("p:$key")
)

internal fun mtSetFlags(open: MutableSet<String>, key: String, flags: MtNodeFlags) {
    fun put(prefix: String, on: Boolean) {
        if (on) open.add("$prefix:$key") else open.remove("$prefix:$key")
    }
    put("d", flags.detail)
    put("c", flags.daughters)
    put("p", flags.primed)
}

/** "+"/"−" for a cell in [flags]; see header for the exact rule. */
internal fun mtIndicator(flags: MtNodeFlags, hasDaughters: Boolean): String = when {
    flags.daughters -> "\u2212"
    flags.detail && !(flags.primed && hasDaughters) -> "\u2212"
    else -> "+"
}

// ───────────── tap transitions ─────────────

/**
 * Opens every daughter of [node] into its detail, as a parent expansion does. A daughter
 * whose own daughters are already shown keeps them (and is not primed, so its next tap
 * collapses them); any other daughter is primed so its next tap expands its daughters.
 */
internal fun mtPrimeDaughters(open: MutableSet<String>, node: MtNodeRef) {
    for (daughter in node.daughters) {
        val f = mtFlagsOf(open, daughter.key)
        mtSetFlags(
            open, daughter.key,
            f.copy(detail = true, primed = !f.daughters)
        )
    }
}

/** Applies one tap on [node] to [open]; returns the node's new flags. See header cycle. */
internal fun mtTap(open: MutableSet<String>, node: MtNodeRef): MtNodeFlags {
    val f = mtFlagsOf(open, node.key)
    val next = when {
        // Parent opened this detail: expand own daughters instead of closing.
        f.primed && f.detail && !f.daughters && node.hasDaughters ->
            MtNodeFlags(detail = true, daughters = true, primed = false)
        // Daughters showing: collapse them, keep/show own detail.
        f.daughters ->
            MtNodeFlags(detail = true, daughters = false, primed = false)
        // Detail only (or open leaf): close everything.
        f.detail ->
            MtNodeFlags()
        // Collapsed: expand daughters into detail, or just open a leaf's detail.
        node.hasDaughters ->
            MtNodeFlags(detail = true, daughters = true, primed = false)
        else ->
            MtNodeFlags(detail = true)
    }
    mtSetFlags(open, node.key, next)
    if (next.daughters) mtPrimeDaughters(open, node)
    return next
}

// ───────────── whole-map presets ─────────────

private fun mtWalk(node: MtNodeRef, visit: (MtNodeRef) -> Unit) {
    visit(node)
    node.daughters.forEach { mtWalk(it, visit) }
}

/**
 * Default view for a newly opened condition (and the "Collapse all" preset): root detail
 * + blocks shown, every block's branches shown, branch details/sub-branches collapsed —
 * the v51 first impression. Blocks are DAUGHTERS_ONLY, so tapping one hides its branches
 * into DETAIL_ONLY, exactly as the cycle prescribes for an expanded node.
 */
internal fun mtResetToDefault(open: MutableSet<String>, root: MtNodeRef) {
    open.clear()
    mtSetFlags(open, root.key, MtNodeFlags(detail = true, daughters = root.hasDaughters))
    root.daughters.forEach {
        mtSetFlags(open, it.key, MtNodeFlags(daughters = it.hasDaughters))
    }
}

/** "Blocks only": root + numbered blocks, every block's branches hidden. */
internal fun mtBlocksOnly(open: MutableSet<String>, root: MtNodeRef) {
    open.clear()
    mtSetFlags(open, root.key, MtNodeFlags(detail = true, daughters = root.hasDaughters))
}

/** "Expand all": every detail and every daughter level shown, nothing primed. */
internal fun mtExpandAll(open: MutableSet<String>, root: MtNodeRef) {
    open.clear()
    mtWalk(root) { mtSetFlags(open, it.key, MtNodeFlags(detail = true, daughters = it.hasDaughters)) }
}

// ───────────── recursive design width ─────────────

/** Card width (dp) of a branch at [depth] (0 = lane); deeper cards narrow slightly. */
internal fun mtCardWidthDp(laneWDp: Int, depth: Int): Int =
    laneWDp - minOf(depth, 3) * 6

/**
 * Width (dp) of one branch unit — its card plus, when its daughters are shown, the
 * daughter container: a HORIZONTAL level sums daughter units + gaps, a VERTICAL level
 * takes the widest daughter unit. Only shown daughters count, so expanding a deep
 * horizontal level grows the canvas and Fit zooms out to match.
 */
internal fun mtBranchUnitWidthDp(
    open: Set<String>, node: MtNodeRef, depth: Int, laneWDp: Int, gapDp: Int
): Int {
    val cardW = mtCardWidthDp(laneWDp, depth)
    if (!node.hasDaughters || !mtFlagsOf(open, node.key).daughters) return cardW
    val childWs = node.daughters.map { mtBranchUnitWidthDp(open, it, depth + 1, laneWDp, gapDp) }
    // Branch depth 0 is hierarchy depth 2 (root 0, block 1), hence depth + 2.
    val containerW = when (mtChildAxis(depth + 2)) {
        MtAxis.HORIZONTAL -> childWs.sum() + gapDp * (childWs.size - 1)
        MtAxis.VERTICAL -> childWs.maxOf { it }
    }
    return maxOf(cardW, containerW)
}

/**
 * Whole-canvas design width (dp): the widest visible block row (branches horizontal),
 * floored so the root/block cells always fit, plus [padDp] of tree padding both sides.
 * When the root's daughters are hidden only the root cell is drawn.
 */
internal fun mtDesignWidthDp(
    open: Set<String>, root: MtNodeRef, laneWDp: Int, gapDp: Int,
    rootWDp: Int, blockWDp: Int, padDp: Int
): Int {
    var widest = rootWDp
    if (mtFlagsOf(open, root.key).daughters) {
        for (block in root.daughters) {
            var blockW = blockWDp
            if (block.hasDaughters && mtFlagsOf(open, block.key).daughters) {
                val laneWs = block.daughters.map {
                    mtBranchUnitWidthDp(open, it, 0, laneWDp, gapDp)
                }
                blockW = maxOf(blockW, laneWs.sum() + gapDp * (laneWs.size - 1))
            }
            widest = maxOf(widest, blockW)
        }
    }
    return widest + 2 * padDp
}

// ───────────── zoom / auto-fit ─────────────

/** Fit may zoom far out now that recursive horizontal levels widen the canvas. */
internal const val MT_MIN_ZOOM = 0.08f
internal const val MT_MAX_ZOOM = 1.8f

internal fun mtClampZoom(z: Float): Float = z.coerceIn(MT_MIN_ZOOM, MT_MAX_ZOOM)

/** Zoom that fits [designW] into [viewportW] (same units), clamped. */
internal fun mtFitZoom(viewportW: Int, designW: Int): Float =
    if (viewportW <= 0 || designW <= 0) MT_MIN_ZOOM
    else mtClampZoom(viewportW.toFloat() / designW.toFloat())

/**
 * Auto-fit trigger: armed only when the map screen is (re-)entered — renderMindTree
 * being called again after returning from settings/another page, or a new condition
 * loading. Internal rebuilds (taps, presets, manual zoom/pan while staying on the map)
 * never arm it, so they preserve the user's zoom. [consume] fires at most once per
 * entry, on the first measure with a real viewport width.
 */
internal class MtAutoFitGate {
    private var armed = false

    fun onRenderEntry() { armed = true }

    /** Internal rebuild while staying on the map: deliberately does not re-arm. */
    fun onInternalRebuild() { /* preserve manual zoom/pan */ }

    /** Fit zoom to apply now, or null when no auto-fit is due / not measurable yet. */
    fun consume(viewportW: Int, designW: Int): Float? {
        if (!armed || viewportW <= 0 || designW <= 0) return null
        armed = false
        return mtFitZoom(viewportW, designW)
    }
}

// ───────────── pinch zoom (focal-point, transient transform) ─────────────

/**
 * One pinch gesture (or one button-zoom step) anchored at the fingers' focal point.
 *
 * The old zoom re-centred on the viewport, re-measured the whole cell tree on every
 * move event (MtZoomFrame.onMeasure) and corrected the scroll asynchronously with
 * post{} — content jumped away from the fingers and lagged a frame behind. Instead
 * the view layer keeps the committed layout untouched during the gesture and applies
 * only a scale+translation transform to the canvas (invalidate/render-node update,
 * no relayout); [update] returns that transient transform, and the same values tell
 * the commit step (gesture end) which scroll offsets reproduce the identical visual
 * position once the layout size catches up, so committing does not jump either.
 *
 * Coordinates: [startScrollX]/[pan] are the horizontal scroller's offset and the zoom
 * frame's side margin; focusX is in the scroller's viewport coordinates, focusY in
 * the scroller's own coordinates (its top is the canvas top; vertical scrolling is
 * the page ScrollView's, corrected by [MtZoomTransform.pageScrollDeltaY] on commit).
 * The content point under the focal point at gesture start stays under the (moving)
 * focal point for the whole gesture — two-finger pan falls out of the same maths.
 */
internal data class MtZoomTransform(
    val zoom: Float,
    /** Transient canvas translation that keeps the focal content point in place. */
    val translationX: Float,
    val translationY: Float,
    /** Horizontal scroll offset that reproduces this position after layout commit. */
    val scrollX: Int,
    /** Amount to add to the page ScrollView's scrollY on commit (vertical focal fix). */
    val pageScrollDeltaY: Int
)

internal class MtPinchZoom(
    startZoom: Float,
    private val startScrollX: Int,
    private val pan: Int,
    focusX: Float,
    focusY: Float,
    private val startSpan: Float
) {
    private val zoom0 = if (startZoom > 0f) startZoom else 1f

    /** Content (design) point under the focal point when the gesture began. */
    val contentX: Float = (startScrollX + focusX - pan) / zoom0
    val contentY: Float = focusY / zoom0

    /**
     * Transform for the fingers now at ([focusX], [focusY]) with span [span].
     * Zoom is the start zoom times the cumulative span ratio (no per-event drift),
     * clamped to [MT_MIN_ZOOM]..[MT_MAX_ZOOM]; at a clamp the focal point still
     * tracks, so pushing past the limit pans instead of jumping on release.
     */
    fun update(focusX: Float, focusY: Float, span: Float): MtZoomTransform {
        val ratio = if (startSpan > 0f && span > 0f) span / startSpan else 1f
        val zoom = mtClampZoom(zoom0 * ratio)
        val tx = focusX + startScrollX - pan - contentX * zoom
        val ty = focusY - contentY * zoom
        return MtZoomTransform(
            zoom = zoom,
            translationX = tx,
            translationY = ty,
            scrollX = Math.max(0, Math.round(pan + contentX * zoom - focusX)),
            pageScrollDeltaY = Math.round(contentY * zoom - focusY)
        )
    }
}

// ───────────── connector culling ─────────────

/**
 * Whether the connector segment (x1,y1)-(x2,y2) intersects the clip rect expanded by
 * [margin]. With many cells opened the canvas is tens of thousands of pixels in each
 * dimension — far beyond the hardware renderer's max texture/clip size — and wires
 * recorded for the whole bounds abruptly stop rasterising while the cells (separate
 * render nodes) keep drawing. The view therefore records only segments near the
 * visible clip and re-records on scroll; this is the pure intersection test.
 */
internal fun mtSegmentVisible(
    x1: Float, y1: Float, x2: Float, y2: Float,
    clipLeft: Float, clipTop: Float, clipRight: Float, clipBottom: Float,
    margin: Float
): Boolean {
    val left = minOf(x1, x2) - margin
    val right = maxOf(x1, x2) + margin
    val top = minOf(y1, y2) - margin
    val bottom = maxOf(y1, y2) + margin
    return right >= clipLeft && left <= clipRight && bottom >= clipTop && top <= clipBottom
}

// ───────────── clear map ─────────────

/**
 * Sentinel for MindTreeViewModel.forId after "Clear map": distinct from null (never
 * opened), so returning to the tab shows the empty/select state instead of resurrecting
 * the last-viewed condition. An explicit new selection (omniId set) overrides it.
 */
internal const val MT_CLEARED_ID = ""

/**
 * Clears only map interaction state. Clinical/local data (paths.db, recents, selection)
 * is never touched here; the tab additionally clears its title/search/selection.
 */
internal fun mtApplyClear(open: MutableSet<String>) {
    open.clear()
}

// ───────────── map loading placeholder (v56 problem 9) ─────────────

/**
 * Skeleton shown while a map loads: a root cell, its spine and three block cells,
 * mirroring the real tree's shape so the layout does not jump when the map lands.
 * Widths are fractions of the host width (root widest, blocks alternating) and are
 * pure data so the placeholder shape is JVM-testable; the view layer only draws it.
 */
internal val MT_LOADING_BLOCK_FRACTIONS = listOf(0.82f, 0.68f, 0.76f)
internal const val MT_LOADING_ROOT_FRACTION = 0.92f

/** Accessible loading label; names the condition when it is already known. */
internal fun mtLoadingLabel(conditionName: String?): String {
    val name = conditionName?.trim().orEmpty()
    return if (name.isEmpty()) "Loading the mind map" else "Loading the mind map for $name"
}

/**
 * Which condition the Omni path tab should load on entry: an explicit selection always
 * wins; after a clear (and no new selection) nothing loads; otherwise the fallback
 * (last viewed / first selected / default) loads as before.
 */
internal fun mtStartId(omniId: String?, mtFor: String?, fallbackId: String?): String? = when {
    omniId != null -> omniId
    mtFor == MT_CLEARED_ID -> null
    else -> fallbackId
}
