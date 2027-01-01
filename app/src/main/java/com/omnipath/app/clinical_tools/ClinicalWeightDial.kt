package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.ui.*

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

// Patient-weight dial for the dose calculator (Ahmed note, 2027-01-01).
//
// Turning the dial moves the standard weight number in 0.1 kg steps — every
// decimal 0.1–0.9 is reachable, not just 0.5. Rotation is accumulated and
// released one step at a time at a controlled rate, so a fast turn cannot
// make the number jump or flicker, and at 0.0 the value rests instead of
// shaking. The typed weight field stays available and stays in sync.
//
// Flat colours from the shared palette only, no gradients and no new easing,
// per the Intended Release Demo v3 direction.

/** Degrees of turn that make one 0.1 kg step. One full turn is 3.0 kg. */
internal const val WEIGHT_DIAL_DEGREES_PER_STEP = 12f

/** Minimum time between two released steps: the steady, controlled rate. */
internal const val WEIGHT_DIAL_STEP_INTERVAL_MS = 60L

/** Most rotation kept waiting to drain; beyond this a fast spin is discarded. */
internal const val WEIGHT_DIAL_MAX_PENDING_STEPS = 10

/** Dial range in tenths of a kilogram: 0.0–300.0 kg. Typing is not capped. */
internal const val WEIGHT_DIAL_MAX_TENTHS = 3000

/** The standard number for a dial value, e.g. 123 tenths -> "12.3". */
internal fun weightDialText(tenths: Int): String {
    val t = tenths.coerceIn(0, WEIGHT_DIAL_MAX_TENTHS)
    return "${t / 10}.${t % 10}"
}

/** Dial value for a typed kilogram weight, snapped to the nearest 0.1. */
internal fun weightDialTenthsFromKg(kg: Double?): Int =
    if (kg == null || kg.isNaN() || kg.isInfinite()) 0
    else (kg * 10).roundToInt().coerceIn(0, WEIGHT_DIAL_MAX_TENTHS)

/**
 * Dial value for a typed gram weight, snapped to the nearest 0.1 kg, so a
 * weight typed in grams (e.g. 3500 g) seeds the dial at 3.5 kg and the first
 * dial step moves from there instead of overwriting it.
 */
internal fun weightDialTenthsFromGrams(grams: Double?): Int =
    if (grams == null || grams.isNaN() || grams.isInfinite()) 0
    else (grams / 100).roundToInt().coerceIn(0, WEIGHT_DIAL_MAX_TENTHS)

/**
 * Weight text to show after the kg/g selector changes, or null to leave the
 * field as it is. When the dial itself forced the selector back to kg, the
 * field already holds the dial's kilogram value, so converting it again
 * (treating it as grams) would corrupt it — that change is not converted.
 * A manual unit switch still re-expresses the typed number.
 */
internal fun convertedWeightOnUnitChange(
    value: Double?,
    fromUnit: String,
    toUnit: String,
    dialForcedKg: Boolean
): Double? =
    if (dialForcedKg) null else value?.let { convertMeasuredUnit(it, fromUnit, toUnit) }

/**
 * Pure turn-to-value logic for the weight dial, kept free of Android views so
 * the step sequence and the rate behaviour are unit-testable.
 *
 * Rotation accumulates; at most one 0.1 step is released per
 * [WEIGHT_DIAL_STEP_INTERVAL_MS], however fast the dial is turned. Waiting
 * rotation is capped, so releasing a fast spin drains steadily for a bounded
 * time instead of bursting. At either end of the range, rotation past the end
 * is discarded, so 0.0 rests rather than flickering.
 */
internal class WeightDialController(initialTenths: Int = 0) {

    var tenths: Int = initialTenths.coerceIn(0, WEIGHT_DIAL_MAX_TENTHS)
        private set

    private var accumulatedDegrees = 0f
    private var lastStepMs = Long.MIN_VALUE / 2

    /** True while accumulated rotation still holds at least one whole step. */
    val hasPendingStep: Boolean
        get() = abs(accumulatedDegrees) >= WEIGHT_DIAL_DEGREES_PER_STEP &&
            !atEndInDirection(accumulatedDegrees.sign.toInt())

    /** Set the value directly (typed weight sync); waiting rotation is dropped. */
    fun setTenths(value: Int) {
        tenths = value.coerceIn(0, WEIGHT_DIAL_MAX_TENTHS)
        accumulatedDegrees = 0f
    }

    /** Feed one turn movement; returns the value after any step it releases. */
    fun onRotation(deltaDegrees: Float, nowMs: Long): Int {
        if (!deltaDegrees.isNaN() && !deltaDegrees.isInfinite()) {
            val cap = WEIGHT_DIAL_DEGREES_PER_STEP * WEIGHT_DIAL_MAX_PENDING_STEPS
            accumulatedDegrees = (accumulatedDegrees + deltaDegrees).coerceIn(-cap, cap)
        }
        return poll(nowMs)
    }

    /** Release one waiting step if the controlled interval has elapsed. */
    fun poll(nowMs: Long): Int {
        if (abs(accumulatedDegrees) < WEIGHT_DIAL_DEGREES_PER_STEP) return tenths
        val direction = accumulatedDegrees.sign.toInt()
        if (atEndInDirection(direction)) {
            // Rest at the end (notably 0.0): discard, never oscillate.
            accumulatedDegrees = 0f
            return tenths
        }
        if (nowMs - lastStepMs < WEIGHT_DIAL_STEP_INTERVAL_MS) return tenths
        tenths += direction
        accumulatedDegrees -= direction * WEIGHT_DIAL_DEGREES_PER_STEP
        lastStepMs = nowMs
        return tenths
    }

    private fun atEndInDirection(direction: Int): Boolean =
        (direction < 0 && tenths <= 0) || (direction > 0 && tenths >= WEIGHT_DIAL_MAX_TENTHS)
}

/**
 * The dial itself: a flat disc with tick marks and an indicator; the standard
 * number in the centre changes as it turns. Dragging around the centre feeds
 * rotation into [WeightDialController]; waiting steps keep draining at the
 * controlled rate after the finger lifts.
 */
internal class WeightDialView(
    context: android.content.Context,
    private val faceColor: Int,
    private val ringColor: Int,
    private val tickColor: Int,
    private val indicatorColor: Int,
    private val textColor: Int,
    private val mutedColor: Int,
    private val densityScale: Float,
    private val onTenthsChanged: (Int) -> Unit
) : View(context) {

    private val controller = WeightDialController()
    private var lastAngleDegrees: Float? = null
    private var ticking = false

    val tenths: Int get() = controller.tenths

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = faceColor
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = ringColor
        strokeWidth = 1.5f * densityScale
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = tickColor
        strokeCap = Paint.Cap.ROUND
    }
    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = indicatorColor
    }
    private val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val drainTick = object : Runnable {
        override fun run() {
            val before = controller.tenths
            val after = controller.poll(SystemClock.uptimeMillis())
            if (after != before) publish()
            if (controller.hasPendingStep) {
                postDelayed(this, WEIGHT_DIAL_STEP_INTERVAL_MS)
            } else {
                ticking = false
            }
        }
    }

    init {
        isFocusable = true
        updateDescription()
    }

    /** Sync from the typed field without firing the change callback. */
    fun setTenths(value: Int) {
        // Always reach the controller, even for the same value: a typed
        // weight must drop any waiting rotation, or a pending drain could
        // overwrite the value just typed. Only the redraw is skipped.
        val changed = controller.tenths != value
        controller.setTenths(value)
        if (changed) {
            updateDescription()
            invalidate()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = (132 * densityScale).toInt()
        setMeasuredDimension(
            resolveSize(size, widthMeasureSpec),
            resolveSize(size, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) / 2f - 2f * densityScale
        canvas.drawCircle(cx, cy, radius, facePaint)
        canvas.drawCircle(cx, cy, radius, ringPaint)

        // Tick marks: one per 0.1 step position around the disc, longer each
        // 0.5. Flat single colour, no grading.
        for (i in 0 until 30) {
            val angle = Math.toRadians((i * WEIGHT_DIAL_DEGREES_PER_STEP - 90f).toDouble())
            val long = i % 5 == 0
            val inner = radius - (if (long) 13f else 8f) * densityScale
            val outer = radius - 4f * densityScale
            tickPaint.strokeWidth = (if (long) 2.2f else 1.4f) * densityScale
            canvas.drawLine(
                cx + (inner * cos(angle)).toFloat(),
                cy + (inner * sin(angle)).toFloat(),
                cx + (outer * cos(angle)).toFloat(),
                cy + (outer * sin(angle)).toFloat(),
                tickPaint
            )
        }

        // Indicator follows the value: one step of value, one tick of turn.
        val indicatorAngle = Math.toRadians(
            (controller.tenths * WEIGHT_DIAL_DEGREES_PER_STEP - 90f).toDouble()
        )
        val dotDistance = radius - 20f * densityScale
        canvas.drawCircle(
            cx + (dotDistance * cos(indicatorAngle)).toFloat(),
            cy + (dotDistance * sin(indicatorAngle)).toFloat(),
            5f * densityScale,
            indicatorPaint
        )

        // The standard number itself, changing as the dial turns.
        numberPaint.textSize = 30f * densityScale
        canvas.drawText(weightDialText(controller.tenths), cx, cy + 4f * densityScale, numberPaint)
        unitPaint.textSize = 12f * densityScale
        canvas.drawText("kg", cx, cy + 24f * densityScale, unitPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val angle = angleDegrees(event.x, event.y)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastAngleDegrees = angle
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val last = lastAngleDegrees ?: angle
                lastAngleDegrees = angle
                val before = controller.tenths
                val after = controller.onRotation(angleDelta(last, angle), event.eventTime)
                if (after != before) publish()
                scheduleDrain()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                lastAngleDegrees = null
                parent?.requestDisallowInterceptTouchEvent(false)
                scheduleDrain()
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(drainTick)
        ticking = false
        super.onDetachedFromWindow()
    }

    private fun scheduleDrain() {
        if (!ticking && controller.hasPendingStep) {
            ticking = true
            postDelayed(drainTick, WEIGHT_DIAL_STEP_INTERVAL_MS)
        }
    }

    private fun publish() {
        updateDescription()
        invalidate()
        onTenthsChanged(controller.tenths)
    }

    private fun updateDescription() {
        contentDescription =
            "Weight dial, ${weightDialText(controller.tenths)} kilograms. " +
                "Turn to change the weight in 0.1 kilogram steps."
    }

    private fun angleDegrees(x: Float, y: Float): Float =
        Math.toDegrees(atan2((y - height / 2f).toDouble(), (x - width / 2f).toDouble())).toFloat()

    /** Signed smallest turn from [from] to [to], in (-180, 180]. */
    private fun angleDelta(from: Float, to: Float): Float {
        var delta = (to - from) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return delta
    }
}

/** Build the weight dial in the shared flat palette (Demo v3 direction). */
internal fun MainActivity.weightDialView(onTenthsChanged: (Int) -> Unit): WeightDialView =
    WeightDialView(
        context = this,
        faceColor = surfaceSoft(),
        ringColor = lineColor(),
        tickColor = muted(),
        indicatorColor = primary(),
        textColor = fg(),
        mutedColor = muted(),
        densityScale = resources.displayMetrics.density,
        onTenthsChanged = onTenthsChanged
    )
