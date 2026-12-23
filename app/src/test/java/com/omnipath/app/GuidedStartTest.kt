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

class GuidedStartTest {
    @Test fun seedCountsAndOrder() {
        assertEquals(33, SuggestedSeeds.conditions.size)
        assertEquals(11, SuggestedSeeds.organisms.size)
        assertEquals(12, SuggestedSeeds.drugs.size)
        assertEquals("CON:malaria", SuggestedSeeds.conditions.first())
        assertEquals("CON:acute-rheumatic-fever", SuggestedSeeds.conditions.last())
        assertEquals(SuggestedSeeds.conditions, SuggestedSeeds.forCategory("CON"))
        assertEquals(SuggestedSeeds.organisms, SuggestedSeeds.forCategory("ORG"))
        assertEquals(SuggestedSeeds.drugs, SuggestedSeeds.forCategory("DRG"))
    }
    @Test fun exactIdMatchingOnly() {
        assertTrue(SuggestedSeeds.isSuggested("CON:sepsis"))
        assertFalse(SuggestedSeeds.isSuggested("CON:sepsis-extra"))
        assertFalse(SuggestedSeeds.isSuggested("sepsis"))
        assertFalse(SuggestedSeeds.isSuggested("CON:stroke"))
    }
    @Test fun seedIdsUnique() {
        val all = SuggestedSeeds.conditions + SuggestedSeeds.organisms + SuggestedSeeds.drugs
        assertEquals(all.size, all.toSet().size)
    }
}
