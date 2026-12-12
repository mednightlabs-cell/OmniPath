package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalDosingLogicTest {

    @Test
    fun oneLitreOverEightHoursOnATwentyDropSet() {
        val (result, error) = dripRate(1000.0, 480.0, 20)
        assertNull(error)
        assertNotNull(result)
        assertEquals(125.0, result!!.mlPerHour, 0.001)
        assertEquals(41.667, result.dropsPerMinute, 0.001)
    }

    @Test
    fun fiftyMillilitresOverThirtyMinutesOnAMicrodripSet() {
        val (result, error) = dripRate(50.0, 30.0, 60)
        assertNull(error)
        assertEquals(100.0, result!!.mlPerHour, 0.001)
        assertEquals(100.0, result.dropsPerMinute, 0.001)
    }

    @Test
    fun microdripDropsPerMinuteEqualsMlPerHour() {
        assertEquals(75.0, mlPerHourToDropsPerMinute(75.0, 60), 0.001)
    }

    @Test
    fun reverseConversionReturnsTheOriginalRate() {
        val forward = mlPerHourToDropsPerMinute(125.0, 15)
        assertEquals(125.0, dropsPerMinuteToMlPerHour(forward, 15), 0.001)
    }

    @Test
    fun missingVolumeIsNamed() {
        val (result, error) = dripRate(null, 60.0, 20)
        assertNull(result)
        assertEquals(DripError.NO_VOLUME, error)
    }

    @Test
    fun zeroVolumeIsNamed() {
        assertEquals(DripError.NO_VOLUME, dripRate(0.0, 60.0, 20).second)
    }

    @Test
    fun zeroTimeIsNamedRatherThanInfinite() {
        val (result, error) = dripRate(500.0, 0.0, 20)
        assertNull(result)
        assertEquals(DripError.NO_TIME, error)
    }

    @Test
    fun negativeTimeIsRefused() {
        assertEquals(DripError.NO_TIME, dripRate(500.0, -30.0, 20).second)
    }

    @Test
    fun invalidDropFactorIsNamed() {
        assertEquals(DripError.NO_DROP_FACTOR, dripRate(500.0, 60.0, 0).second)
    }

    @Test
    fun everyErrorHasPlainText() {
        DripError.values().forEach { e ->
            val text = dripErrorText(e)
            assertEquals(true, text.isNotBlank())
        }
    }

    @Test
    fun dropFactorsAreTheStandardSets() {
        assertEquals(listOf(15, 20, 60), DROP_FACTORS)
    }

    @Test
    fun recalculatePerHourToDailyAndPerDose() {
        val s = recalculateDose(2.0, null, DoseBasis.PER_HOUR, DoseFrequency(4.0, 4.0, false, "4 doses/day"))
        assertEquals(48.0, s.perDayLow!!, 0.001)
        assertEquals(12.0, s.perDoseLow!!, 0.001)
        assertEquals(2.0, s.perHourLow!!, 0.001)
    }

    @Test
    fun recalculateDailyTotalDivided() {
        val s = recalculateDose(60.0, null, DoseBasis.PER_DAY, DoseFrequency(3.0, 3.0, true, "in 3 divided doses"))
        assertEquals(20.0, s.perDoseLow!!, 0.001)
        assertEquals(2.5, s.perHourLow!!, 0.001)
    }

    @Test
    fun concentrationUnitsConvertMgMcgOnly() {
        assertEquals(1000.0, convertAmountUnit(1.0, "mg", "mcg")!!, 0.001)
        assertEquals(0.5, convertAmountUnit(500.0, "mcg", "mg")!!, 0.001)
        assertEquals(50.0, convertAmountUnit(50.0, "units", "units")!!, 0.001)
        assertNull(convertAmountUnit(50.0, "units", "mg"))
        assertNull(convertAmountUnit(50.0, "IU", "mcg"))
    }

    @Test
    fun doseUnitsRestrictedToDrugData() {
        assertEquals(listOf("mg", "mcg/kg"), doseUnitsPresent(listOf("mcg/kg", "mg", "mg")))
        assertTrue(doseUnitsPresent(emptyList()).isEmpty())
    }

    @Test
    fun renalLinesComeFromStoredSectionsNotIndications() {
        val sections = listOf(
            "Dosing (reference)" to "• Adult: 0.5-2 micrograms daily (renal osteodystrophy)\n• Adult: reduce dose in renal impairment",
            "Contraindications" to "• Avoid in severe renal impairment",
            "Monitoring" to "• Monitor renal function and electrolytes",
            "Indications" to "• Treatment of renal cell carcinoma"
        )
        val lines = renalCautionLines(sections).map { it.second }
        assertTrue(lines.any { it.contains("Avoid in severe renal impairment") })
        assertTrue(lines.any { it.contains("Monitor renal function") })
        assertTrue(lines.any { it.contains("reduce dose in renal impairment") })
        assertTrue(lines.none { it.contains("osteodystrophy") })
        assertTrue(lines.none { it.contains("carcinoma") })
    }

    @Test
    fun renalExplainerSaysNotAdjusted() {
        assertTrue(populationExplainer("Renal impairment").contains("NOT renal-adjusted"))
        assertTrue(populationExplainer("Child").contains("per-kg"))
    }
}
