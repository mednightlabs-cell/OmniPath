package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Finding 4: query normalisation must fold diacritics the same way the build
 * side does (tools/kb_common.py `norm` writes name_norm/alias_norm), so the
 * correctly-accented spelling and the ASCII spelling produce the same tokens.
 * Not run in the Phase 3 fixes pass (static only); CI runs it.
 */
class SearchNormalizeTest {

    @Test fun accentedAndAsciiSpellingsAgree() {
        assertEquals("meniere", normalizeSearchText("Ménière"))
        assertEquals(normalizeSearchText("Meniere"), normalizeSearchText("Ménière"))
        assertEquals("guillain barre", normalizeSearchText("Guillain-Barré"))
    }

    @Test fun punctuationAndCaseStillFold() {
        assertEquals("crohn s disease", normalizeSearchText("  Crohn's  Disease! "))
        assertEquals("vitamin b12", normalizeSearchText("Vitamin B12"))
    }

    @Test fun nonDecomposableScriptsNormaliseAwayLikeTheIndex() {
        assertEquals("", normalizeSearchText("التهاب"))
    }
}
