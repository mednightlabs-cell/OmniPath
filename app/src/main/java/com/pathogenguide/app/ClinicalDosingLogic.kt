package com.pathogenguide.app

// Pure infusion arithmetic for the Dosing tab (v43). No Android types: unit-testable on the JVM.
// Nothing here recommends a rate; it converts between a volume, a time and a drop factor.

/** Standard giving-set drop factors, in drops per mL. */
internal val DROP_FACTORS = listOf(10, 15, 20, 60)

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
