package com.omnipath.app

import com.omnipath.app.features.searchScopeTypes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * M8 task 15: the ALL search scope must include drug classes (CLS) so a
 * class name finds the class entity in plain search, without expanding
 * member drugs into the results. Narrow scopes stay single-type.
 */
class SearchScopeTest {

    @Test fun allScopeIncludesDrugClasses() {
        val types = searchScopeTypes("ALL")
        assertTrue(types.contains("CLS"))
        assertEquals(listOf("ORG", "CON", "DRG", "CLS"), types)
    }

    @Test fun narrowScopesStaySingleType() {
        assertEquals(listOf("CON"), searchScopeTypes("CON"))
        assertEquals(listOf("DRG"), searchScopeTypes("DRG"))
        assertEquals(listOf("ORG"), searchScopeTypes("ORG"))
    }
}
