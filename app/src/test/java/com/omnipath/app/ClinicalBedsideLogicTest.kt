package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalBedsideLogicTest {

    @Test fun metabolicAcidosisUsesWinterFormula() {
        val r = interpretBloodGas(7.20, 25.0, 10.0, 140.0, 105.0, 4.0, false) as ToolResult.Ok
        assertTrue(r.headline.contains("metabolic acidosis"))
        assertTrue(r.detail.contains("Winter expected pCO₂ 23.0 ±2"))
        assertTrue(r.detail.contains("Anion gap 25.0"))
    }

    @Test fun respiratoryAcidosisClassified() {
        val r = interpretBloodGas(7.25, 65.0, 28.0) as ToolResult.Ok
        assertTrue(r.headline.contains("respiratory acidosis"))
    }

    @Test fun invalidPhHasNamedError() {
        val r = interpretBloodGas(8.2, 40.0, 24.0) as ToolResult.Error
        assertEquals(ToolError.INVALID_PH, r.error)
    }

    @Test fun fluidPlanUses421AndDeficit() {
        val r = planFluids(25.0, 5.0, 24.0, 10.0) as ToolResult.Ok
        assertEquals("127 mL/hour initial plan", r.headline)
        assertTrue(r.detail.contains("Maintenance 65 mL/hour"))
        assertTrue(r.detail.contains("deficit replacement 52 mL/hour"))
    }

    @Test fun fluidPlanRejectsZeroWeight() {
        val r = planFluids(0.0, 5.0, 24.0, 0.0) as ToolResult.Error
        assertEquals(ToolError.NON_POSITIVE_WEIGHT, r.error)
    }
}
