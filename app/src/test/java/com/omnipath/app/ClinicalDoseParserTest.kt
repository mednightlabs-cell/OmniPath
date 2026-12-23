package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalDoseParserTest {

    // v61 R-D1 + gate adjustment 2026-12-23: arithmetic assertions construct
    // a verified_structured dose explicitly (as named human review would
    // record it). Strict refusal applies in review mode only; development
    // mode (build default) calculates with a warning — both modes are
    // tested below. Assertions themselves are unchanged, not weakened.
    private fun verified(dose: StoredDose): StoredDose =
        dose.copy(category = DoseValidationCategory.VERIFIED_STRUCTURED)

    private fun verifiedDose(text: String): StoredDose = verified(parseStoredDoseLine(text))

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
        val c = calculateStoredDose(verified(p), 20.0)
        // Daily total 20-50 mg split into 1-2 doses: per-dose range widens to 10-50 mg.
        assertEquals("10 mg – 50 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "20 mg – 50 mg/day" })
    }

    @Test fun appliesMaximumCapAsAnswer() {
        val p = parseStoredDoseLine("20mg/kg maximum 500mg")
        val c = calculateStoredDose(verified(p), 40.0)
        assertTrue(c.headline.contains("500 mg"))
        assertTrue(c.headline.contains("capped"))
        assertTrue(c.detail.contains("Uncapped calculation: 800 mg"))
    }

    @Test fun dottedDoseInheritsNeedsReview() {
        val p = parseStoredDoseLine("{{12.5mg/kg every 6 hours}}")
        assertTrue(p.needsReview)
        val c = calculateStoredDose(p, 10.0)
        assertTrue(c.needsReview)
        assertTrue(c.detail.contains("needs clinical review"))
    }

    // Review mode (R-D2): needs-review text refuses calculation, whatever the inputs.
    @Test fun needsReviewDoseRefusesCalculationInReviewMode() {
        val p = parseStoredDoseLine("{{12.5mg/kg every 6 hours}}")
        listOf(10.0, null).forEach { weight ->
            val c = calculateStoredDose(p, weight, reviewMode = true)
            assertEquals("Stored text only — needs review", c.headline)
            assertTrue(c.needsReview)
            assertNull(c.perDose)
            assertNull(c.perDay)
            assertNull(c.uncappedPerDose)
            assertNull(c.uncappedPerDay)
            assertEquals("", c.unit)
            assertTrue(c.rows.any { it.first == "Stored" && it.second == "12.5mg/kg every 6 hours" })
            assertTrue(c.rows.any { it.second == "Unverified — needs clinical review." })
            assertTrue(c.warnings.any { it == "Unverified — needs clinical review." })
            // No calculated amount (12.5 mg/kg x 10 kg = 125 mg) anywhere in the result.
            assertTrue(!c.headline.contains("125"))
            assertTrue(c.rows.none { it.second.contains("125") })
        }
    }

    @Test fun needsReviewFlatDoseWithCapRefusesCalculationInReviewMode() {
        val c = calculateStoredDose(
            parseStoredDoseLine("{{500-1000mg every 4-6 hours when required · Maximum 4g daily}}"), null,
            reviewMode = true
        )
        assertTrue(c.needsReview)
        assertNull(c.perDose)
        assertNull(c.perDay)
        assertTrue(!c.capped)
        assertTrue(c.capsApplied.isEmpty())
    }

    @Test fun unbalancedMarkerFragmentStillNeedsReview() {
        // A marker split across pieces leaves one brace in a piece; it must not be dropped.
        assertTrue(parseStoredDoseLine("{{15mg/kg every 6 hours").needsReview)
        assertTrue(parseStoredDoseLine("15mg/kg every 6 hours}}").needsReview)
        val c = calculateStoredDose(parseStoredDoseLine("{{15mg/kg every 6 hours"), 20.0, reviewMode = true)
        assertNull(c.perDose)
    }

    @Test fun unmarkedUnverifiedDoseRefusesInReviewModeVerifiedCalculates() {
        // No {{ }} marker is not verification: default category is unverified.
        val refused = calculateStoredDose(parseStoredDoseLine("12.5mg/kg every 6 hours"), 10.0, reviewMode = true)
        assertNull(refused.perDose)
        assertNull(refused.perDay)
        assertEquals(DoseValidationCategory.UNVERIFIED, refused.category)
        assertTrue(refused.rows.any { it.second == "Unverified — needs clinical review." })
        val c = calculateStoredDose(verifiedDose("12.5mg/kg every 6 hours"), 10.0)
        assertEquals("125 mg per dose", c.headline)
        assertEquals(125.0, c.perDose!!.low, 0.001)
        assertTrue(!c.needsReview)
        assertTrue(c.rows.any { it.first == "Status" && it.second == "Verified structured dose." })
    }

    @Test fun bsaDoseIsNotParsedWithoutBsaInput() {
        val p = parseStoredDoseLine("375mg/m² · Weekly for 4-8 doses")
        assertEquals(StoredDoseKind.NOT_PARSED, p.kind)
        assertEquals("body-surface-area dose; no BSA input in this tool", p.reason)
    }

    @Test fun proseDoseIsShownVerbatimOnly() {
        val p = parseStoredDoseLine("(consult haematologist)")
        assertEquals(StoredDoseKind.NOT_PARSED, p.kind)
        val c = calculateStoredDose(p, 70.0, reviewMode = true)
        // Review mode, unverified (default): stored text + label, never a number.
        assertEquals("Stored text only — not verified for calculation", c.headline)
        assertTrue(c.detail.contains("consult haematologist"))
        assertTrue(c.rows.any { it.second == "Unverified — needs clinical review." })
        assertNull(c.perDose)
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
        val c = calculateStoredDose(verified(p), null)
        assertEquals("250 mg – 500 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "1 g – 2 g/day" })
        assertTrue(c.rows.any { it.first == "Frequency" && it.second.contains("4 doses/day") })
    }

    @Test fun onceDailyIsPerDoseNotUnspecifiedTotal() {
        val c = calculateStoredDose(verifiedDose("10mg once daily"), null)
        assertEquals("10 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "10 mg/day" })
    }

    @Test fun bareDailyTotalHasNoInventedPerDose() {
        val c = calculateStoredDose(verifiedDose("30mg/kg daily"), 10.0)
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
        val c = calculateStoredDose(verifiedDose("20mg/kg maximum 1g"), 80.0)
        assertTrue(c.headline.contains("1 g"))
        assertTrue(c.headline.contains("capped"))
    }

    @Test fun missingFrequencyWarnsInsteadOfInventingDailyTotal() {
        val c = calculateStoredDose(verifiedDose("250mg"), null)
        assertEquals("250 mg per dose", c.headline)
        assertTrue(c.rows.none { it.first == "Daily total" })
        assertTrue(c.warnings.any { it.contains("Frequency is not stated") })
    }

    @Test fun rangePerKgCalculatesLowerAndUpperFromWeight() {
        val p = parseStoredDoseLine("10-15mg/kg every 6 hours")
        val c = calculateStoredDose(verified(p), 20.0)
        // Both ends calculated from weight: 200–300 mg per dose, 800–1,200 mg/day.
        assertEquals("200 mg – 300 mg per dose", c.headline)
        assertEquals(200.0, c.perDose!!.low, 0.001)
        assertEquals(300.0, c.perDose!!.high!!, 0.001)
        assertEquals(800.0, c.perDay!!.low, 0.001)
        assertEquals(1200.0, c.perDay!!.high!!, 0.001)
        assertEquals("mg", c.unit)
    }

    @Test fun perKgWithoutWeightIsNotEchoedAsDose() {
        val c = calculateStoredDose(verifiedDose("15mg/kg every 6 hours"), null)
        assertEquals("Enter weight or age", c.headline)
        assertNull(c.perDose)
    }

    @Test fun changedFrequencyRecalculatesDailyTotal() {
        val stored = verifiedDose("250mg every 6 hours")
        assertTrue(calculateStoredDose(stored, null).rows.any { it.second == "1 g/day" })
        val twiceDaily = stored.copy(frequency = DoseFrequency(2.0, 2.0, false, "twice daily (2 doses/day)"))
        val c = calculateStoredDose(twiceDaily, null)
        assertEquals("250 mg per dose", c.headline)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second == "500 mg/day" })
    }

    // ── Variant F: typed caps applied after schedule derivation ──

    @Test fun paracetamolPerDayCapBitesAfterScheduleDerivation() {
        // The bug: 1000 mg every 4 hours = 6 g/day under a stated "Maximum 4g daily".
        val p = parseStoredDoseLine("500-1000mg every 4-6 hours · Maximum 4g daily")
        assertEquals(listOf(DoseCap(DoseCapKind.PER_DAY, 4.0, "g")), p.caps)
        val c = calculateStoredDose(verified(p), null)
        assertEquals(6000.0, c.uncappedPerDay!!.high!!, 0.001)
        assertEquals(4000.0, c.perDay!!.high!!, 0.001)
        assertTrue(c.capped)
        assertTrue(c.rows.any { it.first == "Daily total" && it.second.contains("4 g/day") })
        assertTrue(c.rows.any { it.first == "Uncapped daily" && it.second.contains("6 g/day") })
        assertTrue(c.warnings.any { it.contains("Cap applied") && it.contains("per day") })
        assertTrue(c.warnings.any { it.contains("at most 4 dose") })
    }

    @Test fun paracetamolFixedQ4hPerDoseFallsToMeetDailyCap() {
        val c = calculateStoredDose(verifiedDose("1000mg every 4 hours · Maximum 4g daily"), null)
        assertEquals(6000.0, c.uncappedPerDay!!.low, 0.001)
        assertEquals(4000.0, c.perDay!!.low, 0.001)
        // Holding q4h, the per-dose amount must fall to 4000/6.
        assertEquals(4000.0 / 6, c.perDose!!.low, 0.001)
        assertTrue(c.headline.contains("capped"))
    }

    @Test fun perKgPerDayCapAppliesToDailyTotalNotPerDoseAmount() {
        // 15 mg/kg q4h = 90 mg/kg/day; cap 60 mg/kg/day. For 20 kg: uncapped 1800 mg/day,
        // capped 1200 mg/day, per-dose falls 300 -> 200 mg at the same frequency.
        val p = parseStoredDoseLine("15mg/kg every 4 hours · Maximum 60mg/kg daily")
        assertEquals(listOf(DoseCap(DoseCapKind.PER_KG_PER_DAY, 60.0, "mg")), p.caps)
        val c = calculateStoredDose(verified(p), 20.0)
        assertEquals(1800.0, c.uncappedPerDay!!.low, 0.001)
        assertEquals(1200.0, c.perDay!!.low, 0.001)
        assertEquals(200.0, c.perDose!!.low, 0.001)
        assertTrue(c.capped)
        assertTrue(c.rows.any { it.first == "Maximum per kg per day" })
    }

    @Test fun perDoseCapStillCapsPerDoseThenDailyRederives() {
        val c = calculateStoredDose(verifiedDose("20mg/kg every 6 hours, maximum 500mg per dose"), 40.0)
        assertEquals(500.0, c.perDose!!.low, 0.001)
        assertEquals(2000.0, c.perDay!!.low, 0.001)
        assertEquals(3200.0, c.uncappedPerDay!!.low, 0.001)
    }

    @Test fun maximumOnlyLineIsCapNotDose() {
        val p = parseStoredDoseLine("Maximum 4g daily")
        assertEquals(StoredDoseKind.NOT_PARSED, p.kind)
        assertEquals(listOf(DoseCap(DoseCapKind.PER_DAY, 4.0, "g")), p.caps)
    }

    @Test fun basisIsExplicitPerDoseVersusPerDay() {
        val perDose = calculateStoredDose(verifiedDose("250mg every 8 hours"), null)
        assertTrue(perDose.rows.any { it.first == "Basis" && it.second.contains("per dose") })
        val perDay = calculateStoredDose(verifiedDose("40mg/kg in 3 divided doses"), 20.0)
        assertTrue(perDay.rows.any { it.first == "Basis" && it.second.contains("per-day total") })
        assertEquals(800.0, perDay.perDay!!.low, 0.001)
    }

    @Test fun prnDailyFigureIsCeilingNotScheduledTotal() {
        val p = parseStoredDoseLine("500-1000mg every 4-6 hours when required · Maximum 4g daily")
        assertTrue(p.prn)
        val c = calculateStoredDose(verified(p), null)
        assertTrue(c.prn)
        assertTrue(c.headline.contains("PRN"))
        assertTrue(c.rows.any { it.first == "Max possible in 24 h (PRN)" })
        assertTrue(c.rows.none { it.first == "Daily total" })
        assertTrue(c.warnings.any { it.contains("not a scheduled regimen") })
        assertEquals(4000.0, c.perDay!!.high!!, 0.001)
    }

    @Test fun syrupFinalMlFromCalculatedDose() {
        // 15 mg/kg for a 20 kg child = 300 mg; at 50 mg/mL that is 6 mL per dose.
        val c = calculateStoredDose(verifiedDose("15mg/kg every 6 hours"), 20.0)
        val volume = volumeMlForDose(c.perDose!!, c.unit, 50.0, "mg")!!
        assertEquals(6.0, volume.low, 0.001)
    }

    // ── v61 R-D1 (review mode): one test per category ──

    @Test fun onlyVerifiedStructuredCalculatesInReviewMode() {
        val base = parseStoredDoseLine("15mg/kg every 6 hours · Maximum 60mg/kg daily")
        // Parser classification is not a safety category; default is unverified.
        assertEquals(StoredDoseKind.PARSED, base.kind)
        assertEquals(DoseValidationCategory.UNVERIFIED, base.category)
        DoseValidationCategory.values().forEach { category ->
            val c = calculateStoredDose(base.copy(category = category), 20.0, reviewMode = true)
            assertEquals(category, c.category)
            assertTrue(c.rows.any { it.first == "Status" && it.second == category.label })
            assertTrue(c.rows.none { it.second.contains("{{") || it.second.contains("}}") })
            if (category == DoseValidationCategory.VERIFIED_STRUCTURED) {
                assertEquals(300.0, c.perDose!!.low, 0.001)
            } else {
                // Refusal: stored text + exact §4 label, never a number —
                // including parsed-with-cap (a cap never promotes, R-D3).
                assertNull(category.storageValue, c.perDose)
                assertNull(category.storageValue, c.perDay)
                assertNull(category.storageValue, c.uncappedPerDose)
                assertNull(category.storageValue, c.uncappedPerDay)
                assertTrue(c.rows.any { it.first == "Stored" })
                assertTrue(c.warnings.any { it == category.label })
            }
        }
    }

    @Test fun categoryLabelsAreExactSection4Text() {
        assertEquals("Parsed from stored text — not verified. No calculation.",
            DoseValidationCategory.PARSED.label)
        assertEquals("Reference only — check source before prescribing.",
            DoseValidationCategory.REFERENCE_ONLY.label)
        assertEquals("Unverified — needs clinical review.",
            DoseValidationCategory.UNVERIFIED.label)
        assertEquals("Incomplete dosing information.",
            DoseValidationCategory.INCOMPLETE.label)
    }

    @Test fun categoryFromStorageNeverPromotesUnknown() {
        assertEquals(DoseValidationCategory.VERIFIED_STRUCTURED,
            DoseValidationCategory.fromStorage("verified_structured"))
        assertEquals(DoseValidationCategory.UNVERIFIED,
            DoseValidationCategory.fromStorage("verified"))
        assertEquals(DoseValidationCategory.UNVERIFIED,
            DoseValidationCategory.fromStorage(null))
        assertEquals(DoseValidationCategory.UNVERIFIED,
            DoseValidationCategory.fromStorage(""))
    }

    @Test fun needsReviewRefusesEvenIfCategoryVerifiedInReviewMode() {
        // R-D2 overrides category in review mode: needs-review always refuses.
        val dose = verified(parseStoredDoseLine("{{15mg/kg every 6 hours}}"))
        val c = calculateStoredDose(dose, 20.0, reviewMode = true)
        assertNull(c.perDose)
        assertNull(c.perDay)
        assertTrue(c.needsReview)
        assertEquals(DoseValidationCategory.UNVERIFIED, c.category)
    }

    // ── Gate adjustment 2026-12-23: development mode (default) ──

    @Test fun developmentModeIsBuildDefault() {
        // Strict refusal stays paused until a review-mode build is prompted.
        assertTrue(!BuildConfig.CLINICAL_REVIEW_MODE)
    }

    @Test fun developmentModeCalculatesUnverifiedWithWarning() {
        val c = calculateStoredDose(parseStoredDoseLine("12.5mg/kg every 6 hours"), 10.0)
        assertEquals("125 mg per dose", c.headline)
        assertEquals(125.0, c.perDose!!.low, 0.001)
        assertTrue(c.needsReview)
        assertEquals(DoseValidationCategory.UNVERIFIED, c.category)
        assertTrue(c.rows.any { it.first == "Status" && it.second == "Unverified — needs clinical review." })
        assertTrue(c.warnings.any { it.contains("Development mode — strict clinical gate paused") })
        assertTrue(c.warnings.any { it.contains("check the source before prescribing") })
    }

    @Test fun developmentModeCalculatesNeedsReviewWithWarning() {
        val c = calculateStoredDose(parseStoredDoseLine("{{12.5mg/kg every 6 hours}}"), 10.0)
        assertEquals(125.0, c.perDose!!.low, 0.001)
        assertTrue(c.needsReview)
        assertTrue(c.warnings.any {
            it.contains("Development mode") && it.contains("marked needs-review")
        })
        // Same dose in review mode still refuses (strict gate preserved).
        assertNull(calculateStoredDose(parseStoredDoseLine("{{12.5mg/kg every 6 hours}}"), 10.0, reviewMode = true).perDose)
    }

    @Test fun developmentModeCalculatesEveryCategoryWithWarningExceptVerified() {
        val base = parseStoredDoseLine("15mg/kg every 6 hours · Maximum 60mg/kg daily")
        DoseValidationCategory.values().forEach { category ->
            val c = calculateStoredDose(base.copy(category = category), 20.0)
            assertEquals(category.storageValue, 300.0, c.perDose!!.low, 0.001)
            assertEquals(category, c.category)
            if (category == DoseValidationCategory.VERIFIED_STRUCTURED) {
                assertTrue(c.warnings.none { it.contains("Development mode") })
                assertTrue(!c.needsReview)
            } else {
                assertTrue(category.storageValue,
                    c.warnings.any { it.contains("Development mode — strict clinical gate paused") })
                assertTrue(category.storageValue, c.needsReview)
            }
        }
    }

    @Test fun developmentModeProseStillNeverFabricatesNumber() {
        // Warning-only restoration does not make prose computable.
        val c = calculateStoredDose(parseStoredDoseLine("(consult haematologist)"), 70.0)
        assertNull(c.perDose)
        assertTrue(c.warnings.any { it.contains("Development mode") })
    }
}
