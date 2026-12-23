package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ReplacementSpan

/**
 * v40 Omni path mind tree — view-layer text rendering. Moved out of MindTreeModel.kt so the model
 * layer no longer imports android.graphics and can be unit-tested on the JVM.
 *
 * Markup: "⟦TYPE:id|label⟧" is a link (see linked()); "{{...}}" is content added to fill a
 * database gap and is drawn with a dotted underline until a clinician reviews it. The dotted
 * underline is a clinical-provenance marker — do not remove it.
 */

/** Draws one word (plus its trailing space) with a dotted underline: text added to fill a database gap. */
internal class DottedWordSpan(lineColor: Int, private val px: Float) : ReplacementSpan() {

    // v40: the paint and its dash effect are built once per span instead of once per draw() call.
    // draw() is on the render hot path; allocating there caused GC pauses on dense cards.
    private val underline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineColor
        style = Paint.Style.STROKE
        strokeWidth = px
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(px, px * 2.2f), 0f)
    }

    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int =
        Math.ceil(paint.measureText(text, start, end).toDouble()).toInt()

    override fun draw(
        canvas: Canvas, text: CharSequence, start: Int, end: Int,
        x: Float, top: Int, y: Int, bottom: Int, paint: Paint
    ) {
        canvas.drawText(text, start, end, x, y.toFloat(), paint)
        val w = paint.measureText(text, start, end)
        val yy = y + paint.fontMetrics.descent * 0.55f + px
        canvas.drawLine(x, yy, x + w, yy, underline)
    }
}

private val LINK_MARK = Regex("\u27e6[^|\u27e7]*\\|([^\u27e7]*)\u27e7")

/** Card text: links stay tappable, "{{added}}" segments (or the whole [raw] when [wholeAdded]) get dotted underlines. */
internal fun MainActivity.mtText(raw: String, wholeAdded: Boolean): CharSequence {
    val plainRaw = cleanDisplayText(raw.replace("<b>", "").replace("</b>", ""))
    val src = if (wholeAdded && !plainRaw.contains("{{")) "{{$plainRaw}}" else plainRaw
    val sb = SpannableStringBuilder()
    val dotColor = dottedColor()
    val dotPx = dp(1).toFloat().coerceAtLeast(1.5f)
    var i = 0
    while (i < src.length) {
        val o = src.indexOf("{{", i)
        if (o < 0) { sb.append(linked(src.substring(i))); break }
        sb.append(linked(src.substring(i, o)))
        var depth = 1
        var scan = o + 2
        var c = -1
        while (scan < src.length - 1) {
            when {
                src.startsWith("{{", scan) -> { depth++; scan += 2 }
                src.startsWith("}}", scan) -> {
                    depth--
                    if (depth == 0) { c = scan; break }
                    scan += 2
                }
                else -> scan++
            }
        }
        val end = if (c < 0) src.length else c
        val seg = cleanDisplayText(LINK_MARK.replace(src.substring(o + 2, end), "$1"))
        val start = sb.length
        sb.append(seg)
        Regex("\\S+\\s*").findAll(seg).forEach { m ->
            sb.setSpan(
                DottedWordSpan(dotColor, dotPx),
                start + m.range.first, start + m.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        i = if (c < 0) src.length else c + 2
    }
    return sb
}
