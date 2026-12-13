package com.pathogenguide.app

import java.util.Locale

// v43 stored-dose parser. It classifies text before it calculates, so prose-only or unsupported
// stored doses remain verbatim and never produce a fabricated number.

internal enum class StoredDoseKind { PARSED, RANGE, NOT_PARSED }

internal data class StoredDose(
    val kind: StoredDoseKind,
    val original: String,
    val low: Double? = null,
    val high: Double? = null,
    val unit: String = "",
    val perKg: Boolean = false,
    val perM2: Boolean = false,
    val time: String = "per dose",
    val divided: Int? = null,
    val max: Double? = null,
    val maxUnit: String = "",
    val needsReview: Boolean = false,
    val reason: String = "",
    /** Frequency parsed from the stored text, used to recalculate per-dose/per-day/per-hour. */
    val frequency: DoseFrequency? = null
) {
    /** What the stored amount is expressed per, from [time] and the parsed frequency. */
    val basis: DoseBasis get() = when (time) {
        "/day" -> DoseBasis.PER_DAY
        "/hour" -> DoseBasis.PER_HOUR
        "/min" -> DoseBasis.PER_MIN
        else -> if (frequency?.dailyTotal == true) DoseBasis.PER_DAY else DoseBasis.PER_DOSE
    }
}

internal data class DoseCalc(
    val headline: String,
    val detail: String,
    val formula: String,
    val needsReview: Boolean,
    /** Labelled result rows (per dose / frequency / daily total / per hour / maximum / stored). */
    val rows: List<Pair<String, String>> = emptyList(),
    /** Warnings shown separately from the numbers: cap applied, needs-review, missing frequency. */
    val warnings: List<String> = emptyList(),
    /** Calculated per-dose amount range in [unit] (weight/frequency applied, cap applied). */
    val perDose: AmountRange? = null,
    /** Calculated daily-total amount range in [unit], when a frequency allows deriving it. */
    val perDay: AmountRange? = null,
    /** Unit of [perDose]/[perDay] (the stored dose unit, e.g. "mg"). */
    val unit: String = ""
)

private val DOSE_RX = Regex(
    """(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)(?![A-Za-z])\s*(/|per)?\s*(kg|m2|m²)?(?:\s*(?:/|per)\s*(min(?:ute)?s?|h(?:ou)?rs?|hour|day|24\s*h(?:ou)?rs?))?""",
    RegexOption.IGNORE_CASE
)

private val MAX_RX = Regex(
    """(?:max(?:imum)?|not exceeding|up to)\s*:?\s*(\d+(?:\.\d+)?)\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)""",
    RegexOption.IGNORE_CASE
)

private val DIV_RX = Regex("""(\d+)\s+divided\s+doses""", RegexOption.IGNORE_CASE)

private fun normDoseUnit(raw: String): String = when (raw.lowercase(Locale.ROOT)) {
    "milligram", "milligrams", "mg" -> "mg"
    "microgram", "micrograms", "mcg", "µg", "ug" -> "mcg"
    "nanogram", "nanograms", "ng" -> "ng"
    "gram", "grams", "g" -> "g"
    "iu" -> "IU"
    else -> "units"
}

private fun stripNeedsReview(raw: String): Pair<String, Boolean> {
    val dotted = raw.contains("{{") && raw.contains("}}")
    return raw.replace("{{", "").replace("}}", "") to dotted
}

internal fun parseStoredDoseLine(raw: String): StoredDose {
    val (clean, needsReview) = stripNeedsReview(raw.trim())
    if (clean.isBlank()) return StoredDose(StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview, reason = "blank")
    if (Regex("""\bmL\b""", RegexOption.IGNORE_CASE).containsMatchIn(clean)) {
        return StoredDose(StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview, reason = "volume or infusion text")
    }
    if (Regex("""mg\s*/\s*m(?:2|²)""", RegexOption.IGNORE_CASE).containsMatchIn(clean)) {
        return StoredDose(StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview, reason = "body-surface-area dose; no BSA input in this tool")
    }
    val m = DOSE_RX.find(clean) ?: return StoredDose(StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview, reason = "no computable amount")
    val low = m.groupValues[1].toDoubleOrNull() ?: return StoredDose(StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview, reason = "no numeric amount")
    val high = m.groupValues[2].toDoubleOrNull()
    val unit = normDoseUnit(m.groupValues[3])
    val denom = m.groupValues[5].lowercase(Locale.ROOT)
    val perKg = denom == "kg"
    val perM2 = denom == "m2" || denom == "m²"
    val time = when (m.groupValues[6].lowercase(Locale.ROOT).take(1)) {
        "m" -> "/min"
        "h" -> "/hour"
        "d" -> "/day"
        else -> "per dose"
    }
    val max = MAX_RX.find(clean)
    val maxValue = max?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    val maxUnit = max?.groupValues?.getOrNull(2)?.let { normDoseUnit(it) }.orEmpty()
    val divided = DIV_RX.find(clean)?.groupValues?.getOrNull(1)?.toIntOrNull()
    val frequency = parseDoseFrequency(clean)
    return StoredDose(
        kind = if (high == null) StoredDoseKind.PARSED else StoredDoseKind.RANGE,
        original = raw,
        low = low,
        high = high,
        unit = unit,
        perKg = perKg,
        perM2 = perM2,
        time = time,
        divided = divided,
        max = maxValue,
        maxUnit = maxUnit,
        needsReview = needsReview,
        frequency = frequency
    )
}

private fun doseAmountText(value: Double, unit: String): String {
    val scaled = when {
        unit == "mcg" && value >= 1000.0 -> value / 1000.0 to "mg"
        unit == "mg" && value >= 1000.0 -> value / 1000.0 to "g"
        else -> value to unit
    }
    return "${fmtVal(scaled.first)} ${scaled.second}"
}

internal fun calculateStoredDose(dose: StoredDose, weightKg: Double?): DoseCalc {
    if (dose.kind == StoredDoseKind.NOT_PARSED || dose.low == null) {
        return DoseCalc(
            "Stored text only",
            "This line is not safely computable by the parser: ${dose.original.replace("{{", "").replace("}}", "")}.",
            "No calculation was performed because the stored text was classified as ${dose.reason}.",
            dose.needsReview
        )
    }
    if (dose.perKg && (weightKg == null || weightKg <= 0.0)) {
        return DoseCalc("Enter weight", "A per-kg dose needs patient weight before calculation.", "Dose = mg/kg × weight.", dose.needsReview)
    }
    if (dose.perM2) {
        return DoseCalc("Stored text only", "BSA-based dosing is shown verbatim; no BSA calculation is performed here.", "No calculation was performed.", dose.needsReview)
    }
    fun calc(x: Double): Double = if (dose.perKg) x * weightKg!! else x
    val low = calc(dose.low)
    val high = dose.high?.let { calc(it) }
    fun amountText(lo: Double?, hi: Double?): String? {
        if (lo == null) return null
        return if (hi == null || hi == lo) doseAmountText(lo, dose.unit)
        else "${doseAmountText(lo, dose.unit)} – ${doseAmountText(hi, dose.unit)}"
    }
    val uncappedText = amountText(low, high)!!
    // Maximum stated in the stored text, converted into the dose unit when it is a mass unit
    // (a "max 1g" cap on a milligram dose used to be silently ignored).
    val cap = dose.max?.let { m ->
        if (dose.maxUnit.isBlank() || dose.maxUnit == dose.unit) m
        else convertAmountUnit(m, dose.maxUnit, dose.unit)
    }
    val cappedLow = if (cap != null) minOf(low, cap) else low
    val cappedHigh = if (cap != null && high != null) minOf(high, cap) else high
    val capped = cap != null && ((high ?: low) > cap)

    // Recalculate the schedule from the amount + frequency (iteration #13): per-dose, daily
    // total and per-hour amounts are derived from each other, not copied from the stored line.
    val basis = dose.basis
    val schedule = recalculateDose(cappedLow, cappedHigh, basis, dose.frequency)
    val perDoseText = amountText(schedule.perDoseLow, schedule.perDoseHigh)
    val perDayText = amountText(schedule.perDayLow, schedule.perDayHigh)
    val perHourText = amountText(schedule.perHourLow, schedule.perHourHigh)
    val freq = dose.frequency
    val lessThanDaily = freq?.dosesPerDayHigh?.let { it < 1.0 } == true

    val rows = ArrayList<Pair<String, String>>()
    if (perDoseText != null) rows.add("Per dose" to perDoseText)
    if (freq != null) rows.add("Frequency" to freq.label)
    if (perDayText != null) rows.add((if (lessThanDaily) "Average per day" else "Daily total") to "$perDayText/day")
    if (perHourText != null && basis != DoseBasis.PER_DOSE) rows.add("Per hour" to "$perHourText/hour")
    if (cap != null) rows.add("Maximum (stored)" to doseAmountText(cap, dose.unit) + if (capped) " — cap applied" else "")
    rows.add("Stored" to dose.original.replace("{{", "").replace("}}", ""))

    val warnings = ArrayList<String>()
    if (capped) warnings.add("Maximum cap applied: uncapped calculation was $uncappedText ${basis.label}; the stated maximum is ${doseAmountText(cap!!, dose.unit)}.")
    if (dose.needsReview) warnings.add("Needs-review source: this dose line is marked needs-review in the source; the calculated number inherits that marking.")
    if (freq == null && basis == DoseBasis.PER_DOSE) warnings.add("Frequency is not stated in the stored text, so no daily total is calculated. Check the drug page for how often this dose is given.")
    if (freq != null && !freq.known && freq.dailyTotal) warnings.add("The stored amount is a daily total; how it is split into doses is not stated, so no per-dose amount is calculated.")

    val headline = when {
        perDoseText != null -> "$perDoseText per dose"
        perDayText != null -> "$perDayText/day"
        else -> "$uncappedText ${basis.label}"
    } + if (capped) " (capped)" else ""

    val detail = buildString {
        rows.forEach { (label, value) -> append(label).append(": ").append(value).append("\n") }
        if (capped) append("Uncapped calculation: ").append(uncappedText).append(" ").append(basis.label).append(".\n")
        if (dose.needsReview) append("This dose line is marked needs-review in the source; the calculated number inherits that marking.")
    }.trim()

    val formula = buildString {
        if (dose.perKg) append("Amount = stored ${dose.low}${if (dose.high != null) "–${dose.high}" else ""} ${dose.unit}/kg × weight kg. ")
        else append("Amount = stored amount. ")
        append("Basis: ${basis.label}. ")
        if (freq?.known == true) {
            append("Frequency ${freq.label}: daily total = per-dose × doses/day; per-dose = daily total ÷ doses/day; per hour = daily total ÷ 24.")
        } else {
            append("No usable frequency stated, so only amounts on the stored basis (and per-hour from a daily/hourly amount) are derived.")
        }
        if (cap != null) append(" Maximum cap applied when stated.")
    }

    return DoseCalc(
        headline = headline,
        detail = detail,
        formula = formula,
        needsReview = dose.needsReview,
        rows = rows,
        warnings = warnings,
        perDose = schedule.perDoseLow?.let { AmountRange(it, schedule.perDoseHigh?.takeIf { h -> h != it }) },
        perDay = schedule.perDayLow?.let { AmountRange(it, schedule.perDayHigh?.takeIf { h -> h != it }) },
        unit = dose.unit
    )
}
