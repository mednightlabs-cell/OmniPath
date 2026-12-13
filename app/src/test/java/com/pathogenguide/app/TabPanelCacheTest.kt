package com.pathogenguide.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** v56 problem 12: Tools/Settings panel caching and nav-render decisions. */
class TabPanelCacheTest {

    @Test fun cachedCleanPanelIsReused() {
        assertEquals(TabPanelAction.REUSE, tabPanelAction(hasCachedPanel = true, dirty = false))
    }

    @Test fun missingOrDirtyPanelRebuilds() {
        assertEquals(TabPanelAction.REBUILD, tabPanelAction(hasCachedPanel = false, dirty = false))
        assertEquals(TabPanelAction.REBUILD, tabPanelAction(hasCachedPanel = true, dirty = true))
        assertEquals(TabPanelAction.REBUILD, tabPanelAction(hasCachedPanel = false, dirty = true))
    }

    @Test fun navSignatureChangesWithWhatNavShows() {
        val base = navSignature("TOOLS", 0, dark = false, palette = "teal")
        assertEquals(base, navSignature("TOOLS", 0, dark = false, palette = "teal"))
        assertNotEquals(base, navSignature("OPTIONS", 0, dark = false, palette = "teal"))
        assertNotEquals(base, navSignature("TOOLS", 2, dark = false, palette = "teal"))
        assertNotEquals(base, navSignature("TOOLS", 0, dark = true, palette = "teal"))
        assertNotEquals(base, navSignature("TOOLS", 0, dark = false, palette = "ocean"))
    }
}
