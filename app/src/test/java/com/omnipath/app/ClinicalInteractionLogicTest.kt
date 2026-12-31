package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalInteractionLogicTest {

    private val warfarin = InteractionDrug(
        id = "DRG:warfarin",
        name = "Warfarin",
        aliases = listOf("warfarin sodium", "coumarin anticoagulant"),
        classIds = listOf("CLS:anticoagulant"),
        classNames = listOf("Anticoagulant"),
        interactionText = "Avoid concurrent use with miconazole.\n" +
            "• Amiodarone increases the anticoagulant effect of warfarin; monitor INR closely.\n" +
            "Alcohol in large amounts may alter the response.",
        contraindicationText = "Contraindicated in pregnancy and in active bleeding.",
        mentionIds = listOf("DRG:amiodarone")
    )

    private val amiodarone = InteractionDrug(
        id = "DRG:amiodarone",
        name = "Amiodarone",
        aliases = listOf("amiodarone hydrochloride"),
        classIds = listOf("CLS:antiarrhythmic"),
        classNames = listOf("Antiarrhythmic"),
        interactionText = "Increases plasma concentration of many drugs. Monitor digoxin levels.",
        contraindicationText = "Avoid in severe conduction disturbance.",
        mentionIds = listOf("DRG:warfarin", "DRG:digoxin")
    )

    private val apixaban = InteractionDrug(
        id = "DRG:apixaban",
        name = "Apixaban",
        classIds = listOf("CLS:anticoagulant"),
        classNames = listOf("Anticoagulant"),
        interactionText = "Increased bleeding risk with other antithrombotic medicines.",
        contraindicationText = "Active clinically significant bleeding."
    )

    private val paracetamol = InteractionDrug(
        id = "DRG:paracetamol",
        name = "Paracetamol",
        classIds = listOf("CLS:analgesic"),
        classNames = listOf("Analgesic"),
        interactionText = "Prolonged concurrent use may enhance the effect of coumarin anticoagulants.",
        contraindicationText = "Severe hepatic impairment."
    )

    // ── sentence splitting ────────────────────────────────────────────────────

    @Test
    fun splitsBulletsAndSentences() {
        val parts = splitClinicalSentences(warfarin.interactionText)
        assertEquals(3, parts.size)
        assertEquals("Avoid concurrent use with miconazole.", parts[0])
        assertTrue(parts[1].startsWith("Amiodarone increases"))
    }

    @Test
    fun mergesShortFragmentIntoPreviousSentence() {
        val parts = splitClinicalSentences("Monitor renal function closely. Yes.")
        assertEquals(1, parts.size)
        assertEquals("Monitor renal function closely. Yes.", parts[0])
    }

    @Test
    fun blankTextGivesNoSentences() {
        assertTrue(splitClinicalSentences("   \n  ").isEmpty())
    }

    // ── search terms ──────────────────────────────────────────────────────────

    @Test
    fun searchTermsIncludeNameAliasesAndClasses() {
        val terms = searchTermsFor(warfarin)
        assertTrue(terms.contains("warfarin"))
        assertTrue(terms.contains("warfarin sodium"))
        assertTrue(terms.contains("anticoagulant"))
    }

    @Test
    fun searchTermsDropShortAndGenericWords() {
        val drug = InteractionDrug(
            id = "DRG:x", name = "Zyn", aliases = listOf("acid", "drug", "zyncillin"),
            classNames = listOf("Agent")
        )
        val terms = searchTermsFor(drug)
        assertEquals(listOf("zyncillin"), terms)
    }

    // ── word-boundary matching ────────────────────────────────────────────────

    @Test
    fun matchesWholeWordOnly() {
        assertTrue(containsTerm("monitor amiodarone levels", "amiodarone"))
        assertFalse(containsTerm("amoxapine was given", "amox"))
    }

    @Test
    fun treatsHyphenAsBoundary() {
        assertTrue(containsTerm("co-amoxiclav/clavulanate", "co-amoxiclav"))
    }

    // ── pair analysis ─────────────────────────────────────────────────────────

    @Test
    fun findsNamedSentenceInSourceText() {
        val matches = findTextMatches(warfarin, amiodarone)
        assertEquals(1, matches.size)
        assertEquals("Interactions", matches[0].heading)
        assertEquals("amiodarone", matches[0].matchedTerm)
        assertEquals("Warfarin", matches[0].fromName)
        assertEquals("Amiodarone", matches[0].toName)
        assertEquals("DRG:warfarin", matches[0].fromId)
        assertEquals("DRG:amiodarone", matches[0].toId)
    }

    @Test
    fun findsClassNameMatchInTheOtherDirection() {
        val matches = findTextMatches(paracetamol, warfarin)
        assertEquals(1, matches.size)
        assertEquals("coumarin anticoagulant", matches[0].matchedTerm)
    }

    @Test
    fun sharedClassIsDetected() {
        val shared = sharedClassesOf(warfarin, apixaban)
        assertEquals(1, shared.size)
        assertEquals("CLS:anticoagulant", shared[0].classId)
        assertEquals("Anticoagulant", shared[0].className)
    }

    @Test
    fun unrelatedDrugsShareNoClass() {
        assertTrue(sharedClassesOf(warfarin, amiodarone).isEmpty())
    }

    @Test
    fun pairCarriesProfileIds() {
        val f = analysePair(warfarin, apixaban)
        assertEquals("DRG:warfarin", f.aId)
        assertEquals("DRG:apixaban", f.bId)
        assertEquals("CLS:anticoagulant", f.sharedClasses[0].classId)
    }

    @Test
    fun pairCombinesAllThreeLayers() {
        val f = analysePair(warfarin, amiodarone)
        assertTrue(f.sharedClasses.isEmpty())
        assertEquals(1, f.textMatches.size)
        assertTrue(f.mentionLinked)
        assertFalse(f.isEmpty)
    }

    @Test
    fun emptyPairIsReportedAsEmpty() {
        val a = InteractionDrug(id = "DRG:a", name = "Alpha")
        val b = InteractionDrug(id = "DRG:b", name = "Beta")
        assertTrue(analysePair(a, b).isEmpty)
    }

    @Test
    fun selectionProducesEveryUnorderedPair() {
        val pairs = analyseSelection(listOf(warfarin, amiodarone, apixaban))
        assertEquals(3, pairs.size)
        assertEquals("Warfarin", pairs[0].aName)
        assertEquals("Amiodarone", pairs[0].bName)
        assertEquals("Apixaban", pairs[2].bName)
    }

    @Test
    fun oneDrugProducesNoPairs() {
        assertTrue(analyseSelection(listOf(warfarin)).isEmpty())
    }

    // ── coverage line ─────────────────────────────────────────────────────────

    @Test
    fun coverageLineReportsMeasuredNumbers() {
        val text = coverageLine(CoverageNumbers(934, 934, 934, 934, 339))
        assertEquals(
            "Coverage of 934 drugs: class-based checking 934, interaction text 934, " +
                "contraindication text 934, mention links 339.",
            text
        )
    }

    @Test
    fun coverageLineHandlesUnreadableDatabase() {
        assertTrue(coverageLine(CoverageNumbers(0, 0, 0, 0, 0)).startsWith("Coverage figures are unavailable"))
    }
}
