package com.pathogenguide.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ComposePathEffect
import android.graphics.CornerPathEffect
import android.graphics.DashPathEffect
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathEffect
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.method.LinkMovementMethod
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * v52 Omni path mind tree — view layer. AKI-style tree whose daughter arrangement alternates
 * by depth (see MindTreeInteraction.kt): root + numbered blocks down a vertical spine, each
 * block's branches in a horizontal row, sub-branches in a vertical column beneath their
 * branch, the next level horizontal again, shifting back and forth through the hierarchy.
 * Every cell (root, block, branch, sub-branch, leaf) carries a +/− circle below it and the
 * whole cell taps the same state cycle (mtTap). Connectors are drawn by [MtCanvas] from the
 * laid-out cell geometry: spine links, a horizontal rail with drops for horizontal daughter
 * levels, and chain links for vertical ones. The canvas is scaled by [MtZoomFrame] inside a
 * [MtScroll] (pinch / buttons to zoom, drag to pan); entering the map auto-fits once, while
 * internal rebuilds preserve manual zoom/pan. Theme Studio controls: cell shape, line
 * shape/style/weight, colour mode, step colours, line colour.
 */

internal class MtCell(
    val card: View, val pm: View?, val unit: View,
    val subs: List<MtCell>, val axis: MtAxis
)
internal class MtBlock(val node: View, val toggle: View?, val stage: View, val kind: String, val lanes: List<MtCell>)

internal class MtCanvas(ctx: Context) : FrameLayout(ctx) {
    var root: View? = null
        set(value) { field = value; anchorsDirty = true }
    var rootPm: View? = null
        set(value) { field = value; anchorsDirty = true }
    var geo: List<MtBlock> = emptyList()
        set(value) { field = value; anchorsDirty = true }
    var lineShape = 0          // 0 orthogonal (rail + drops) · 1 curved · 2 straight · 3 soft (rounded orthogonal)
    var lineStyle = 0          // 0 solid · 1 dashed · 2 dotted
    var linePx = 3f
    var dotFill = Color.WHITE
    var lineColorOf: (String) -> Int = { Color.GRAY }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // Absolute origins of every wired view, rebuilt once per layout pass instead of walking the
    // view tree on every draw. Identity-keyed: views are compared by reference.
    private val anchors = java.util.IdentityHashMap<View, FloatArray>()
    private var anchorsDirty = true
    private val wirePath = Path()

    init { clipChildren = false; clipToPadding = false }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        anchorsDirty = true
    }

    /** Absolute (x, y) of a view's top-left inside this canvas. The old per-draw walk, now run once. */
    private fun originOf(v: View): FloatArray {
        var x = 0f
        var y = 0f
        var cur: View = v
        while (cur !== this) {
            x += cur.left + cur.translationX
            y += cur.top + cur.translationY
            cur = (cur.parent as? View) ?: break
        }
        return floatArrayOf(x, y)
    }

    /**
     * Rebuilds [anchors] for every view the wires touch. Called from dispatchDraw rather than
     * directly from onLayout because [geo] is assigned by the builder after the first layout pass.
     */
    private fun ensureAnchors() {
        if (!anchorsDirty) return
        anchors.clear()
        fun collect(cell: MtCell) {
            anchors[cell.card] = originOf(cell.card)
            anchors[cell.unit] = originOf(cell.unit)
            cell.pm?.let { anchors[it] = originOf(it) }
            cell.subs.forEach(::collect)
        }
        root?.let { anchors[it] = originOf(it) }
        rootPm?.let { anchors[it] = originOf(it) }
        for (g in geo) {
            anchors[g.node] = originOf(g.node)
            anchors[g.stage] = originOf(g.stage)
            g.toggle?.let { anchors[it] = originOf(it) }
            g.lanes.forEach(::collect)
        }
        anchorsDirty = false
    }

    private fun origin(v: View): FloatArray = anchors[v] ?: originOf(v).also { anchors[v] = it }

    private fun ax(v: View, fx: Float): Float = origin(v)[0] + v.width * fx
    private fun ay(v: View, fy: Float): Float = origin(v)[1] + v.height * fy

    fun invalidateAnchors() { anchorsDirty = true; invalidate() }

    private fun effect(): PathEffect? {
        // Only the soft shape rounds its orthogonal corners; curved is a real cubic, not an effect.
        val corner = if (lineShape == 3) CornerPathEffect(linePx * 4f) else null
        val dash = when (lineStyle) {
            1 -> DashPathEffect(floatArrayOf(linePx * 3.2f, linePx * 2.2f), 0f)
            2 -> DashPathEffect(floatArrayOf(linePx * 0.1f, linePx * 2.6f), 0f)
            else -> null
        }
        return when {
            corner != null && dash != null -> ComposePathEffect(dash, corner)
            corner != null -> corner
            else -> dash
        }
    }

    private fun wire(c: Canvas, path: Path, color: Int, w: Float) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.pathEffect = null
        p.color = color
        p.alpha = 32
        p.strokeWidth = w * 2.2f
        c.drawPath(path, p)
        p.pathEffect = effect()
        p.alpha = 235
        p.strokeWidth = w
        c.drawPath(path, p)
        p.pathEffect = null
    }

    private fun seed(c: Canvas, x: Float, y: Float, color: Int) {
        p.style = Paint.Style.FILL
        p.color = dotFill
        c.drawCircle(x, y, linePx * 1.75f, p)
        p.color = color
        c.drawCircle(x, y, linePx * 1.25f, p)
    }

    /** One connector from (x1, y1) to (x2, y2) in the current line shape. Reuses [wirePath]. */
    private fun link(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, w: Float) {
        wirePath.reset()
        wirePath.moveTo(x1, y1)
        when (lineShape) {
            1 -> { // curved: smooth cubic leaving/entering vertically
                val dy = Math.max(linePx * 8f, Math.abs(y2 - y1) * 0.5f)
                wirePath.cubicTo(x1, y1 + dy, x2, y2 - dy, x2, y2)
            }
            2 -> wirePath.lineTo(x2, y2) // straight diagonal
            else -> { // orthogonal / soft: down, across at mid-height, down
                if (Math.abs(x2 - x1) < 1f) {
                    wirePath.lineTo(x2, y2)
                } else {
                    val midY = (y1 + y2) / 2f
                    wirePath.lineTo(x1, midY)
                    wirePath.lineTo(x2, midY)
                    wirePath.lineTo(x2, y2)
                }
            }
        }
        wire(c, wirePath, color, w)
    }

    override fun dispatchDraw(canvas: Canvas) {
        ensureAnchors()
        drawWires(canvas)
        super.dispatchDraw(canvas)
    }

    /**
     * Spine segments run only in the gaps (root → first block, previous block's stage → next
     * block) so they never cross a branch row. Horizontal daughter levels (a block's branches,
     * then every second level below) drop to a rail with one drop per daughter; vertical
     * levels chain parent card → first daughter, then each daughter's whole unit → next.
     */
    private fun drawWires(c: Canvas) {
        if (geo.isEmpty() || width == 0) return
        val first = geo[0]
        root?.let { r ->
            link(c, ax(r, 0.5f), ay(r, 1f), ax(first.node, 0.5f), ay(first.node, 0f), lineColorOf(first.kind), linePx)
        }
        for (i in geo.indices) {
            val g = geo[i]
            val col = lineColorOf(g.kind)
            if (i > 0) {
                val prev = geo[i - 1]
                link(c, ax(prev.stage, 0.5f), ay(prev.stage, 1f), ax(g.node, 0.5f), ay(g.node, 0f), col, linePx)
            }
            if (g.lanes.isEmpty()) continue
            drawRail(c, g.node, g.toggle, g.lanes, col, linePx)
            for (lane in g.lanes) drawDaughters(c, lane, col)
        }
    }

    /**
     * One horizontal daughter level: parent drops to a rail (orthogonal/soft) with a drop
     * per daughter, or links straight/curved to each daughter top. The rail sits midway
     * between the +/− toggle (or parent card) and the daughter tops.
     */
    private fun drawRail(c: Canvas, parent: View, toggle: View?, kids: List<MtCell>, col: Int, w: Float) {
        val bx = ax(parent, 0.5f)
        val by = ay(parent, 1f)
        val kidTop = ay(kids[0].card, 0f)
        if (lineShape == 0 || lineShape == 3) {
            val railTop = toggle?.let { ay(it, 1f) } ?: by
            val railY = (railTop + kidTop) / 2f
            wirePath.reset()
            wirePath.moveTo(bx, by)
            wirePath.lineTo(bx, railY)
            wire(c, wirePath, col, w)
            if (kids.size > 1) {
                wirePath.reset()
                wirePath.moveTo(ax(kids.first().card, 0.5f), railY)
                wirePath.lineTo(ax(kids.last().card, 0.5f), railY)
                wire(c, wirePath, col, w)
            }
            for (kid in kids) {
                val kx = ax(kid.card, 0.5f)
                wirePath.reset()
                wirePath.moveTo(kx, railY)
                wirePath.lineTo(kx, kidTop)
                wire(c, wirePath, col, w)
                seed(c, kx, kidTop, col)
            }
        } else {
            for (kid in kids) {
                val kx = ax(kid.card, 0.5f)
                link(c, bx, by, kx, kidTop, col, w)
                seed(c, kx, kidTop, col)
            }
        }
    }

    /** Connectors from [cell] to its shown daughters, following the level's axis, recursively. */
    private fun drawDaughters(c: Canvas, cell: MtCell, col: Int) {
        if (cell.subs.isNotEmpty()) {
            when (cell.axis) {
                MtAxis.HORIZONTAL -> drawRail(c, cell.card, cell.pm, cell.subs, col, linePx * 0.85f)
                MtAxis.VERTICAL -> {
                    var fromX = ax(cell.card, 0.5f)
                    var fromY = ay(cell.card, 1f)
                    for (sub in cell.subs) {
                        val sx = ax(sub.card, 0.5f)
                        val sy = ay(sub.card, 0f)
                        link(c, fromX, fromY, sx, sy, col, linePx * 0.85f)
                        seed(c, sx, sy, col)
                        fromX = sx
                        fromY = ay(sub.unit, 1f)
                    }
                }
            }
        }
        cell.subs.forEach { drawDaughters(c, it, col) }
    }
}

/** Scales its single child by [zoom] (layout size follows the scale) and keeps a [pan] margin each side. */
internal class MtZoomFrame(ctx: Context) : FrameLayout(ctx) {
    var zoom = 1f
    var pan = 0
    init { clipChildren = false; clipToPadding = false }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val c = getChildAt(0)
        if (c == null) { setMeasuredDimension(0, 0); return }
        measureChild(c, View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        c.pivotX = 0f
        c.pivotY = 0f
        c.scaleX = zoom
        c.scaleY = zoom
        setMeasuredDimension((c.measuredWidth * zoom).toInt() + 2 * pan, (c.measuredHeight * zoom).toInt())
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val c = getChildAt(0) ?: return
        c.layout(pan, 0, pan + c.measuredWidth, c.measuredHeight)
    }
}

/** Horizontal pan host with pinch-to-zoom. */
internal class MtScroll(ctx: Context, private val onPinch: (Float) -> Unit) : HorizontalScrollView(ctx) {
    private val detector = ScaleGestureDetector(ctx, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean { onPinch(d.scaleFactor); return true }
    })
    var onMeasured: (Int) -> Unit = {}

    init { isHorizontalScrollBarEnabled = false; clipChildren = false }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        onMeasured(View.MeasureSpec.getSize(widthMeasureSpec))
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        detector.onTouchEvent(ev)
        if (detector.isInProgress || ev.pointerCount > 1) { parent?.requestDisallowInterceptTouchEvent(true); return true }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        detector.onTouchEvent(ev)
        if (detector.isInProgress || ev.pointerCount > 1) return true
        return super.onTouchEvent(ev)
    }
}

// ───────────── cell shapes ─────────────

/**
 * Path-based cell background so every Theme Studio cell shape works, diamond included.
 * shape: 0 leaf (one tight corner) · 1 rounded · 2 pill · 3 sharp · 4 diamond.
 */
internal class MtCellDrawable(
    private val fill: Int,
    private val stroke: Int,
    private val strokePx: Int,
    private val shape: Int,
    private val radius: Float
) : Drawable() {
    private val path = Path()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = fill }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = stroke; strokeWidth = strokePx.toFloat()
    }

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        val inset = strokePx / 2f
        path.reset()
        if (shape == 4) { // diamond
            path.moveTo(bounds.left + w / 2f, bounds.top + inset)
            path.lineTo(bounds.right - inset, bounds.top + h / 2f)
            path.lineTo(bounds.left + w / 2f, bounds.bottom - inset)
            path.lineTo(bounds.left + inset, bounds.top + h / 2f)
            path.close()
            return
        }
        val big = when (shape) {
            2 -> Math.min(w, h) / 2f               // pill
            3 -> Math.min(radius, 2f)              // sharp
            else -> radius                         // leaf / rounded
        }
        val small = if (shape == 0) Math.min(radius * 0.3f, 6f) else big
        val r = RectF(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset)
        // corners clockwise from top-left; leaf keeps its tight corner at bottom-right
        path.moveTo(r.left + big, r.top)
        path.lineTo(r.right - big, r.top)
        path.quadTo(r.right, r.top, r.right, r.top + big)
        path.lineTo(r.right, r.bottom - small)
        path.quadTo(r.right, r.bottom, r.right - small, r.bottom)
        path.lineTo(r.left + big, r.bottom)
        path.quadTo(r.left, r.bottom, r.left, r.bottom - big)
        path.lineTo(r.left, r.top + big)
        path.quadTo(r.left, r.top, r.left + big, r.top)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        canvas.drawPath(path, fillPaint)
        if (strokePx > 0 && stroke != Color.TRANSPARENT) canvas.drawPath(path, strokePaint)
    }

    override fun setAlpha(alpha: Int) { fillPaint.alpha = alpha; strokePaint.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {
        fillPaint.colorFilter = colorFilter; strokePaint.colorFilter = colorFilter; invalidateSelf()
    }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun getOutline(outline: Outline) {
        if (!path.isEmpty) outline.setConvexPath(path) else super.getOutline(outline)
    }
}

// ───────────── screen entry ─────────────

private val MT_DENS_LANE = intArrayOf(192, 186, 180, 174, 160, 148)
private const val MT_LANE_GAP = 18
private const val MT_ROOT_W = 360
private const val MT_BLOCK_W = 320
private const val MT_TREE_PAD = 16

private fun noClip(g: ViewGroup): ViewGroup { g.clipChildren = false; g.clipToPadding = false; return g }

private fun MainActivity.cellShape(fill: Int, stroke: Int, radiusDp: Int = 18): MtCellDrawable =
    MtCellDrawable(
        fill, stroke,
        if (stroke == Color.TRANSPARENT) 0 else dp(Math.max(1, outlineDp)),
        treeCell.coerceIn(0, 4),
        cornerPx(radiusDp, containerCorner)
    )

/** Horizontal text padding (dp) that keeps text inside the chosen cell shape. */
private fun MainActivity.cellPadH(base: Int): Int = when (treeCell) {
    4 -> base + 24   // diamond narrows toward the points
    2 -> base + 12   // pill curves away at the ends
    else -> base
}

private fun MainActivity.circle(fill: Int, ring: Int): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fill)
    setStroke(dp(2), ring)
}

/**
 * Builds the Omni path mind tree for [model] into [container] (the care-path host).
 * Entering the map (this call: first load, a new condition, or returning from
 * settings/another page) auto-fits once; state (tap flags) survives re-renders while the
 * same condition stays open, and internal rebuilds preserve manual zoom/pan.
 * [onClearMap] is invoked by the toolbar's Clear map action after the map state here is
 * reset; the tab clears its selection/title/search and shows the empty state.
 */
internal fun MainActivity.renderMindTree(
    container: LinearLayout, model: PathModel, toolbarHost: LinearLayout? = null,
    onClearMap: () -> Unit = {}
) {
    val stages = buildMindStagesCached(model)
    if (stages.isEmpty()) {
        container.addView(emptyCard("No mind map yet", "This condition has no care-path steps to draw. Switch to Full tree to add steps."),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        return
    }
    // Node refs for the pure state machine: root → blocks → branches → sub-branches.
    fun branchRef(b: MtBranch, k: String): MtNodeRef =
        MtNodeRef(k, b.subs.mapIndexed { m, sb -> branchRef(sb, k + "s" + m) })
    val rootRef = MtNodeRef("root", stages.mapIndexed { i, s ->
        MtNodeRef("blk$i", s.branches.mapIndexed { j, b -> branchRef(b, "$i:$j") })
    })
    if (mtFor != model.e.id) {
        mtFor = model.e.id
        mtResetToDefault(mtOpen, rootRef)
        mtZoom = 0f
    }
    // Auto-fit on entry only; rebuild() below must never re-arm this (manual zoom/pan
    // while staying on the map is preserved).
    val autoFit = MtAutoFitGate()
    autoFit.onRenderEntry()

    val canvas = MtCanvas(this)
    canvas.contentDescription = "Omni path mind tree"   // stable Espresso anchor (SearchSmokeTest)
    val frame = MtZoomFrame(this)
    lateinit var scroll: MtScroll
    var viewportW = 0
    val designW = intArrayOf(dp(620))

    // Recursive horizontal levels grow the design width; Fit zooms out to match
    // (MT_MIN_ZOOM is far lower than the old lane-row floor).
    fun applyZoom(newZ: Float, keepCenter: Boolean) {
        val oldZ = if (mtZoom <= 0f) 1f else mtZoom
        val cx = (scroll.scrollX + scroll.width / 2f - frame.pan) / oldZ
        mtZoom = mtClampZoom(newZ)
        frame.zoom = mtZoom
        frame.requestLayout()
        if (keepCenter) scroll.post { scroll.scrollTo(Math.max(0, (frame.pan + cx * mtZoom - scroll.width / 2f).toInt()), 0) }
    }
    fun fit() {
        val w = if (scroll.width > 0) scroll.width else viewportW
        if (w <= 0) return
        mtZoom = mtFitZoom(w, designW[0])
        frame.zoom = mtZoom
        frame.requestLayout()
        scroll.post { scroll.scrollTo(Math.max(0, (frame.pan + (designW[0] * mtZoom - scroll.width) / 2f).toInt()), 0) }
    }

    scroll = MtScroll(this) { f -> applyZoom((if (mtZoom <= 0f) 1f else mtZoom) * f, true) }
    scroll.onMeasured = { w ->
        viewportW = w
        val pan = Math.max(dp(48), (w * 0.6f).toInt())
        if (frame.pan != pan) frame.pan = pan
        // First measure after entry: auto-fit. Later measures (rotation handled by a
        // fresh render entry, internal rebuilds) find the gate disarmed.
        autoFit.consume(w, designW[0])?.let { z ->
            mtZoom = z
            frame.zoom = z
            scroll.post { fit() }
        }
    }

    // Whole cell and its +/− circle share this one tap (mtTap state machine).
    fun tapNode(ref: MtNodeRef, stageIdx: Int) {
        mtTap(mtOpen, ref)
        pinAndRebuild(stageIdx, scroll) { mtRebuild() }
    }

    fun rebuild() {
        autoFit.onInternalRebuild()
        val open = mtOpen
        val openN = open.count { it.startsWith("d:") }
        val dens = when {
            openN <= 2 -> 0
            openN <= 6 -> 1
            openN <= 12 -> 2
            openN <= 24 -> 3
            openN <= 48 -> 4
            else -> 5
        }
        val laneW = MT_DENS_LANE[dens]
        val bodySp = floatArrayOf(13f, 12.4f, 11.8f, 11.2f, 10.8f, 10.4f)[dens]
        val labSp = floatArrayOf(13.5f, 12.8f, 12.2f, 11.6f, 11.2f, 10.8f)[dens]
        // Design width accounts for recursive horizontal levels among shown daughters.
        val designWDp = mtDesignWidthDp(open, rootRef, laneW, MT_LANE_GAP, MT_ROOT_W, MT_BLOCK_W, MT_TREE_PAD)
        designW[0] = dp(designWDp)

        canvas.removeAllViews()
        val tree = noClip(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(MT_TREE_PAD), dp(10), dp(MT_TREE_PAD), dp(16))
        }) as LinearLayout
        canvas.addView(tree, FrameLayout.LayoutParams(designW[0], -2))
        val geos = mutableListOf<MtBlock>()

        // Root condition cell, top centre, +/− circle below it (never over the text).
        val rootFlags = mtFlagsOf(open, rootRef.key)
        val rootInd = mtIndicator(rootFlags, rootRef.hasDaughters)
        val rootFill = primary()
        val rootWrap = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(cellPadH(18)), dp(if (treeCell == 4) 22 else 14), dp(cellPadH(18)), dp(if (treeCell == 4) 22 else 14))
            background = cellShape(rootFill, blend(rootFill, fg(), 0.25f), 22)
            elevation = dp(2).toFloat()
            isClickable = true
            contentDescription = (if (rootInd == "+") "Expand " else "Collapse ") + cleanDisplayText(model.e.name)
            setOnClickListener { tapNode(rootRef, 0) }
        }
        root.addView(TextView(this).apply {
            text = cleanDisplayText(model.e.name)
            textSize = ts(TypeScale.SP_ITEM)
            setTypeface(Typeface.SERIF, Typeface.BOLD)
            setTextColor(onPrimary())
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.12f)
        })
        // The summary is the root's detail: shown in EXPANDED / DETAIL_ONLY, hidden collapsed.
        val rootSub = mtShort(model.e.summary.ifBlank { model.e.subtitle }, 140)
        if (rootFlags.detail && rootSub.isNotBlank()) root.addView(TextView(this).apply {
            text = rootSub
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(blend(onPrimary(), rootFill, 0.28f))
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.22f)
            setPadding(0, dp(4), 0, 0)
        })
        rootWrap.addView(root, LinearLayout.LayoutParams(dp(MT_ROOT_W), -2).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        })
        val rootPm = TextView(this).apply {
            text = rootInd
            textSize = ts(TypeScale.SP_HEAD_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (rootInd == "+") onPrimary() else rootFill)
            gravity = Gravity.CENTER
            background = circle(if (rootInd == "+") rootFill else cardBg(), rootFill)
            contentDescription = root.contentDescription
            setOnClickListener { tapNode(rootRef, 0) }
        }
        rootWrap.addView(rootPm, LinearLayout.LayoutParams(dp(38), dp(38)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(6)
        })
        tree.addView(rootWrap, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(if (rootFlags.daughters) 26 else 10)
        })

        if (rootFlags.daughters) stages.forEachIndexed { i, s ->
            val c = treeColor(s.kind)
            val blockRef = rootRef.daughters[i]
            val blockFlags = mtFlagsOf(open, blockRef.key)
            val blockInd = mtIndicator(blockFlags, blockRef.hasDaughters)
            val st = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout

            // Numbered block cell centred on the spine; the +/− circle sits BELOW it, never
            // covering the timing chip. Whole cell and circle tap the same cycle.
            val wrap = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
            val node = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(cellPadH(16)), dp(if (treeCell == 4) 20 else 12), dp(cellPadH(16)), dp(if (treeCell == 4) 20 else 12))
                background = cellShape(blend(cardBg(), c, if (dark) 0.20f else 0.12f), blend(lineColor(), c, 0.82f), 20)
                elevation = dp(2).toFloat()
                isClickable = true
                contentDescription = (if (blockInd == "+") "Expand " else "Collapse ") + s.title
                setOnClickListener { tapNode(blockRef, i) }
            }
            node.addView(TextView(this).apply {
                text = "%02d".format(i + 1) + "  \u00b7  " + s.typeLabel.uppercase()
                textSize = ts(TypeScale.SP_NANO_LG)
                letterSpacing = 0.12f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(c)
                gravity = Gravity.CENTER
            })
            node.addView(TextView(this).apply {
                text = s.title
                textSize = ts(if (dens >= 2) TypeScale.SP_BODY_XL else TypeScale.SP_ITEM)
                setTypeface(Typeface.SERIF, Typeface.BOLD)
                setTextColor(fg())
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.12f)
                setPadding(0, dp(4), 0, 0)
            })
            if (s.time.isNotBlank()) node.addView(TextView(this).apply {
                text = mtText(s.time, false)
                textSize = ts(TypeScale.SP_CAPTION_LG)
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                setTextColor(c)
                gravity = Gravity.CENTER
                setPadding(dp(11), dp(3), dp(11), dp(3))
                background = GradientDrawable().apply { cornerRadius = dp(99).toFloat(); setColor(blend(cardBg(), c, 0.10f)); setStroke(dp(1), blend(lineColor(), c, 0.55f)) }
            }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(7) })
            wrap.addView(node, LinearLayout.LayoutParams(dp(MT_BLOCK_W), -2).apply { gravity = Gravity.CENTER_HORIZONTAL })

            val toggle = TextView(this).apply {
                text = blockInd
                textSize = ts(TypeScale.SP_HEAD_SM)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (blockInd == "+") cardBg() else c)
                gravity = Gravity.CENTER
                background = circle(if (blockInd == "+") c else cardBg(), c)
                contentDescription = node.contentDescription
                setOnClickListener { tapNode(blockRef, i) }
            }
            wrap.addView(toggle, LinearLayout.LayoutParams(dp(38), dp(38)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(6) })
            st.addView(wrap, LinearLayout.LayoutParams(-1, -2))

            val laneCells = mutableListOf<MtCell>()
            if (blockFlags.daughters && s.branches.isNotEmpty()) {
                // One branch unit: card (with +/− circle hanging below its bottom edge),
                // then its shown daughters arranged on this level's axis — vertical column
                // for a lane's sub-branches, horizontal row for the next level, alternating.
                // The unit is as wide as its widest shown level (mtBranchUnitWidthDp) and
                // card + daughter container are centred in it, so centres stay aligned.
                fun buildBranch(b: MtBranch, ref: MtNodeRef, depth: Int): Pair<View, MtCell> {
                    val flags = mtFlagsOf(open, ref.key)
                    val ind = mtIndicator(flags, ref.hasDaughters)
                    val showSubs = flags.daughters && b.subs.isNotEmpty()
                    val axis = mtChildAxis(depth + 2)
                    val unitWDp = mtBranchUnitWidthDp(open, ref, depth, laneW, MT_LANE_GAP)
                    val cardW = mtCardWidthDp(laneW, depth)
                    val unit = noClip(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                    }) as LinearLayout
                    val cardBox = noClip(FrameLayout(this)) as FrameLayout
                    cardBox.setPadding(0, 0, 0, dp(17))
                    val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                    buildCell(
                        card, b, c, flags.detail, depth > 0,
                        labSp - depth * 0.5f, bodySp - depth * 0.3f, ind
                    ) { tapNode(ref, i) }
                    card.isClickable = true
                    card.setOnClickListener { tapNode(ref, i) }
                    cardBox.addView(
                        card,
                        FrameLayout.LayoutParams(dp(cardW), -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL)
                    )
                    val pm = TextView(this).apply {
                        text = ind
                        textSize = ts(TypeScale.SP_SUBHEAD_SM)
                        setTypeface(typeface, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                        gravity = Gravity.CENTER
                        background = circle(
                            if (ind == "\u2212") blend(Color.GRAY, c, 0.55f)
                            else Color.rgb(if (dark) 102 else 141, if (dark) 115 else 154, if (dark) 106 else 144),
                            cardBg()
                        )
                        contentDescription = (if (ind == "+") "Expand " else "Collapse ") + b.label
                        setOnClickListener { tapNode(ref, i) }
                    }
                    cardBox.addView(
                        pm,
                        FrameLayout.LayoutParams(dp(34), dp(34), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
                    )
                    unit.addView(cardBox, LinearLayout.LayoutParams(dp(unitWDp), -2))
                    val childCells = mutableListOf<MtCell>()
                    if (showSubs) {
                        val childWs = ref.daughters.map {
                            mtBranchUnitWidthDp(open, it, depth + 1, laneW, MT_LANE_GAP)
                        }
                        val containerWDp = when (axis) {
                            MtAxis.HORIZONTAL -> childWs.sum() + MT_LANE_GAP * (childWs.size - 1)
                            MtAxis.VERTICAL -> childWs.maxOf { it }
                        }
                        val kids = noClip(LinearLayout(this).apply {
                            orientation = if (axis == MtAxis.HORIZONTAL) {
                                LinearLayout.HORIZONTAL
                            } else {
                                LinearLayout.VERTICAL
                            }
                            gravity = Gravity.CENTER_HORIZONTAL
                        }) as LinearLayout
                        b.subs.forEachIndexed { m, sb ->
                            val (childView, childCell) = buildBranch(sb, ref.daughters[m], depth + 1)
                            kids.addView(childView, LinearLayout.LayoutParams(dp(childWs[m]), -2).apply {
                                if (axis == MtAxis.HORIZONTAL) {
                                    if (m > 0) leftMargin = dp(MT_LANE_GAP)
                                } else {
                                    gravity = Gravity.CENTER_HORIZONTAL
                                    bottomMargin = dp(12)
                                }
                            })
                            childCells += childCell
                        }
                        unit.addView(kids, LinearLayout.LayoutParams(dp(containerWDp), -2).apply {
                            topMargin = dp(14)
                        })
                    }
                    return unit to MtCell(card, pm, unit, childCells, axis)
                }

                // Branches of a block: horizontal row, centred under the block.
                val row = noClip(LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_HORIZONTAL
                }) as LinearLayout
                s.branches.forEachIndexed { j, b ->
                    val ref = blockRef.daughters[j]
                    val (laneView, cell) = buildBranch(b, ref, 0)
                    row.addView(
                        laneView,
                        LinearLayout.LayoutParams(
                            dp(mtBranchUnitWidthDp(open, ref, 0, laneW, MT_LANE_GAP)), -2
                        ).apply { if (j > 0) leftMargin = dp(MT_LANE_GAP) }
                    )
                    laneCells.add(cell)
                }
                st.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(30) })
            }
            tree.addView(st, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(if (dens >= 2) 24 else 34) })
            geos.add(MtBlock(node, toggle, st, s.kind, laneCells))
        }
        canvas.layoutParams = FrameLayout.LayoutParams(designW[0], -2)
        canvas.root = root
        canvas.rootPm = rootPm
        canvas.geo = geos
        canvas.lineShape = treeLineShape.coerceIn(0, 3)
        canvas.lineStyle = treeLineStyle
        canvas.linePx = dp(treeLineDp).toFloat()
        canvas.dotFill = cardBg()
        canvas.lineColorOf = { k -> treeLineColor(k) }
        frame.requestLayout()
        canvas.invalidate()
    }
    mtRebuild = { rebuild() }

    frame.addView(canvas, FrameLayout.LayoutParams(designW[0], -2))
    scroll.addView(frame, FrameLayout.LayoutParams(-2, -2))
    rebuild()

    // toolbar
    val bar = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    bar.addView(detailAction("\u2212 Zoom") { applyZoom((if (mtZoom <= 0f) 1f else mtZoom) - 0.1f, true) })
    bar.addView(detailAction("+ Zoom") { applyZoom((if (mtZoom <= 0f) 1f else mtZoom) + 0.1f, true) })
    bar.addView(detailAction("Fit") { fit() })
    bar.addView(detailAction("Expand all") { mtExpandAll(mtOpen, rootRef); rebuild() })
    bar.addView(detailAction("Collapse all") { mtResetToDefault(mtOpen, rootRef); rebuild() })
    bar.addView(detailAction("Blocks only") { mtBlocksOnly(mtOpen, rootRef); rebuild() })
    bar.addView(detailAction("Clear map") {
        // Clears selection/map state only — no clinical or local path data is deleted.
        mtApplyClear(mtOpen)
        mtFor = MT_CLEARED_ID
        mtZoom = 0f
        mtRebuild = {}
        onClearMap()
    })
    (toolbarHost ?: container).addView(bar, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    (toolbarHost ?: container).addView(TextView(this).apply {
        text = "Tap a cell or its +/\u2212 circle: daughters open in detail, again hides daughters, again closes the detail. Pinch to zoom, drag to move."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    container.addView(scroll, LinearLayout.LayoutParams(-1, -2))
}

/** Builds one cell (header label + detail card when [detail]) into [card]. */
private fun MainActivity.buildCell(
    card: LinearLayout, b: MtBranch, c: Int, detail: Boolean, sub: Boolean,
    labSp: Float, bodySp: Float, indicator: String, onLabel: () -> Unit
) {
    val warnLine = warningColor()
    val tone = if (b.warn) warnLine else c
    val fill = when {
        b.warn -> blend(cardBg(), warnLine, if (dark) 0.20f else 0.14f)
        detail -> blend(cardBg(), tone, if (dark) 0.18f else 0.10f)
        sub -> blend(cardBg(), c, 0.07f)
        else -> cardBg()
    }
    val stroke = if (detail) tone else blend(lineColor(), tone, 0.65f)
    card.background = cellShape(fill, stroke)
    card.elevation = dp(1).toFloat()
    val padH = dp(cellPadH(12))
    val lb = TextView(this).apply {
        text = (if (b.warn) "\u26a0 " else "") + cleanDisplayText(b.label)
        textSize = ts(labSp)
        setTypeface(typeface, if (detail) Typeface.BOLD else Typeface.NORMAL)
        setTextColor(if (detail) tone else fg())
        minHeight = dp(if (treeCell == 4) 48 else 40)
        gravity = Gravity.CENTER
        setLineSpacing(0f, 1.12f)
        setPadding(padH, dp(if (treeCell == 4) 12 else 7), padH, dp(if (treeCell == 4) 12 else 7))
        isClickable = true
        contentDescription = (if (indicator == "+") "Expand " else "Collapse ") + b.label
        setOnClickListener { onLabel() }
    }
    card.addView(lb, LinearLayout.LayoutParams(-1, -2))
    if (detail) {
        card.addView(View(this).apply { setBackgroundColor(blend(lineColor(), tone, 0.45f)) }, LinearLayout.LayoutParams(-1, dp(1)))
        if (cleanDisplayText(b.body).isNotBlank()) {
            val body = TextView(this).apply {
                text = mtText(b.body, false)
                textSize = ts(bodySp)
                setTextColor(fg())
                setLineSpacing(0f, 1.28f)
                setPadding(padH, dp(8), padH, dp(5))
                movementMethod = LinkMovementMethod.getInstance()
                linksClickable = true
            }
            card.addView(body, LinearLayout.LayoutParams(-1, -2))
        }
        if (b.src.isNotBlank()) card.addView(TextView(this).apply {
            text = cleanDisplayText(b.src)
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(muted())
            setPadding(padH, 0, padH, dp(7))
        }, LinearLayout.LayoutParams(-2, -2))
    }
}

/** The scroll host above the tree: the page ScrollView that should keep the tapped step in place. */
private fun View.pageScroll(): ScrollView? {
    var p = parent
    while (p != null) { if (p is ScrollView) return p; p = (p as? View)?.parent }
    return null
}

/** Rebuilds, then scrolls so the stage the user touched stays where it was on screen. */
private fun MainActivity.pinAndRebuild(stageIdx: Int, anchor: View, rebuild: () -> Unit) {
    val sv = anchor.pageScroll()
    val yBefore = sv?.scrollY ?: 0
    rebuild()
    // vertical drift is small because only the touched stage changes height; keep the page position
    sv?.post { sv.scrollTo(sv.scrollX, yBefore) }
}
