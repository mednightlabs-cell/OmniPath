package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
        assertEquals(listOf(10, 15, 20, 60), DROP_FACTORS)
    }
}
