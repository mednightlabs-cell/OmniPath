package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*
import com.omnipath.app.features.presentation.PathwayLayout
import com.omnipath.app.features.presentation.PathwayPresentationEngine

import android.app.AlertDialog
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
import android.text.InputType
import android.text.method.LinkMovementMethod
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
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

    // Visible-clip culling (problem 10): with many cells opened this canvas is tens of
    // thousands of px in each dimension, beyond the hardware renderer's max
    // texture/clip size, and wires recorded for the full bounds abruptly stop
    // rasterising (cells survive as separate render nodes). Only segments near the
    // current clip are recorded, and scrolling re-records for the new viewport.
    private var clipL = 0f
    private var clipT = 0f
    private var clipR = 0f
    private var clipB = 0f
    private var cullMargin = 0f
    private val clipRect = Rect()
    private val scrollListener = ViewTreeObserver.OnScrollChangedListener { invalidate() }

    init { clipChildren = false; clipToPadding = false }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        viewTreeObserver.addOnScrollChangedListener(scrollListener)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnScrollChangedListener(scrollListener)
        super.onDetachedFromWindow()
    }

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

    // Cached: effect() runs per segment, and re-recording on scroll must not allocate
    // a fresh dash/corner effect for every visible wire.
    private var cachedEffect: PathEffect? = null
    private var cachedEffectKey = Int.MIN_VALUE

    private fun effect(): PathEffect? {
        val key = (lineShape * 31 + lineStyle) * 100003 + linePx.toBits()
        if (key == cachedEffectKey) return cachedEffect
        // Only the soft shape rounds its orthogonal corners; curved is a real cubic, not an effect.
        val corner = if (lineShape == 3) CornerPathEffect(linePx * 4f) else null
        val dash = when (lineStyle) {
            1 -> DashPathEffect(floatArrayOf(linePx * 3.2f, linePx * 2.2f), 0f)
            2 -> DashPathEffect(floatArrayOf(linePx * 0.1f, linePx * 2.6f), 0f)
            else -> null
        }
        cachedEffect = when {
            corner != null && dash != null -> ComposePathEffect(dash, corner)
            corner != null -> corner
            else -> dash
        }
        cachedEffectKey = key
        return cachedEffect
    }

    /** Whether segment (x1,y1)-(x2,y2) is near the clip being recorded for. */
    private fun visible(x1: Float, y1: Float, x2: Float, y2: Float): Boolean =
        mtSegmentVisible(x1, y1, x2, y2, clipL, clipT, clipR, clipB, cullMargin)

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
        if (!visible(x, y, x, y)) return
        p.style = Paint.Style.FILL
        p.color = dotFill
        c.drawCircle(x, y, linePx * 1.75f, p)
        p.color = color
        c.drawCircle(x, y, linePx * 1.25f, p)
    }

    /** One connector from (x1, y1) to (x2, y2) in the current line shape. Reuses [wirePath]. */
    private fun link(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, w: Float) {
        if (!visible(x1, y1, x2, y2)) return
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
        // Cull wires to the clip being recorded for (viewport-sized when hardware
        // accelerated, whole canvas when rendering the share bitmap), expanded so a
        // short scroll still has wires before the scroll re-record lands. An empty
        // clip means "unknown": fall back to the full bounds rather than no wires.
        if (canvas.getClipBounds(clipRect) && !clipRect.isEmpty) {
            clipL = clipRect.left.toFloat()
            clipT = clipRect.top.toFloat()
            clipR = clipRect.right.toFloat()
            clipB = clipRect.bottom.toFloat()
        } else {
            clipL = 0f
            clipT = 0f
            clipR = width.toFloat()
            clipB = height.toFloat()
        }
        cullMargin = maxOf(192f, (clipR - clipL) * 0.5f, (clipB - clipT) * 0.5f)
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
            if (visible(bx, by, bx, railY)) {
                wirePath.reset()
                wirePath.moveTo(bx, by)
                wirePath.lineTo(bx, railY)
                wire(c, wirePath, col, w)
            }
            // Rail in per-daughter segments, never one path spanning the whole row:
            // a single many-thousand-px path is exactly what the hardware renderer
            // drops/clips on a fully expanded map (problem 10), and segments cull
            // individually against the visible clip.
            for (k in 0 until kids.size - 1) {
                val x1 = ax(kids[k].card, 0.5f)
                val x2 = ax(kids[k + 1].card, 0.5f)
                if (!visible(x1, railY, x2, railY)) continue
                wirePath.reset()
                wirePath.moveTo(x1, railY)
                wirePath.lineTo(x2, railY)
                wire(c, wirePath, col, w)
            }
            for (kid in kids) {
                val kx = ax(kid.card, 0.5f)
                if (visible(kx, railY, kx, kidTop)) {
                    wirePath.reset()
                    wirePath.moveTo(kx, railY)
                    wirePath.lineTo(kx, kidTop)
                    wire(c, wirePath, col, w)
                }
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

/**
 * Scales its single child by [zoom] (layout size follows the scale) and keeps a [pan]
 * margin each side. The child's measured size is cached: a zoom-only change must not
 * re-measure the whole cell tree (the old per-move-event relayout was the pinch lag,
 * problem 8). The cache is refreshed whenever the child itself requests layout
 * (rebuild, design-width change), which is the only way its size can change.
 */
internal class MtZoomFrame(ctx: Context) : FrameLayout(ctx) {
    var zoom = 1f
    var pan = 0
    private var childW = 0
    private var childH = 0
    init { clipChildren = false; clipToPadding = false }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val c = getChildAt(0)
        if (c == null) { setMeasuredDimension(0, 0); return }
        if (c.isLayoutRequested || childW == 0) {
            measureChild(c, View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
            childW = c.measuredWidth
            childH = c.measuredHeight
        }
        c.pivotX = 0f
        c.pivotY = 0f
        c.scaleX = zoom
        c.scaleY = zoom
        setMeasuredDimension((childW * zoom).toInt() + 2 * pan, (childH * zoom).toInt())
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val c = getChildAt(0) ?: return
        c.layout(pan, 0, pan + childW, childH)
    }
}

/**
 * Horizontal pan host with pinch-to-zoom. Reports the gesture's focal point and span
 * (begin/move/end) so the map can zoom around the fingers with a transient transform
 * and commit layout once on release (problem 8) instead of relayout per move event.
 */
internal class MtScroll(
    ctx: Context,
    private val onPinchBegin: (focusX: Float, focusY: Float, span: Float) -> Unit,
    private val onPinchMove: (focusX: Float, focusY: Float, span: Float) -> Unit,
    private val onPinchEnd: () -> Unit
) : HorizontalScrollView(ctx) {
    private var pinching = false
    private val detector = ScaleGestureDetector(ctx, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(d: ScaleGestureDetector): Boolean {
            pinching = true
            parent?.requestDisallowInterceptTouchEvent(true)
            onPinchBegin(d.focusX, d.focusY, d.currentSpan)
            return true
        }

        override fun onScale(d: ScaleGestureDetector): Boolean {
            // Ignore jitter when the fingers are almost together: span ratios explode.
            if (d.currentSpan >= MIN_SPAN_PX) onPinchMove(d.focusX, d.focusY, d.currentSpan)
            return true
        }

        override fun onScaleEnd(d: ScaleGestureDetector) {
            // Keep consuming until every finger lifts (see onTouchEvent); the commit
            // itself happens now, while the transient transform is still on screen.
            onPinchEnd()
        }
    })
    var onMeasured: (Int) -> Unit = {}

    init {
        isHorizontalScrollBarEnabled = false
        clipChildren = false
        // Double-tap-and-drag quick scale fights cell taps; pinch only.
        detector.isQuickScaleEnabled = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        onMeasured(View.MeasureSpec.getSize(widthMeasureSpec))
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        detector.onTouchEvent(ev)
        if (pinching || detector.isInProgress || ev.pointerCount > 1) {
            parent?.requestDisallowInterceptTouchEvent(true)
            return true
        }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        val wasPinching = pinching
        detector.onTouchEvent(ev)
        if (pinching) {
            if (!wasPinching) {
                // Scale just began while this scroller was already dragging: cancel
                // its own scroll state so it cannot fight the pinch transform.
                val cancel = MotionEvent.obtain(ev)
                cancel.action = MotionEvent.ACTION_CANCEL
                super.onTouchEvent(cancel)
                cancel.recycle()
            }
            if (ev.actionMasked == MotionEvent.ACTION_UP ||
                ev.actionMasked == MotionEvent.ACTION_CANCEL
            ) {
                pinching = false
            }
            // Consume the whole gesture, including the one-finger tail after a
            // finger lifts: handing that finger to the scroller mid-stream (it never
            // saw the down event) is what made the map jump on release.
            return true
        }
        if (ev.pointerCount > 1) return true
        return super.onTouchEvent(ev)
    }

    private companion object {
        const val MIN_SPAN_PX = 48f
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
 * Loading elements for the map (v56 problem 9): shown from the moment a condition is
 * picked until its tree is built, instead of a bare text line / blank host. A spinner
 * plus a pulsing skeleton in the tree's own shape (root cell, spine, block cells —
 * see MT_LOADING_* in MindTreeInteraction.kt) so the screen reads as "the map is
 * coming" and the layout barely moves when it lands. The pulse stops as soon as the
 * placeholder leaves the window (the real map replaces it).
 */
internal fun MainActivity.mapLoadingPlaceholder(conditionName: String?): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        tag = "mapLoadingPlaceholder"
        contentDescription = mtLoadingLabel(conditionName)
        setPadding(dp(16), dp(18), dp(16), dp(24))
    }
    col.addView(ProgressBar(this).apply {
        isIndeterminate = true
        indeterminateTintList = android.content.res.ColorStateList.valueOf(primary())
    }, LinearLayout.LayoutParams(dp(36), dp(36)))
    col.addView(TextView(this).apply {
        text = mtLoadingLabel(conditionName) + "\u2026"
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        gravity = Gravity.CENTER
        setPadding(0, dp(12), 0, dp(18))
    }, LinearLayout.LayoutParams(-1, -2))

    fun skeletonCell(fraction: Float, heightDp: Int, fill: Int): View {
        // Width is a fraction of the host: a weighted row (spacer : cell : spacer)
        // keeps the fraction exact at any screen width without measuring first.
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val side = (1f - fraction) / 2f
        row.addView(View(this), LinearLayout.LayoutParams(0, 1, side))
        row.addView(View(this).apply {
            background = rounded(fill, blend(lineColor(), primary(), 0.35f), 18)
        }, LinearLayout.LayoutParams(0, dp(heightDp), fraction))
        row.addView(View(this), LinearLayout.LayoutParams(0, 1, side))
        return row
    }
    fun spine(): View = View(this).apply {
        setBackgroundColor(blend(lineColor(), primary(), 0.45f))
        layoutParams = LinearLayout.LayoutParams(dp(3), dp(26)).apply { gravity = Gravity.CENTER_HORIZONTAL }
    }

    val skeleton = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    skeleton.addView(skeletonCell(MT_LOADING_ROOT_FRACTION, 64, blend(surfaceSoft(), primary(), 0.22f)),
        LinearLayout.LayoutParams(-1, -2))
    MT_LOADING_BLOCK_FRACTIONS.forEach { fraction ->
        skeleton.addView(spine())
        skeleton.addView(skeletonCell(fraction, 52, blend(surfaceSoft(), primary(), 0.10f)),
            LinearLayout.LayoutParams(-1, -2))
    }
    col.addView(skeleton, LinearLayout.LayoutParams(-1, -2))

    // Gentle pulse while attached; the loop re-checks attachment each cycle, so
    // replacing the placeholder with the real map ends it without a handle to cancel.
    fun pulse(to: Float) {
        if (!skeleton.isAttachedToWindow) return
        skeleton.animate().alpha(to).setDuration(650).withEndAction {
            pulse(if (to < 1f) 1f else 0.45f)
        }.start()
    }
    skeleton.post { pulse(0.45f) }
    return col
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
    // Presentation layer: the mind tree is the MIND_MAP layout; chain/graph
    // resolve here too once their investigation-data timing gate lifts.
    val presentation = PathwayPresentationEngine.resolve(PathwayLayout.MIND_MAP)
    check(presentation.layout == PathwayLayout.MIND_MAP) { "mind tree requires the MIND_MAP layout" }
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
    //
    // Pinch (problem 8): during the gesture only the canvas scale/translation change
    // (render-node transform, no relayout, no scroll correction lagging behind in
    // post{}); the focal content point stays under the fingers via MtPinchZoom.
    // Layout size + scroll offsets commit once on release, in a pre-draw callback so
    // the corrected scroll is in place before the first frame at the new size —
    // committing reproduces the transient position exactly, so nothing jumps.
    var pinch: MtPinchZoom? = null
    var pinchTransform: MtZoomTransform? = null

    fun commitZoom(t: MtZoomTransform) {
        mtZoom = t.zoom
        frame.zoom = t.zoom
        canvas.translationX = 0f
        canvas.translationY = 0f
        canvas.scaleX = t.zoom
        canvas.scaleY = t.zoom
        frame.requestLayout()
        // Zooming out reveals canvas beyond the wires recorded for the old clip;
        // re-record for the new viewport even if the scroll offsets do not change.
        canvas.invalidate()
        val page = scroll.pageScroll()
        val pageY = (page?.scrollY ?: 0) + t.pageScrollDeltaY
        if (scroll.isAttachedToWindow) {
            val observer = scroll.viewTreeObserver
            observer.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (observer.isAlive) observer.removeOnPreDrawListener(this)
                    scroll.scrollTo(t.scrollX, 0)
                    if (page != null && t.pageScrollDeltaY != 0) {
                        page.scrollTo(page.scrollX, Math.max(0, pageY))
                    }
                    return true
                }
            })
        } else {
            scroll.post { scroll.scrollTo(t.scrollX, 0) }
        }
    }

    /** Button zoom: same focal maths, anchored at the viewport centre, committed at once. */
    fun applyZoom(newZ: Float) {
        val oldZ = if (mtZoom <= 0f) 1f else mtZoom
        val session = MtPinchZoom(oldZ, scroll.scrollX, frame.pan, scroll.width / 2f, 0f, 1f)
        commitZoom(session.update(scroll.width / 2f, 0f, mtClampZoom(newZ) / oldZ))
    }
    fun fit() {
        val w = if (scroll.width > 0) scroll.width else viewportW
        if (w <= 0) return
        val z = mtFitZoom(w, designW[0])
        val targetX = Math.max(0, Math.round(frame.pan + (designW[0] * z - w) / 2f))
        commitZoom(MtZoomTransform(z, 0f, 0f, targetX, 0))
    }

    scroll = MtScroll(this,
        onPinchBegin = { fx, fy, span ->
            val session = MtPinchZoom(
                if (mtZoom <= 0f) 1f else mtZoom, scroll.scrollX, frame.pan, fx, fy, span
            )
            pinch = session
            pinchTransform = session.update(fx, fy, span)
        },
        onPinchMove = { fx, fy, span ->
            pinch?.let { session ->
                val t = session.update(fx, fy, span)
                pinchTransform = t
                mtZoom = t.zoom
                canvas.pivotX = 0f
                canvas.pivotY = 0f
                canvas.scaleX = t.zoom
                canvas.scaleY = t.zoom
                canvas.translationX = t.translationX
                canvas.translationY = t.translationY
            }
        },
        onPinchEnd = {
            val t = pinchTransform
            pinch = null
            pinchTransform = null
            if (t != null) commitZoom(t)
        }
    )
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

    // Phase 4 fix (3): stage subtrees whose open-state signature is unchanged are
    // reused across rebuilds instead of re-inflating every cell on each tap.
    // Signature covers the stage's open keys plus density/theme inputs that
    // change cell size or colour; geometry (MtBlock) is cached with the view.
    val stageCache = HashMap<Int, Triple<String, View, MtBlock>>()
    // Task 23 find-in-map: highlighted node key + last-built cell view per key.
    // The registry is not cleared on rebuild: cached stages keep their views,
    // and a jump forces its stage to rebuild (highlight is in the signature),
    // so the target view registered here is the attached one.
    var highlightKey: String? = null
    val cellViews = HashMap<String, View>()
    var rootCache: Pair<String, Triple<View, View, View>>? = null
    fun subtreeKeys(ref: MtNodeRef): List<String> =
        listOf(ref.key) + ref.daughters.flatMap { subtreeKeys(it) }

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
        val rootSig = "${rootFlags.detail}|${rootFlags.daughters}|$dark|$treeCell|${highlightKey == rootRef.key}"
        lateinit var root: View
        lateinit var rootPm: View
        val cachedRoot = rootCache?.takeIf { it.first == rootSig }
        if (cachedRoot != null) {
            val (rootWrap, cachedCell, cachedPm) = cachedRoot.second
            (rootWrap.parent as? ViewGroup)?.removeView(rootWrap)
            root = cachedCell
            rootPm = cachedPm
            tree.addView(rootWrap, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(if (rootFlags.daughters) 26 else 10)
            })
        } else {
        val rootInd = mtIndicator(rootFlags, rootRef.hasDaughters)
        val rootFill = if (highlightKey == rootRef.key) blend(primary(), fg(), 0.22f) else primary()
        val rootWrap = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
        root = LinearLayout(this).apply {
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
        rootPm = TextView(this).apply {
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
        rootCache = rootSig to Triple(rootWrap, root, rootPm)
        }

        cellViews[rootRef.key] = root
        if (rootFlags.daughters) stages.forEachIndexed { i, s ->
            val c = treeColor(s.kind)
            val blockRef = rootRef.daughters[i]
            val stageSig = "$dens|$dark|$treeCell|$highlightKey|" +
                subtreeKeys(blockRef).filter { open.contains(it) }.joinToString(",")
            val cachedStage = stageCache[i]?.takeIf { it.first == stageSig }
            if (cachedStage != null) {
                (cachedStage.second.parent as? ViewGroup)?.removeView(cachedStage.second)
                tree.addView(cachedStage.second, LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(if (dens >= 2) 24 else 34)
                })
                geos.add(cachedStage.third)
                return@forEachIndexed
            }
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
                background = if (highlightKey == blockRef.key)
                    cellShape(blend(cardBg(), primary(), 0.28f), primary(), 20)
                else cellShape(blend(cardBg(), c, if (dark) 0.20f else 0.12f), blend(lineColor(), c, 0.82f), 20)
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
            cellViews[blockRef.key] = node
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
                        labSp - depth * 0.5f, bodySp - depth * 0.3f, ind,
                        highlighted = highlightKey == ref.key
                    ) { tapNode(ref, i) }
                    cellViews[ref.key] = card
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
            val block = MtBlock(node, toggle, st, s.kind, laneCells)
            geos.add(block)
            stageCache[i] = Triple(stageSig, st, block)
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

    // Task 23: find a node inside this map and jump to it — reveal its
    // ancestors, highlight the cell, then scroll both axes so it is on screen.
    fun jumpToHit(hit: MtSearchHit) {
        mtRevealHit(mtOpen, hit)
        highlightKey = hit.key
        rebuild()
        val target = cellViews[hit.key] ?: return
        target.post {
            val tLoc = IntArray(2); target.getLocationOnScreen(tLoc)
            val sLoc = IntArray(2); scroll.getLocationOnScreen(sLoc)
            scroll.smoothScrollTo(
                Math.max(0, scroll.scrollX + (tLoc[0] - sLoc[0]) - scroll.width / 3), 0
            )
            val page = scroll.pageScroll()
            if (page != null) {
                val pLoc = IntArray(2); page.getLocationOnScreen(pLoc)
                page.smoothScrollTo(
                    page.scrollX,
                    Math.max(0, page.scrollY + (tLoc[1] - pLoc[1]) - page.height / 3)
                )
            }
        }
    }

    fun showFindInMap() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        val input = EditText(this).apply {
            isSingleLine = true
            hint = "Search this map\u2026"
            contentDescription = "Search this map"
            inputType = InputType.TYPE_CLASS_TEXT
            textSize = ts(TypeScale.SP_UI)
            setTextColor(fg())
            setHintTextColor(muted())
        }
        box.addView(input, LinearLayout.LayoutParams(-1, -2))
        val status = TextView(this).apply {
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(muted())
            setPadding(0, dp(8), 0, dp(4))
        }
        box.addView(status, LinearLayout.LayoutParams(-1, -2))
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val resultsScroll = ScrollView(this).apply { addView(results) }
        box.addView(resultsScroll, LinearLayout.LayoutParams(-1, dp(320)))
        lateinit var dialog: AlertDialog
        fun update() {
            val q = input.text.toString()
            results.removeAllViews()
            if (q.trim().length < 2) {
                status.text = "Type at least 2 characters to search this map."
                return
            }
            val hits = mtSearchStages(model.e.id, stages, q)
            status.text = when {
                hits.isEmpty() -> "No matches in this map."
                hits.size >= MT_SEARCH_MAX_HITS ->
                    "Showing first ${MT_SEARCH_MAX_HITS} matches \u2014 refine the search."
                hits.size == 1 -> "1 match"
                else -> "${hits.size} matches"
            }
            for (hit in hits) {
                results.addView(TextView(this).apply {
                    text = if (hit.path.isEmpty()) hit.label
                        else hit.label + "\n" + hit.path.joinToString(" \u203a ")
                    textSize = ts(TypeScale.SP_BODY)
                    setTextColor(fg())
                    setLineSpacing(0f, 1.2f)
                    setPadding(dp(10), dp(10), dp(10), dp(10))
                    isClickable = true
                    contentDescription = "Jump to " + hit.label
                    setOnClickListener { dialog.dismiss(); jumpToHit(hit) }
                }, LinearLayout.LayoutParams(-1, -2))
            }
        }
        input.addTextChangedListener(SimpleTextWatcher { update() })
        update()
        dialog = AlertDialog.Builder(this)
            .setTitle("Find in this map")
            .setView(box)
            .setNegativeButton("Close", null)
            .create()
        dialog.show()
        input.requestFocus()
    }

    // toolbar
    val bar = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    bar.addView(detailAction("Find in map") { showFindInMap() })
    // Multiplicative steps: an absolute 0.1 step doubles a fit-zoomed map but barely
    // moves a zoomed-in one.
    bar.addView(detailAction("\u2212 Zoom") { applyZoom((if (mtZoom <= 0f) 1f else mtZoom) / 1.25f) })
    bar.addView(detailAction("+ Zoom") { applyZoom((if (mtZoom <= 0f) 1f else mtZoom) * 1.25f) })
    bar.addView(detailAction("Fit") { fit() })
    lateinit var shareBtn: View
    shareBtn = detailAction("Share map") {
        val popup = PopupMenu(this, shareBtn)
        popup.menu.add(0, 1, 0, "Interactive HTML")
        popup.menu.add(0, 2, 1, "Image (PNG)")
        popup.menu.add(0, 3, 2, "Text outline")
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> shareMindMapHtml(model.e.name, stages)
                2 -> shareMindMapImage(model.e.name, canvas, bg())
                3 -> shareMindMapOutline(model.e.name, stages)
            }
            true
        }
        popup.show()
    }
    bar.addView(shareBtn)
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
        text = "Tap a cell or its +/\u2212 circle: daughters open in detail, again hides daughters, again closes the detail. Pinch to zoom, drag to move. Find in map searches this map and jumps to a node."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    container.addView(scroll, LinearLayout.LayoutParams(-1, -2))
}

/** Builds one cell (header label + detail card when [detail]) into [card]. */
private fun MainActivity.buildCell(
    card: LinearLayout, b: MtBranch, c: Int, detail: Boolean, sub: Boolean,
    labSp: Float, bodySp: Float, indicator: String, highlighted: Boolean = false,
    onLabel: () -> Unit
) {
    val warnLine = warningColor()
    val tone = if (b.warn) warnLine else c
    val fill = when {
        highlighted -> blend(cardBg(), primary(), 0.28f)
        b.warn -> blend(cardBg(), warnLine, if (dark) 0.20f else 0.14f)
        detail -> blend(cardBg(), tone, if (dark) 0.18f else 0.10f)
        sub -> blend(cardBg(), c, 0.07f)
        else -> cardBg()
    }
    val stroke = when {
        highlighted -> primary()
        detail -> tone
        else -> blend(lineColor(), tone, 0.65f)
    }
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
    // Own-step stored confidence chip (demo lane slice 1); no score, no chip.
    b.confidence?.let { confidence ->
        card.addView(TextView(this).apply {
            text = mtConfidenceLabel(confidence)
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(tone)
            gravity = Gravity.CENTER
            background = cellShape(blend(cardBg(), tone, if (dark) 0.22f else 0.12f), blend(lineColor(), tone, 0.65f), 999)
            setPadding(dp(8), dp(2), dp(8), dp(2))
            contentDescription = mtConfidenceLabel(confidence)
        }, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(7)
        })
    }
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
