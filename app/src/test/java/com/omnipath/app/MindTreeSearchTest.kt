package com.omnipath.app

import com.omnipath.app.features.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Section 6C task 23: in-map search/jump pure logic — matching, ranking,
 * renderer keys/ancestors, reveal, and the Krabbe gate. No device.
 */
class MindTreeSearchTest {

    private val stages = listOf(
        MtStage(
            "dx", "Investigations", "Work-up", "",
            listOf(
                MtBranch(
                    "Blood tests", "Full blood count first", "",
                    listOf(
                        MtBranch("Ferritin", "Iron stores", ""),
                        MtBranch("CRP", "Inflammation marker; iron studies may rise too", "")
                    )
                ),
                MtBranch("Imaging", "Chest X-ray", "")
            )
        ),
        MtStage(
            "tx", "Management", "Treatment", "",
            listOf(MtBranch("Iron replacement", "Oral iron", ""))
        )
    )

    @Test fun `label prefix ranks before label contains before body`() {
        val hits = mtSearchStages("CON:example", stages, "iron")
        assertEquals(listOf("Iron replacement", "Ferritin", "CRP"), hits.map { it.label })
        assertEquals(listOf(0, 2, 2), hits.map { it.rank })
    }

    @Test fun `keys ancestors and path match the renderer refs`() {
        val hit = mtSearchStages("CON:example", stages, "ferritin").first { it.label == "Ferritin" }
        assertEquals("0:0s0", hit.key)
        assertEquals(listOf("root", "blk0", "0:0"), hit.ancestors)
        assertEquals(listOf("Work-up", "Blood tests"), hit.path)
        assertEquals(0, hit.stageIdx)
    }

    @Test fun `block matches on title and type label`() {
        val byTitle = mtSearchStages("CON:example", stages, "work-up")
        assertEquals("blk0", byTitle.first().key)
        assertEquals(listOf("root"), byTitle.first().ancestors)
        val byType = mtSearchStages("CON:example", stages, "management")
        assertEquals("blk1", byType.first().key)
    }

    @Test fun `short and blank queries match nothing`() {
        assertTrue(mtSearchStages("CON:example", stages, "i").isEmpty())
        assertTrue(mtSearchStages("CON:example", stages, "  ").isEmpty())
        assertTrue(mtSearchStages("CON:example", stages, "zzz").isEmpty())
    }

    @Test fun `matching is case and diacritic insensitive and strips markup`() {
        val marked = listOf(
            MtStage(
                "dx", "Investigations", "Work-up", "",
                listOf(MtBranch("{{Café}} review", "See ⟦DRG:iron|iron⟧ notes", ""))
            )
        )
        assertEquals(1, mtSearchStages("CON:example", marked, "CAFE").size)
        assertEquals(1, mtSearchStages("CON:example", marked, "iron").size)
    }

    @Test fun `reveal opens ancestors and hit detail without forcing hit daughters`() {
        val open = mutableSetOf<String>()
        val hit = mtSearchStages("CON:example", stages, "ferritin").first { it.label == "Ferritin" }
        mtRevealHit(open, hit)
        for (key in listOf("root", "blk0", "0:0")) {
            val f = mtFlagsOf(open, key)
            assertTrue("$key detail", f.detail)
            assertTrue("$key daughters", f.daughters)
            assertFalse("$key primed", f.primed)
        }
        val hitFlags = mtFlagsOf(open, "0:0s0")
        assertTrue(hitFlags.detail)
        assertFalse(hitFlags.daughters)
    }

    @Test fun `unsigned Krabbe vaccine warning is not findable`() {
        val krabbe = listOf(
            MtStage(
                "pat", "Assessment", "Clinical assessment", "",
                listOf(
                    MtBranch(
                        "Red flags",
                        "Rapid regression; the source also warns routine vaccines can speed progression.",
                        ""
                    )
                )
            )
        )
        assertTrue(mtSearchStages(KRABBE_ENTITY_ID, krabbe, "routine vaccines").isEmpty())
        assertTrue(mtSearchStages(KRABBE_ENTITY_ID, krabbe, "vaccines").isEmpty())
        // The rest of the lane stays findable.
        assertEquals(1, mtSearchStages(KRABBE_ENTITY_ID, krabbe, "regression").size)
    }
}
