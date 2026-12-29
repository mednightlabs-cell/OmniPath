package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v40 (item 7): unit tests for the clinical calculators. Pure arithmetic — no Android, no Robolectric
 * needed. Each expected value is computed by hand from the formula documented in ClinicalCalculators.kt
 * so a regression in a conversion factor or a formula is caught. Inputs are in the calculators'
 * CANONICAL units (the first unit in each set), because compute() receives already-converted values.
 */
class ClinicalCalculatorsTest {

    private fun calc(name: String): CalcDef =
        clinicalCalcDefs.firstOrNull { it.name == name }
            ?: throw AssertionError("calculator not found: $name")

    private fun headline(name: String, vararg v: Double): String =
        calc(name).compute(v.toList()).headline

    @Test fun `bmi normal weight`() {
        // 70 kg, 175 cm → 70 / 1.75² = 22.857 → 22.9
        assertEquals("BMI 22.9 kg/m²", headline("Body mass index (BMI)", 70.0, 175.0))
    }

    @Test fun `bmi obese class I`() {
        // 100 kg, 170 cm → 100 / 1.7² = 34.6
        assertTrue(headline("Body mass index (BMI)", 100.0, 170.0).startsWith("BMI 34.6"))
    }

    @Test fun `bsa mosteller`() {
        // √(180 × 80 / 3600) = √4 = 2.00
        assertEquals("BSA 2.00 m² (Mosteller)", headline("Body surface area (BSA)", 80.0, 180.0))
    }

    @Test fun `cockcroft gault male`() {
        // (140-40)×80 / (72×1.0) × 1.0 = 8000/72 = 111.1 → 111
        assertTrue(headline("Cockcroft-Gault creatinine clearance", 40.0, 80.0, 0.0, 0.0, 1.0)
            .startsWith("CrCl 111 mL/min"))
    }

    @Test fun `anion gap high`() {
        // 140 - 100 - 16 = 24, albumin NaN → no correction
        assertEquals("Anion gap 24.0 mmol/L", headline("Anion gap (with albumin correction)",
            140.0, 100.0, 16.0, Double.NaN))
    }

    @Test fun `corrected calcium low albumin`() {
        // 8.0 + 0.8×(4.0-2.0) = 9.6
        assertTrue(headline("Corrected calcium", 8.0, 2.0).startsWith("Corrected Ca 9.60 mg/dL"))
    }

    @Test fun `map and pulse pressure`() {
        // 120/80 → MAP = 80 + 40/3 = 93.3 → 93
        assertTrue(headline("Mean arterial pressure and pulse pressure", 120.0, 80.0)
            .startsWith("MAP 93 mmHg"))
    }

    @Test fun `qtc fridericia`() {
        // QT 400 ms, HR 75 → RR=0.8 → 400 / 0.8^(1/3)=400/0.928=431 → 431
        assertTrue(headline("Corrected QT interval (QTc)", 400.0, 75.0)
            .contains("Fridericia 431 ms"))
    }

    @Test fun `shock index`() {
        // HR 120 / SBP 100 = 1.20
        assertEquals("Shock index 1.20", headline("Shock index", 120.0, 100.0))
    }

    @Test fun `parkland burn`() {
        // 4 × 80 × 30 = 9600 mL
        assertTrue(headline("Parkland burn formula", 80.0, 30.0).startsWith("9600 mL in 24 h"))
    }

    @Test fun `holliday segar maintenance`() {
        // 25 kg → hourly 60 + 5 = 65 mL/h; daily 1500 + 100 = 1600 mL/day
        assertTrue(headline("Holliday-Segar maintenance fluids", 25.0).startsWith("65.0 mL/h"))
    }

    @Test fun `every calculator runs without throwing on unit inputs`() {
        // Smoke: feed each calculator 1.0 for every input; it must return a non-empty headline.
        for (def in clinicalCalcDefs) {
            val args = List(def.inputs.size) { 1.0 }
            val r = def.compute(args)
            assertTrue("empty headline for ${def.name}", r.headline.isNotBlank())
        }
    }

    @Test fun `abg interpreter is a calculator now`() {
        val h = headline("ABG / VBG interpreter", 0.0, 7.20, 25.0, 10.0, 140.0, 105.0, 4.0)
        assertTrue(h.contains("metabolic acidosis"))
    }

    @Test fun `fluid planner is a calculator now`() {
        assertEquals("127 mL/hour initial plan", headline("Fluid / electrolyte planner", 25.0, 5.0, 24.0, 10.0))
    }

    @Test fun `every calculator category is reachable from the chips`() {
        for (def in clinicalCalcDefs) {
            assertTrue("${def.name} category ${def.category} not in chip list", def.category in clinicalCalcCategories)
        }
    }

    @Test fun `calculators and scores link to related topics`() {
        assertTrue(relatedTopicsForTool("qSOFA", "Emergency & critical care").contains("Sepsis"))
        assertTrue(
            relatedTopicsForTool("CURB-65", "Respiratory")
                .contains("Community-acquired bacterial pneumonia")
        )
        assertTrue(relatedTopicsForTool("Weight", "Unit converters").isEmpty())
        for (def in clinicalCalcDefs) {
            if (def.category == "Unit converters") continue
            assertTrue("no related topics for ${def.name}", relatedTopicsForTool(def.name, def.category).isNotEmpty())
        }
        for (def in clinicalScoreDefs) {
            assertTrue("no related topics for ${def.name}", relatedTopicsForTool(def.name, def.group).isNotEmpty())
        }
    }

    @Test fun `every non-converter calculator has clinical context`() {
        // M8 task 14: explicit/override context for high-use calculators, derived
        // purpose+category default for the rest; never blank.
        for (def in clinicalCalcDefs) {
            if (def.category == "Unit converters") continue
            assertTrue("blank clinical context for ${def.name}", def.clinicalContext.isNotBlank())
        }
        // High-use renal / acid-base / QTc / fluids calculators are populated
        // explicitly, not left on the derived default.
        for (name in listOf(
            "CKD-EPI eGFR (2021)", "Cockcroft-Gault creatinine clearance",
            "ABG / VBG interpreter", "Anion gap (with albumin correction)",
            "Corrected QT interval (QTc)", "Fluid / electrolyte planner",
            "Holliday-Segar maintenance fluids", "Parkland burn formula"
        )) {
            assertTrue("no explicit context for $name", name in calculatorContextOverrides)
            assertTrue(calc(name).clinicalContext == calculatorContextOverrides[name])
        }
    }
}
