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

/** Eyebrow and name, plus the compare and bookmark buttons (stacked under the name when compact). */
private fun MainActivity.addCardHeader(card: LinearLayout, d: CardDensity, id: String, eyebrowText: String, name: String, accentC: Int, selected: Boolean) {
    val top = LinearLayout(this).apply { gravity = Gravity.TOP }
    val identity = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    identity.addView(eyebrow(eyebrowText).apply { setTextColor(accentC) })
    identity.addView(TextView(this).apply {
        text = name
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setLineSpacing(0f, 1.12f)
        setPadding(0, dp(4), 0, 0)
        if (d.compact) { maxLines = 4; ellipsize = android.text.TextUtils.TruncateAt.END }
    })
    top.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))

    val actions = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    actions.addView(iconAction(if (selected) "✓" else "+", accentC, selected, if (selected) "Remove from comparison" else "Add to comparison") {
        if (toggleCompare(id)) onSelectionChanged()
    })
    actions.addView(iconAction(if (bookmarks.contains(id)) "★" else "☆", accent(), bookmarks.contains(id), if (bookmarks.contains(id)) "Remove bookmark" else "Save bookmark") {
        toggleBookmark(id)
    }, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginStart = dp(6) })
    if (d.compact) {
        card.addView(top)
        card.addView(actions, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) })
    } else {
        top.addView(actions)
        card.addView(top)
    }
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
        setPadding(dp(9), dp(17), dp(9), dp(17))
        minHeight = dp(88)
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
            heroSub?.text = "Pick a drug class, then filter by route, dosing population, molecular target and pregnancy category."
            resultTitle?.text = "Drugs"
        }
        "ORG" -> {
            heroEyebrow?.text = "ORGANISMS · $organismCount ENTRIES · VIRUSES, BACTERIA, FUNGI, PARASITES"
            heroTitle?.text = "Browse organisms."
            heroSub?.text = "Pick a pathogen group, then filter by shared concepts such as transmission, diagnosis and treatment."
            resultTitle?.text = "Organisms"
        }
        else -> {
            heroEyebrow?.text = "CONDITIONS · ${counts["CON"] ?: 0} ENTRIES · ADULT & PAEDIATRIC"
            heroTitle?.text = "Browse conditions."
            heroSub?.text = "Pick a body system and age group, then filter by aetiology, clinical features, diagnosis and treatment."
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

internal fun MainActivity.sectionChips(label: String, chips: List<View>, wrap: Boolean): View {
    val group = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(9), 0, 0)
    }
    group.addView(categoryLabelView(label))
    if (wrap && buttonsPerRow == 0) {
        val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
        chips.forEach { flow.addView(it) }
        group.addView(flow)
    } else {
        group.addView(chipFlow(chips))
    }
    return group
}

internal fun MainActivity.setKbSingle(type: String, kind: String, value: String?) {
    val map = kbFilters.getOrPut(type) { LinkedHashMap() }
    if (value == null) map.remove(kind) else map[kind] = linkedSetOf(value)
}

/** Chip counts for the Conditions section, fetched in one background pass (see renderConditionSections). */
private class ConditionChipData(
    val allCon: Int,
    val systems: List<KnowledgeDb.Count>,
    val emergencyAll: Int,
    val emergencySystems: List<KnowledgeDb.Count>,
    val ages: List<KnowledgeDb.Count>,
    val ageSel: String?
)

internal fun MainActivity.renderConditionSections() {
    categoryRow.removeAllViews()
    val k = knowledge() ?: return
    val gen = chipGen
    val conFilters = kbFilters["CON"].orEmpty().mapValues { it.value.toSet() }
    val system = kbSystem
    val emergency = emergencyMode
    val age = emergencyAge
    chipDataJob = lifecycleScope.launch {
        val data = withContext(Dispatchers.IO) {
            val allCon = k.count(KnowledgeDb.BrowseSpec(listOf("CON"), "", filters = conFilters))
            // Live count under the active refine filters; systems that would show nothing are hidden.
            val systems = k.systemCounts("CON").mapNotNull { sys ->
                val n = k.count(KnowledgeDb.BrowseSpec(listOf("CON"), "", system = sys.id, filters = conFilters))
                if (n > 0 || system == sys.id) KnowledgeDb.Count(sys.id, sys.name, n) else null
            }
            var emergencyAll = 0
            var emergencySystems = emptyList<KnowledgeDb.Count>()
            if (emergency) {
                emergencyAll = k.count(KnowledgeDb.BrowseSpec(listOf("CON"), filters = mapOf("age" to setOf(age)), entityIds = emergencyConditionIds(age, null)))
                emergencySystems = emergencySystemIds(age).mapNotNull { (systemId, ids) ->
                    val label = k.systems().firstOrNull { it.first == systemId }?.second ?: pretty(systemId)
                    val count = k.count(KnowledgeDb.BrowseSpec(listOf("CON"), filters = mapOf("age" to setOf(age)), entityIds = ids))
                    if (count > 0) KnowledgeDb.Count(systemId, label, count) else null
                }
            }
            val liveAges = k.facetCounts(KnowledgeDb.BrowseSpec(listOf("CON"), "", system = system, filters = conFilters), "age")
            val ageSel = conFilters["age"]?.firstOrNull()
            val ages = k.facetValues("CON", "age").mapNotNull { v ->
                val n = liveAges[v.id] ?: 0
                if (n > 0 || ageSel == v.id) KnowledgeDb.Count(v.id, v.name, n) else null
            }
            ConditionChipData(allCon, systems, emergencyAll, emergencySystems, ages, ageSel)
        }
        if (gen != chipGen || mainCat != "CON") return@launch
        buildConditionChips(data)
    }
}

private fun MainActivity.buildConditionChips(d: ConditionChipData) {
    val systems = ArrayList<View>()
    systems.add(categoryChip("All systems  ${d.allCon}", !emergencyMode && kbSystem == null) {
        emergencyMode = false; emergencySystem = null; kbSystem = null; renderHome(false)
    })
    d.systems.forEach { system ->
        systems.add(categoryChip("${system.name}  ${system.n}", !emergencyMode && kbSystem == system.id) {
            emergencyMode = false; emergencySystem = null; kbSystem = system.id; renderHome(false)
        })
    }
    systems.add(categoryChip("Emergencies", emergencyMode) {
        emergencyMode = true; kbSystem = null; kbFilters["CON"]?.clear(); emergencySystem = null; renderHome(false)
    })
    categoryRow.addView(sectionChips("SYSTEMS / EMERGENCIES", systems, false))
    if (emergencyMode) {
        val ageChips = listOf("Adult", "Paediatric").map { age -> categoryChip(age, emergencyAge == age) { emergencyAge = age; emergencySystem = null; renderHome(false) } }
        categoryRow.addView(sectionChips("EMERGENCY AGE GROUP", ageChips, false))
        val mapped = ArrayList<View>()
        mapped.add(categoryChip("All emergencies  ${d.emergencyAll}", emergencySystem == null) { emergencySystem = null; renderHome(false) })
        d.emergencySystems.forEach { s ->
            mapped.add(categoryChip("${s.name}  ${s.n}", emergencySystem == s.id) { emergencySystem = s.id; renderHome(false) })
        }
        categoryRow.addView(sectionChips("EMERGENCY SYSTEM", mapped, true))
    } else {
        val ages = ArrayList<View>()
        ages.add(categoryChip("All ages", d.ageSel == null) { setKbSingle("CON", "age", null); renderHome(false) })
        d.ages.forEach { v ->
            ages.add(categoryChip("${v.name}  ${v.n}", d.ageSel == v.id) { setKbSingle("CON", "age", v.id); renderHome(false) })
        }
        categoryRow.addView(sectionChips("AGE GROUP", ages, false))
    }
}

/** Chip counts for the Drugs section, fetched in one background pass (see renderDrugSections). */
private class DrugChipData(
    val allDrugs: Int,
    val classes: List<KnowledgeDb.Count>,
    val subs: List<KnowledgeDb.Count>?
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
            val classes = if (drugFilters.isEmpty()) k.topClasses() else k.topClasses().mapNotNull { c ->
                val n = k.count(KnowledgeDb.BrowseSpec(listOf("DRG"), "", classId = c.id, filters = drugFilters))
                if (n > 0 || classSel == c.id) c.copy(n = n) else null
            }
            val allDrugs = if (drugFilters.isEmpty()) k.counts()["DRG"] ?: 0 else k.count(KnowledgeDb.BrowseSpec(listOf("DRG"), "", filters = drugFilters))
            val subs = classSel?.let { cls ->
                if (drugFilters.isEmpty()) k.subclasses(cls) else k.subclasses(cls).mapNotNull { s ->
                    val n = k.count(KnowledgeDb.BrowseSpec(listOf("DRG"), "", classId = s.id, filters = drugFilters))
                    if (n > 0 || subclassSel == s.id) s.copy(n = n) else null
                }
            }
            DrugChipData(allDrugs, classes, subs)
        }
        if (gen != chipGen || mainCat != "DRG") return@launch
        buildDrugChips(data)
    }
}

private fun MainActivity.buildDrugChips(d: DrugChipData) {
    val chips = ArrayList<View>()
    chips.add(categoryChip("All classes  ${d.allDrugs}", kbClass == null) { kbClass = null; kbSubclass = null; renderHome(false) })
    val shown = if (kbClassesExpanded) d.classes else d.classes.take(20)
    shown.forEach { c ->
        chips.add(categoryChip("${c.name}  ${c.n}", kbClass == c.id) { kbClass = c.id; kbSubclass = null; renderHome(false) })
    }
    val picked = d.classes.firstOrNull { it.id == kbClass }
    if (picked != null && !shown.contains(picked)) chips.add(1, categoryChip("${picked.name}  ${picked.n}", true) { })
    if (d.classes.size > 20) {
        chips.add(categoryChip(if (kbClassesExpanded) "Show fewer" else "Show all ${d.classes.size}", false) {
            kbClassesExpanded = !kbClassesExpanded
            renderHome(false)
        })
    }
    categoryRow.addView(sectionChips("DRUG CLASS", chips, true))
    val subs = d.subs
    if (subs != null && subs.isNotEmpty()) {
        val subChips = ArrayList<View>()
        subChips.add(categoryChip("All in class", kbSubclass == null) { kbSubclass = null; renderHome(false) })
        subs.forEach { s ->
            subChips.add(categoryChip("${s.name}  ${s.n}", kbSubclass == s.id) { kbSubclass = s.id; renderHome(false) })
        }
        categoryRow.addView(sectionChips("SUBCLASS", subChips, true))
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
internal fun MainActivity.filterSearchBox(hintText: String, query: () -> String, setQuery: (String) -> Unit): EditText = EditText(this).apply {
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
                if (query() == wanted) renderFilters(true)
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
    val active = if (mainCat == "ORG") organismFilters().values.sumOf { it.size }
    else kbFilters[mainCat].orEmpty().values.sumOf { it.size }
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
    kbSystem = null
    kbClass = null
    kbSubclass = null
    kbFilterKind = null
    kbFilterQuery = ""
    kbShowAll = false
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

        val live = values.mapNotNull { item ->
            val n = liveCounts[item.id] ?: 0
            if (n > 0) item.copy(n = n) else if (sel[active]?.contains(item.id) == true) item.copy(n = 0) else null
        }
        val needle = kbFilterQuery.trim().lowercase(Locale.US)
        val matching = live.filter { needle.isBlank() || it.name.lowercase(Locale.US).contains(needle) }
        val limit = 18
        val shown = if (kbShowAll || needle.isNotBlank() || matching.size <= limit) matching else matching.take(limit)
        val optionBox = LinearLayout(this@renderKbFilters).apply { orientation = LinearLayout.VERTICAL }
        if (matching.isEmpty()) {
            optionBox.addView(noTags("No options match your search."))
        } else {
            val flow = FlowLayout(this@renderKbFilters).apply { horizontalGap = dp(6); verticalGap = dp(6) }
            shown.forEach { v ->
                val selected = sel[active]?.contains(v.id) == true
                flow.addView(filterOptionButton(v.name, v.n, selected) {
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
    addCardHeader(card, d, id, whereText.uppercase(Locale.US), r.name, accentC, selected)

    val badges = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7); setPadding(0, dp(9), 0, 0) }
    if (r.type == "CON" && r.tags.isNotBlank()) badges.addView(badge(r.tags, false))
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
