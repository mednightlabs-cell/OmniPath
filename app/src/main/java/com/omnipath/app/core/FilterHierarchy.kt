package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import java.util.Locale

/**
 * Pure hierarchy/count logic shared by the Conditions, Organisms and Drugs browsers.
 *
 * The database layer supplies *contextual* counts: the number of results an option would show
 * under every other active constraint (the option's own level excluded, so sibling options stay
 * comparable). This file decides which of those options are offered and how they are grouped:
 *
 *  - an option is offered only when its contextual count is non-zero, except that a selected
 *    option is always retained (even at zero) so the current path can never vanish;
 *  - long levels are windowed, but a selected option outside the window is pulled into it;
 *  - condition systems and organism categories are grouped into a stable, scannable hierarchy
 *    instead of one long line.
 *
 * No Android types are used here, so the rules are covered by plain JVM tests.
 */
internal data class FilterOption(val id: String, val label: String, val count: Int)

internal data class FilterGroup(val label: String, val options: List<FilterOption>)

/** A windowed level: [shown] options on screen, [hiddenCount] more behind an expand/search action. */
internal data class FilterWindow(
    val shown: List<FilterOption>,
    val hiddenCount: Int,
    val totalCount: Int
)

internal object FilterHierarchy {

    /** Non-zero options only, plus any selected option (kept visible even when it now matches nothing). */
    fun visible(options: List<FilterOption>, selectedIds: Set<String> = emptySet()): List<FilterOption> =
        options.distinctBy { it.id }.filter { it.count > 0 || it.id in selectedIds }

    /**
     * Applies live contextual counts to a known universe of options, then drops the irrelevant
     * (zero-count, unselected) ones. Options missing from [liveCounts] count as zero.
     */
    fun contextual(
        universe: List<FilterOption>,
        liveCounts: Map<String, Int>,
        selectedIds: Set<String> = emptySet()
    ): List<FilterOption> = visible(
        universe.map { it.copy(count = liveCounts[it.id] ?: 0) },
        selectedIds
    )

    /**
     * Guarantees the selected option exists in the list (appended at zero when the universe no
     * longer contains it, e.g. a stale selection), so callers can always render the current path.
     */
    fun withSelected(
        options: List<FilterOption>,
        selectedId: String?,
        selectedLabel: String?
    ): List<FilterOption> {
        if (selectedId.isNullOrBlank() || options.any { it.id == selectedId }) return options
        return options + FilterOption(selectedId, selectedLabel?.takeIf { it.isNotBlank() } ?: selectedId, 0)
    }

    /**
     * First [limit] options unless [expanded]. A selected option beyond the window is moved into
     * it (displacing the last unselected entry) so the selection is never hidden behind "show all".
     */
    fun window(
        options: List<FilterOption>,
        limit: Int,
        expanded: Boolean,
        selectedId: String? = null
    ): FilterWindow {
        val distinct = options.distinctBy { it.id }
        if (expanded || limit <= 0 || distinct.size <= limit) {
            return FilterWindow(distinct, 0, distinct.size)
        }
        val shown = distinct.take(limit).toMutableList()
        val selected = distinct.firstOrNull { it.id == selectedId }
        if (selected != null && shown.none { it.id == selected.id }) {
            shown[shown.lastIndex] = selected
        }
        return FilterWindow(shown, distinct.size - shown.size, distinct.size)
    }

    /** Case-insensitive label/id search over already-visible options. */
    fun search(options: List<FilterOption>, query: String): List<FilterOption> {
        val needle = query.trim().lowercase(Locale.US)
        if (needle.isEmpty()) return options
        return options.filter {
            it.label.lowercase(Locale.US).contains(needle) || it.id.lowercase(Locale.US).contains(needle)
        }
    }

    /**
     * Drug-class level: searching shows every match; otherwise the level is windowed so hundreds
     * of classes are never dumped on screen at once. The selected class is always in the window.
     */
    fun drugClassWindow(
        options: List<FilterOption>,
        query: String,
        expanded: Boolean,
        selectedId: String?,
        limit: Int = 12
    ): FilterWindow {
        val matching = search(options, query)
        if (query.isNotBlank()) return FilterWindow(matching, 0, matching.size)
        return window(matching, limit, expanded, selectedId)
    }

    /** Facet options: selected first, then most results, then alphabetical — stable and scannable. */
    fun sortedFacetOptions(options: List<FilterOption>, selectedIds: Set<String>): List<FilterOption> =
        options.sortedWith(
            compareByDescending<FilterOption> { it.id in selectedIds }
                .thenByDescending { it.count }
                .thenBy { it.label.lowercase(Locale.US) }
                .thenBy { it.id }
        )

    /** "Conditions › Cardiovascular › Adult" style breadcrumb from the non-blank path parts. */
    fun pathLabel(parts: List<String?>): String =
        parts.mapNotNull { it?.trim()?.takeIf { part -> part.isNotEmpty() } }.joinToString(" › ")

    // ── Conditions: body systems in clinical groups ──

    private val conditionSystemGroups: List<Pair<String, List<String>>> = listOf(
        "Heart, lungs & blood" to listOf("cardio", "resp", "haem"),
        "Brain, mind & head" to listOf("nervous", "psychiatry", "ent", "eye", "dental"),
        "Gut, hormones & metabolism" to listOf("gi", "endocrine", "nutrition"),
        "Kidney & reproductive" to listOf("renal", "female", "male"),
        "Skin, joints & immunity" to listOf("skin", "msk", "rheum", "immune"),
        "Infection, general & emergency" to listOf("infectious", "general", "paed-general", "emergency")
    )

    /**
     * Groups condition systems under clinical headings in a fixed order. Systems the grouping
     * does not know (future data) fall into a trailing "More systems" group in input order, and
     * empty groups are omitted.
     */
    fun conditionSystemGroups(options: List<FilterOption>): List<FilterGroup> {
        // v56: the database label is "Emergency, toxicology & trauma"; the merged
        // Explore field is "Emergency & Toxicology & Trauma" everywhere it shows.
        val byId = options.distinctBy { it.id }
            .map { if (it.id == EMERGENCY_SYSTEM_ID) it.copy(label = EMERGENCY_FIELD_LABEL) else it }
            .associateBy { it.id }
        val grouped = conditionSystemGroups.mapNotNull { (label, ids) ->
            val members = ids.mapNotNull { byId[it] }
            if (members.isEmpty()) null else FilterGroup(label, members)
        }
        val known = conditionSystemGroups.flatMap { it.second }.toSet()
        val rest = options.distinctBy { it.id }.filter { it.id !in known }
        return if (rest.isEmpty()) grouped else grouped + FilterGroup("More systems", rest)
    }

    // ── Organisms: pathogen group first, then its subcategories ──

    /** Stable display order for pathogen groups, independent of live counts. */
    private val pathogenOrder = listOf("bacteriology", "virology", "mycology", "parasitology")

    fun orderedPathogens(options: List<FilterOption>): List<FilterOption> =
        options.distinctBy { it.id }.sortedWith(
            compareBy<FilterOption> {
                val index = pathogenOrder.indexOf(it.id)
                if (index >= 0) index else pathogenOrder.size
            }.thenBy { it.label.lowercase(Locale.US) }.thenBy { it.id }
        )

    /** The subcategory heading a category belongs to inside its pathogen group. */
    fun organismCategorySubgroup(categoryId: String): String = when {
        categoryId.startsWith("protozoa_") -> "Protozoa"
        categoryId.startsWith("helminths_") -> "Helminths"
        categoryId.startsWith("ectoparasites_") -> "Ectoparasites"
        categoryId.startsWith("Gb-") -> "Gram-positive"
        categoryId.startsWith("Gn-") -> "Gram-negative"
        categoryId in setOf("Mycobacteria", "Spirochetes", "Comma-shaped", "Atypicals") -> "Other bacteria"
        categoryId.contains("DNAViruses") -> "DNA viruses"
        categoryId.contains("RNAViruses") -> "RNA viruses"
        categoryId == "prions" -> "Prions"
        categoryId in setOf("Systemic", "Subcutaneous", "Cutaneous", "Superficial") -> "By tissue depth"
        categoryId.startsWith("Opportunistic") -> "Opportunistic fungi"
        else -> "Other"
    }

    private val subgroupOrder = listOf(
        "Gram-positive", "Gram-negative", "Other bacteria",
        "DNA viruses", "RNA viruses", "Prions",
        "By tissue depth", "Opportunistic fungi",
        "Protozoa", "Helminths", "Ectoparasites", "Other"
    )

    /**
     * Groups organism categories by pathogen group and subcategory. When a pathogen group is
     * selected the heading is just the subcategory ("Gram-positive"); when browsing all pathogens
     * it carries the parent ("Bacteriology · Gram-positive") so the hierarchy stays readable.
     * [parents] maps category id to pathogen-group id, as read from the database.
     */
    fun organismCategoryGroups(
        options: List<FilterOption>,
        parents: Map<String, String>,
        selectedPathogen: String?,
        pathogenLabels: Map<String, String>
    ): List<FilterGroup> {
        val byParent = options.distinctBy { it.id }.groupBy { parents[it.id] ?: "" }
        val parentIds = byParent.keys.sortedWith(
            compareBy<String> {
                val index = pathogenOrder.indexOf(it)
                if (index >= 0) index else pathogenOrder.size
            }.thenBy { pathogenLabels[it]?.lowercase(Locale.US) ?: it }
        )
        val groups = ArrayList<FilterGroup>()
        for (parent in parentIds) {
            val bySubgroup = byParent.getValue(parent).groupBy { organismCategorySubgroup(it.id) }
            val subgroups = bySubgroup.keys.sortedWith(
                compareBy<String> {
                    val index = subgroupOrder.indexOf(it)
                    if (index >= 0) index else subgroupOrder.size
                }.thenBy { it }
            )
            for (subgroup in subgroups) {
                val members = bySubgroup.getValue(subgroup)
                    .sortedWith(compareBy<FilterOption> { it.label.lowercase(Locale.US) }.thenBy { it.id })
                val heading = if (selectedPathogen.isNullOrBlank() || selectedPathogen == "All") {
                    val parentLabel = pathogenLabels[parent]?.takeIf { it.isNotBlank() }
                    if (parentLabel == null) subgroup else "$parentLabel · $subgroup"
                } else {
                    subgroup
                }
                groups.add(FilterGroup(heading, members))
            }
        }
        return groups
    }

    /**
     * Short chip label for an organism category: the curated label when one exists, otherwise the
     * id with its group prefix dropped ("protozoa_Malaria" → "Malaria" inside the Protozoa group).
     */
    fun organismCategoryShortLabel(categoryId: String, mappedLabel: String?): String {
        if (!mappedLabel.isNullOrBlank()) return mappedLabel
        val tail = categoryId.substringAfter('_', categoryId)
        val spaced = tail
            .replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
            .replace(Regex("([A-Z]+)([A-Z][a-z])"), "$1 $2")
            .replace('-', ' ')
            .trim()
        return spaced.replaceFirstChar { it.uppercase(Locale.US) }.ifBlank { categoryId }
    }
}

/**
 * Pure geometry for the main category filter container (v51): a rectangular grid of
 * equal-width chips, 3 per row (4 on wide screens), with exactly [MAX_VISIBLE_ROWS]
 * rows visible and the rest reached by scrolling up/down inside the container.
 * Rows are a fixed [CHIP_HEIGHT_DP] (the chip minimum height; compact in-grid padding
 * leaves room for two label lines), so the container height is exact rather than
 * depending on how individual labels happen to wrap. No Android types, JVM-tested.
 */
internal object FilterGrid {

    const val COLUMNS_NARROW = 3
    const val COLUMNS_WIDE = 4
    const val WIDE_MIN_WIDTH_DP = 720
    const val MAX_VISIBLE_ROWS = 3
    const val CHIP_HEIGHT_DP = 38
    const val GAP_DP = 7
    const val PADDING_DP = 8

    fun columnsForWidthDp(widthDp: Int): Int =
        if (widthDp >= WIDE_MIN_WIDTH_DP) COLUMNS_WIDE else COLUMNS_NARROW

    fun rowCount(optionCount: Int, columns: Int): Int {
        if (optionCount <= 0) return 0
        val cols = columns.coerceAtLeast(1)
        return (optionCount + cols - 1) / cols
    }

    fun visibleRowCount(optionCount: Int, columns: Int): Int =
        rowCount(optionCount, columns).coerceAtMost(MAX_VISIBLE_ROWS)

    /**
     * Container height: vertical padding plus the visible rows (capped at
     * [MAX_VISIBLE_ROWS], shrinking to the content when there are fewer options)
     * and the gaps between them. An empty level is just its padding.
     */
    fun containerHeightDp(optionCount: Int, columns: Int): Int {
        val rows = visibleRowCount(optionCount, columns)
        if (rows == 0) return PADDING_DP * 2
        return PADDING_DP * 2 + rows * CHIP_HEIGHT_DP + (rows - 1) * GAP_DP
    }

    /**
     * First row to scroll to so the selected option is visible: no scroll while it is
     * already inside the first [MAX_VISIBLE_ROWS] rows, otherwise just far enough that
     * its row becomes the last visible row (context above it stays on screen).
     */
    fun firstVisibleRowForSelected(selectedIndex: Int, columns: Int): Int {
        if (selectedIndex < 0) return 0
        val row = selectedIndex / columns.coerceAtLeast(1)
        return (row - (MAX_VISIBLE_ROWS - 1)).coerceAtLeast(0)
    }
}
