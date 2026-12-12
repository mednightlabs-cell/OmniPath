package com.pathogenguide.app

// Pure infusion arithmetic for the Dosing tab (v43). No Android types: unit-testable on the JVM.
// Nothing here recommends a rate; it converts between a volume, a time and a drop factor.

/** Standard giving-set drop factors, in drops per mL. */
internal val DROP_FACTORS = listOf(15, 20, 60)

/** A drip-rate answer: the pump rate and the manual-set equivalent. */
internal data class DripResult(val mlPerHour: Double, val dropsPerMinute: Double)

/** Why a drip-rate calculation could not be done. */
internal enum class DripError { NO_VOLUME, NO_TIME, NO_DROP_FACTOR }

/** Converts a pump rate to drops per minute for a given set. */
internal fun mlPerHourToDropsPerMinute(mlPerHour: Double, dropFactor: Int): Double =
    mlPerHour * dropFactor / 60.0

/** Converts a manual drip rate back to the equivalent pump rate. */
internal fun dropsPerMinuteToMlPerHour(dropsPerMinute: Double, dropFactor: Int): Double =
    if (dropFactor <= 0) 0.0 else dropsPerMinute * 60.0 / dropFactor

/**
 * Volume over time as both a pump rate and a manual drip rate.
 * Returns null with a named [DripError] when an input cannot produce a number, so the UI shows a
 * specific message instead of NaN or infinity.
 */
internal fun dripRate(volumeMl: Double?, minutes: Double?, dropFactor: Int): Pair<DripResult?, DripError?> {
    if (volumeMl == null || volumeMl <= 0) return null to DripError.NO_VOLUME
    if (minutes == null || minutes <= 0) return null to DripError.NO_TIME
    if (dropFactor <= 0) return null to DripError.NO_DROP_FACTOR
    val mlPerHour = volumeMl * 60.0 / minutes
    return DripResult(mlPerHour, mlPerHourToDropsPerMinute(mlPerHour, dropFactor)) to null
}

/** The plain-language reason a drip-rate calculation was refused. */
internal fun dripErrorText(e: DripError): String = when (e) {
    DripError.NO_VOLUME -> "Enter the volume to be infused, in millilitres."
    DripError.NO_TIME -> "Enter how long the infusion should run."
    DripError.NO_DROP_FACTOR -> "Choose the drop factor printed on the giving set."
}

// ── Dose frequency: recalculated, not copied (iteration #13) ──────────────────────────────
// Stored dose text states an amount plus, usually, how often it is given ("250mg every 6 hours",
// "30-60mg/kg daily in 2 divided doses", "10mg once daily"). The frequency is parsed from that
// text and the per-dose / per-day / per-hour amounts are then DERIVED from each other, so changing
// the frequency in the tool recalculates the schedule instead of echoing the stored line. Nothing
// here invents an amount: every number is the stored amount multiplied or divided by the stated
// frequency.

/** What the stored amount is expressed per. */
internal enum class DoseBasis(val label: String) {
    PER_DOSE("per dose"), PER_DAY("per day"), PER_HOUR("per hour"), PER_MIN("per minute")
}

/**
 * How often a dose is given, as stated in the stored text.
 * [dosesPerDayLow]/[dosesPerDayHigh] bound the frequency (equal unless the text gives a range such
 * as "6-8 hourly" or "1-2 divided doses"); both are null when the text states a daily total
 * without saying how it is split. [dailyTotal] means the stored amount is the whole day's amount,
 * so the per-dose amount is derived by dividing, not by multiplying.
 */
internal data class DoseFrequency(
    val dosesPerDayLow: Double?,
    val dosesPerDayHigh: Double?,
    val dailyTotal: Boolean,
    val label: String
) {
    val known: Boolean get() = dosesPerDayLow != null && dosesPerDayHigh != null
}

private val WORD_NUMBERS = mapOf(
    "one" to 1.0, "two" to 2.0, "three" to 3.0, "four" to 4.0, "five" to 5.0, "six" to 6.0
)

private fun freqLabel(perDayLow: Double, perDayHigh: Double): String = when {
    perDayLow == perDayHigh && perDayLow == 1.0 -> "once daily (1 dose/day)"
    perDayLow == perDayHigh && perDayLow == 2.0 -> "twice daily (2 doses/day)"
    perDayLow == perDayHigh && perDayLow < 1.0 -> "every ${fmtVal(1.0 / perDayLow)} days (${fmtVal(perDayLow)} doses/day)"
    perDayLow == perDayHigh -> "${fmtVal(perDayLow)} doses/day (every ${fmtVal(24.0 / perDayLow)} hours)"
    else -> "${fmtVal(perDayLow)}–${fmtVal(perDayHigh)} doses/day"
}

/**
 * Parses the frequency stated in a stored dose line, or null when the line states none.
 * Order matters: an explicit interval or divided-dose count wins over a bare "daily", and
 * "once daily" (a per-dose amount given once) is not read as an unspecified daily total.
 */
internal fun parseDoseFrequency(raw: String): DoseFrequency? {
    val text = raw.replace("{{", "").replace("}}", "")
    val lower = text.lowercase()

    // "in 2 divided doses" / "in 1-2 divided doses": the amount is the daily total, split N ways.
    Regex("""(\d+)\s*(?:[-–]\s*(\d+))?\s+divided\s+doses""").find(lower)?.let { m ->
        val lo = m.groupValues[1].toDouble()
        val hi = m.groupValues[2].toDoubleOrNull() ?: lo
        return DoseFrequency(lo, hi, dailyTotal = true, label = "in ${m.value} — " + freqLabel(lo, hi))
    }
    if (lower.contains("divided doses")) {
        return DoseFrequency(null, null, dailyTotal = true, label = "daily total in divided doses (number of doses not stated)")
    }
    // "every 6 hours" / "every 6-8 hours" / "6-8 hourly" / "8 hourly"
    Regex("""every\s+(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*h(?:ou)?rs?\b""").find(lower)?.let { m ->
        val loH = m.groupValues[1].toDouble()
        val hiH = m.groupValues[2].toDoubleOrNull() ?: loH
        if (loH > 0 && hiH > 0) return DoseFrequency(24.0 / hiH, 24.0 / loH, dailyTotal = false, label = freqLabel(24.0 / hiH, 24.0 / loH))
    }
    Regex("""(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*-?\s*hourly\b""").find(lower)?.let { m ->
        val loH = m.groupValues[1].toDouble()
        val hiH = m.groupValues[2].toDoubleOrNull() ?: loH
        if (loH > 0 && hiH > 0) return DoseFrequency(24.0 / hiH, 24.0 / loH, dailyTotal = false, label = freqLabel(24.0 / hiH, 24.0 / loH))
    }
    // "every 2 days" / "alternate days" / "once weekly" / "weekly"
    Regex("""every\s+(\d+(?:\.\d+)?)\s+days?\b""").find(lower)?.let { m ->
        val days = m.groupValues[1].toDouble()
        if (days > 0) return DoseFrequency(1.0 / days, 1.0 / days, dailyTotal = false, label = freqLabel(1.0 / days, 1.0 / days))
    }
    if (lower.contains("alternate day")) {
        return DoseFrequency(0.5, 0.5, dailyTotal = false, label = "on alternate days (0.5 doses/day)")
    }
    if (Regex("""\b(once\s+)?weekly\b|\bonce\s+a\s+week\b""").containsMatchIn(lower)) {
        return DoseFrequency(1.0 / 7.0, 1.0 / 7.0, dailyTotal = false, label = "once weekly")
    }
    // "3 times daily" / "three times a day" / "two to four times daily"
    Regex("""(\d+|one|two|three|four|five|six)(?:\s*(?:[-–]|to)\s*(\d+|one|two|three|four|five|six))?\s+times\s+(?:daily|a\s+day|per\s+day)""")
        .find(lower)?.let { m ->
            val lo = m.groupValues[1].toDoubleOrNull() ?: WORD_NUMBERS[m.groupValues[1]] ?: return@let
            val hi = m.groupValues[2].takeIf { it.isNotEmpty() }?.let { it.toDoubleOrNull() ?: WORD_NUMBERS[it] } ?: lo
            return DoseFrequency(lo, hi, dailyTotal = false, label = freqLabel(lo, hi))
        }
    if (lower.contains("once daily") || lower.contains("once a day")) {
        return DoseFrequency(1.0, 1.0, dailyTotal = false, label = freqLabel(1.0, 1.0))
    }
    if (lower.contains("twice daily") || lower.contains("twice a day")) {
        return DoseFrequency(2.0, 2.0, dailyTotal = false, label = freqLabel(2.0, 2.0))
    }
    // Abbreviations only when written in capitals in the source, so ordinary words never match.
    Regex("""\b(OD|BD|TDS|QDS|QID|TID|BID)\b""").find(text)?.let { m ->
        val perDay = when (m.groupValues[1]) {
            "OD" -> 1.0; "BD", "BID" -> 2.0; "TDS", "TID" -> 3.0; else -> 4.0
        }
        return DoseFrequency(perDay, perDay, dailyTotal = false, label = "${m.groupValues[1]} — " + freqLabel(perDay, perDay))
    }
    if (lower.contains("single dose")) {
        return DoseFrequency(null, null, dailyTotal = false, label = "single dose")
    }
    // Bare "daily" / "per day" / "/day": a daily total whose split is not stated.
    if (Regex("""\bdaily\b|per\s+day|/\s*day\b""").containsMatchIn(lower)) {
        return DoseFrequency(null, null, dailyTotal = true, label = "daily total (frequency not stated in stored text)")
    }
    return null
}

/** A dose amount re-expressed per dose, per day and per hour. Null where it cannot be derived. */
internal data class DoseSchedule(
    val perDoseLow: Double?, val perDoseHigh: Double?,
    val perDayLow: Double?, val perDayHigh: Double?,
    val perHourLow: Double?, val perHourHigh: Double?
)

/**
 * Derives the full schedule from one stated amount. [low]/[high] are the amount range on [basis];
 * [frequency] supplies the doses-per-day used to move between per-dose and per-day. Ranges are
 * widened honestly: the smallest per-dose amount pairs the smallest total with the most doses.
 */
internal fun recalculateDose(low: Double, high: Double?, basis: DoseBasis, frequency: DoseFrequency?): DoseSchedule {
    val hi = high ?: low
    val fLo = frequency?.dosesPerDayLow
    val fHi = frequency?.dosesPerDayHigh
    val perDay: Pair<Double, Double>? = when (basis) {
        DoseBasis.PER_DAY -> low to hi
        DoseBasis.PER_HOUR -> low * 24.0 to hi * 24.0
        DoseBasis.PER_MIN -> low * 1440.0 to hi * 1440.0
        DoseBasis.PER_DOSE -> if (fLo != null && fHi != null) low * fLo to hi * fHi else null
    }
    val perDose: Pair<Double, Double>? = when (basis) {
        DoseBasis.PER_DOSE -> low to hi
        else -> if (perDay != null && fLo != null && fHi != null && fLo > 0) {
            perDay.first / fHi to perDay.second / fLo
        } else null
    }
    val perHour: Pair<Double, Double>? = when (basis) {
        DoseBasis.PER_HOUR -> low to hi
        DoseBasis.PER_MIN -> low * 60.0 to hi * 60.0
        else -> perDay?.let { it.first / 24.0 to it.second / 24.0 }
    }
    return DoseSchedule(
        perDose?.first, perDose?.second,
        perDay?.first, perDay?.second,
        perHour?.first, perHour?.second
    )
}

// ── Unit conversion for dose / concentration amounts (iteration #12) ─────────────────────

private val MASS_TO_MCG = mapOf("ng" to 0.001, "mcg" to 1.0, "mg" to 1000.0, "g" to 1_000_000.0)

/**
 * Converts [value] between amount units. Mass units (ng/mcg/mg/g) convert through mcg; units and
 * IU only convert to themselves. Returns null for an incompatible pair, so the UI can refuse
 * instead of silently treating milligrams as micrograms.
 */
internal fun convertAmountUnit(value: Double, fromUnit: String, toUnit: String): Double? {
    if (fromUnit == toUnit) return value
    val from = MASS_TO_MCG[fromUnit] ?: return null
    val to = MASS_TO_MCG[toUnit] ?: return null
    return value * from / to
}

/** Canonical dose-unit order; the tool offers only the units a drug's stored doses actually use. */
internal val DOSE_UNIT_ORDER = listOf(
    "mg", "mcg", "ng", "g", "units", "IU", "mg/kg", "mcg/kg", "ng/kg", "g/kg", "units/kg", "IU/kg"
)

/** The subset of [DOSE_UNIT_ORDER] present in [present], in canonical order. Empty stays empty. */
internal fun doseUnitsPresent(present: Collection<String>): List<String> =
    DOSE_UNIT_ORDER.filter { it in present }

// ── Special populations: stored text only, never an invented adjustment (iteration #14) ───

/** Short explainer shown inside the age-group box for each population choice. */
internal fun populationExplainer(population: String): String = when (population) {
    "Adult" -> "Stored adult dose lines for this drug. Weight-based (per-kg) lines still need the patient's weight."
    "Child" -> "Stored child dose lines. Most are per-kg: enter the child's weight so the amount is calculated, and check the stated maximum."
    "Neonate" -> "Stored neonatal dose lines. Check gestational and postnatal age against the drug page — neonatal doses change quickly with age."
    "Pregnancy / lactation" -> "No separate pregnancy dose is stored for most drugs. The age-group lines below are NOT adjusted for pregnancy; stored pregnancy/breastfeeding text is shown underneath."
    "Renal impairment" -> "No renal dose adjustment is stored in the dosing lines. The age-group lines below are NOT renal-adjusted; stored renal cautions are shown underneath — check eGFR/CrCl and the local formulary before prescribing."
    else -> "Stored dose lines for this drug."
}

private val RENAL_DOSING_KEYWORDS = listOf(
    "renal impairment", "impaired renal", "renal failure", "kidney failure", "egfr",
    "creatinine clearance", "crcl", "dialysis", "haemodialysis", "hemodialysis",
    "reduce the dose", "dose reduction", "reduce dose"
)
private val RENAL_SECTION_KEYWORDS = listOf(
    "renal", "kidney", "egfr", "creatinine clearance", "crcl", "dialysis",
    "haemodialysis", "hemodialysis"
)
private val PREGNANCY_KEYWORDS = listOf("pregnan", "lactation", "breastfeed", "breast-feed", "trimester")

/**
 * Stored lines relevant to renal impairment, as (section heading, line) pairs.
 *
 * Root cause of "renal impairment dose not working": the shipped dosing data has no
 * renal-impairment population at all — dosing lines are Adult/Child/Neonate only — so filtering
 * dose lines by "renal" matched almost nothing (or an indication such as "renal osteodystrophy")
 * and the tool silently fell back to showing every line. The renal information that IS stored
 * lives in Contraindications / Monitoring / Pharmacokinetics / Overview. Those lines are surfaced
 * verbatim here; no percentage reduction is ever invented.
 */
internal fun renalCautionLines(sections: List<Pair<String, String>>): List<Pair<String, String>> =
    specialPopulationLines(sections, RENAL_SECTION_KEYWORDS, RENAL_DOSING_KEYWORDS)

/** Stored pregnancy / breastfeeding lines, as (section heading, line) pairs. */
internal fun pregnancyCautionLines(sections: List<Pair<String, String>>): List<Pair<String, String>> =
    specialPopulationLines(sections, PREGNANCY_KEYWORDS, PREGNANCY_KEYWORDS)

private fun specialPopulationLines(
    sections: List<Pair<String, String>>,
    sectionKeywords: List<String>,
    dosingKeywords: List<String>
): List<Pair<String, String>> {
    val out = ArrayList<Pair<String, String>>()
    sections.forEach { (heading, body) ->
        val isDosing = heading.startsWith("Dosing", ignoreCase = true)
        val keywords = if (isDosing) dosingKeywords else sectionKeywords
        body.lines().map { it.trim().trimStart('•').trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val lower = line.lowercase()
            // Indications that merely name a kidney condition are not a renal dose adjustment.
            if (lower.contains("renal cell carcinoma") || lower.contains("renal osteodystrophy")) return@forEach
            if (keywords.any { lower.contains(it) }) out.add(heading to line.replace("{{", "").replace("}}", ""))
        }
    }
    return out.distinctBy { it.second }.take(12)
}
