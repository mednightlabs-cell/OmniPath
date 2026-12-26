package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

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

    @Test fun omniPanelReusedOnlyWhenSameConditionRevisionAndLoaded() {
        assertEquals(
            TabPanelAction.REUSE,
            omniPanelAction(true, "CON:a", "CON:a", 3L, 3L, loaded = true)
        )
        // Local step edited since the panel rendered: revision moved on.
        assertEquals(
            TabPanelAction.REBUILD,
            omniPanelAction(true, "CON:a", "CON:a", 3L, 4L, loaded = true)
        )
        // Load abandoned by a tab switch: placeholder never rendered.
        assertEquals(
            TabPanelAction.REBUILD,
            omniPanelAction(true, "CON:a", "CON:a", 3L, 3L, loaded = false)
        )
        // Different condition selected, or no cached panel at all.
        assertEquals(
            TabPanelAction.REBUILD,
            omniPanelAction(true, "CON:a", "CON:b", 3L, 3L, loaded = true)
        )
        assertEquals(
            TabPanelAction.REBUILD,
            omniPanelAction(false, null, "CON:a", -1L, 0L, loaded = false)
        )
        // Cleared map (no condition) reuses its loaded empty state.
        assertEquals(
            TabPanelAction.REUSE,
            omniPanelAction(true, null, null, -1L, -1L, loaded = true)
        )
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
