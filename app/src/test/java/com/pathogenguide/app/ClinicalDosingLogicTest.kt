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
        val calc = calculateStoredDose(child.parsed, 20.0)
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
}
