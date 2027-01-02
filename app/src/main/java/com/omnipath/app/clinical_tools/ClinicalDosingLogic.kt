package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*
import com.omnipath.app.BuildConfig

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
    // "q4h" / "q4-6h" / "q6 hourly" abbreviations.
    Regex("""\bq\s*(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*h(?:ou)?r(?:ly|s)?\b""").find(lower)?.let { m ->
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
internal fun populationExplainer(population: String): String = when {
    population.startsWith("Renal impairment") -> "No renal dose adjustment is stored in the dosing lines. The age-group lines below are NOT renal-adjusted; stored renal cautions are shown underneath — check eGFR/CrCl and the local formulary before prescribing."
    population.startsWith("Pregnancy") -> "No separate pregnancy dose is stored for most drugs. The age-group lines below are NOT adjusted for pregnancy; stored pregnancy/breastfeeding text is shown underneath."
    population.startsWith("Neonate") || population.startsWith("Neonatal") -> "Stored neonatal dose lines. Check gestational and postnatal age against the drug page — neonatal doses change quickly with age."
    population.startsWith("Child") || population.startsWith("Adolescent") || population.startsWith("Infant") ->
        "Stored child dose lines for $population. Most are per-kg: enter the child's weight so the amount is calculated, and check the stated maximum."
    population.startsWith("Adult") -> "Stored adult dose lines for $population. Weight-based (per-kg) lines still need the patient's weight."
    else -> "Stored dose lines for $population."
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

// ── v56: drug-DB-driven dose calculator (problems 2–4, 7–8) ──────────────────────────────
// Stored dosing section lines are built as
//   "• Adult · Tablet (Oral): 500-1000mg every 4-6 hours · Maximum 4g daily — BNF 80"
// i.e. population, formulation and route are in the line prefix. The calculator parses that
// prefix instead of asking the user to re-type it: selecting a drug auto-fills population,
// formulation and dosage, and every dropdown is limited to values present in that drug's
// stored lines. Strengths/concentrations are almost never stored (2 of 2,030 dosing rows carry
// a mg/mL concentration), so a syrup/injection mL conversion uses a concentration parsed from
// the stored text when present and otherwise one the user reads off the bottle/vial label —
// a concentration is never invented.

/** One stored dosing line, split into population / formulation / route / dose text. */
internal data class DrugDoseLine(
    val population: String,
    val formulation: String,
    val route: String,
    /** Formulation as offered in the dropdown, e.g. "Tablet · Oral"; never blank. */
    val formulationLabel: String,
    val label: String,
    val text: String,
    val parsed: StoredDose,
    /** Stored age band stated in this line ("1-3 months", "6-12 years"), when present. */
    val ageBand: AgeBand? = null
) {
    val computable: Boolean get() = parsed.kind != StoredDoseKind.NOT_PARSED && parsed.low != null
    /** v61 R-D1 safety category (default UNVERIFIED; parser success never promotes). */
    val category: DoseValidationCategory get() = parsed.category
    /** Dose unit as offered in the unit dropdown, e.g. "mg" or "mg/kg"; blank if not parsed. */
    val unitLabel: String
        get() = if (!computable || parsed.unit.isBlank()) "" else parsed.unit + if (parsed.perKg) "/kg" else ""
}

private val ROUTE_WORDS = listOf(
    "oral", "intravenous", "intramuscular", "subcutaneous", "inhal", "topical", "rectal",
    "ophthalmic", "intranasal", "vaginal", "sublingual", "injection", "transfusion", "spinal",
    "epidural", "intratracheal", "nebulis", "nebuliz"
)

/** Splits "Tablet (Oral)" into formulation "Tablet" and route "Oral"; keeps other parentheses. */
internal fun splitFormulationRoute(raw: String): Pair<String, String> {
    val text = raw.trim()
    val m = Regex("""^(.*)\s\(([^()]*)\)$""").find(text) ?: return text to ""
    val inside = m.groupValues[2].trim()
    return if (ROUTE_WORDS.any { inside.lowercase().contains(it) }) {
        m.groupValues[1].trim() to inside
    } else {
        text to ""
    }
}

/**
 * Parses a drug's sections into dose lines. [sections] are (heading, body) pairs; only
 * "Dosing…" headings are read. Semicolon-separated alternatives/age bands become separate
 * lines sharing the same population/formulation prefix.
 */
internal fun parseDrugDoseLines(sections: List<Pair<String, String>>): List<DrugDoseLine> {
    val out = ArrayList<DrugDoseLine>()
    sections.filter { it.first.startsWith("Dosing", ignoreCase = true) }.forEach { (_, body) ->
        body.lines().map { it.trim().trimStart('•').trim() }.filter { it.isNotEmpty() }.forEach { rawLine ->
            val line = rawLine.substringBefore(" — ").trim()
            val prefix = line.substringBefore(":", "").trim()
            val rest = if (line.contains(":")) line.substringAfter(":").trim() else line
            val prefixParts = prefix.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }
            val population = prefixParts.firstOrNull().orEmpty().ifBlank { "Population not stated" }
            val (formulation, route) = splitFormulationRoute(prefixParts.drop(1).joinToString(" · "))
            val formulationLabel = when {
                formulation.isBlank() -> "Formulation not stated"
                route.isBlank() -> formulation
                else -> "$formulation · $route"
            }
            val pieces = rest.split(";").map { it.trim() }.filter { it.isNotEmpty() }
            // A trailing maximum piece ("…; 6-12 years: 240mg every 6 hours; Maximum
            // 60mg/kg daily") caps every regimen in the same stored line. It must attach to
            // its sibling age bands, not become a dose line of its own (Variant F cap fix).
            val capPieces = pieces.filter {
                val p = parseStoredDoseLine(it)
                p.kind == StoredDoseKind.NOT_PARSED && p.caps.isNotEmpty()
            }
            val dosePieces = pieces.filter { it !in capPieces }.ifEmpty { pieces }
            // The DB joins dosing parts with " · ", so a line-level maximum often arrives
            // as a trailing segment of the last age band ("…240mg every 6 hours ·
            // Maximum 60mg/kg daily"); that cap belongs to every band in the line too.
            val trailingCaps = pieces.flatMap { piece ->
                Regex("""[·;]\s*(?:maximum|max|not exceeding)\b.*$""", RegexOption.IGNORE_CASE)
                    .find(piece)?.let { parseDoseCaps(it.value, basisPerDay = parseStoredDoseLine(piece).basis == DoseBasis.PER_DAY) }.orEmpty()
            }
            val siblingCaps = (capPieces.flatMap { parseStoredDoseLine(it).caps } + trailingCaps).distinct()
            // v61 R-D2: a maximum taken from a needs-review piece marks every regimen it
            // caps as needs-review too; otherwise a needs-review cap would silently shape
            // a calculated number for an unmarked sibling regimen.
            val siblingCapsNeedReview =
                capPieces.any { parseStoredDoseLine(it).needsReview } ||
                    pieces.any { piece ->
                        Regex("""[·;]\\s*(?:maximum|max|not exceeding)\\b.*$""", RegexOption.IGNORE_CASE)
                            .containsMatchIn(piece) && parseStoredDoseLine(piece).needsReview
                    }
            // A marker in the prefix (e.g. wrapping the whole line) marks every piece.
            val prefixNeedsReview = prefix.contains("{{") || prefix.contains("}}")
            dosePieces.forEach { piece ->
                val parsed0 = parseStoredDoseLine(piece)
                val parsedWithCaps = if (siblingCaps.isEmpty() || piece in capPieces) parsed0 else parsed0.copy(
                    caps = (parsed0.caps + siblingCaps).distinct(),
                    max = (parsed0.caps + siblingCaps).firstOrNull()?.value,
                    maxUnit = (parsed0.caps + siblingCaps).firstOrNull()?.unit.orEmpty(),
                    needsReview = parsed0.needsReview || siblingCapsNeedReview,
                    original = piece + capPieces.joinToString("") { "; $it" }
                )
                val parsed = if (prefixNeedsReview && !parsedWithCaps.needsReview)
                    parsedWithCaps.copy(needsReview = true) else parsedWithCaps
                out.add(
                    DrugDoseLine(
                        population = population,
                        formulation = formulation,
                        route = route,
                        formulationLabel = formulationLabel,
                        label = if (prefix.isBlank()) piece else "$prefix: $piece",
                        text = piece,
                        parsed = parsed,
                        ageBand = parseAgeBand(piece)
                    )
                )
            }
        }
    }
    return out.distinctBy { it.label }
}

/** Populations present in [lines], Adult first, then Child, Neonate, then the rest as stored. */
internal fun populationsPresent(lines: List<DrugDoseLine>): List<String> {
    fun rank(p: String): Int = when {
        p.equals("Adult", true) -> 0
        p.startsWith("Adult", true) -> 1
        p.equals("Child", true) -> 2
        p.startsWith("Child", true) || p.startsWith("Adolescent", true) || p.startsWith("Infant", true) -> 3
        p.startsWith("Neonate", true) || p.startsWith("Neonatal", true) -> 4
        else -> 5
    }
    return lines.map { it.population }.filter { it.isNotBlank() }.distinct()
        .sortedWith(compareBy({ rank(it) }, { it.lowercase() }))
}

/** Formulation labels present for [population] (all formulations when population is null). */
internal fun formulationsPresent(lines: List<DrugDoseLine>, population: String?): List<String> =
    lines.filter { population == null || it.population == population }
        .map { it.formulationLabel }.distinct()

/** Dose units present in [lines] only — the unit dropdown offers nothing the drug does not use. */
internal fun unitsPresent(lines: List<DrugDoseLine>): List<String> =
    doseUnitsPresent(lines.map { it.unitLabel }.filter { it.isNotBlank() })

/** Lines for a population/formulation pair; null means "any" (renal/pregnancy cautions view). */
internal fun doseLinesFor(
    lines: List<DrugDoseLine>, population: String?, formulationLabel: String?
): List<DrugDoseLine> = lines.filter {
    (population == null || it.population == population) &&
        (formulationLabel == null || it.formulationLabel == formulationLabel)
}

/**
 * The line auto-filled when a drug (or a population/formulation) is selected: the first
 * computable line, preferring Adult over Child over Neonate so the auto-filled population is
 * the usual one, while a child-only drug auto-fills Child. Falls back to the first stored
 * line (shown verbatim) when nothing is computable.
 */
internal fun defaultDoseLine(lines: List<DrugDoseLine>): DrugDoseLine? {
    if (lines.isEmpty()) return null
    val pops = populationsPresent(lines)
    for (pop in pops) {
        val inPop = lines.filter { it.population == pop }
        inPop.firstOrNull { it.computable }?.let { return it }
    }
    return lines.firstOrNull { it.computable } ?: lines.first()
}

/** What kind of formulation a stored label describes; drives the conversion box. */
internal enum class FormulationKind { TABLET, CAPSULE, LIQUID, INJECTION, OTHER }

internal fun formulationKind(formulation: String, route: String): FormulationKind {
    val f = formulation.lowercase()
    val r = route.lowercase()
    return when {
        f.contains("tablet") || f.contains("caplet") -> FormulationKind.TABLET
        f.contains("capsule") -> FormulationKind.CAPSULE
        // Injection/infusion before liquid: "solution for injection" is not a syrup.
        f.contains("injection") || f.contains("infusion") ||
            r.contains("intravenous") || r.contains("intramuscular") ||
            r.contains("subcutaneous") || r == "injection" -> FormulationKind.INJECTION
        r.contains("ophthalmic") || r.contains("intranasal") || r.contains("topical") ||
            r.contains("vaginal") || f.contains("eye drops") || f.contains("nasal") ||
            f.contains("cream") || f.contains("ointment") || f.contains("inhaler") ||
            f.contains("nebulis") || f.contains("nebuliz") || f.contains("patch") ||
            f.contains("suppositor") || f.contains("pessary") || f.contains("gel") ->
            FormulationKind.OTHER
        f.contains("syrup") || f.contains("oral solution") || f.contains("oral suspension") ||
            f.contains("suspension") || f.contains("solution") || f.contains("liquid") ||
            f.contains("linctus") || f.contains("elixir") || f.contains("mixture") ||
            f.contains("oral drops") || f == "drops" -> FormulationKind.LIQUID
        else -> FormulationKind.OTHER
    }
}

/**
 * A concentration stated in stored text, normalised to amount per 1 mL but keeping the
 * label form it was read in: "250mg per 5mL" stays 250 mg per 5 mL (= 50 mg/mL), because
 * that is what is printed on the bottle — mg/mL alone invites a 5x error (Variant F).
 */
internal data class StoredConcentration(
    val amountPerMl: Double,
    val unit: String,
    val labelAmount: Double = amountPerMl,
    val labelVolumeMl: Double = 1.0
) {
    val labelText: String
        get() = if (labelVolumeMl == 1.0) "${fmtVal(labelAmount)} $unit/mL"
        else "${fmtVal(labelAmount)} $unit per ${fmtVal(labelVolumeMl)} mL (= ${fmtVal(amountPerMl)} $unit/mL)"
}

private val CONCENTRATION_RX = Regex(
    """(\d+(?:\.\d+)?)\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)\s*(?:/|in|per)\s*(\d+(?:\.\d+)?)?\s*mL\b""",
    RegexOption.IGNORE_CASE
)

/**
 * Parses "40mcg/mL" or "250mg/5mL" (= 50 mg/mL) from stored text, or null. A per-kg or
 * per-m² dose never matches: the denominator must be a volume in mL.
 */
internal fun parseStoredConcentration(text: String): StoredConcentration? {
    val m = CONCENTRATION_RX.find(text.replace("{{", "").replace("}}", "")) ?: return null
    val amount = m.groupValues[1].toDoubleOrNull() ?: return null
    val perMl = m.groupValues[3].toDoubleOrNull() ?: 1.0
    if (amount <= 0 || perMl <= 0) return null
    val unit = when (m.groupValues[2].lowercase()) {
        "milligram", "milligrams", "mg" -> "mg"
        "microgram", "micrograms", "mcg", "µg", "ug" -> "mcg"
        "nanogram", "nanograms", "ng" -> "ng"
        "gram", "grams", "g" -> "g"
        "iu" -> "IU"
        else -> "units"
    }
    return StoredConcentration(amount / perMl, unit, labelAmount = amount, labelVolumeMl = perMl)
}

/** An amount range, lower and (when the stored dose is a range) upper. */
internal data class AmountRange(val low: Double, val high: Double? = null)

/**
 * Final volume in mL for a dose amount at a stated concentration (syrup/injection):
 * mL = dose ÷ concentration-per-mL, for both ends of a range. Null when the concentration
 * is missing/non-positive or its unit cannot convert to the dose unit — no mL is invented.
 */
internal fun volumeMlForDose(
    dose: AmountRange, doseUnit: String, concentrationPerMl: Double?, concentrationUnit: String
): AmountRange? {
    if (concentrationPerMl == null || concentrationPerMl <= 0) return null
    val lowInConcUnit = convertAmountUnit(dose.low, doseUnit, concentrationUnit) ?: return null
    val highInConcUnit = dose.high?.let { convertAmountUnit(it, doseUnit, concentrationUnit) ?: return null }
    return AmountRange(lowInConcUnit / concentrationPerMl, highInConcUnit?.div(concentrationPerMl))
}

/** Number of tablets/capsules for a dose amount at a stated strength per tablet/capsule. */
internal fun countForDose(
    dose: AmountRange, doseUnit: String, strengthPerUnit: Double?, strengthUnit: String
): AmountRange? {
    if (strengthPerUnit == null || strengthPerUnit <= 0) return null
    val low = convertAmountUnit(dose.low, doseUnit, strengthUnit) ?: return null
    val high = dose.high?.let { convertAmountUnit(it, doseUnit, strengthUnit) ?: return null }
    return AmountRange(low / strengthPerUnit, high?.div(strengthPerUnit))
}

/**
 * Converts a measured value between the units offered inside an input bar, so switching the
 * unit selector re-expresses the entered number instead of silently changing its meaning
 * (20 kg → 20,000 g; 500 mg → 500,000 mcg; 1 L → 1,000 mL). Null for incompatible pairs.
 */
internal fun convertMeasuredUnit(value: Double, fromUnit: String, toUnit: String): Double? {
    if (fromUnit == toUnit) return value
    // Weight: g here is grams of body weight, not a dose mass.
    if (fromUnit == "kg" && toUnit == "g") return value * 1000.0
    if (fromUnit == "g" && toUnit == "kg") return value / 1000.0
    val volume = mapOf("mL" to 1.0, "dL" to 100.0, "L" to 1000.0)
    if (fromUnit in volume && toUnit in volume) return value * volume.getValue(fromUnit) / volume.getValue(toUnit)
    val time = mapOf("minutes" to 1.0, "minute" to 1.0, "hours" to 60.0, "hour" to 60.0)
    if (fromUnit in time && toUnit in time) return value * time.getValue(fromUnit) / time.getValue(toUnit)
    // Dose mass, plain or per-kg: convert the mass part, keep the /kg.
    val fromPerKg = fromUnit.endsWith("/kg")
    val toPerKg = toUnit.endsWith("/kg")
    if (fromPerKg != toPerKg) return null
    return convertAmountUnit(value, fromUnit.removeSuffix("/kg"), toUnit.removeSuffix("/kg"))
}

/** Patient weight in kg from the weight bar's value and its kg/g selector. */
internal fun weightInKg(value: Double?, unit: String): Double? = when {
    value == null || value <= 0 -> null
    unit == "g" -> value / 1000.0
    else -> value
}

/**
 * The fields auto-filled from a stored dose line. [EMPTY] is the cleared state: clearing the
 * drug search returns exactly this, so no stale dosage survives under an empty search (v56 #7).
 */
internal data class DoseAutoFill(
    val population: String = "",
    val formulationLabel: String = "",
    val lowText: String = "",
    val highText: String = "",
    val unit: String = "",
    val basisLabel: String = "",
    val frequencyLabel: String = "",
    val concentrationText: String = "",
    val concentrationUnit: String = "",
    /** Label volume the concentration amount is per ("250 mg per [5] mL"); "" when none stored. */
    val concentrationPerVolumeText: String = "",
    /** Concentration in label form, e.g. "250 mg per 5 mL (= 50 mg/mL)". */
    val concentrationLabel: String = "",
    /** Stored age band of the auto-filled line, e.g. "6-12 years"; "" when none stated. */
    val ageBandLabel: String = "",
    val computable: Boolean = false
) {
    companion object { val EMPTY = DoseAutoFill() }
}

internal fun doseAutoFillFor(line: DrugDoseLine): DoseAutoFill {
    val p = line.parsed
    val concentration = parseStoredConcentration(line.label)
    return DoseAutoFill(
        population = line.population,
        formulationLabel = line.formulationLabel,
        lowText = if (line.computable) fmtFieldVal(p.low!!) else "",
        highText = if (line.computable) p.high?.let { fmtFieldVal(it) }.orEmpty() else "",
        unit = line.unitLabel,
        basisLabel = when (p.basis) {
            DoseBasis.PER_DAY -> "/day (daily total)"
            DoseBasis.PER_HOUR -> "/hour"
            DoseBasis.PER_MIN -> "/min"
            DoseBasis.PER_DOSE -> "per dose"
        },
        frequencyLabel = p.frequency?.label.orEmpty(),
        concentrationText = concentration?.let { fmtFieldVal(it.labelAmount) }.orEmpty(),
        concentrationUnit = concentration?.unit.orEmpty(),
        concentrationPerVolumeText = concentration?.let { fmtFieldVal(it.labelVolumeMl) }.orEmpty(),
        concentrationLabel = concentration?.labelText.orEmpty(),
        ageBandLabel = line.ageBand?.label.orEmpty(),
        computable = line.computable
    )
}

/** Clearing the drug search clears every auto-filled field (v56 #7). */
internal fun clearedDoseAutoFill(): DoseAutoFill = DoseAutoFill.EMPTY

/**
 * A number as editable field text: like [fmtVal] but without thousands separators, which
 * `toDoubleOrNull` cannot parse back (auto-filled "1,000" would silently lose the upper
 * end of a range, and 20 kg switched to grams would become unparseable "20,000").
 */
internal fun fmtFieldVal(v: Double): String = fmtVal(v).replace(",", "")

// ── Variant F: compact clinician — indication, optional age, label strength, practical mL ──

/** A stored indication, e.g. "Fever (Adult/Child)". Population as stored, may be blank. */
internal data class DrugIndication(val label: String, val population: String = "")

/** Indications stored for a drug, in stored order; the dropdown offers nothing else. */
internal fun parseIndications(sections: List<Pair<String, String>>): List<DrugIndication> {
    val out = ArrayList<DrugIndication>()
    sections.filter { it.first.startsWith("Indications", ignoreCase = true) }.forEach { (_, body) ->
        body.lines().map { it.trim().trimStart('•').trim() }.filter { it.isNotEmpty() }.forEach { raw ->
            val clean = raw.substringBefore(" — ").replace("{{", "").replace("}}", "").trim()
            val m = Regex("""^(.*)\s\(([^()]*)\)$""").find(clean)
            val (label, population) = if (m != null && m.groupValues[2].contains(Regex("Adult|Child|Neonate|Infant|Adolescent", RegexOption.IGNORE_CASE))) {
                m.groupValues[1].trim() to m.groupValues[2].trim()
            } else clean to ""
            if (label.isNotBlank()) out.add(DrugIndication(label, population))
        }
    }
    return out.distinctBy { it.label.lowercase() }
}

/**
 * Regimen auto-filled for an indication. Stored data does not link an indication to one
 * specific dosing line, so this prefers lines whose population the indication states
 * (Adult/Child/…) and otherwise the usual default; the UI says so rather than implying
 * an indication-specific regimen was stored.
 */
internal fun defaultDoseLineForIndication(lines: List<DrugDoseLine>, indication: DrugIndication?): DrugDoseLine? {
    if (lines.isEmpty()) return null
    val pops = indication?.population?.split("/").orEmpty().map { it.trim() }.filter { it.isNotBlank() }
    if (pops.isNotEmpty()) {
        val matching = lines.filter { line -> pops.any { line.population.startsWith(it, ignoreCase = true) } }
        if (matching.isNotEmpty()) return defaultDoseLine(matching)
    }
    return defaultDoseLine(lines)
}

/** A stored age band, in months. [maxMonthsExclusive] null means no stated upper bound. */
internal data class AgeBand(val minMonths: Double, val maxMonthsExclusive: Double?, val label: String) {
    fun contains(ageMonths: Double): Boolean =
        ageMonths >= minMonths && (maxMonthsExclusive == null || ageMonths < maxMonthsExclusive)
    val spanMonths: Double get() = (maxMonthsExclusive ?: (minMonths + 1200.0)) - minMonths
}

private fun ageUnitMonths(unit: String): Double =
    if (unit.lowercase().startsWith("y")) 12.0 else 1.0

/**
 * Parses a stored age band: "1-3 months", "3-12 months", "1-5 years", "6 to 12 years",
 * "1 month-1 year", "over 12 years", "12 years and over", "under 1 year". A whole-year
 * upper bound runs to the next birthday ("6-12 years" covers a 12-year-old), and a
 * whole-month upper bound to the next month, matching how the bands are written.
 */
internal fun parseAgeBand(text: String): AgeBand? {
    val clean = text.replace("{{", "").replace("}}", "")
    Regex("""(\d+(?:\.\d+)?)\s*(months?|years?|yrs?)?\s*(?:[-–]|to)\s*(\d+(?:\.\d+)?)\s*(months?|years?|yrs?)\b""", RegexOption.IGNORE_CASE)
        .find(clean)?.let { m ->
            val hiUnit = m.groupValues[4]
            val loUnit = m.groupValues[2].ifBlank { hiUnit }
            val lo = m.groupValues[1].toDouble() * ageUnitMonths(loUnit)
            val hiRaw = m.groupValues[3].toDouble()
            val hi = (hiRaw + if (hiRaw == floorOf(hiRaw)) 1.0 else 0.0) * ageUnitMonths(hiUnit)
            if (hi > lo) return AgeBand(lo, hi, m.value.trim())
        }
    Regex("""(?:over|above|≥|>=)\s*(\d+(?:\.\d+)?)\s*(months?|years?|yrs?)\b""", RegexOption.IGNORE_CASE)
        .find(clean)?.let { m ->
            return AgeBand(m.groupValues[1].toDouble() * ageUnitMonths(m.groupValues[2]), null, m.value.trim())
        }
    Regex("""(\d+(?:\.\d+)?)\s*(months?|years?|yrs?)\s*(?:and\s+over|or\s+over|\+)""", RegexOption.IGNORE_CASE)
        .find(clean)?.let { m ->
            return AgeBand(m.groupValues[1].toDouble() * ageUnitMonths(m.groupValues[2]), null, m.value.trim())
        }
    Regex("""(?:under|below|<)\s*(\d+(?:\.\d+)?)\s*(months?|years?|yrs?)\b""", RegexOption.IGNORE_CASE)
        .find(clean)?.let { m ->
            return AgeBand(0.0, m.groupValues[1].toDouble() * ageUnitMonths(m.groupValues[2]), m.value.trim())
        }
    return null
}

private fun floorOf(v: Double): Double = kotlin.math.floor(v)

/** Age in months from the age bar's value and its years/months selector. Null if not entered. */
internal fun ageInMonths(value: Double?, unit: String): Double? = when {
    value == null || value < 0 -> null
    unit.startsWith("year", ignoreCase = true) -> value * 12.0
    else -> value
}

/** "5 years", "8 months", "18 months (1.5 years)" for result rows. */
internal fun ageLabel(ageMonths: Double): String = when {
    ageMonths < 24 -> "${fmtVal(ageMonths)} months"
    ageMonths % 12.0 == 0.0 -> "${fmtVal(ageMonths / 12.0)} years"
    else -> "${fmtVal(ageMonths / 12.0)} years (${fmtVal(ageMonths)} months)"
}

/**
 * The stored age-band line covering [ageMonths]: same formulation first, computable first,
 * narrowest band first (so 12 months picks "3-12 months" over "1-5 years").
 */
internal fun selectAgeBandLine(
    lines: List<DrugDoseLine>, ageMonths: Double, formulationLabel: String? = null
): DrugDoseLine? = lines
    .filter { it.ageBand?.contains(ageMonths) == true }
    .sortedWith(
        compareBy(
            { if (formulationLabel != null && it.formulationLabel == formulationLabel) 0 else 1 },
            { if (it.computable) 0 else 1 },
            { it.ageBand!!.spanMonths }
        )
    )
    .firstOrNull()

// Median weight-for-age anchors (months to kg), interpolated. Used ONLY to give an
// estimated weight RANGE when no weight is entered and no stored age band applies;
// every result from it is labelled needs-review and weight is always preferred.
private val MEDIAN_WEIGHT_ANCHORS = listOf(
    0.0 to 3.3, 1.0 to 4.5, 2.0 to 5.6, 3.0 to 6.4, 4.0 to 7.0, 6.0 to 7.9, 9.0 to 8.9,
    12.0 to 9.6, 15.0 to 10.3, 18.0 to 10.9, 24.0 to 12.2, 36.0 to 14.3, 48.0 to 16.3,
    60.0 to 18.4, 72.0 to 20.5, 84.0 to 22.9, 96.0 to 25.4, 108.0 to 28.1, 120.0 to 31.2,
    132.0 to 34.9, 144.0 to 39.0, 156.0 to 43.5, 168.0 to 47.8, 180.0 to 52.0,
    192.0 to 56.0, 204.0 to 60.0, 216.0 to 64.0
)

internal fun medianWeightKg(ageMonths: Double): Double? {
    if (ageMonths < 0 || ageMonths > 216.0) return null
    val upper = MEDIAN_WEIGHT_ANCHORS.firstOrNull { it.first >= ageMonths } ?: return null
    val lower = MEDIAN_WEIGHT_ANCHORS.lastOrNull { it.first <= ageMonths } ?: return upper.second
    if (upper.first == lower.first) return lower.second
    val t = (ageMonths - lower.first) / (upper.first - lower.first)
    return lower.second + t * (upper.second - lower.second)
}

/**
 * Estimated weight range for an age (±15% around the median), or null for adults —
 * an adult's weight is not estimated from age; enter the weight.
 */
internal fun estimatedWeightRangeKg(ageMonths: Double): AmountRange? {
    if (ageMonths >= 216.0) return null
    val median = medianWeightKg(ageMonths) ?: return null
    return AmountRange(median * 0.85, median * 1.15)
}

/** Plausibility checks across age, weight and the regimen's population. Warnings only. */
internal fun plausibilityWarnings(ageMonths: Double?, weightKg: Double?, population: String): List<String> {
    val out = ArrayList<String>()
    if (ageMonths != null && (ageMonths < 0 || ageMonths > 1440.0)) {
        out.add("Age looks implausible (${ageLabel(ageMonths)}) — check the age and its years/months selector.")
    }
    if (weightKg != null && weightKg > 0) {
        if (ageMonths != null && ageMonths < 216.0) {
            medianWeightKg(ageMonths)?.let { median ->
                if (weightKg < median * 0.55 || weightKg > median * 2.0) {
                    out.add(
                        "Weight ${fmtVal(weightKg)} kg is well outside the usual range for ${ageLabel(ageMonths)} " +
                            "(median about ${fmtVal(median)} kg) — check the weight, its kg/g selector and the age before using this dose."
                    )
                }
            }
        }
        if ((ageMonths == null || ageMonths >= 216.0) && (weightKg < 30.0 || weightKg > 250.0)) {
            out.add("Weight ${fmtVal(weightKg)} kg is unusual for an adult — check the weight and its kg/g selector.")
        }
    }
    if (ageMonths != null) {
        when {
            population.startsWith("Adult", true) && ageMonths < 144.0 ->
                out.add("Adult regimen selected for a child aged ${ageLabel(ageMonths)} — check the population/regimen; a stored child or age-band dose may apply.")
            (population.startsWith("Child", true) || population.startsWith("Adolescent", true)) && ageMonths >= 216.0 ->
                out.add("Child regimen selected at age ${ageLabel(ageMonths)} — check the population/regimen; the adult dose may apply.")
            (population.startsWith("Neonate", true) || population.startsWith("Neonatal", true)) && ageMonths > 1.0 ->
                out.add("Neonatal regimen selected at age ${ageLabel(ageMonths)} — neonatal doses are for the first 28 days; check the population/regimen.")
            population.startsWith("Infant", true) && ageMonths > 12.0 ->
                out.add("Infant regimen selected at age ${ageLabel(ageMonths)} — check the population/regimen.")
        }
    }
    return out
}

/** Result of a weight-and/or-age calculation, with how the weight was obtained. */
internal data class AgeDoseResult(
    val calc: DoseCalc,
    /** Actual weight used; null when an estimate or a flat/age-band dose was used. */
    val weightUsedKg: Double? = null,
    /** Estimated weight range used (age-only, needs-review); null otherwise. */
    val estimatedWeightKg: AmountRange? = null,
    val warnings: List<String> = emptyList()
)

private fun mergedRange(lowCalc: AmountRange?, highCalc: AmountRange?): AmountRange? {
    if (lowCalc == null) return highCalc
    if (highCalc == null) return lowCalc
    val hi = maxOf(lowCalc.high ?: lowCalc.low, highCalc.high ?: highCalc.low)
    return AmountRange(lowCalc.low, hi.takeIf { it != lowCalc.low })
}

private fun rangeTextOf(range: AmountRange?, unit: String): String? {
    if (range == null) return null
    val hi = range.high
    return if (hi == null || hi == range.low) doseAmountText(range.low, unit)
    else "${doseAmountText(range.low, unit)} – ${doseAmountText(hi, unit)}"
}

/**
 * Variant F patient input: weight is preferred; age is optional. With weight, age only
 * drives plausibility and age-band checks. Without weight, a flat stored age-band dose
 * calculates as stored; a per-kg dose calculates across an estimated weight range for
 * the age, labelled needs-review at every step. Adults get no age estimate.
 */
internal fun calculateWithOptionalAge(
    dose: StoredDose,
    weightKg: Double?,
    ageMonths: Double?,
    population: String = "",
    storedAgeBand: AgeBand? = null,
    reviewMode: Boolean = BuildConfig.CLINICAL_REVIEW_MODE
): AgeDoseResult {
    val warnings = plausibilityWarnings(ageMonths, weightKg, population).toMutableList()
    if (storedAgeBand != null && ageMonths != null && !storedAgeBand.contains(ageMonths)) {
        warnings.add(
            "Age ${ageLabel(ageMonths)} is outside this regimen's stored age band (${storedAgeBand.label}) — select the regimen for the patient's age."
        )
    }
    // Review mode only (gate adjustment 2026-12-23): R-D2 + R-D1 refuse
    // needs-review and every non-verified category before
    // weight/estimated-weight handling, so an age-derived estimate (R-D4:
    // itself a calculation) is never derived for a dose that may not
    // calculate. In development mode (default) weight and estimated-weight
    // paths calculate with the development-mode warning from
    // calculateStoredDose.
    if (reviewMode && (dose.needsReview || !dose.category.canCalculate)) {
        return AgeDoseResult(calculateStoredDose(dose, null, reviewMode), warnings = warnings)
    }
    if (weightKg != null && weightKg > 0) {
        if (ageMonths != null) warnings.add("Weight entered, so the dose is calculated from the actual weight; age was used only for plausibility/age-band checks.")
        return AgeDoseResult(calculateStoredDose(dose, weightKg, reviewMode), weightUsedKg = weightKg, warnings = warnings)
    }
    if (!dose.perKg) {
        if (ageMonths != null && storedAgeBand != null && storedAgeBand.contains(ageMonths)) {
            warnings.add("Age ${ageLabel(ageMonths)} falls in the stored age band ${storedAgeBand.label}; this is the stored flat dose for that band — no weight needed, but confirm weight-based maximums on the drug page.")
        }
        return AgeDoseResult(calculateStoredDose(dose, null, reviewMode), warnings = warnings)
    }
    if (ageMonths == null) {
        return AgeDoseResult(calculateStoredDose(dose, null, reviewMode), warnings = warnings)
    }
    val estimate = estimatedWeightRangeKg(ageMonths)
    if (estimate == null) {
        warnings.add("No weight entered and an adult weight is not estimated from age — enter the patient's weight for this per-kg dose.")
        val calc = calculateStoredDose(dose, null, reviewMode)
        return AgeDoseResult(
            calc.copy(headline = "Enter weight", detail = "A per-kg dose for an adult needs the actual weight; it is not estimated from age."),
            warnings = warnings
        )
    }
    val estHigh = estimate.high ?: estimate.low
    val calcLow = calculateStoredDose(dose, estimate.low, reviewMode)
    val calcHigh = calculateStoredDose(dose, estHigh, reviewMode)
    val perDose = mergedRange(calcLow.perDose, calcHigh.perDose)
    val perDay = mergedRange(calcLow.perDay, calcHigh.perDay)
    val uncappedPerDose = mergedRange(calcLow.uncappedPerDose, calcHigh.uncappedPerDose)
    val uncappedPerDay = mergedRange(calcLow.uncappedPerDay, calcHigh.uncappedPerDay)
    val capped = calcLow.capped || calcHigh.capped
    val perDoseText = rangeTextOf(perDose, dose.unit)
    val perDayText = rangeTextOf(perDay, dose.unit)
    val rows = ArrayList<Pair<String, String>>()
    rows.add("Age (no weight)" to ageLabel(ageMonths))
    rows.add(
        "Estimated weight" to
            "${fmtVal(estimate.low)} – ${fmtVal(estHigh)} kg (needs-review estimate for age; weigh the patient)"
    )
    calcHigh.rows.forEach { (label, value) ->
        rows.add(
            label to when (label) {
                "Per dose" -> (perDoseText ?: value) + if (dose.prn) " PRN (when required)" else ""
                "Daily total", "Average per day", "Max possible in 24 h (PRN)" ->
                    (perDayText?.let { "$it/day" } ?: value) + if (capped) " (capped)" else ""
                "Uncapped per dose" -> rangeTextOf(uncappedPerDose, dose.unit) ?: value
                "Uncapped daily" -> rangeTextOf(uncappedPerDay, dose.unit)?.let { "$it/day" } ?: value
                else -> value
            }
        )
    }
    warnings.add(
        0,
        "Needs-review estimate: no weight entered, so this per-kg dose was calculated across an estimated weight range " +
            "(${fmtVal(estimate.low)} – ${fmtVal(estHigh)} kg) for age ${ageLabel(ageMonths)}. Weigh the patient and recalculate from the actual weight before prescribing."
    )
    val headline = (when {
        perDoseText != null -> "$perDoseText per dose" + if (dose.prn) " PRN" else ""
        perDayText != null -> "$perDayText/day"
        else -> calcHigh.headline
    }) + if (capped) " (capped)" else "" + " · estimated from age"
    val merged = calcHigh.copy(
        headline = headline,
        rows = rows,
        warnings = (calcLow.warnings + calcHigh.warnings).distinct(),
        perDose = perDose,
        perDay = perDay,
        uncappedPerDose = uncappedPerDose,
        uncappedPerDay = uncappedPerDay,
        capped = capped,
        capsApplied = (calcLow.capsApplied + calcHigh.capsApplied).distinct(),
        needsReview = true,
        category = dose.category
    )
    return AgeDoseResult(merged, estimatedWeightKg = estimate, warnings = warnings)
}

/** A strength as printed on a label/pack: amount per volume (liquid) or per tablet/capsule. */
internal data class LabelStrength(
    val amount: Double,
    val unit: String,
    /** Volume the amount is per, in mL; null for a per-tablet/capsule strength. */
    val perVolumeMl: Double?
) {
    val amountPerMl: Double? get() = perVolumeMl?.takeIf { it > 0 }?.let { amount / it }
    // v59: no "per tablet/capsule" suffix — a strength with no volume applies to
    // tablets, eye drops (%), inhalers and more, and the suffix was wrong for
    // all but tablets. The count row already names the unit ("Tablets … at 500 mg each").
    val label: String
        get() = when {
            perVolumeMl == null -> "${fmtVal(amount)} $unit"
            perVolumeMl == 1.0 -> "${fmtVal(amount)} $unit/mL"
            else -> "${fmtVal(amount)} $unit per ${fmtVal(perVolumeMl)} mL (= ${fmtVal(amount / perVolumeMl)} $unit/mL)"
        }
}

/**
 * Strengths actually present in this drug's stored lines — the strength dropdown offers
 * only these (plus entering the label by hand). Liquids/injections: label concentrations
 * ("250mg per 5mL"). Tablets/capsules: a strength stated in the formulation itself
 * ("Tablet (500mg)"); a dose amount is never passed off as a tablet strength.
 */
internal fun storedLabelStrengths(lines: List<DrugDoseLine>): List<LabelStrength> {
    val out = ArrayList<LabelStrength>()
    lines.forEach { line ->
        parseStoredConcentration(line.label)?.let { c ->
            out.add(LabelStrength(c.labelAmount, c.unit, c.labelVolumeMl))
        }
        parseStoredConcentration(line.formulation)?.let { c ->
            out.add(LabelStrength(c.labelAmount, c.unit, c.labelVolumeMl))
        }
        if (formulationKind(line.formulation, line.route) == FormulationKind.TABLET ||
            formulationKind(line.formulation, line.route) == FormulationKind.CAPSULE
        ) {
            Regex("""(\d+(?:\.\d+)?)\s*(mg|mcg|g|units?|iu)\b""", RegexOption.IGNORE_CASE)
                .findAll(line.formulation).forEach { m ->
                    val amount = m.groupValues[1].toDoubleOrNull() ?: return@forEach
                    val unit = when (m.groupValues[2].lowercase()) {
                        "iu" -> "IU"; "unit", "units" -> "units"; else -> m.groupValues[2].lowercase()
                    }
                    out.add(LabelStrength(amount, unit, null))
                }
        }
    }
    return out.distinct()
}

// ── v59: formulations[] as the source of formulation/strength dropdowns ─────────────
// Root cause of "levofloxacin has an infusion but the calculator shows only
// tablets": the calculator built its formulation list from dosing[] lines only
// (formulationsPresent), while the v58 formulations[] data — every form with its
// stated strengths — sits in the drug's "Formulations" section and was never
// read. 1,531 of 3,793 forms (40.4%) have no dosing[] line and were unreachable.
// The section is the source to parse: the flat `strength` facets do not link a
// strength to its form. Section lines look like:
//   "• Tablet (Oral) — strengths: 250 mg, 500 mg [needs review]"
//   "• Solution for infusion (Intravenous) — strengths: 5 mg/1 mL [needs review]"
//   "• Eye drops (Ophthalmic) — strengths: 0.5 % [needs review]"
//   "• Cream (Topical) — strengths: not stated in source data"
// Section text carries entity-link markup ("⟦CLS:ophthalmic|Ophthalmic⟧") that
// must be stripped to the display text before parsing. Nothing is invented:
// a form with no stated strengths offers none.

/** One stored formulation with the strengths stated for THAT form. */
internal data class DrugFormulation(
    val form: String,
    val route: String,
    val strengths: List<LabelStrength>,
    val needsReview: Boolean
) {
    /** Dropdown label, e.g. "Solution for infusion · Intravenous". */
    val label: String get() = if (route.isBlank()) form else "$form · $route"
}

/** Entity-link markup ("⟦DRG:atropine|atropine⟧") to its display text ("atropine"). */
internal fun stripLinkMarkup(text: String): String =
    text.replace(Regex("""⟦[^|]*\|([^⟧]*)⟧"""), "$1")
        .replace("{{", "").replace("}}", "")

/**
 * Parses one strength label as printed in the "Formulations" section into a
 * [LabelStrength]: "250 mg" (per tablet/capsule), "5 mg/1 mL" and "25 mcg per
 * 5 mL" (per volume), "0.5 %" (per cent, no volume). The amount/unit are read
 * from the LAST number+unit in the label, so a drug-name prefix ("Diphenoxylate
 * hydrochloride 2.5 mg") parses as 2.5 mg. Returns null for "not stated".
 */
internal fun parseLabelStrength(raw: String): LabelStrength? {
    val label = stripLinkMarkup(raw).trim()
    if (label.isBlank() || label.startsWith("not stated", ignoreCase = true)) return null
    // "5 mg/1 mL" / "25 mcg per 5 mL": the volume the amount is per.
    val perVolume = Regex("""(?:/|per)\s*(\d+(?:\.\d+)?)\s*mL\b""", RegexOption.IGNORE_CASE)
        .find(label)?.groupValues?.get(1)?.toDoubleOrNull()
    // No word boundary after the unit: "%" is not a word character, so "0.5 %"
    // never matched "\b". Amounts may carry thousands separators ("1,000 units").
    val amountUnit = Regex(
        """([\d,]+(?:\.\d+)?)\s*(milligrams?|micrograms?|microg|nanograms?|grams?|mg|mcg|µg|ug|ng|g|million\s+units|units?|iu|mu|%)(?![A-Za-z])""",
        RegexOption.IGNORE_CASE
    ).findAll(label).lastOrNull() ?: return null
    val amount = amountUnit.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
    val unit = when (amountUnit.groupValues[2].lowercase()) {
        "milligram", "milligrams", "mg" -> "mg"
        "microgram", "micrograms", "microg", "mcg", "µg", "ug" -> "mcg"
        "nanogram", "nanograms", "ng" -> "ng"
        "gram", "grams", "g" -> "g"
        "iu" -> "IU"
        "mu" -> "MU"
        "unit", "units" -> "units"
        "million units" -> "million units"
        "%" -> "%"
        else -> amountUnit.groupValues[2].lowercase()
    }
    // A bare "1 mg/mL" strength: the amount is per 1 mL.
    val perMl = perVolume ?: if (Regex("""/\s*mL\b""", RegexOption.IGNORE_CASE).containsMatchIn(label)) 1.0 else null
    return LabelStrength(amount, unit, perMl)
}

/** Parses a drug's "Formulations" section into its stored formulations. */
internal fun parseDrugFormulations(sections: List<Pair<String, String>>): List<DrugFormulation> {
    val out = ArrayList<DrugFormulation>()
    sections.filter { it.first.startsWith("Formulations", ignoreCase = true) }.forEach { (_, body) ->
        body.lines().map { it.trim().trimStart('•').trim() }.filter { it.isNotEmpty() }.forEach { rawLine ->
            val line = stripLinkMarkup(rawLine)
            val parts = line.split(" — strengths: ", ignoreCase = true)
            if (parts.size < 2) return@forEach
            val (form, route) = splitFormulationRoute(parts[0].trim())
            if (form.isBlank()) return@forEach
            val needsReview = parts[1].contains("[needs review]", ignoreCase = true)
            val strengthsText = parts[1].substringBefore(" [needs review]").trim()
            val strengths = if (strengthsText.startsWith("not stated", ignoreCase = true)) {
                emptyList()
            } else {
                // Strengths are comma-joined in the section text, but so are
                // thousands separators ("1,000 units/mL") — protect those commas
                // first (twice, for "1,000,000"), then split on the joins.
                var joined = strengthsText
                repeat(2) { joined = joined.replace(Regex("""(\d),(\d{3})(?!\d)"""), "$1$2") }
                joined.split(",").mapNotNull { parseLabelStrength(it) }
            }
            out.add(DrugFormulation(form, route, strengths, needsReview))
        }
    }
    return out.distinctBy { it.label.lowercase() }
}

/**
 * Formulation labels offered for a drug: every stored formulation first (in
 * stored order), then any formulation that only appears in a dosing[] line
 * (e.g. a combined "Tablet / Injection" row). [population] narrows the dosing
 * lines only — formulations[] is not population-specific, so a form is never
 * hidden because its dosing line is for another population.
 */
internal fun allFormulationLabels(
    doseLines: List<DrugDoseLine>,
    formulations: List<DrugFormulation>,
    population: String? = null
): List<String> {
    val labels = formulations.map { it.label }.toMutableList()
    formulationsPresent(doseLines, population).forEach { label ->
        if (labels.none { it.equals(label, ignoreCase = true) }) labels.add(label)
    }
    return labels
}

/**
 * The strengths stored for one formulation label: exact form+route match first,
 * then any entry with the same form (a drug can store "Solution for injection"
 * under both Intravenous and Intramuscular). Empty when nothing is stated.
 */
internal fun strengthsForFormulation(
    formulations: List<DrugFormulation>,
    formulationLabel: String?
): List<LabelStrength> {
    if (formulationLabel.isNullOrBlank()) return emptyList()
    val exact = formulations.filter { it.label.equals(formulationLabel, ignoreCase = true) }
    if (exact.isNotEmpty()) return exact.flatMap { it.strengths }.distinct()
    val (form, _) = splitFormulationRoute(formulationLabel)
    return formulations.filter { it.form.equals(form, ignoreCase = true) }
        .flatMap { it.strengths }.distinct()
}

/** Route stated in a formulation label ("Tablet · Oral" / "Tablet (Oral)"); "" when none. */
internal fun routeOfFormulationLabel(label: String): String {
    val (_, parenRoute) = splitFormulationRoute(label)
    if (parenRoute.isNotBlank()) return parenRoute
    val tail = label.substringAfterLast(" · ", "").trim()
    return if (tail.isNotBlank() && ROUTE_WORDS.any { tail.lowercase().contains(it) }) tail else ""
}

/** Routes offered by [labels], in stored order; "Route not stated" only when a label has none. */
internal fun routesPresentInLabels(labels: List<String>): List<String> {
    val routes = labels.map { routeOfFormulationLabel(it) }.filter { it.isNotBlank() }.distinct()
    return if (labels.any { routeOfFormulationLabel(it).isBlank() }) routes + "Route not stated" else routes
}

/** Formulation labels for one route; null/blank means every label. */
internal fun formulationLabelsForRoute(labels: List<String>, route: String?): List<String> = when {
    route.isNullOrBlank() -> labels
    route == "Route not stated" -> labels.filter { routeOfFormulationLabel(it).isBlank() }
    else -> labels.filter { routeOfFormulationLabel(it).equals(route, ignoreCase = true) }
}

/** Daily amount range from a per-dose range and doses/day range; null when either is unknown. */
internal fun dailyRangeFromPerDose(perDose: AmountRange?, freqLow: Double?, freqHigh: Double?): AmountRange? {
    if (perDose == null || freqLow == null || freqHigh == null || freqLow <= 0 || freqHigh <= 0) return null
    val low = perDose.low * freqLow
    val high = (perDose.high ?: perDose.low) * freqHigh
    return AmountRange(low, high.takeIf { it != low })
}

/** Whole-course amount range: daily range × entered course days. Null without a positive length. */
internal fun courseTotalRange(perDay: AmountRange?, courseDays: Double?): AmountRange? {
    if (perDay == null || courseDays == null || courseDays <= 0) return null
    val low = perDay.low * courseDays
    val high = (perDay.high ?: perDay.low) * courseDays
    return AmountRange(low, high.takeIf { it != low })
}

/**
 * Copyable dosing summary: exactly the shown headline/rows/warnings, with the
 * needs-review status kept. Nothing is added that the result did not show.
 */
internal fun dosingSummaryText(
    drugName: String,
    headline: String,
    rows: List<Pair<String, String>>,
    warnings: List<String>
): String = buildString {
    appendLine("Omni Path — dosing summary (needs-review)")
    if (drugName.isNotBlank()) appendLine(drugName)
    appendLine(headline)
    rows.forEach { (k, v) -> appendLine("$k: $v") }
    warnings.distinct().forEach { appendLine("⚠ $it") }
    append("Arithmetic only — confirm indication, age, weight, route, maximum dose and local formulary before prescribing.")
}.trim()

/** One-line summary of a drug's formulations for the condition detail page. */
internal fun formulationSummary(formulations: List<DrugFormulation>): String =
    formulations.joinToString(" · ") { f ->
        f.label + ": " + if (f.strengths.isEmpty()) "strength not stated"
        else f.strengths.joinToString(", ") { it.label }
    }

/** A measurable volume: the exact mL and the practical syringe/spoon amount beside it. */
internal data class PracticalVolume(val exactMl: Double, val practicalMl: Double, val stepMl: Double) {
    val text: String
        get() = "exact ${fmtVal(exactMl)} mL → measure ${fmtVal(practicalMl)} mL (nearest ${fmtVal(stepMl)} mL)"
}

/**
 * Practical mL rounding, always shown next to the exact volume: nearest 0.1 mL below
 * 5 mL, nearest 0.5 mL at/above 5 mL. Never rounds a real dose down to zero.
 */
internal fun practicalVolumeMl(exactMl: Double): PracticalVolume {
    val step = if (exactMl < 5.0) 0.1 else 0.5
    var practical = kotlin.math.round(exactMl / step) * step
    if (practical <= 0.0 && exactMl > 0.0) practical = step
    practical = kotlin.math.round(practical * 100.0) / 100.0
    return PracticalVolume(exactMl, practical, step)
}

/** Practical rounding for both ends of a volume range. */
internal fun practicalVolumeRange(range: AmountRange): Pair<PracticalVolume, PracticalVolume?> =
    practicalVolumeMl(range.low) to range.high?.let { practicalVolumeMl(it) }
