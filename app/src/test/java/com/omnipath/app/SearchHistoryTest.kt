package com.omnipath.app

import com.omnipath.app.features.HISTORY_COLLAPSED_COUNT
import com.omnipath.app.features.historyHasMore
import com.omnipath.app.features.removeHistoryEntry
import com.omnipath.app.features.visibleHistory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 6C task 19: search-history management. Collapsed view shows the first
 * [HISTORY_COLLAPSED_COUNT] entries, expanded shows all stored entries, and
 * a single entry can be removed without clearing the whole history.
 */
class SearchHistoryTest {

    private fun history(n: Int) = (1..n).map { "search $it" }

    @Test fun collapsedShowsFirstTwelve() {
        assertEquals(history(12), visibleHistory(history(50), expanded = false))
        assertEquals(history(5), visibleHistory(history(5), expanded = false))
        assertEquals(emptyList<String>(), visibleHistory(emptyList(), expanded = false))
    }

    @Test fun expandedShowsAllStored() {
        assertEquals(history(50), visibleHistory(history(50), expanded = true))
    }

    @Test fun hasMoreOnlyBeyondCollapsedCount() {
        assertFalse(historyHasMore(history(HISTORY_COLLAPSED_COUNT)))
        assertTrue(historyHasMore(history(HISTORY_COLLAPSED_COUNT + 1)))
        assertFalse(historyHasMore(emptyList()))
    }

    @Test fun removeSingleEntryCaseInsensitive() {
        val h = mutableListOf("Sepsis", "asthma", "SEPSIS care")
        assertTrue(removeHistoryEntry(h, "sepsis"))
        assertEquals(listOf("asthma", "SEPSIS care"), h)
        assertFalse(removeHistoryEntry(h, "missing"))
        assertEquals(listOf("asthma", "SEPSIS care"), h)
    }
}
