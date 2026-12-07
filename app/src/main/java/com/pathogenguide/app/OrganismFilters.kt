package com.pathogenguide.app

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Html
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.content.res.ColorStateList
import android.view.MotionEvent
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileOutputStream
import java.util.ArrayDeque
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

// Organism category chips, facet filters, suggestions and option counts.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.renderOrganismSections() {
    categoryRow.removeAllViews()
    val db = knowledge()
    val live = KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters())
    val unfiltered = KnowledgeDb.BrowseSpec(listOf("ORG"), "")
    val pathogenGroup = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    pathogenGroup.addView(categoryLabelView("PATHOGEN"))
    val typeChips = mutableListOf<View>()
    // v32: the main groups never disappear. The PATHOGEN and CATEGORY chips are the navigation
    // skeleton of the organism browser, so their full universe stays on screen no matter which
    // subtype or facet filter is active — selecting the Atypicals category, for example, keeps
    // Virology and Mycology visible with a zero count. Only the counts follow the live filters
    // (facetCounts already excludes its own kind, so every chip shows what choosing it would add).
    val knownTypes = db?.facetCounts(unfiltered, "pathogenType").orEmpty().keys
    val perType = db?.facetCounts(live, "pathogenType").orEmpty()
    val allCount = db?.count(live.copy(filters = live.filters - "pathogenType")) ?: organismCount
    val types = listOf("All") + (typeLabels.keys + knownTypes).distinct()
    types.forEach { type ->
        val count = if (type == "All") allCount else perType[type] ?: 0
        val label = if (type == "All") "All pathogens" else typeLabels[type] ?: prettyType(type)
        typeChips.add(categoryChip("$label  $count", type == pathogenType) {
            pathogenType = type
            if (category != "All") {
                val inNew = db?.facetCounts(KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters()), "category").orEmpty()
                if ((inNew[category] ?: 0) == 0) category = "All"
            }
            renderHome(false)
        })
    }
    pathogenGroup.addView(chipFlow(typeChips))
    categoryRow.addView(pathogenGroup)

    val catGroup = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(10), 0, 0) }
    catGroup.addView(categoryLabelView("CATEGORY"))
    val catChips = mutableListOf<View>()
    val knownCategories = db?.facetCounts(unfiltered, "category").orEmpty().keys
    val catCounts = db?.facetCounts(live, "category").orEmpty()
    val categories = listOf("All") + (knownCategories + catCounts.keys + category).filter { it != "All" }.distinct().sortedBy { categoryLabel(it) }
    categories.forEach { value ->
        val label = if (value == "All") "All categories" else "${categoryLabel(value)}  ${catCounts[value] ?: 0}"
        catChips.add(categoryChip(label, value == category) {
            category = value
            renderHome(false)
        })
    }
    catGroup.addView(chipFlow(catChips))
    categoryRow.addView(catGroup)
}

internal fun MainActivity.renderOrganismFilters(restoreOptionFocus: Boolean = false) {
    filterBar.removeAllViews()

    val gen = filterGen
    val liveSpec = KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters())
    val db = knowledge()
    filterDataJob = lifecycleScope.launch {
        // Only filter groups that still have at least one option leading to results (or a selection) are offered.
        val visibleTypes = withContext(Dispatchers.IO) {
            filterTypes.filter { t ->
                selectedFilters[t].orEmpty().isNotEmpty() || db?.facetCounts(liveSpec, t).orEmpty().values.any { it > 0 }
            }
        }
        if (gen != filterGen) return@launch
        if (filterType != null && filterType !in visibleTypes) filterType = null

        val head = LinearLayout(this@renderOrganismFilters).apply { gravity = Gravity.CENTER_VERTICAL }
        val headText = LinearLayout(this@renderOrganismFilters).apply { orientation = LinearLayout.VERTICAL }
        headText.addView(eyebrow("OPTIONAL"))
        headText.addView(TextView(this@renderOrganismFilters).apply {
            text = "Refine results"
            textSize = ts(TypeScale.SP_ITEM_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(5), 0, 0)
        })
        head.addView(headText, LinearLayout.LayoutParams(0, -2, 1f))
        head.addView(textButton("Clear all") {
            pathogenType = "All"
            category = "All"
            selectedFilters.clear()
            filterType = null
            filterQuery = ""
            renderHome(false)
        })
        filterBar.addView(head)

        val actions = wrapRow().apply { setPadding(0, dp(10), 0, dp(8)) }
        actions.addView(smallButton("Expand") { filterType = visibleTypes.firstOrNull(); filterQuery = ""; renderFilters() })
        actions.addView(smallButton("Collapse") { filterType = null; filterQuery = ""; renderFilters() })
        actions.addView(smallButton("Top") { homeScroll.scrollToPosition(0) })
        filterBar.addView(actions)

        val types = FlowLayout(this@renderOrganismFilters).apply {
            horizontalGap = dp(7)
            verticalGap = dp(6)
        }
        visibleTypes.forEach { type ->
            val count = selectedFilters[type]?.size ?: 0
            val title = buildString {
                append(filterLabels[type])
                if (count > 0) append("  $count")
            }
            types.addView(filterTypeButton(title, filterType == type) {
                filterType = if (filterType == type) null else type
                filterQuery = ""
                renderFilters()
            })
        }
        filterBar.addView(types)

        val active = filterType ?: return@launch
        val counts = withContext(Dispatchers.IO) { optionCounts(active) }
        val groups = withContext(Dispatchers.IO) { filterOptions(active) }
        if (gen != filterGen || filterType != active) return@launch
        val panel = LinearLayout(this@renderOrganismFilters).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(surfaceSoft(), lineColor(), 14)
        }
        val panelHead = LinearLayout(this@renderOrganismFilters).apply { gravity = Gravity.CENTER_VERTICAL }
        val panelTitle = LinearLayout(this@renderOrganismFilters).apply { orientation = LinearLayout.VERTICAL }
        panelTitle.addView(eyebrow("OPTIONS"))
        panelTitle.addView(TextView(this@renderOrganismFilters).apply {
            text = filterLabels[active]
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(3), 0, 0)
        })
        panelHead.addView(panelTitle, LinearLayout.LayoutParams(0, -2, 1f))
        panelHead.addView(textButton("Close") { filterType = null; filterQuery = ""; renderFilters() })
        panel.addView(panelHead)
        panel.addView(filterHint())

        val optionSearch = filterSearchBox("Search ${filterLabels[active]} options\u2026", { filterQuery }, { filterQuery = it }).apply {
            tag = "organism-option-search"
        }
        panel.addView(optionSearch, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10); bottomMargin = dp(8) })

        // No inner height-capped scroller: every option is laid out in full and the page itself scrolls.
        val optionBox = LinearLayout(this@renderOrganismFilters).apply { orientation = LinearLayout.VERTICAL }
        if (groups.isNotEmpty()) {
            val needle = filterQuery.trim().lowercase(Locale.US)
            var groupCount = 0
            groups.forEach { group ->
                val visibleOptions = group.second
                    .filter { (counts[it.first] ?: 0) > 0 || selectedFilters[active]?.contains(it.first) == true }
                    .filter { needle.isBlank() || "${it.first} ${it.second}".lowercase(Locale.US).contains(needle) }
                if (visibleOptions.isNotEmpty()) {
                    groupCount++
                    optionBox.addView(TextView(this@renderOrganismFilters).apply {
                        text = group.first.uppercase(Locale.US)
                        textSize = ts(TypeScale.SP_CAPTION)
                        setTypeface(typeface, Typeface.BOLD)
                        letterSpacing = 0.10f
                        setTextColor(muted())
                        setPadding(dp(2), if (groupCount == 1) dp(3) else dp(13), dp(2), dp(7))
                    })
                    val flow = FlowLayout(this@renderOrganismFilters).apply {
                        horizontalGap = dp(6)
                        verticalGap = dp(6)
                    }
                    visibleOptions.forEach { option ->
                        val id = option.first
                        val optionLabel = option.second
                        val selected = selectedFilters[active]?.contains(id) == true
                        val count = counts[id] ?: 0
                        flow.addView(filterOptionButton(optionLabel, count, selected) {
                            val set = selectedFilters.getOrPut(active) { linkedSetOf() }
                            if (!set.add(id)) set.remove(id)
                            if (set.isEmpty()) selectedFilters.remove(active)
                            renderHome(false)
                        })
                    }
                    optionBox.addView(flow)
                }
            }
            if (optionBox.childCount == 0) optionBox.addView(noTags("No options match your specific search."))
        } else {
            optionBox.addView(noTags("No options are available for this filter."))
        }
        panel.addView(optionBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
        filterBar.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        if (restoreOptionFocus) panel.post {
            val search = panel.findViewWithTag<EditText>("organism-option-search")
            search?.requestFocus()
            search?.setSelection(search.text.length)
        }
    }
}

internal fun MainActivity.renderActiveFilters() {
    activeFiltersRow.removeAllViews()
    if (mainCat != "ORG") { renderKbActive(); return }
    val active = mutableListOf<Pair<String, () -> Unit>>()
    selectedFilters.forEach { (type, values) ->
        values.forEach { value ->
            active += (labelFor(value) to {
                selectedFilters[type]?.remove(value)
                if (selectedFilters[type].isNullOrEmpty()) selectedFilters.remove(type)
                renderHome(false)
            })
        }
    }
    active.forEach { (label, action) ->
        activeFiltersRow.addView(activeFilter(label, action))
    }
}

/** The category/type chips and facet selections as database filters. */
internal fun MainActivity.organismFilters(): Map<String, Set<String>> {
    val filters = LinkedHashMap<String, Set<String>>()
    if (pathogenType != "All") filters["pathogenType"] = setOf(pathogenType)
    if (category != "All") filters["category"] = setOf(category)
    selectedFilters.forEach { (type, values) -> if (values.isNotEmpty()) filters[type] = values.toSet() }
    return filters
}

/** Options of one organism filter, grouped as in the vocabulary file, limited to values that occur in the data. */
internal fun MainActivity.filterOptions(type: String): List<Pair<String, List<Pair<String, String>>>> {
    val present = knowledge()?.facetValues("ORG", type)?.map { it.id }?.toSet().orEmpty()
    val groups = vocab.optJSONObject("facets")?.optJSONObject(type)?.optJSONArray("groups") ?: return emptyList()
    val result = mutableListOf<Pair<String, List<Pair<String, String>>>>()
    for (i in 0 until groups.length()) {
        val group = groups.optJSONObject(i) ?: continue
        val options = group.optJSONArray("options") ?: continue
        val visible = ArrayList<Pair<String, String>>(options.length())
        for (j in 0 until options.length()) {
            val option = options.optJSONObject(j) ?: continue
            val id = option.optString("id")
            if (id in present) visible.add(id to option.optString("label").ifBlank { labelFor(id) })
        }
        if (visible.isNotEmpty()) result.add(group.optString("group") to visible)
    }
    return result
}

/** How many organisms each option of [type] would show given the search text and every other active filter. */
internal fun MainActivity.optionCounts(type: String): Map<String, Int> =
    knowledge()?.facetCounts(KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters()), type).orEmpty()

internal fun MainActivity.labelFor(id: String): String = vocab.optJSONObject("labels")?.optString(id, id) ?: id

internal fun MainActivity.categoryLabel(id: String): String = categoryLabels[id]
    ?: id.replace(Regex("([a-z])([A-Z])"), "$1 $2").replace(Regex("[_-]+"), " ").replace(Regex("\\b\\w")) { it.value.uppercase(Locale.US) }

internal fun MainActivity.prettyType(value: String): String = value.replaceFirstChar { it.uppercase(Locale.US) }

internal fun MainActivity.pretty(value: String): String = value.replace(Regex("([a-z])([A-Z])"), "$1 $2").replace('_', ' ').replaceFirstChar { it.uppercase(Locale.US) }
