package com.pathogenguide.app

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
 * v56 dose calculator (problems 1–8). Structure, top to bottom:
 *  1. Drug search bar at the top. Selecting a drug auto-fills population, formulation and
 *     dosage from its stored dosing lines — the only thing left to enter is weight (plus a
 *     syrup/injection concentration read off the label when none is stored).
 *  2. Population + formulation dropdowns, limited to values present in the drug's data,
 *     painted in the theme accent. Changing either auto-fills that combination's dose.
 *  3. Stored dose lines for the chosen combination (tap another to use it).
 *  4. Dosage bar: lower – upper range with a narrow unit dropdown inside its right end;
 *     units limited to those the chosen lines use. Basis + frequency recalculate.
 *  5. Weight bar with kg/g selector inside. Per-kg doses are calculated from weight and
 *     frequency — the entered mg/kg is never echoed back as the answer.
 *  6. Formulation conversion: syrup/liquid/injection → final mL; tablet/capsule → count
 *     when a strength is entered. No concentration/strength is invented.
 * Clearing the search clears every auto-filled field.
 */
internal fun MainActivity.fillDoseTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Drug dose calculator"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(4))
    })
    body.addView(TextView(this).apply {
        text = "Search a drug: population, formulation and dosage fill in from its stored data. " +
            "You only add the patient's weight."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(10))
    })

    // ── 1 · Search bar (top) with a clear button inside its right end ──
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
        setPadding(0, dp(4), dp(4), dp(4))
        addView(search, LinearLayout.LayoutParams(0, dp(44), 1f))
        addView(clearSearch, LinearLayout.LayoutParams(dp(44), dp(44)))
    }
    body.addView(labelledBox("1 · SEARCH DRUG") {
        addView(searchBar, LinearLayout.LayoutParams(-1, dp(52)))
    }, LinearLayout.LayoutParams(-1, -2))

    val suggestions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(suggestions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    val selected = TextView(this).apply {
        text = "No drug selected yet"
        textSize = ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        setPadding(0, dp(8), 0, dp(4))
    }
    body.addView(selected)

    // ── 2 · Population + formulation, from the drug's stored lines only ──
    val population = accentSpinnerOf(listOf("Select a drug first")).apply { isEnabled = false }
    val formulation = accentSpinnerOf(listOf("Select a drug first")).apply { isEnabled = false }
    val populationExplainerView = TextView(this).apply {
        text = "Population and formulation appear here from the selected drug's stored dosing lines."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(8), 0, 0)
    }
    body.addView(labelledBox("2 · POPULATION · FORMULATION") {
        addView(population, LinearLayout.LayoutParams(-1, dp(50)))
        addView(formulation, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        addView(populationExplainerView)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    // Stored dose lines for the chosen population/formulation + special-population cautions.
    val optionBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(optionBox)
    val specialBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(specialBox)

    // ── 3 · Dosage: lower – upper in one bar, narrow unit dropdown inside its right end ──
    val low = numField("Dose").apply { isEnabled = false }
    val high = numField("Up to").apply { isEnabled = false }
    val unit = accentSpinnerOf(listOf("—")).apply { isEnabled = false }
    val unitLabel = TextView(this).apply {
        text = "Select a drug and only its stored units are offered."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(8), 0, 0)
    }
    val basis = accentSpinnerOf(DOSE_TIMES)
    val frequencySpinner = accentSpinnerOf(FREQUENCY_CHOICES.map { it.first })
    body.addView(labelledBox("3 · DOSAGE (AUTO-FILLED)") {
        addView(doseRangeInputBar(low, high, unit), LinearLayout.LayoutParams(-1, dp(50)))
        val basisRow = LinearLayout(this@fillDoseTool).apply { orientation = LinearLayout.HORIZONTAL }
        basisRow.addView(basis, LinearLayout.LayoutParams(0, dp(50), 0.85f))
        basisRow.addView(frequencySpinner, LinearLayout.LayoutParams(0, dp(50), 1.6f).apply {
            marginStart = dp(6)
        })
        addView(basisRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
        addView(unitLabel)
        addView(TextView(this@fillDoseTool).apply {
            text = "A stored range calculates both its lower and upper amount. Changing the " +
                "frequency recalculates per-dose, daily-total and per-hour amounts."
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(primary())
            setLineSpacing(0f, 1.22f)
            setPadding(0, dp(6), 0, 0)
        })
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

    // ── 4 · Weight: the one input left after selecting a drug ──
    val weight = numField("Patient weight")
    val weightUnit = accentSpinnerOf(listOf("kg", "g"))
    body.addView(labelledBox("4 · PATIENT WEIGHT", "Needed for per-kg doses; the amount is calculated from it.") {
        addView(measuredInputBar(weight, weightUnit, unitWidthDp = 76), LinearLayout.LayoutParams(-1, dp(50)))
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    // ── 5 · Formulation conversion: final mL for liquids/injections, count for solids ──
    val concentration = numField("Concentration").apply { isEnabled = false }
    val concentrationUnit = accentSpinnerOf(listOf("mg/mL")).apply { isEnabled = false }
    val concentrationBar = measuredInputBar(concentration, concentrationUnit, unitWidthDp = 104)
    val strength = numField("Strength per tablet/capsule (optional)").apply { isEnabled = false }
    val strengthUnit = accentSpinnerOf(listOf("mg")).apply { isEnabled = false }
    val strengthBar = measuredInputBar(strength, strengthUnit, unitWidthDp = 76)
    val conversionNote = TextView(this).apply {
        text = "Select a drug: its formulation and conversion appear here."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(8), 0, 0)
    }
    body.addView(labelledBox("5 · FORMULATION — FINAL AMOUNT") {
        addView(concentrationBar, LinearLayout.LayoutParams(-1, dp(50)))
        addView(strengthBar, LinearLayout.LayoutParams(-1, dp(50)))
        addView(conversionNote)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    concentrationBar.visibility = View.GONE
    strengthBar.visibility = View.GONE

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    // ── State ──
    var chosenDrug: KnowledgeDb.Row? = null
    var chosenSections: List<KnowledgeDb.Section> = emptyList()
    var doseLines: List<DrugDoseLine> = emptyList()
    var picked: DrugDoseLine? = null
    var searchJob: Job? = null
    var settingText = false
    // Last values the spinners were set to programmatically, so their listeners only react
    // to real user changes (Android also fires them for programmatic selections).
    var lastPopulation: String? = null
    var lastFormulation: String? = null
    var lastUnit: String? = null
    var lastWeightUnit = "kg"
    var lastConcentrationUnit = "mg"
    var lastBasis: String? = null
    var lastFrequency: String? = null

    fun populationSelection(): String? = population.selectedItem?.toString()
    fun formulationSelection(): String? = formulation.selectedItem?.toString()
    fun isSpecialPopulation(sel: String?): Boolean =
        sel != null && (sel.startsWith("Renal impairment") || sel.startsWith("Pregnancy"))
    /** Stored population to filter by; null in the renal/pregnancy cautions view. */
    fun storedPopulation(): String? =
        populationSelection()?.takeIf { it in populationsPresent(doseLines) }
    fun currentLines(): List<DrugDoseLine> =
        doseLinesFor(doseLines, storedPopulation(), formulationSelection())

    fun rangeText(range: AmountRange): String =
        if (range.high == null || range.high == range.low) fmtVal(range.low)
        else "${fmtVal(range.low)} – ${fmtVal(range.high)}"

    fun showDoseResult(calc: DoseCalc) {
        val warnings = calc.warnings.toMutableList()
        when {
            populationSelection()?.startsWith("Renal impairment") == true -> warnings.add(
                "Renal impairment: this amount is NOT renal-adjusted. No renal dose adjustment is stored for this drug — check eGFR/CrCl, the stored renal cautions above and the local formulary."
            )
            populationSelection()?.startsWith("Pregnancy") == true -> warnings.add(
                "Pregnancy / lactation: this amount is NOT adjusted for pregnancy. Check the stored pregnancy text above and local guidance."
            )
        }
        // Formulation conversion from the CALCULATED amount (weight/frequency applied).
        var headline = calc.headline
        val rows = calc.rows.toMutableList()
        val line = picked
        val amount = calc.perDose ?: calc.perDay
        if (line != null && amount != null && calc.unit.isNotBlank()) {
            val perWhat = if (calc.perDose != null) "per dose" else "per day"
            val insertAt = if (rows.isNotEmpty() && rows.last().first == "Stored") rows.size - 1 else rows.size
            when (formulationKind(line.formulation, line.route)) {
                FormulationKind.LIQUID, FormulationKind.INJECTION -> {
                    val conc = concentration.text.toString().toDoubleOrNull()
                    val volume = volumeMlForDose(amount, calc.unit, conc, lastConcentrationUnit)
                    if (volume != null) {
                        rows.add(insertAt, "Final volume" to "${rangeText(volume)} mL $perWhat")
                        if (calc.perDose != null) headline += "  =  ${rangeText(volume)} mL"
                    } else if (conc == null) {
                        warnings.add(
                            "Enter the concentration from the ${if (formulationKind(line.formulation, line.route) == FormulationKind.LIQUID) "bottle" else "vial"} label to get the final mL — no concentration is stored for this drug, so none is assumed."
                        )
                    } else {
                        warnings.add("That concentration unit cannot convert to ${calc.unit}; check the concentration against the label.")
                    }
                }
                FormulationKind.TABLET, FormulationKind.CAPSULE -> {
                    val per = strength.text.toString().toDoubleOrNull()
                    val count = countForDose(amount, calc.unit, per, strengthUnit.selectedItem?.toString() ?: calc.unit)
                    if (count != null) {
                        val noun = if (formulationKind(line.formulation, line.route) == FormulationKind.TABLET) "Tablets" else "Capsules"
                        rows.add(insertAt, noun to "${rangeText(count)} $perWhat")
                    }
                }
                FormulationKind.OTHER -> Unit
            }
        }
        if (rows.isEmpty()) {
            panel.show(
                headline, calc.detail,
                if (warnings.isEmpty()) "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing."
                else warnings.joinToString("\n"),
                calc.formula
            )
        } else {
            panel.showRows(
                headline, rows, warnings,
                "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing.",
                calc.formula
            )
        }
    }

    fun calculate() {
        val line = picked
        if (line == null) {
            panel.show("Select a drug", "Search at the top and select a drug; its population, formulation and dosage fill in automatically.")
            return
        }
        if (!line.computable && low.text.isNullOrBlank()) {
            panel.show(
                "Stored text only",
                line.label.replace("{{", "").replace("}}", ""),
                "This line is not parsed into a number: ${line.parsed.reason}. No calculated dose is shown.",
                "No calculation performed."
            )
            return
        }
        val w = weightInKg(weight.text.toString().toDoubleOrNull(), lastWeightUnit)
        val chosenFrequency = FREQUENCY_CHOICES[frequencySpinner.selectedItemPosition.coerceIn(FREQUENCY_CHOICES.indices)].second
            ?: line.parsed.frequency
        val manual = manualDoseFromFields(
            low.text.toString().toDoubleOrNull(),
            high.text.toString().toDoubleOrNull(),
            unit.selectedItem?.toString() ?: line.unitLabel,
            basis.selectedItem?.toString() ?: "per dose",
            chosenFrequency
        )
        if (manual == null) {
            // Mid-typing / cleared dose: hide rather than echoing or erroring.
            panel.hide()
            return
        }
        // A manually edited amount keeps the picked line's stated maximum and needs-review flag.
        val parsed = manual.copy(
            max = line.parsed.max, maxUnit = line.parsed.maxUnit,
            needsReview = line.parsed.needsReview,
            original = manual.original + "  (stored line: " + line.parsed.original + ")"
        )
        showDoseResult(calculateStoredDose(parsed, w))
    }

    /** Applies an auto-fill (or the cleared state) to the dosage/conversion fields. */
    var lastConversionFormulation: String? = null

    fun applyAutoFill(fill: DoseAutoFill, line: DrugDoseLine?) {
        // A concentration/strength read off the label survives switching dose lines within
        // the same formulation; clearing the drug (line == null) always clears it.
        val sameFormulation = line != null && fill.formulationLabel == lastConversionFormulation
        val keptConcentration = if (sameFormulation && fill.concentrationText.isBlank())
            concentration.text.toString() else fill.concentrationText
        val keptStrength = if (sameFormulation) strength.text.toString() else ""
        lastConversionFormulation = line?.formulationLabel
        settingText = true
        low.setText(fill.lowText)
        high.setText(fill.highText)
        concentration.setText(keptConcentration)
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
        val drugName = chosenDrug?.name
        unitLabel.text = when {
            drugName == null -> "Select a drug and only its stored units are offered."
            units.isEmpty() -> "No computable stored dose for this population/formulation; the stored text is shown verbatim."
            else -> "Units from $drugName's stored ${fill.formulationLabel} doses only: ${units.joinToString(", ")}."
        }

        val basisIdx = DOSE_TIMES.indexOf(fill.basisLabel).takeIf { it >= 0 } ?: 0
        basis.setSelection(basisIdx)
        lastBasis = DOSE_TIMES[basisIdx]
        val freqLabels = FREQUENCY_CHOICES.mapIndexed { i, choice ->
            if (i == 0 && fill.frequencyLabel.isNotBlank()) "Frequency: as stored — ${fill.frequencyLabel}" else choice.first
        }
        setAccentItems(frequencySpinner, freqLabels, 0)
        lastFrequency = freqLabels[0]

        // Conversion box follows the formulation kind; concentration/strength units are
        // limited to the dose unit (plus a stored concentration unit when one exists).
        val kind = line?.let { formulationKind(it.formulation, it.route) } ?: FormulationKind.OTHER
        val doseBaseUnit = fill.unit.substringBefore("/").ifBlank { "mg" }
        val concUnits = listOf(
            doseBaseUnit, fill.concentrationUnit,
            if (keptConcentration.isNotBlank()) lastConcentrationUnit else ""
        ).filter { it.isNotBlank() }.distinct()
        val concIdx = concUnits.indexOf(
            fill.concentrationUnit.ifBlank { if (keptConcentration.isNotBlank()) lastConcentrationUnit else doseBaseUnit }
        ).takeIf { it >= 0 } ?: 0
        setAccentItems(concentrationUnit, concUnits.map { "$it/mL" }, concIdx)
        lastConcentrationUnit = concUnits[concIdx]
        setAccentItems(strengthUnit, listOf(doseBaseUnit), 0)

        concentrationBar.visibility =
            if (kind == FormulationKind.LIQUID || kind == FormulationKind.INJECTION) View.VISIBLE else View.GONE
        strengthBar.visibility =
            if (kind == FormulationKind.TABLET || kind == FormulationKind.CAPSULE) View.VISIBLE else View.GONE
        concentration.isEnabled = concentrationBar.visibility == View.VISIBLE
        concentrationUnit.isEnabled = concentration.isEnabled
        strength.isEnabled = strengthBar.visibility == View.VISIBLE
        strengthUnit.isEnabled = strength.isEnabled
        conversionNote.text = when {
            line == null -> "Select a drug: its formulation and conversion appear here."
            kind == FormulationKind.LIQUID ->
                "Syrup/liquid (${line.formulationLabel}): final mL = calculated dose ÷ concentration. " +
                    if (fill.concentrationText.isNotBlank()) "Concentration auto-filled from the stored text."
                    else "No concentration is stored for this drug — enter it from the bottle label (e.g. 250 mg/5 mL is entered as 50 mg/mL); it is kept while you switch dose lines."
            kind == FormulationKind.INJECTION ->
                "Injection (${line.formulationLabel}): final mL = calculated dose ÷ concentration. " +
                    if (fill.concentrationText.isNotBlank()) "Concentration auto-filled from the stored text."
                    else "No concentration is stored for this drug — enter it from the vial/ampoule label."
            kind == FormulationKind.TABLET ->
                "Tablets (${line.formulationLabel}): the calculated dose amount is the answer. " +
                    "Optionally enter the strength per tablet from the pack to also get a tablet count — strength is not stored."
            kind == FormulationKind.CAPSULE ->
                "Capsules (${line.formulationLabel}): the calculated dose amount is the answer. " +
                    "Optionally enter the strength per capsule from the pack to also get a capsule count — strength is not stored."
            else -> "No volume/tablet conversion for ${line.formulationLabel}; the calculated dose amount is shown as stored."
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
        specialBox.addView(labelledBox(title) {
            if (lines.isEmpty()) {
                addView(TextView(this@fillDoseTool).apply {
                    text = if (renal) {
                        "No renal dose adjustment or renal caution is stored for this drug. The dose lines above are the age-group doses and are NOT renal-adjusted — check eGFR/CrCl and the local formulary before prescribing."
                    } else {
                        "No pregnancy or breastfeeding text is stored for this drug. The dose lines above are NOT adjusted for pregnancy — check local guidance."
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
                    text = "Stored text only — no adjustment percentage is calculated. The dose lines above are not adjusted for this population."
                    textSize = ts(TypeScale.SP_CAPTION_LG)
                    setTextColor(dottedColor())
                    setLineSpacing(0f, 1.22f)
                    setPadding(0, dp(8), 0, 0)
                })
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    // Assigned below, after renderOptions/refreshFormulations: the three call each other.
    lateinit var fillFromLine: (DrugDoseLine, Boolean) -> Unit

    fun renderOptions() {
        optionBox.removeAllViews()
        if (chosenDrug == null) return
        val opts = currentLines()
        if (opts.isEmpty()) {
            optionBox.addView(TextView(this).apply {
                text = "No dosing text is shipped for this drug/population/formulation. Use the entity page and local formulary."
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(muted())
                setPadding(0, dp(8), 0, dp(8))
            })
            renderSpecial()
            return
        }
        val sel = populationSelection()
        optionBox.addView(TextView(this).apply {
            text = when {
                sel?.startsWith("Renal impairment") == true ->
                    "STORED DOSE LINES  (age-group doses — NOT renal-adjusted)"
                sel?.startsWith("Pregnancy") == true ->
                    "STORED DOSE LINES  (age-group doses — NOT adjusted for pregnancy)"
                else -> "STORED DOSE LINES — $sel · ${formulationSelection()}"
            }
            textSize = ts(TypeScale.SP_LABEL)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(9), 0, dp(5))
        })
        opts.take(12).forEach { opt ->
            val isPicked = opt == picked
            optionBox.addView(TextView(this).apply {
                val freqText = opt.parsed.frequency?.let { "  ·  ${it.label}" }.orEmpty()
                text = when (opt.parsed.kind) {
                    StoredDoseKind.PARSED -> opt.label + freqText
                    StoredDoseKind.RANGE -> opt.label + "  · range" + freqText
                    StoredDoseKind.NOT_PARSED -> opt.label + "  · stored text only"
                }
                textSize = ts(TypeScale.SP_BODY_SM)
                setTypeface(typeface, if (isPicked) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(
                    when {
                        isPicked -> dosingSelectionColor()
                        opt.parsed.needsReview -> dottedColor()
                        else -> fg()
                    }
                )
                background = rounded(
                    if (isPicked) blend(surfaceSoft(), accent(), if (dark) 0.20f else 0.24f) else cardBg(),
                    if (isPicked) accent() else lineColor(), 11, if (isPicked) 2 else 1
                )
                foreground = selectableOverlay()
                minHeight = dp(42)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener { fillFromLine(opt, false) }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
        }
        if (opts.size > 12) {
            optionBox.addView(TextView(this).apply {
                text = "+ ${opts.size - 12} more stored lines on the drug page."
                textSize = ts(TypeScale.SP_CAPTION_LG)
                setTextColor(muted())
                setPadding(0, dp(2), 0, dp(6))
            })
        }
        renderSpecial()
    }

    /** Formulation options for the current population, limited to the drug's stored lines. */
    fun refreshFormulations(selectFormulation: String? = null) {
        val forms = formulationsPresent(doseLines, storedPopulation())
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

    /** Auto-fills every field from [line]; optionally moves the population/formulation spinners. */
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
        populationExplainerView.text = populationExplainer(populationSelection().orEmpty())
        applyAutoFill(doseAutoFillFor(line), line)
        renderOptions()
        calculate()
    }

    /** v56 #7: clearing the search clears the drug and every auto-filled field. */
    fun clearAllAutoFilled() {
        chosenDrug = null
        chosenSections = emptyList()
        doseLines = emptyList()
        picked = null
        suggestions.removeAllViews()
        optionBox.removeAllViews()
        specialBox.removeAllViews()
        selected.text = "No drug selected yet"
        setAccentItems(population, listOf("Select a drug first"))
        population.isEnabled = false
        lastPopulation = null
        setAccentItems(formulation, listOf("Select a drug first"))
        formulation.isEnabled = false
        lastFormulation = null
        populationExplainerView.text =
            "Population and formulation appear here from the selected drug's stored dosing lines."
        applyAutoFill(clearedDoseAutoFill(), null)
        panel.hide()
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
            if (chosenDrug?.id != row.id) return@launch // cleared/replaced while loading
            chosenSections = sections
            doseLines = parseDrugDoseLines(sections.map { it.heading to it.body })
            val pops = populationsPresent(doseLines) + listOf(
                "Renal impairment — cautions only",
                "Pregnancy / lactation — cautions only"
            )
            setAccentItems(population, pops, 0)
            population.isEnabled = doseLines.isNotEmpty()
            lastPopulation = pops.firstOrNull()
            val default = defaultDoseLine(doseLines)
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
                selected.text = "${row.name} — auto-filled from stored data; add weight"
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
    population.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = populationSelection() ?: return
            if (sel == lastPopulation || chosenDrug == null) return
            lastPopulation = sel
            populationExplainerView.text = populationExplainer(sel)
            refreshFormulations()
            defaultDoseLine(currentLines())?.let { fillFromLine(it, false) }
                ?: run { picked = null; applyAutoFill(clearedDoseAutoFill(), null); renderOptions(); panel.hide() }
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    formulation.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = formulationSelection() ?: return
            if (sel == lastFormulation || chosenDrug == null) return
            lastFormulation = sel
            defaultDoseLine(currentLines())?.let { fillFromLine(it, false) }
                ?: run { picked = null; applyAutoFill(clearedDoseAutoFill(), null); renderOptions(); panel.hide() }
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }
    unit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = unit.selectedItem?.toString() ?: return
            val previous = lastUnit
            if (sel == previous) return
            lastUnit = sel
            // Re-express the entered amount in the new unit (500 mg → 500,000 mcg) instead
            // of silently changing its meaning; mg ↔ mg/kg keeps the number and the weight
            // calculation then applies.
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
    concentrationUnit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            val sel = concentrationUnit.selectedItem?.toString()?.substringBefore("/") ?: return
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

    // Live recalculation: entering weight (the one remaining input) updates the answer.
    listOf(low, high, weight, concentration, strength).forEach { field ->
        field.addTextChangedListener(SimpleTextWatcher {
            if (!settingText && picked != null) calculate()
        })
    }

    clearSearch.setOnClickListener {
        if (search.text.isNullOrEmpty()) {
            if (chosenDrug != null) clearAllAutoFilled()
        } else {
            search.setText("") // watcher clears the auto-filled dosage (v56 #7)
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

    body.addView(primaryButton("Calculate") { calculate() }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(12) })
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



