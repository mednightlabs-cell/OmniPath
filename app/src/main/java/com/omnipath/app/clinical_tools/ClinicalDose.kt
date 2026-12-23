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
    }
    val detail = TextView(this).apply {
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(fg())
        setLineSpacing(0f, 1.28f)
        setPadding(0, dp(7), 0, 0)
        setTextIsSelectable(true)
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

private val MASS_STEPS = listOf("ng", "mcg", "mg", "g")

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

private val DOSE_TIMES = listOf("per dose", "/day (daily total)", "/hour", "/min")

/** Frequency choices that recalculate the schedule (iteration #13); index 0 keeps the stored one. */
private val FREQUENCY_CHOICES: List<Pair<String, DoseFrequency?>> = listOf(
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

private fun manualDoseFromFields(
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
internal fun MainActivity.fillDoseTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Dose calculator"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(2))
    })
    body.addView(TextView(this).apply {
        text = "Search a drug — indication, regimen and dosage fill in. Add weight and/or age. " +
            "Only a verified structured dose is calculated; unverified stored doses are shown as text with their status label."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setPadding(0, 0, 0, dp(8))
    })

    fun twoColumns(left: View, right: View, leftWeight: Float = 1f, rightWeight: Float = 1f): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(left, LinearLayout.LayoutParams(0, -2, leftWeight))
            addView(right, LinearLayout.LayoutParams(0, -2, rightWeight).apply { marginStart = dp(7) })
        }

    // ── 1 · Search bar with a clear button inside its right end ──
    val search = EditText(this).apply {
        hint = "Search drug name…"
        isSingleLine = true
        setTextColor(fg())
        setHintTextColor(muted())
        background = transparentBackground()
        textSize = ts(TypeScale.SP_BODY_MD)
        setPadding(dp(14), 0, dp(6), 0)
    }
    val clearSearch = TextView(this).apply {
        text = "✕"
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(dosingSelectionColor())
        gravity = Gravity.CENTER
        isClickable = true
        foreground = selectableOverlay()
        contentDescription = "Clear drug search and auto-filled dosage"
    }
    val searchBar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBtn(surfaceSoft(), blend(lineColor(), accent(), 0.45f), 12)
        setPadding(0, dp(3), dp(3), dp(3))
        addView(search, LinearLayout.LayoutParams(0, dp(42), 1f))
        addView(clearSearch, LinearLayout.LayoutParams(dp(42), dp(42)))
    }
    body.addView(searchBar, LinearLayout.LayoutParams(-1, dp(48)))

    val suggestions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(suggestions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    val selected = TextView(this).apply {
        text = "No drug selected yet"
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(dosingSelectionColor())
        setPadding(0, dp(7), 0, dp(2))
    }
    body.addView(selected)

    // ── 1b · Condition (optional): connects the calculator to the condition's
    // care path so its stored treatment duration is shown automatically (v59).
    val conditionSearch = EditText(this).apply {
        hint = "Condition (optional) — for treatment duration…"
        isSingleLine = true
        setTextColor(fg())
        setHintTextColor(muted())
        background = transparentBackground()
        textSize = ts(TypeScale.SP_BODY_MD)
        setPadding(dp(14), 0, dp(6), 0)
    }
    val conditionBar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBtn(surfaceSoft(), blend(lineColor(), accent(), 0.45f), 12)
        setPadding(0, dp(3), dp(3), dp(3))
        addView(conditionSearch, LinearLayout.LayoutParams(0, dp(42), 1f))
    }
    val conditionSuggestions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val conditionText = TextView(this).apply {
        text = "No condition selected — duration comes from the drug alone."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(6), 0, 0)
    }
    body.addView(compactBox("CONDITION · TREATMENT DURATION (OPTIONAL)") {
        addView(conditionBar, LinearLayout.LayoutParams(-1, dp(48)))
        addView(conditionSuggestions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
        addView(conditionText)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    // ── 2 · Indication + regimen, from the drug's stored data only ──
    val indication = accentSpinnerOf(listOf("Indication — select a drug first")).apply { isEnabled = false }
    val regimen = accentSpinnerOf(listOf("Regimen — select a drug first")).apply { isEnabled = false }
    val indicationNote = TextView(this).apply {
        text = "Indication and regimen appear here from the selected drug's stored data."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(6), 0, 0)
    }
    body.addView(compactBox("INDICATION · REGIMEN (AUTO-FILLED)") {
        addView(indication, LinearLayout.LayoutParams(-1, dp(46)))
        addView(regimen, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(6) })
        addView(indicationNote)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    // ── 3 · Population | formulation ──
    val population = accentSpinnerOf(listOf("Population")).apply { isEnabled = false }
    val formulation = accentSpinnerOf(listOf("Formulation")).apply { isEnabled = false }
    val populationExplainerView = TextView(this).apply {
        text = "Population comes from the drug's stored dosing lines; formulation lists every stored formulation with its strengths."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(6), 0, 0)
    }
    body.addView(compactBox("POPULATION · FORMULATION") {
        addView(twoColumns(population, formulation))
        population.layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f)
        formulation.layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginStart = dp(7) }
        addView(populationExplainerView)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    // ── 4 · Patient: weight and/or optional age ──
    val weight = numField("Weight")
    val weightUnit = accentSpinnerOf(listOf("kg", "g"))
    val age = numField("Age (optional)")
    val ageUnit = accentSpinnerOf(listOf("years", "months"))
    body.addView(compactBox("PATIENT — WEIGHT AND/OR AGE") {
        addView(
            twoColumns(
                measuredInputBar(weight, weightUnit, unitWidthDp = 66),
                measuredInputBar(age, ageUnit, unitWidthDp = 92)
            )
        )
        addView(TextView(this@fillDoseTool).apply {
            text = "Weight is preferred. Age alone uses a stored age-band dose when the drug " +
                "has one; otherwise a per-kg dose uses an estimated weight range, labelled needs-review."
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(muted())
            setLineSpacing(0f, 1.22f)
            setPadding(0, dp(6), 0, 0)
        })
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    // ── 5 · Dosage lower–upper, explicit basis + frequency ──
    val low = numField("Dose").apply { isEnabled = false }
    val high = numField("Up to").apply { isEnabled = false }
    val unit = accentSpinnerOf(listOf("—")).apply { isEnabled = false }
    val basis = accentSpinnerOf(DOSE_TIMES)
    val frequencySpinner = accentSpinnerOf(FREQUENCY_CHOICES.map { it.first })
    body.addView(compactBox("DOSAGE — LOWER–UPPER (AUTO-FILLED)") {
        addView(doseRangeInputBar(low, high, unit), LinearLayout.LayoutParams(-1, dp(48)))
        val basisRow = LinearLayout(this@fillDoseTool).apply { orientation = LinearLayout.HORIZONTAL }
        basisRow.addView(basis, LinearLayout.LayoutParams(0, dp(46), 0.9f))
        basisRow.addView(frequencySpinner, LinearLayout.LayoutParams(0, dp(46), 1.7f).apply {
            marginStart = dp(6)
        })
        addView(basisRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    // ── 6 · Formulation strength in label form ──
    val strengthChoice = accentSpinnerOf(listOf("Strength — select a drug first")).apply { isEnabled = false }
    val concentration = numField("Amount").apply { isEnabled = false }
    val concentrationUnit = accentSpinnerOf(listOf("mg")).apply { isEnabled = false }
    val concentrationPerVolume = numField("per mL").apply { isEnabled = false }
    val concentrationRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        setPadding(0, dp(3), dp(3), dp(3))
        concentration.background = transparentBackground()
        concentration.setPadding(dp(12), 0, dp(4), 0)
        concentrationPerVolume.background = transparentBackground()
        concentrationPerVolume.setPadding(dp(4), 0, dp(4), 0)
        addView(concentration, LinearLayout.LayoutParams(0, dp(42), 1f))
        addView(concentrationUnit, LinearLayout.LayoutParams(dp(76), dp(42)))
        addView(TextView(this@fillDoseTool).apply {
            text = "per"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(dosingSelectionColor())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(dp(36), dp(42)))
        addView(concentrationPerVolume, LinearLayout.LayoutParams(0, dp(42), 0.7f))
        addView(TextView(this@fillDoseTool).apply {
            text = "mL"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(dosingSelectionColor())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(dp(34), dp(42)))
    }
    val strength = numField("Strength per tablet/capsule").apply { isEnabled = false }
    val strengthUnit = accentSpinnerOf(listOf("mg")).apply { isEnabled = false }
    val strengthBar = measuredInputBar(strength, strengthUnit, unitWidthDp = 76)
    val conversionNote = TextView(this).apply {
        text = "Select a drug: its formulation strength appears here, in label form."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(6), 0, 0)
    }
    body.addView(compactBox("FORMULATION STRENGTH — AS ON THE LABEL") {
        addView(strengthChoice, LinearLayout.LayoutParams(-1, dp(46)))
        addView(concentrationRow, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(6) })
        addView(strengthBar, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(6) })
        addView(conversionNote)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
    concentrationRow.visibility = View.GONE
    strengthBar.visibility = View.GONE

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

    // Special-population stored cautions sit under the result, keeping the inputs one screen.
    val specialBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(specialBox)

    // ── State ──
    var chosenDrug: KnowledgeDb.Row? = null
    var chosenSections: List<KnowledgeDb.Section> = emptyList()
    var doseLines: List<DrugDoseLine> = emptyList()
    var indications: List<DrugIndication> = emptyList()
    var picked: DrugDoseLine? = null
    var searchJob: Job? = null
    var settingText = false
    var lastPopulation: String? = null
    var lastFormulation: String? = null
    var lastIndication: String? = null
    var lastRegimenLabel: String? = null
    var lastUnit: String? = null
    var lastWeightUnit = "kg"
    var lastAgeUnit = "years"
    var lastConcentrationUnit = "mg"
    var lastBasis: String? = null
    var lastFrequency: String? = null
    var strengthOptions: List<LabelStrength> = emptyList()
    var lastStrengthChoice: String? = null
    // v59: every stored formulation of the chosen drug (formulations[]), the
    // optional condition and its stored duration for this drug, and whether the
    // picked dose line is for a different formulation than the one selected.
    var drugFormulations: List<DrugFormulation> = emptyList()
    var chosenCondition: KnowledgeDb.Row? = null
    var conditionSearchJob: Job? = null
    var conditionDurationText: String? = null
    var formulationMismatchWarning: String? = null
    var selectedStrength: LabelStrength? = null

    fun populationSelection(): String? = population.selectedItem?.toString()
    fun formulationSelection(): String? = formulation.selectedItem?.toString()
    fun isSpecialPopulation(sel: String?): Boolean =
        sel != null && (sel.startsWith("Renal impairment") || sel.startsWith("Pregnancy"))
    fun storedPopulation(): String? =
        populationSelection()?.takeIf { it in populationsPresent(doseLines) }
    fun currentLines(): List<DrugDoseLine> =
        doseLinesFor(doseLines, storedPopulation(), formulationSelection())
    fun patientWeightKg(): Double? = weightInKg(weight.text.toString().toDoubleOrNull(), lastWeightUnit)
    fun patientAgeMonths(): Double? = ageInMonths(age.text.toString().toDoubleOrNull(), lastAgeUnit)

    fun rangeText(range: AmountRange): String =
        if (range.high == null || range.high == range.low) fmtVal(range.low)
        else "${fmtVal(range.low)} – ${fmtVal(range.high)}"

    fun showDoseResult(calc: DoseCalc, extraWarnings: List<String> = emptyList()) {
        // v61 Q6: the exact §4 category label rides on every calculator result.
        val warnings = (extraWarnings + calc.warnings).distinct().toMutableList()
        if (warnings.none { it == calc.category.label }) warnings.add(0, calc.category.label)
        when {
            populationSelection()?.startsWith("Renal impairment") == true -> warnings.add(
                "Renal impairment: this amount is NOT renal-adjusted. No renal dose adjustment is stored for this drug — check eGFR/CrCl, the stored renal cautions below and the local formulary."
            )
            populationSelection()?.startsWith("Pregnancy") == true -> warnings.add(
                "Pregnancy / lactation: this amount is NOT adjusted for pregnancy. Check the stored pregnancy text below and local guidance."
            )
        }
        // v59: a formulation with no stored dose line for this population borrows
        // the amount from another formulation's line — say so, never silently.
        formulationMismatchWarning?.let { warnings.add(it) }
        var headline = calc.headline
        val rows = calc.rows.toMutableList()
        if (rows.none { it.first == "Status" }) {
            val at = if (rows.isNotEmpty() && rows.last().first == "Stored") rows.size - 1 else rows.size
            rows.add(at, "Status" to calc.category.label)
        }
        // v59: treatment duration from the selected condition, when stored for
        // this drug in that condition; and the selected strength for forms with
        // no volume/tablet conversion (drops, creams, inhalers, …).
        conditionDurationText?.let { rows.add("Treatment duration" to it) }
        val pickedLine = picked
        if (pickedLine != null && formulationKind(pickedLine.formulation, pickedLine.route) == FormulationKind.OTHER) {
            selectedStrength?.let { rows.add("Selected strength" to it.label) }
        }
        val line = picked
        val amount = calc.perDose ?: calc.perDay
        if (line != null && amount != null && calc.unit.isNotBlank()) {
            val perWhat = if (calc.perDose != null) "per dose" else "per day"
            val insertAt = if (rows.isNotEmpty() && rows.last().first == "Stored") rows.size - 1 else rows.size
            // v59: conversion follows the SELECTED formulation, not the borrowed
            // dose line (a formulation with no stored line borrows another
            // formulation's amount, but its own strength/conversion still apply).
            val selectedKind = formulationSelection()?.let { sel ->
                val (f, r) = splitFormulationRoute(sel)
                formulationKind(f, r)
            } ?: formulationKind(line.formulation, line.route)
            when (selectedKind) {
                FormulationKind.LIQUID, FormulationKind.INJECTION -> {
                    val labelAmount = concentration.text.toString().toDoubleOrNull()
                    val perVolume = concentrationPerVolume.text.toString().toDoubleOrNull()
                    val concPerMl = if (labelAmount != null && perVolume != null && perVolume > 0) {
                        labelAmount / perVolume
                    } else null
                    val volume = volumeMlForDose(amount, calc.unit, concPerMl, lastConcentrationUnit)
                    if (volume != null && labelAmount != null && perVolume != null && concPerMl != null) {
                        val labelStrength = LabelStrength(labelAmount, lastConcentrationUnit, perVolume)
                        rows.add(insertAt, "Label strength" to labelStrength.label)
                        val (practicalLow, practicalHigh) = practicalVolumeRange(volume)
                        val exactText = rangeText(volume)
                        val practicalText = if (practicalHigh == null) fmtVal(practicalLow.practicalMl)
                        else "${fmtVal(practicalLow.practicalMl)} – ${fmtVal(practicalHigh.practicalMl)}"
                        rows.add(
                            insertAt + 1, "Final volume" to
                                "exact $exactText mL → measure $practicalText mL $perWhat " +
                                "(nearest ${fmtVal(practicalLow.stepMl)} mL${if (practicalHigh != null && practicalHigh.stepMl != practicalLow.stepMl) " / ${fmtVal(practicalHigh.stepMl)} mL" else ""})"
                        )
                        val deliveredLow = practicalLow.practicalMl * concPerMl
                        val delivered = convertAmountUnit(deliveredLow, lastConcentrationUnit, calc.unit)
                        if (delivered != null) {
                            val deliveredHigh = practicalHigh?.let {
                                convertAmountUnit(it.practicalMl * concPerMl, lastConcentrationUnit, calc.unit)
                            }
                            rows.add(
                                insertAt + 2, "Measured volume gives" to
                                    doseAmountText(delivered, calc.unit) +
                                    (deliveredHigh?.let { " – ${doseAmountText(it, calc.unit)}" } ?: "") + " $perWhat"
                            )
                        }
                        if (calc.perDose != null) headline += "  =  measure $practicalText mL"
                    } else if (labelAmount == null || perVolume == null) {
                        warnings.add(
                            "Enter the label strength as printed (e.g. 250 mg per 5 mL) to get the final mL — no concentration is stored for this drug, so none is assumed."
                        )
                    } else {
                        warnings.add("That concentration unit cannot convert to ${calc.unit}; check the label strength against the bottle/vial.")
                    }
                }
                FormulationKind.TABLET, FormulationKind.CAPSULE -> {
                    val per = strength.text.toString().toDoubleOrNull()
                    val count = countForDose(amount, calc.unit, per, strengthUnit.selectedItem?.toString() ?: calc.unit)
                    if (count != null && per != null) {
                        val noun = if (selectedKind == FormulationKind.TABLET) "Tablets" else "Capsules"
                        rows.add(
                            insertAt, noun to
                                "${rangeText(count)} $perWhat at ${fmtVal(per)} ${strengthUnit.selectedItem} each"
                        )
                        val fractional = listOfNotNull(count.low, count.high).any { it % 1.0 != 0.0 }
                        if (fractional) {
                            warnings.add("Fractional $noun: only split a tablet if it is scored and local guidance allows; otherwise use a strength/formulation that gives a whole number.")
                        }
                    }
                }
                FormulationKind.OTHER -> Unit
            }
        }
        val note = "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing."
        if (rows.isEmpty()) {
            panel.show(headline, calc.detail, if (warnings.isEmpty()) note else warnings.joinToString("\n"), calc.formula)
        } else {
            panel.showRows(headline, rows, warnings, note, calc.formula)
        }
    }

    fun calculate() {
        val line = picked
        if (line == null) {
            panel.show("Select a drug", "Search at the top and select a drug; indication, regimen and dosage fill in automatically.")
            return
        }
        if (!line.computable && low.text.isNullOrBlank()) {
            panel.show(
                "Stored text only",
                doseDisplayText(line.label) + "\n" + line.category.label,
                line.category.label + " This line is not parsed into a number: ${line.parsed.reason}. No calculated dose is shown.",
                "No calculation performed."
            )
            return
        }
        val frequencyChoice = FREQUENCY_CHOICES[frequencySpinner.selectedItemPosition.coerceIn(FREQUENCY_CHOICES.indices)]
        val chosenFrequency = frequencyChoice.second ?: line.parsed.frequency
        val manual = manualDoseFromFields(
            low.text.toString().toDoubleOrNull(),
            high.text.toString().toDoubleOrNull(),
            unit.selectedItem?.toString() ?: line.unitLabel,
            basis.selectedItem?.toString() ?: "per dose",
            chosenFrequency
        )
        if (manual == null) {
            panel.hide()
            return
        }
        // A manually edited amount keeps the picked line's typed maximums and PRN flag.
        val parsed = manual.copy(
            max = line.parsed.max, maxUnit = line.parsed.maxUnit,
            caps = line.parsed.effectiveCaps,
            prn = line.parsed.prn || frequencyChoice.first.contains("PRN"),
            needsReview = line.parsed.needsReview,
            // Editing the fields never promotes the dose (R-D1/R-D5): the
            // manually edited amount keeps the stored line's category.
            category = line.parsed.category,
            original = manual.original + "  (stored line: " + doseDisplayText(line.parsed.original) + ")"
        )
        val result = calculateWithOptionalAge(
            parsed, patientWeightKg(), patientAgeMonths(),
            population = populationSelection().orEmpty(), storedAgeBand = line.ageBand
        )
        showDoseResult(result.calc, result.warnings)
    }

    var lastConversionFormulation: String? = null

    fun applyAutoFill(fill: DoseAutoFill, line: DrugDoseLine?) {
        val sameFormulation = line != null && fill.formulationLabel == lastConversionFormulation
        val keptConcentration = if (sameFormulation && fill.concentrationText.isBlank())
            concentration.text.toString() else fill.concentrationText
        val keptPerVolume = if (sameFormulation && fill.concentrationPerVolumeText.isBlank())
            concentrationPerVolume.text.toString() else fill.concentrationPerVolumeText
        val keptStrength = if (sameFormulation) strength.text.toString() else ""
        lastConversionFormulation = line?.formulationLabel
        settingText = true
        low.setText(fill.lowText)
        high.setText(fill.highText)
        concentration.setText(keptConcentration)
        concentrationPerVolume.setText(keptPerVolume)
        strength.setText(keptStrength)
        settingText = false
        low.isEnabled = fill.computable
        high.isEnabled = fill.computable

        val units = unitsPresent(currentLines())
        if (units.isEmpty()) {
            setAccentItems(unit, listOf("—"))
            unit.isEnabled = false
            lastUnit = null
        } else {
            val idx = units.indexOf(fill.unit).takeIf { it >= 0 } ?: 0
            setAccentItems(unit, units, idx)
            unit.isEnabled = true
            lastUnit = units[idx]
        }

        val basisIdx = DOSE_TIMES.indexOf(fill.basisLabel).takeIf { it >= 0 } ?: 0
        basis.setSelection(basisIdx)
        lastBasis = DOSE_TIMES[basisIdx]
        val freqLabels = FREQUENCY_CHOICES.mapIndexed { i, choice ->
            if (i == 0 && fill.frequencyLabel.isNotBlank()) "Frequency: as stored — ${fill.frequencyLabel}" else choice.first
        }
        setAccentItems(frequencySpinner, freqLabels, 0)
        lastFrequency = freqLabels[0]

        // v59 — Strength dropdown: the strengths stored for THIS formulation in
        // formulations[] first (every form: tablets, liquids, injections,
        // drops, creams, …), plus any concentration parsed from the stored dose
        // lines, plus entering the label by hand. Previously only dose-line
        // text was read, so oral tablet strengths and most other forms offered
        // nothing and the note wrongly said "strength is not stored".
        // The selected formulation drives kind/strengths, not the dose line:
        // a formulation with no stored line borrows another line's amount.
        val selectedFormLabel = formulationSelection() ?: line?.formulationLabel
        val (selectedForm, selectedRoute) = selectedFormLabel?.let { splitFormulationRoute(it) } ?: ("" to "")
        val kind = if (selectedFormLabel != null) formulationKind(selectedForm, selectedRoute) else FormulationKind.OTHER
        val doseBaseUnit = fill.unit.substringBefore("/").ifBlank { "mg" }
        val fromFormulations = selectedFormLabel?.let { strengthsForFormulation(drugFormulations, it) }.orEmpty()
        val fromDoseLines = storedLabelStrengths(doseLines).filter { option ->
            when (kind) {
                FormulationKind.LIQUID, FormulationKind.INJECTION -> option.perVolumeMl != null
                FormulationKind.TABLET, FormulationKind.CAPSULE -> option.perVolumeMl == null
                FormulationKind.OTHER -> true
            }
        }
        strengthOptions = (fromFormulations + fromDoseLines).distinct()
        val strengthLabels = strengthOptions.map { it.label } +
            if (kind == FormulationKind.LIQUID || kind == FormulationKind.INJECTION) {
                "Enter label strength by hand…"
            } else {
                "Enter pack strength by hand…"
            }
        val matchingStrength = strengthOptions.indexOfFirst { option ->
            option.unit == fill.concentrationUnit &&
                fmtFieldVal(option.amount) == fill.concentrationText &&
                option.perVolumeMl?.let { fmtFieldVal(it) } == fill.concentrationPerVolumeText
        }
        // No stored strength auto-filled: select the first stored strength for
        // this formulation instead of leaving "enter by hand" (v59: pick, don't type).
        val strengthIdx = if (matchingStrength >= 0) matchingStrength
            else if (fromFormulations.isNotEmpty()) 0
            else strengthLabels.lastIndex
        setAccentItems(strengthChoice, strengthLabels, strengthIdx)
        strengthChoice.isEnabled = line != null && strengthOptions.isNotEmpty()
        lastStrengthChoice = strengthLabels[strengthIdx]
        selectedStrength = strengthOptions.getOrNull(strengthIdx)

        val concUnits = listOf(
            doseBaseUnit, fill.concentrationUnit,
            if (keptConcentration.isNotBlank()) lastConcentrationUnit else ""
        ).filter { it.isNotBlank() }.distinct()
        val concIdx = concUnits.indexOf(
            fill.concentrationUnit.ifBlank { if (keptConcentration.isNotBlank()) lastConcentrationUnit else doseBaseUnit }
        ).takeIf { it >= 0 } ?: 0
        setAccentItems(concentrationUnit, concUnits, concIdx)
        lastConcentrationUnit = concUnits[concIdx]
        setAccentItems(strengthUnit, listOf(doseBaseUnit), 0)

        concentrationRow.visibility =
            if (kind == FormulationKind.LIQUID || kind == FormulationKind.INJECTION) View.VISIBLE else View.GONE
        strengthBar.visibility =
            if (kind == FormulationKind.TABLET || kind == FormulationKind.CAPSULE) View.VISIBLE else View.GONE
        concentration.isEnabled = concentrationRow.visibility == View.VISIBLE
        concentrationUnit.isEnabled = concentration.isEnabled
        concentrationPerVolume.isEnabled = concentration.isEnabled
        strength.isEnabled = strengthBar.visibility == View.VISIBLE
        strengthUnit.isEnabled = strength.isEnabled
        val storedStrengthsText = if (fromFormulations.isNotEmpty()) {
            "Stored strengths: " + fromFormulations.joinToString(", ") { it.label } + "."
        } else ""
        conversionNote.text = when {
            line == null -> "Select a drug: its formulation strength appears here, in label form."
            kind == FormulationKind.LIQUID ->
                "Syrup/liquid (${selectedFormLabel}): select the strength as printed, e.g. 250 mg per 5 mL. " +
                    if (fill.concentrationLabel.isNotBlank()) "Stored strength auto-filled: ${fill.concentrationLabel}."
                    else if (storedStrengthsText.isNotBlank()) storedStrengthsText
                    else "No strength is stored for this formulation — read it off the bottle; it is kept while you switch regimens."
            kind == FormulationKind.INJECTION ->
                "Injection (${selectedFormLabel}): select the vial strength as printed, e.g. 250 mg per 5 mL. " +
                    if (fill.concentrationLabel.isNotBlank()) "Stored strength auto-filled: ${fill.concentrationLabel}."
                    else if (storedStrengthsText.isNotBlank()) storedStrengthsText
                    else "No strength is stored for this formulation — read it off the vial/ampoule."
            kind == FormulationKind.TABLET ->
                "Tablets (${selectedFormLabel}): select the strength per tablet for a tablet count. " +
                    if (storedStrengthsText.isNotBlank()) storedStrengthsText
                    else "No strength is stored for this formulation — read it off the pack."
            kind == FormulationKind.CAPSULE ->
                "Capsules (${selectedFormLabel}): select the strength per capsule for a capsule count. " +
                    if (storedStrengthsText.isNotBlank()) storedStrengthsText
                    else "No strength is stored for this formulation — read it off the pack."
            else -> "(${selectedFormLabel}): select the strength — no volume/tablet conversion for this form; the calculated dose amount is shown as stored. " +
                if (storedStrengthsText.isNotBlank()) storedStrengthsText
                else "No strength is stored for this formulation."
        }
    }

    fun renderSpecial() {
        specialBox.removeAllViews()
        val sel = populationSelection()
        if (!isSpecialPopulation(sel)) return
        val renal = sel!!.startsWith("Renal impairment")
        val pairs = chosenSections.map { it.heading to it.body }
        val lines = if (renal) renalCautionLines(pairs) else pregnancyCautionLines(pairs)
        val title = if (renal) "RENAL IMPAIRMENT — STORED TEXT" else "PREGNANCY / LACTATION — STORED TEXT"
        specialBox.addView(compactBox(title) {
            if (lines.isEmpty()) {
                addView(TextView(this@fillDoseTool).apply {
                    text = if (renal) {
                        "No renal dose adjustment or renal caution is stored for this drug. The dose above is the age-group dose and is NOT renal-adjusted — check eGFR/CrCl and the local formulary before prescribing."
                    } else {
                        "No pregnancy or breastfeeding text is stored for this drug. The dose above is NOT adjusted for pregnancy — check local guidance."
                    }
                    textSize = ts(TypeScale.SP_BODY_SM)
                    setTextColor(dottedColor())
                    setLineSpacing(0f, 1.28f)
                })
            } else {
                lines.forEach { (heading, line) ->
                    addView(TextView(this@fillDoseTool).apply {
                        text = "$heading: $line"
                        textSize = ts(TypeScale.SP_BODY_SM)
                        setTextColor(fg())
                        setLineSpacing(0f, 1.28f)
                        setPadding(0, dp(4), 0, dp(4))
                        setTextIsSelectable(true)
                    })
                }
                addView(TextView(this@fillDoseTool).apply {
                    text = "Stored text only — no adjustment percentage is calculated. The dose above is not adjusted for this population."
                    textSize = ts(TypeScale.SP_CAPTION_LG)
                    setTextColor(dottedColor())
                    setLineSpacing(0f, 1.22f)
                    setPadding(0, dp(8), 0, 0)
                })
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    lateinit var fillFromLine: (DrugDoseLine, Boolean) -> Unit

    /** Regimen dropdown = stored dose lines for the chosen population/formulation. */
    fun renderOptions() {
        val opts = currentLines()
        if (chosenDrug == null || opts.isEmpty()) {
            setAccentItems(regimen, listOf("Regimen — no stored dosing for this selection"))
            regimen.isEnabled = false
            lastRegimenLabel = null
        } else {
            val labels = opts.map { opt ->
                doseDisplayText(opt.text) +
                    (opt.ageBand?.let { "  · age ${it.label}" } ?: "") +
                    (if (opt.parsed.prn) "  · PRN" else "") +
                    (if (!opt.computable) "  · stored text only" else "") +
                    "  · " + opt.category.label
            }
            val idx = opts.indexOf(picked).takeIf { it >= 0 } ?: 0
            setAccentItems(regimen, labels, idx)
            regimen.isEnabled = true
            lastRegimenLabel = labels[idx]
        }
        renderSpecial()
    }

    fun refreshFormulations(selectFormulation: String? = null) {
        // v59: every stored formulation (formulations[]), not only the ones with
        // a dosing[] line — that is what hid injections, infusions, drops and
        // creams from this dropdown.
        val forms = allFormulationLabels(doseLines, drugFormulations, storedPopulation())
        if (forms.isEmpty()) {
            setAccentItems(formulation, listOf("No formulation stored"))
            formulation.isEnabled = false
            lastFormulation = null
            return
        }
        val idx = forms.indexOf(selectFormulation ?: lastFormulation).takeIf { it >= 0 } ?: 0
        setAccentItems(formulation, forms, idx)
        formulation.isEnabled = true
        lastFormulation = forms[idx]
    }

    // v59: fill the dose for the selected formulation. Exact match first; when
    // the formulation has no stored dose line for this population, borrow the
    // population's first computable line for the AMOUNT only — the strength and
    // conversion still come from the selected formulation, and the result says
    // the amount was borrowed. Never invent a dose line.
    fun fillForFormulation() {
        val exact = defaultDoseLine(currentLines())
        if (exact != null) {
            formulationMismatchWarning = null
            fillFromLine(exact, false)
            return
        }
        val fallback = defaultDoseLine(doseLinesFor(doseLines, storedPopulation(), null))
        if (fallback != null) {
            formulationMismatchWarning =
                "No stored dose line for ${formulationSelection()} in ${storedPopulation() ?: "this population"} — " +
                "the amount shown is from the ${fallback.formulationLabel} line; verify it against the drug page before prescribing."
            fillFromLine(fallback, false)
        } else {
            picked = null
            formulationMismatchWarning = null
            applyAutoFill(clearedDoseAutoFill(), null)
            renderOptions()
            panel.hide()
        }
    }

    fillFromLine = { line, updateSpinners ->
        picked = line
        if (updateSpinners) {
            val pops = (0 until population.adapter.count).map { population.adapter.getItem(it).toString() }
            val popIdx = pops.indexOf(line.population)
            if (popIdx >= 0) {
                lastPopulation = line.population
                population.setSelection(popIdx)
            }
            refreshFormulations(selectFormulation = line.formulationLabel)
        }
        populationExplainerView.text = populationExplainer(populationSelection().orEmpty()) +
            (line.ageBand?.let { " Stored age band: ${it.label}." } ?: "")
        applyAutoFill(doseAutoFillFor(line), line)
        renderOptions()
        calculate()
    }

    // v59: stored treatment duration for the chosen drug in the chosen
    // condition, from the condition's care-path doses (path_step_dose). Where
    // nothing is stored for this drug in this condition, the box says so —
    // no duration is invented, and the generic "review response" text is
    // shown as stored, labelled as not a fixed course length.
    fun refreshConditionDuration() {
        val cond = chosenCondition
        val drug = chosenDrug
        if (cond == null || drug == null) {
            conditionDurationText = null
            conditionText.text = if (cond == null) "No condition selected — duration comes from the drug alone."
            else "${cond.name} — select a drug to see its stored treatment duration."
            return
        }
        lifecycleScope.launch {
            val durations = withContext(Dispatchers.IO) {
                val k = knowledge() ?: return@withContext emptyList<String>()
                val steps = k.pathSteps(cond.id)
                if (steps.isEmpty()) return@withContext emptyList<String>()
                k.pathDoses(steps.map { it.id }).values.flatten()
                    .filter { it.agentRef == drug.id }
                    .mapNotNull { it.durationText?.takeIf { t -> t.isNotBlank() } }
                    .distinct()
            }
            if (chosenCondition?.id != cond.id || chosenDrug?.id != drug.id) return@launch
            conditionDurationText = durations.firstOrNull()
            conditionText.text = when {
                durations.isEmpty() -> "No condition-specific duration stored for ${drug.name} in ${cond.name} — the care path carries no duration for this drug here."
                durations.size == 1 && durations[0] == "review response and continue only if benefit outweighs risk" ->
                    "Treatment duration in ${cond.name}: review response and continue only if benefit outweighs risk — no fixed course length is stored for ${drug.name} here."
                else -> "Treatment duration in ${cond.name}: " + durations.joinToString("; ")
            }
            if (picked != null) calculate()
        }
    }

    fun clearAllAutoFilled() {
        chosenDrug = null
        chosenSections = emptyList()
        doseLines = emptyList()
        drugFormulations = emptyList()
        formulationMismatchWarning = null
        selectedStrength = null
        refreshConditionDuration()
        indications = emptyList()
        picked = null
        suggestions.removeAllViews()
        specialBox.removeAllViews()
        selected.text = "No drug selected yet"
        setAccentItems(indication, listOf("Indication — select a drug first"))
        indication.isEnabled = false
        lastIndication = null
        indicationNote.text = "Indication and regimen appear here from the selected drug's stored data."
        setAccentItems(population, listOf("Population"))
        population.isEnabled = false
        lastPopulation = null
        setAccentItems(formulation, listOf("Formulation"))
        formulation.isEnabled = false
        lastFormulation = null
        populationExplainerView.text =
            "Population comes from the drug's stored dosing lines; formulation lists every stored formulation with its strengths."
        applyAutoFill(clearedDoseAutoFill(), null)
        renderOptions()
        panel.hide()
    }

    fun selectCondition(row: KnowledgeDb.Row) {
        chosenCondition = row
        conditionSuggestions.removeAllViews()
        settingText = true
        conditionSearch.setText(row.name)
        conditionSearch.setSelection(row.name.length)
        settingText = false
        hideKeyboard()
        refreshConditionDuration()
    }

    // v59 (demo behaviour): when a drug is selected, the condition list narrows
    // to only the conditions whose care path prescribes that drug — never every
    // unrelated condition. With no drug selected the full condition search applies.
    // An empty query with a drug selected lists that drug's conditions.
    fun runConditionSearch(q: String) {
        conditionSearchJob?.cancel()
        val drug = chosenDrug
        if (drug == null && q.trim().length < 2) { conditionSuggestions.removeAllViews(); return }
        conditionSearchJob = lifecycleScope.launch {
            delay(180)
            val rows = withContext(Dispatchers.IO) {
                val k = knowledge() ?: return@withContext emptyList<KnowledgeDb.Row>()
                if (drug != null) k.conditionsForDrug(drug.id, q.trim(), 8)
                else k.browse(KnowledgeDb.BrowseSpec(listOf("CON"), q.trim()), 8, 0)
            }
            conditionSuggestions.removeAllViews()
            rows.forEach { row ->
                conditionSuggestions.addView(TextView(this@fillDoseTool).apply {
                    text = row.name
                    textSize = ts(TypeScale.SP_BODY_SM)
                    setTextColor(fg())
                    minHeight = dp(42)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(13), dp(8), dp(13), dp(8))
                    background = rounded(cardBg(), lineColor(), 11)
                    foreground = selectableOverlay()
                    isClickable = true
                    setOnClickListener { selectCondition(row) }
                }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
            }
        }
    }

    fun selectDrug(row: KnowledgeDb.Row) {
        chosenDrug = row
        picked = null
        selected.text = "${row.name} — loading stored dosing…"
        suggestions.removeAllViews()
        settingText = true
        search.setText(row.name)
        search.setSelection(row.name.length)
        settingText = false
        hideKeyboard()
        lifecycleScope.launch {
            val sections = withContext(Dispatchers.IO) { knowledge()?.allSections(row.id).orEmpty() }
            if (chosenDrug?.id != row.id) return@launch
            chosenSections = sections
            val pairs = sections.map { it.heading to it.body }
            doseLines = parseDrugDoseLines(pairs)
            // v59: every stored formulation + its strengths (formulations[]).
            drugFormulations = parseDrugFormulations(pairs)
            // v59 (demo behaviour): a condition picked for a previous drug that
            // this drug's care paths do not prescribe is cleared, not kept —
            // its stored duration would be for the wrong drug.
            val prevCond = chosenCondition
            if (prevCond != null) {
                val related = withContext(Dispatchers.IO) {
                    knowledge()?.isConditionRelatedToDrug(row.id, prevCond.id) ?: false
                }
                if (chosenDrug?.id == row.id && !related) {
                    chosenCondition = null
                    conditionDurationText = null
                    settingText = true
                    conditionSearch.setText("")
                    settingText = false
                    conditionSuggestions.removeAllViews()
                }
            }
            refreshConditionDuration()
            // Offer this drug's related conditions (condition is optional).
            if (chosenCondition == null) runConditionSearch("")
            indications = parseIndications(pairs)
            if (indications.isEmpty()) {
                setAccentItems(indication, listOf("Indication — none stored for this drug"))
                indication.isEnabled = false
                lastIndication = null
                indicationNote.text = "No indication is stored for this drug; the regimen below is its stored dosing."
            } else {
                val labels = indications.map {
                    it.label + if (it.population.isNotBlank()) " (${it.population})" else ""
                }
                setAccentItems(indication, labels, 0)
                indication.isEnabled = true
                lastIndication = labels[0]
                indicationNote.text =
                    "Stored data does not link an indication to one regimen, so the regimen auto-fills by the indication's stated population — verify it fits the indication."
            }
            val pops = populationsPresent(doseLines) + listOf(
                "Renal impairment — cautions only",
                "Pregnancy / lactation — cautions only"
            )
            setAccentItems(population, pops, 0)
            population.isEnabled = doseLines.isNotEmpty()
            lastPopulation = pops.firstOrNull()
            // Age already entered (no weight): a stored age band wins over the default.
            val ageMonths = patientAgeMonths()
            val ageBandLine = if (patientWeightKg() == null && ageMonths != null) {
                selectAgeBandLine(doseLines, ageMonths)
            } else null
            val default = ageBandLine ?: defaultDoseLineForIndication(doseLines, indications.firstOrNull())
            if (default == null) {
                selected.text = "${row.name} — no dosing text shipped for this drug"
                refreshFormulations()
                applyAutoFill(clearedDoseAutoFill(), null)
                renderOptions()
                panel.show(
                    "No stored dosing",
                    "No dosing lines are shipped for ${row.name}. Use the entity page and local formulary; no dose is invented here."
                )
            } else {
                selected.text = "${row.name} — auto-filled; add weight and/or age"
                fillFromLine(default, true)
            }
        }
    }

    fun runSearch(q: String) {
        searchJob?.cancel()
        if (q.trim().length < 2) { suggestions.removeAllViews(); return }
        searchJob = lifecycleScope.launch {
            delay(180)
            val rows = withContext(Dispatchers.IO) {
                knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("DRG"), q.trim()), 8, 0).orEmpty()
            }
            suggestions.removeAllViews()
            rows.forEach { row ->
                suggestions.addView(TextView(this@fillDoseTool).apply {
                    text = row.name
                    textSize = ts(TypeScale.SP_BODY_SM)
                    setTextColor(fg())
                    minHeight = dp(42)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(13), dp(8), dp(13), dp(8))
                    background = rounded(cardBg(), lineColor(), 11)
                    foreground = selectableOverlay()
                    isClickable = true
                    setOnClickListener { selectDrug(row) }
                }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
            }
        }
    }

    // ── Listeners ──
    indication.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = indication.selectedItem?.toString() ?: return
            if (sel == lastIndication || chosenDrug == null) return
            lastIndication = sel
            val chosen = indications.getOrNull(position)
            defaultDoseLineForIndication(doseLines, chosen)?.let { fillFromLine(it, true) }
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    regimen.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = regimen.selectedItem?.toString() ?: return
            if (sel == lastRegimenLabel || chosenDrug == null) return
            lastRegimenLabel = sel
            currentLines().getOrNull(position)?.let { fillFromLine(it, false) }
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    population.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = populationSelection() ?: return
            if (sel == lastPopulation || chosenDrug == null) return
            lastPopulation = sel
            populationExplainerView.text = populationExplainer(sel)
            refreshFormulations()
            fillForFormulation()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    formulation.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = formulationSelection() ?: return
            if (sel == lastFormulation || chosenDrug == null) return
            lastFormulation = sel
            fillForFormulation()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    strengthChoice.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = strengthChoice.selectedItem?.toString() ?: return
            if (sel == lastStrengthChoice) return
            lastStrengthChoice = sel
            val option = strengthOptions.getOrNull(position) ?: return // "enter by hand" keeps fields
            selectedStrength = option
            settingText = true
            if (option.perVolumeMl != null) {
                concentration.setText(fmtFieldVal(option.amount))
                concentrationPerVolume.setText(fmtFieldVal(option.perVolumeMl))
                val units = (0 until concentrationUnit.adapter.count)
                    .map { concentrationUnit.adapter.getItem(it).toString() }
                val idx = units.indexOf(option.unit)
                if (idx >= 0) {
                    lastConcentrationUnit = option.unit
                    concentrationUnit.setSelection(idx)
                }
            } else {
                strength.setText(fmtFieldVal(option.amount))
            }
            settingText = false
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    unit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = unit.selectedItem?.toString() ?: return
            val previous = lastUnit
            if (sel == previous) return
            lastUnit = sel
            if (previous != null) {
                settingText = true
                listOf(low, high).forEach { field ->
                    val v = field.text.toString().toDoubleOrNull()
                    val converted = v?.let { convertMeasuredUnit(it, previous, sel) }
                    if (converted != null) field.setText(fmtFieldVal(converted))
                }
                settingText = false
            }
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    weightUnit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = weightUnit.selectedItem?.toString() ?: return
            if (sel == lastWeightUnit) return
            val v = weight.text.toString().toDoubleOrNull()
            val converted = v?.let { convertMeasuredUnit(it, lastWeightUnit, sel) }
            lastWeightUnit = sel
            if (converted != null) {
                settingText = true
                weight.setText(fmtFieldVal(converted))
                settingText = false
            }
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    ageUnit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = ageUnit.selectedItem?.toString() ?: return
            if (sel == lastAgeUnit) return
            val v = age.text.toString().toDoubleOrNull()
            val converted = v?.let { if (sel == "months") it * 12.0 else it / 12.0 }
            lastAgeUnit = sel
            if (converted != null) {
                settingText = true
                age.setText(fmtFieldVal(converted))
                settingText = false
            }
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    concentrationUnit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = concentrationUnit.selectedItem?.toString() ?: return
            if (sel == lastConcentrationUnit) return
            val v = concentration.text.toString().toDoubleOrNull()
            val converted = v?.let { convertMeasuredUnit(it, lastConcentrationUnit, sel) }
            lastConcentrationUnit = sel
            if (converted != null) {
                settingText = true
                concentration.setText(fmtFieldVal(converted))
                settingText = false
            }
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    basis.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = basis.selectedItem?.toString() ?: return
            if (sel == lastBasis) return
            lastBasis = sel
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    frequencySpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = frequencySpinner.selectedItem?.toString() ?: return
            if (sel == lastFrequency) return
            lastFrequency = sel
            if (picked != null) calculate()
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }

    // Live recalculation. Age alone (no weight) also moves to the stored age-band regimen.
    listOf(low, high, weight, concentration, concentrationPerVolume, strength).forEach { field ->
        field.addTextChangedListener(SimpleTextWatcher {
            if (!settingText && picked != null) calculate()
        })
    }
    age.addTextChangedListener(SimpleTextWatcher {
        if (settingText || picked == null) return@SimpleTextWatcher
        val ageMonths = patientAgeMonths()
        if (patientWeightKg() == null && ageMonths != null) {
            val bandLine = selectAgeBandLine(doseLines, ageMonths, formulationSelection())
            if (bandLine != null && bandLine != picked) {
                fillFromLine(bandLine, true)
                return@SimpleTextWatcher
            }
        }
        calculate()
    })

    clearSearch.setOnClickListener {
        if (search.text.isNullOrEmpty()) {
            if (chosenDrug != null) clearAllAutoFilled()
        } else {
            search.setText("")
        }
    }
    search.addTextChangedListener(SimpleTextWatcher { text ->
        if (settingText) return@SimpleTextWatcher
        if (text.isNullOrBlank()) {
            searchJob?.cancel()
            if (chosenDrug != null) clearAllAutoFilled() else suggestions.removeAllViews()
        } else {
            val drug = chosenDrug
            if (drug != null && text.toString() != drug.name) {
                selected.text = "${drug.name} — dosage below is still this drug's; " +
                    "select another drug or clear the search (✕) to reset it"
            }
            runSearch(text.toString())
        }
    })

    conditionSearch.addTextChangedListener(SimpleTextWatcher { text ->
        if (settingText) return@SimpleTextWatcher
        if (text.isNullOrBlank()) {
            conditionSearchJob?.cancel()
            if (chosenCondition != null) {
                chosenCondition = null
                refreshConditionDuration()
                if (picked != null) calculate()
            }
            // Condition is optional: with a drug selected, an empty search shows
            // that drug's related conditions; with no drug, the list clears.
            if (chosenDrug != null) runConditionSearch("") else conditionSuggestions.removeAllViews()
        } else {
            runConditionSearch(text.toString())
        }
    })

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })

    // v59: deep link from a condition's care path — pre-select the condition
    // and drug once, then clear the pending values so a rebuild does not re-apply them.
    val pendingDrug = pendingDoseDrugId?.let { knowledge()?.entity(it) }
    val pendingCondition = pendingDoseConditionId?.let { knowledge()?.entity(it) }
    pendingDoseDrugId = null
    pendingDoseConditionId = null
    if (pendingCondition != null) {
        selectCondition(KnowledgeDb.Row(pendingCondition.id, pendingCondition.name, pendingCondition.type, pendingCondition.subtitle, pendingCondition.system))
    }
    if (pendingDrug != null) {
        selectDrug(KnowledgeDb.Row(pendingDrug.id, pendingDrug.name, pendingDrug.type, pendingDrug.subtitle, pendingDrug.system))
    }
}


// ═══════════════════════════ Infusion ═══════════════════════════

private val AMOUNT_UNITS = listOf("mg", "mcg", "ng", "g", "units", "IU", "mEq", "mmol")
private val VOLUME_UNITS = listOf("mL", "dL", "L")
private val INFUSION_TIMES = listOf("/min", "/hour", "/day")
private val PUMP_TIMES = listOf("/hour", "/min", "/day")

/** Factor to the family's base unit (mcg for mass). Units, IU, mEq and mmol are their own families. */
private fun amountFactor(unit: String): Double = when (unit) {
    "ng" -> 0.001
    "mg" -> 1000.0
    "g" -> 1_000_000.0
    else -> 1.0
}

private fun amountFamily(unit: String): String = if (unit in MASS_STEPS) "mass" else unit
private fun volumeMl(unit: String): Double = when (unit) { "dL" -> 100.0; "L" -> 1000.0; else -> 1.0 }
private fun timeMin(unit: String): Double = when (unit) { "/hour" -> 60.0; "/day" -> 1440.0; "hour" -> 60.0; "day" -> 1440.0; else -> 1.0 }



