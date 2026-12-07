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
    val reason: String = ""
)

internal data class DoseCalc(
    val headline: String,
    val detail: String,
    val formula: String,
    val needsReview: Boolean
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
        needsReview = needsReview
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
    val uncappedText = if (high == null) doseAmountText(low, dose.unit) else "${doseAmountText(low, dose.unit)} – ${doseAmountText(high, dose.unit)}"
    val maxApplies = dose.max != null && (dose.maxUnit.isBlank() || dose.maxUnit == dose.unit)
    val cap = if (maxApplies) dose.max else null
    val cappedLow = if (cap != null) minOf(low, cap) else low
    val cappedHigh = if (cap != null && high != null) minOf(high, cap) else high
    val capped = cap != null && ((high ?: low) > cap)
    val answer = if (cappedHigh == null) doseAmountText(cappedLow, dose.unit) else "${doseAmountText(cappedLow, dose.unit)} – ${doseAmountText(cappedHigh, dose.unit)}"
    val per = if (dose.time == "per dose") "" else " ${dose.time}"
    val div = dose.divided?.let { " in $it divided doses" }.orEmpty()
    val review = if (dose.needsReview) " This dose line is marked needs-review in the source; the calculated number inherits that marking." else ""
    return DoseCalc(
        headline = if (capped) "$answer$per (capped)" else "$answer$per",
        detail = if (capped) "Uncapped calculation: $uncappedText$per. Maximum stated in stored text: ${doseAmountText(cap!!, dose.unit)}.$div$review"
            else "Calculated from stored text: $uncappedText$per$div.$review",
        formula = if (dose.perKg) "Dose = stored ${dose.low}${if (dose.high != null) "–${dose.high}" else ""} ${dose.unit}/kg × weight kg; maximum cap applied when stated."
            else "Dose = stored amount; maximum cap applied when stated.",
        needsReview = dose.needsReview
    )
}
