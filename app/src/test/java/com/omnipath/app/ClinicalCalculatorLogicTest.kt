package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalCalculatorLogicTest {

    @Test fun ckdEpi2021MaleRaceFree() {
        val r = egfrCkdEpi2021(60.0, 1.0, false) as ToolResult.Ok
        assertEquals("eGFR 86 mL/min/1.73 m²", r.headline)
        assertTrue(r.detail.contains("CKD-EPI 2021 race-free"))
    }

    @Test fun ckdEpi2021FemaleUsesFemaleFactor() {
        val r = egfrCkdEpi2021(60.0, 1.0, true) as ToolResult.Ok
        assertEquals("eGFR 64 mL/min/1.73 m²", r.headline)
    }

    @Test fun ckdRejectsZeroCreatinine() {
        val r = egfrCkdEpi2021(60.0, 0.0, false) as ToolResult.Error
        assertEquals(ToolError.NON_POSITIVE_CREATININE, r.error)
    }

    @Test fun qtcShowsBazettAndFridericia() {
        val r = qtcBazettFridericia(400.0, 60.0) as ToolResult.Ok
        assertEquals("QTc Bazett 400 ms · Fridericia 400 ms", r.headline)
    }

    @Test fun qtcFridericiaDiffersAtFastRate() {
        val r = qtcBazettFridericia(320.0, 120.0) as ToolResult.Ok
        assertTrue(r.headline.contains("Bazett 453"))
        assertTrue(r.headline.contains("Fridericia 403"))
    }

    @Test fun cockcroftStatesWeightChoice() {
        val r = cockcroftGault(70.0, 70.0, CgSex.MALE, 1.0, CgWeightChoice.ADJUSTED) as ToolResult.Ok
        assertEquals("CrCl 68 mL/min", r.headline)
        assertTrue(r.detail.contains("adjusted body weight"))
    }

    @Test fun sodiumCeilingCapsRequestedRise() {
        val r = sodiumCorrectionPlan(112.0, 126.0, 70.0, false, SodiumRisk.STANDARD) as ToolResult.Ok
        assertEquals("Ceiling 8.0 mmol/L in 24 h", r.headline)
        assertTrue(r.detail.contains("exceeds the standard risk ceiling"))
    }

    @Test fun highRiskSodiumCeilingIsSix() {
        val r = sodiumCorrectionPlan(112.0, 120.0, 50.0, true, SodiumRisk.HIGH) as ToolResult.Ok
        assertEquals("Ceiling 6.0 mmol/L in 24 h", r.headline)
        assertTrue(r.formula.contains("6.0 mmol/L"))
    }

    @Test fun infusionMcgKgMinReverseCheck() {
        val r = infusionPumpRate(0.1, InfusionUnit.MCG_KG_MIN, 70.0, 4000.0, 250.0) as ToolResult.Ok
        assertEquals("26.3 mL/hour", r.headline)
        assertTrue(r.detail.contains("0.10 mcg/kg/min"))
    }

    @Test fun infusionRequiresWeightForPerKgUnits() {
        val r = infusionPumpRate(0.1, InfusionUnit.MCG_KG_MIN, null, 4000.0, 250.0) as ToolResult.Error
        assertEquals(ToolError.NON_POSITIVE_WEIGHT, r.error)
    }
}
