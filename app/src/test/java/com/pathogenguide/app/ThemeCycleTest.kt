package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThemeCycleTest {

    @Test fun cyclesPresetsInOrderAndWraps() {
        val ids = listOf("teal", "ocean", "violet")
        assertEquals("ocean", nextThemePresetId(ids, "teal"))
        assertEquals("violet", nextThemePresetId(ids, "ocean"))
        assertEquals("teal", nextThemePresetId(ids, "violet"))
    }

    @Test fun unknownPresetRestartsAtFirstAndEmptyListIsNull() {
        assertEquals("teal", nextThemePresetId(listOf("teal", "ocean"), "missing"))
        assertNull(nextThemePresetId(emptyList(), "teal"))
    }
}
