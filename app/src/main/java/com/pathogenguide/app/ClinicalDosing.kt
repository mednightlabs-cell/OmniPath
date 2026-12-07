package com.pathogenguide.app

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

// Dosing tab (v43): Drug dose, Infusion and Drip rate behind one segmented control.
// Drug dose and Infusion reuse the existing fillDoseTool / fillInfusionTool code unchanged;
// only the container around them is new. Arithmetic only — nothing here prescribes.

private const val DOSING_SEG_DOSE = 0
private const val DOSING_SEG_INFUSION = 1
private const val DOSING_SEG_DRIP = 2

internal fun MainActivity.fillDosingTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Dosing"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(8))
    })

    val segRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    body.addView(segRow, LinearLayout.LayoutParams(-1, dp(44)).apply { bottomMargin = dp(10) })

    val inner = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(inner, LinearLayout.LayoutParams(-1, -2))

    val buttons = mutableListOf<TextView>()

    fun paint(active: Int) {
        buttons.forEachIndexed { i, v ->
            val on = i == active
            v.setTextColor(if (on) primary() else muted())
            v.setTypeface(v.typeface, if (on) Typeface.BOLD else Typeface.NORMAL)
            v.background = roundedBtn(
                if (on) surfaceSoft() else Color.TRANSPARENT,
                if (on) blend(lineColor(), primary(), 0.45f) else Color.TRANSPARENT, 12
            )
        }
    }

    fun show(segment: Int) {
        paint(segment)
        inner.removeAllViews()
        when (segment) {
            DOSING_SEG_DOSE -> fillDoseTool(inner)
            DOSING_SEG_INFUSION -> fillInfusionTool(inner)
            else -> fillDripRateTool(inner)
        }
    }

    listOf("Drug dose", "Infusion", "Drip rate").forEachIndexed { index, label ->
        val btn = TextView(this).apply {
            text = label
            textSize = ts(TypeScale.SP_CAPTION_LG)
            gravity = Gravity.CENTER
            isClickable = true
            foreground = selectableOverlay()
            setOnClickListener { show(index) }
        }
        buttons.add(btn)
        segRow.addView(btn, LinearLayout.LayoutParams(0, -1, 1f).apply { if (index > 0) marginStart = dp(6) })
    }

    show(DOSING_SEG_DOSE)
}

/** Volume over time as a pump rate and as drops per minute for a manual giving set. */
internal fun MainActivity.fillDripRateTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Drip rate"
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(4))
    })
    body.addView(TextView(this).apply {
        text = "For a gravity giving set. Enter the volume, the time and the drop factor printed on the set."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(8))
    })

    val volume = numField("Volume to infuse (mL)")
    body.addView(volume, LinearLayout.LayoutParams(-1, dp(50)))

    val timeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val time = numField("Time")
    val timeUnit = spinnerOf(listOf("hours", "minutes"))
    timeRow.addView(time, LinearLayout.LayoutParams(0, dp(50), 1f))
    timeRow.addView(timeUnit, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
    body.addView(timeRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    body.addView(sectionLabel("DROP FACTOR (drops per mL)"))
    val factor = spinnerOf(DROP_FACTORS.map { "$it drops/mL" }, 2)
    body.addView(factor, LinearLayout.LayoutParams(-1, dp(50)))

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    fun calculate() {
        val v = volume.text.toString().toDoubleOrNull()
        val t = time.text.toString().toDoubleOrNull()
        val minutes = if (t == null) null else if (timeUnit.selectedItemPosition == 0) t * 60.0 else t
        val df = DROP_FACTORS[factor.selectedItemPosition]
        val (result, error) = dripRate(v, minutes, df)
        if (result == null) {
            panel.show("Check the inputs", dripErrorText(error ?: DripError.NO_VOLUME))
            return
        }
        panel.show(
            "${fmtVal(result.dropsPerMinute)} drops/min",
            "Pump equivalent ${fmtVal(result.mlPerHour)} mL/hour.\n" +
                "Reverse check: ${fmtVal(result.dropsPerMinute)} drops/min on a $df drops/mL set delivers " +
                "${fmtVal(dropsPerMinuteToMlPerHour(result.dropsPerMinute, df))} mL/hour.",
            "Arithmetic only. Confirm the volume, the time and the set against the prescription and your local policy.",
            "mL/hour = volume (mL) × 60 ÷ time (minutes)\n" +
                "drops/min = mL/hour × drop factor ÷ 60"
        )
    }

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })
}

/** Infusion dose ↔ pump rate with explicit units and reverse check (v43). */
internal fun MainActivity.fillInfusionTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Infusion"
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(4))
    })
    body.addView(TextView(this).apply {
        text = "Arithmetic conversion only. Enter the prescribed dose, patient weight if required, and the prepared concentration."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(8))
    })

    val dose = numField("Dose")
    body.addView(dose, LinearLayout.LayoutParams(-1, dp(50)))

    val unit = spinnerOf(InfusionUnit.values().map { it.label })
    body.addView(unit, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })

    val weight = numField("Weight (kg, required for per-kg units)")
    body.addView(weight, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })

    val concRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val amount = numField("Amount in bag/syringe")
    val volume = numField("Volume (mL)")
    concRow.addView(amount, LinearLayout.LayoutParams(0, dp(50), 1f))
    concRow.addView(volume, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
    body.addView(concRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    fun calculate() {
        val r = infusionPumpRate(
            dose.text.toString().toDoubleOrNull() ?: Double.NaN,
            InfusionUnit.values()[unit.selectedItemPosition],
            weight.text.toString().toDoubleOrNull(),
            amount.text.toString().toDoubleOrNull() ?: Double.NaN,
            volume.text.toString().toDoubleOrNull() ?: Double.NaN
        )
        when (r) {
            is ToolResult.Ok -> panel.show(r.headline, r.detail, "Confirm the prepared concentration and the prescription before setting a pump.", r.formula)
            is ToolResult.Error -> panel.show("Check ${r.field}", r.error.label, "", "")
        }
    }

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })
}
