package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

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

    // ── v56: drug-DB-driven calculator ──

    private val paracetamolSections = listOf(
        "Dosing (reference)" to "• Adult · Tablet (Oral): 500-1000mg every 4-6 hours · Maximum 4g daily — BNF 80\n" +
            "• Child · Oral solution (Oral): 1-3 months: 30mg every 8 hours; 3-12 months: 60mg every 6 hours — BNFC 2022-2023",
        "Overview" to "• Class: Analgesic"
    )

    private val amoxicillinSections = listOf(
        "Dosing (reference)" to "• Adult · Capsule (Oral): 250-500mg · every 8 hours — BNF 80\n" +
            "• Child · Oral suspension (Oral): 40mg/kg · in 3 divided doses — BNFC 2022-2023\n" +
            "• Neonate · Oral suspension (Oral): 30mg/kg · in 2 divided doses — BNFC 2022-2023"
    )

    @Test
    fun doseLinesParsePopulationFormulationRoute() {
        val lines = parseDrugDoseLines(paracetamolSections)
        assertEquals(3, lines.size) // adult + two child age bands
        assertEquals("Adult", lines[0].population)
        assertEquals("Tablet", lines[0].formulation)
        assertEquals("Oral", lines[0].route)
        assertEquals("Tablet · Oral", lines[0].formulationLabel)
        assertEquals("Child", lines[1].population)
        assertEquals("Oral solution · Oral", lines[1].formulationLabel)
        assertEquals(listOf("Adult", "Child"), populationsPresent(lines))
    }

    @Test
    fun selectingDrugAutoFillsAdultTabletDose() {
        val lines = parseDrugDoseLines(paracetamolSections)
        val default = defaultDoseLine(lines)!!
        val fill = doseAutoFillFor(default)
        assertEquals("Adult", fill.population)
        assertEquals("Tablet · Oral", fill.formulationLabel)
        assertEquals("500", fill.lowText)
        assertEquals("1000", fill.highText) // plain, parseable field text
        assertEquals("mg", fill.unit)
        assertEquals("per dose", fill.basisLabel)
        assertTrue(fill.frequencyLabel.contains("doses/day"))
        assertTrue(fill.computable)
    }

    @Test
    fun childOnlyDrugAutoFillsChild() {
        val lines = parseDrugDoseLines(listOf(
            "Dosing (reference)" to "• Child · Syrup (Oral): 5mg/kg twice daily"
        ))
        val fill = doseAutoFillFor(defaultDoseLine(lines)!!)
        assertEquals("Child", fill.population)
        assertEquals("Syrup · Oral", fill.formulationLabel)
        assertEquals("mg/kg", fill.unit)
    }

    @Test
    fun dropdownsLimitedToDrugData() {
        val lines = parseDrugDoseLines(amoxicillinSections)
        assertEquals(listOf("Adult", "Child", "Neonate"), populationsPresent(lines))
        assertEquals(listOf("Capsule · Oral"), formulationsPresent(lines, "Adult"))
        assertEquals(listOf("Oral suspension · Oral"), formulationsPresent(lines, "Child"))
        // Unit dropdown for the chosen population/formulation only: no mcg, no L, nothing else.
        assertEquals(listOf("mg"), unitsPresent(doseLinesFor(lines, "Adult", "Capsule · Oral")))
        assertEquals(listOf("mg/kg"), unitsPresent(doseLinesFor(lines, "Child", "Oral suspension · Oral")))
    }

    @Test
    fun amoxicillinChildAutoFillIsDailyTotalInDividedDoses() {
        val lines = parseDrugDoseLines(amoxicillinSections)
        val child = defaultDoseLine(doseLinesFor(lines, "Child", "Oral suspension · Oral"))!!
        val fill = doseAutoFillFor(child)
        assertEquals("40", fill.lowText)
        assertEquals("mg/kg", fill.unit)
        assertEquals("/day (daily total)", fill.basisLabel)
        assertTrue(fill.frequencyLabel.contains("3 divided doses"))
        // 40 mg/kg/day for 20 kg in 3 doses = 800 mg/day, about 267 mg per dose — calculated
        // from weight and frequency, never echoed as "40 mg".
        val calc = calculateStoredDose(child.parsed.copy(category = DoseValidationCategory.VERIFIED_STRUCTURED), 20.0)
        assertEquals(800.0, calc.perDay!!.low, 0.001)
        assertEquals(800.0 / 3, calc.perDose!!.low, 0.001)
    }

    @Test
    fun clearingSearchClearsAutoFilledDosage() {
        val fill = doseAutoFillFor(defaultDoseLine(parseDrugDoseLines(paracetamolSections))!!)
        assertTrue(fill.lowText.isNotBlank())
        val cleared = clearedDoseAutoFill()
        assertEquals("", cleared.population)
        assertEquals("", cleared.formulationLabel)
        assertEquals("", cleared.lowText)
        assertEquals("", cleared.highText)
        assertEquals("", cleared.unit)
        assertEquals("", cleared.concentrationText)
        assertEquals(false, cleared.computable)
    }

    @Test
    fun formulationKindsDriveConversion() {
        assertEquals(FormulationKind.TABLET, formulationKind("Tablet", "Oral"))
        assertEquals(FormulationKind.TABLET, formulationKind("Modified-release tablet", "Oral"))
        assertEquals(FormulationKind.CAPSULE, formulationKind("Capsule", "Oral"))
        assertEquals(FormulationKind.LIQUID, formulationKind("Syrup", "Oral"))
        assertEquals(FormulationKind.LIQUID, formulationKind("Oral suspension", "Oral"))
        assertEquals(FormulationKind.INJECTION, formulationKind("Solution for injection", "Intravenous"))
        assertEquals(FormulationKind.INJECTION, formulationKind("Powder for solution for infusion", "Intravenous"))
        assertEquals(FormulationKind.OTHER, formulationKind("Eye drops", "Ophthalmic"))
        assertEquals(FormulationKind.OTHER, formulationKind("Inhaler (dry powder)", "Inhaled"))
    }

    @Test
    fun storedConcentrationParsesPerMl() {
        assertEquals(50.0, parseStoredConcentration("250mg/5mL oral suspension")!!.amountPerMl, 0.001)
        assertEquals("mg", parseStoredConcentration("250mg/5mL")!!.unit)
        assertEquals(40.0, parseStoredConcentration("40mcg/mL solution")!!.amountPerMl, 0.001)
        assertEquals("mcg", parseStoredConcentration("40mcg/mL")!!.unit)
        // A per-kg dose is not a concentration.
        assertNull(parseStoredConcentration("40mg/kg in 3 divided doses"))
        assertNull(parseStoredConcentration("500mg every 6 hours"))
    }

    @Test
    fun syrupDoseConvertsToFinalMlBothRangeEnds() {
        // 120–240 mg at 50 mg/mL (250 mg/5 mL) = 2.4–4.8 mL.
        val volume = volumeMlForDose(AmountRange(120.0, 240.0), "mg", 50.0, "mg")!!
        assertEquals(2.4, volume.low, 0.001)
        assertEquals(4.8, volume.high!!, 0.001)
        // Dose in mg, concentration in mcg/mL converts instead of erring 1000x.
        val mcgVolume = volumeMlForDose(AmountRange(2.0), "mg", 500.0, "mcg")!!
        assertEquals(4.0, mcgVolume.low, 0.001)
        // No concentration entered/stored: no mL is invented.
        assertNull(volumeMlForDose(AmountRange(120.0), "mg", null, "mg"))
        assertNull(volumeMlForDose(AmountRange(120.0), "mg", 0.0, "mg"))
        assertNull(volumeMlForDose(AmountRange(120.0), "units", 50.0, "mg"))
    }

    @Test
    fun tabletCountFromEnteredStrength() {
        val count = countForDose(AmountRange(500.0, 1000.0), "mg", 500.0, "mg")!!
        assertEquals(1.0, count.low, 0.001)
        assertEquals(2.0, count.high!!, 0.001)
        assertNull(countForDose(AmountRange(500.0), "mg", null, "mg"))
    }

    @Test
    fun measuredUnitSwitchReExpressesValue() {
        assertEquals(20_000.0, convertMeasuredUnit(20.0, "kg", "g")!!, 0.001)
        assertEquals(3.5, convertMeasuredUnit(3500.0, "g", "kg")!!, 0.001)
        assertEquals(1000.0, convertMeasuredUnit(1.0, "L", "mL")!!, 0.001)
        assertEquals(0.5, convertMeasuredUnit(500.0, "mL", "L")!!, 0.001)
        assertEquals(480.0, convertMeasuredUnit(8.0, "hours", "minutes")!!, 0.001)
        assertEquals(500_000.0, convertMeasuredUnit(500.0, "mg", "mcg")!!, 0.001)
        assertEquals(15_000.0, convertMeasuredUnit(15.0, "mg/kg", "mcg/kg")!!, 0.001)
        // Flat <-> per-kg is a meaning change, not a conversion.
        assertNull(convertMeasuredUnit(500.0, "mg", "mg/kg"))
        assertNull(convertMeasuredUnit(50.0, "units", "mg"))
        assertEquals(3.5, weightInKg(3500.0, "g")!!, 0.001)
        assertEquals(20.0, weightInKg(20.0, "kg")!!, 0.001)
        assertNull(weightInKg(null, "kg"))
        assertNull(weightInKg(0.0, "kg"))
    }

    @Test
    fun combinationTabletStrengthParenthesesAreNotRoute() {
        val (formulation, route) = splitFormulationRoute("Tablet (300mg/300mg/50mg) (Oral)")
        assertEquals("Tablet (300mg/300mg/50mg)", formulation)
        assertEquals("Oral", route)
    }

    @Test
    fun fieldTextIsParseableWithoutThousandsSeparators() {
        assertEquals("1000", fmtFieldVal(1000.0))
        assertEquals("20000", fmtFieldVal(20_000.0))
        assertEquals(1000.0, fmtFieldVal(1000.0).toDouble(), 0.001)
        val lines = parseDrugDoseLines(listOf("Dosing" to "• 500mg twice daily"))
        assertEquals("Population not stated", lines[0].population)
        assertEquals("Formulation not stated", lines[0].formulationLabel)
    }

    // ── Variant F: indication, optional age, label strength, practical mL ──

    @Test
    fun indicationsParseWithPopulationAndLimitRegimen() {
        val sections = paracetamolSections + ("Indications" to
            "• Mild to moderate pain (Adult/Child) — BNF 80\n• Fever (Adult/Child) — BNF 80")
        val indications = parseIndications(sections)
        assertEquals(listOf("Mild to moderate pain", "Fever"), indications.map { it.label })
        assertEquals("Adult/Child", indications[0].population)
        val lines = parseDrugDoseLines(sections)
        assertEquals("Adult", defaultDoseLineForIndication(lines, indications[0])!!.population)
        val childOnly = DrugIndication("Fever", "Child")
        assertEquals("Child", defaultDoseLineForIndication(lines, childOnly)!!.population)
    }

    @Test
    fun ageBandsParseAndTrailingMaximumAttachesToSiblings() {
        val lines = parseDrugDoseLines(paracetamolSections)
        val child = lines.filter { it.population == "Child" }
        assertEquals(2, child.size)
        assertEquals("1-3 months", child[0].ageBand!!.label)
        assertEquals("3-12 months", child[1].ageBand!!.label)
        // Age-only: 8 months picks the 3-12 months stored flat dose, no weight needed.
        val picked = selectAgeBandLine(lines, ageInMonths(8.0, "months")!!)!!
        assertEquals(60.0, picked.parsed.low!!, 0.001)
        val result = calculateWithOptionalAge(picked.parsed.copy(category = DoseValidationCategory.VERIFIED_STRUCTURED), null, 8.0, picked.population, picked.ageBand)
        assertEquals(60.0, result.calc.perDose!!.low, 0.001)
        assertTrue(result.warnings.any { it.contains("stored age band") })
        // Years selector converts; 6-12 years covers a 12-year-old.
        assertEquals(72.0, ageInMonths(6.0, "years")!!, 0.001)
        assertTrue(parseAgeBand("6-12 years: 240mg")!!.contains(150.0))
    }

    @Test
    fun trailingPerKgDailyMaximumCapsAgeBandRegimens() {
        val sections = listOf("Dosing (reference)" to
            "• Child · Oral solution (Oral): 1-5 years: 120mg every 6 hours; 6-12 years: 240mg every 6 hours · Maximum 60mg/kg daily — BNFC")
        val lines = parseDrugDoseLines(sections)
        assertEquals(2, lines.size)
        lines.forEach { line ->
            assertEquals(listOf(DoseCap(DoseCapKind.PER_KG_PER_DAY, 60.0, "mg")), line.parsed.caps)
        }
        // 240 mg q6h = 960 mg/day; for a 12 kg child the 60 mg/kg/day cap is 720 mg/day.
        val older = selectAgeBandLine(lines, 96.0)!!
        val c = calculateStoredDose(older.parsed.copy(category = DoseValidationCategory.VERIFIED_STRUCTURED), 12.0)
        assertEquals(960.0, c.uncappedPerDay!!.low, 0.001)
        assertEquals(720.0, c.perDay!!.low, 0.001)
        assertTrue(c.capped)
    }

    @Test
    fun ageOnlyPerKgUsesEstimatedWeightRangeNeedsReview() {
        // 15 mg/kg q6h at 5 years: median 18.4 kg, estimate 15.64-21.16 kg,
        // per dose about 235-317 mg, capped by 60 mg/kg/day exactly at q6h (no cap bite).
        val dose = parseStoredDoseLine("15mg/kg every 6 hours · Maximum 60mg/kg daily")
            .copy(category = DoseValidationCategory.VERIFIED_STRUCTURED)
        val result = calculateWithOptionalAge(dose, null, ageInMonths(5.0, "years"), "Child")
        assertNotNull(result.estimatedWeightKg)
        assertEquals(18.4 * 0.85, result.estimatedWeightKg!!.low, 0.001)
        assertEquals(15.0 * 18.4 * 0.85, result.calc.perDose!!.low, 0.001)
        assertEquals(15.0 * 18.4 * 1.15, result.calc.perDose!!.high!!, 0.001)
        assertTrue(result.calc.needsReview)
        assertTrue(result.calc.headline.contains("estimated from age"))
        assertTrue(result.warnings.any { it.contains("Needs-review estimate") })
        assertTrue(result.calc.rows.any { it.first == "Estimated weight" })
    }

    @Test
    fun weightPreferredOverAgeAndPlausibilityWarns() {
        val dose = parseStoredDoseLine("15mg/kg every 6 hours")
            .copy(category = DoseValidationCategory.VERIFIED_STRUCTURED)
        val result = calculateWithOptionalAge(dose, 20.0, ageInMonths(5.0, "years"), "Child")
        assertEquals(300.0, result.calc.perDose!!.low, 0.001)
        assertNull(result.estimatedWeightKg)
        assertTrue(result.warnings.any { it.contains("actual weight") })
        // Implausible pair: 60 kg at 5 years, and an adult regimen for a 5-year-old.
        assertTrue(plausibilityWarnings(60.0, 60.0, "Child").any { it.contains("well outside") })
        assertTrue(plausibilityWarnings(60.0, 20.0, "Adult").any { it.contains("Adult regimen") })
        assertTrue(plausibilityWarnings(60.0, 20.0, "Child").isEmpty())
        // Adult age-only per-kg: no estimate invented.
        val adult = calculateWithOptionalAge(dose, null, ageInMonths(40.0, "years"), "Adult")
        assertEquals("Enter weight", adult.calc.headline)
        assertNull(adult.estimatedWeightKg)
    }

    // Review mode (R-D2): needs-review refuses on every caller path.
    @Test
    fun needsReviewRefusesWeightAndEstimatedWeightPathsInReviewMode() {
        val dose = parseStoredDoseLine("{{15mg/kg every 6 hours}}")
        val byWeight = calculateWithOptionalAge(dose, 20.0, null, "Child", reviewMode = true)
        assertNull(byWeight.calc.perDose)
        assertNull(byWeight.calc.perDay)
        assertNull(byWeight.weightUsedKg)
        assertTrue(byWeight.calc.needsReview)
        // Age-only: no estimated weight is derived or shown for an unverified line.
        val byAge = calculateWithOptionalAge(dose, null, ageInMonths(5.0, "years"), "Child", reviewMode = true)
        assertNull(byAge.estimatedWeightKg)
        assertNull(byAge.calc.perDose)
        assertNull(byAge.calc.perDay)
        assertTrue(byAge.calc.rows.none { it.first == "Estimated weight" })
        assertTrue(byAge.warnings.none { it.contains("estimated weight range") })
        assertEquals("Stored text only — needs review", byAge.calc.headline)
    }

    @Test
    fun needsReviewSiblingMaximumMarksRegimensItCaps() {
        val sections = listOf("Dosing" to
            "• Child · Oral solution (Oral): 1-5 years: 120mg every 6 hours; 6-12 years: 240mg every 6 hours; {{Maximum 60mg/kg daily}}")
        val lines = parseDrugDoseLines(sections)
        assertEquals(2, lines.size)
        lines.forEach { line ->
            assertTrue(line.parsed.needsReview)
            assertNull(calculateStoredDose(line.parsed, 12.0, reviewMode = true).perDay)
        }
    }

    @Test
    fun markerWrappingWholeLineSurvivesPieceSplit() {
        val sections = listOf("Dosing" to
            "• {{Child · Oral solution (Oral): 120mg every 6 hours; 240mg every 6 hours}}")
        val lines = parseDrugDoseLines(sections)
        assertTrue(lines.isNotEmpty())
        lines.forEach { line ->
            assertTrue(line.parsed.needsReview)
            assertNull(calculateStoredDose(line.parsed, 12.0, reviewMode = true).perDose)
        }
    }

    @Test
    fun labelStrengthKeepsPer5MlForm() {
        val c = parseStoredConcentration("250mg per 5mL oral suspension")!!
        assertEquals(50.0, c.amountPerMl, 0.001)
        assertEquals(250.0, c.labelAmount, 0.001)
        assertEquals(5.0, c.labelVolumeMl, 0.001)
        assertEquals("250 mg per 5 mL (= 50 mg/mL)", c.labelText)
        val lines = parseDrugDoseLines(listOf(
            "Dosing" to "• Child · Oral suspension 250mg/5mL (Oral): 15mg/kg every 6 hours"
        ))
        val strengths = storedLabelStrengths(lines)
        assertTrue(strengths.any { it.label == "250 mg per 5 mL (= 50 mg/mL)" })
        val fill = doseAutoFillFor(lines[0])
        assertEquals("250", fill.concentrationText)
        assertEquals("5", fill.concentrationPerVolumeText)
    }

    @Test
    fun practicalMlRoundingExactStaysVisible() {
        assertEquals(2.4, practicalVolumeMl(2.37).practicalMl, 0.001)
        assertEquals(0.1, practicalVolumeMl(2.37).stepMl, 0.001)
        assertEquals(6.5, practicalVolumeMl(6.37).practicalMl, 0.001)
        assertEquals(0.5, practicalVolumeMl(6.37).stepMl, 0.001)
        assertEquals(5.0, practicalVolumeMl(4.96).practicalMl, 0.001)
        assertEquals(0.1, practicalVolumeMl(0.04).practicalMl, 0.001)
        assertTrue(practicalVolumeMl(2.37).text.contains("exact 2.37 mL"))
        assertTrue(practicalVolumeMl(2.37).text.contains("measure 2.4 mL"))
    }

    // ── v59: formulations[] as the formulation/strength source ──────────────────

    private fun levofloxacinSections(): List<Pair<String, String>> = listOf(
        "Dosing (reference)" to "• Adult · Tablet (Oral): 250-750mg · every 24 hours — BNF 80\n" +
            "• Child · Tablet (Oral): 8-10mg/kg · every 24 hours — BNFC 2022-2023\n" +
            "• Neonate · Solution for injection (Intravenous): 8-10mg/kg · every 24 hours — BNFC 2022-2023",
        "Formulations" to "• Tablet (Oral) — strengths: 250 mg, 500 mg [needs review]\n" +
            "• Solution for injection (Intravenous) — strengths: 5 mg/1 mL [needs review]\n" +
            "• Solution for infusion (Intravenous) — strengths: 5 mg/1 mL [needs review]\n" +
            "• Eye drops (⟦CLS:ophthalmic|Ophthalmic⟧) — strengths: 0.5 % [needs review]\n" +
            "• Cream (Topical) — strengths: not stated in source data"
    )

    @Test
    fun formulationsParseEveryFormWithItsOwnStrengths() {
        val forms = parseDrugFormulations(levofloxacinSections())
        assertEquals(5, forms.size)
        val tablet = forms[0]
        assertEquals("Tablet", tablet.form)
        assertEquals("Oral", tablet.route)
        assertEquals(listOf("250 mg", "500 mg"), tablet.strengths.map { it.label })
        assertTrue(tablet.needsReview)
        val infusion = forms.first { it.form == "Solution for infusion" }
        assertEquals("Intravenous", infusion.route)
        assertEquals(listOf("5 mg/mL"), infusion.strengths.map { it.label })
        assertEquals(5.0, infusion.strengths[0].amount, 0.001)
        assertEquals(1.0, infusion.strengths[0].perVolumeMl!!, 0.001)
        val drops = forms.first { it.form == "Eye drops" }
        assertEquals("Ophthalmic", drops.route) // link markup stripped to display text
        assertEquals(listOf("0.5 %"), drops.strengths.map { it.label })
        val cream = forms.first { it.form == "Cream" }
        assertTrue(cream.strengths.isEmpty()) // not stated, never invented
    }

    @Test
    fun labelStrengthParsesPerVolumeAndDrugNamePrefixes() {
        assertEquals("250 mg", parseLabelStrength("250 mg")!!.label)
        assertEquals("25 mcg per 5 mL (= 5 mcg/mL)", parseLabelStrength("25 mcg/5 mL")!!.label)
        assertEquals("0.5 %", parseLabelStrength("0.5 %")!!.label)
        assertEquals("0.025 %", parseLabelStrength("0.025%")!!.label)
        assertEquals(2.5, parseLabelStrength("Diphenoxylate hydrochloride 2.5 mg")!!.amount, 0.001)
        assertEquals("1 mg/mL", parseLabelStrength("1 mg/mL")!!.label)
        assertEquals(1000.0, parseLabelStrength("1,000 units/mL")!!.amount, 0.001)
        assertNull(parseLabelStrength("not stated in source data"))
        // Thousands separators survive the comma join in the section text.
        val forms = parseDrugFormulations(listOf(
            "Formulations" to "• Solution for injection (Intravenous) — strengths: 1,000 units/mL, 5,000 units/mL [needs review]"
        ))
        assertEquals(listOf("1,000 units/mL", "5,000 units/mL"), forms[0].strengths.map { it.label })
    }

    @Test
    fun formulationDropdownUnionsDosingLinesAndFormulations() {
        val sections = levofloxacinSections()
        val lines = parseDrugDoseLines(sections)
        val forms = parseDrugFormulations(sections)
        // Dosing[] alone offers only Tablet; the union offers all five forms.
        assertEquals(listOf("Tablet · Oral"), formulationsPresent(lines, "Adult"))
        val all = allFormulationLabels(lines, forms, "Adult")
        assertEquals(5, all.size)
        assertTrue(all.contains("Solution for infusion · Intravenous"))
        assertTrue(all.contains("Eye drops · Ophthalmic"))
        assertTrue(all.contains("Cream · Topical"))
    }

    @Test
    fun strengthsForFormulationArePerFormNotPerDrug() {
        val forms = parseDrugFormulations(levofloxacinSections())
        assertEquals(listOf("250 mg", "500 mg"), strengthsForFormulation(forms, "Tablet · Oral").map { it.label })
        assertEquals(listOf("5 mg/mL"), strengthsForFormulation(forms, "Solution for infusion · Intravenous").map { it.label })
        assertEquals(listOf("0.5 %"), strengthsForFormulation(forms, "Eye drops · Ophthalmic").map { it.label })
        assertTrue(strengthsForFormulation(forms, "Cream · Topical").isEmpty())
        assertTrue(strengthsForFormulation(forms, null).isEmpty())
        assertTrue(strengthsForFormulation(forms, "No such form · Oral").isEmpty())
    }

    @Test
    fun formulationSummaryListsStrengthsOrSaysNotStated() {
        val summary = formulationSummary(parseDrugFormulations(levofloxacinSections()))
        assertTrue(summary.contains("Tablet · Oral: 250 mg, 500 mg"))
        assertTrue(summary.contains("Solution for infusion · Intravenous: 5 mg/mL"))
        assertTrue(summary.contains("Cream · Topical: strength not stated"))
    }

    // Review mode R-D1/R-D4: estimated-weight is a calculation — non-verified
    // categories refuse on weight, age-band and estimated-weight paths alike.
    @Test
    fun nonVerifiedCategoriesRefuseAgeAndEstimatedWeightPathsInReviewMode() {
        val base = parseStoredDoseLine("15mg/kg every 6 hours · Maximum 60mg/kg daily")
        listOf(
            DoseValidationCategory.PARSED,
            DoseValidationCategory.REFERENCE_ONLY,
            DoseValidationCategory.UNVERIFIED,
            DoseValidationCategory.INCOMPLETE
        ).forEach { category ->
            val dose = base.copy(category = category)
            val byWeight = calculateWithOptionalAge(dose, 20.0, null, "Child", reviewMode = true)
            assertNull(category.storageValue, byWeight.calc.perDose)
            assertNull(category.storageValue, byWeight.weightUsedKg)
            val byAge = calculateWithOptionalAge(dose, null, ageInMonths(5.0, "years"), "Child", reviewMode = true)
            assertNull(category.storageValue, byAge.estimatedWeightKg)
            assertNull(category.storageValue, byAge.calc.perDose)
            assertNull(category.storageValue, byAge.calc.perDay)
            assertTrue(byAge.calc.rows.none { it.first == "Estimated weight" })
            assertTrue(byAge.calc.rows.any { it.second == category.label })
        }
    }

    // Gate adjustment 2026-12-23: development mode (default) restores
    // weight and estimated-weight calculation with the warning, including
    // needs-review doses; review mode above still refuses both paths.
    @Test
    fun developmentModeCalculatesWeightAndEstimatedWeightWithWarning() {
        val dose = parseStoredDoseLine("{{15mg/kg every 6 hours}}")
        val byWeight = calculateWithOptionalAge(dose, 20.0, null, "Child")
        assertEquals(300.0, byWeight.calc.perDose!!.low, 0.001)
        assertEquals(20.0, byWeight.weightUsedKg!!, 0.001)
        assertTrue(byWeight.calc.needsReview)
        assertTrue(byWeight.calc.warnings.any {
            it.contains("Development mode — strict clinical gate paused")
        })
        val byAge = calculateWithOptionalAge(dose, null, ageInMonths(5.0, "years"), "Child")
        assertNotNull(byAge.estimatedWeightKg)
        assertEquals(15.0 * 18.4 * 0.85, byAge.calc.perDose!!.low, 0.001)
        assertEquals(15.0 * 18.4 * 1.15, byAge.calc.perDose!!.high!!, 0.001)
        assertTrue(byAge.calc.rows.any { it.first == "Estimated weight" })
        assertTrue(byAge.calc.warnings.any { it.contains("Development mode") })
        assertTrue(byAge.warnings.any { it.contains("Needs-review estimate") })
    }

    @Test
    fun developmentModeUnverifiedAgeBandCalculatesWithWarning() {
        val dose = parseStoredDoseLine("15mg/kg every 6 hours")
        val byAge = calculateWithOptionalAge(dose, null, ageInMonths(5.0, "years"), "Child")
        assertNotNull(byAge.calc.perDose)
        assertTrue(byAge.calc.needsReview)
        assertTrue(byAge.calc.warnings.any { it.contains("Development mode") })
    }

    @Test
    fun routeSelectorDerivesRoutesFromFormulationLabels() {
        val labels = listOf("Tablet · Oral", "Solution for infusion · Intravenous", "Cream (Topical)", "Powder")
        assertEquals("Oral", routeOfFormulationLabel(labels[0]))
        assertEquals("Intravenous", routeOfFormulationLabel(labels[1]))
        assertEquals("Topical", routeOfFormulationLabel(labels[2]))
        assertEquals("", routeOfFormulationLabel(labels[3]))
        assertEquals(listOf("Oral", "Intravenous", "Topical", "Route not stated"), routesPresentInLabels(labels))
        assertEquals(listOf("Tablet · Oral"), formulationLabelsForRoute(labels, "Oral"))
        assertEquals(listOf("Powder"), formulationLabelsForRoute(labels, "Route not stated"))
        assertEquals(labels, formulationLabelsForRoute(labels, null))
    }

    @Test
    fun courseTotalNeedsEnteredDaysAndDailyRange() {
        assertNull(courseTotalRange(AmountRange(1000.0), null))
        assertNull(courseTotalRange(AmountRange(1000.0), 0.0))
        assertNull(courseTotalRange(null, 7.0))
        val total = courseTotalRange(AmountRange(1000.0, 1500.0), 7.0)!!
        assertEquals(7000.0, total.low, 0.001)
        assertEquals(10500.0, total.high!!, 0.001)
        val daily = dailyRangeFromPerDose(AmountRange(250.0, 500.0), 3.0, 4.0)!!
        assertEquals(750.0, daily.low, 0.001)
        assertEquals(2000.0, daily.high!!, 0.001)
        assertNull(dailyRangeFromPerDose(AmountRange(250.0), null, 4.0))
    }

    @Test
    fun dosingSummaryKeepsNeedsReviewAndShownRowsOnly() {
        val text = dosingSummaryText(
            "Paracetamol", "500 mg per dose",
            listOf("Course total (7 days)" to "10,500 mg for the whole course", "Status" to "Needs review"),
            listOf("Needs review", "Check maximum dose")
        )
        assertTrue(text.contains("needs-review"))
        assertTrue(text.contains("Paracetamol"))
        assertTrue(text.contains("Course total (7 days): 10,500 mg"))
        assertTrue(text.contains("Arithmetic only"))
    }
}
