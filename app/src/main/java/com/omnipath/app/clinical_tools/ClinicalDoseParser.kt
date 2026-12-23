package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*
import com.omnipath.app.BuildConfig

import java.util.Locale
import kotlin.math.floor

// v43 stored-dose parser. It classifies text before it calculates, so prose-only or unsupported
// stored doses remain verbatim and never produce a fabricated number.
//
// Variant F (compact clinician): maximums are TYPED caps — per dose, per day, or per kg per
// day (plus per kg per dose) — parsed with their qualifier, and applied AFTER the schedule
// (per-dose / per-day / per-hour) has been derived from amount + basis + frequency. The old
// code clamped the stated amount itself before deriving the schedule, so a per-day cap never
// bit on a per-dose amount: paracetamol 1000 mg every 4 hours showed 6 g/day under a stated
// "Maximum 4g daily". Now the uncapped schedule is derived first, every typed cap is applied
// to the quantity it actually limits, and both uncapped and capped values are shown.

internal enum class StoredDoseKind { PARSED, RANGE, NOT_PARSED }

/**
 * v61 dose-validation category, mirroring `dose_validation.category` (design §4).
 * This is a SAFETY category, not parser classification: [StoredDoseKind.PARSED] /
 * RANGE only say numbers were extracted from text and must never be presented as
 * verification. Default is [UNVERIFIED] for every parsed stored dose. Only a
 * named human reviewer may set [VERIFIED_STRUCTURED] (recorded in
 * dose_validation with source/guideline/reviewer); no parser, source tag, cap or
 * UI edit may promote a dose. Unknown stored values fall back to [UNVERIFIED].
 */
enum class DoseValidationCategory(val storageValue: String, val label: String) {
    VERIFIED_STRUCTURED("verified_structured", "Verified structured dose."),
    PARSED("parsed", "Parsed from stored text — not verified. No calculation."),
    REFERENCE_ONLY("reference_only", "Reference only — check source before prescribing."),
    UNVERIFIED("unverified", "Unverified — needs clinical review."),
    INCOMPLETE("incomplete", "Incomplete dosing information.");

    /** R-D1 (review mode): only verified_structured may calculate. */
    val canCalculate: Boolean get() = this == VERIFIED_STRUCTURED

    companion object {
        fun fromStorage(value: String?): DoseValidationCategory =
            values().firstOrNull { it.storageValue == value?.trim()?.lowercase() } ?: UNVERIFIED
    }
}

/** Stored dose text with legacy needs-review markers removed for display (never shown raw). */
internal fun doseDisplayText(raw: String): String = raw.replace("{{", "").replace("}}", "")

/** What quantity a stated maximum limits. A cap without a type is how 6 g/day slipped through. */
internal enum class DoseCapKind(val label: String) {
    PER_DOSE("per dose"),
    PER_DAY("per day"),
    PER_KG_PER_DOSE("per kg per dose"),
    PER_KG_PER_DAY("per kg per day")
}

/** One stated maximum, e.g. DoseCap(PER_DAY, 4.0, "g") or DoseCap(PER_KG_PER_DAY, 60.0, "mg"). */
internal data class DoseCap(val kind: DoseCapKind, val value: Double, val unit: String)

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
    /** First stated maximum, kept for compatibility; [caps] carries every typed maximum. */
    val max: Double? = null,
    val maxUnit: String = "",
    val needsReview: Boolean = false,
    val reason: String = "",
    /** Frequency parsed from the stored text, used to recalculate per-dose/per-day/per-hour. */
    val frequency: DoseFrequency? = null,
    /** Every typed maximum stated in the text (per dose / per day / per kg per day …). */
    val caps: List<DoseCap> = emptyList(),
    /** "PRN / when required / as required": the daily figure is a ceiling, not a schedule. */
    val prn: Boolean = false,
    /**
     * v61 R-D1 safety category. Defaults to UNVERIFIED: parsing stored text,
     * a stated cap or a source tag never promotes it. It may only be set from
     * dose_validation data written by named human review.
     */
    val category: DoseValidationCategory = DoseValidationCategory.UNVERIFIED
) {
    /** What the stored amount is expressed per, from [time] and the parsed frequency. */
    val basis: DoseBasis get() = when (time) {
        "/day" -> DoseBasis.PER_DAY
        "/hour" -> DoseBasis.PER_HOUR
        "/min" -> DoseBasis.PER_MIN
        else -> if (frequency?.dailyTotal == true) DoseBasis.PER_DAY else DoseBasis.PER_DOSE
    }

    /** Typed caps, synthesising one from the legacy [max] fields when [caps] is empty. */
    val effectiveCaps: List<DoseCap>
        get() = caps.ifEmpty {
            max?.let {
                listOf(
                    DoseCap(
                        if (basis == DoseBasis.PER_DAY) DoseCapKind.PER_DAY else DoseCapKind.PER_DOSE,
                        it, maxUnit.ifBlank { unit }
                    )
                )
            }.orEmpty()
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
    /** Calculated per-dose amount range in [unit] (weight/frequency applied, caps applied). */
    val perDose: AmountRange? = null,
    /** Calculated daily-total amount range in [unit], when a frequency allows deriving it. */
    val perDay: AmountRange? = null,
    /** Unit of [perDose]/[perDay] (the stored dose unit, e.g. "mg"). */
    val unit: String = "",
    /** Schedule before any cap, so the UI can show uncapped vs capped side by side. */
    val uncappedPerDose: AmountRange? = null,
    val uncappedPerDay: AmountRange? = null,
    /** True when at least one typed cap actually reduced a derived amount. */
    val capped: Boolean = false,
    /** Human-readable typed caps that bit, e.g. "maximum 4 g per day". */
    val capsApplied: List<String> = emptyList(),
    /** True for PRN regimens: [perDay] is the maximum possible in 24 h, not a scheduled total. */
    val prn: Boolean = false,
    /** v61 category this result was produced under; its §4 label is shown on every surface. */
    val category: DoseValidationCategory = DoseValidationCategory.UNVERIFIED
)

private val DOSE_RX = Regex(
    """(\d+(?:\.\d+)?)\s*(?:[-–]\s*(\d+(?:\.\d+)?))?\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)(?![A-Za-z])\s*(/|per)?\s*(kg|m2|m²)?(?:\s*(?:/|per)\s*(min(?:ute)?s?|h(?:ou)?rs?|hour|day|24\s*h(?:ou)?rs?))?""",
    RegexOption.IGNORE_CASE
)

// A stated maximum WITH its qualifier: "Maximum 4g daily", "maximum 60mg/kg daily",
// "max 1g per dose", "not exceeding 4g in 24 hours", "maximum daily dose 4g".
// Groups: 1 qualifier-before (daily/per dose…), 2 value, 3 unit, 4 qualifier-after.
private val MAX_RX = Regex(
    """(?:max(?:imum)?|not\s+exceeding|do\s+not\s+exceed|up\s+to)\s*:?\s*(daily|per\s+day|per\s+dose|single\s+dose)?\s*(?:dose\s*(?:of\s*)?)?[:=]?\s*(\d+(?:\.\d+)?)\s*(milligrams?|micrograms?|nanograms?|grams?|mg|mcg|µg|ug|ng|g|units?|iu)(?![A-Za-z])\s*(?:/\s*kg|per\s+kg)?\s*(daily|per\s+day|/\s*day|in\s+24\s*h(?:ou)?rs?|per\s+24\s*h(?:ou)?rs?|per\s+dose|each\s+dose|/\s*dose)?""",
    RegexOption.IGNORE_CASE
)

private val DIV_RX = Regex("""(\d+)\s+divided\s+doses""", RegexOption.IGNORE_CASE)

private val PRN_RX = Regex(
    """\bPRN\b|when\s+required|as\s+required|if\s+needed|when\s+needed|as\s+needed""",
    RegexOption.IGNORE_CASE
)

/** True when the text states a PRN / when-required regimen. */
internal fun isPrnText(raw: String): Boolean = PRN_RX.containsMatchIn(raw)

private fun normDoseUnit(raw: String): String = when (raw.lowercase(Locale.ROOT)) {
    "milligram", "milligrams", "mg" -> "mg"
    "microgram", "micrograms", "mcg", "µg", "ug" -> "mcg"
    "nanogram", "nanograms", "ng" -> "ng"
    "gram", "grams", "g" -> "g"
    "iu" -> "IU"
    else -> "units"
}

private fun stripNeedsReview(raw: String): Pair<String, Boolean> {
    // Either brace alone counts: a marker wrapping a whole stored line is split across
    // semicolon pieces / prefix-rest pieces upstream, so a piece may carry only "{{" or
    // only "}}". Requiring both would silently drop the needs-review marking (v61 R-D2).
    val dotted = raw.contains("{{") || raw.contains("}}")
    return raw.replace("{{", "").replace("}}", "") to dotted
}

/**
 * Every typed maximum in [clean]. The qualifier decides the type; an unqualified maximum
 * ("20mg/kg maximum 500mg") limits the stated amount itself, so it takes the dose's basis:
 * a per-dose amount gets a per-dose cap, a daily total a per-day cap. [basisPerDay] says
 * which. A "/kg" maximum is per-kg, and per-kg maximums in stored text are daily unless
 * they explicitly say per dose.
 */
internal fun parseDoseCaps(clean: String, basisPerDay: Boolean): List<DoseCap> {
    val out = ArrayList<DoseCap>()
    MAX_RX.findAll(clean).forEach { m ->
        val value = m.groupValues[2].toDoubleOrNull() ?: return@forEach
        if (value <= 0) return@forEach
        val unit = normDoseUnit(m.groupValues[3])
        val perKg = m.value.lowercase(Locale.ROOT).let {
            it.contains("/kg") || it.contains("/ kg") || it.contains("per kg")
        }
        val qualifier = (m.groupValues[1] + " " + m.groupValues[4]).lowercase(Locale.ROOT)
        val saysDay = qualifier.contains("daily") || qualifier.contains("day") || qualifier.contains("24")
        val saysDose = qualifier.contains("dose")
        val kind = when {
            perKg && saysDose && !saysDay -> DoseCapKind.PER_KG_PER_DOSE
            perKg -> DoseCapKind.PER_KG_PER_DAY
            saysDay -> DoseCapKind.PER_DAY
            saysDose -> DoseCapKind.PER_DOSE
            basisPerDay -> DoseCapKind.PER_DAY
            else -> DoseCapKind.PER_DOSE
        }
        val cap = DoseCap(kind, value, unit)
        if (cap !in out) out.add(cap)
    }
    return out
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
    val frequency = parseDoseFrequency(clean)
    val prn = isPrnText(clean)
    // The dose amount is the first amount that is not itself a stated maximum, so a line
    // that is only "Maximum 4g daily" is a cap, never a 4 g dose.
    val maxRanges = MAX_RX.findAll(clean).map { it.range }.toList()
    val m = DOSE_RX.findAll(clean).firstOrNull { cand ->
        maxRanges.none { cand.range.first >= it.first && cand.range.last <= it.last }
    } ?: return StoredDose(
        StoredDoseKind.NOT_PARSED, raw, needsReview = needsReview,
        reason = if (maxRanges.isNotEmpty()) "maximum only; no dose amount" else "no computable amount",
        frequency = frequency,
        caps = parseDoseCaps(clean, basisPerDay = frequency?.dailyTotal == true),
        prn = prn
    )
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
    val basisPerDay = time == "/day" || frequency?.dailyTotal == true
    val caps = parseDoseCaps(clean, basisPerDay)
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
        max = caps.firstOrNull()?.value,
        maxUnit = caps.firstOrNull()?.unit.orEmpty(),
        needsReview = needsReview,
        frequency = frequency,
        caps = caps,
        prn = prn
    )
}

internal fun doseAmountText(value: Double, unit: String): String {
    val scaled = when {
        unit == "mcg" && value >= 1000.0 -> value / 1000.0 to "mg"
        unit == "mg" && value >= 1000.0 -> value / 1000.0 to "g"
        else -> value to unit
    }
    return "${fmtVal(scaled.first)} ${scaled.second}"
}

private fun rangeAmountText(lo: Double?, hi: Double?, unit: String): String? {
    if (lo == null) return null
    return if (hi == null || hi == lo) doseAmountText(lo, unit)
    else "${doseAmountText(lo, unit)} – ${doseAmountText(hi, unit)}"
}

/**
 * Warning shown in development mode when a dose that is not
 * verified_structured (or is marked needs-review) is calculated anyway.
 * The §4 category label itself is unchanged; this warning states plainly
 * that the strict gate is paused, so a calculated number is never mistaken
 * for a verified recommendation.
 */
internal fun developmentModeWarning(dose: StoredDose): String? =
    if (dose.needsReview || !dose.category.canCalculate)
        "Development mode — strict clinical gate paused: this dose is not verified " +
            "(${dose.category.label})" +
            (if (dose.needsReview) " and is marked needs-review in the source" else "") +
            ". The calculation below is shown for development only; check the source " +
            "before prescribing. Review mode refuses this calculation."
    else null

/**
 * Calculates a stored dose.
 *
 * Gate adjustment (2026-12-23, Yamamoto handing Ahmed's instruction):
 * strict refusal is paused during development. In development mode
 * ([reviewMode] false, the build default) every parseable dose calculates
 * as before the gate, with [developmentModeWarning] on any dose that is not
 * verified_structured or is marked needs-review. In review mode
 * ([reviewMode] true, build with -PclinicalReviewMode=true) the strict
 * gate applies exactly as R-D1/R-D2: needs-review never calculates, and
 * only verified_structured calculates; every other category returns the
 * stored text plus its exact §4 label, never a number. Both review-mode
 * checks come first, before kind/weight/BSA handling, so no caller path
 * (weight, estimated weight from age, manual field edit) can bypass them.
 * D1 sidecars, dose_validation, labels and the candidate worklist are
 * unchanged in both modes; no dose is promoted by calculating in
 * development mode.
 *
 * Otherwise, order is the fix: (1) weight, (2) derive the full uncapped
 * schedule from amount + explicit basis + frequency, (3) apply each typed cap to the
 * quantity it limits, re-deriving the rest of the schedule from the capped value.
 * PRN regimens report the daily figure as the maximum possible in 24 h, never as a
 * scheduled total.
 */
internal fun calculateStoredDose(
    dose: StoredDose,
    weightKg: Double?,
    reviewMode: Boolean = BuildConfig.CLINICAL_REVIEW_MODE
): DoseCalc {
    val storedText = doseDisplayText(dose.original)
    val devWarning = if (reviewMode) null else developmentModeWarning(dose)
    // Review mode, R-D2 first: needs-review refuses regardless of category,
    // before any weight / estimated-weight handling.
    if (reviewMode && dose.needsReview) {
        val label = DoseValidationCategory.UNVERIFIED.label
        return DoseCalc(
            headline = "Stored text only — needs review",
            detail = "$label\nStored: $storedText",
            formula = "No calculation was performed: this dose line is marked needs-review in the source.",
            needsReview = true,
            rows = listOf("Status" to label, "Stored" to storedText),
            warnings = listOf(label),
            prn = dose.prn,
            category = DoseValidationCategory.UNVERIFIED
        )
    }
    // Review mode, R-D1: only verified_structured calculates. Every other
    // category returns the stored text plus its exact §4 label, never a
    // number. Parser classification (PARSED/RANGE), a stated cap and source
    // tags do not promote a dose.
    if (reviewMode && !dose.category.canCalculate) {
        val label = dose.category.label
        return DoseCalc(
            headline = "Stored text only — not verified for calculation",
            detail = "$label\nStored: $storedText",
            formula = "No calculation was performed: only a verified structured dose " +
                "(human-reviewed against a named guideline) may be calculated.",
            needsReview = dose.category == DoseValidationCategory.UNVERIFIED,
            rows = listOf("Status" to label, "Stored" to storedText),
            warnings = listOf(label),
            prn = dose.prn,
            category = dose.category
        )
    }
    if (dose.kind == StoredDoseKind.NOT_PARSED || dose.low == null) {
        return DoseCalc(
            headline = "Stored text only",
            detail = "${dose.category.label}\nThis line is not safely computable by the parser: $storedText.",
            formula = "No calculation was performed because the stored text was classified as ${dose.reason}.",
            needsReview = dose.needsReview,
            rows = listOf("Status" to dose.category.label, "Stored" to storedText),
            warnings = listOfNotNull(devWarning, dose.category.label),
            prn = dose.prn,
            category = dose.category
        )
    }
    if (dose.perKg && (weightKg == null || weightKg <= 0.0)) {
        return DoseCalc(
            headline = "Enter weight or age",
            detail = "A per-kg dose needs the patient's weight (preferred), or an age for a stored age band / estimated weight range.",
            formula = "Dose = amount per kg × weight.",
            needsReview = dose.needsReview,
            rows = listOf("Status" to dose.category.label, "Stored" to storedText),
            warnings = listOfNotNull(devWarning, dose.category.label),
            prn = dose.prn,
            category = dose.category
        )
    }
    if (dose.perM2) {
        return DoseCalc(
            headline = "Stored text only",
            detail = "${dose.category.label}\nBSA-based dosing is shown verbatim; no BSA calculation is performed here.",
            formula = "No calculation was performed.",
            needsReview = dose.needsReview,
            rows = listOf("Status" to dose.category.label, "Stored" to storedText),
            warnings = listOfNotNull(devWarning, dose.category.label),
            prn = dose.prn,
            category = dose.category
        )
    }
    fun calc(x: Double): Double = if (dose.perKg) x * weightKg!! else x
    val low = calc(dose.low)
    val high = dose.high?.let { calc(it) }
    val basis = dose.basis
    val freq = dose.frequency
    val fLo = freq?.dosesPerDayLow
    val fHi = freq?.dosesPerDayHigh

    // (2) Uncapped schedule first.
    val uncapped = recalculateDose(low, high, basis, freq)
    var perDoseLo = uncapped.perDoseLow
    var perDoseHi = uncapped.perDoseHigh
    var perDayLo = uncapped.perDayLow
    var perDayHi = uncapped.perDayHigh

    // (3) Typed caps, each applied to what it limits, then the schedule re-derived.
    val capsApplied = ArrayList<String>()
    val capNotes = ArrayList<String>()
    dose.effectiveCaps.forEach { cap ->
        // Cap value in the dose unit; per-kg caps also need the weight.
        val inDoseUnit = convertAmountUnit(cap.value, cap.unit, dose.unit)
        if (inDoseUnit == null) {
            capNotes.add(
                "Stated maximum ${fmtVal(cap.value)} ${cap.unit} ${cap.kind.label} could not be converted to ${dose.unit}, so it was NOT applied — check it manually."
            )
            return@forEach
        }
        val perDoseCap: Double? = when (cap.kind) {
            DoseCapKind.PER_DOSE -> inDoseUnit
            DoseCapKind.PER_KG_PER_DOSE -> weightKg?.let { inDoseUnit * it }
            else -> null
        }
        val perDayCap: Double? = when (cap.kind) {
            DoseCapKind.PER_DAY -> inDoseUnit
            DoseCapKind.PER_KG_PER_DAY -> weightKg?.let { inDoseUnit * it }
            else -> null
        }
        if (perDoseCap == null && perDayCap == null) {
            capNotes.add(
                "Stated maximum ${doseAmountText(cap.value, cap.unit)} ${cap.kind.label} needs the patient's weight to apply, so it was NOT applied — enter weight and check it."
            )
            return@forEach
        }
        if (perDoseCap != null && perDoseHi != null && perDoseHi > perDoseCap) {
            capsApplied.add("maximum ${doseAmountText(cap.value, cap.unit)} ${cap.kind.label}")
            perDoseLo = minOf(perDoseLo ?: perDoseCap, perDoseCap)
            perDoseHi = perDoseCap
            if (fLo != null && fHi != null) {
                perDayLo = perDoseLo * fLo
                perDayHi = perDoseHi * fHi
            }
        }
        if (perDayCap != null && perDayHi != null && perDayHi > perDayCap) {
            capsApplied.add("maximum ${doseAmountText(cap.value, cap.unit)} ${cap.kind.label}")
            perDayLo = minOf(perDayLo ?: perDayCap, perDayCap)
            perDayHi = perDayCap
            when {
                // One stated frequency: holding that frequency, the per-dose amount must fall.
                fLo != null && fHi != null && fLo == fHi && perDoseHi != null -> {
                    val ceiling = perDayCap / fHi
                    if (perDoseHi > ceiling) {
                        perDoseHi = ceiling
                        perDoseLo = minOf(perDoseLo ?: ceiling, ceiling)
                    }
                }
                // Frequency range: the upper per-dose amount stays available at the lower
                // frequency, so state the dose-count ceiling instead of shrinking the dose.
                fLo != null && fHi != null && perDoseHi != null && perDoseHi > 0 -> {
                    val maxDoses = floor(perDayCap / perDoseHi)
                    capNotes.add(
                        "At ${doseAmountText(perDoseHi, dose.unit)} per dose the ${doseAmountText(perDayCap, dose.unit)}/day maximum allows at most ${fmtVal(maxDoses)} dose(s) in 24 hours — the shortest stated interval would exceed it."
                    )
                }
            }
        }
    }
    val capped = capsApplied.isNotEmpty()
    val perHourLo = perDayLo?.div(24.0)
    val perHourHi = perDayHi?.div(24.0)

    val perDoseText = rangeAmountText(perDoseLo, perDoseHi, dose.unit)
    val perDayText = rangeAmountText(perDayLo, perDayHi, dose.unit)
    val perHourText = rangeAmountText(perHourLo, perHourHi, dose.unit)
    val uncappedPerDoseText = rangeAmountText(uncapped.perDoseLow, uncapped.perDoseHigh, dose.unit)
    val uncappedPerDayText = rangeAmountText(uncapped.perDayLow, uncapped.perDayHigh, dose.unit)
    val lessThanDaily = fHi?.let { it < 1.0 } == true

    val rows = ArrayList<Pair<String, String>>()
    rows.add(
        "Basis" to when (basis) {
            DoseBasis.PER_DOSE -> "stored amount is per dose; daily total is derived from the frequency"
            DoseBasis.PER_DAY -> "stored amount is the per-day total; per-dose amount is derived by dividing"
            DoseBasis.PER_HOUR -> "stored amount is per hour"
            DoseBasis.PER_MIN -> "stored amount is per minute"
        }
    )
    if (perDoseText != null) rows.add("Per dose" to perDoseText + if (dose.prn) " PRN (when required)" else "")
    if (freq != null) rows.add("Frequency" to freq.label + if (dose.prn) " · PRN" else "")
    if (perDayText != null) {
        rows.add(
            when {
                dose.prn -> "Max possible in 24 h (PRN)"
                lessThanDaily -> "Average per day"
                else -> "Daily total"
            } to "$perDayText/day" + if (capped) " (capped)" else ""
        )
    }
    if (perHourText != null && basis != DoseBasis.PER_DOSE) rows.add("Per hour" to "$perHourText/hour")
    if (capped) {
        if (uncappedPerDoseText != null && uncappedPerDoseText != perDoseText) {
            rows.add("Uncapped per dose" to uncappedPerDoseText)
        }
        if (uncappedPerDayText != null && uncappedPerDayText != perDayText) {
            rows.add("Uncapped daily" to "$uncappedPerDayText/day")
        }
    }
    dose.effectiveCaps.forEach { cap ->
        val applied = capsApplied.any { it.contains(cap.kind.label) }
        rows.add(
            "Maximum ${cap.kind.label}" to
                "${doseAmountText(cap.value, cap.unit)} ${cap.kind.label}" + if (applied) " — cap applied" else ""
        )
    }
    rows.add("Status" to dose.category.label)
    rows.add("Stored" to storedText)

    val warnings = ArrayList<String>()
    devWarning?.let { warnings.add(it) }
    if (capped) {
        warnings.add(
            "Cap applied (${capsApplied.distinct().joinToString(", ")}): uncapped" +
                (uncappedPerDayText?.let { " daily total was $it/day" }
                    ?: uncappedPerDoseText?.let { " amount was $it per dose" } ?: "") +
                "; the capped figures above are the ones within the stated maximum."
        )
    }
    warnings.addAll(capNotes)
    if (dose.prn) {
        warnings.add(
            "PRN (when required): this is not a scheduled regimen. The 24-hour figure is the maximum possible if every PRN dose is given at the shortest interval — give only when required and do not exceed the stated maximum."
        )
    }
    if (freq == null && basis == DoseBasis.PER_DOSE) warnings.add("Frequency is not stated in the stored text, so no daily total is calculated. Check the drug page for how often this dose is given.")
    if (freq != null && !freq.known && freq.dailyTotal) warnings.add("The stored amount is a daily total; how it is split into doses is not stated, so no per-dose amount is calculated.")

    val headline = when {
        perDoseText != null -> "$perDoseText per dose" + if (dose.prn) " PRN" else ""
        perDayText != null -> "$perDayText/day"
        else -> "${rangeAmountText(low, high, dose.unit)} ${basis.label}"
    } + if (capped) " (capped)" else ""

    val detail = buildString {
        rows.forEach { (label, value) -> append(label).append(": ").append(value).append("\n") }
        if (capped && uncappedPerDayText != null) append("Uncapped calculation: ").append(uncappedPerDayText).append("/day.\n")
        else if (capped && uncappedPerDoseText != null) append("Uncapped calculation: ").append(uncappedPerDoseText).append(" per dose.\n")
    }.trim()

    val formula = buildString {
        if (dose.perKg) append("Amount = stored ${dose.low}${if (dose.high != null) "–${dose.high}" else ""} ${dose.unit}/kg × weight kg. ")
        else append("Amount = stored amount. ")
        append("Basis: ${basis.label} (explicit). ")
        if (freq?.known == true) {
            append("Frequency ${freq.label}: daily total = per-dose × doses/day; per-dose = daily total ÷ doses/day; per hour = daily total ÷ 24. ")
        } else {
            append("No usable frequency stated, so only amounts on the stored basis (and per-hour from a daily/hourly amount) are derived. ")
        }
        if (dose.effectiveCaps.isNotEmpty()) {
            append("Typed maximums are applied after the schedule is derived, each to the quantity it limits (per dose / per day / per kg per day).")
        }
        if (dose.prn) append(" PRN: the daily figure is a ceiling, not a scheduled total.")
    }

    fun amountRange(lo: Double?, hi: Double?): AmountRange? =
        lo?.let { AmountRange(it, hi?.takeIf { h -> h != it }) }

    return DoseCalc(
        headline = headline,
        detail = detail,
        formula = formula,
        needsReview = dose.needsReview || !dose.category.canCalculate,
        rows = rows,
        warnings = warnings,
        perDose = amountRange(perDoseLo, perDoseHi),
        perDay = amountRange(perDayLo, perDayHi),
        unit = dose.unit,
        uncappedPerDose = amountRange(uncapped.perDoseLow, uncapped.perDoseHigh),
        uncappedPerDay = amountRange(uncapped.perDayLow, uncapped.perDayHigh),
        capped = capped,
        capsApplied = capsApplied.distinct(),
        prn = dose.prn,
        category = dose.category
    )
}
