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

/**
 * Typo-tolerant search fallback (v61): bounded fuzzy matching that only
 * runs when exact prefix/alias search returns nothing. Curated
 * misspellings must find their entity; look-alike pairs must not
 * cross-match; exact and short queries stay out of the fallback.
 * Needs-review only; no clinical content. CI runs this.
 */
class SearchTypoTest {

    private val index = buildSearchTokenIndex(
        listOf(
            "CON:asthma" to "asthma",
            "CON:pneumonia" to "pneumonia",
            "CON:hypertension" to "hypertension",
            "DRG:paracetamol" to "paracetamol",
            "DRG:paracetamol" to "acetaminophen",
            "DRG:salbutamol" to "salbutamol",
            "DRG:prednisone" to "prednisone",
            "DRG:prednisolone" to "prednisolone",
            "DRG:hydralazine" to "hydralazine",
            "DRG:hydroxyzine" to "hydroxyzine",
            "DRG:clonidine" to "clonidine",
            "DRG:clonazepam" to "clonazepam",
            "CON:myocardial-infarction" to "myocardial infarction",
            "CON:myocardial-infarction" to "heart attack"
        )
    )

    private fun fuzzy(vararg words: String) = fuzzySearchIds(words.toList(), index)

    @Test fun curatedMisspellingsFindTheirEntity() {
        assertEquals(listOf("CON:asthma"), fuzzy("asthama"))          // extra letter
        assertEquals(listOf("CON:pneumonia"), fuzzy("pnuemonia"))     // transposed
        assertEquals(listOf("CON:hypertension"), fuzzy("hypertention")) // missing letter
        assertEquals(listOf("DRG:paracetamol"), fuzzy("paracetemol")) // vowel swap
        assertEquals(listOf("DRG:salbutamol"), fuzzy("salbutemol"))
    }

    @Test fun lookAlikeDrugsDoNotCrossMatch() {
        // One letter short of prednisolone; prednisone is distance 3 away.
        assertEquals(listOf("DRG:prednisolone"), fuzzy("prednisolon"))
        assertEquals(listOf("DRG:hydralazine"), fuzzy("hydralazin"))
        assertEquals(listOf("DRG:clonazepam"), fuzzy("clonazepan"))
    }

    @Test fun exactQueryIsNotAFallbackResult() {
        // All-exact words belong to plain search; the fallback adds nothing.
        assertTrue(fuzzy("asthma").isEmpty())
        assertTrue(fuzzy("prednisone").isEmpty())
        assertTrue(fuzzy("heart", "attack").isEmpty())
    }

    @Test fun shortWordsNeverFuzzyMatch() {
        assertEquals(0, typoThreshold(3))
        assertTrue(fuzzy("ast").isEmpty())
        assertTrue(fuzzy("mii").isEmpty())
    }

    @Test fun multiWordQueryNeedsEveryWordOnOneEntity() {
        assertEquals(
            listOf("CON:myocardial-infarction"), fuzzy("heart", "attak")
        )
        assertTrue(fuzzy("heart", "asthama").isEmpty())
    }

    @Test fun distanceBudgetScalesWithWordLength() {
        assertEquals(1, typoThreshold(4))
        assertEquals(1, typoThreshold(6))
        assertEquals(2, typoThreshold(7))
        // Distance 2 on a 6-letter word is over budget...
        assertNull(boundedEditDistance("asthma", "astxxa", typoThreshold(6)))
        // ...but a long drug name tolerates two slips.
        assertEquals(2, boundedEditDistance("amoxycilin", "amoxicillin", 2))
        assertEquals(1, boundedEditDistance("pnuemonia", "pneumonia", 2))
    }

    @Test fun outOfBoundsQueriesReturnNothing() {
        assertTrue(fuzzySearchIds(emptyList(), index).isEmpty())
        assertTrue(
            fuzzySearchIds(listOf("a", "b", "c", "d", "e"), index).isEmpty()
        )
        assertTrue(fuzzy("zzzzzzzz").isEmpty())
    }

    @Test fun countsFollowTypoFallbackOnlyOnExactMiss() {
        // facetCounts/classCounts follow-up (Soi Fon condition on the typo
        // slice): under a typo query the counts describe the fuzzy set
        // browse() shows, not zero.
        assertEquals(
            listOf("CON:asthma"),
            typoCountsFallbackIds(listOf("asthama"), exactCount = 0, deep = false, index)
        )
        assertEquals(
            listOf("DRG:paracetamol"),
            typoCountsFallbackIds(listOf("paracetemol"), exactCount = 0, deep = false, index)
        )
        // Exact hits keep the counts exact: no fuzzy ids are mixed in.
        assertTrue(
            typoCountsFallbackIds(listOf("asthama"), exactCount = 3, deep = false, index)
                .isEmpty()
        )
        // Deep (organism-profile) search never falls back, as in count().
        assertTrue(
            typoCountsFallbackIds(listOf("asthama"), exactCount = 0, deep = true, index)
                .isEmpty()
        )
        // An exact-vocabulary word is not a typo even when filters hide
        // the hit, so its counts stay zero rather than surfacing the
        // look-alike drug's facets/classes.
        assertTrue(
            typoCountsFallbackIds(listOf("prednisone"), exactCount = 0, deep = false, index)
                .isEmpty()
        )
    }

    @Test fun resultsAreCappedAndDeterministic() {
        val many = buildSearchTokenIndex(
            (1..80).map { "DRG:drug$it" to "paracetamol$it" }
        )
        val ids = fuzzySearchIds(listOf("paracetemol"), many)
        assertTrue(ids.size <= MAX_FUZZY_RESULTS)
        assertEquals(ids, fuzzySearchIds(listOf("paracetemol"), many))
    }
}
