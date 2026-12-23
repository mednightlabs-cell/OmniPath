package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Test

class FilterGridTest {

    @Test fun columnsAreThreeNarrowFourWide() {
        assertEquals(3, FilterGrid.columnsForWidthDp(360))
        assertEquals(3, FilterGrid.columnsForWidthDp(719))
        assertEquals(4, FilterGrid.columnsForWidthDp(720))
        assertEquals(4, FilterGrid.columnsForWidthDp(1080))
    }

    @Test fun rowCountRoundsUp() {
        assertEquals(0, FilterGrid.rowCount(0, 3))
        assertEquals(1, FilterGrid.rowCount(1, 3))
        assertEquals(1, FilterGrid.rowCount(3, 3))
        assertEquals(2, FilterGrid.rowCount(4, 3))
        assertEquals(3, FilterGrid.rowCount(9, 3))
        assertEquals(4, FilterGrid.rowCount(10, 3))
        assertEquals(3, FilterGrid.rowCount(12, 4))
        assertEquals(4, FilterGrid.rowCount(13, 4))
    }

    @Test fun containerShowsExactlyThreeRowsAndShrinksBelowThat() {
        // 3 rows: 2*8 padding + 3*38 chips + 2*7 gaps = 144dp, however many follow.
        assertEquals(144, FilterGrid.containerHeightDp(9, 3))
        assertEquals(144, FilterGrid.containerHeightDp(30, 3))
        assertEquals(144, FilterGrid.containerHeightDp(13, 4))
        // Fewer options shrink to the content rows.
        assertEquals(99, FilterGrid.containerHeightDp(4, 3))
        assertEquals(54, FilterGrid.containerHeightDp(3, 3))
        assertEquals(54, FilterGrid.containerHeightDp(1, 4))
        // Empty level is just its padding.
        assertEquals(16, FilterGrid.containerHeightDp(0, 3))
    }

    @Test fun selectedScrollsOnlyWhenBelowTheThirdRow() {
        // Rows 0-2 are already visible: no scroll.
        assertEquals(0, FilterGrid.firstVisibleRowForSelected(-1, 3))
        assertEquals(0, FilterGrid.firstVisibleRowForSelected(0, 3))
        assertEquals(0, FilterGrid.firstVisibleRowForSelected(8, 3))
        // Row 3 becomes the last visible row, so the first visible row is 1.
        assertEquals(1, FilterGrid.firstVisibleRowForSelected(9, 3))
        // Row 5: first visible row 3.
        assertEquals(3, FilterGrid.firstVisibleRowForSelected(17, 3))
        // Wide grid: index 12 is row 3 of 4 columns.
        assertEquals(1, FilterGrid.firstVisibleRowForSelected(12, 4))
    }
}
