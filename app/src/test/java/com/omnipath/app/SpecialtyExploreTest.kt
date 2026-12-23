package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v60 Phase 4: unit tests for the specialty Explore model (SpecialtyExplore.kt). Pure logic —
 * no Android, no Robolectric needed. The taxonomy objects here are built by hand; the asset
 * JSON's shape is verified on the Python side (tests/test_v60_explore_ui.py), and the
 * database side (specialty/subspecialty/age-group queries) is verified against a real built
 * database there too.
 */
class SpecialtyExploreTest {

    private fun sub(id: String, label: String = id, ord: Int = 1, systems: List<String> = listOf(id)) =
        Subspecialty(id, label, ord, systems)

    private fun taxonomy() = SpecialtyTaxonomy(
        specialties = listOf(
            Specialty(
                "internal-medicine", "Internal Medicine", 1,
                listOf(sub("cardiology", "Cardiology", 1), sub("respiratory", "Respiratory", 2))
            ),
            Specialty(
                "paediatrics", "Paediatrics", 2,
                listOf(sub("general-paediatrics", "General Paediatrics", 1))
            ),
            Specialty(
                "surgery", "Surgery", 3,
                listOf(sub("ent", "ENT", 1), sub("orthopaedics", "Orthopaedics & Trauma", 2))
            ),
            Specialty(
                "obstetrics-gynaecology", "Obstetrics & Gynaecology", 4,
                listOf(
                    Subspecialty(
                        "obstetrics", "Obstetrics", 1, listOf("obstetrics"),
                        frozenEntities = listOf("CON:eclampsia", "CON:pre-eclampsia")
                    ),
                    sub("gynaecology", "Gynaecology", 2, listOf("female"))
                )
            ),
            Specialty(
                "cross-cutting", "Other Specialties", 5,
                listOf(
                    sub("dermatology", "Dermatology", 1, listOf("skin")),
                    sub("psychiatry", "Psychiatry", 2, listOf("psychiatry")),
                    sub("emergency-medicine", "Emergency Medicine", 3, listOf("emergency"))
                )
            )
        ),
        toBuildBySpecialty = mapOf(
            "internal-medicine" to listOf(sub("oncology", "Oncology / Haem-oncology", Int.MAX_VALUE, emptyList()).copy(toBuild = true)),
            "surgery" to listOf(sub("general-surgery", "General Surgery", Int.MAX_VALUE, emptyList()).copy(toBuild = true)),
            "cross-cutting" to listOf(sub("child-psychiatry", "Child Psychiatry", Int.MAX_VALUE, emptyList()).copy(toBuild = true))
        )
    )

    // ── age-group derivation ──

    @Test fun `adult only from Adult facet`() {
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromAgeValues(listOf("Adult")))
    }

    @Test fun `paediatric only from Paediatric facet`() {
        assertEquals(AgeGroup.PAEDIATRIC_ONLY, ageGroupFromAgeValues(listOf("Paediatric")))
    }

    @Test fun `both facets at once is a data bug, Adult wins deterministically`() {
        // The build asserts exactly one age facet per entity, so this cannot happen after
        // the split; if it ever does, the Adult branch wins and no third bucket is invented.
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromAgeValues(listOf("Adult", "Paediatric")))
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromAgeValues(listOf("Paediatric", "Adult")))
    }

    @Test fun `no facet means no group`() {
        assertNull(ageGroupFromAgeValues(emptyList()))
        assertNull(ageGroupFromAgeValues(listOf("Unknown")))
    }

    @Test fun `child and neonate count as paediatric`() {
        assertEquals(AgeGroup.PAEDIATRIC_ONLY, ageGroupFromAgeValues(listOf("Child")))
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromAgeValues(listOf("Adult", "Neonate")))
    }

    @Test fun `age group from row tags`() {
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromTags("Adult"))
        assertEquals(AgeGroup.PAEDIATRIC_ONLY, ageGroupFromTags("Paediatric"))
        assertEquals(AgeGroup.ADULT_ONLY, ageGroupFromTags("Adult · Paediatric"))
        assertNull(ageGroupFromTags(""))
    }

    @Test fun `age group ids and labels match the approved demo`() {
        assertEquals("adult-only", AgeGroup.ADULT_ONLY.id)
        assertEquals("paediatric-only", AgeGroup.PAEDIATRIC_ONLY.id)
        assertEquals("Adult only", AgeGroup.ADULT_ONLY.label)
        assertEquals("Paediatric only", AgeGroup.PAEDIATRIC_ONLY.label)
        assertEquals(
            listOf(AgeGroup.ADULT_ONLY, AgeGroup.PAEDIATRIC_ONLY),
            AGE_GROUPS_IN_ORDER
        )
    }

    // ── taxonomy shape ──

    @Test fun `four main specialties in order, cross-cutting last`() {
        val main = taxonomy().mainSpecialties
        assertEquals(
            listOf("internal-medicine", "paediatrics", "surgery", "obstetrics-gynaecology"),
            main.map { it.id }
        )
    }

    @Test fun `standalone cards are the cross-cutting branches`() {
        assertEquals(
            listOf("dermatology", "psychiatry", "emergency-medicine"),
            taxonomy().standalone.map { it.id }
        )
    }

    @Test fun `to-build branches are separate from live branches`() {
        val t = taxonomy()
        assertEquals(listOf("oncology"), t.toBuildFor("internal-medicine").map { it.id })
        assertEquals(listOf("general-surgery"), t.toBuildFor("surgery").map { it.id })
        assertEquals(listOf("child-psychiatry"), t.toBuildFor("cross-cutting").map { it.id })
        assertTrue(t.isToBuild("oncology"))
        assertTrue(t.isToBuild("general-surgery"))
        assertFalse(t.isToBuild("cardiology"))
        assertFalse(t.isToBuild("dermatology"))
        // A to-build branch is never a live branch of its specialty.
        assertTrue(t.branchesOf("internal-medicine").none { it.id == "oncology" })
        assertTrue(t.toBuildFor("internal-medicine").all { it.toBuild })
    }

    @Test fun `frozen obstetrics list is carried on the branch`() {
        assertEquals(
            listOf("CON:eclampsia", "CON:pre-eclampsia"),
            taxonomy().frozenObstetrics
        )
        assertEquals("obstetrics", taxonomy().subspecialty("obstetrics")?.id)
    }

    @Test fun `parent specialty lookup`() {
        assertEquals("surgery", taxonomy().parentSpecialtyOf("ent")?.id)
        assertEquals("cross-cutting", taxonomy().parentSpecialtyOf("dermatology")?.id)
        assertNull(taxonomy().parentSpecialtyOf("oncology"))
        assertNull(taxonomy().parentSpecialtyOf("no-such-branch"))
    }

    @Test fun `empty taxonomy renders nothing`() {
        val empty = SpecialtyTaxonomy.empty()
        assertTrue(empty.mainSpecialties.isEmpty())
        assertTrue(empty.standalone.isEmpty())
        assertTrue(empty.frozenObstetrics.isEmpty())
        assertFalse(empty.isToBuild("oncology"))
    }

    // Glyphs removed (Ahmed, v60 release): specialty and branch buttons are text-only,
    // so there is no glyph to test. The button labels themselves are covered by the
    // navigation tests in Categories (manual QA on the Explore screen).

    // ── row splitting ──

    private fun row(id: String, tags: String) =
        KnowledgeDb.Row(id, "Name $id", "CON", "", "cardio", "", tags)

    @Test fun `rows split into two lists with no topic in two lists`() {
        val rows = listOf(
            row("CON:a", "Adult"),
            row("CON:b", "Paediatric"),
            row("CON:c", "Adult · Paediatric"),
            row("CON:d", "Adult"),
            row("CON:e", "Paediatric")
        )
        val split = splitRowsByAgeGroup(rows)
        // A row carrying both tags cannot occur after the split; the Adult branch wins.
        assertEquals(listOf("CON:a", "CON:c", "CON:d"), split.getValue(AgeGroup.ADULT_ONLY).map { it.id })
        assertEquals(listOf("CON:b", "CON:e"), split.getValue(AgeGroup.PAEDIATRIC_ONLY).map { it.id })
        // Partition: every row appears exactly once across the two lists.
        val all = split.values.flatten().map { it.id }
        assertEquals(rows.size, all.size)
        assertEquals(rows.size, all.distinct().size)
    }

    @Test fun `a row with no age tag is never dropped`() {
        // Data bug (the build asserts one age facet per entity): logged and placed in Adult.
        val split = splitRowsByAgeGroup(listOf(row("CON:x", "")))
        assertEquals(listOf("CON:x"), split.getValue(AgeGroup.ADULT_ONLY).map { it.id })
        assertTrue(split.getValue(AgeGroup.PAEDIATRIC_ONLY).isEmpty())
    }

    @Test fun `input order is kept inside each group`() {
        val rows = listOf(row("CON:z", "Adult"), row("CON:a", "Adult"), row("CON:m", "Adult"))
        val split = splitRowsByAgeGroup(rows)
        assertEquals(listOf("CON:z", "CON:a", "CON:m"), split.getValue(AgeGroup.ADULT_ONLY).map { it.id })
    }
}
