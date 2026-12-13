package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalDoseParserTest {

    @Test fun parsesSimpleDose() {
        val p = parseStoredDoseLine("250-500mg · every 6 hours")
        assertEquals(StoredDoseKind.RANGE, p.kind)
        assertEquals(250.0, p.low!!, 0.001)
        assertEquals(500.0, p.high!!, 0.001)
        assertEquals("mg", p.unit)
    }

    @Test fun parsesPerKgRange() {
        val p = parseStoredDoseLine("1-2.5mg/kg daily · In 1-2 divided doses")
        assertEquals(StoredDoseKind.RANGE, p.kind)
        assertTrue(p.perKg)
        val c = calculateStoredDose(p, 20.0)
        // Daily total 20-50 mg split into 1-2 doses: per-dose range widens to 10-50 mg.
        assertEquals("10 mg – 50 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "20 mg – 50 mg/day" })
    }

    @Test fun appliesMaximumCapAsAnswer() {
        val p = parseStoredDoseLine("20mg/kg maximum 500mg")
        val c = calculateStoredDose(p, 40.0)
        assertTrue(c.headline.contains("500 mg"))
        assertTrue(c.headline.contains("capped"))
        assertTrue(c.detail.contains("Uncapped calculation: 800 mg"))
    }

    @Test fun dottedDoseInheritsNeedsReview() {
        val p = parseStoredDoseLine("{{12.5mg/kg every 6 hours}}")
        assertTrue(p.needsReview)
        val c = calculateStoredDose(p, 10.0)
        assertTrue(c.needsReview)
        assertTrue(c.detail.contains("inherits"))
    }

    @Test fun bsaDoseIsNotParsedWithoutBsaInput() {
        val p = parseStoredDoseLine("375mg/m² · Weekly for 4-8 doses")
        assertEquals(StoredDoseKind.NOT_PARSED, p.kind)
        assertEquals("body-surface-area dose; no BSA input in this tool", p.reason)
    }

    @Test fun proseDoseIsShownVerbatimOnly() {
        val p = parseStoredDoseLine("(consult haematologist)")
        assertEquals(StoredDoseKind.NOT_PARSED, p.kind)
        val c = calculateStoredDose(p, 70.0)
        assertEquals("Stored text only", c.headline)
        assertTrue(c.detail.contains("consult haematologist"))
    }

    @Test fun realDataCorpusClassifiesKnownShapes() {
        val corpus = mapOf(
            "375mg/m² · Weekly for 4-8 doses" to StoredDoseKind.NOT_PARSED,
            "100mg · every 12 hours for first dose then 100mg daily" to StoredDoseKind.PARSED,
            "1-2.5mg/kg daily · In 1-2 divided doses" to StoredDoseKind.RANGE,
            "1-3mg/kg daily" to StoredDoseKind.RANGE,
            "10-15mg/m² · Once weekly" to StoredDoseKind.NOT_PARSED,
            "(consult haematologist)" to StoredDoseKind.NOT_PARSED,
            "250-500mg · every 6 hours" to StoredDoseKind.RANGE,
            "Over 16 years: as adult dose" to StoredDoseKind.NOT_PARSED
        )
        corpus.forEach { (text, kind) -> assertEquals(text, kind, parseStoredDoseLine(text).kind) }
    }

    @Test fun frequencyRecalculatesDailyTotal() {
        val p = parseStoredDoseLine("250-500mg · every 6 hours")
        assertEquals(4.0, p.frequency!!.dosesPerDayLow!!, 0.001)
        val c = calculateStoredDose(p, null)
        assertEquals("250 mg – 500 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "1 g – 2 g/day" })
        assertTrue(c.rows.any { it.first == "Frequency" && it.second.contains("4 doses/day") })
    }

    @Test fun onceDailyIsPerDoseNotUnspecifiedTotal() {
        val c = calculateStoredDose(parseStoredDoseLine("10mg once daily"), null)
        assertEquals("10 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "10 mg/day" })
    }

    @Test fun bareDailyTotalHasNoInventedPerDose() {
        val c = calculateStoredDose(parseStoredDoseLine("30mg/kg daily"), 10.0)
        assertEquals("300 mg/day", c.headline)
        assertTrue(c.rows.none { it.first == "Per dose" })
        assertTrue(c.warnings.any { it.contains("daily total") })
    }

    @Test fun intervalRangeGivesFrequencyRange() {
        val f = parseDoseFrequency("250 micrograms 6-8 hourly")!!
        assertEquals(3.0, f.dosesPerDayLow!!, 0.001)
        assertEquals(4.0, f.dosesPerDayHigh!!, 0.001)
    }

    @Test fun wordFrequencyAndAbbreviations() {
        assertEquals(3.0, parseDoseFrequency("267mg three times daily")!!.dosesPerDayLow!!, 0.001)
        assertEquals(2.0, parseDoseFrequency("500mg BD")!!.dosesPerDayLow!!, 0.001)
        assertNull(parseDoseFrequency("500mg bd"))
        assertEquals(0.5, parseDoseFrequency("10mg once daily on alternate days")!!.dosesPerDayLow!!, 0.001)
    }

    @Test fun maximumInGramsCapsMilligramDose() {
        val c = calculateStoredDose(parseStoredDoseLine("20mg/kg maximum 1g"), 80.0)
        assertTrue(c.headline.contains("1 g"))
        assertTrue(c.headline.contains("capped"))
    }

    @Test fun missingFrequencyWarnsInsteadOfInventingDailyTotal() {
        val c = calculateStoredDose(parseStoredDoseLine("250mg"), null)
        assertEquals("250 mg per dose", c.headline)
        assertTrue(c.rows.none { it.first == "Daily total" })
        assertTrue(c.warnings.any { it.contains("Frequency is not stated") })
    }

    @Test fun rangePerKgCalculatesLowerAndUpperFromWeight() {
        val p = parseStoredDoseLine("10-15mg/kg every 6 hours")
        val c = calculateStoredDose(p, 20.0)
        // Both ends calculated from weight: 200–300 mg per dose, 800–1,200 mg/day.
        assertEquals("200 mg – 300 mg per dose", c.headline)
        assertEquals(200.0, c.perDose!!.low, 0.001)
        assertEquals(300.0, c.perDose!!.high!!, 0.001)
        assertEquals(800.0, c.perDay!!.low, 0.001)
        assertEquals(1200.0, c.perDay!!.high!!, 0.001)
        assertEquals("mg", c.unit)
    }

    @Test fun perKgWithoutWeightIsNotEchoedAsDose() {
        val c = calculateStoredDose(parseStoredDoseLine("15mg/kg every 6 hours"), null)
        assertEquals("Enter weight", c.headline)
        assertNull(c.perDose)
    }

    @Test fun changedFrequencyRecalculatesDailyTotal() {
        val stored = parseStoredDoseLine("250mg every 6 hours")
        assertTrue(calculateStoredDose(stored, null).rows.any { it.second == "1 g/day" })
        val twiceDaily = stored.copy(frequency = DoseFrequency(2.0, 2.0, false, "twice daily (2 doses/day)"))
        val c = calculateStoredDose(twiceDaily, null)
        assertEquals("250 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "500 mg/day" })
    }

    @Test fun syrupFinalMlFromCalculatedDose() {
        // 15 mg/kg for a 20 kg child = 300 mg; at 50 mg/mL that is 6 mL per dose.
        val c = calculateStoredDose(parseStoredDoseLine("15mg/kg every 6 hours"), 20.0)
        val volume = volumeMlForDose(c.perDose!!, c.unit, 50.0, "mg")!!
        assertEquals(6.0, volume.low, 0.001)
    }
}
