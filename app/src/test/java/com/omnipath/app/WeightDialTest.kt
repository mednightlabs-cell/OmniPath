package com.omnipath.app

import com.omnipath.app.clinical_tools.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeightDialTest {

    @Test
    fun everyDecimalStepIsReachableNotJustHalf() {
        val dial = WeightDialController()
        var now = 0L
        val seen = mutableListOf<String>()
        repeat(10) {
            now += WEIGHT_DIAL_STEP_INTERVAL_MS
            seen += weightDialText(dial.onRotation(WEIGHT_DIAL_DEGREES_PER_STEP, now))
        }
        assertEquals(
            listOf("0.1", "0.2", "0.3", "0.4", "0.5", "0.6", "0.7", "0.8", "0.9", "1.0"),
            seen
        )
    }

    @Test
    fun partialTurnsAccumulateIntoOneStep() {
        val dial = WeightDialController()
        assertEquals(0, dial.onRotation(5f, 0L))
        assertEquals(0, dial.onRotation(5f, 10L))
        assertEquals(1, dial.onRotation(5f, 20L))
        assertEquals("0.1", weightDialText(dial.tenths))
    }

    @Test
    fun fastSpinReleasesOneStepPerIntervalSteadily() {
        val dial = WeightDialController()
        // One violent flick: a full turn delivered at once.
        assertEquals(1, dial.onRotation(360f, 0L))
        // No second step inside the controlled interval, however much waits.
        assertEquals(1, dial.poll(WEIGHT_DIAL_STEP_INTERVAL_MS - 1))
        // Then exactly one step per interval: steady, never a burst.
        var expected = 1
        var now = 0L
        repeat(9) {
            now += WEIGHT_DIAL_STEP_INTERVAL_MS
            expected += 1
            assertEquals(expected, dial.poll(now))
        }
        // The waiting rotation was capped, so the drain ends instead of
        // running on: 1 immediate + 9 drained = the pending cap of 10 steps.
        assertFalse(dial.hasPendingStep)
        assertEquals(10, dial.poll(now + WEIGHT_DIAL_STEP_INTERVAL_MS))
    }

    @Test
    fun repeatedFastEventsCannotOutrunTheRate() {
        val dial = WeightDialController()
        var now = 0L
        repeat(50) {
            dial.onRotation(WEIGHT_DIAL_DEGREES_PER_STEP, now)
            now += 5L
        }
        // 250 ms of frantic turning releases at most ceil(250/60) steps.
        assertTrue("tenths=${dial.tenths}", dial.tenths <= 5)
    }

    @Test
    fun zeroRestsInsteadOfShaking() {
        val dial = WeightDialController()
        var now = 0L
        repeat(20) {
            now += WEIGHT_DIAL_STEP_INTERVAL_MS
            assertEquals(0, dial.onRotation(-WEIGHT_DIAL_DEGREES_PER_STEP, now))
        }
        assertEquals("0.0", weightDialText(dial.tenths))
        assertFalse(dial.hasPendingStep)
        // And the first step up from rest is a clean single 0.1.
        now += WEIGHT_DIAL_STEP_INTERVAL_MS
        assertEquals(1, dial.onRotation(WEIGHT_DIAL_DEGREES_PER_STEP, now))
    }

    @Test
    fun turningDownStepsThroughDecimals() {
        val dial = WeightDialController(initialTenths = 12)
        var now = 0L
        val seen = mutableListOf<String>()
        repeat(3) {
            now += WEIGHT_DIAL_STEP_INTERVAL_MS
            seen += weightDialText(dial.onRotation(-WEIGHT_DIAL_DEGREES_PER_STEP, now))
        }
        assertEquals(listOf("1.1", "1.0", "0.9"), seen)
    }

    @Test
    fun typedWeightSyncsToNearestTenth() {
        assertEquals(123, weightDialTenthsFromKg(12.3))
        assertEquals(1, weightDialTenthsFromKg(0.14))
        assertEquals(0, weightDialTenthsFromKg(null))
        assertEquals(0, weightDialTenthsFromKg(-2.0))
        assertEquals(WEIGHT_DIAL_MAX_TENTHS, weightDialTenthsFromKg(999.0))
    }

    @Test
    fun typedGramsSeedTheDial() {
        // 3500 g is 3.5 kg on the dial, so the first step moves from there
        // instead of overwriting the typed weight with 0.1.
        assertEquals(35, weightDialTenthsFromGrams(3500.0))
        assertEquals(1, weightDialTenthsFromGrams(140.0))
        assertEquals(0, weightDialTenthsFromGrams(null))
        assertEquals(0, weightDialTenthsFromGrams(-500.0))
        assertEquals(WEIGHT_DIAL_MAX_TENTHS, weightDialTenthsFromGrams(999000.0))

        val up = WeightDialController(weightDialTenthsFromGrams(3500.0))
        assertEquals(
            36,
            up.onRotation(WEIGHT_DIAL_DEGREES_PER_STEP, WEIGHT_DIAL_STEP_INTERVAL_MS)
        )
        val down = WeightDialController(weightDialTenthsFromGrams(3500.0))
        assertEquals(
            34,
            down.onRotation(-WEIGHT_DIAL_DEGREES_PER_STEP, WEIGHT_DIAL_STEP_INTERVAL_MS)
        )
    }

    @Test
    fun dialForcedKgIsNotReconvertedByUnitListener() {
        // The dial forced g -> kg with its own value already in the field:
        // no conversion, or 3.6 kg would be treated as 3.6 g.
        assertEquals(null, convertedWeightOnUnitChange(3.6, "g", "kg", dialForcedKg = true))
        // A manual switch still re-expresses the typed number.
        assertEquals(3.5, convertedWeightOnUnitChange(3500.0, "g", "kg", dialForcedKg = false))
        assertEquals(3500.0, convertedWeightOnUnitChange(3.5, "kg", "g", dialForcedKg = false))
        assertEquals(null, convertedWeightOnUnitChange(null, "g", "kg", dialForcedKg = false))
    }

    @Test
    fun syncingSameTenthDropsPendingDrain() {
        val dial = WeightDialController(initialTenths = 35)
        // One step releases to 3.6, another whole step is still waiting.
        assertEquals(36, dial.onRotation(2 * WEIGHT_DIAL_DEGREES_PER_STEP, 0L))
        assertTrue(dial.hasPendingStep)
        // Typing the same 3.6 syncs the dial and must drop the waiting
        // step, not let the drain overwrite the typed value afterwards.
        dial.setTenths(36)
        assertFalse(dial.hasPendingStep)
        assertEquals(36, dial.poll(10_000L))
    }

    @Test
    fun standardNumberText() {
        assertEquals("0.0", weightDialText(0))
        assertEquals("0.9", weightDialText(9))
        assertEquals("12.3", weightDialText(123))
        assertEquals("300.0", weightDialText(WEIGHT_DIAL_MAX_TENTHS))
    }
}
