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

// Comparison pickers and side-by-side comparison screens.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.showComparisonPicker() {
    if (selectedCompare.any { categoryOfId(it) != "ORG" }) selectedCompare.clear()
    // Activity overlay instead of a floating Dialog: the picker uses weighted, zero-height
    // children that collapse to nothing (blank window) inside a wrap-content Dialog.
    compareDialog?.dismiss()
    closeComparisonOverlay()
    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        clipToOutline = true
    }
    val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(19), dp(16), dp(14), dp(14)) }
    head.addView(eyebrow("COMPARISON"), LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(iconAction("×", fg(), false, "Close comparison") { hideKeyboard(); closeComparisonOverlay() })
    surface.addView(head)
    surface.addView(divider())

    val picker = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        minimumHeight = dp(420)
        setPadding(dp(22), dp(20), dp(22), dp(20))
    }
    picker.addView(eyebrow("SEARCH TO COMPARE"))
    picker.addView(TextView(this).apply {
        text = "Select organisms"
        textSize = ts(TypeScale.SP_HEAD_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(5), 0, dp(5))
    })
    picker.addView(TextView(this).apply {
        text = "Search the full pathogen library, select two or more organisms, then generate a concise cross-pathogen summary."
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
    })
    val input = EditText(this).apply {
        hint = "Search organisms to compare…"
        setHintTextColor(muted())
        setTextColor(fg())
        textSize = ts(TypeScale.SP_BODY_MD)
        background = roundedBackground(surfaceSoft(), lineColor(), 13)
        setSingleLine(true)
        setPadding(dp(14), 0, dp(14), 0)
    }
    picker.addView(input, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(18) })
    val selectedBox = wrapRow()
    picker.addView(selectedBox, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    val resultScroll = ScrollView(this).apply { isFillViewport = false; minimumHeight = dp(150) }
    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    resultScroll.addView(results)
    picker.addView(resultScroll, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(7) })

    val footer = LinearLayout(this).apply { gravity = Gravity.END; setPadding(0, dp(12), 0, 0) }
    val compareAction = primaryButton("Compare") { if (selectedCompare.size >= 2) { hideKeyboard(); closeComparisonOverlay(); showComparison() } else toast("Select at least two organisms") }
    compareAction.alpha = if (selectedCompare.size >= 2) 1f else 0.45f
    footer.addView(compareAction)
    picker.addView(footer)
    surface.addView(picker, LinearLayout.LayoutParams(-1, -1))

    var pickerSearchJob: Job? = null
    fun updatePicker() {
        selectedBox.removeAllViews()
        if (selectedCompare.isEmpty()) selectedBox.addView(noTags("Select at least two organisms."))
        selectedCompare.forEach { id ->
            organism(id)?.let { organism ->
                selectedBox.addView(selectedChip(organism.optString("name")) {
                    selectedCompare.remove(id)
                    updatePicker()
                    compareAction.alpha = if (selectedCompare.size >= 2) 1f else 0.45f
                    updateCompareBar()
                })
            }
        }
        results.removeAllViews()
        val q = input.text.toString()
        // Profile inflation for up to 40 organisms must not run on the main thread per keystroke.
        pickerSearchJob?.cancel()
        pickerSearchJob = lifecycleScope.launch {
            delay(220)
            val matches = withContext(Dispatchers.IO) { searchOrganisms(q, 40) }
            if (input.text.toString() != q || comparisonOverlay == null) return@launch
            matches.forEach { organism ->
                val picked = selectedCompare.contains(organism.optString("id"))
                results.addView(comparePickerRow(organism, picked) {
                    if (picked) selectedCompare.remove(organism.optString("id"))
                    else if (selectedCompare.size < 6) selectedCompare.add(organism.optString("id"))
                    else { toast("You can compare up to 6 organisms"); return@comparePickerRow }
                    updatePicker(); updateCompareBar()
                })
            }
            if (results.childCount == 0) results.addView(noTags("No matching organisms."))
        }
    }
    input.addTextChangedListener(SimpleTextWatcher { updatePicker() })
    comparisonOverlay = presentContentOverlay(surface, 760, 82) { hideKeyboard(); closeComparisonOverlay() }
    updatePicker()
}

internal fun MainActivity.showComparison() {
    val selectedIds = selectedCompare.toList()
    if (selectedIds.size < 2) {
        toast("Select at least two organisms")
        return
    }
    lifecycleScope.launch {
        // The full organism profiles are zlib blobs parsed to JSON; load them off the main thread.
        val chosen = withContext(Dispatchers.IO) { selectedIds.mapNotNull { organism(it) } }
        if (isFinishing) return@launch
        if (chosen.size < 2) {
            toast("The selected organisms could not be loaded. Please select them again.")
            return@launch
        }
    val columns = chosen.mapIndexed { i, o ->
        val oid = o.optString("id")
        CmpColumn("ORG:$oid", o.optString("name"), typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType")), cmpColor(i)) {
            openEntity("ORG:$oid")
        }
    }
    val rows = commonComparisonRows(chosen).map { (title, values) ->
        title to chosen.indices.map { i -> cmpClip(values.getOrNull(i).orEmpty()) }
    }
    showCompareSheet(
        "CROSS-PATHOGEN COMPARISON", typeColor("ORG"), "Compare ${chosen.size} organisms",
        "Shared normalized concepts and key reference information. Tap a name to open its page.",
        columns, rows,
        listOf<Pair<String, () -> Unit>>(
            "Print / PDF" to { exportComparison(chosen) },
            "TXT" to { createFile("text/plain", "omni-path-comparison.txt", comparisonText(chosen)) },
            "DOCX" to { createBinaryFile(DOCX_MIME, "omni-path-comparison.docx", docxBytes(comparisonText(chosen))) },
            "Share" to { share("Omni Path — Comparison", comparisonText(chosen)) }
        ),
        null
    )
    }
}

internal fun MainActivity.cmpColor(i: Int): Int {
    val palette = listOf(primary(), typeColor("ORG"), typeColor("DRG"), accent(), compareBlueColor(), comparePinkColor())
    return palette[i % palette.size]
}

internal fun MainActivity.cmpClip(t: String): String = cmpClip(t, 1200)

internal fun MainActivity.cmpClip(t: String, cap: Int): String {
    val v = t.trim()
    if (v.isEmpty()) return "—"
    return if (v.length > cap) v.take(cap - 1).trimEnd() + "…" else v
}

internal fun MainActivity.cmpLabel(c: CmpColumn): TextView = TextView(this).apply {
    val sb = android.text.SpannableStringBuilder("● " + c.name)
    sb.setSpan(android.text.style.ForegroundColorSpan(c.color), 0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    text = sb
    textSize = ts(TypeScale.SP_LABEL)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(fg())
    maxLines = 2
    ellipsize = android.text.TextUtils.TruncateAt.END
    setLineSpacing(0f, 1.15f)
    setPadding(0, 0, 0, dp(5))
}

internal fun MainActivity.cmpValue(t: String): TextView = TextView(this).apply {
    text = t
    textSize = ts(TypeScale.SP_BODY_SM_LG)
    setTextColor(if (t == "—") muted() else fg())
    setLineSpacing(0f, 1.28f)
}

internal fun MainActivity.showCompareSheet(
    eyebrowText: String, accentC: Int, title: String, subtitle: String,
    columns: List<CmpColumn>, rows: List<Pair<String, List<String>>>,
    actions: List<Pair<String, () -> Unit>>, topControl: (() -> View)?,
    appendBlocks: List<() -> View> = emptyList()
) {
    closeComparisonOverlay()
    compareDialog?.dismiss()
    val stacked = if (cmpLayoutPref >= 0) cmpLayoutPref == 1 else columns.size > 3

    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        isClickable = true
        isFocusable = true
        setOnClickListener { /* Keep taps inside the panel. */ }
    }
    val head = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(19), dp(16), dp(14), dp(14))
    }
    head.addView(eyebrow(eyebrowText).apply { setTextColor(accentC) }, LinearLayout.LayoutParams(0, -2, 1f))
    if (actions.isNotEmpty()) {
        val actionScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val actionBox = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        actions.forEach { (label, run) -> actionBox.addView(detailAction(label) { run() }) }
        actionScroll.addView(actionBox, ViewGroup.LayoutParams(-2, -2))
        head.addView(actionScroll, LinearLayout.LayoutParams(0, dp(44), 2f))
    }
    head.addView(iconAction("×", fg(), false, "Close comparison") { closeComparisonOverlay() })
    surface.addView(head, LinearLayout.LayoutParams(-1, -2))
    surface.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)))

    val scroll = ScrollView(this).apply {
        clipToPadding = false
        isFillViewport = true
        isVerticalScrollBarEnabled = true
        setBackgroundColor(Color.TRANSPARENT)
    }
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(21), dp(20), dp(21), dp(36))
    }
    body.addView(TextView(this).apply {
        text = title
        textSize = ts(TypeScale.SP_HEAD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    body.addView(TextView(this).apply {
        text = subtitle
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(6), 0, dp(14))
    })
    if (topControl != null) body.addView(topControl(), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

    val legend = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    columns.forEach { c ->
        legend.addView(TextView(this).apply {
            text = c.name
            textSize = ts(TypeScale.SP_LABEL)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(onColor(c.color))
            minHeight = dp(36)
            gravity = Gravity.CENTER
            setPadding(dp(13), dp(7), dp(13), dp(7))
            background = roundedBtn(c.color, Color.TRANSPARENT, 99)
            isClickable = true
            setOnClickListener { c.onOpen() }
        })
    }
    body.addView(legend, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
    body.addView(segmented(listOf("Side by side", "Stacked"), if (stacked) 1 else 0) { i ->
        cmpLayoutPref = i
        showCompareSheet(eyebrowText, accentC, title, subtitle, columns, rows, actions, topControl, appendBlocks)
    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

    rows.forEach { (heading, cells) ->
        val card = detailCardContainer(heading)
        if (!stacked) {
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
            cells.forEachIndexed { i, cellText ->
                val col = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(if (i == 0) 0 else dp(12), 0, 0, 0)
                }
                col.addView(cmpLabel(columns[i]))
                col.addView(cmpValue(cellText))
                line.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
            }
            card.content.addView(line)
        } else {
            cells.forEachIndexed { i, cellText ->
                card.content.addView(cmpLabel(columns[i]).apply { setPadding(0, if (i == 0) 0 else dp(12), 0, dp(3)) })
                card.content.addView(cmpValue(cellText))
            }
        }
        body.addView(card)
    }
    if (rows.isEmpty()) {
        body.addView(emptyCard("No shared fields", "No shared fields were found for these selections."))
    }
    // Optional blocks appended after the rows (e.g. the care-path comparison's tappable
    // "Also mentioned in" links — the cross-reference sections survive the path-first redesign).
    appendBlocks.forEach { block -> body.addView(block()) }

    scroll.addView(body, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    surface.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
    comparisonOverlay = presentContentOverlay(surface, 900, 90) { closeComparisonOverlay() }
}

internal fun MainActivity.commonComparisonRows(chosen: List<JSONObject>): List<Pair<String, List<String>>> {
    val defs = listOf(
        "Transmission" to "transmission",
        "Clinical syndromes" to "conditions",
        "Diagnostic methods" to "diagnostic",
        "Treatment modalities" to "treatment",
        "Resistance" to "resistance",
        "Prevention" to "prevention",
        "Morphology" to "morphology",
        "Replication / life cycle" to "replication"
    )
    return defs.map { (title, key) ->
        title to chosen.map { organism ->
            val labels = organism.optJSONObject("facetLabels")
            val facets = organism.optJSONObject("facets")
            val array = labels?.optJSONArray(key)?.takeIf { it.length() > 0 }
                ?: facets?.optJSONArray(key)
            if (array == null || array.length() == 0) "—"
            else (0 until min(8, array.length()))
                .map { pretty(array.optString(it)) }
                .filter(String::isNotBlank)
                .joinToString(" · ")
                .ifBlank { "—" }
        }
    }
}

internal fun MainActivity.categoryOfId(id: String): String = when {
    id.startsWith("CON:") -> "CON"
    id.startsWith("DRG:") -> "DRG"
    id.startsWith("CLS:") -> "CLS"
    else -> "ORG"
}

internal fun MainActivity.categoryPlural(cat: String): String = when (cat) {
    "CON" -> "conditions"
    "DRG" -> "drugs"
    "CLS" -> "drug classes"
    else -> "organisms"
}

/** Adds/removes an item from the comparison set. Only items of one category can be compared together. */
internal fun MainActivity.toggleCompare(id: String): Boolean {
    if (selectedCompare.contains(id)) {
        selectedCompare.remove(id)
        return true
    }
    val first = selectedCompare.firstOrNull()
    if (first != null && categoryOfId(first) != categoryOfId(id)) {
        toast("Only ${categoryPlural(categoryOfId(first))} can be added to this comparison. Clear it to compare ${categoryPlural(categoryOfId(id))}.")
        return false
    }
    if (selectedCompare.size >= 6) {
        toast("You can compare up to 6 items.")
        return false
    }
    selectedCompare.add(id)
    return true
}

internal fun MainActivity.startCompare() {
    val first = selectedCompare.firstOrNull() ?: return
    when (categoryOfId(first)) {
        // Conditions compare as structured care paths (the treemap tab's main content);
        // organisms and drugs keep the classic cross-entity comparison.
        "CON" -> showPathComparison()
        "ORG" -> showComparison()
        else -> showEntityComparison()
    }
}

// ── side-by-side comparison for conditions and drugs ──
internal fun MainActivity.stripLinks(markup: String): String =
    markup.replace(Regex("\u27e6[^|\u27e7]*\\|([^\u27e7]*)\u27e7"), "\$1")

internal fun MainActivity.comparisonCell(text: String): String {
    val t = stripLinks(text).trim()
    if (t.isEmpty()) return "—"
    return if (t.length > 900) t.take(899).trimEnd() + "…" else t
}

/**
 * The single entity-comparison export text behind Print/PDF, TXT, DOCX and
 * Share (6C task 18 export parity with the organism and care-path
 * comparisons). Pure, so the parity is unit-testable: every format consumes
 * this exact string, built from rows whose section bodies were already
 * Krabbe-gated at load in [showEntityComparison]. Needs-review only.
 */
internal fun entityComparisonText(
    plural: String,
    names: List<String>,
    rows: List<Pair<String, List<String>>>
): String = buildString {
    append("Omni Path — comparison of ").append(plural).append("\n\n")
    rows.forEach { (title, cells) ->
        append(title.uppercase(Locale.US)).append('\n')
        names.forEachIndexed { i, name ->
            append("  ").append(name).append(": ").append(cells.getOrNull(i) ?: "—").append('\n')
        }
        append('\n')
    }
    append("Needs-review content — verify before clinical use.")
}

internal fun MainActivity.showEntityComparison() {
    val k = knowledgeOrToast() ?: return
    val ids = selectedCompare.toList()
    if (ids.size < 2) { toast("Select at least two items to compare."); return }
    val type = categoryOfId(ids[0])
    if (ids.any { categoryOfId(it) != type }) { toast("Only items from the same category can be compared."); return }
    lifecycleScope.launch {
        // Sections (zlib) and relations come from SQLite; fetch them off the main thread.
        val loaded = withContext(Dispatchers.IO) {
            val ents = ids.mapNotNull { k.entity(it) }
            if (ents.size < 2) null else {
                fun perspKey(e: KnowledgeDb.Entity): String {
                    val ps = k.perspectives(e.id)
                    return ps.firstOrNull { it.key.startsWith(cmpAge) }?.key ?: ps.firstOrNull()?.key ?: "main"
                }
                // Krabbe vaccine warning gate (HumanSignOffGate.kt): compare
                // columns must not show the unsigned caution either.
                val secs = ents.map { e -> k.sections(e.id, perspKey(e)).associate {
                    it.heading to suppressUnsignedKrabbeVaccineWarning(e.id, it.body) } }
                val linked = relGroups(type).filter { it.first != "MENTIONS" && it.first != "MENTIONED_IN" }.take(3).map { (rel, label) ->
                    label to ents.map { e -> k.related(e.id, rel, 10).joinToString(", ") { it.name } }
                }
                Triple(ents, secs, linked)
            }
        }
        if (isFinishing) return@launch
        if (loaded == null) { toast("The selected items could not be loaded. Please select them again."); return@launch }
        val (ents, secs, linked) = loaded

        val headings = LinkedHashSet<String>()
        secs.forEach { m -> headings.addAll(m.keys) }
        val rows = ArrayList<Pair<String, List<String>>>()
        headings.forEach { h -> rows.add(h to secs.map { m -> comparisonCell(m[h] ?: "") }) }
        linked.forEach { (label, cells) ->
            if (cells.any { it.isNotBlank() }) rows.add(("Linked: $label") to cells.map { it.ifBlank { "—" } })
        }
    // One shared export text for every format (task 18 parity); rows are
    // built from the Krabbe-gated section bodies loaded above.
    val shareText = entityComparisonText(categoryPlural(type), ents.map { it.name }, rows)
    val exportBase = "omni-path-" + categoryPlural(type).replace(' ', '-') + "-comparison"
    val columns = ents.mapIndexed { i, e ->
        CmpColumn(e.id, e.name, e.subtitle.substringBefore(" — "), cmpColor(i)) { openEntity(e.id) }
    }
    fun ageToggle(): View = segmented(listOf("Adult view", "Paediatric view"), if (cmpAge == "adult") 0 else 1) { i ->
        cmpAge = if (i == 0) "adult" else "paeds"
        showEntityComparison()
    }
    showCompareSheet(
        "COMPARE · " + categoryPlural(type).uppercase(Locale.US), typeColor(type),
        "Compare ${ents.size} ${categoryPlural(type)}",
        "Same-category comparison. Long text is shortened here; tap a name to open the full page.",
        columns, rows,
        // Same four flat detail-action chips, in the same order, as the
        // organism and care-path comparisons (shared palette, no gradients,
        // no new animation): Print/PDF, TXT, DOCX, Share — all consuming
        // the one shareText above.
        listOf<Pair<String, () -> Unit>>(
            "Print / PDF" to { printPdf("Comparison of " + categoryPlural(type), shareText) },
            "TXT" to { createFile("text/plain", "$exportBase.txt", shareText) },
            "DOCX" to { createBinaryFile(DOCX_MIME, "$exportBase.docx", docxBytes(shareText)) },
            "Share" to { share("Omni Path — Comparison", shareText) }
        ),
        if (type == "CON") ::ageToggle else null
    )
    }
}

// ───────────── care-path comparison (schema v7) ─────────────
// The treemap tab's main content: a condition's care path IS structured information (timed phases,
// a tree of steps, dosing rows, findings, provenance), so the comparison renders that data — not
// vague section prose. One to six conditions: a single condition opens the interactive workbench
// (PathScreen.kt), several open this sheet with one column per condition and one row per phase.
// The per-step summaries (path_attr key 'summary') are the default cell content; "Full detail"
// swaps in the complete structured tree. The cross-reference links survive as the tappable
// "Also mentioned in" block below the phases.

internal fun MainActivity.showPathComparison() {
    val k = knowledgeOrToast() ?: return
    val store = paths()
    if (store == null) { toast("The care-path store is not available."); return }
    val ids = selectedCompare.filter { categoryOfId(it) == "CON" }
    if (ids.isEmpty()) { toast("Select a condition to open its care path."); return }
    lifecycleScope.launch {
        // Trees, child content, summaries and the mention links load in one background pass.
        val models = withContext(Dispatchers.IO) {
            ids.mapNotNull { id -> k.entity(id)?.let { loadPathModel(k, store, it) } }
        }
        if (isFinishing) return@launch
        if (models.isEmpty()) { toast("The selected conditions could not be loaded."); return@launch }
        // "Also mentioned in" cross-references, preloaded off the main thread so the sheet builds
        // from data only.
        val mentions = withContext(Dispatchers.IO) {
            models.associate { it.e.id to k.related(it.e.id, "MENTIONED_IN", 24) }
        }
        if (isFinishing) return@launch
        if (models.size == 1) {
            omniId = models[0].e.id
            selectTab(TAB_COMPARE)
        } else {
            showPathComparisonSheet(models, mentions)
        }
    }
}

private fun MainActivity.showPathComparisonSheet(models: List<PathModel>, mentions: Map<String, List<KnowledgeDb.Related>>) {
    val columns = models.mapIndexed { i, m ->
        CmpColumn(m.e.id, m.e.name, m.e.subtitle.substringBefore(" — "), cmpColor(i)) { openEntity(m.e.id) }
    }
    fun openSheet() {
        val full = cmpPathView == 1
        val cap = if (full) 2600 else 1400
        // Phases merge over all conditions in shipped order ('Hour 0 · Recognise' and 'Recognise'
        // share a row); conditions without a phase show a dash.
        fun phaseTitle(ph: PathStep): String = ph.title.substringAfter("· ").trim().ifBlank { ph.title }
        val seen = LinkedHashMap<String, Pair<String, String>>()
        models.forEach { m ->
            shippedRoots(m).forEach { ph ->
                val t = phaseTitle(ph)
                val key = t.lowercase(Locale.US)
                if (!seen.containsKey(key)) seen[key] = Pair(t, ph.timingLabel)
            }
        }
        val rows = ArrayList<Pair<String, List<String>>>()
        rows.add("Path overview" to models.map { m ->
            val phases = m.shipped.count { it.isPhase }
            val steps = m.shipped.count { !it.isPhase }
            val drafts = m.shipped.count { it.isDraft }
            buildString {
                append(if (phases > 0) "$phases phases · $steps timed steps" else "No bundled care path")
                if (drafts > 0) append(" · $drafts review draft${if (drafts == 1) "" else "s"}")
            }
        })
        seen.forEach { (key, titleTiming) ->
            val (title, timing) = titleTiming
            val cells = models.map { m ->
                val ph = shippedRoots(m).firstOrNull { phaseTitle(it).lowercase(Locale.US) == key }
                    ?: return@map "—"
                cmpClip(pathPhaseCell(m, ph, full), cap)
            }
            rows.add((title + (if (timing.isNotBlank()) "  ·  $timing" else "")) to cells)
        }
        val shareText = buildString {
            append("Omni Path — care path comparison (${models.size} conditions, " +
                    (if (full) "full detail" else "per-step summaries") + ")\n\n")
            rows.forEach { (heading, cells) ->
                append(heading.uppercase(Locale.US)).append('\n')
                models.forEachIndexed { i, m -> append("  ").append(m.e.name).append(": ").append(cells[i]).append('\n') }
                append('\n')
            }
            append("Derived review drafts — every step quotes the bundled sources; verify before clinical use.")
        }
        showCompareSheet(
            "COMPARE · CARE PATHS", typeColor("CON"),
            "Care path comparison — ${models.size} conditions",
            "The structured care-path data: phases are rows, timing and tree order preserved. Toggle between per-step summaries and the full structured tree; tap a name to open its page.",
            columns, rows,
            listOf<Pair<String, () -> Unit>>(
                "Print / PDF" to { printPdf("Care path comparison", shareText) },
                "TXT" to { createFile("text/plain", "omni-path-care-paths.txt", shareText) },
                "DOCX" to { createBinaryFile(DOCX_MIME, "omni-path-care-paths.docx", docxBytes(shareText)) },
                "Share" to { share("Omni Path — care path comparison", shareText) }
            ),
            {
                segmented(listOf("Summary", "Full detail"), cmpPathView) { i ->
                    cmpPathView = i
                    openSheet()
                }
            },
            listOf { pathMentionBlock(models, mentions) }
        )
    }
    openSheet()
}

/** The cross-reference section of the path-first comparison: real links, one chip per mention. */
private fun MainActivity.pathMentionBlock(models: List<PathModel>, mentions: Map<String, List<KnowledgeDb.Related>>): View {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(10), 0, dp(4)) }
    box.addView(TextView(this).apply {
        text = "ALSO MENTIONED IN — TAP TO OPEN"
        textSize = ts(TypeScale.SP_NANO_LG)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.10f
        setTextColor(muted())
        setPadding(0, dp(6), 0, dp(6))
    })
    models.forEach { m ->
        val rels = mentions[m.e.id].orEmpty()
        if (rels.isEmpty()) return@forEach
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(3), 0, dp(3)) }
        row.addView(TextView(this).apply {
            text = m.e.name
            textSize = ts(TypeScale.SP_LABEL)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }, LinearLayout.LayoutParams(0, -2, 0.32f))
        val flow = FlowLayout(this).apply { horizontalGap = dp(5); verticalGap = dp(4) }
        rels.take(12).forEach { r ->
            flow.addView(TextView(this).apply {
                text = r.name
                textSize = ts(TypeScale.SP_NANO_LG)
                setTypeface(typeface, Typeface.BOLD)
                val tone = typeColor(r.type)
                setTextColor(tone)
                setPadding(dp(9), dp(4), dp(9), dp(4))
                background = roundedBtn(cardBg(), tone, 99)
                isClickable = true
                foreground = selectableOverlay()
                contentDescription = "Open ${r.name}"
                setOnClickListener { openEntity(r.id) }
            })
        }
        row.addView(flow, LinearLayout.LayoutParams(0, -2, 0.68f))
        box.addView(row)
    }
    if (box.childCount <= 1) {
        box.addView(TextView(this).apply {
            text = "No cross-references recorded for these conditions."
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(muted())
            setPadding(0, dp(2), 0, dp(4))
        })
    }
    return box
}
