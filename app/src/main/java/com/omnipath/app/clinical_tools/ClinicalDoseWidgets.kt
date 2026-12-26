package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Dose and infusion tools for the Tools tab. Arithmetic only: they show a result in a container and never prescribe.

/** A rounded result container: headline, detail, a note and a collapsible formula. Hidden until [show] is called. */

// Dose-tool widgets and formatting/unit helpers, split out of ClinicalDose.kt in the v61
// Phase 1 remainder (pure move except the theme-highlight colour on fields and selectable
// result text). fillDoseTool itself stays in ClinicalDose.kt.

internal class ResultPanel(
    val view: LinearLayout,
    private val headline: TextView,
    private val detail: TextView,
    private val rowsBox: LinearLayout,
    private val warningsBox: LinearLayout,
    private val note: TextView,
    private val formulaHead: TextView,
    private val formulaBody: TextView,
    private val makeRow: (String, String) -> View,
    private val makeWarning: (String) -> View
) {
    fun show(head: String, detailText: String = "", noteText: String = "", formula: String = "") {
        headline.text = head
        rowsBox.visibility = View.GONE
        warningsBox.visibility = View.GONE
        detail.text = detailText
        detail.visibility = if (detailText.isBlank()) View.GONE else View.VISIBLE
        note.text = noteText
        note.visibility = if (noteText.isBlank()) View.GONE else View.VISIBLE
        formulaBody.text = formula
        formulaBody.visibility = View.GONE
        formulaHead.text = "Formula  ▸"
        formulaHead.visibility = if (formula.isBlank()) View.GONE else View.VISIBLE
        view.visibility = View.VISIBLE
    }

    /**
     * Clear dosage result (iteration #15): headline amount, then labelled rows (per dose,
     * frequency, daily total, per hour, maximum, stored text) with the values in the main
     * colour, then warnings in their own tinted box, separated from the numbers.
     */
    fun showRows(
        head: String,
        rows: List<Pair<String, String>>,
        warnings: List<String> = emptyList(),
        noteText: String = "",
        formula: String = ""
    ) {
        headline.text = head
        detail.visibility = View.GONE
        rowsBox.removeAllViews()
        rows.forEach { (label, value) -> rowsBox.addView(makeRow(label, value)) }
        rowsBox.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
        warningsBox.removeAllViews()
        warnings.forEach { warningsBox.addView(makeWarning(it)) }
        warningsBox.visibility = if (warnings.isEmpty()) View.GONE else View.VISIBLE
        note.text = noteText
        note.visibility = if (noteText.isBlank()) View.GONE else View.VISIBLE
        formulaBody.text = formula
        formulaBody.visibility = View.GONE
        formulaHead.text = "Formula  ▸"
        formulaHead.visibility = if (formula.isBlank()) View.GONE else View.VISIBLE
        view.visibility = View.VISIBLE
    }

    fun hide() {
        view.visibility = View.GONE
    }
}

internal fun MainActivity.resultPanel(): ResultPanel {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(blend(surfaceSoft(), primary(), 0.08f), primary(), 15)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        visibility = View.GONE
    }
    val headline = TextView(this).apply {
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        setTextIsSelectable(true)
        highlightColor = highlight()
    }
    val detail = TextView(this).apply {
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(fg())
        setLineSpacing(0f, 1.28f)
        setPadding(0, dp(7), 0, 0)
        setTextIsSelectable(true)
        highlightColor = highlight()
    }
    val note = TextView(this).apply {
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(9), 0, 0)
    }
    val formulaHead = TextView(this).apply {
        text = "Formula  ▸"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        minHeight = dp(38)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(10), 0, dp(2))
        visibility = View.GONE
        isClickable = true
    }
    val formulaBody = TextView(this).apply {
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        visibility = View.GONE
        setTextIsSelectable(true)
        highlightColor = highlight()
    }
    formulaHead.setOnClickListener {
        val open = formulaBody.visibility != View.VISIBLE
        formulaBody.visibility = if (open) View.VISIBLE else View.GONE
        formulaHead.text = if (open) "Formula  ▾" else "Formula  ▸"
    }
    val rowsBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        setPadding(0, dp(6), 0, 0)
    }
    val warningsBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        background = rounded(blend(surfaceSoft(), dottedColor(), 0.14f), blend(lineColor(), dottedColor(), 0.5f), 12)
        setPadding(dp(12), dp(8), dp(12), dp(8))
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(10)
        layoutParams = lp
    }
    box.addView(headline)
    box.addView(detail)
    box.addView(rowsBox)
    box.addView(warningsBox)
    box.addView(note)
    box.addView(formulaHead)
    box.addView(formulaBody)
    return ResultPanel(
        box, headline, detail, rowsBox, warningsBox, note, formulaHead, formulaBody,
        makeRow = { label, value ->
            LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(TextView(this@resultPanel).apply {
                    text = label
                    textSize = ts(TypeScale.SP_BODY_SM)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(muted())
                    setPadding(0, dp(5), dp(10), dp(5))
                }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(TextView(this@resultPanel).apply {
                    text = value
                    textSize = ts(TypeScale.SP_BODY_MD)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(primary())
                    setLineSpacing(0f, 1.22f)
                    setPadding(0, dp(5), 0, dp(5))
                    setTextIsSelectable(true)
        highlightColor = highlight()
                }, LinearLayout.LayoutParams(0, -2, 1.7f))
            }
        },
        makeWarning = { warning ->
            TextView(this).apply {
                text = "⚠  $warning"
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(dottedColor())
                setLineSpacing(0f, 1.25f)
                setPadding(0, dp(3), 0, dp(3))
            }
        }
    )
}

/**
 * A labelled input box (iteration #12): the label sits INSIDE the box in the main colour, with an
 * optional short explainer under it, so what each field means is visible without hunting for a
 * caption elsewhere on the page.
 */
internal fun MainActivity.labelledBox(
    label: String,
    explainer: String? = null,
    build: LinearLayout.() -> Unit
): LinearLayout {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(blend(surfaceSoft(), primary(), 0.06f), blend(lineColor(), primary(), 0.35f), 14)
        setPadding(dp(13), dp(10), dp(13), dp(12))
    }
    box.addView(TextView(this).apply {
        text = label
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(primary())
        setPadding(0, 0, 0, dp(7))
    })
    if (!explainer.isNullOrBlank()) {
        box.addView(TextView(this).apply {
            text = explainer
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(muted())
            setLineSpacing(0f, 1.22f)
            setPadding(0, 0, 0, dp(8))
        })
    }
    box.build()
    return box
}

/** Compact one-screen variant of [labelledBox] (Variant F): tighter padding, accent label. */
internal fun MainActivity.compactBox(
    label: String,
    build: LinearLayout.() -> Unit
): LinearLayout {
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(blend(surfaceSoft(), accent(), 0.06f), blend(lineColor(), accent(), 0.35f), 14)
        setPadding(dp(11), dp(8), dp(11), dp(10))
    }
    box.addView(TextView(this).apply {
        text = label
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(dosingSelectionColor())
        setPadding(0, 0, 0, dp(6))
    })
    box.build()
    return box
}

internal fun MainActivity.numField(hintText: String): EditText = EditText(this).apply {
    highlightColor = highlight()
    hint = hintText
    isSingleLine = true
    textSize = ts(TypeScale.SP_BODY_MD)
    inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    setTextColor(fg())
    setHintTextColor(muted())
    background = roundedBtn(surfaceSoft(), lineColor(), 12)
    setPadding(dp(14), 0, dp(14), 0)
}

internal fun MainActivity.spinnerOf(items: List<String>, selected: Int = 0): Spinner = Spinner(this).apply {
    adapter = ArrayAdapter(this@spinnerOf, android.R.layout.simple_spinner_dropdown_item, items)
    setPopupBackgroundDrawable(rounded(cardBg(), lineColor(), 12))
    setPadding(dp(12), 0, dp(8), 0)
    setSelection(selected)
}


/**
 * v56 #1: dosing selections (age group, mg/mcg, L/mL …) in the theme accent colour.
 * The stock spinner layout uses a fixed system text colour, which is invisible on some
 * themes; this adapter paints the selected value and every dropdown row with the accent,
 * darkened/lightened toward the foreground colour so amber accents stay readable on light
 * cards. The spinner bar itself carries an accent tint and border.
 */
internal fun MainActivity.dosingSelectionColor(): Int =
    blend(accent(), fg(), if (dark) 0.10f else 0.42f)

private class AccentSpinnerAdapter(
    private val activity: MainActivity,
    items: List<String>
) : ArrayAdapter<String>(activity, android.R.layout.simple_spinner_item, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        makeView(position, dropdown = false)

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
        makeView(position, dropdown = true)

    private fun makeView(position: Int, dropdown: Boolean): View = TextView(activity).apply {
        text = (getItem(position).orEmpty()) + if (dropdown) "" else "  \u25BE"
        textSize = activity.ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(activity.dosingSelectionColor())
        gravity = Gravity.CENTER_VERTICAL
        maxLines = if (dropdown) 3 else 1
        ellipsize = TextUtils.TruncateAt.END
        if (dropdown) {
            minHeight = activity.dp(48)
            setPadding(activity.dp(14), activity.dp(8), activity.dp(14), activity.dp(8))
            background = activity.rounded(activity.cardBg(), Color.TRANSPARENT, 0)
        } else {
            setPadding(activity.dp(4), 0, activity.dp(2), 0)
        }
    }
}

/** A dosing dropdown whose selection and options are painted in the theme accent (v56 #1). */
internal fun MainActivity.accentSpinnerOf(items: List<String>, selected: Int = 0): Spinner =
    Spinner(this).apply {
        adapter = AccentSpinnerAdapter(this@accentSpinnerOf, items)
        setPopupBackgroundDrawable(rounded(cardBg(), blend(lineColor(), accent(), 0.55f), 12))
        background = roundedBtn(
            blend(surfaceSoft(), accent(), if (dark) 0.18f else 0.22f),
            blend(lineColor(), accent(), 0.55f), 12
        )
        setPadding(dp(10), 0, dp(6), 0)
        dropDownWidth = dp(300)
        if (items.isNotEmpty()) setSelection(selected.coerceIn(items.indices))
    }

/** Replaces a dosing dropdown's options, keeping the accent painting (v56 #1, #4). */
internal fun MainActivity.setAccentItems(spinner: Spinner, items: List<String>, selectedIndex: Int = 0) {
    spinner.adapter = AccentSpinnerAdapter(this, items)
    if (items.isNotEmpty()) spinner.setSelection(selectedIndex.coerceIn(items.indices))
}

/**
 * v56 #5: a measured input as ONE bar — the number field with a narrow unit dropdown at its
 * right end inside the same bar (dose [500      | mg \u25BE], weight [20 | kg \u25BE], volume [1 | L \u25BE]).
 */
internal fun MainActivity.measuredInputBar(
    field: EditText, unitSpinner: Spinner, unitWidthDp: Int = 96
): LinearLayout {
    field.background = transparentBackground()
    field.setPadding(dp(14), 0, dp(6), 0)
    unitSpinner.background = roundedBtn(
        blend(surfaceSoft(), accent(), if (dark) 0.18f else 0.22f),
        blend(lineColor(), accent(), 0.55f), 10
    )
    unitSpinner.dropDownWidth = dp(200)
    return LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        setPadding(0, dp(4), dp(4), dp(4))
        addView(field, LinearLayout.LayoutParams(0, dp(42), 1f))
        addView(View(this@measuredInputBar).apply { setBackgroundColor(lineColor()) },
            LinearLayout.LayoutParams(dp(1), dp(26)))
        addView(unitSpinner, LinearLayout.LayoutParams(dp(unitWidthDp), dp(42)).apply {
            marginStart = dp(4)
        })
    }
}

/** The dose range as one bar: [lower \u2013 upper | unit \u25BE] with the unit inside at the right end. */
internal fun MainActivity.doseRangeInputBar(
    low: EditText, high: EditText, unitSpinner: Spinner, unitWidthDp: Int = 104
): LinearLayout {
    low.background = transparentBackground()
    low.setPadding(dp(14), 0, dp(2), 0)
    high.background = transparentBackground()
    high.setPadding(dp(2), 0, dp(6), 0)
    unitSpinner.background = roundedBtn(
        blend(surfaceSoft(), accent(), if (dark) 0.18f else 0.22f),
        blend(lineColor(), accent(), 0.55f), 10
    )
    unitSpinner.dropDownWidth = dp(200)
    return LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        setPadding(0, dp(4), dp(4), dp(4))
        addView(low, LinearLayout.LayoutParams(0, dp(42), 1f))
        addView(TextView(this@doseRangeInputBar).apply {
            text = "\u2013"
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(dosingSelectionColor())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(dp(18), dp(42)))
        addView(high, LinearLayout.LayoutParams(0, dp(42), 1f))
        addView(View(this@doseRangeInputBar).apply { setBackgroundColor(lineColor()) },
            LinearLayout.LayoutParams(dp(1), dp(26)))
        addView(unitSpinner, LinearLayout.LayoutParams(dp(unitWidthDp), dp(42)).apply {
            marginStart = dp(4)
        })
    }
}

internal fun MainActivity.sectionLabel(text: String): TextView = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_LABEL)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(muted())
    setPadding(0, dp(13), 0, dp(5))
}

/** Up to three useful decimals with trailing zeros removed and thousands separators ("1,200", "12.5", "0.125"). */
internal fun fmtVal(v: Double): String {
    val s = when {
        abs(v) >= 100 -> String.format(Locale.US, "%,.1f", v)
        abs(v) >= 1 -> String.format(Locale.US, "%,.2f", v)
        else -> String.format(Locale.US, "%.3f", v)
    }
    return if (s.contains('.')) s.trimEnd('0').trimEnd('.') else s
}

internal val MASS_STEPS = listOf("ng", "mcg", "mg", "g")

/** Re-expresses a mass amount in the next larger unit while it is at least 1000 (1200 mg becomes 1.2 g). */
private fun scaleUp(value: Double, unit: String): Pair<Double, String> {
    var v = value
    var idx = MASS_STEPS.indexOf(unit)
    if (idx < 0) return v to unit
    while (v >= 1000 && idx < MASS_STEPS.size - 1) { v /= 1000; idx++ }
    return v to MASS_STEPS[idx]
}

private fun amountText(low: Double, high: Double?, unit: String): String {
    val ref = high ?: low
    val (scaled, newUnit) = scaleUp(ref, unit)
    val factor = if (ref == 0.0) 1.0 else scaled / ref
    val lowText = fmtVal(low * factor)
    return if (high == null) "$lowText $newUnit" else "$lowText – ${fmtVal(high * factor)} $newUnit"
}

// ═══════════════════════════ Dose ═══════════════════════════

internal val DOSE_TIMES = listOf("per dose", "/day (daily total)", "/hour", "/min")

/** Frequency choices that recalculate the schedule (iteration #13); index 0 keeps the stored one. */
internal val FREQUENCY_CHOICES: List<Pair<String, DoseFrequency?>> = listOf(
    "Frequency: as stored / not stated" to null,
    "Once daily (1 dose/day)" to DoseFrequency(1.0, 1.0, false, "once daily (1 dose/day)"),
    "Twice daily (2 doses/day)" to DoseFrequency(2.0, 2.0, false, "twice daily (2 doses/day)"),
    "3 times daily (every 8 hours)" to DoseFrequency(3.0, 3.0, false, "3 doses/day (every 8 hours)"),
    "4 times daily (every 6 hours)" to DoseFrequency(4.0, 4.0, false, "4 doses/day (every 6 hours)"),
    "Every 4 hours (6 doses/day)" to DoseFrequency(6.0, 6.0, false, "6 doses/day (every 4 hours)"),
    "Every 4-6 hours PRN (when required)" to DoseFrequency(4.0, 6.0, false, "4–6 doses/day (every 4-6 hours)"),
    "Every 6 hours PRN (when required)" to DoseFrequency(4.0, 4.0, false, "4 doses/day (every 6 hours)"),
    "Every 12 hours (2 doses/day)" to DoseFrequency(2.0, 2.0, false, "2 doses/day (every 12 hours)"),
    "Alternate days" to DoseFrequency(0.5, 0.5, false, "on alternate days (0.5 doses/day)"),
    "Once weekly" to DoseFrequency(1.0 / 7.0, 1.0 / 7.0, false, "once weekly"),
    "Single dose" to DoseFrequency(null, null, false, "single dose")
)

internal fun manualDoseFromFields(
    low: Double?, high: Double?, unit: String, time: String, frequency: DoseFrequency?
): StoredDose? {
    if (low == null || low <= 0.0) return null
    // A range typed upper-first still calculates lower–upper.
    val orderedLow = if (high != null && high > 0.0 && high < low) high else low
    val orderedHigh = if (high != null && high > 0.0 && high < low) low else high
    val base = unit.substringBefore("/")
    val basisTime = when {
        time.startsWith("/day") -> "/day"
        time.startsWith("/hour") -> "/hour"
        time.startsWith("/min") -> "/min"
        else -> "per dose"
    }
    return StoredDose(
        kind = if (orderedHigh == null || orderedHigh <= 0.0) StoredDoseKind.PARSED else StoredDoseKind.RANGE,
        original = if (orderedHigh == null || orderedHigh <= 0.0) "$orderedLow $unit $time" else "$orderedLow-$orderedHigh $unit $time",
        low = orderedLow,
        high = orderedHigh?.takeIf { it > 0.0 },
        unit = base,
        perKg = unit.endsWith("/kg"),
        time = basisTime,
        frequency = frequency
    )
}

/**
 * Variant F — compact clinician dose calculator, one screen. Structure, top to bottom:
 *  1. Drug search. Selecting a drug auto-fills indication, regimen, population, formulation
 *     and dosage from its stored data; every dropdown is limited to that drug's stored values
 *     and painted in the theme accent.
 *  1b. Condition (optional). Selecting a condition connects the calculator to the
 *     condition's care path: the stored treatment duration for this drug in that
 *     condition is shown automatically (v59). Where no condition-specific duration
 *     is stored, the screen says so — no duration is invented.
 *  2. Indication + regimen (stored dose line) dropdowns. Stored data does not link an
 *     indication to one regimen, so indication auto-fill works by stated population and the
 *     screen says so.
 *  3. Population | formulation side by side. Formulation lists EVERY stored
 *     formulation (v59: formulations[] as well as dosing[] lines — tablets,
 *     syrups, injections, infusions, drops, creams and the rest), and the
 *     strength dropdown lists the strengths stored for that formulation.
 *  4. Patient: weight and/or OPTIONAL age (years/months) side by side. Weight is preferred;
 *     age alone selects a stored age-band regimen when one exists, otherwise a per-kg dose
 *     is calculated across an estimated weight range labelled needs-review.
 *  5. Dosage lower–upper with unit inside the bar; basis (per dose vs per-day total) and
 *     frequency explicit, recalculating the schedule. Typed maximums (per dose / per day /
 *     per kg per day) are applied after the schedule is derived; uncapped vs capped and
 *     PRN ceilings are shown in the result.
 *  6. Formulation strength in label form ("250 mg per 5 mL", not mg/mL alone), dropdown
 *     limited to strengths stored for the drug plus entering the label by hand. Final volume
 *     shows exact mL and the practical measured mL (nearest 0.1 mL below 5 mL, 0.5 mL above).
 *     A formulation with no stored dose line for the chosen population still offers its
 *     strengths; the dose amount then comes from that population's stored line for another
 *     formulation and the result says so.
 * Clearing the search clears every auto-filled field; patient weight/age stay for the next drug.
 */

// ═══════════════════════════ Infusion ═══════════════════════════

internal val AMOUNT_UNITS = listOf("mg", "mcg", "ng", "g", "units", "IU", "mEq", "mmol")
internal val VOLUME_UNITS = listOf("mL", "dL", "L")
internal val INFUSION_TIMES = listOf("/min", "/hour", "/day")
internal val PUMP_TIMES = listOf("/hour", "/min", "/day")

/** Factor to the family's base unit (mcg for mass). Units, IU, mEq and mmol are their own families. */
internal fun amountFactor(unit: String): Double = when (unit) {
    "ng" -> 0.001
    "mg" -> 1000.0
    "g" -> 1_000_000.0
    else -> 1.0
}

internal fun amountFamily(unit: String): String = if (unit in MASS_STEPS) "mass" else unit
internal fun volumeMl(unit: String): Double = when (unit) { "dL" -> 100.0; "L" -> 1000.0; else -> 1.0 }
internal fun timeMin(unit: String): Double = when (unit) { "/hour" -> 60.0; "/day" -> 1440.0; "hour" -> 60.0; "day" -> 1440.0; else -> 1.0 }



