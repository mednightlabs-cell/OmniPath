package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.content.Context
import android.graphics.Typeface
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * v39 Omni path tab: a search bar on top and the mind map loaded directly below it. The map opens at once
 * on the last condition you viewed (or the one you picked); typing in the bar lists matching conditions over
 * the map, and choosing one loads its map in place. Comparing lives in the Search tab (third option).
 */
internal fun MainActivity.buildOmniPathPanel(): View {
    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(bg())
        setPadding(dp(12), dp(10), dp(12), 0)
    }

    // search bar
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(15), 0, dp(6), 0)
        background = shadowedRounded(cardBg(), blend(lineColor(), primary(), 0.30f), 16, 5)
        elevation = dp(5).toFloat()
    }
    box.addView(TextView(this).apply {
        text = "\u2315"
        textSize = ts(TypeScale.SP_NAV_ICON)
        setTextColor(primary())
        gravity = Gravity.CENTER
    }, LinearLayout.LayoutParams(dp(30), dp(52)))
    val input = EditText(this).apply {
        isSingleLine = true
        textSize = ts(TypeScale.SP_UI)
        setTextColor(fg())
        setHintTextColor(muted())
        hint = "Search a condition to map\u2026"
        inputType = InputType.TYPE_CLASS_TEXT
        background = null
        setPadding(dp(8), 0, dp(8), 0)
    }
    box.addView(input, LinearLayout.LayoutParams(0, dp(52), 1f))
    val clear = TextView(this).apply {
        text = "\u2715"
        textSize = ts(TypeScale.SP_UI)
        setTextColor(muted())
        gravity = Gravity.CENTER
        visibility = View.GONE
        contentDescription = "Clear search"
    }
    box.addView(clear, LinearLayout.LayoutParams(dp(44), dp(52)))
    root.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })

    // condition title row
    val title = TextView(this).apply {
        textSize = ts(TypeScale.SP_ITEM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    val open = detailAction("Open page") { omniId?.let { openEntity(it) } }
    val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; visibility = View.GONE }
    titleRow.addView(omniPathRowIcon(typeColor("CON")), LinearLayout.LayoutParams(dp(27), dp(27)))
    titleRow.addView(title, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8); marginEnd = dp(8) })
    titleRow.addView(open)
    root.addView(titleRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })

    // body: the map, with the results list laid over it while searching
    val body = FrameLayout(this)
    root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))
    val mapLayer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val bar = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    mapLayer.addView(bar, LinearLayout.LayoutParams(-1, -2))
    val sv = ScrollView(this).apply { clipToPadding = false }
    val host = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 0, 0, dp(24)) }
    sv.addView(host, FrameLayout.LayoutParams(-1, -2))
    mapLayer.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
    body.addView(mapLayer, FrameLayout.LayoutParams(-1, -1))

    val resultsSv = ScrollView(this).apply { setBackgroundColor(bg()); visibility = View.GONE }
    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(6), 0, dp(28)) }
    resultsSv.addView(results, FrameLayout.LayoutParams(-1, -2))
    body.addView(resultsSv, FrameLayout.LayoutParams(-1, -1))

    val store = paths()
    var loadSeq = 0

    // Empty/select state: shown after Clear map, and on entry when the map was cleared
    // and nothing new has been selected since (mtStartId).
    fun showEmptyMap() {
        omniPanelLoaded = true
        bar.removeAllViews()
        host.removeAllViews()
        host.addView(
            emptyCard("No condition selected", "Search a condition above to draw its mind map."),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) }
        )
    }

    // Clear map (toolbar in MindTreeView): clears the selected condition, title and
    // search back to the empty/select state. Clinical/local path data is untouched;
    // MindTreeView has already reset its tap/zoom state and set the cleared sentinel.
    fun clearMap() {
        loadSeq++
        omniId = null
        omniPanelForId = null
        omniPanelRevision = -1L
        title.text = ""
        titleRow.visibility = View.GONE
        input.setText("")
        resultsSv.visibility = View.GONE
        showEmptyMap()
    }

    fun loadMap(id: String) {
        val k = knowledge() ?: return
        val entity = k.entity(id) ?: return
        omniId = entity.id
        omniPanelForId = entity.id
        // Not loaded until renderMindTree actually runs: if the user switches
        // tab mid-load, the render is dropped and the panel must rebuild (and
        // reload) on return rather than reuse the stuck placeholder.
        omniPanelLoaded = false
        val loadRevision = PathStore.localPathRevision(entity.id)
        omniPanelRevision = loadRevision
        title.text = entity.name
        titleRow.visibility = View.VISIBLE
        val seq = ++loadSeq
        bar.removeAllViews()
        host.removeAllViews()
        // v56 problem 9: real loading elements (spinner + tree-shaped skeleton)
        // from the tap until the map lands, not a bare text line on a blank host.
        host.addView(mapLoadingPlaceholder(entity.name), LinearLayout.LayoutParams(-1, -2))
        lifecycleScope.launch {
            // Model AND stage derivation off the main thread: buildMindStagesCached
            // warms the cache here, so renderMindTree's synchronous view build is the
            // only main-thread work left and the placeholder keeps animating meanwhile.
            val model = withContext(Dispatchers.IO) {
                loadPathModel(k, store, entity).also { buildMindStagesCached(it) }
            }
            if (isFinishing || currentTab != TAB_COMPARE || seq != loadSeq) return@launch
            // Post so the placeholder gets its frame before the heavy tree build.
            host.post {
                if (isFinishing || currentTab != TAB_COMPARE || seq != loadSeq) return@post
                bar.removeAllViews()
                host.removeAllViews()
                renderMindTree(host, model, bar) { clearMap() }
                omniPanelRevision = loadRevision
                omniPanelLoaded = true
            }
        }
    }

    fun hideKeyboard() {
        input.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(input.windowToken, 0)
    }

    var job: Job? = null
    fun update() {
        val q = input.text.toString().trim()
        clear.visibility = if (input.text.isNullOrEmpty()) View.GONE else View.VISIBLE
        job?.cancel()
        if (q.length < 2) { resultsSv.visibility = View.GONE; return }
        val k = knowledge() ?: return
        job = lifecycleScope.launch {
            delay(180)
            val rows = withContext(Dispatchers.IO) { k.browse(KnowledgeDb.BrowseSpec(listOf("CON"), q), 30, 0) }
            if (isFinishing || currentTab != TAB_COMPARE) return@launch
            results.removeAllViews()
            resultsSv.visibility = View.VISIBLE
            if (rows.isEmpty()) results.addView(emptyCard("No matching conditions", "Try a shorter or alternate name."))
            rows.forEach { row ->
                results.addView(savedRow(omniPathRowIcon(typeColor("CON")), row.name, row.subtitle.substringBefore(" \u2014 ")) {
                    input.setText("")
                    resultsSv.visibility = View.GONE
                    hideKeyboard()
                    loadMap(row.id)
                })
            }
        }
    }
    input.addTextChangedListener(SimpleTextWatcher { update() })
    clear.setOnClickListener { input.setText(""); hideKeyboard() }

    // the map loads straight away: the chosen condition, else the last viewed one, else the
    // first selected, else a default — unless the map was cleared and nothing new selected
    val k = knowledge()
    val fallback = recent.firstOrNull { it.startsWith("CON:") }
        ?: selectedCompare.firstOrNull { categoryOfId(it) == "CON" }
        ?: "CON:acute-rheumatic-fever"
    val first = mtStartId(omniId, mtFor, fallback)
    if (first == null) {
        showEmptyMap()
    } else {
        val start = if (k?.entity(first) != null) first
        else k?.browse(KnowledgeDb.BrowseSpec(listOf("CON"), ""), 1, 0)?.firstOrNull()?.id
        if (start != null) loadMap(start)
        else host.addView(emptyCard("No conditions available", "The knowledge database could not be read."))
    }
    return root
}
