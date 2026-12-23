package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalScoreMetaTest {

    @Test fun news2BandEdgesAndNeighbours() {
        val b = scoreMetaFor("NEWS2", "").bands
        assertEquals("Routine monitoring", bandForValue(b, 0.0)!!.label)
        assertEquals("Low clinical risk", bandForValue(b, 1.0)!!.label)
        assertEquals("Low clinical risk", bandForValue(b, 4.0)!!.label)
        assertEquals("Medium clinical risk", bandForValue(b, 5.0)!!.label)
        assertEquals("Medium clinical risk", bandForValue(b, 6.0)!!.label)
        assertEquals("High clinical risk", bandForValue(b, 7.0)!!.label)
        assertEquals("High clinical risk", bandForValue(b, 8.0)!!.label)
    }

    @Test fun qsofaBandEdgesAndNeighbours() {
        val b = scoreMetaFor("qSOFA", "").bands
        assertEquals("Lower score", bandForValue(b, 0.0)!!.label)
        assertEquals("Lower score", bandForValue(b, 1.0)!!.label)
        assertEquals("Higher risk", bandForValue(b, 2.0)!!.label)
        assertEquals("Higher risk", bandForValue(b, 3.0)!!.label)
    }

    @Test fun mewsBandEdgesAndNeighbours() {
        val b = scoreMetaFor("MEWS", "").bands
        assertEquals("Low", bandForValue(b, 0.0)!!.label)
        assertEquals("Low", bandForValue(b, 2.0)!!.label)
        assertEquals("Raised", bandForValue(b, 3.0)!!.label)
        assertEquals("Raised", bandForValue(b, 4.0)!!.label)
        assertEquals("High risk", bandForValue(b, 5.0)!!.label)
        assertEquals("High risk", bandForValue(b, 6.0)!!.label)
    }

    @Test fun percBandEdgesAndNeighbours() {
        val b = scoreMetaFor("PERC rule", "").bands
        assertEquals("PERC negative", bandForValue(b, 0.0)!!.label)
        assertEquals("PERC positive", bandForValue(b, 1.0)!!.label)
        assertEquals("PERC positive", bandForValue(b, 2.0)!!.label)
    }

    @Test fun fallbackMetaGivesEveryScoreProvenanceAndCaution() {
        val m = scoreMetaFor("Some uncommon score", "Use local protocol.")
        assertTrue(m.provenance.contains("offline OmniPath score library"))
        assertEquals("Use local protocol.", m.doNotUseWhen.first())
        assertTrue(m.asText().contains("Provenance:"))
    }
}
