package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

// Dosing tab (v43, v56, Variant F): Drug dose, Infusion and Drip rate behind one segmented
// control. The drug-dose segment is the compact one-screen clinician calculator
// (fillDoseTool): indication/regimen auto-fill, weight and/or optional age, typed maximums
// applied after schedule derivation, label-form strengths and practical mL. Every selection
// is painted in the theme accent. Arithmetic only — nothing here prescribes.

private const val DOSING_SEG_DOSE = 0
private const val DOSING_SEG_INFUSION = 1
private const val DOSING_SEG_DRIP = 2

/**
 * v59: open the Dosing calculator from a condition's care path with a drug (and
 * the condition) pre-selected. The Tools panel is cached, so it is dropped and
 * rebuilt on the Dosing tab; fillDoseTool consumes the pending ids once.
 */
internal fun MainActivity.openDosingFor(drugId: String, conditionId: String? = null) {
    pendingDoseDrugId = drugId
    pendingDoseConditionId = conditionId
    toolsPanel = null
    selectTab(TAB_TOOLS)
}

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

    val volume = numField("Volume to infuse")
    val volumeUnit = accentSpinnerOf(listOf("mL", "L"))
    val time = numField("Time")
    val timeUnit = accentSpinnerOf(listOf("hours", "minutes"))
    val factor = accentSpinnerOf(DROP_FACTORS.map { "$it drops/mL" }, 2)
    body.addView(labelledBox("VOLUME · TIME · DROP FACTOR") {
        addView(measuredInputBar(volume, volumeUnit, unitWidthDp = 76), LinearLayout.LayoutParams(-1, dp(50)))
        addView(measuredInputBar(time, timeUnit, unitWidthDp = 104),
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        addView(TextView(this@fillDripRateTool).apply {
            text = "Drop factor (drops per mL, printed on the giving set)"
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(10), 0, dp(5))
        })
        addView(factor, LinearLayout.LayoutParams(-1, dp(50)))
    }, LinearLayout.LayoutParams(-1, -2))

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    // Switching a unit selector re-expresses the entered number (1 L → 1,000 mL).
    var lastVolumeUnit = "mL"
    var lastTimeUnit = "hours"
    volumeUnit.onItemSelectedListener = unitSwitchListener(volume, { lastVolumeUnit }, { lastVolumeUnit = it })
    timeUnit.onItemSelectedListener = unitSwitchListener(time, { lastTimeUnit }, { lastTimeUnit = it })

    fun calculate() {
        val v = volume.text.toString().toDoubleOrNull()
            ?.let { convertMeasuredUnit(it, lastVolumeUnit, "mL") }
        val t = time.text.toString().toDoubleOrNull()
        val minutes = t?.let { convertMeasuredUnit(it, lastTimeUnit, "minutes") }
        val df = DROP_FACTORS[factor.selectedItemPosition]
        val (result, error) = dripRate(v, minutes, df)
        if (result == null) {
            panel.show("Check the inputs", dripErrorText(error ?: DripError.NO_VOLUME))
            return
        }
        panel.showRows(
            "${fmtVal(result.dropsPerMinute)} drops/min",
            listOf(
                "Drip rate" to "${fmtVal(result.dropsPerMinute)} drops/min",
                "Pump equivalent" to "${fmtVal(result.mlPerHour)} mL/hour",
                "Volume" to "${fmtVal(v!!)} mL over ${fmtVal(minutes!!)} minutes",
                "Drop factor" to "$df drops/mL",
                "Reverse check" to "${fmtVal(result.dropsPerMinute)} drops/min delivers " +
                    "${fmtVal(dropsPerMinuteToMlPerHour(result.dropsPerMinute, df))} mL/hour"
            ),
            listOf("Confirm the volume, the time and the set against the prescription and your local policy."),
            "Arithmetic only.",
            "mL/hour = volume (mL) × 60 ÷ time (minutes)\n" +
                "drops/min = mL/hour × drop factor ÷ 60"
        )
    }

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })
}

/** Concentration amount units offered in the infusion tool; mg/mcg are the usual pair. */
private val CONCENTRATION_UNITS = listOf("mcg", "mg", "g", "units", "IU")

/** The amount unit a dose-rate unit is expressed in, so concentration can be converted to match. */
private fun doseNumeratorUnit(unit: InfusionUnit): String = when (unit) {
    InfusionUnit.MCG_KG_MIN, InfusionUnit.MCG_KG_HOUR -> "mcg"
    InfusionUnit.MG_HOUR -> "mg"
    InfusionUnit.UNITS_HOUR -> "units"
}

/**
 * Infusion dose ↔ pump rate with explicit units and reverse check (v43).
 * Iteration #12: dose rate and concentration sit in labelled boxes in the main colour, and the
 * concentration amount carries its own mg/mcg unit, converted to the dose unit before the
 * calculation — previously the amount unit was unlabelled and assumed to match the dose, so
 * entering a milligram amount against a mcg/kg/min dose silently gave a 1000× wrong rate.
 */
internal fun MainActivity.fillInfusionTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Infusion"
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(4))
    })
    body.addView(TextView(this).apply {
        text = "Arithmetic conversion only. Enter the prescribed dose rate, patient weight if required, and the prepared concentration with its unit."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(8))
    })

    val dose = numField("Dose rate")
    val unit = accentSpinnerOf(InfusionUnit.values().map { it.label })
    body.addView(labelledBox("DOSE RATE — PER HOUR / MINUTE") {
        addView(measuredInputBar(dose, unit, unitWidthDp = 148), LinearLayout.LayoutParams(-1, dp(50)))
    }, LinearLayout.LayoutParams(-1, -2))

    val weight = numField("Weight (required for per-kg units)")
    val weightUnit = accentSpinnerOf(listOf("kg", "g"))
    body.addView(labelledBox("PATIENT WEIGHT") {
        addView(measuredInputBar(weight, weightUnit, unitWidthDp = 76), LinearLayout.LayoutParams(-1, dp(50)))
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    val amount = numField("Amount in bag/syringe")
    val amountUnit = accentSpinnerOf(CONCENTRATION_UNITS)
    val volume = numField("Volume")
    val volumeUnit = accentSpinnerOf(listOf("mL", "L"))
    val concentrationText = TextView(this).apply {
        text = "Concentration will be shown here in the dose unit."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(8), 0, 0)
    }
    body.addView(labelledBox("CONCENTRATION — AMOUNT (mg / mcg) IN VOLUME") {
        addView(measuredInputBar(amount, amountUnit, unitWidthDp = 96), LinearLayout.LayoutParams(-1, dp(50)))
        addView(measuredInputBar(volume, volumeUnit, unitWidthDp = 76),
            LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        addView(concentrationText)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    var lastAmountUnit = CONCENTRATION_UNITS[0]
    var lastVolumeUnit = "mL"
    var lastWeightUnit = "kg"
    fun volumeMl(): Double? = volume.text.toString().toDoubleOrNull()
        ?.let { convertMeasuredUnit(it, lastVolumeUnit, "mL") }

    fun refreshConcentration() {
        val doseUnit = InfusionUnit.values()[unit.selectedItemPosition.coerceIn(InfusionUnit.values().indices)]
        val numerator = doseNumeratorUnit(doseUnit)
        val a = amount.text.toString().toDoubleOrNull()
        val v = volumeMl()
        val enteredUnit = CONCENTRATION_UNITS[amountUnit.selectedItemPosition.coerceIn(CONCENTRATION_UNITS.indices)]
        val converted = a?.let { convertAmountUnit(it, enteredUnit, numerator) }
        concentrationText.text = when {
            a == null || v == null || v <= 0 -> "Concentration will be shown here in $numerator/mL."
            converted == null -> "⚠ $enteredUnit cannot be converted to $numerator — check the concentration unit."
            else -> "Concentration = ${fmtVal(converted / v)} $numerator/mL  (${fmtVal(a)} $enteredUnit in ${fmtVal(v)} mL)"
        }
    }
    // Keep the concentration unit matched to the dose unit unless the user changes it after.
    unit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val numerator = doseNumeratorUnit(InfusionUnit.values()[position.coerceIn(InfusionUnit.values().indices)])
            val idx = CONCENTRATION_UNITS.indexOf(numerator)
            if (idx >= 0) amountUnit.setSelection(idx)
            refreshConcentration()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    // Switching the amount unit re-expresses the entered amount (50 mg → 50,000 mcg),
    // including when the dose-rate unit above moves it to match.
    amountUnit.onItemSelectedListener = unitSwitchListener(
        amount, { lastAmountUnit }, { lastAmountUnit = it }
    ) { refreshConcentration() }
    volumeUnit.onItemSelectedListener = unitSwitchListener(
        volume, { lastVolumeUnit }, { lastVolumeUnit = it }
    ) { refreshConcentration() }
    weightUnit.onItemSelectedListener = unitSwitchListener(
        weight, { lastWeightUnit }, { lastWeightUnit = it }
    )
    amount.addTextChangedListener(SimpleTextWatcher { refreshConcentration() })
    volume.addTextChangedListener(SimpleTextWatcher { refreshConcentration() })
    refreshConcentration()

    fun calculate() {
        val doseUnit = InfusionUnit.values()[unit.selectedItemPosition.coerceIn(InfusionUnit.values().indices)]
        val numerator = doseNumeratorUnit(doseUnit)
        val enteredUnit = CONCENTRATION_UNITS[amountUnit.selectedItemPosition.coerceIn(CONCENTRATION_UNITS.indices)]
        val rawAmount = amount.text.toString().toDoubleOrNull()
        val convertedAmount = rawAmount?.let { convertAmountUnit(it, enteredUnit, numerator) }
        if (rawAmount != null && convertedAmount == null) {
            panel.show(
                "Check concentration unit",
                "$enteredUnit cannot be converted to $numerator, the unit of the entered dose rate. " +
                    "Re-enter the amount in the bag/syringe in mg or mcg, or change the dose-rate unit.",
                "No rate was calculated.", ""
            )
            return
        }
        val r = infusionPumpRate(
            dose.text.toString().toDoubleOrNull() ?: Double.NaN,
            doseUnit,
            weightInKg(weight.text.toString().toDoubleOrNull(), lastWeightUnit),
            convertedAmount ?: Double.NaN,
            volumeMl() ?: Double.NaN
        )
        when (r) {
            is ToolResult.Ok -> panel.showRows(
                r.headline,
                listOf(
                    "Pump rate" to r.headline,
                    "Dose rate" to "${dose.text} ${doseUnit.label}",
                    "Concentration" to concentrationText.text.toString().substringAfter("= ").substringBefore("  (")
                ),
                listOf("Confirm the prepared concentration and the prescription before setting a pump."),
                r.detail,
                r.formula
            )
            is ToolResult.Error -> panel.show("Check ${r.field}", r.error.label, "", "")
        }
    }

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })
}

/**
 * Listener for a unit selector inside a measured input bar: switching the unit re-expresses
 * the entered number in the new unit (20 kg → 20,000 g; 1 L → 1,000 mL; 50 mg → 50,000 mcg)
 * instead of silently changing what the number means. Incompatible units (units → mg) keep
 * the number, and the calculation then refuses the mismatch explicitly.
 */
internal fun MainActivity.unitSwitchListener(
    field: android.widget.EditText,
    getLastUnit: () -> String,
    setLastUnit: (String) -> Unit,
    afterChange: () -> Unit = {}
): android.widget.AdapterView.OnItemSelectedListener =
    object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = parent?.getItemAtPosition(position)?.toString() ?: return
            val previous = getLastUnit()
            if (sel == previous) return
            setLastUnit(sel)
            val value = field.text.toString().toDoubleOrNull()
            val converted = value?.let { convertMeasuredUnit(it, previous, sel) }
            if (converted != null) field.setText(fmtFieldVal(converted))
            afterChange()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
