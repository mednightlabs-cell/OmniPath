package com.pathogenguide.app

import org.junit.Assert.assertEquals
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
        assertEquals("20 mg – 50 mg", c.headline.substringBefore(" /"))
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
}
