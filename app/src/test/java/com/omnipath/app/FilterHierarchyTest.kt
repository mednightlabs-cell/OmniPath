package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterHierarchyTest {

    private fun opt(id: String, count: Int, label: String = id) = FilterOption(id, label, count)

    @Test fun visibleDropsZeroOptionsButKeepsSelected() {
        val options = listOf(opt("a", 3), opt("b", 0), opt("c", 0), opt("a", 9))
        assertEquals(listOf("a"), FilterHierarchy.visible(options).map { it.id })
        // The selected option survives at zero so the current path never vanishes;
        // duplicates collapse to the first occurrence.
        val kept = FilterHierarchy.visible(options, setOf("c"))
        assertEquals(listOf("a", "c"), kept.map { it.id })
        assertEquals(3, kept.first().count)
    }

    @Test fun contextualAppliesLiveCountsAndHidesIrrelevant() {
        val universe = listOf(opt("cardio", 100), opt("resp", 90), opt("skin", 80))
        val live = mapOf("cardio" to 12, "resp" to 0) // skin missing = 0 in this context
        val shown = FilterHierarchy.contextual(universe, live, setOf("skin"))
        assertEquals(listOf("cardio" to 12, "skin" to 0), shown.map { it.id to it.count })
    }

    @Test fun withSelectedRestoresStaleSelection() {
        val options = listOf(opt("a", 1))
        assertEquals(options, FilterHierarchy.withSelected(options, "a", "A"))
        assertEquals(options, FilterHierarchy.withSelected(options, null, null))
        val restored = FilterHierarchy.withSelected(options, "gone", "Gone system")
        assertEquals(listOf("a", "gone"), restored.map { it.id })
        assertEquals(0, restored.last().count)
        assertEquals("Gone system", restored.last().label)
    }

    @Test fun windowPullsSelectedIntoView() {
        val options = (1..20).map { opt("c$it", 21 - it) }
        val plain = FilterHierarchy.window(options, limit = 12, expanded = false)
        assertEquals(12, plain.shown.size)
        assertEquals(8, plain.hiddenCount)
        assertEquals(20, plain.totalCount)

        val withSelected = FilterHierarchy.window(options, limit = 12, expanded = false, selectedId = "c18")
        assertEquals(12, withSelected.shown.size)
        assertTrue(withSelected.shown.any { it.id == "c18" })
        assertEquals(8, withSelected.hiddenCount)

        val expanded = FilterHierarchy.window(options, limit = 12, expanded = true, selectedId = "c18")
        assertEquals(20, expanded.shown.size)
        assertEquals(0, expanded.hiddenCount)
    }

    @Test fun drugClassSearchShowsAllMatchesOtherwiseWindows() {
        val options = listOf(
            opt("CLS:antibacterial", 72, "Antibacterial"),
            opt("CLS:antiviral", 42, "Antiviral"),
            opt("CLS:diuretic", 22, "Diuretic")
        ) + (1..15).map { opt("CLS:other$it", 1, "Other $it") }

        val searched = FilterHierarchy.drugClassWindow(options, "anti", expanded = false, selectedId = null)
        assertEquals(listOf("Antibacterial", "Antiviral"), searched.shown.map { it.label })
        assertEquals(0, searched.hiddenCount)

        val windowed = FilterHierarchy.drugClassWindow(options, "", expanded = false, selectedId = "CLS:other15")
        assertEquals(12, windowed.shown.size)
        assertTrue(windowed.shown.any { it.id == "CLS:other15" })
        assertEquals(options.size - 12, windowed.hiddenCount)
    }

    @Test fun facetOptionsSortSelectedThenCountThenLabel() {
        val options = listOf(opt("b", 5, "Beta"), opt("a", 5, "Alpha"), opt("z", 1, "Zeta"), opt("m", 9, "Mu"))
        val sorted = FilterHierarchy.sortedFacetOptions(options, setOf("z"))
        assertEquals(listOf("z", "m", "a", "b"), sorted.map { it.id })
    }

    @Test fun pathLabelSkipsBlankParts() {
        assertEquals(
            "Conditions › Cardiovascular › Adult",
            FilterHierarchy.pathLabel(listOf("Conditions", " Cardiovascular ", null, "", "Adult"))
        )
        assertEquals("", FilterHierarchy.pathLabel(listOf(null, " ")))
    }

    @Test fun conditionSystemsGroupIntoClinicalHeadings() {
        val systems = listOf(
            opt("skin", 10), opt("cardio", 20), opt("resp", 15), opt("nervous", 12),
            opt("female", 8), opt("renal", 9), opt("future-system", 1)
        )
        val groups = FilterHierarchy.conditionSystemGroups(systems)
        assertEquals(
            listOf("Heart, lungs & blood", "Brain, mind & head", "Kidney & reproductive", "Skin, joints & immunity", "More systems"),
            groups.map { it.label }
        )
        // Group order is fixed, not input order; members follow the curated order.
        assertEquals(listOf("cardio", "resp"), groups[0].options.map { it.id })
        assertEquals(listOf("renal", "female"), groups[2].options.map { it.id })
        assertEquals(listOf("future-system"), groups.last().options.map { it.id })
    }

    @Test fun pathogenOrderIsStableRegardlessOfCounts() {
        val options = listOf(
            opt("parasitology", 77, "Parasitology"), opt("virology", 76, "Virology"),
            opt("bacteriology", 159, "Bacteriology"), opt("mycology", 93, "Mycology"),
            opt("unknown", 2, "Unknown")
        )
        assertEquals(
            listOf("bacteriology", "virology", "mycology", "parasitology", "unknown"),
            FilterHierarchy.orderedPathogens(options).map { it.id }
        )
    }

    @Test fun organismCategoriesGroupByPathogenAndSubgroup() {
        val parents = mapOf(
            "Gb-Cocci" to "bacteriology", "Gn-Bacilli" to "bacteriology", "Atypicals" to "bacteriology",
            "envelopedRNAViruses" to "virology", "prions" to "virology",
            "protozoa_Malaria" to "parasitology", "helminths_Nematodes" to "parasitology"
        )
        val options = parents.keys.map { opt(it, 5, FilterHierarchy.organismCategoryShortLabel(it, null)) }
        val labels = mapOf("bacteriology" to "Bacteriology", "virology" to "Virology", "parasitology" to "Parasitology")

        val all = FilterHierarchy.organismCategoryGroups(options, parents, "All", labels)
        assertEquals(
            listOf(
                "Bacteriology · Gram-positive", "Bacteriology · Gram-negative", "Bacteriology · Other bacteria",
                "Virology · RNA viruses", "Virology · Prions",
                "Parasitology · Protozoa", "Parasitology · Helminths"
            ),
            all.map { it.label }
        )

        // Inside a selected pathogen group the parent is already in the path, so headings shorten.
        val bacteriaOnly = FilterHierarchy.organismCategoryGroups(
            options.filter { parents[it.id] == "bacteriology" }, parents, "bacteriology", labels
        )
        assertEquals(listOf("Gram-positive", "Gram-negative", "Other bacteria"), bacteriaOnly.map { it.label })
    }

    @Test fun organismCategoryLabelsDropGroupPrefix() {
        assertEquals("Malaria", FilterHierarchy.organismCategoryShortLabel("protozoa_Malaria", null))
        assertEquals("Filarial Nematodes", FilterHierarchy.organismCategoryShortLabel("helminths_FilarialNematodes", null))
        assertEquals("Prions", FilterHierarchy.organismCategoryShortLabel("prions", null))
        assertEquals(
            "Gram-positive Cocci",
            FilterHierarchy.organismCategoryShortLabel("Gb-Cocci", "Gram-positive Cocci")
        )
    }

    @Test fun emergencySystemRelabelledToMergedField() {
        // v56 problem 10: database label "Emergency, toxicology & trauma" shows
        // as the merged field name wherever condition systems are grouped.
        val groups = FilterHierarchy.conditionSystemGroups(
            listOf(
                opt("infectious", 227, "Infectious diseases"),
                opt(EMERGENCY_SYSTEM_ID, 173, "Emergency, toxicology & trauma")
            )
        )
        val options = groups.flatMap { it.options }
        assertEquals(EMERGENCY_FIELD_LABEL, options.first { it.id == EMERGENCY_SYSTEM_ID }.label)
        assertEquals(173, options.first { it.id == EMERGENCY_SYSTEM_ID }.count)
        assertEquals("Infectious diseases", options.first { it.id == "infectious" }.label)
    }
}
