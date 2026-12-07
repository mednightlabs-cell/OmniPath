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
    private val note: TextView,
    private val formulaHead: TextView,
    private val formulaBody: TextView
) {
    fun show(head: String, detailText: String = "", noteText: String = "", formula: String = "") {
        headline.text = head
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
    box.addView(headline)
    box.addView(detail)
    box.addView(note)
    box.addView(formulaHead)
    box.addView(formulaBody)
    return ResultPanel(box, headline, detail, note, formulaHead, formulaBody)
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

private val DOSE_UNITS = listOf("mg", "mcg", "ng", "g", "units", "IU", "mg/kg", "mcg/kg", "ng/kg", "g/kg", "units/kg", "IU/kg")
private val DOSE_TIMES = listOf("per dose", "/min", "/hour", "/day")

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

private fun manualDoseFromFields(low: Double?, high: Double?, unit: String, time: String): StoredDose? {
    if (low == null || low <= 0.0) return null
    val base = unit.substringBefore("/")
    return StoredDose(
        kind = if (high == null || high <= 0.0) StoredDoseKind.PARSED else StoredDoseKind.RANGE,
        original = if (high == null || high <= 0.0) "$low $unit" else "$low-$high $unit",
        low = low,
        high = high?.takeIf { it > 0.0 },
        unit = base,
        perKg = unit.endsWith("/kg"),
        time = time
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

    val population = spinnerOf(listOf("Adult", "Child", "Neonate", "Pregnancy / lactation", "Renal impairment"))
    body.addView(population, LinearLayout.LayoutParams(-1, dp(50)))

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
        text = "No drug selected"
        textSize = ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(muted())
        setPadding(0, dp(8), 0, dp(4))
    }
    body.addView(selected)

    val optionBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(optionBox)

    val weight = numField("Patient weight (kg)")
    body.addView(weight, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(6) })

    val doseRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val low = numField("Dose")
    val high = numField("Up to (optional)")
    doseRow.addView(low, LinearLayout.LayoutParams(0, dp(50), 1f))
    doseRow.addView(high, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
    body.addView(doseRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    val unitRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val unit = spinnerOf(DOSE_UNITS, 6)
    val time = spinnerOf(DOSE_TIMES)
    unitRow.addView(unit, LinearLayout.LayoutParams(0, dp(50), 1f))
    unitRow.addView(time, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
    body.addView(unitRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })

    val panel = resultPanel()
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })

    var chosenDrug: KnowledgeDb.Row? = null
    var picked: DoseOption? = null
    var searchJob: Job? = null
    var settingText = false

    fun showDoseResult(calc: DoseCalc) {
        panel.show(
            calc.headline,
            calc.detail,
            if (calc.needsReview) "Needs-review source: the derived number inherits the dotted/unreviewed marking." else "Arithmetic only. Confirm indication, age, renal/hepatic function, pregnancy, maximum dose and local formulary before prescribing.",
            calc.formula
        )
    }

    fun calculate() {
        val w = weight.text.toString().toDoubleOrNull()
        val manual = manualDoseFromFields(
            low.text.toString().toDoubleOrNull(),
            high.text.toString().toDoubleOrNull(),
            unit.selectedItem.toString(),
            time.selectedItem.toString()
        )
        val parsed = manual ?: picked?.parsed
        if (parsed == null) {
            panel.show("Select or enter a dose", "Choose a stored dose line or enter dose fields manually.")
            return
        }
        showDoseResult(calculateStoredDose(parsed, w))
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
            val ui = DOSE_UNITS.indexOf(u).takeIf { it >= 0 } ?: 0
            val ti = DOSE_TIMES.indexOf(p.time).takeIf { it >= 0 } ?: 0
            unit.setSelection(ui)
            time.setSelection(ti)
            calculate()
        }
        settingText = false
    }

    fun renderOptions(sections: List<KnowledgeDb.Section>) {
        optionBox.removeAllViews()
        val keys = when (population.selectedItemPosition) {
            1 -> listOf("child", "paediatric", "pediatric")
            2 -> listOf("neonate", "neonatal")
            3 -> listOf("pregnancy", "lactation", "breast")
            4 -> listOf("renal", "kidney")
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
            return
        }
        optionBox.addView(TextView(this).apply {
            text = if (usedAll) "STORED DOSE LINES  (no exact population match)" else "STORED DOSE LINES"
            textSize = ts(TypeScale.SP_LABEL)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(muted())
            setPadding(0, dp(9), 0, dp(5))
        })
        opts.take(10).forEach { opt ->
            optionBox.addView(TextView(this).apply {
                text = when (opt.parsed.kind) {
                    StoredDoseKind.PARSED -> opt.label
                    StoredDoseKind.RANGE -> opt.label + "  · range"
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



