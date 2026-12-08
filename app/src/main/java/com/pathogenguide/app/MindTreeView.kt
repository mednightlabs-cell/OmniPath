package com.pathogenguide.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ComposePathEffect
import android.graphics.CornerPathEffect
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathEffect
import android.graphics.Typeface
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
 * v38 Omni path mind tree — view layer. One vertical trunk of numbered stage medallions with
 * leaf-shaped cells to the left and right. Connectors are drawn by [MtCanvas] from the laid-out
 * cell geometry (curved arcs by default). The canvas is scaled by [MtZoomFrame] inside a
 * [MtScroll] (pinch / buttons to zoom, drag to pan, wide empty margin past every edge).
 * Theme Studio controls: cell shape, line shape/style/weight, colour mode, step colours, line colour.
 */

internal class MtCell(val card: View, val pm: View?, val subs: List<MtCell>)
internal class MtGeo(val node: View, val kind: String, val left: List<MtCell>, val right: List<MtCell>)

internal class MtCanvas(ctx: Context) : FrameLayout(ctx) {
    var geo: List<MtGeo> = emptyList()
        set(value) { field = value; anchorsDirty = true }
    var lineShape = 0          // corner style of the orthogonal wires: 0 curved · 1 soft · 2 sharp
    var lineStyle = 0          // 0 solid · 1 dashed · 2 dotted
    var linePx = 3f
    var dotFill = Color.WHITE
    var lineColorOf: (String) -> Int = { Color.GRAY }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // v40: absolute origins of every wired view, rebuilt once per layout pass instead of
    // walking the view tree on every draw. Identity-keyed: views are compared by reference.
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
            cell.pm?.let { anchors[it] = originOf(it) }
            cell.subs.forEach(::collect)
        }
        for (g in geo) {
            anchors[g.node] = originOf(g.node)
            for (side in 0..1) {
                for (cell in if (side == 0) g.left else g.right) collect(cell)
            }
        }
        anchorsDirty = false
    }

    private fun origin(v: View): FloatArray = anchors[v] ?: originOf(v).also { anchors[v] = it }

    private fun ax(v: View, fx: Float): Float = origin(v)[0] + v.width * fx
    private fun ay(v: View, fy: Float): Float = origin(v)[1] + v.height * fy

    fun invalidateAnchors() { anchorsDirty = true; invalidate() }

    private fun cornerRadius(): Float = when (lineShape) {
        0 -> linePx * 9f
        1 -> linePx * 3f
        else -> 0f
    }

    private fun effect(): PathEffect? {
        val r = cornerRadius()
        val corner = if (r > 0f) CornerPathEffect(r) else null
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

    override fun dispatchDraw(canvas: Canvas) {
        ensureAnchors()
        drawWires(canvas)
        super.dispatchDraw(canvas)
    }

    /**
     * Wires never share a stretch of line: the trunk is one straight spine; every branch leaves the
     * spine at its own height (below the previous branch's elbow) and runs horizontally to its cell;
     * sub-branches leave the +/− circle to a bus beside the sub column and take one stub each.
     * v40: reads cached anchors and reuses one Path — identical output, no per-frame allocation.
     */
    private fun drawWires(c: Canvas) {
        if (geo.isEmpty() || width == 0) return
        val gap = linePx * 1.5f
        for (i in geo.indices) {
            val g = geo[i]
            val col = lineColorOf(g.kind)
            val cx = ax(g.node, 0.5f)
            val cy = ay(g.node, 0.5f)
            val top = if (i == 0) cy - g.node.height / 2f - linePx * 4f else ay(geo[i - 1].node, 0.5f)
            wirePath.reset()
            wirePath.moveTo(cx, top)
            wirePath.lineTo(cx, cy)
            wire(c, wirePath, col, linePx)
            seed(c, cx, cy, col)
        }
        for (g in geo) {
            val col = lineColorOf(g.kind)
            val cx = ax(g.node, 0.5f)
            val nodeBottom = ay(g.node, 1f)
            for (side in 0..1) {
                val cells = if (side == 0) g.left else g.right
                val edge = if (side == 0) 1f else 0f
                var prevEnd = nodeBottom
                for (cell in cells) {
                    val ex = ax(cell.card, edge)
                    val ey = ay(cell.card, 0.5f)
                    val r = Math.max(0f, Math.min(linePx * 12f, ey - prevEnd - gap))
                    wirePath.reset()
                    wirePath.moveTo(cx, ey - r)
                    wirePath.lineTo(cx, ey)
                    wirePath.lineTo(ex, ey)
                    wire(c, wirePath, col, linePx)
                    seed(c, ex, ey, col)
                    prevEnd = ey + gap
                    drawCellSubs(c, cell, edge, col)
                }
            }
        }
    }

    private fun drawCellSubs(c: Canvas, cell: MtCell, edge: Float, col: Int) {
        val pm = cell.pm
        if (pm != null && cell.subs.isNotEmpty()) drawSubs(c, pm, cell.subs.map { it.card }, edge, col)
        cell.subs.forEach { drawCellSubs(c, it, edge, col) }
    }

    private fun drawSubs(c: Canvas, pm: View, subs: List<View>, edge: Float, col: Int) {
        val sx = ax(pm, 0.5f)
        val sy = ay(pm, 0.5f)
        val firstX = ax(subs[0], edge)
        val busX = firstX + (sx - firstX) * 0.42f
        var cy = sy
        val w = linePx * 0.8f
        wirePath.reset()
        wirePath.moveTo(sx, sy)
        wirePath.lineTo(busX, sy)
        for ((j, sub) in subs.withIndex()) {
            val ex = ax(sub, edge)
            val ey = ay(sub, 0.5f)
            if (j > 0) { wirePath.reset(); wirePath.moveTo(busX, cy) }
            wirePath.lineTo(busX, ey)
            wirePath.lineTo(ex, ey)
            wire(c, wirePath, col, w)
            seed(c, ex, ey, col)
            cy = ey
        }
        seed(c, sx, sy, col)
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

// ───────────── screen entry ─────────────

private val MT_DENS_CELL = intArrayOf(176, 166, 154, 142)
private val MT_DENS_SUB = intArrayOf(158, 150, 140, 130)
private val MT_DENS_NODE = intArrayOf(264, 264, 240, 224)

private fun noClip(g: ViewGroup): ViewGroup { g.clipChildren = false; g.clipToPadding = false; return g }

private fun MainActivity.cellShape(fill: Int, stroke: Int, left: Boolean, topOnly: Boolean = false): GradientDrawable {
    val big = cornerPx(18, containerCorner)
    val small = if (treeCell == 0) cornerPx(6, containerCorner) else big
    val r = if (topOnly) floatArrayOf(big, big, big, big, 0f, 0f, 0f, 0f)
    else if (left) floatArrayOf(big, big, big, big, small, small, big, big)
    else floatArrayOf(big, big, big, big, big, big, small, small)
    return GradientDrawable().apply {
        setColor(fill)
        if (stroke != Color.TRANSPARENT) setStroke(dp(Math.max(1, outlineDp)), stroke)
        cornerRadii = r
    }
}

private fun MainActivity.nodeShape(fill: Int, stroke: Int, odd: Boolean): GradientDrawable {
    val big = cornerPx(30, containerCorner)
    val small = if (treeCell == 0) cornerPx(8, containerCorner) else big
    val r = if (odd) floatArrayOf(big, big, big, big, big, big, small, small) else floatArrayOf(big, big, big, big, small, small, big, big)
    return GradientDrawable().apply {
        setColor(fill)
        setStroke(dp(Math.max(1, outlineDp)), stroke)
        cornerRadii = r
    }
}

private fun MainActivity.circle(fill: Int, ring: Int): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fill)
    setStroke(dp(2), ring)
}

/**
 * Builds the Omni path mind tree for [model] into [container] (the care-path host). State (open cells,
 * zoom) survives re-renders while the same condition stays open.
 */
internal fun MainActivity.renderMindTree(container: LinearLayout, model: PathModel, toolbarHost: LinearLayout? = null) {
    val stages = buildMindStagesCached(model)
    if (stages.isEmpty()) {
        container.addView(emptyCard("No mind map yet", "This condition has no care-path steps to draw. Switch to Full tree to add steps."),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        return
    }
    if (mtFor != model.e.id) { mtFor = model.e.id; mtOpen.clear(); mtZoom = 0f }

    val canvas = MtCanvas(this)
    canvas.contentDescription = "Omni path mind tree"   // v40: stable Espresso anchor (SearchSmokeTest)
    val frame = MtZoomFrame(this)
    lateinit var scroll: MtScroll
    var viewportW = 0
    val designW = intArrayOf(dp(620))

    fun clampZoom(z: Float) = z.coerceIn(0.3f, 1.8f)
    fun applyZoom(newZ: Float, keepCenter: Boolean) {
        val oldZ = if (mtZoom <= 0f) 1f else mtZoom
        val cx = (scroll.scrollX + scroll.width / 2f - frame.pan) / oldZ
        mtZoom = clampZoom(newZ)
        frame.zoom = mtZoom
        frame.requestLayout()
        if (keepCenter) scroll.post { scroll.scrollTo(Math.max(0, (frame.pan + cx * mtZoom - scroll.width / 2f).toInt()), 0) }
    }
    fun fit() {
        val w = if (scroll.width > 0) scroll.width else viewportW
        if (w <= 0) return
        mtZoom = clampZoom(w.toFloat() / designW[0])
        frame.zoom = mtZoom
        frame.requestLayout()
        scroll.post { scroll.scrollTo(Math.max(0, (frame.pan + (designW[0] * mtZoom - scroll.width) / 2f).toInt()), 0) }
    }

    scroll = MtScroll(this) { f -> applyZoom((if (mtZoom <= 0f) 1f else mtZoom) * f, true) }
    scroll.onMeasured = { w ->
        viewportW = w
        val pan = Math.max(dp(48), (w * 0.6f).toInt())
        if (frame.pan != pan) frame.pan = pan
        if (mtZoom <= 0f && w > 0) { mtZoom = clampZoom(w.toFloat() / designW[0]); frame.zoom = mtZoom; scroll.post { fit() } }
    }

    fun key(i: Int, side: String, j: Int) = "$i$side$j"

    fun rebuild() {
        val open = mtOpen
        val openN = open.count { !it.startsWith("t") && !it.startsWith("x") }
        val dens = if (openN <= 2) 0 else if (openN <= 6) 1 else if (openN <= 12) 2 else 3
        val cellW = MT_DENS_CELL[dens]
        val subW = MT_DENS_SUB[dens]
        val bodySp = floatArrayOf(13f, 12.4f, 11.8f, 11.2f)[dens]
        val labSp = floatArrayOf(13.5f, 12.8f, 12.2f, 11.6f)[dens]
        fun widthAtDepth(depth: Int) = when (depth) {
            0 -> cellW
            1 -> subW
            2 -> Math.max(124, subW - 12)
            else -> Math.max(112, subW - 24)
        }
        fun openDepth(b: MtBranch, k: String): Int =
            if (!open.contains("x$k") || b.subs.isEmpty()) 0
            else 1 + (b.subs.mapIndexed { m, sb -> openDepth(sb, k + "s" + m) }.maxOrNull() ?: 0)
        var loDepth = 0
        var roDepth = 0
        stages.forEachIndexed { i, s ->
            s.left.forEachIndexed { j, b -> loDepth = Math.max(loDepth, openDepth(b, key(i, "L", j))) }
            s.right.forEachIndexed { j, b -> roDepth = Math.max(roDepth, openDepth(b, key(i, "R", j))) }
        }
        fun sn(depth: Int): Int {
            var w = 150 + cellW + 17 + 26
            for (d in 1..depth) w += widthAtDepth(d) + 13
            return w
        }
        designW[0] = dp(2 * Math.max(sn(loDepth), sn(roDepth)))

        canvas.removeAllViews()
        val tree = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
        canvas.addView(tree, FrameLayout.LayoutParams(designW[0], -2))
        val geos = mutableListOf<MtGeo>()

        stages.forEachIndexed { i, s ->
            val c = treeColor(s.kind)
            val st = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
            val hidden = open.contains("t$i")

            // trunk medallion — the +/− circle sits BELOW the cell, not on top of it:
            // wrap is a vertical column (cell, then circle), so the circle can never
            // cover the timing chip at the bottom of the cell.
            val wrap = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
            val node = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(16), dp(12), dp(16), dp(12))
                background = nodeShape(blend(cardBg(), c, if (dark) 0.20f else 0.12f), blend(lineColor(), c, 0.82f), i % 2 == 0)
                elevation = dp(2).toFloat()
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
            wrap.addView(node, LinearLayout.LayoutParams(dp(MT_DENS_NODE[dens]), -2).apply { gravity = Gravity.CENTER_HORIZONTAL })
            val tg = TextView(this).apply {
                text = if (hidden) "+" else "\u2212"
                textSize = ts(TypeScale.SP_HEAD_SM)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (hidden) cardBg() else c)
                gravity = Gravity.CENTER
                background = circle(if (hidden) c else cardBg(), c)
                contentDescription = "Show or hide the branches of this step"
                setOnClickListener { toggleKey("t$i", i, scroll, { mtRebuild() }) }
            }
            // Circle hangs 6dp below the cell, centred — it is a sibling of the
            // cell now, not an overlay pinned to its bottom edge.
            wrap.addView(tg, LinearLayout.LayoutParams(dp(38), dp(38)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(6) })
            st.addView(wrap, LinearLayout.LayoutParams(-1, -2))

            val leftCells = mutableListOf<MtCell>()
            val rightCells = mutableListOf<MtCell>()
            if (!hidden) {
                val row = noClip(LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }) as LinearLayout
                for (side in listOf("L", "R")) {
                    val left = side == "L"
                    val list = if (left) s.left else s.right
                    val colv = noClip(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = if (left) Gravity.END else Gravity.START
                        if (left) setPadding(0, 0, dp(150), 0) else setPadding(dp(150), 0, 0, 0)
                    }) as LinearLayout
                    fun buildBranch(b: MtBranch, k: String, depth: Int): Pair<View, MtCell> {
                        val showSubs = open.contains("x$k") && b.subs.isNotEmpty()
                        val bw = noClip(LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }) as LinearLayout
                        val cellBox = noClip(FrameLayout(this)) as FrameLayout
                        val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                        val w = widthAtDepth(depth)
                        buildCell(
                            card, b, c, left, open.contains(k), depth > 0, w,
                            labSp - depth * 0.5f, bodySp - depth * 0.3f
                        ) { toggleKey(k, i, scroll, { mtRebuild() }) }
                        cellBox.addView(card, FrameLayout.LayoutParams(dp(w), -2).apply {
                            if (left) leftMargin = dp(17) else rightMargin = dp(17)
                        })
                        var pm: View? = null
                        if (b.subs.isNotEmpty()) {
                            pm = TextView(this).apply {
                                text = if (showSubs) "\u2212" else "+"
                                textSize = ts(TypeScale.SP_SUBHEAD_SM)
                                setTypeface(typeface, Typeface.BOLD)
                                setTextColor(Color.WHITE)
                                gravity = Gravity.CENTER
                                background = circle(
                                    if (showSubs) blend(Color.GRAY, c, 0.55f)
                                    else Color.rgb(if (dark) 102 else 141, if (dark) 115 else 154, if (dark) 106 else 144),
                                    cardBg()
                                )
                                contentDescription = "Show or hide sub-branches of ${b.label}"
                                setOnClickListener { toggleSubs("x$k", k, i, scroll, { mtRebuild() }) }
                            }
                            cellBox.addView(
                                pm,
                                FrameLayout.LayoutParams(dp(34), dp(34), Gravity.TOP or (if (left) Gravity.START else Gravity.END))
                                    .apply { topMargin = dp(1) }
                            )
                        }
                        val childCells = mutableListOf<MtCell>()
                        val sc = noClip(LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }) as LinearLayout
                        if (showSubs) {
                            b.subs.forEachIndexed { m, sb ->
                                val (childView, childCell) = buildBranch(sb, k + "s" + m, depth + 1)
                                sc.addView(childView, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = dp(9) })
                                childCells += childCell
                            }
                        }
                        if (left) {
                            if (showSubs) bw.addView(sc, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(13) })
                            bw.addView(cellBox, LinearLayout.LayoutParams(-2, -2))
                        } else {
                            bw.addView(cellBox, LinearLayout.LayoutParams(-2, -2))
                            if (showSubs) bw.addView(sc, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(13) })
                        }
                        return bw to MtCell(card, pm, childCells)
                    }
                    list.forEachIndexed { j, b ->
                        val (branchView, cell) = buildBranch(b, key(i, side, j), 0)
                        colv.addView(branchView, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = dp(11) })
                        (if (left) leftCells else rightCells).add(cell)
                    }
                    row.addView(colv, LinearLayout.LayoutParams(0, -2, 1f))
                }
                st.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(24) })
            }
            tree.addView(st, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(if (dens >= 2) 16 else 30) })
            geos.add(MtGeo(node, s.kind, leftCells, rightCells))
        }
        canvas.layoutParams = FrameLayout.LayoutParams(designW[0], -2)
        canvas.geo = geos
        canvas.lineShape = treeLineShape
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
    bar.addView(detailAction("Expand all") {
        mtOpen.clear()
        fun expandBranch(b: MtBranch, k: String) {
            mtOpen.add(k)
            if (b.subs.isNotEmpty()) {
                mtOpen.add("x$k")
                b.subs.forEachIndexed { m, sb -> expandBranch(sb, k + "s" + m) }
            }
        }
        stages.forEachIndexed { i, s ->
            listOf("L" to s.left, "R" to s.right).forEach { (sd, list) ->
                list.forEachIndexed { j, b -> expandBranch(b, key(i, sd, j)) }
            }
        }
        rebuild()
    })
    bar.addView(detailAction("Collapse all") { mtOpen.clear(); rebuild() })
    bar.addView(detailAction("Trunk only") { mtOpen.clear(); stages.indices.forEach { mtOpen.add("t$it") }; rebuild() })
    (toolbarHost ?: container).addView(bar, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    (toolbarHost ?: container).addView(TextView(this).apply {
        text = "Tap a name for its card, the circle for sub-branches. Pinch to zoom, drag to move."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    container.addView(scroll, LinearLayout.LayoutParams(-1, -2))
}

/** Builds one cell (header label + optional card) into [card]. */
private fun MainActivity.buildCell(
    card: LinearLayout, b: MtBranch, c: Int, left: Boolean, open: Boolean, sub: Boolean,
    widthDp: Int, labSp: Float, bodySp: Float, onLabel: () -> Unit
) {
    val warnLine = warningColor()
    val tone = if (b.warn) warnLine else c
    val fill = if (sub) blend(cardBg(), c, 0.07f) else cardBg()
    val stroke = if (open) tone else blend(lineColor(), tone, 0.65f)
    card.background = cellShape(if (b.warn) blend(cardBg(), warnLine, if (dark) 0.20f else 0.14f) else fill, stroke, left)
    card.elevation = dp(1).toFloat()
    val lb = TextView(this).apply {
        text = (if (b.warn) "\u26a0 " else "") + cleanDisplayText(b.label)
        textSize = ts(labSp)
        setTypeface(typeface, if (open) Typeface.BOLD else Typeface.NORMAL)
        setTextColor(if (open) cardBg() else fg())
        minHeight = dp(38)
        gravity = Gravity.CENTER_VERTICAL
        setLineSpacing(0f, 1.12f)
        setPadding(dp(12), dp(6), dp(12), dp(6))
        background = if (open) cellShape(tone, Color.TRANSPARENT, left, true) else null
        isClickable = true
        contentDescription = (if (open) "Close " else "Open ") + b.label
        setOnClickListener { onLabel() }
    }
    card.addView(lb, LinearLayout.LayoutParams(-1, -2))
    if (open) {
        card.addView(View(this).apply { setBackgroundColor(blend(lineColor(), tone, 0.45f)) }, LinearLayout.LayoutParams(-1, dp(1)))
        if (cleanDisplayText(b.body).isNotBlank()) {
        val body = TextView(this).apply {
            text = mtText(b.body, false)
            textSize = ts(bodySp)
            setTextColor(fg())
            setLineSpacing(0f, 1.28f)
            setPadding(dp(12), dp(8), dp(12), dp(5))
            movementMethod = LinkMovementMethod.getInstance()
            linksClickable = true
        }
        card.addView(body, LinearLayout.LayoutParams(-1, -2))
        }
        if (b.src.isNotBlank()) card.addView(TextView(this).apply {
            text = cleanDisplayText(b.src)
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(muted())
            setPadding(dp(11), 0, dp(11), dp(7))
        }, LinearLayout.LayoutParams(-2, -2))
    }
}

/** The scroll host above the tree: the page ScrollView that should keep the tapped step in place. */
private fun View.pageScroll(): ScrollView? {
    var p = parent
    while (p != null) { if (p is ScrollView) return p; p = (p as? View)?.parent }
    return null
}

private fun MainActivity.toggleKey(k: String, stageIdx: Int, anchor: View, rebuild: () -> Unit) {
    if (mtOpen.contains(k)) mtOpen.remove(k) else mtOpen.add(k)
    pinAndRebuild(stageIdx, anchor, rebuild)
}

private fun MainActivity.toggleSubs(xk: String, k: String, stageIdx: Int, anchor: View, rebuild: () -> Unit) {
    if (mtOpen.contains(xk)) {
        mtOpen.remove(xk)
        mtOpen.removeAll { it.startsWith(k + "s") || it.startsWith("x" + k + "s") }
    } else mtOpen.add(xk)
    pinAndRebuild(stageIdx, anchor, rebuild)
}

/** Rebuilds, then scrolls so the stage the user touched stays where it was on screen. */
private fun MainActivity.pinAndRebuild(stageIdx: Int, anchor: View, rebuild: () -> Unit) {
    val sv = anchor.pageScroll()
    val yBefore = sv?.scrollY ?: 0
    rebuild()
    // vertical drift is small because only the touched stage changes height; keep the page position
    sv?.post { sv.scrollTo(sv.scrollX, yBefore) }
}

