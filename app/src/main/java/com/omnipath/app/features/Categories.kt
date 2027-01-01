package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*
import com.omnipath.app.R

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
import androidx.core.content.ContextCompat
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

// Main categories, per-category sections and filters, and the result cards.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

/**
 * Card density follows "cards per row". Text size is never shrunk; instead the card carries
 * less text as it gets narrower (1 per row = full, 2 = short, 3 = name + type only).
 */
private class CardDensity(val perRow: Int) {
    val compact = perRow >= 3
    val medium = perRow == 2
    val padH = if (compact) 12 else if (medium) 16 else 21
    val padV = if (compact) 11 else if (medium) 15 else 19
    fun minHeightDp(fullHeight: Int) = if (compact) 108 else if (medium) 162 else fullHeight
}

/** The tappable outer card shared by the organism and the condition/drug result lists. */
private fun MainActivity.resultCardShell(d: CardDensity, fullHeightDp: Int, accentC: Int, selected: Boolean, openId: String) =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        minimumHeight = dp(d.minHeightDp(fullHeightDp))
        setPadding(dp(d.padH), dp(d.padV), dp(d.padH - 2), dp(d.padV))
        background = rounded(if (selected) blend(cardBg(), accentC, 0.06f) else cardBg(), if (selected) accentC else lineColor(), 19, if (selected) 2 else 1)
        elevation = dp(2).toFloat()
        isClickable = true
        isFocusable = true
        foreground = selectableOverlay()
        setOnClickListener { openEntity(openId) }
    }

/**
 * Card header, top to bottom: one top row carrying the paediatric/adult tag on the
 * left (conditions only, v56 problem 11) with the compare (+) and bookmark (star)
 * icons on the right, then the category eyebrow and the title below them — so the
 * title always gets the card's full width and never competes with the icons.
 */
private fun MainActivity.addCardHeader(card: LinearLayout, d: CardDensity, id: String, eyebrowText: String, name: String, accentC: Int, selected: Boolean, ageTag: String? = null) {
    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    if (!ageTag.isNullOrBlank()) {
        actions.addView(badge(ageTag, false))
    }
    actions.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
    actions.addView(iconAction(if (selected) "✓" else "+", accentC, selected, if (selected) "Remove from comparison" else "Add to comparison") {
        if (toggleCompare(id)) onSelectionChanged()
    })
    actions.addView(iconAction(if (bookmarks.contains(id)) "★" else "☆", accent(), bookmarks.contains(id), if (bookmarks.contains(id)) "Remove bookmark" else "Save bookmark") {
        toggleBookmark(id)
    }, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginStart = dp(6) })
    card.addView(actions, LinearLayout.LayoutParams(-1, -2))

    card.addView(eyebrow(eyebrowText).apply { setTextColor(accentC) },
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    card.addView(TextView(this).apply {
        text = name
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setLineSpacing(0f, 1.12f)
        setPadding(0, dp(4), 0, 0)
        if (d.compact) { maxLines = 4; ellipsize = android.text.TextUtils.TruncateAt.END }
    }, LinearLayout.LayoutParams(-1, -2))
}

private fun MainActivity.cardSummary(text: String, medium: Boolean) = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_BODY_MD)
    maxLines = if (medium) 2 else 4
    ellipsize = android.text.TextUtils.TruncateAt.END
    setTextColor(muted())
    setLineSpacing(0f, 1.25f)
    setPadding(0, dp(11), 0, dp(9))
}

private fun MainActivity.openProfileLink(color: Int) = TextView(this).apply {
    text = "Open profile →"
    textSize = ts(TypeScale.SP_BODY_SM)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(color)
    setPadding(0, dp(12), 0, 0)
}

internal fun MainActivity.organismCard(o: JSONObject): View {
    val id = o.optString("id")
    val d = CardDensity(homeSpan())
    val selected = selectedCompare.contains(id)
    val accentC = typeColor("ORG")
    val card = resultCardShell(d, 214, accentC, selected, "ORG:$id")
    addCardHeader(card, d, id, id, o.optString("name"), accentC, selected)

    val badgeRow = wrapRow().apply { setPadding(0, dp(8), 0, 0) }
    if (showSuggestedBadge("ORG:$id")) badgeRow.addView(badge("Suggested starting point", false))
    badgeRow.addView(badge(typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType")), false))
    if (d.perRow == 1) {
        badgeRow.addView(badge(categoryLabel(o.optString("category")), true), LinearLayout.LayoutParams(-2, dp(30)).apply { marginStart = dp(6) })
    }
    card.addView(badgeRow)

    if (!d.compact) {
        card.addView(cardSummary(o.optString("description").ifBlank { "Review ${o.optString("name")}, including epidemiology and transmission." }, d.medium))
        val tagList = wrapRow().apply { gravity = Gravity.BOTTOM }
        val transmissions = o.optJSONObject("facetLabels")?.optJSONArray("transmission")
        if (transmissions != null) for (i in 0 until min(if (d.medium) 1 else 2, transmissions.length())) tagList.addView(tag(transmissions.optString(i)))
        card.addView(tagList, LinearLayout.LayoutParams(-1, -2))
        if (d.perRow == 1) card.addView(openProfileLink(accentC))
    }
    return card
}

// ── main category buttons ──
internal fun MainActivity.mainCatColor(cat: String): Int = when (cat) {
    "CON" -> primary()
    "ORG" -> typeColor("ORG")
    "DRG" -> typeColor("DRG")
    else -> accent()
}

internal fun MainActivity.catAccent(): Int = mainCatColor(mainCat)

internal fun MainActivity.onColor(c: Int): Int = if (lum(c) > 0.6f) onPrimaryAlt() else Color.WHITE

internal fun MainActivity.mainCatButton(cat: String, label: String, count: Int): View {
    val selected = mainCat == cat
    val base = mainCatColor(cat)
    val fill = if (selected) base else blend(base, bg(), 0.38f)
    val sb = android.text.SpannableStringBuilder()
    sb.append(label)
    sb.setSpan(android.text.style.StyleSpan(Typeface.BOLD), 0, label.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.setSpan(android.text.style.RelativeSizeSpan(1.18f), 0, label.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.append("\n")
    val countStart = sb.length
    sb.append("$count entries")
    sb.setSpan(android.text.style.RelativeSizeSpan(0.82f), countStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    return TextView(this).apply {
        text = sb
        textSize = ts(TypeScale.SP_BODY_MD)
        gravity = Gravity.CENTER
        setTextColor(onColor(fill))
        setLineSpacing(0f, 1.1f)
        setPadding(dp(9), dp(10), dp(9), dp(10))
        minHeight = dp(62)
        background = roundedBtn(fill, if (selected) fg() else blend(lineColor(), base, 0.35f), 17, if (selected) 2 else 1)
        elevation = if (selected) dp(6).toFloat() else dp(1).toFloat()
        isClickable = true
        foreground = selectableOverlay()
        setOnClickListener { selectMainCategory(cat) }
    }
}

internal fun MainActivity.renderMainCategories() {
    mainCatRow.removeAllViews()
    val counts = knowledge()?.counts() ?: emptyMap()
    val con = counts["CON"] ?: 0
    val drg = counts["DRG"] ?: 0
    val buttons = listOf(
        mainCatButton("CON", "Conditions", con),
        mainCatButton("ORG", "Organisms", organismCount),
        mainCatButton("DRG", "Drugs", drg)
    )
    val perRow = if (buttonsPerRow in 1..4) buttonsPerRow else 3
    buttons.chunked(perRow).forEach { chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
        chunk.forEachIndexed { i, b ->
            row.addView(b, LinearLayout.LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(8) })
        }
        for (x in chunk.size until perRow) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(8) })
        mainCatRow.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }
}

internal fun MainActivity.selectMainCategory(cat: String) {
    if (mainCat == cat) return
    mainCat = cat
    kbFilterKind = null
    kbFilterQuery = ""
    kbShowAll = false
    getPreferences(0).edit().putString("mainCat", mainCat).apply()
    renderHome(false)
}

internal fun MainActivity.applyCategoryTexts() {
    val counts = knowledge()?.counts() ?: emptyMap()
    when (mainCat) {
        "DRG" -> {
            heroEyebrow?.text = "DRUGS · ${counts["DRG"] ?: 0} ENTRIES · BNF / BNFC EXTRACTS"
            heroTitle?.text = "Browse drugs."
            heroSub?.text = "Suggested starting points first."
            resultTitle?.text = "Drugs"
        }
        "ORG" -> {
            heroEyebrow?.text = "ORGANISMS · $organismCount ENTRIES · VIRUSES, BACTERIA, FUNGI, PARASITES"
            heroTitle?.text = "Browse organisms."
            heroSub?.text = "Suggested starting points first."
            resultTitle?.text = "Organisms"
        }
        else -> {
            heroEyebrow?.text = "CONDITIONS · ${counts["CON"] ?: 0} ENTRIES · ADULT & PAEDIATRIC"
            heroTitle?.text = "Browse conditions."
            heroSub?.text = "Suggested starting points first."
            resultTitle?.text = "Conditions"
        }
    }
}

// ── sections that depend on the selected category ──
internal fun MainActivity.renderCategories() {
    chipDataJob?.cancel()
    chipGen++
    when (mainCat) {
        "CON" -> renderConditionSections()
        "DRG" -> renderDrugSections()
        else -> renderOrganismSections()
    }
}

/**
 * Hierarchy levels are always a scannable equal-width grid — never one long horizontally
 * scrolling line, which hid the selected option off-screen: 3 options per row, 4 on
 * wide screens (see [FilterGrid]).
 */
internal fun MainActivity.hierarchyColumns(): Int =
    FilterGrid.columnsForWidthDp(resources.configuration.screenWidthDp)

internal fun MainActivity.hierarchyGrid(chips: List<View>): View = slidingOptions(chips)

/**
 * Vertical scroller for the filter grid that keeps the page (the home RecyclerView)
 * from stealing the gesture: parents are told not to intercept from ACTION_DOWN, and
 * interception is handed back as soon as a move would scroll past the container's
 * edge (or the content fits and cannot scroll at all), so the page can still scroll
 * from inside the container once its own content is exhausted.
 */
private class FilterGridScrollView(context: Context) : ScrollView(context) {
    private var lastY = 0f

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        track(event)
        return super.onInterceptTouchEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        track(event)
        return super.onTouchEvent(event)
    }

    private fun track(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastY = event.y
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = event.y - lastY
                lastY = event.y
                if (dy != 0f) {
                    // Finger moving up (dy < 0) scrolls the content down, and vice versa.
                    val direction = if (dy < 0f) 1 else -1
                    parent?.requestDisallowInterceptTouchEvent(canScrollVertically(direction))
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                parent?.requestDisallowInterceptTouchEvent(false)
        }
    }
}

/**
 * v51 main category filter container: a rectangular rounded box holding an equal-width
 * grid of chips (3 per row, 4 on wide screens) with exactly three rows visible; further
 * options are reached by swiping/scrolling up-down inside the box, and the box shrinks
 * to its content when a level has fewer than three rows. Only related non-zero options
 * are supplied by callers; the selected path remains pinned above in pathBar(), so
 * levels never list everything at once. Geometry lives in [FilterGrid].
 */
internal fun MainActivity.slidingOptions(chips: List<View>): View {
    val columns = hierarchyColumns()
    val grid = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(FilterGrid.PADDING_DP), dp(FilterGrid.PADDING_DP), dp(FilterGrid.PADDING_DP), dp(FilterGrid.PADDING_DP))
    }
    chips.chunked(columns).forEachIndexed { rowIndex, chunk ->
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
        }
        chunk.forEachIndexed { index, chip ->
            // Compact in-grid chip: narrower padding so long labels (drug classes)
            // get the cell width, wrapping to at most two lines before ellipsising.
            // Chips elsewhere (pathBar etc.) keep their original padding.
            (chip as? TextView)?.apply {
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(dp(6), dp(3), dp(6), dp(3))
            }
            row.addView(chip, LinearLayout.LayoutParams(0, dp(FilterGrid.CHIP_HEIGHT_DP), 1f).apply {
                if (index > 0) marginStart = dp(FilterGrid.GAP_DP)
            })
        }
        // Keep the last row's cells the same width as every other row.
        for (k in chunk.size until columns) {
            row.addView(View(this), LinearLayout.LayoutParams(0, dp(FilterGrid.CHIP_HEIGHT_DP), 1f).apply {
                marginStart = dp(FilterGrid.GAP_DP)
            })
        }
        grid.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
            if (rowIndex > 0) topMargin = dp(FilterGrid.GAP_DP)
        })
    }
    val scrollable = FilterGrid.rowCount(chips.size, columns) > FilterGrid.MAX_VISIBLE_ROWS
    val scroll = FilterGridScrollView(this).apply {
        isVerticalScrollBarEnabled = true
        // A persistent thumb is the hint that more options sit below the third row.
        isScrollbarFadingEnabled = !scrollable
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        isNestedScrollingEnabled = true
        background = rounded(surfaceSoft(), lineColor(), 14)
        addView(grid, ViewGroup.LayoutParams(-1, -2))
        // Sum the same dp() components the grid is built from, so truncation in dp()
        // cannot clip the third row or reveal a sliver of the fourth.
        val visibleRows = FilterGrid.visibleRowCount(chips.size, columns)
        val heightPx = if (visibleRows == 0) {
            dp(FilterGrid.PADDING_DP) * 2
        } else {
            dp(FilterGrid.PADDING_DP) * 2 + visibleRows * dp(FilterGrid.CHIP_HEIGHT_DP) +
                (visibleRows - 1) * dp(FilterGrid.GAP_DP)
        }
        layoutParams = LinearLayout.LayoutParams(-1, heightPx)
    }
    // Keep the selected option visible after a level change/rebuild.
    val selectedIndex = chips.indexOfFirst { it.isSelected }
    val firstVisibleRow = FilterGrid.firstVisibleRowForSelected(selectedIndex, columns)
    if (firstVisibleRow > 0) {
        val offsetPx = dp(FilterGrid.PADDING_DP) +
            firstVisibleRow * (dp(FilterGrid.CHIP_HEIGHT_DP) + dp(FilterGrid.GAP_DP))
        scroll.post { scroll.scrollTo(0, offsetPx) }
    }
    return scroll
}

internal fun MainActivity.sectionChips(label: String, chips: List<View>): View {
    val group = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(12), 0, 0)
    }
    group.addView(categoryLabelView(label))
    group.addView(slidingOptions(chips))
    return group
}

/** Sub-heading inside a hierarchy level (e.g. a clinical system group). */
internal fun MainActivity.hierarchyGroupHeading(text: String): View = TextView(this).apply {
    this.text = text.uppercase(Locale.US)
    textSize = ts(TypeScale.SP_CAPTION)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.08f
    setTextColor(muted())
    setPadding(dp(2), dp(10), dp(2), dp(6))
}

/** One breadcrumb segment of the selected hierarchy path; tapping it returns to that level. */
internal class PathSegment(val label: String, val selected: Boolean, val action: () -> Unit)

/**
 * The selected hierarchy path, pinned at the top of the browse section so the current
 * system/class/pathogen choice is always visible even when its group is further down the grid.
 * Segments are tappable to step back up the hierarchy.
 */
internal fun MainActivity.pathBar(segments: List<PathSegment>, clearAction: (() -> Unit)? = null): View {
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(10), dp(12), dp(8))
        background = rounded(surfaceSoft(), lineColor(), 14)
    }
    val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    head.addView(eyebrow("SELECTED PATH"), LinearLayout.LayoutParams(0, -2, 1f))
    if (clearAction != null) head.addView(textButton("Clear path") { clearAction() })
    bar.addView(head)
    val flow = FlowLayout(this).apply {
        horizontalGap = dp(6)
        verticalGap = dp(6)
        setPadding(0, dp(6), 0, dp(2))
    }
    segments.forEachIndexed { index, segment ->
        if (index > 0) {
            flow.addView(TextView(this).apply {
                text = "›"
                textSize = ts(TypeScale.SP_ITEM_LG)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(muted())
                gravity = Gravity.CENTER
                setPadding(dp(1), dp(6), dp(1), 0)
            })
        }
        flow.addView(categoryChip(segment.label, segment.selected, segment.action))
    }
    bar.addView(flow)
    return bar
}

internal fun MainActivity.setKbSingle(type: String, kind: String, value: String?) {
    val map = kbFilters.getOrPut(type) { LinkedHashMap() }
    if (value == null) map.remove(kind) else map[kind] = linkedSetOf(value)
}

/** Chip counts for the merged Emergency field, fetched in one background pass (see renderConditionSections). */
private class EmergencyChipData(
    val emergencyAgeCounts: Map<String, Int>,
    val emergencySystems: List<FilterOption>
)

internal fun MainActivity.renderConditionSections() {
    categoryRow.removeAllViews()
    val k = knowledge() ?: return
    // The merged Emergency & Toxicology & Trauma field (v56 problem 10) keeps its own UI.
    // Everything else is the v60 specialty tree, which needs no database counts: its buttons
    // carry no counts (Ahmed), so it builds synchronously from the taxonomy asset.
    if (!emergencyMode) {
        buildSpecialtyChips()
        return
    }
    val gen = chipGen
    val conFilters = kbFilters["CON"].orEmpty().mapValues { it.value.toSet() }.filterValues { it.isNotEmpty() }
    val emergencyAgeSel = emergencyAge
    val emergencySystemSel = emergencySystem
    chipDataJob = lifecycleScope.launch {
        val data = withContext(Dispatchers.IO) {
            // Merged Emergency & Toxicology & Trauma totals per age group (v56
            // problem 10): curated emergencies UNION every condition filed under
            // the emergency system, deduplicated, under the refine filters (age
            // itself excluded per chip). This IO pass also warms the cached
            // system-id set browseSpec() unions on the main thread.
            val refineFilters = conFilters - "age"
            val emergencySystemConditionIds = k.systemEntityIds(EMERGENCY_SYSTEM_ID)
            val emergencyAgeCounts = listOf("Adult", "Paediatric").associateWith { age ->
                k.count(
                    KnowledgeDb.BrowseSpec(
                        listOf("CON"), "",
                        filters = refineFilters + ("age" to setOf(age)),
                        entityIds = k.emergencyIds(age, emergencySystemConditionIds, null)
                    )
                )
            }
            val systemLabels = k.systems().toMap()
            // Curated body-system drilldown, plus the system conditions as
            // their own subsystem so neither old field loses its contents.
            // Curated ids are twin-expanded (the age filter keeps the right
            // twin); the emergency-system set is already complete.
            val subsystemIds = emergencySystemIds(emergencyAgeSel)
                .mapValues { (_, ids) -> k.expandTwins(ids) } +
                (EMERGENCY_SYSTEM_ID to emergencySystemConditionIds)
            val universe = subsystemIds.map { (systemId, ids) ->
                val n = k.count(
                    KnowledgeDb.BrowseSpec(
                        listOf("CON"), "",
                        filters = refineFilters + ("age" to setOf(emergencyAgeSel)),
                        entityIds = ids
                    )
                )
                FilterOption(
                    systemId,
                    if (systemId == EMERGENCY_SYSTEM_ID) EMERGENCY_FIELD_LABEL
                    else systemLabels[systemId] ?: pretty(systemId),
                    n
                )
            }
            val emergencySystems = FilterHierarchy.withSelected(
                FilterHierarchy.visible(universe, setOfNotNull(emergencySystemSel)),
                emergencySystemSel,
                emergencySystemSel?.let { id -> systemLabels[id] ?: pretty(id) }
            )
            EmergencyChipData(emergencyAgeCounts, emergencySystems)
        }
        if (gen != chipGen || mainCat != "CON") return@launch
        buildEmergencyChips(data)
    }
}

private fun MainActivity.buildEmergencyChips(d: EmergencyChipData) {
        val selectedEmergencySystem = d.emergencySystems.firstOrNull { it.id == emergencySystem }
        categoryRow.addView(
            pathBar(
                listOf(
                    PathSegment("Conditions", false) {
                        emergencyMode = false; emergencySystem = null
                        kbSpecialty = null; kbSubspecialty = null; renderHome(false)
                    },
                    PathSegment(EMERGENCY_FIELD_LABEL, emergencySystem == null) {
                        emergencySystem = null; renderHome(false)
                    },
                    PathSegment(
                        selectedEmergencySystem?.let { "${it.label}  ${it.count}" } ?: "All systems",
                        emergencySystem != null
                    ) { emergencySystem = null; renderHome(false) },
                    PathSegment("$emergencyAge  ${d.emergencyAgeCounts[emergencyAge] ?: 0}", true) { }
                ),
                clearAction = { emergencyMode = false; emergencySystem = null; kbSpecialty = null; kbSubspecialty = null; renderHome(false) }
            )
        )
        val ageChips = listOf("Adult", "Paediatric").map { age ->
            categoryChip("$age  ${d.emergencyAgeCounts[age] ?: 0}", emergencyAge == age) {
                emergencyAge = age; emergencySystem = null; renderHome(false)
            }
        }
                val systemSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        systemSection.addView(categoryLabelView("1 · SUBSYSTEM — $EMERGENCY_FIELD_LABEL".uppercase(Locale.US)))
        val emergencySystemChips = ArrayList<View>()
        emergencySystemChips.add(categoryChip("All  ${d.emergencyAgeCounts[emergencyAge] ?: 0}", emergencySystem == null) {
            emergencySystem = null; renderHome(false)
        })
        FilterHierarchy.conditionSystemGroups(d.emergencySystems).flatMap { it.options }.forEach { system ->
            emergencySystemChips.add(categoryChip("${system.label}  ${system.count}", emergencySystem == system.id) {
                emergencySystem = system.id; renderHome(false)
            })
        }
        systemSection.addView(slidingOptions(emergencySystemChips))
        categoryRow.addView(systemSection)
        categoryRow.addView(sectionChips("2 · AGE GROUP — " + EMERGENCY_FIELD_LABEL.uppercase(Locale.US), ageChips))
}

// ── v60 specialty Explore ──────────────────────────────────────────────────────────
// The Conditions browse is the specialty tree from the approved demo: four specialties +
// standalone Dermatology / Psychiatry / Emergency cards on the home level, branches inside
// a specialty, then topics split into two age lists (Adult only / Paediatric only)
// from the actual age facets. Buttons carry no counts (Ahmed); the age split is
// two lists, not a filter — the old Adult/Paediatric/All filter is gone, topics carry
// their small age tag instead (the result card header already shows it). To-build branches
// show as "coming in a later update", never as empty lists. The taxonomy asset drives the
// tree (order, labels, to-build branches, the frozen obstetrics list); the database
// supplies only the topic membership, through BrowseSpec specialty/subspecialty/ageGroup.

/** A 2-per-row button, mirroring mainCatButton but with no counts (Ahmed). Icons are 44dp
 * (Proposed look, v60.1 follow-up) and tinted with the theme Accent role ([primary]) at render
 * time, so they follow the user's palette and light/dark mode; the drawables' own colours
 * are never used on screen. [startPaddingDp] is the left padding: 21dp on the four main
 * specialty buttons, 14dp on branch and standalone buttons. */
internal fun MainActivity.specialtyButton(label: String, iconRes: Int? = null, startPaddingDp: Int = 14, action: () -> Unit): View {
    val base = primary()
    val fill = blend(base, bg(), 0.38f)
    val sb = android.text.SpannableStringBuilder()
    val labelStart = sb.length
    sb.append(label)
    sb.setSpan(android.text.style.StyleSpan(Typeface.BOLD), labelStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.setSpan(android.text.style.RelativeSizeSpan(1.18f), labelStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    return TextView(this).apply {
        text = sb
        textSize = ts(TypeScale.SP_BODY_MD)
        gravity = Gravity.CENTER
        setTextColor(onColor(fill))
        setLineSpacing(0f, 1.1f)
        setPadding(dp(startPaddingDp), dp(12), dp(9), dp(12))
        minHeight = dp(88)
        if (iconRes != null) {
            // Icon left of the label, 44dp with a 6dp gap, tinted with the theme Accent
            // (primary) role at render time — never a hardcoded colour, never by editing
            // the drawable, so palette and mode changes flow through. The drawable is
            // mutated first so the tint cannot leak into other uses of the same resource.
            val icon = ContextCompat.getDrawable(this@specialtyButton, iconRes)?.mutate()
            icon?.let { androidx.core.graphics.drawable.DrawableCompat.setTint(it, primary()) }
            icon?.setBounds(0, 0, dp(44), dp(44))
            setCompoundDrawables(icon, null, null, null)
            compoundDrawablePadding = dp(6)
        }
        background = roundedBtn(fill, blend(lineColor(), base, 0.35f), 17, 1)
        elevation = dp(1).toFloat()
        isClickable = true
        isFocusable = true
        foreground = selectableOverlay()
        contentDescription = label
        setOnClickListener { action() }
    }
}

/**
 * Vector icon for a live subspecialty branch, or null for anything without one (to-build
 * branches use [comingBranchButton]). The drawables are the exact Iconify originals (v60
 * icons wiring). Resource names use underscores because Android resource names cannot
 * contain hyphens, so e.g. taxonomy id "general-internal-medicine" maps to
 * R.drawable.ic_spec_general_internal_medicine. The fixed per-domain fill colours in the
 * files are replaced at render time by the theme Accent tint (see [specialtyButton]).
 */
internal fun subspecialtyIconRes(subspecialtyId: String): Int? = when (subspecialtyId) {
    "cardiology" -> R.drawable.ic_spec_cardiology
    "respiratory" -> R.drawable.ic_spec_respiratory
    "gastroenterology" -> R.drawable.ic_spec_gastroenterology
    "endocrinology" -> R.drawable.ic_spec_endocrinology
    "nephrology" -> R.drawable.ic_spec_nephrology
    "haematology" -> R.drawable.ic_spec_haematology
    "infectious-diseases" -> R.drawable.ic_spec_infectious_diseases
    "rheumatology" -> R.drawable.ic_spec_rheumatology
    "neurology" -> R.drawable.ic_spec_neurology
    "immunology" -> R.drawable.ic_spec_immunology
    "general-internal-medicine" -> R.drawable.ic_spec_general_internal_medicine
    "palliative-medicine" -> R.drawable.ic_spec_palliative_medicine
    "geriatrics" -> R.drawable.ic_spec_geriatrics
    "general-paediatrics" -> R.drawable.ic_spec_general_paediatrics
    "developmental-medicine" -> R.drawable.ic_spec_developmental_medicine
    "adolescent-medicine" -> R.drawable.ic_spec_adolescent_medicine
    "paediatric-oncology" -> R.drawable.ic_spec_paediatric_oncology
    "neonatology" -> R.drawable.ic_spec_neonatology
    "ent" -> R.drawable.ic_spec_ent
    "orthopaedics" -> R.drawable.ic_spec_orthopaedics
    "ophthalmology" -> R.drawable.ic_spec_ophthalmology
    "urology" -> R.drawable.ic_spec_urology
    "oral-maxillofacial" -> R.drawable.ic_spec_oral_maxillofacial
    "emergency-surgery" -> R.drawable.ic_spec_emergency_surgery
    "plastic-surgery" -> R.drawable.ic_spec_plastic_surgery
    "breast-surgery" -> R.drawable.ic_spec_breast_surgery
    "neurosurgery" -> R.drawable.ic_spec_neurosurgery
    "vascular-surgery" -> R.drawable.ic_spec_vascular_surgery
    "anaesthesia" -> R.drawable.ic_spec_anaesthesia
    "colorectal-surgery" -> R.drawable.ic_spec_colorectal_surgery
    "upper-gi-hpb-surgery" -> R.drawable.ic_spec_upper_gi_hpb_surgery
    "paediatric-surgery" -> R.drawable.ic_spec_paediatric_surgery
    "obstetrics" -> R.drawable.ic_spec_obstetrics
    "gynaecology" -> R.drawable.ic_spec_gynaecology
    "urogynaecology" -> R.drawable.ic_spec_urogynaecology
    "fetal-medicine" -> R.drawable.ic_spec_fetal_medicine
    "reproductive-endocrinology" -> R.drawable.ic_spec_reproductive_endocrinology
    "gynae-oncology" -> R.drawable.ic_spec_gynae_oncology
    "family-planning" -> R.drawable.ic_spec_family_planning
    "dermatology" -> R.drawable.ic_spec_dermatology
    "psychiatry" -> R.drawable.ic_spec_psychiatry
    "emergency-medicine" -> R.drawable.ic_spec_emergency_medicine
    else -> null
}

/**
 * Vector icon for one of the four main specialty buttons (Proposed look, v60.1 follow-up):
 * the health icon for the specialty. Internal Medicine reuses the cardiology heart and
 * OBS&GYN reuses the gynaecology uterus; Paediatrics (swaddled infant, baby-0203-alt) and
 * Surgery (scalpel on a tray, general-surgery) have their own drawables. Returns null for
 * anything else — the cross-cutting group renders its branches as standalone buttons.
 */
internal fun mainSpecialtyIconRes(specialtyId: String): Int? = when (specialtyId) {
    "internal-medicine" -> R.drawable.ic_spec_cardiology
    "paediatrics" -> R.drawable.ic_spec_paediatrics
    "surgery" -> R.drawable.ic_spec_surgery
    "obstetrics-gynaecology" -> R.drawable.ic_spec_gynaecology
    else -> null
}

/** A to-build branch button: dashed, muted, "Coming later" — never a dead tap, never an empty list. */
internal fun MainActivity.comingBranchButton(label: String, action: () -> Unit): View {
    val sb = android.text.SpannableStringBuilder()
    val labelStart = sb.length
    sb.append(label)
    sb.setSpan(android.text.style.StyleSpan(Typeface.BOLD), labelStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.setSpan(android.text.style.RelativeSizeSpan(1.05f), labelStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    sb.append("\n")
    val tagStart = sb.length
    sb.append("Coming later")
    sb.setSpan(android.text.style.RelativeSizeSpan(0.82f), tagStart, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    return TextView(this).apply {
        text = sb
        textSize = ts(TypeScale.SP_BODY_MD)
        gravity = Gravity.CENTER
        setTextColor(muted())
        setLineSpacing(0f, 1.15f)
        setPadding(dp(9), dp(12), dp(9), dp(12))
        minHeight = dp(88)
        background = dashedRounded(blend(lineColor(), primary(), 0.35f), 17)
        isClickable = true
        isFocusable = true
        foreground = selectableOverlay()
        contentDescription = "$label, coming in a later update"
        setOnClickListener { action() }
    }
}

/** Two buttons per row, as in the approved demo (and like the main category buttons). */
internal fun MainActivity.specialtyButtonGrid(buttons: List<View>): View {
    val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    buttons.chunked(2).forEach { chunk ->
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
        }
        chunk.forEachIndexed { i, b ->
            row.addView(b, LinearLayout.LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(8) })
        }
        for (x in chunk.size until 2) {
            row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(8) })
        }
        grid.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }
    return grid
}

/** A short explanatory card under a heading, in the app's panel style. */
internal fun MainActivity.specialtyNote(text: String): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(14), dp(12), dp(14), dp(12))
    background = rounded(surfaceSoft(), lineColor(), 14)
    addView(TextView(this@specialtyNote).apply {
        this.text = text
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(fg())
        setLineSpacing(0f, 1.25f)
    })
}

private fun MainActivity.clearSpecialtyPath() {
    kbSpecialty = null
    kbSubspecialty = null
}

/** The old age filter is gone for Conditions; drop any stale "age" selection when navigating the tree. */
private fun MainActivity.clearStaleAgeFilter() {
    kbFilters["CON"]?.remove("age")
}

internal fun MainActivity.selectSpecialtyBranch(specialtyId: String, subspecialtyId: String) {
    // Emergency is one set of topics with two doors (demo note): both the Emergency
    // Medicine card and the Emergency & Trauma Surgery branch open the merged field.
    if (subspecialtyId == SpecialtyTaxonomy.EMERGENCY_MEDICINE_ID ||
        subspecialtyId == SpecialtyTaxonomy.EMERGENCY_SURGERY_ID
    ) {
        enterEmergencyField()
        return
    }
    kbSpecialty = specialtyId
    kbSubspecialty = subspecialtyId
    clearStaleAgeFilter()
    renderHome(false)
}

/**
 * Cross-specialty jump from a topic page (v61 6C task 20): close the topic, land on
 * Explore's Conditions tree at the membership's branch (or specialty level when the
 * topic carries no branch facet), reusing the same branch selection as the Explore
 * cards — including the merged emergency field for the two emergency branches.
 * Membership is stored data only; nothing about the topic is reclassified here.
 */
internal fun MainActivity.openSpecialtyMembership(membership: SpecialtyMembership) {
    closeEntities()
    mainCat = "CON"
    emergencyMode = false
    emergencySystem = null
    selectTab(TAB_EXPLORE)
    val subspecialtyId = membership.subspecialtyId
    if (subspecialtyId != null) {
        selectSpecialtyBranch(membership.specialtyId ?: SpecialtyTaxonomy.CROSS_CUTTING_ID, subspecialtyId)
    } else {
        kbSpecialty = membership.specialtyId
        kbSubspecialty = null
        clearStaleAgeFilter()
        renderHome(false)
    }
}

private fun MainActivity.enterEmergencyField() {
    emergencyMode = true
    setKbSingle("CON", "age", null)
    emergencySystem = null
    clearSpecialtyPath()
    renderHome(false)
}

private fun MainActivity.specialtyPathLabel(specialty: Specialty): String =
    if (specialty.id == SpecialtyTaxonomy.CROSS_CUTTING_ID) "Also on Explore" else specialty.label

private fun MainActivity.buildSpecialtyChips() {
    val taxonomy = specialtyTaxonomy()
    if (taxonomy.specialties.isEmpty()) {
        categoryRow.addView(
            noTags("Specialty navigation is unavailable — the specialty taxonomy did not load. The full condition list is still below.")
        )
        return
    }
    val specialty = kbSpecialty?.let { taxonomy.specialty(it) }
    val branch = kbSubspecialty?.let { taxonomy.subspecialty(it) }
        ?: kbSubspecialty?.let { id -> taxonomy.toBuildBySpecialty.values.flatten().firstOrNull { it.id == id } }
    categoryRow.addView(
        pathBar(
            listOfNotNull(
                PathSegment("All conditions", kbSpecialty == null) {
                    clearSpecialtyPath(); renderHome(false)
                },
                specialty?.let { spec ->
                    PathSegment(specialtyPathLabel(spec), kbSubspecialty == null) {
                        kbSubspecialty = null; renderHome(false)
                    }
                },
                branch?.let { sub ->
                    PathSegment(sub.label, true) { }
                }
            ),
            clearAction = if (kbSpecialty != null) {
                { clearSpecialtyPath(); renderHome(false) }
            } else null
        )
    )
    when {
        branch != null && specialty != null -> buildSpecialtyBranchLevel(branch)
        specialty != null -> buildSpecialtyLevel(taxonomy, specialty)
        else -> buildSpecialtyHome(taxonomy)
    }
}

private fun MainActivity.buildSpecialtyHome(taxonomy: SpecialtyTaxonomy) {
    val homeSection = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(12), 0, 0)
    }
    homeSection.addView(categoryLabelView("EXPLORE BY SPECIALTY"))
    homeSection.addView(
        specialtyButtonGrid(
            taxonomy.mainSpecialties.map { spec ->
                specialtyButton(spec.label, mainSpecialtyIconRes(spec.id), startPaddingDp = 21) {
                    kbSpecialty = spec.id
                    kbSubspecialty = null
                    clearStaleAgeFilter()
                    renderHome(false)
                }
            }
        )
    )
    categoryRow.addView(homeSection)

    val alsoSection = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(12), 0, 0)
    }
    alsoSection.addView(categoryLabelView("ALSO ON EXPLORE"))
    val standaloneButtons = ArrayList<View>()
    taxonomy.standalone.forEach { sub ->
        standaloneButtons.add(
            specialtyButton(sub.label, subspecialtyIconRes(sub.id)) {
                selectSpecialtyBranch(SpecialtyTaxonomy.CROSS_CUTTING_ID, sub.id)
            }
        )
    }
    taxonomy.toBuildFor(SpecialtyTaxonomy.CROSS_CUTTING_ID).forEach { sub ->
        standaloneButtons.add(
            comingBranchButton(sub.label) {
                selectSpecialtyBranch(SpecialtyTaxonomy.CROSS_CUTTING_ID, sub.id)
            }
        )
    }
    alsoSection.addView(specialtyButtonGrid(standaloneButtons))
    categoryRow.addView(alsoSection)
}

private fun MainActivity.buildSpecialtyLevel(taxonomy: SpecialtyTaxonomy, specialty: Specialty) {
    if (specialty.id == SpecialtyTaxonomy.PAEDIATRICS_ID) {
        // Kept (revised) until the 105 orphan entities are homed (SPEC §5.2, O6): some
        // paediatric topics still sit in adult branches, so deleting the note early would
        // be false. Remove it once the 105 have homes; its final wording is tied to O6.
        categoryRow.addView(
            specialtyNote("Some paediatric topics still live inside Internal Medicine and Surgery branches until they get their own homes.")
        )
    }
    val branchSection = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(12), 0, 0)
    }
    branchSection.addView(categoryLabelView("BRANCHES — ${specialtyPathLabel(specialty).uppercase(Locale.US)}"))
    branchSection.addView(
        specialtyButtonGrid(
            taxonomy.branchesOf(specialty.id).map { sub ->
                specialtyButton(sub.label, subspecialtyIconRes(sub.id)) {
                    selectSpecialtyBranch(specialty.id, sub.id)
                }
            }
        )
    )
    categoryRow.addView(branchSection)

    val coming = taxonomy.toBuildFor(specialty.id)
    if (coming.isNotEmpty()) {
        val comingSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        comingSection.addView(categoryLabelView("COMING IN A LATER UPDATE"))
        comingSection.addView(
            specialtyButtonGrid(
                coming.map { sub ->
                    comingBranchButton(sub.label) {
                        selectSpecialtyBranch(specialty.id, sub.id)
                    }
                }
            )
        )
        categoryRow.addView(comingSection)
    }
}

private fun MainActivity.buildSpecialtyBranchLevel(branch: Subspecialty) {
    // The Obstetrics branch lists the frozen 28 core topics (plus the cross-tagged and new
    // obstetrics entries the facets carry); the frozen list itself is never edited here —
    // no adds, removes or moves without a new decision from Ahmed.
    if (branch.id == SpecialtyTaxonomy.OBSTETRICS_ID) {
        categoryRow.addView(
            specialtyNote(
                "This list is frozen — approved as the fixed list of core obstetrics topics. " +
                    "Postpartum mental-health topics live in Psychiatry, cross-tagged here."
            )
        )
    }
    if (branch.id == SpecialtyTaxonomy.EMERGENCY_MEDICINE_ID ||
        branch.id == SpecialtyTaxonomy.EMERGENCY_SURGERY_ID
    ) {
        categoryRow.addView(
            specialtyNote(
                "The same emergency topics appear under both Emergency Medicine and " +
                    "Emergency & Trauma Surgery — one set of topics, two doors into it."
            )
        )
    }
    val changeRow = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(8), 0, 0)
    }
    changeRow.addView(textButton("Change branch") {
        kbSubspecialty = null
        renderHome(false)
    })
    categoryRow.addView(changeRow)
    // The topics themselves load below as two age lists (see loadSpecialtyBranchItems):
    // Adult only, Paediatric only — each topic once, with its age tag on the card.
    // A to-build branch has no topics: the list below carries the "coming in a later
    // update" message instead of an empty list (see reloadCards).
}

/** Chip counts for the Drugs section, fetched in one background pass (see renderDrugSections). */
private class DrugChipData(
    val allDrugs: Int,
    val classes: List<FilterOption>,
    val subs: List<FilterOption>?,
    val selectedClass: FilterOption?,
    val selectedSubclass: FilterOption?
)

internal fun MainActivity.renderDrugSections() {
    categoryRow.removeAllViews()
    val k = knowledge() ?: return
    val gen = chipGen
    val drugFilters = kbFilters["DRG"].orEmpty().mapValues { it.value.toSet() }.filterValues { it.isNotEmpty() }
    val classSel = kbClass
    val subclassSel = kbSubclass
    chipDataJob = lifecycleScope.launch {
        val data = withContext(Dispatchers.IO) {
            // One contextual count pass for every class and subclass (descendant-inclusive, under
            // the active refine filters), so class, subclass and result counts all agree.
            // Zero-count classes are hidden except the selected path.
            val liveCounts = k.classCounts(KnowledgeDb.BrowseSpec(listOf("DRG"), "", filters = drugFilters))
            val classUniverse = k.topClasses().map { FilterOption(it.id, it.name, it.n) }
            val classes = FilterHierarchy.withSelected(
                FilterHierarchy.contextual(classUniverse, liveCounts, setOfNotNull(classSel)),
                classSel,
                classSel?.let { k.entity(it)?.name ?: kbClassName }
            )
            val allDrugs = k.count(KnowledgeDb.BrowseSpec(listOf("DRG"), "", filters = drugFilters))
            val subs = classSel?.let { cls ->
                val subUniverse = k.subclasses(cls).map { FilterOption(it.id, it.name, it.n) }
                FilterHierarchy.withSelected(
                    FilterHierarchy.contextual(subUniverse, liveCounts, setOfNotNull(subclassSel)),
                    subclassSel,
                    subclassSel?.let { k.entity(it)?.name ?: kbSubclassName }
                )
            }
            DrugChipData(
                allDrugs = allDrugs,
                classes = classes,
                subs = subs,
                selectedClass = classes.firstOrNull { it.id == classSel },
                selectedSubclass = subs?.firstOrNull { it.id == subclassSel }
            )
        }
        if (gen != chipGen || mainCat != "DRG") return@launch
        kbClassName = data.selectedClass?.label
        kbSubclassName = data.selectedSubclass?.label
        buildDrugChips(data)
    }
}

private fun MainActivity.clearDrugClassPath() {
    kbClass = null
    kbSubclass = null
    kbClassName = null
    kbSubclassName = null
    kbClassesExpanded = false
    kbClassPickerOpen = false
    kbClassQuery = ""
}

private fun MainActivity.buildDrugChips(d: DrugChipData) {
    categoryRow.addView(
        pathBar(
            listOfNotNull(
                PathSegment("All classes  ${d.allDrugs}", kbClass == null) {
                    clearDrugClassPath(); renderHome(false)
                },
                d.selectedClass?.let { cls ->
                    PathSegment("${cls.label}  ${cls.count}", kbSubclass == null) {
                        kbSubclass = null; kbSubclassName = null; kbClassPickerOpen = false; renderHome(false)
                    }
                },
                d.selectedSubclass?.let { sub ->
                    PathSegment("${sub.label}  ${sub.count}", true) {
                        kbSubclass = null; kbSubclassName = null; renderHome(false)
                    }
                }
            ),
            clearAction = if (kbClass != null) {
                { clearDrugClassPath(); renderHome(false) }
            } else null
        )
    )

    // Level 1 is a picker, not the whole catalogue: largest classes first in a grid, with
    // search/expand for the rest. Once a class is chosen it collapses to the path bar above
    // (plus "Change class"), and only its subclasses are shown as level 2.
    if (kbClass == null || kbClassPickerOpen) {
        val classSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        classSection.addView(categoryLabelView("1 · DRUG CLASS"))
        val searchBox = filterSearchBox(
            "Search drug classes…",
            { kbClassQuery },
            { kbClassQuery = it },
            onDebounced = { renderCategories() }
        ).apply {
            tag = "drug-class-search"
            setOnFocusChangeListener { _, hasFocus -> kbClassSearchFocused = hasFocus }
        }
        classSection.addView(
            searchBox,
            LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(2); bottomMargin = dp(8) }
        )
        val window = FilterHierarchy.drugClassWindow(
            d.classes, kbClassQuery, kbClassesExpanded, kbClass
        )
        if (window.shown.isEmpty()) {
            classSection.addView(noTags("No drug classes match your search."))
        } else {
            val chips = ArrayList<View>()
            if (kbClassQuery.isBlank()) {
                chips.add(categoryChip("All classes  ${d.allDrugs}", kbClass == null) {
                    clearDrugClassPath(); renderHome(false)
                })
            }
            window.shown.forEach { cls ->
                chips.add(categoryChip("${cls.label}  ${cls.count}", kbClass == cls.id) {
                    kbClass = cls.id
                    kbClassName = cls.label
                    kbSubclass = null
                    kbSubclassName = null
                    kbClassesExpanded = false
                    kbClassPickerOpen = false
                    kbClassQuery = ""
                    renderHome(false)
                })
            }
            if (kbClassQuery.isBlank() && (window.hiddenCount > 0 || kbClassesExpanded)) {
                chips.add(
                    categoryChip(
                        if (kbClassesExpanded) "Show fewer classes" else "Show all ${window.totalCount} classes",
                        false
                    ) {
                        kbClassesExpanded = !kbClassesExpanded
                        renderCategories()
                    }
                )
            }
            classSection.addView(hierarchyGrid(chips))
        }
        categoryRow.addView(classSection)
        if (kbClassSearchFocused) {
            searchBox.post {
                searchBox.requestFocus()
                searchBox.setSelection(searchBox.text.length)
            }
        }
    } else {
        val changeRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        changeRow.addView(textButton("Change class") {
            kbClassPickerOpen = true
            renderCategories()
        })
        categoryRow.addView(changeRow)
    }

    val subs = d.subs
    if (kbClass != null && subs != null) {
        val classLabel = d.selectedClass?.label?.uppercase(Locale.US) ?: "CLASS"
        val subChips = ArrayList<View>()
        subChips.add(
            categoryChip(
                "All in class  ${d.selectedClass?.count ?: 0}",
                kbSubclass == null
            ) { kbSubclass = null; kbSubclassName = null; renderHome(false) }
        )
        subs.forEach { sub ->
            subChips.add(categoryChip("${sub.label}  ${sub.count}", kbSubclass == sub.id) {
                kbSubclass = sub.id; kbSubclassName = sub.label; renderHome(false)
            })
        }
        categoryRow.addView(sectionChips("2 · SUBCLASS — $classLabel", subChips))
        if (subs.isEmpty()) {
            categoryRow.addView(noTags("This class has no subclasses with matching drugs; the whole class is shown."))
        }
    }
}

/** The one-line explanation both filter panels (conditions/drugs and organisms) show above their options. */
internal fun MainActivity.filterHint() = TextView(this).apply {
    text = "Pick several. Options in one group match any; different groups must all match. Options with no results are hidden."
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTextColor(muted())
    setLineSpacing(0f, 1.2f)
    setPadding(0, dp(7), 0, 0)
}

/**
 * The search box above a filter panel's options. Typing is debounced (250 ms) before the panel is
 * rebuilt; [query] and [setQuery] read and write the caller's current search text.
 */
internal fun MainActivity.filterSearchBox(
    hintText: String,
    query: () -> String,
    setQuery: (String) -> Unit,
    onDebounced: () -> Unit = { renderFilters(true) }
): EditText = EditText(this).apply {
    hint = hintText
    setHintTextColor(muted())
    setTextColor(fg())
    textSize = ts(TypeScale.SP_BODY_MD)
    background = roundedBackground(bg(), lineColor(), 12)
    setSingleLine(true)
    setPadding(dp(13), 0, dp(13), 0)
    setText(query())
    addTextChangedListener(SimpleTextWatcher { text ->
        if (query() != text.toString()) {
            setQuery(text.toString())
            filterDebounceJob?.cancel()
            val wanted = text.toString()
            filterDebounceJob = lifecycleScope.launch {
                delay(250)
                if (query() == wanted) onDebounced()
            }
        }
    })
}

// ── filters that depend on the selected category (conditions and drugs come from the database) ──
internal fun MainActivity.renderFilters(restoreOptionFocus: Boolean = false) {
    filterDataJob?.cancel()
    filterGen++
    when (mainCat) {
        "ORG" -> renderOrganismFilters(restoreOptionFocus)
        else -> renderKbFilters(restoreOptionFocus)
    }
    updateFilterToggle()
}

/** Filters live behind one button so the browse screen stays calm; the button shows how many are active. */
internal fun MainActivity.updateFilterToggle() {
    // Hierarchy levels (system/age, pathogen/category, class/subclass) live in the path bar;
    // the toggle counts only the optional refine facets behind it.
    val active = if (mainCat == "ORG") selectedFilters.values.sumOf { it.size }
    else kbFilters[mainCat].orEmpty().filterKeys { it != "age" }.values.sumOf { it.size }
    filterToggle?.text = (if (filtersOpen) "▾  Filters" else "▸  Filters") + (if (active > 0) "  ·  $active active" else "")
    filterBar.visibility = if (filtersOpen) View.VISIBLE else View.GONE
}

internal fun MainActivity.kbKinds(type: String): List<Pair<String, String>> =
    if (type == "CON") listOf(
        "severity" to "Severity", "urgency" to "Treatment urgency", "onset" to "Onset", "course" to "Course",
        "etiology" to "Aetiology", "clinical" to "Clinical features", "diagnosis" to "Diagnosis", "treatment" to "Treatment"
    )
    else listOf("route" to "Route / formulation", "population" to "Dosing population", "target" to "Molecular target", "pregnancy" to "Pregnancy category")

internal fun MainActivity.clearKbSelections() {
    kbFilters[mainCat]?.clear()
    kbSpecialty = null
    kbSubspecialty = null
    emergencyMode = false
    emergencySystem = null
    clearDrugClassPath()
    kbFilterKind = null
    kbFilterQuery = ""
    kbShowAll = false
}

/** The hierarchy path the refine facets are currently scoped to, e.g. "Cardiovascular › Adult". */
internal fun MainActivity.kbContextLabel(): String = when (mainCat) {
    "DRG" -> FilterHierarchy.pathLabel(
        listOf(kbClassName ?: kbClass?.let { pretty(it.substringAfter(':')) }, kbSubclassName)
    )
    "CON" -> if (emergencyMode) {
        FilterHierarchy.pathLabel(
            listOf(EMERGENCY_FIELD_LABEL, emergencyAge, emergencySystem?.let { if (it == EMERGENCY_SYSTEM_ID) EMERGENCY_FIELD_LABEL else systemName(it) })
        )
    } else {
        // v60 specialty Explore: the refine facets are scoped to the specialty path.
        FilterHierarchy.pathLabel(
            listOf(
                kbSpecialty?.let { specialtyTaxonomy().specialty(it)?.label ?: pretty(it) },
                kbSubspecialty?.let {
                    specialtyTaxonomy().subspecialty(it)?.label
                        ?: specialtyTaxonomy().toBuildBySpecialty.values.flatten().firstOrNull { sub -> sub.id == it }?.label
                        ?: pretty(it)
                }
            )
        )
    }
    else -> ""
}

internal fun MainActivity.renderKbFilters(restoreOptionFocus: Boolean) {
    filterBar.removeAllViews()
    filterBar.visibility = View.VISIBLE
    val k = knowledge() ?: return
    val type = mainCat
    val sel = kbFilters.getOrPut(type) { LinkedHashMap() }

    val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    val headText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    headText.addView(eyebrow("OPTIONAL"))
    headText.addView(TextView(this).apply {
        text = "Refine ${categoryPlural(type)}"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(5), 0, 0)
    })
    val contextLabel = kbContextLabel()
    if (contextLabel.isNotBlank()) {
        headText.addView(TextView(this).apply {
            text = "Within $contextLabel"
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTextColor(muted())
            setPadding(0, dp(3), 0, 0)
        })
    }
    head.addView(headText, LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(textButton("Clear all") { clearKbSelections(); renderHome(false) })
    filterBar.addView(head)

    val gen = filterGen
    val spec = browseSpec()
    filterDataJob = lifecycleScope.launch {
        val kinds = withContext(Dispatchers.IO) {
            kbKinds(type).filter { (kind, _) ->
                sel[kind].orEmpty().isNotEmpty() || k.facetCounts(spec, kind).values.any { it > 0 }
            }
        }
        if (gen != filterGen || mainCat != type) return@launch
        if (kbFilterKind != null && kinds.none { it.first == kbFilterKind }) kbFilterKind = null
        val kindFlow = FlowLayout(this@renderKbFilters).apply {
            horizontalGap = dp(6)
            verticalGap = dp(5)
            setPadding(0, dp(8), 0, 0)
        }
        kinds.forEach { (kind, label) ->
            val n = sel[kind]?.size ?: 0
            kindFlow.addView(filterTypeButton(label + (if (n > 0) "  $n" else ""), kbFilterKind == kind) {
                kbFilterKind = if (kbFilterKind == kind) null else kind
                kbFilterQuery = ""
                kbShowAll = false
                renderFilters()
            })
        }
        filterBar.addView(kindFlow)

        val active = kbFilterKind ?: return@launch
        val activeLabel = kinds.firstOrNull { it.first == active }?.second ?: active
        val liveCounts = withContext(Dispatchers.IO) { k.facetCounts(spec, active) }
        val values = withContext(Dispatchers.IO) { k.facetValues(type, active) }
        if (gen != filterGen || mainCat != type) return@launch
        val panel = LinearLayout(this@renderKbFilters).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(surfaceSoft(), lineColor(), 14)
        }
        val panelHead = LinearLayout(this@renderKbFilters).apply { gravity = Gravity.CENTER_VERTICAL }
        val panelTitle = LinearLayout(this@renderKbFilters).apply { orientation = LinearLayout.VERTICAL }
        panelTitle.addView(eyebrow("OPTIONS"))
        panelTitle.addView(TextView(this@renderKbFilters).apply {
            text = activeLabel
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(3), 0, 0)
        })
        panelHead.addView(panelTitle, LinearLayout.LayoutParams(0, -2, 1f))
        panelHead.addView(textButton("Close") { kbFilterKind = null; kbFilterQuery = ""; renderFilters() })
        panel.addView(panelHead)
        panel.addView(filterHint())

        val optionSearch = filterSearchBox("Search $activeLabel options…", { kbFilterQuery }, { kbFilterQuery = it }).apply {
            tag = "kb-option-search"
        }
        panel.addView(optionSearch, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10); bottomMargin = dp(8) })

        // Contextual to the selected hierarchy path + other facet groups: only options that
        // still lead to results are offered (selected ones retained), most relevant first.
        val live = FilterHierarchy.sortedFacetOptions(
            FilterHierarchy.contextual(
                values.map { FilterOption(it.id, it.name, it.n) },
                liveCounts,
                sel[active].orEmpty()
            ),
            sel[active].orEmpty()
        )
        val matching = FilterHierarchy.search(live, kbFilterQuery)
        val limit = 18
        val shown = if (kbShowAll || kbFilterQuery.isNotBlank() || matching.size <= limit) matching else matching.take(limit)
        val optionBox = LinearLayout(this@renderKbFilters).apply { orientation = LinearLayout.VERTICAL }
        if (matching.isEmpty()) {
            optionBox.addView(noTags("No options match your search."))
        } else {
            val flow = FlowLayout(this@renderKbFilters).apply { horizontalGap = dp(6); verticalGap = dp(6) }
            shown.forEach { v ->
                val selected = sel[active]?.contains(v.id) == true
                flow.addView(filterOptionButton(v.label, v.count, selected) {
                    // Selections stack: OR inside one group, AND across groups. renderHome prunes anything
                    // that the new combination makes impossible, and options with no matches are hidden.
                    val set = sel.getOrPut(active) { linkedSetOf() }
                    if (!set.add(v.id)) set.remove(v.id)
                    if (set.isEmpty()) sel.remove(active)
                    renderHome(false)
                })
            }
            optionBox.addView(flow)
            if (shown.size < matching.size) {
                optionBox.addView(textButton("Show ${matching.size - shown.size} more relevant options") {
                    kbShowAll = true
                    renderFilters()
                })
            }
        }
        panel.addView(optionBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
        filterBar.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        if (restoreOptionFocus) panel.post {
            val search = panel.findViewWithTag<EditText>("kb-option-search")
            search?.requestFocus()
            search?.setSelection(search.text.length)
        }
    }
}

internal fun MainActivity.renderKbActive() {
    val sel = kbFilters[mainCat] ?: return
    val labels = kbKinds(mainCat).toMap()
    sel.forEach { (kind, values) ->
        if (kind != "age") {
            values.toList().forEach { v ->
                activeFiltersRow.addView(activeFilter("${labels[kind] ?: pretty(kind)}: $v") {
                    sel[kind]?.remove(v)
                    if (sel[kind].isNullOrEmpty()) sel.remove(kind)
                    renderHome(false)
                })
            }
        }
    }
}

// ── home list items for the selected category ──
internal fun MainActivity.resultNoun(): String = when (mainCat) {
    "CON" -> "conditions"
    "DRG" -> "drugs"
    "ORG" -> "organisms"
    else -> "entries"
}

internal fun MainActivity.entityCard(r: KnowledgeDb.Row): View {
    val id = r.id
    val d = CardDensity(homeSpan())
    val selected = selectedCompare.contains(id)
    val accentC = typeColor(r.type)
    val card = resultCardShell(d, 200, accentC, selected, id)
    val whereText = if (r.type == "CON" && r.system.isNotEmpty()) systemName(r.system) else typeLabel(r.type)
    // Search/browse age badge (SPEC §5.4): every condition card carries an Adult /
    // Paediatric badge read from the kind='age' facet — via ageGroupFromTags, which
    // derives from the loader-built tags column (the facet values themselves), never
    // from the entity id suffix (paediatric-only entities keep bare ids). A row with
    // no derivable age group is a data bug and shows no badge rather than a wrong one.
    // Visual treatment is provisional — demo-first, flag for Ahmed before finalising.
    val ageBadge = if (r.type == "CON") when (ageGroupFromTags(r.tags)) {
        AgeGroup.ADULT_ONLY -> "Adult"
        AgeGroup.PAEDIATRIC_ONLY -> "Paediatric"
        null -> null
    } else null
    addCardHeader(
        card, d, id, whereText.uppercase(Locale.US), r.name, accentC, selected,
        ageTag = ageBadge
    )

    val badges = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7); setPadding(0, dp(9), 0, 0) }
    if (showSuggestedBadge(id)) badges.addView(badge("Suggested starting point", false))
    // The paediatric/adult tag lives in the top row with +/star (v56 problem 11),
    // not repeated here.
    if (r.type == "DRG" && r.subtitle.isNotBlank()) badges.addView(badge(r.subtitle.substringBefore(" — "), false))
    if (r.type == "ORG" || badges.childCount == 0) badges.addView(badge(typeLabel(r.type), true))
    card.addView(badges)

    if (!d.compact && r.summary.isNotBlank()) card.addView(cardSummary(r.summary, d.medium))
    if (d.perRow == 1) card.addView(openProfileLink(accentC))
    return card
}

internal fun MainActivity.buildMainCategories() {
    mainCatRow = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(12), dp(18), dp(6))
    }
    content.addView(mainCatRow, LinearLayout.LayoutParams(-1, -2))
}

/** Drops selected filter values that the other active constraints have made impossible, so no combination is ever empty. */
internal fun MainActivity.pruneSelections() {
    val k = knowledge() ?: return
    if (mainCat == "ORG") {
        var changed = true
        var guard = 0
        while (changed && guard++ < 5) {
            changed = false
            for (kind in selectedFilters.keys.toList()) {
                val counts = k.facetCounts(KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters()), kind)
                val set = selectedFilters[kind] ?: continue
                if (set.removeAll { (counts[it] ?: 0) == 0 }) changed = true
                if (set.isEmpty()) selectedFilters.remove(kind)
            }
        }
        return
    }
    val sel = kbFilters[mainCat] ?: return
    // A to-build branch has no topics, so every refine count is zero there; pruning would
    // wipe the user's refine selections for nothing. Leave them alone until they navigate back.
    if (mainCat == "CON" && isSpecialtyComingBranch()) return
    var changed = true
    var guard = 0
    while (changed && guard++ < 5) {
        changed = false
        for (kind in sel.keys.toList()) {
            val counts = k.facetCounts(browseSpec(), kind)
            val set = sel[kind] ?: continue
            if (set.removeAll { (counts[it] ?: 0) == 0 }) changed = true
            if (set.isEmpty()) sel.remove(kind)
        }
    }
}
