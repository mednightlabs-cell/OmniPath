package com.pathogenguide.app

import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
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

private val DOSE_UNITS = DOSE_UNIT_ORDER
private val DOSE_TIMES = listOf("per dose", "/day (daily total)", "/hour", "/min")
private val POPULATIONS = listOf("Adult", "Child", "Neonate", "Pregnancy / lactation", "Renal impairment")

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

private class DoseOption(val label: String, val parsed: StoredDose)

private fun doseOptions(sections: List<KnowledgeDb.Section>, populationKeys: List<String>): Pair<List<DoseOption>, Boolean> {
    val all = ArrayList<Pair<String, String>>()
    sections.filter { it.heading.startsWith("Dosing", ignoreCase = true) }.forEach { s ->
        s.body.lines().map { it.trim().trimStart('•').trim() }.filter { it.isNotEmpty() }.forEach { rawLine ->
            val line = rawLine.substringBefore(" — ").trim()
            val prefix = line.substringBefore(":", "").trim()
            val rest = if (line.contains(":")) line.substringAfter(":").trim() else line
            rest.split(";").map { it.trim() }.filter { it.isNotEmpty() }.forEach { piece ->
                all.add(prefix to piece)
            }
        }
    }
    val keyed = all.filter { (prefix, piece) ->
        val hay = "$prefix $piece".lowercase(Locale.ROOT)
        populationKeys.any { hay.contains(it) }
    }
    val usedAll = keyed.isEmpty()
    val chosen = if (usedAll) all else keyed
    return chosen.map { (prefix, piece) ->
        val label = if (prefix.isBlank()) piece else "$prefix: $piece"
        DoseOption(label, parseStoredDoseLine(piece))
    }.distinctBy { it.label } to usedAll
}

/** Every unit this drug's stored dose lines actually use (iteration #12: no unrelated units). */
private fun drugUnits(sections: List<KnowledgeDb.Section>): List<String> {
    val (all, _) = doseOptions(sections, emptyList())
    val present = all.mapNotNull { opt ->
        val p = opt.parsed
        if (p.kind == StoredDoseKind.NOT_PARSED || p.unit.isBlank()) null
        else p.unit + if (p.perKg) "/kg" else ""
    }
    return doseUnitsPresent(present)
}

private fun manualDoseFromFields(
    low: Double?, high: Double?, unit: String, time: String, frequency: DoseFrequency?
): StoredDose? {
    if (low == null || low <= 0.0) return null
    val base = unit.substringBefore("/")
    val basisTime = when {
        time.startsWith("/day") -> "/day"
        time.startsWith("/hour") -> "/hour"
        time.startsWith("/min") -> "/min"
        else -> "per dose"
    }
    return StoredDose(
        kind = if (high == null || high <= 0.0) StoredDoseKind.PARSED else StoredDoseKind.RANGE,
        original = if (high == null || high <= 0.0) "$low $unit $time" else "$low-$high $unit $time",
        low = low,
        high = high?.takeIf { it > 0.0 },
        unit = base,
        perKg = unit.endsWith("/kg"),
        time = basisTime,
        frequency = frequency
    )
}

internal fun MainActivity.fillDoseTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Drug dose calculator"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(8))
    })

    // Age group in the main colour with a short explainer inside the box (iteration #12).
    val population = spinnerOf(POPULATIONS)
    val populationExplainerView = TextView(this).apply {
        text = populationExplainer(POPULATIONS[0])
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(8), 0, 0)
    }
    body.addView(labelledBox("AGE GROUP") {
        addView(population, LinearLayout.LayoutParams(-1, dp(50)))
        addView(populationExplainerView)
    }, LinearLayout.LayoutParams(-1, -2))

    val search = EditText(this).apply {
        hint = "Search drug name…"
        isSingleLine = true
        setTextColor(fg())
        setHintTextColor(muted())
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        textSize = ts(TypeScale.SP_BODY_MD)
        setPadding(dp(14), 0, dp(14), 0)
    }
    body.addView(search, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(10) })

    val suggestions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(suggestions)

    val selected = TextView(this).apply {
        text = "No drug selected — manual entry below"
        textSize = ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        setPadding(0, dp(10), 0, dp(4))
    }
    body.addView(selected)

    val optionBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(optionBox)

    // Stored renal / pregnancy cautions (iteration #14), shown under the dose lines.
    val specialBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(specialBox)

    val weight = numField("Patient weight (kg)")
    body.addView(labelledBox("PATIENT WEIGHT", "Needed for per-kg doses; the amount is calculated from it.") {
        addView(weight, LinearLayout.LayoutParams(-1, dp(50)))
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

    val low = numField("Dose")
    val high = numField("Up to (optional)")
    body.addView(labelledBox("DOSE AMOUNT") {
        val doseRow = LinearLayout(this@fillDoseTool).apply { orientation = LinearLayout.HORIZONTAL }
        doseRow.addView(low, LinearLayout.LayoutParams(0, dp(50), 1f))
        doseRow.addView(high, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        addView(doseRow, LinearLayout.LayoutParams(-1, -2))
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    val unitLabel = TextView(this).apply {
        text = "Select a drug and only its stored units are offered."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, 0, 0, dp(8))
    }
    val unit = spinnerOf(DOSE_UNITS, 6)
    val time = spinnerOf(DOSE_TIMES)
    val frequencySpinner = spinnerOf(FREQUENCY_CHOICES.map { it.first })
    body.addView(labelledBox("UNIT · PER DAY / HOUR · FREQUENCY") {
        addView(unitLabel)
        val unitRow = LinearLayout(this@fillDoseTool).apply { orientation = LinearLayout.HORIZONTAL }
        unitRow.addView(unit, LinearLayout.LayoutParams(0, dp(50), 1f))
        unitRow.addView(time, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        addView(unitRow, LinearLayout.LayoutParams(-1, -2))
        addView(frequencySpinner, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })
        addView(TextView(this@fillDoseTool).apply {
            text = "Changing the frequency recalculates the per-dose, daily-total and per-hour amounts."
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(primary())
            setLineSpacing(0f, 1.22f)
            setPadding(0, dp(8), 0, 0)
        })
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    var chosenDrug: KnowledgeDb.Row? = null
    var chosenSections: List<KnowledgeDb.Section> = emptyList()
    var picked: DoseOption? = null
    var searchJob: Job? = null
    var settingText = false

    fun populationName(): String = POPULATIONS[population.selectedItemPosition.coerceIn(POPULATIONS.indices)]

    fun showDoseResult(calc: DoseCalc) {
        val warnings = calc.warnings.toMutableList()
        when (populationName()) {
            "Renal impairment" -> warnings.add(
                "Renal impairment: this amount is NOT renal-adjusted. No renal dose adjustment is stored for this drug — check eGFR/CrCl, the stored renal cautions above and the local formulary."
            )
            "Pregnancy / lactation" -> warnings.add(
                "Pregnancy / lactation: this amount is NOT adjusted for pregnancy. Check the stored pregnancy text above and local guidance."
            )
        }
        if (calc.rows.isEmpty()) {
            panel.show(
                calc.headline, calc.detail,
                if (warnings.isEmpty()) "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing."
                else warnings.joinToString("\n"),
                calc.formula
            )
        } else {
            panel.showRows(
                calc.headline, calc.rows, warnings,
                "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing.",
                calc.formula
            )
        }
    }

    fun calculate() {
        val w = weight.text.toString().toDoubleOrNull()
        val chosenFrequency = FREQUENCY_CHOICES[frequencySpinner.selectedItemPosition.coerceIn(FREQUENCY_CHOICES.indices)].second
            ?: picked?.parsed?.frequency
        val manual = manualDoseFromFields(
            low.text.toString().toDoubleOrNull(),
            high.text.toString().toDoubleOrNull(),
            unit.selectedItem?.toString() ?: "mg",
            time.selectedItem?.toString() ?: "per dose",
            chosenFrequency
        )
        // A manually edited amount keeps the picked line's stated maximum and needs-review flag.
        val parsed = if (manual != null && picked != null) {
            manual.copy(
                max = picked!!.parsed.max, maxUnit = picked!!.parsed.maxUnit,
                needsReview = picked!!.parsed.needsReview,
                original = manual.original + "  (stored line: " + picked!!.parsed.original + ")"
            )
        } else manual ?: picked?.parsed
        if (parsed == null) {
            panel.show("Select or enter a dose", "Choose a stored dose line or enter dose fields manually.")
            return
        }
        showDoseResult(calculateStoredDose(parsed, w))
    }

    fun setUnitOptions(units: List<String>, selectUnit: String?) {
        val options = if (units.isEmpty()) DOSE_UNITS else units
        unit.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        val idx = options.indexOf(selectUnit).takeIf { it >= 0 } ?: 0
        unit.setSelection(idx)
        val drugName = chosenDrug?.name
        unitLabel.text = when {
            drugName == null -> "Select a drug and only its stored units are offered."
            units.isEmpty() -> "No computable stored dose for $drugName; all units shown for manual entry."
            else -> "Units from $drugName's stored doses only: ${options.joinToString(", ")}."
        }
    }

    fun setFieldsFrom(opt: DoseOption) {
        settingText = true
        val p = opt.parsed
        if (p.kind == StoredDoseKind.NOT_PARSED || p.low == null) {
            low.setText("")
            high.setText("")
            panel.show(
                "Stored text only",
                p.original.replace("{{", "").replace("}}", ""),
                "This line is not parsed into a number: ${p.reason}. No calculated dose is shown.",
                "No calculation performed."
            )
        } else {
            low.setText(fmtVal(p.low))
            high.setText(p.high?.let { fmtVal(it) }.orEmpty())
            val u = p.unit + if (p.perKg) "/kg" else ""
            val currentUnits = (0 until unit.adapter.count).map { unit.adapter.getItem(it).toString() }
            if (u in currentUnits) unit.setSelection(currentUnits.indexOf(u))
            time.setSelection(
                when (p.basis) {
                    DoseBasis.PER_DAY -> 1
                    DoseBasis.PER_HOUR -> 2
                    DoseBasis.PER_MIN -> 3
                    DoseBasis.PER_DOSE -> 0
                }
            )
            // Frequency starts as stored; the first choice names it so the recalculation is visible.
            val labels = FREQUENCY_CHOICES.mapIndexed { i, choice ->
                if (i == 0 && p.frequency != null) "Frequency: as stored — ${p.frequency.label}" else choice.first
            }
            frequencySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
            frequencySpinner.setSelection(0)
            calculate()
        }
        settingText = false
    }

    fun renderSpecial(sections: List<KnowledgeDb.Section>) {
        specialBox.removeAllViews()
        val pop = populationName()
        if (pop != "Renal impairment" && pop != "Pregnancy / lactation") return
        val pairs = sections.map { it.heading to it.body }
        val lines = if (pop == "Renal impairment") renalCautionLines(pairs) else pregnancyCautionLines(pairs)
        val title = if (pop == "Renal impairment") "RENAL IMPAIRMENT — STORED TEXT" else "PREGNANCY / LACTATION — STORED TEXT"
        specialBox.addView(labelledBox(title) {
            if (lines.isEmpty()) {
                addView(TextView(this@fillDoseTool).apply {
                    text = if (pop == "Renal impairment") {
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

    fun renderOptions(sections: List<KnowledgeDb.Section>) {
        optionBox.removeAllViews()
        val pop = populationName()
        // Renal/pregnancy have no stored dosing population (iteration #14): show the age-group
        // lines labelled as such instead of filtering by "renal" and silently showing everything.
        val keys = when (pop) {
            "Child" -> listOf("child", "paediatric", "pediatric")
            "Neonate" -> listOf("neonate", "neonatal")
            "Pregnancy / lactation", "Renal impairment" -> emptyList()
            else -> listOf("adult")
        }
        val (opts, usedAll) = doseOptions(sections, keys)
        if (opts.isEmpty()) {
            optionBox.addView(TextView(this).apply {
                text = "No dosing text is shipped for this drug. Use the entity page and local formulary."
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(muted())
                setPadding(0, dp(8), 0, dp(8))
            })
            renderSpecial(sections)
            return
        }
        optionBox.addView(TextView(this).apply {
            text = when {
                pop == "Renal impairment" -> "STORED DOSE LINES  (age-group doses — NOT renal-adjusted)"
                pop == "Pregnancy / lactation" -> "STORED DOSE LINES  (age-group doses — NOT adjusted for pregnancy)"
                usedAll -> "STORED DOSE LINES  (no exact $pop match)"
                else -> "STORED DOSE LINES — $pop"
            }
            textSize = ts(TypeScale.SP_LABEL)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(9), 0, dp(5))
        })
        opts.take(10).forEach { opt ->
            optionBox.addView(TextView(this).apply {
                val freqText = opt.parsed.frequency?.let { "  ·  ${it.label}" }.orEmpty()
                text = when (opt.parsed.kind) {
                    StoredDoseKind.PARSED -> opt.label + freqText
                    StoredDoseKind.RANGE -> opt.label + "  · range" + freqText
                    StoredDoseKind.NOT_PARSED -> opt.label + "  · stored text only"
                }
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(if (opt.parsed.needsReview) dottedColor() else fg())
                background = rounded(cardBg(), lineColor(), 11)
                foreground = selectableOverlay()
                minHeight = dp(42)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setOnClickListener {
                    picked = opt
                    setFieldsFrom(opt)
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
        }
        renderSpecial(sections)
    }

    fun selectDrug(row: KnowledgeDb.Row) {
        chosenDrug = row
        picked = null
        selected.text = row.name
        suggestions.removeAllViews()
        search.setText("")
        hideKeyboard()
        lifecycleScope.launch {
            val sections = withContext(Dispatchers.IO) { knowledge()?.allSections(row.id).orEmpty() }
            chosenSections = sections
            setUnitOptions(drugUnits(sections), null)
            renderOptions(sections)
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

    // Changing the age group re-renders the stored lines and cautions for the chosen drug
    // (previously the spinner was only read when a drug was first selected, so switching to
    // Renal impairment after selecting a drug did nothing at all).
    population.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            populationExplainerView.text = populationExplainer(POPULATIONS[position.coerceIn(POPULATIONS.indices)])
            if (chosenDrug != null) renderOptions(chosenSections)
        }
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
    }

    search.addTextChangedListener(SimpleTextWatcher { if (!settingText) runSearch(it.toString()) })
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



