package com.pathogenguide.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import kotlin.math.min

/**
 * The small toolbar emblem, drawn with Canvas instead of the solid launcher image so
 * its colours follow the applied theme: the rounded-rect background follows the theme
 * background colouring, the four fins take the accent (highlight) colour, and the
 * outer arcs and hub take the primary colour. Geometry is a simplified version of
 * the splash emblem in OmniSplashView (four pointed fins around a hub, broken outer
 * ring, compass pin), readable at toolbar size. The launcher icon is unchanged.
 * Colours are supplied by the caller from the current palette; assigning new ones
 * redraws, though a theme change rebuilds the toolbar anyway.
 */
internal class EmblemView(
    context: Context,
    initialBackgroundColor: Int,
    initialAccentColor: Int,
    initialPrimaryColor: Int,
    initialStrokeColor: Int
) : View(context) {

    var emblemBackgroundColor: Int = initialBackgroundColor
        set(value) { field = value; invalidate() }
    var accentColor: Int = initialAccentColor
        set(value) { field = value; invalidate() }
    var primaryColor: Int = initialPrimaryColor
        set(value) { field = value; invalidate() }
    var strokeColor: Int = initialStrokeColor
        set(value) { field = value; invalidate() }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()
    private val arcRect = RectF()
    private val fin = Path()

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val s = min(w, h)
        val cx = w / 2f
        val cy = h / 2f

        // Background: rounded rect in the theme background colouring, thin themed edge.
        rect.set(s * 0.012f, s * 0.012f, w - s * 0.012f, h - s * 0.012f)
        val corner = s * 0.31f
        fill.color = emblemBackgroundColor
        canvas.drawRoundRect(rect, corner, corner, fill)
        stroke.color = strokeColor
        stroke.strokeWidth = s * 0.024f
        canvas.drawRoundRect(rect, corner, corner, stroke)

        // Outer broken ring: one arc per quadrant, gaps where the fins point.
        val arcRadius = s * 0.375f
        arcRect.set(cx - arcRadius, cy - arcRadius, cx + arcRadius, cy + arcRadius)
        stroke.color = primaryColor
        stroke.strokeWidth = s * 0.052f
        for (quadrant in 0 until 4) {
            canvas.drawArc(arcRect, quadrant * 90f + 12f, 66f, false, stroke)
        }

        // Four pointed fins (N/E/S/W) in the accent highlight colour.
        fill.color = accentColor
        for (quarter in 0 until 4) {
            canvas.save()
            canvas.rotate(quarter * 90f, cx, cy)
            fin.reset()
            fin.moveTo(cx, cy - s * 0.355f)
            fin.quadTo(cx + s * 0.135f, cy - s * 0.185f, cx + s * 0.058f, cy - s * 0.045f)
            fin.quadTo(cx, cy - s * 0.085f, cx - s * 0.058f, cy - s * 0.045f)
            fin.quadTo(cx - s * 0.135f, cy - s * 0.185f, cx, cy - s * 0.355f)
            fin.close()
            canvas.drawPath(fin, fill)
            canvas.restore()
        }

        // Hub in the primary colour, with the splash's compass pin picked out in the
        // background colour so it reads as a cut through the hub.
        fill.color = primaryColor
        canvas.drawCircle(cx, cy, s * 0.088f, fill)
        stroke.color = emblemBackgroundColor
        stroke.strokeWidth = s * 0.032f
        canvas.drawLine(cx - s * 0.045f, cy + s * 0.045f, cx + s * 0.055f, cy - s * 0.055f, stroke)
        fill.color = emblemBackgroundColor
        canvas.drawCircle(cx, cy, s * 0.030f, fill)
    }
}
