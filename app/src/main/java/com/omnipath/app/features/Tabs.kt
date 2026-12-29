package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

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

// The five main tabs: Explore, Search (search, symptoms, compare), Omni path (mind map only), Tools and Options.
// Explore is the browse list (homeScroll); the other four are panels shown in panelHolder.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal const val TAB_EXPLORE = "EXPLORE"
internal const val TAB_SEARCH = "SEARCH"
internal const val TAB_COMPARE = "COMPARE"
internal const val TAB_TOOLS = "TOOLS"
internal const val TAB_OPTIONS = "OPTIONS"

// Visual order is right-to-left: Explore is the rightmost action.
// The Omni path tab (formerly Compare) carries a drawn trident icon — a downward trident whose
// three tines end in circles (Ui.kt draws it with Canvas) — instead of a font glyph.
// Its glyph slot below is unused for this tab; renderNav swaps in the TreeNetworkIconView.
private val TAB_DEFS = listOf(
    Triple(TAB_OPTIONS, "⚙", "Settings"),
    Triple(TAB_TOOLS, "✚", "Tools"),
    Triple(TAB_COMPARE, "", "Omni path"),
    Triple(TAB_SEARCH, "⌕", "Search"),
    Triple(TAB_EXPLORE, "▦", "Explore")
)

private const val SEARCH_DEBOUNCE = 220L

// ── bottom navigation ──

internal fun MainActivity.buildNavBar(): LinearLayout {
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setBackgroundColor(toolbarBg())
        elevation = dp(10).toFloat()
        setPadding(dp(6), dp(4), dp(6), dp(4))
    }
    navBar = bar
    renderNav()
    return bar
}

internal fun MainActivity.renderNav() {
    if (!navReady) return
    // v56 problem 12: skip the rebuild (and its animation) when nothing the nav
    // shows has changed — tab switches and selection changes call this often.
    val signature = navSignature(currentTab, selectedCompare.size, dark, palette)
    if (signature == navSignature && navBar.childCount > 0) return
    navSignature = signature
    navBar.removeAllViews()
    TAB_DEFS.forEach { (key, icon, label) ->
        val selected = key == currentTab
        val tint = if (selected) primary() else muted()
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            isClickable = true
            isFocusable = true
            foreground = selectableOverlay()
            contentDescription = label
            setOnClickListener { selectTab(key) }
        }
        item.background = if (selected) rounded(primary().let { Color.argb(46, Color.red(it), Color.green(it), Color.blue(it)) }, blend(lineColor(), primary(), 0.45f), 16) else rounded(Color.TRANSPARENT, Color.TRANSPARENT, 16)
        item.setPadding(dp(2), dp(6), dp(2), dp(4))
        item.translationY = if (selected) dp(6).toFloat() else 0f
        if (selected) item.animate().translationY(0f).setDuration(220).start()
        item.elevation = if (selected) dp(3).toFloat() else 0f
        if (key == TAB_COMPARE) {
            // The Omni path tab's trident mark, drawn with Canvas (Ui.kt) so it renders
            // identically everywhere; it tints with the selection like the glyph tabs do.
            item.addView(FrameLayout(this).apply {
                addView(TreeNetworkIconView(this@renderNav).apply { this.tint = tint },
                    FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
            }, LinearLayout.LayoutParams(-1, dp(31)))
        } else item.addView(TextView(this).apply {
            text = icon
            textSize = ts(TypeScale.SP_NAV_ICON)
            gravity = Gravity.CENTER
            setTextColor(tint)
            setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = false
        }, LinearLayout.LayoutParams(-1, dp(31)))
        val countText = if (key == TAB_SEARCH && selectedCompare.isNotEmpty()) " ${selectedCompare.size}" else ""
        item.addView(TextView(this).apply {
            text = label + countText
            textSize = ts(TypeScale.SP_CAPTION_LG)
            gravity = Gravity.CENTER
            setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(tint)
            maxLines = 1
            setPadding(0, dp(3), 0, dp(3))
        }, LinearLayout.LayoutParams(-2, -2))
        navBar.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
    }
}

internal fun MainActivity.selectTab(tab: String) {
    hideKeyboard()
    currentTab = tab
    if (tab == TAB_EXPLORE) {
        panelHolder.removeAllViews()
        panelHolder.visibility = View.GONE
        homeScroll.visibility = View.VISIBLE
        // The home fast-scroll rail belongs to the Explore list only (v33).
        homeRail?.visibility = if (homeScroll.visibility == View.VISIBLE) View.VISIBLE else View.GONE
    } else {
        homeScroll.visibility = View.GONE
        homeRail?.visibility = View.GONE
        val panel = panelFor(tab)
        // Cached panel already on screen (re-tapping the current tab): leave the
        // view tree attached instead of detaching/reattaching a huge hierarchy.
        if (panel.parent !== panelHolder) {
            panelHolder.removeAllViews()
            panelHolder.addView(panel, FrameLayout.LayoutParams(-1, -1))
        }
        panelHolder.visibility = View.VISIBLE
    }
    renderNav()
    onTabFirstShown(tab)
}

private fun MainActivity.panelFor(tab: String): View = when (tab) {
    TAB_SEARCH -> {
        val panel = searchPanel ?: buildSearchPanel().also { searchPanel = it }
        (panel.parent as? ViewGroup)?.removeView(panel)
        renderSearchBody()
        panel
    }
    // Omni path panel cached like Tools/Settings: rebuilding it reloaded the
    // PathModel and re-derived mind-tree stages on every tab switch. Reuse while
    // it still shows the selected condition; a new omniId (openCarePath) rebuilds.
    TAB_COMPARE -> {
        val currentRevision = omniId?.let { PathStore.localPathRevision(it) } ?: -1L
        val panel = if (omniPanelAction(
                omniPanel != null, omniPanelForId, omniId,
                omniPanelRevision, currentRevision, omniPanelLoaded
            ) == TabPanelAction.REUSE
        ) {
            omniPanel!!
        } else {
            omniPanelLoaded = false
            buildOmniPathPanel().also {
                omniPanel = it; omniPanelForId = omniId; omniPanelRevision = currentRevision
            }
        }
        if (panel.parent !== panelHolder) (panel.parent as? ViewGroup)?.removeView(panel)
        panel
    }
    // v56 problem 12: Tools/Settings were rebuilt on every switch (Tools
    // re-inflates the entire scores list; Settings re-draws five page guides),
    // which is what made transitions to/from them lag. Cache them like Search:
    // reuse preserves scroll position and entered values; Settings rebuilds
    // only when persist() marked its saved-data counts dirty, and buildUi()
    // clears both caches on theme changes.
    TAB_TOOLS -> {
        val panel = if (tabPanelAction(toolsPanel != null, dirty = false) == TabPanelAction.REUSE) {
            toolsPanel!!
        } else {
            buildClinicalModules(this).also { toolsPanel = it }
        }
        if (panel.parent !== panelHolder) (panel.parent as? ViewGroup)?.removeView(panel)
        panel
    }
    else -> {
        val panel = if (tabPanelAction(optionsPanel != null, optionsPanelDirty) == TabPanelAction.REUSE) {
            optionsPanel!!
        } else {
            buildOptionsPanel().also { optionsPanel = it; optionsPanelDirty = false }
        }
        if (panel.parent !== panelHolder) (panel.parent as? ViewGroup)?.removeView(panel)
        panel
    }
}

/**
 * Builds the Tools then Settings panels one per idle slot after the UI is up, so
 * even the first switch to them reuses a cached panel instead of paying the full
 * build inside the tap. Idle-only: it never competes with scrolling or typing,
 * and each panel is built at most once per buildUi() (theme change re-arms it).
 */
internal fun MainActivity.prewarmTabPanels() {
    val queue = android.os.Looper.myQueue()
    queue.addIdleHandler {
        if (toolsPanel == null) {
            toolsPanel = buildClinicalModules(this)
            prewarmTabPanels()
        } else if (optionsPanel == null) {
            // First build only: a dirty (stale-counts) panel rebuilds lazily on
            // entry, so bookmarking repeatedly does not rebuild Settings at idle.
            optionsPanel = buildOptionsPanel()
            optionsPanelDirty = false
        }
        false
    }
}

private const val COMPARE_SEARCH_DEBOUNCE = 220L
/** Stop piling "Show more" result cards into the plain LinearLayout beyond this; the page slows down visibly past it. */
private const val SEARCH_MAX_RESULTS = 200

private fun MainActivity.panelScroll(): Pair<ScrollView, LinearLayout> {
    val scroll = ScrollView(this).apply { clipToPadding = false; setBackgroundColor(bg()) }
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(28))
    }
    scroll.addView(col, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    return Pair(scroll, col)
}

private fun MainActivity.panelTitle(col: LinearLayout, eyebrowText: String, title: String, subtitle: String) {
    col.addView(eyebrow(eyebrowText))
    col.addView(TextView(this).apply {
        text = title
        textSize = ts(TypeScale.SP_HEAD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        letterSpacing = -0.02f
        setPadding(0, dp(5), 0, dp(5))
    })
    if (subtitle.isNotBlank()) col.addView(TextView(this).apply {
        text = subtitle
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(14))
    })
}

// ── Search tab: text search, symptom differential, history, bookmarks and recently viewed ──

internal fun MainActivity.buildSearchPanel(): View {
    val (scroll, col) = panelScroll()
    val modeHolder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    searchModeHolder = modeHolder
    col.addView(modeHolder, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

    val box = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(15), 0, dp(6), 0)
        background = shadowedRounded(cardBg(), blend(lineColor(), primary(), 0.30f), 16, 5)
        elevation = dp(5).toFloat()
    }
    box.addView(TextView(this).apply {
        text = "⌕"
        textSize = ts(TypeScale.SP_HEAD)
        setTextColor(primary())
        gravity = Gravity.CENTER
    }, LinearLayout.LayoutParams(dp(32), dp(56)))
    val input = EditText(this).apply {
        setHintTextColor(muted())
        setTextColor(fg())
        textSize = ts(TypeScale.SP_UI)
        background = transparentBackground()
        setSingleLine(true)
        inputType = InputType.TYPE_CLASS_TEXT
        imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
        setPadding(dp(4), 0, dp(6), 0)
        setText(searchText)
        setOnEditorActionListener { _, _, _ -> submitSearch(); true }
        addTextChangedListener(SimpleTextWatcher { searchText = it.toString(); onSearchTyping() })
    }
    box.addView(input, LinearLayout.LayoutParams(0, dp(56), 1f))
    box.addView(TextView(this).apply {
        text = "×"
        textSize = ts(TypeScale.SP_HEAD_SM)
        gravity = Gravity.CENTER
        setTextColor(muted())
        contentDescription = "Clear search"
        isClickable = true
        setOnClickListener { input.setText("") }
    }, LinearLayout.LayoutParams(dp(42), dp(56)))
    searchInput = input
    col.addView(box, LinearLayout.LayoutParams(-1, dp(58)))

    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    searchBody = body
    col.addView(body, LinearLayout.LayoutParams(-1, -2))
    return scroll
}

internal fun MainActivity.renderSearchBody() {
    val body = searchBody ?: return
    val holder = searchModeHolder ?: return
    holder.removeAllViews()
    holder.addView(segmented(listOf("Search", "Symptoms", "Compare"), searchMode) { i ->
        searchMode = i
        renderSearchBody()
    })
    // Compare has its own picker; the shared search box is only for the first two modes.
    (searchInput?.parent as? View)?.visibility = if (searchMode == 2) View.GONE else View.VISIBLE
    searchInput?.hint = if (searchMode == 0) "Search conditions, organisms, drugs and drug classes..." else "Enter symptoms, e.g. fever + rash"
    searchJob?.cancel()
    searchList = null
    searchAdapter = null
    searchItems = emptyList()
    body.removeAllViews()
    when (searchMode) {
        0 -> renderSearchMode(body)
        1 -> renderDifferentialMode(body)
        else -> renderCompareMode(body)
    }
}

private fun MainActivity.renderSearchMode(body: LinearLayout) {
    val scopes = listOf("ALL" to "All", "CON" to "Conditions", "DRG" to "Drugs", "ORG" to "Organisms")
    body.addView(chipFlow(scopes.map { (key, label) ->
        categoryChip(label, searchScope == key) {
            searchScope = key
            renderSearchBody()
        }
    }), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    searchResults = results
    body.addView(results, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    runSearch(false)
}

private fun MainActivity.renderDifferentialMode(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Add up to $MAX_SYMPTOMS symptoms (for example fever, rash, joint pain). Type one and press Enter or comma; results update as each symptom is added. " +
            "It cannot interpret chronology, examination findings or severity. It is not a diagnostic rule: assess red flags and use clinical judgement."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(12), 0, dp(8))
    })
    val chips = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    symptomHolder = chips
    body.addView(chips, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(2) })
    renderSymptomChips()
    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    searchResults = results
    body.addView(results, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    runDifferential(false)
}

internal const val MAX_SYMPTOMS = 3

internal fun MainActivity.renderSymptomChips() {
    val holder = symptomHolder ?: return
    holder.removeAllViews()
    holder.addView(categoryLabelView("SYMPTOMS  ${symptomTerms.size}/$MAX_SYMPTOMS"))
    if (symptomTerms.isNotEmpty()) {
        val flow = FlowLayout(this).apply { horizontalGap = dp(6); verticalGap = dp(6) }
        symptomTerms.toList().forEach { term ->
            flow.addView(categoryChip("$term  ×", true) { symptomTerms.remove(term); renderSymptomChips(); runDifferential(false) })
        }
        if (symptomTerms.size > 1) flow.addView(categoryChip("Clear all", false) { symptomTerms.clear(); renderSymptomChips(); runDifferential(false) })
        holder.addView(flow)
    }
    searchInput?.hint = if (symptomTerms.size >= MAX_SYMPTOMS) "Maximum $MAX_SYMPTOMS symptoms: remove one to add another"
    else "Type a symptom, then Enter or comma"
}

/** Turns typed text ("fever, rash") into symptom chips, up to [MAX_SYMPTOMS], and refreshes the results at once. */
internal fun MainActivity.commitSymptoms(raw: String) {
    val parts = raw.split(',', '+', ';', '\n').map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.length >= 2 }
    var full = false
    parts.forEach { part ->
        val term = part.lowercase(Locale.ROOT)
        if (symptomTerms.contains(term)) return@forEach
        if (symptomTerms.size >= MAX_SYMPTOMS) { full = true; return@forEach }
        symptomTerms.add(term)
    }
    if (full) toast("You can add up to $MAX_SYMPTOMS symptoms for now.")
    searchText = ""
    searchInput?.setText("")
    renderSymptomChips()
    runDifferential(false)
}

/** Chips plus the symptom currently being typed (while there is room), so results follow every keystroke. */
internal fun MainActivity.activeSymptomTerms(): List<String> {
    val terms = ArrayList(symptomTerms)
    val draft = searchText.trim().lowercase(Locale.ROOT)
    if (terms.size < MAX_SYMPTOMS && draft.length >= 3 && !terms.contains(draft)) terms.add(draft)
    return terms
}

internal fun MainActivity.onSearchTyping() {
    if (searchMode == 0) { runSearch(true); return }
    val raw = searchText
    if (raw.any { it == ',' || it == '+' || it == ';' }) {
        searchInput?.post { if (searchText == raw) commitSymptoms(raw) }
    } else {
        runDifferential(true)
    }
}

internal fun MainActivity.submitSearch() {
    if (searchMode == 1) { commitSymptoms(searchText); return }
    val q = searchText.trim()
    if (q.isBlank() && searchMode == 0) { runSearch(false); return }   // show saved lists, skip history write
    if (q.isNotBlank()) {
        history.removeAll { it.equals(q, ignoreCase = true) }
        history.add(0, q)
        while (history.size > 50) history.removeAt(history.size - 1)
        persist()
    }
    hideKeyboard()
    if (searchMode == 0) runSearch(false) else runDifferential(false)
}

/** Fills the Search tab with [text] and runs it (used by the history list). */
internal fun MainActivity.runSearchFor(text: String) {
    searchMode = 0
    searchText = text
    searchInput?.setText(text)
    searchInput?.setSelection(text.length)
    renderSearchBody()
}

/**
 * Entity types a search scope covers. ALL includes drug classes (CLS) so a
 * class name typed into plain search finds the class entity (M8 task 15);
 * member drugs are NOT expanded into plain results -- that would flood them
 * (e.g. every macrolide for "macrolide"). Members stay one tap away on the
 * class page / class browsing. Narrow scopes stay single-type.
 */
internal fun searchScopeTypes(scope: String): List<String> =
    if (scope == "ALL") listOf("ORG", "CON", "DRG", "CLS") else listOf(scope)

internal fun MainActivity.runSearch(debounce: Boolean) {
    val results = searchResults ?: return
    searchJob?.cancel()
    val text = searchText.trim()
    if (text.isBlank()) {
        searchList = null
        searchAdapter = null
        searchItems = emptyList()
        results.removeAllViews()
        results.addView(buildSavedSections())
        refreshSavedLists()
        return
    }
    val db = knowledge() ?: return
    val types = searchScopeTypes(searchScope)
    val spec = KnowledgeDb.BrowseSpec(types, text, deep = searchScope == "ORG")
    searchJob = lifecycleScope.launch {
        if (debounce) delay(SEARCH_DEBOUNCE)
        val (items, total) = withContext(Dispatchers.IO) {
            loadHomePageWithCount(db, spec)
        }
        if (searchResults !== results) return@launch
        showSearchResults(results, items, total, spec)
    }
}

private fun MainActivity.showSearchResults(results: LinearLayout, items: List<HomeItem>, total: Int, spec: KnowledgeDb.BrowseSpec) {
    results.removeAllViews()
    results.addView(TextView(this).apply {
        text = "$total ${if (total == 1) "result" else "results"}"
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(2), 0, dp(10))
    })
    if (items.isEmpty()) {
        searchList = null
        searchAdapter = null
        searchItems = emptyList()
        results.addView(emptyCard("No matching results", "Try another spelling, or widen the scope above."))
        return
    }
    // v40 (item 4): results recycle through a RecyclerView instead of eagerly inflating every
    // card into a LinearLayout. GridLayoutManager keeps the homeSpan() cards-per-row layout.
    val rv = RecyclerView(this).apply {
        layoutManager = GridLayoutManager(this@showSearchResults, homeSpan())
        isNestedScrollingEnabled = false   // hosted inside the panel's outer ScrollView; height wraps
        setHasFixedSize(false)
        adapter = SearchResultsAdapter(this@showSearchResults).also { searchAdapter = it }
    }
    searchRecycler = rv
    searchItems = items
    searchAdapter?.submit(items)
    results.addView(rv, LinearLayout.LayoutParams(-1, -2))
    val more = FrameLayout(this)
    results.addView(more, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
    var loadMore: () -> Unit = {}
    fun refreshMore() {
        more.removeAllViews()
        if (searchItems.size < total && searchItems.size < SEARCH_MAX_RESULTS) {
            more.addView(primaryButton("Show more (${total - searchItems.size} left)") { loadMore() },
                FrameLayout.LayoutParams(-1, dp(48)))
        } else if (total > searchItems.size) {
            more.addView(TextView(this).apply {
                text = "Showing the first $SEARCH_MAX_RESULTS results. Narrow the search or pick a scope above to see the rest."
                textSize = ts(TypeScale.SP_LABEL)
                setTextColor(muted())
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(4))
            }, FrameLayout.LayoutParams(-1, -2))
        }
    }
    loadMore = {
        val db = knowledge()
        if (db != null && searchItems.size < SEARCH_MAX_RESULTS) lifecycleScope.launch {
            val offset = searchItems.size
            val next = withContext(Dispatchers.IO) { loadHomePage(db, spec, offset) }
            if (searchRecycler !== rv) return@launch
            searchItems = searchItems + next
            searchAdapter?.append(next)
            if (next.isEmpty()) more.removeAllViews() else refreshMore()
        }
    }
    refreshMore()
}

private fun MainActivity.addResultCards(list: LinearLayout, items: List<HomeItem>) {
    val perRow = homeSpan()
    items.chunked(perRow).forEach { chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
        chunk.forEachIndexed { i, item ->
            val card = item.org?.let { organismCard(it) } ?: entityCard(item.row!!)
            row.addView(card, LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) marginStart = dp(8) })
        }
        for (x in chunk.size until perRow) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(8) })
        list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }
}

/** Redraws the result cards after a bookmark or comparison change, without searching again. */
internal fun MainActivity.rebindSearchResults() {
    // v40: search mode rebinds through the adapter; Symptoms (differential) mode still renders
    // via searchList/addResultCards, so fall back to the old path when there is no adapter.
    searchAdapter?.submit(searchItems) ?: run {
        val list = searchList ?: return
        list.removeAllViews()
        addResultCards(list, searchItems)
    }
}

internal fun MainActivity.runDifferential(debounce: Boolean) {
    val results = searchResults ?: return
    searchJob?.cancel()
    searchList = null
    searchItems = emptyList()
    val terms = activeSymptomTerms()
    if (terms.isEmpty()) {
        results.removeAllViews()
        results.addView(emptyCard("Symptom matcher", "Add one to $MAX_SYMPTOMS symptoms, for example fever, rash, joint pain. Results appear as soon as the first one is added."))
        return
    }
    val db = knowledge() ?: return
    searchJob = lifecycleScope.launch {
        if (debounce) delay(120L)
        val found = withContext(Dispatchers.IO) { differentialRows(db, terms) }
        if (searchResults !== results) return@launch
        results.removeAllViews()
        if (found.rows.isEmpty()) {
            results.addView(emptyCard("No conditions mention that yet", "Nothing in the library matches ${terms.joinToString(" + ")}. Try a more general term or remove one symptom."))
            return@launch
        }
        results.addView(TextView(this@runDifferential).apply {
            val n = found.rows.size
            this.text = if (found.matchedAll) "$n ${if (n == 1) "condition matches" else "conditions match"} ${if (terms.size == 1) "this symptom" else "all ${terms.size} symptoms"}"
            else "No condition matches all ${terms.size} symptoms. Showing $n matching ${found.best} of ${terms.size}, best first"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(muted())
            setPadding(0, 0, 0, dp(8))
        })
        val list = LinearLayout(this@runDifferential).apply { orientation = LinearLayout.VERTICAL }
        searchList = list
        searchItems = found.rows.map { HomeItem(null, it) }
        results.addView(list)
        addResultCards(list, searchItems)
    }
}

private class SymptomDoc(val row: KnowledgeDb.Row, val name: String, val tags: String, val summary: String, val clinical: String)
private class SymptomResult(val rows: List<KnowledgeDb.Row>, val matchedAll: Boolean, val best: Int)

@Volatile private var symptomIndex: Pair<KnowledgeRepository, List<SymptomDoc>>? = null

/** British/American spellings meet in the middle (dyspnoea/dyspnea, oedema/edema, anaemia/anemia). */
private fun symptomNorm(value: String): String = value.lowercase(Locale.ROOT).replace("oe", "e").replace("ae", "e")

/** Every condition is lower-cased and indexed once; later searches only run precompiled patterns over it. */
private fun symptomDocs(db: KnowledgeRepository): List<SymptomDoc> {
    symptomIndex?.takeIf { it.first === db }?.let { return it.second }
    val docs = db.browse(KnowledgeDb.BrowseSpec(listOf("CON")), 5000, 0).map { r ->
        SymptomDoc(r, symptomNorm(r.name), symptomNorm(r.tags), symptomNorm(r.summary), symptomNorm(db.clinicalFeatures(r.id).joinToString(" | ")))
    }
    symptomIndex = db to docs
    return docs
}

private fun symptomPattern(term: String): Regex? {
    val words = symptomNorm(term).split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return null
    return Regex("(?<![a-z0-9])" + words.joinToString("[^a-z0-9]+") { Regex.escape(it) })
}

/**
 * Conditions whose clinical features, name, tags or summary mention the symptoms (word-start match).
 * Conditions matching every symptom come first; if none do, the best partial tier is shown instead of an empty list.
 */
private fun differentialRows(db: KnowledgeRepository, terms: List<String>): SymptomResult {
    val patterns = terms.mapNotNull { symptomPattern(it) }
    if (patterns.isEmpty()) return SymptomResult(emptyList(), false, 0)
    class Scored(val row: KnowledgeDb.Row, val score: Int, val matched: Int)
    val scored = symptomDocs(db).mapNotNull { d ->
        var matched = 0
        var score = 0
        patterns.forEach { p ->
            val inClinical = p.containsMatchIn(d.clinical)
            val inName = p.containsMatchIn(d.name)
            val inTags = p.containsMatchIn(d.tags)
            val inSummary = p.containsMatchIn(d.summary)
            if (inClinical || inName || inTags || inSummary) {
                matched++
                score += (if (inName) 5 else 0) + (if (inClinical) 4 else 0) + (if (inTags) 3 else 0) + (if (inSummary) 1 else 0)
            }
        }
        if (matched == 0) null else Scored(d.row, score, matched)
    }
    val best = scored.maxOfOrNull { it.matched } ?: 0
    val rows = scored.filter { it.matched == best }
        .sortedWith(compareByDescending<Scored> { it.score }.thenBy { it.row.name })
        .take(40).map { it.row }
    return SymptomResult(rows, best == patterns.size, best)
}

// ── Omni path tab (drawn trident icon) ──
// Conditions are the main scope: their care paths are the structured content of this tab. One to six
// conditions — a single condition opens its care path (per-step summaries or the full tree), several
// open the phases side by side. Organisms and drugs keep the classic cross-entity comparison.

private fun MainActivity.renderCompareMode(col: LinearLayout) {
    col.addView(TextView(this).apply {
        text = "Conditions: select one to six. One condition opens its mind map in the Omni path tab; several show the timed phases side by side. Organisms and drugs compare side by side."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(12), 0, dp(6))
    })
    val selectedBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val compareActionHolder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    fun refreshSelected() {
        selectedBox.removeAllViews()
        val ids = selectedCompare.toList()
        val cat = ids.firstOrNull()?.let { categoryOfId(it) } ?: compareScope
        if (ids.isEmpty()) selectedBox.addView(emptyCard("Nothing selected yet",
            if (compareScope == "CON") "Search conditions below and add one to six of them: one opens its care path, several compare the timed phases side by side."
            else "Pick a category below and search to add items."))
        ids.forEach { id ->
            val idCat = categoryOfId(id)
            val name = (if (id.contains(':')) knowledge()?.entity(id)?.name else organism(id)?.optString("name")) ?: id
            selectedBox.addView(savedRow(omniPathRowIcon(typeColor(idCat)), name, typeLabel(idCat), trailing = savedDeleteAction {
                selectedCompare.remove(id); onSelectionChanged(); renderSearchBody()
            }) { openEntity(if (id.contains(':')) id else "ORG:$id") })
        }
        compareActionHolder.removeAllViews()
        when {
            ids.size >= 2 -> compareActionHolder.addView(primaryButton(
                if (cat == "CON") "Compare ${ids.size} care paths" else "Compare ${ids.size} selected items"
            ) { startCompare() }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
            ids.size == 1 && cat == "CON" -> compareActionHolder.addView(primaryButton("Open Omni path") { startCompare() }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
            else -> compareActionHolder.addView(TextView(this).apply {
                text = if (cat == "CON") "Select a condition to open its care path, or add more to compare."
                else "Select at least two items in the same category to compare."
                textSize = ts(TypeScale.SP_BODY_SM); setTextColor(muted()); setPadding(0, dp(8), 0, dp(8))
            })
        }
    }
    col.addView(selectedBox)
    col.addView(compareActionHolder)
    selectedCompare.firstOrNull()?.let { compareScope = categoryOfId(it) }
    if (compareScope != "CON" && compareScope != "DRG" && compareScope != "ORG") compareScope = "CON"
    col.addView(eyebrow("COMPARE FROM"), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18) })
    val scopeHolder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(scopeHolder, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
    val input = EditText(this).apply { isSingleLine = true; textSize = ts(TypeScale.SP_BODY_LG); setTextColor(fg()); setHintTextColor(muted()); background = rounded(surfaceSoft(), lineColor(), 13); setPadding(dp(14), 0, dp(14), 0) }
    col.addView(input, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(results, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
    var compareSearchJob: Job? = null
    fun updateResults() {
        results.removeAllViews()
        input.hint = "Search ${categoryPlural(compareScope)}…"
        val lockedCategory = selectedCompare.firstOrNull()?.let { categoryOfId(it) }
        if (lockedCategory != null && lockedCategory != compareScope) { results.addView(emptyCard("Different category selected", "Clear the current selection before comparing ${categoryPlural(compareScope)}. Comparisons cannot mix categories.")); return }
        val q = input.text.toString().trim()
        if (q.length < 2) { results.addView(emptyCard("Search ${categoryPlural(compareScope)}", "Type at least two characters to see matching ${categoryPlural(compareScope)}.")); return }
        val scope = compareScope
        // Search off the main thread with a small debounce: each keystroke must not run a query +
        // inflate organism profiles while the user is still typing.
        compareSearchJob?.cancel()
        compareSearchJob = lifecycleScope.launch {
            delay(COMPARE_SEARCH_DEBOUNCE)
            if (scope == "ORG") {
                val matches = withContext(Dispatchers.IO) { searchOrganisms(q, 35) }
                if (input.text.toString().trim() != q || compareScope != scope || (currentTab != TAB_SEARCH || searchMode != 2)) return@launch
                if (matches.isEmpty()) { results.addView(emptyCard("No matching organisms", "Try a shorter or alternate scientific name.")); return@launch }
                matches.forEach { org ->
                    val id = org.optString("id"); val picked = selectedCompare.contains(id)
                    results.addView(comparePickerRow(org, picked) {
                        if (picked) selectedCompare.remove(id) else if (selectedCompare.size < 6) selectedCompare.add(id) else { toast("You can compare up to 6 organisms"); return@comparePickerRow }
                        refreshSelected(); updateCompareBar(); updateResults()
                    })
                }
            } else {
                val rows = withContext(Dispatchers.IO) { knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf(scope), q), 35, 0).orEmpty() }
                if (input.text.toString().trim() != q || compareScope != scope || (currentTab != TAB_SEARCH || searchMode != 2)) return@launch
                if (rows.isEmpty()) { results.addView(emptyCard("No matching ${categoryPlural(scope)}", "Try a shorter or alternate name.")); return@launch }
                rows.forEach { row ->
                    val picked = selectedCompare.contains(row.id)
                    results.addView(compareEntityRow(row, picked) {
                        if (toggleCompare(row.id)) { refreshSelected(); updateCompareBar(); updateResults() }
                    })
                }
            }
        }
    }
    fun refreshScope() {
        scopeHolder.removeAllViews()
        val chips = listOf("CON" to "Conditions", "ORG" to "Organisms", "DRG" to "Drugs").map { (key, label) ->
            categoryChip(label, compareScope == key) {
                val locked = selectedCompare.firstOrNull()?.let { categoryOfId(it) }
                if (locked != null && locked != key) {
                    toast("Clear the current selection to compare ${categoryPlural(key)}.")
                } else if (compareScope != key) {
                    compareScope = key
                    input.setText("")
                    refreshScope(); updateResults()
                }
            }
        }
        scopeHolder.addView(chipFlow(chips))
    }
    input.addTextChangedListener(SimpleTextWatcher { updateResults() })
    val actions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(14), 0, 0) }
    actions.addView(textButton("＋  Add conditions or drugs from Explore") { selectTab(TAB_EXPLORE) })
    if (selectedCompare.isNotEmpty()) actions.addView(textButton("Clear selection") { selectedCompare.clear(); onSelectionChanged(); renderSearchBody() })
    col.addView(actions)
    refreshSelected(); refreshScope(); updateResults()
}

// ── Options tab ──

internal fun MainActivity.buildOptionsPanel(): View {
    val (scroll, col) = panelScroll()
    panelTitle(col, "OMNI PATH", "Settings", "Appearance, your saved data and information about this build.")

    fun heading(text: String) = col.addView(TextView(this).apply {
        this.text = text
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(22), 0, dp(10))
    })

    heading("Appearance")
    col.addView(themeToggleRow())
    col.addView(primaryButton("Open theme studio") { showThemeStudio() }.apply {
        layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) }
    })

    heading("Saved on this device")
    col.addView(menuTitleRow("Search history", "${history.size} ${if (history.size == 1) "search" else "searches"}", "Clear") {
        history.clear(); persist(); selectTab(TAB_OPTIONS)
    })
    col.addView(menuTitleRow("Bookmarks", "${bookmarks.size} saved", "Clear") {
        bookmarks.clear(); persist(); rebindCards(); selectTab(TAB_OPTIONS)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    col.addView(menuTitleRow("Recently viewed", "${recent.size} ${if (recent.size == 1) "page" else "pages"}", "Clear") {
        recent.clear(); persist(); selectTab(TAB_OPTIONS)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    col.addView(textButton("Reset local settings") {
        history.clear(); bookmarks.clear(); recent.clear(); selectedCompare.clear()
        getPreferences(0).edit().remove("dark").removeOrderedList("history").removeOrderedList("bookmarks").removeOrderedList("recent").remove("mainCat").apply()
        dark = false
        mainCat = "CON"
        resetThemeValues()
        buildUi()
        renderHome(false)
    }, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
    col.addView(TextView(this).apply {
        text = "Theme, searches, bookmarks and recent pages are stored only on this device."
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setPadding(0, dp(6), 0, 0)
    })

    heading("Move your data / backup")
    col.addView(menuTitleRow("Export migration bundle", "Bookmarks, history, care paths and theme", "Export") {
        launchMigrationExport()
    })
    col.addView(menuTitleRow("Import migration bundle", "From the previous Omni Path app", "Import") {
        launchMigrationImport()
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    col.addView(TextView(this).apply {
        text = "Moving to this app: export a bundle in the previous app, import it here, and keep the previous app installed until you have checked your data."
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(6), 0, 0)
    })

    heading("Database updates")
    val dbPrefs = getSharedPreferences("knowledge_meta", Context.MODE_PRIVATE)
    val dbBuild = knowledge()?.meta("build_id").orEmpty()
    val dbSchema = knowledge()?.meta("schema").orEmpty()
    val dbSeq = knowledge()?.meta("build_seq").orEmpty()
    val lastUpdate = dbPrefs.getString("last_update_summary", "").orEmpty()
    val lastUpdateError = dbPrefs.getString("last_update_error", "").orEmpty()
    col.addView(TextView(this).apply {
        text = buildString {
            append("Offline database")
            if (dbBuild.isNotBlank()) append(" · ").append(dbBuild.take(18))
            if (dbSchema.isNotBlank()) append(" · schema ").append(dbSchema)
            if (dbSeq.isNotBlank()) append(" · sequence ").append(dbSeq)
            append("\nControlled incremental updates are verified before they apply, ")
            append("keep the previous database for rollback, and never touch your ")
            append("bookmarks, history or saved care paths.")
            if (lastUpdate.isNotBlank()) append("\nLast update: ").append(lastUpdate)
            if (lastUpdateError.isNotBlank()) {
                append("\nLast update was rejected and the installed database was kept: ")
                append(lastUpdateError)
            }
        }
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(10))
    })
    col.addView(primaryButton("Import database update package") {
        launchDatabaseUpdateImport()
    }.apply {
        layoutParams = LinearLayout.LayoutParams(-1, dp(48))
    })

    heading("Guided tour")
    col.addView(menuTitleRow("Guided tour", "5-card introduction", "Replay") {
        showFirstRunDemo(force = true)
    })
    heading("Page guides")
    col.addView(TextView(this).apply {
        text = "What each page does, shown as a picture of the page. Tap a guide to replay its short walkthrough."
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(12))
    })
    col.addView(pageGuidesSection())

    heading("About this reference")
    col.addView(libraryStats())
    val k = knowledge()
    val version = try { packageManager.getPackageInfo(packageName, 0).versionName ?: "" } catch (_: Exception) { "" }
    val built = k?.meta("built").orEmpty()
    val buildId = k?.meta("build_id").orEmpty()
    col.addView(TextView(this).apply {
        text = buildString {
            append("Omni Path")
            if (version.isNotBlank()) append(" ").append(version)
            append(" · offline reference")
            if (built.isNotBlank()) append("\nDatabase built ").append(built)
            if (buildId.isNotBlank()) append(" · ").append(buildId.take(14))
        }
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(12), 0, 0)
    })
    val note = k?.meta("disclaimer").orEmpty()
    if (note.isNotBlank()) col.addView(TextView(this).apply {
        text = note
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.15f)
        setPadding(0, dp(10), 0, 0)
    })
    return scroll
}
