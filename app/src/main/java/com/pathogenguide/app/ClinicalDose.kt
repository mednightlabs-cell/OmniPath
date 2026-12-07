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

private class ParsedDose(val low: Double, val high: Double?, val unit: String, val time: String, val divided: Int?)

private val DOSE_RE = Regex(
    """(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|IU)(?![A-Za-z])(\s*/\s*kg)?(?:\s*/\s*(min(?:ute)?s?|h(?:ou)?rs?|hour|day))?""",
    RegexOption.IGNORE_CASE
)
private val DIVIDED_RE = Regex("""(\d+)\s+divided\s+doses""", RegexOption.IGNORE_CASE)

private fun normUnit(raw: String): String = when (raw.lowercase(Locale.ROOT)) {
    "milligram", "milligrams", "mg" -> "mg"
    "microgram", "micrograms", "mcg", "µg", "ug" -> "mcg"
    "nanogram", "nanograms", "ng" -> "ng"
    "gram", "grams", "g" -> "g"
    "iu" -> "IU"
    else -> "units"
}

private fun parseDose(piece: String): ParsedDose? {
    if (Regex("""\bmL\b""", RegexOption.IGNORE_CASE).containsMatchIn(piece)) return null   // volume-based infusion text
    val m = DOSE_RE.find(piece) ?: return null
    val low = m.groupValues[1].toDoubleOrNull() ?: return null
    val high = m.groupValues[2].toDoubleOrNull()
    val unit = normUnit(m.groupValues[3]) + if (m.groupValues[4].isNotBlank()) "/kg" else ""
    val time = when (m.groupValues[5].lowercase(Locale.ROOT).take(1)) {
        "m" -> "/min"
        "h" -> "/hour"
        "d" -> "/day"
        else -> "per dose"
    }
    val divided = DIVIDED_RE.find(piece)?.groupValues?.get(1)?.toIntOrNull()
    return ParsedDose(low, high, unit, time, divided)
}

/** One selectable dosage line, already stripped of the source citation. */
private class DoseOption(val label: String, val parsed: ParsedDose?)

private fun doseOptions(sections: List<KnowledgeDb.Section>, populationKeys: List<String>): Pair<List<DoseOption>, Boolean> {
    val all = ArrayList<Pair<String, String>>()   // (population/form prefix, dose piece)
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
        DoseOption(if (prefix.isBlank()) piece else "$prefix: $piece", parseDose(piece))
    }.distinctBy { it.label } to usedAll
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

    var chosen: KnowledgeDb.Row? = null
    var picked: DoseOption? = null
    var settingText = false

    fun calculate() {
        val w = weight.text.toString().toDoubleOrNull()
        val lo = low.text.toString().toDoubleOrNull()
        val hi = high.text.toString().toDoubleOrNull()
        if (lo == null || lo <= 0) { panel.show("Enter a dose", "Pick a dosage above or type one in."); return }
        val unitSel = DOSE_UNITS[unit.selectedItemPosition]
        val perKg = unitSel.endsWith("/kg")
        val base = unitSel.removeSuffix("/kg")
        if (perKg && (w == null || w <= 0)) { panel.show("Enter the patient weight", "This dose is per kg."); return }
        val mult = if (perKg) w!! else 1.0
        val loAmt = lo * mult
        val hiAmt = hi?.takeIf { it > lo }?.times(mult)
        val timeSel = DOSE_TIMES[time.selectedItemPosition]
        val suffix = when (timeSel) { "/min" -> " per minute"; "/hour" -> " per hour"; "/day" -> " per day"; else -> "" }
        val lines = ArrayList<String>()
        lines.add(if (perKg) "${fmtVal(w!!)} kg × ${fmtVal(lo)}${if (hi != null && hi > lo) "–${fmtVal(hi)}" else ""} $unitSel" else "Fixed dose, no weight needed")
        val divided = picked?.parsed?.divided
        if (divided != null && divided > 1) lines.add("Split into $divided doses: ${amountText(loAmt / divided, hiAmt?.div(divided), base)} each")
        picked?.let { lines.add("Listed regimen: ${it.label}") }
        panel.show(amountText(loAmt, hiAmt, base) + suffix, lines.joinToString("\n"), "Check indication, interval, maximum dose and local protocol before use.", "Amount = dose × weight (kg) for per-kg doses; fixed doses are used as entered. Split dose = amount ÷ number of divided doses.")
    }

    fun applyOption(option: DoseOption) {
        picked = option
        val p = option.parsed
        if (p != null) {
            low.setText(fmtVal(p.low).replace(",", ""))
            high.setText(p.high?.let { fmtVal(it).replace(",", "") } ?: "")
            DOSE_UNITS.indexOf(p.unit).takeIf { it >= 0 }?.let { unit.setSelection(it) }
            DOSE_TIMES.indexOf(p.time).takeIf { it >= 0 }?.let { time.setSelection(it) }
            calculate()
        } else {
            low.setText(""); high.setText("")
            panel.show("Enter the dose manually", "This listed dose is given as a volume or infusion rate; use the Infusion tab for pump rates.")
        }
    }

    fun renderOptions() {
        optionBox.removeAllViews()
        val r = chosen ?: return
        val keys = when (population.selectedItemPosition) {
            0 -> listOf("adult")
            1 -> listOf("child", "paed", "pediatr")
            2 -> listOf("neonat", "newborn")
            3 -> listOf("pregnan", "lactat", "breast")
            else -> listOf("renal", "kidney", "impair")
        }
        val (options, usedAll) = doseOptions(knowledge()?.allSections(r.id).orEmpty(), keys)
        if (options.isEmpty()) {
            selected.text = "${r.name} · no dosage stored"
            panel.hide()
            return
        }
        selected.text = if (usedAll) "${r.name} · no ${population.selectedItem} dosage, showing all" else r.name
        optionBox.addView(sectionLabel("Tap a dosage"))
        options.forEach { option ->
            val row = TextView(this).apply {
                text = option.label
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(fg())
                minHeight = dp(44)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(11), dp(14), dp(11))
                background = rounded(cardBg(), lineColor(), 12)
                isClickable = true
                setOnClickListener {
                    for (i in 0 until optionBox.childCount) optionBox.getChildAt(i).background = rounded(cardBg(), lineColor(), 12)
                    background = rounded(blend(surfaceSoft(), primary(), 0.10f), primary(), 12, 2)
                    applyOption(option)
                }
            }
            optionBox.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
        }
        if (options.size == 1) optionBox.getChildAt(1)?.performClick()
    }

    fun selectDrug(r: KnowledgeDb.Row) {
        chosen = r
        picked = null
        settingText = true
        search.setText(r.name)
        settingText = false
        suggestions.removeAllViews()
        low.setText(""); high.setText("")
        panel.hide()
        renderOptions()
    }

    body.addView(primaryButton("Calculate") { hideKeyboard(); calculate() }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) })
    body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

    var doseSuggestJob: Job? = null
    search.addTextChangedListener(SimpleTextWatcher { typed ->
        if (settingText) return@SimpleTextWatcher
        chosen = null
        picked = null
        selected.text = "Choose a medication from the suggestions"
        optionBox.removeAllViews()
        panel.hide()
        suggestions.removeAllViews()
        val q = typed.toString().trim()
        if (q.length < 2) return@SimpleTextWatcher
        // The suggestion query runs on Dispatchers.IO behind a short debounce so typing stays smooth.
        doseSuggestJob?.cancel()
        doseSuggestJob = lifecycleScope.launch {
            delay(220)
            val rows = withContext(Dispatchers.IO) { knowledge()?.searchDrugs(q, 12).orEmpty() }
            if (search.text.toString().trim() != q || chosen != null) return@launch
            rows.forEach { r ->
                suggestions.addView(textButton("${r.name} · ${r.subtitle.substringBefore(" — ")}") { selectDrug(r) }, LinearLayout.LayoutParams(-1, dp(40)).apply { bottomMargin = dp(3) })
            }
            if (suggestions.childCount == 0) suggestions.addView(TextView(this@fillDoseTool).apply { this.text = "No matching drug found."; setTextColor(muted()) })
        }
    })
    population.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
            if (chosen != null) { picked = null; low.setText(""); high.setText(""); panel.hide(); renderOptions() }
        }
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

internal fun MainActivity.fillInfusionTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Infusion calculator"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(4))
    })

    fun pairRow(parent: LinearLayout, hint: String, units: List<String>, selected: Int = 0, second: List<String>? = null, secondSelected: Int = 0): Triple<EditText, Spinner, Spinner?> {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val field = numField(hint)
        val spin = spinnerOf(units, selected)
        row.addView(field, LinearLayout.LayoutParams(0, dp(50), 1.2f))
        row.addView(spin, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        var spin2: Spinner? = null
        if (second != null) {
            spin2 = spinnerOf(second, secondSelected)
            row.addView(spin2, LinearLayout.LayoutParams(0, dp(50), 0.9f).apply { marginStart = dp(4) })
        }
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
        return Triple(field, spin, spin2)
    }

    // ── Card 1: drug dose <-> pump rate ──
    val drugCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 14)
        setPadding(dp(13), dp(12), dp(13), dp(13))
    }
    drugCard.addView(TextView(this).apply {
        text = "Drug infusion: dose and pump rate"
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    drugCard.addView(sectionLabel("Drug in the bag or syringe"))
    val (amount, amountUnit, _) = pairRow(drugCard, "Amount of drug", AMOUNT_UNITS)
    val (volume, volumeUnit, _) = pairRow(drugCard, "In total volume", VOLUME_UNITS)
    drugCard.addView(sectionLabel("Patient"))
    val weight = numField("Weight (kg), only for per-kg doses")
    drugCard.addView(weight, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(2) })
    drugCard.addView(sectionLabel("Ordered dose"))
    val doseUnitList = AMOUNT_UNITS + AMOUNT_UNITS.map { "$it/kg" }
    val (dose, doseUnit, doseTime) = pairRow(drugCard, "Dose", doseUnitList, 1, INFUSION_TIMES, 0)
    val panel = resultPanel()

    fun prepare(): Triple<Double, Double, Double>? {
        val a = amount.text.toString().toDoubleOrNull()
        val v = volume.text.toString().toDoubleOrNull()
        if (a == null || a <= 0 || v == null || v <= 0) { panel.show("Enter the drug amount and volume", ""); return null }
        val aUnit = AMOUNT_UNITS[amountUnit.selectedItemPosition]
        val dUnit = doseUnitList[doseUnit.selectedItemPosition].removeSuffix("/kg")
        if (amountFamily(aUnit) != amountFamily(dUnit)) {
            panel.show("Units do not match", "The drug amount is in $aUnit but the dose is in $dUnit. Use the same kind of unit, for example mg with mcg or g.")
            return null
        }
        val concBasePerMl = a * amountFactor(aUnit) / (v * volumeMl(VOLUME_UNITS[volumeUnit.selectedItemPosition]))
        val concInAmountUnit = a / (v * volumeMl(VOLUME_UNITS[volumeUnit.selectedItemPosition]))
        return Triple(concBasePerMl, concInAmountUnit, 0.0)
    }

    fun concentrationText(concInAmountUnit: Double, concBase: Double): String {
        val aUnit = AMOUNT_UNITS[amountUnit.selectedItemPosition]
        val first = "${fmtVal(concInAmountUnit)} $aUnit/mL"
        return if (aUnit in MASS_STEPS && aUnit != "mcg") "Concentration: $first (${fmtVal(concBase)} mcg/mL)" else "Concentration: $first"
    }

    drugCard.addView(primaryButton("Pump rate from dose") {
        hideKeyboard()
        val (concBase, concUnit, _) = prepare() ?: return@primaryButton
        val d = dose.text.toString().toDoubleOrNull()
        if (d == null || d <= 0) { panel.show("Enter the ordered dose", ""); return@primaryButton }
        val selUnit = doseUnitList[doseUnit.selectedItemPosition]
        val perKg = selUnit.endsWith("/kg")
        val w = weight.text.toString().toDoubleOrNull()
        if (perKg && (w == null || w <= 0)) { panel.show("Enter the patient weight", "The ordered dose is per kg."); return@primaryButton }
        val perMinBase = d * amountFactor(selUnit.removeSuffix("/kg")) * (if (perKg) w!! else 1.0) / timeMin(INFUSION_TIMES[doseTime!!.selectedItemPosition])
        val mlPerMin = perMinBase / concBase
        panel.show(
            "${fmtVal(mlPerMin * 60)} mL/hour",
            "${fmtVal(mlPerMin)} mL/min\n${concentrationText(concUnit, concBase)}\nOrdered: ${fmtVal(d)} $selUnit${INFUSION_TIMES[doseTime.selectedItemPosition]}",
            "Check the drug, final concentration, line and pump settings before starting.",
            "Concentration = drug amount ÷ volume. Pump rate (mL/h) = dose per minute × weight (if per kg) × 60 ÷ concentration. Units are converted to a common base first."
        )
    }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(10) })

    drugCard.addView(sectionLabel("Or: dose delivered at a pump rate"))
    val (pump, pumpVolUnit, pumpTime) = pairRow(drugCard, "Pump rate", VOLUME_UNITS, 0, PUMP_TIMES, 0)
    drugCard.addView(primaryButton("Dose from pump rate") {
        hideKeyboard()
        val (concBase, concUnit, _) = prepare() ?: return@primaryButton
        val rate = pump.text.toString().toDoubleOrNull()
        if (rate == null || rate <= 0) { panel.show("Enter the pump rate", ""); return@primaryButton }
        val selUnit = doseUnitList[doseUnit.selectedItemPosition]
        val perKg = selUnit.endsWith("/kg")
        val w = weight.text.toString().toDoubleOrNull()
        if (perKg && (w == null || w <= 0)) { panel.show("Enter the patient weight", "The dose unit is per kg."); return@primaryButton }
        val mlPerMin = rate * volumeMl(VOLUME_UNITS[pumpVolUnit.selectedItemPosition]) / timeMin(PUMP_TIMES[pumpTime!!.selectedItemPosition])
        val timeSel = INFUSION_TIMES[doseTime!!.selectedItemPosition]
        val delivered = mlPerMin * concBase * timeMin(timeSel) / amountFactor(selUnit.removeSuffix("/kg")) / (if (perKg) w!! else 1.0)
        panel.show(
            "${fmtVal(delivered)} $selUnit$timeSel",
            "Pump ${fmtVal(rate)} ${VOLUME_UNITS[pumpVolUnit.selectedItemPosition]}${PUMP_TIMES[pumpTime.selectedItemPosition]} = ${fmtVal(mlPerMin * 60)} mL/hour\n${concentrationText(concUnit, concBase)}",
            "Check the drug, final concentration, line and pump settings.",
            "Delivered dose = pump rate (mL/min) × concentration, converted to the chosen dose unit and time base (÷ weight if per kg)."
        )
    }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) })
    drugCard.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    body.addView(drugCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    // ── Card 2: volume over time ──
    val fluidCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 14)
        setPadding(dp(13), dp(12), dp(13), dp(13))
    }
    fluidCard.addView(TextView(this).apply {
        text = "Fluid rate: volume over time"
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    val (fVolume, fVolUnit, _) = pairRow(fluidCard, "Total volume", VOLUME_UNITS)
    val (fTime, fTimeUnit, _) = pairRow(fluidCard, "Over", listOf("min", "hour", "day"), 1)
    val fluidPanel = resultPanel()
    fluidCard.addView(primaryButton("Calculate rate") {
        hideKeyboard()
        val v = fVolume.text.toString().toDoubleOrNull()
        val t = fTime.text.toString().toDoubleOrNull()
        if (v == null || t == null || v <= 0 || t <= 0) { fluidPanel.show("Enter a volume and a duration", ""); return@primaryButton }
        val mlPerMin = v * volumeMl(VOLUME_UNITS[fVolUnit.selectedItemPosition]) / (t * timeMin(listOf("min", "hour", "day")[fTimeUnit.selectedItemPosition]))
        fluidPanel.show("${fmtVal(mlPerMin * 60)} mL/hour", "${fmtVal(mlPerMin)} mL/min", "Check the prescribed fluid, route and pump settings.", "Rate (mL/h) = volume (mL) ÷ duration (h).")
    }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(10) })
    fluidCard.addView(fluidPanel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    body.addView(fluidCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
}
