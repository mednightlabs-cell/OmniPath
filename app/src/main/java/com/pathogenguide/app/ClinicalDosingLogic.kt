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
    val parsed: StoredDose
) {
    val computable: Boolean get() = parsed.kind != StoredDoseKind.NOT_PARSED && parsed.low != null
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
            rest.split(";").map { it.trim() }.filter { it.isNotEmpty() }.forEach { piece ->
                out.add(
                    DrugDoseLine(
                        population = population,
                        formulation = formulation,
                        route = route,
                        formulationLabel = formulationLabel,
                        label = if (prefix.isBlank()) piece else "$prefix: $piece",
                        text = piece,
                        parsed = parseStoredDoseLine(piece)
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

/** A concentration stated in stored text, normalised to amount per 1 mL. */
internal data class StoredConcentration(val amountPerMl: Double, val unit: String)

private val CONCENTRATION_RX = Regex(
    """(\d+(?:\.\d+)?)\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)\s*(?:/|in)\s*(\d+(?:\.\d+)?)?\s*mL\b""",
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
    return StoredConcentration(amount / perMl, unit)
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
        concentrationText = concentration?.let { fmtFieldVal(it.amountPerMl) }.orEmpty(),
        concentrationUnit = concentration?.unit.orEmpty(),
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
