package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.HashMap

// Care-path workbench and the shared dual-view content. Since v30 the workbench lives INSIDE the
// Omni path tab (formerly Compare, drawn trident icon) — the care path is the tab's main topic, not
// a side screen. One selected condition opens this page; several conditions open the side-by-side
// phase comparison instead (Compare.kt). Since v31 the SAME dual-view content (Summary | Full) is
// embedded on the condition page itself, replacing the prose sections; both hosts share
// [carePathContent] and the cmpPathView preference. A condition's steps form a tree:
// phases (parent_id IS NULL) hold steps, steps can nest further. Timing is a display label plus a
// numeric sort; v6 adds the content of the tree — domain/category chips, structured onset times,
// severity, expected findings (diagnosis) and structured dosing rows (treatment) read from the
// shipped layer, every step backed by verbatim source quotes. v7 adds generic per-step attributes
// rendered as key/value details (path_attr key 'summary' is the per-step one-liner that Summary
// mode renders). Everything user-editable is stored on the device (paths.db); shipped rows appear
// as a read-only layer above. Shipped rows are review drafts (review_status = 0) until a reviewer
// promotes them.

/** Everything one care-path page needs; fetched in a single background pass by [renderCarePath]. */
internal class PathModel(
    val e: KnowledgeDb.Entity,
    val shipped: List<PathStep>,
    val local: List<PathStep>,
    val names: Map<String, String>,
    val draftN: Int,
    val findings: Map<Long, List<KnowledgeDb.PathFinding>> = emptyMap(),
    val doses: Map<Long, List<KnowledgeDb.PathDose>> = emptyMap(),
    val sources: Map<Long, List<KnowledgeDb.PathSource>> = emptyMap(),
    val attrs: Map<Long, List<KnowledgeDb.PathAttr>> = emptyMap(),
    /** Drug id -> class labels, for wrong-context (stop/avoid/precipitant) detection in the tree. */
    val classNames: Map<String, List<String>> = emptyMap(),
    /** v59: drug id -> stored formulations with strengths, shown under each
     *  treatment dose on the condition page (formulations[] data, not just dosing[]). */
    val drugFormulations: Map<String, List<DrugFormulation>> = emptyMap()
)

/**
 * Loads everything one care-path view needs for [e]: shipped and local steps, the child content of the
 * shipped steps (findings, dosing, provenance, attributes) and the names of referenced entities.
 * Blocking: call it from a background thread. Without a [store] there is no local layer.
 */
internal fun loadPathModel(k: KnowledgeRepository, store: PathStore?, e: KnowledgeDb.Entity): PathModel {
    // Krabbe vaccine warning: suppressed in every care-path surface while
    // no named human has signed it off (HumanSignOffGate.kt); stored rows
    // are untouched, only these in-memory display copies are gated.
    val shipped = gateKrabbeShippedSteps(e.id, k.pathSteps(e.id))
    val local = store?.localSteps(e.id) ?: emptyList()
    // Batched: one IN query for referenced names and two for drug formulations,
    // instead of entity() + allSections() (full pack unpack) per referenced drug.
    val refIds = (shipped + local).mapNotNull { it.refEntityId }.distinct()
    val foundNames = k.entityNames(refIds)
    val names = HashMap<String, String>()
    refIds.forEach { ref -> names[ref] = foundNames[ref] ?: ref }
    val shippedIds = shipped.map { it.id }
    val drugIds = shipped.mapNotNull { it.refEntityId }.filter { it.startsWith("DRG:") }.distinct()
    val formulationSections = k.formulationSections(drugIds)
    return PathModel(
        e, shipped, local, names, store?.draftCount(e.id) ?: 0,
        gateKrabbeFindings(e.id, k.pathFindings(shippedIds)), k.pathDoses(shippedIds),
        gateKrabbeSources(e.id, k.pathSources(shippedIds)),
        gateKrabbeAttrs(e.id, k.pathAttrs(shippedIds)),
        k.classLabels(drugIds),
        drugIds.associateWith { parseDrugFormulations(formulationSections[it].orEmpty()) }
    )
}

/** Entry from anywhere: routes to the Omni path tab with this condition preselected and opens the
 *  path view (summary or full tree). The condition page embeds the same content directly (v31). */
internal fun MainActivity.openCarePath(entityId: String) {
    val k = knowledge() ?: return
    if (k.entity(entityId) == null) { toast("This entry could not be found."); return }
    if (paths() == null) { toast("The care-path store is not available."); return }
    omniId = entityId
    selectTab(TAB_COMPARE)
}

/** Shipped tree roots (phases) in clinical/time order. */
internal fun shippedRoots(model: PathModel): List<PathStep> =
    model.shipped.filter { it.parentId == null }.sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })

/** Shipped children grouped by parent; each list keeps the SQL order (timing_sort, id). */
internal fun shippedChildren(model: PathModel): Map<Long, List<PathStep>> =
    model.shipped.filter { it.parentId != null }.groupBy { it.parentId!! }

/** Summary of a step (v30): shipped steps carry path_attr key 'summary'; local steps get
 *  a synthesized fallback (title, then the timing on its own line below it, then the lead
 *  of the notes) so Summary mode works for user-authored rows too. */
internal fun PathModel.summaryOf(step: PathStep): String {
    if (step.shipped) attrs[step.id]?.firstOrNull { it.key == "summary" }?.let { return cleanDisplayText(it.value) }
    val lead = step.detail.noAdded().trim().replace(Regex("\\s+"), " ")
    return buildString {
        append(cleanDisplayText(step.title))
        // Clean form (v60 release): the timing sits on its own line directly below the title,
        // never beside it or inline in the title row — the Summary row renders this string
        // as-is, so the line break is the placement.
        if (step.timingLabel.isNotBlank()) append("\n").append(cleanDisplayText(step.timingLabel))
        if (lead.isNotEmpty()) append(" — ").append(if (lead.length > 140) lead.take(139).trimEnd() + "…" else lead)
    }
}

/** One phase as compare-cell text: per-step summaries by default, the full structured tree (title,
 *  timing, findings, dosing rows, v7 attributes, verbatim source) when [full]. */
internal fun MainActivity.pathPhaseCell(model: PathModel, phase: PathStep, full: Boolean): String {
    val children = shippedChildren(model)
    val out = ArrayList<String>()
    fun walk(step: PathStep, depth: Int) {
        val pad = "  ".repeat(depth)
        val head = StringBuilder(pad).append(if (depth == 0) "• " else "– ")
        if (full) {
            head.append(cleanDisplayText(step.title))
            if (step.timingLabel.isNotBlank()) head.append("  [").append(cleanDisplayText(step.timingLabel)).append(']')
            if (step.category.isNotBlank()) head.append("  (").append(carePathCategoryLabel(step.category)).append(')')
            if (step.line.isNotBlank()) head.append("  (").append(lineDisplay(step.line)).append(')')
            out.add(head.toString())
            step.detail.noAdded().takeIf { it.isNotBlank() }?.let { out.add("$pad    ${it.take(260)}") }
            model.findings[step.id]?.takeIf { it.isNotEmpty() }?.let { fs ->
                out.add("$pad    Expected findings: " + fs.joinToString("; ") { it.text })
            }
            model.doses[step.id]?.takeIf { it.isNotEmpty() }?.let { ds ->
                ds.forEach { d ->
                    val pop = populationDisplay(d.population)
                    out.add("$pad    • " +
                        (if (pop.isNotBlank()) "$pop: " else "") +
                        (d.route?.takeIf { it.isNotBlank() }?.let { "$it " } ?: "") + d.doseText.noAdded() +
                        (d.frequencyText?.takeIf { it.isNotBlank() }?.let { ", ${it.noAdded()}" } ?: "") +
                        (d.durationText?.takeIf { it.isNotBlank() }?.let { " — ${it.noAdded()}" } ?: "") +
                        (d.sourceTag?.takeIf { it.isNotBlank() }?.let { "  ($it)" } ?: "") +
                        "  [" + d.category.label + "]")
                }
                // v59: formulations & strengths for the drugs dosed here.
                ds.mapNotNull { it.agentRef }.distinct().forEach { id ->
                    val forms = model.drugFormulations[id].orEmpty()
                    if (forms.isNotEmpty()) out.add(
                        "$pad    Formulations — ${model.names[id] ?: id}: " + formulationSummary(forms)
                    )
                }
            }
            model.attrs[step.id]?.filter { it.key != "summary" && it.key !in MT_HIDDEN_ATTRS }?.takeIf { it.isNotEmpty() }?.let { at ->
                out.add("$pad    " + at.joinToString("; ") { attrKeyDisplay(it.key) + ": " + it.value.noAdded() })
            }
            model.sources[step.id]?.takeIf { it.isNotEmpty() }?.let { ps ->
                out.add("$pad    Source: " + ps.first().source +
                    (ps.first().quote?.takeIf { it.isNotBlank() }?.let { " — \u201c" + it.take(160) + "\u201d" } ?: ""))
            }
        } else {
            head.append(model.summaryOf(step))
            out.add(head.toString())
        }
        (children[step.id] ?: emptyList()).forEach { walk(it, depth + 1) }
    }
    (children[phase.id] ?: emptyList()).forEach { walk(it, 0) }
    return if (out.isEmpty()) "—" else out.joinToString("\n")
}

internal fun MainActivity.closeCarePath() {
    pathRenderGen++
    removePathSurface()
    closePathEditor()
}

private fun MainActivity.removePathSurface() {
    pathOverlay?.let { overlay -> (overlay.parent as? ViewGroup)?.removeView(overlay) }
    pathOverlay = null
}

internal fun MainActivity.closePathEditor() {
    pathEditorOverlay?.let { overlay -> (overlay.parent as? ViewGroup)?.removeView(overlay) }
    pathEditorOverlay = null
}

/** Loads the model off the main thread, then builds the page. Safe to call repeatedly after edits. */
internal fun MainActivity.renderCarePath() {
    val k = knowledge() ?: return
    val id = pathEntityId ?: return
    val store = paths() ?: return
    val gen = ++pathRenderGen
    hideKeyboard()
    // v56 problem 9: on first open (no surface yet) show the map loading elements
    // while the model loads; re-renders after edits keep the current surface, so
    // there is no placeholder flicker over content the user is already reading.
    if (pathOverlay == null) {
        val name = k.entity(id)?.name
        val surface = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(cardBg(), Color.TRANSPARENT, 24)
            clipToOutline = true
            addView(mapLoadingPlaceholder(name), LinearLayout.LayoutParams(-1, -2))
        }
        pathOverlay = presentContentOverlay(surface, 760, 92) { closeCarePath() }
    }
    lifecycleScope.launch {
        val model = withContext(Dispatchers.IO) { k.entity(id)?.let { loadPathModel(k, store, it) } }
        if (gen != pathRenderGen || isFinishing) return@launch
        if (model == null) { removePathSurface(); return@launch }
        buildPathWorkbench(model)
    }
}

private fun MainActivity.buildPathWorkbench(model: PathModel) {
    removePathSurface()
    val e = model.e
    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        clipToOutline = true
    }
    val header = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(10)) }
    val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    top.addView(iconAction("←", fg(), false, "Back") { closeCarePath() })
    top.addView(eyebrow("OMNI PATH · CARE PATH"), LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
    val menuButton = iconAction("⋯", fg(), false, "More options") { }
    menuButton.setOnClickListener { showPathMenu(menuButton, model) }
    top.addView(menuButton)
    top.addView(iconAction("×", fg(), false, "Close page") { closeCarePath(); closeEntities() })
    header.addView(top, LinearLayout.LayoutParams(-1, -2))
    header.addView(TextView(this).apply {
        text = e.name
        textSize = ts(TypeScale.SP_HEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        letterSpacing = -0.015f
        setPadding(dp(12), dp(8), dp(12), 0)
    }, LinearLayout.LayoutParams(-1, -2))
    surface.addView(header, LinearLayout.LayoutParams(-1, -2))
    surface.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)))

    val scroll = ScrollView(this)
    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(14), dp(16), dp(32)) }

    // The two views of the same structured data, shared with the condition page's embedded block
    // (v31): toggle, draft banner, the view itself, foot actions and fine print all live in
    // carePathContent so both hosts render identically.
    carePathContent(body, model) { renderCarePath() }

    scroll.addView(body, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    // v33: the fast-scroll rail on the right, as on entity pages — tap anywhere to glide there
    // with quick motion, drag to scrub; no end buttons.
    // The row is pinned LTR so an RTL device locale cannot mirror the rail to the left;
    // the page itself keeps the locale direction so its content lays out as before.
    scroll.layoutDirection = View.LAYOUT_DIRECTION_LOCALE
    val pageColumn = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_LTR }
    pageColumn.addView(scroll, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
    pageColumn.addView(scrollRail(scroll), LinearLayout.LayoutParams(dp(32), ViewGroup.LayoutParams.MATCH_PARENT))
    surface.addView(pageColumn, LinearLayout.LayoutParams(-1, 0, 1f))
    pathOverlay = presentContentOverlay(surface, 760, 92) { closeCarePath() }
}

/**
 * The shared care-path content, rendered into any container: the Summary | Full toggle, the draft
 * standing banner, the view itself (per-step summaries or the full structured tree), the editing
 * foot actions and the fine print. Hosted by the Omni path tab's workbench and, since v31, by the
 * condition page's embedded care-path block. [rerender] rebuilds the host surface after a view
 * switch, a collapse toggle or an edit; it is also stored in [pathRerender] so the async step
 * actions (move / confirm / hide / delete / editor save) refresh whichever surface is live.
 */
internal fun MainActivity.carePathContent(container: LinearLayout, model: PathModel, rerender: () -> Unit) {
    pathRerender = rerender
    // Phase 4 fix (1): view-only toggles rebuild this inner container from the
    // already-loaded model. The host surface, its scroll position and the
    // PathModel all survive; only edits still go through [rerender] (reload).
    val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    container.addView(content, LinearLayout.LayoutParams(-1, -2))
    fun build() {
        content.removeAllViews()
        pathToggleRerender = { build() }

        // The two views of the same structured data: per-step summaries (the main view) and the full
        // tree with every structured detail. The choice is shared across every host of the path.
        content.addView(segmented(listOf("Summary", "Full tree"), cmpPathView) { i ->
            cmpPathView = i
            build()
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        // The shipped layer itself is unreviewed derivation: the banner explains its standing even when
        // the user has no local draft rows yet.
        val shippedDrafts = model.shipped.count { it.isDraft }
        if (model.draftN > 0 || shippedDrafts > 0) {
            content.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(blend(surfaceSoft(), accent(), 0.08f), accent(), 15)
                setPadding(dp(15), dp(13), dp(15), dp(13))
                addView(TextView(this@carePathContent).apply {
                    text = buildString {
                        append("DRAFT")
                        val n = model.draftN + shippedDrafts
                        append(" · $n step${if (n == 1) "" else "s"} not yet reviewed")
                    }
                    textSize = ts(TypeScale.SP_CAPTION)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(accent())
                })
                addView(TextView(this@carePathContent).apply {
                    text = "Needs review — confirm against local protocols before clinical use. References are packed at the end of the detail page."
                    textSize = ts(TypeScale.SP_LABEL_LG)
                    setTextColor(fg())
                    setLineSpacing(0f, 1.25f)
                    setPadding(0, dp(6), 0, 0)
                })
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        }

        if (cmpPathView == 0) renderSummaryList(content, model) else renderTimelineInto(content, model)

        val foot = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
        foot.addView(detailAction("Add phase") { showStepEditor(model, null, null, "phase") })
        foot.addView(detailAction("Add top-level step") { showStepEditor(model, null, null, "step") })
        if (model.local.isNotEmpty()) foot.addView(detailAction("Rebuild draft") { confirmRebuild(model) })
        content.addView(foot, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
    }
    build()
}
// ───────────── tree rendering ─────────────

private fun pathKey(step: PathStep): String = if (step.shipped) "s${step.id}" else "l${step.id}"

private fun lineDisplay(line: String): String = when (line) {
    "first" -> "First-line"
    "second" -> "Second-line"
    "supportive" -> "Supportive"
    else -> line
}

// v6 vocabulary — display labels for the domain / category / severity / population chips. The
// stored values are data, not schema (new ones need no migration); unknown values fall back to the
// raw string so future content still renders sensibly.
private fun domainDisplay(domain: String): String = when (domain) {
    "etiology" -> "Etiology"
    "pathogenesis" -> "Pathogenesis"
    "diagnosis" -> "Diagnosis"
    "treatment" -> "Treatment"
    "complication" -> "Complication"
    "management" -> "Management"
    "followup" -> "Follow-up"
    "note" -> "Note"
    else -> domain
}

private fun attrKeyDisplay(key: String): String = when (key) {
    "accuracy" -> "Accuracy"
    else -> key.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

private fun severityDisplay(severity: String): String = when (severity) {
    "life_threatening" -> "Life-threatening"
    "severe" -> "Severe"
    "mild" -> "Mild"
    else -> ""
}

private fun populationDisplay(population: String): String = when (population) {
    "neonate" -> "Neonate"
    "child" -> "Paediatric"
    "pregnancy" -> "Pregnancy"
    "adult" -> "Adult"
    else -> ""
}

// ───────────── effective timing (v32) ─────────────
// Until v31 only rows with an explicit timing_label showed when they happen — the phases and a
// minority of steps — so most of the tree looked untimed and the phase chip read as the only time
// in the whole path. Every step now answers "when": its own label, else its structured v6 onset
// window (onset_min/onset_max + time_unit), else the nearest ancestor's timing (a step under the
// "Day 0–1" phase happens on day 0–1).

/** Formats a structured onset window as a display label, e.g. "Hour 0–1", "Day 2–7", "Month 1–12". */
private fun formatOnset(step: PathStep): String {
    val min = step.onsetMin
    val max = step.onsetMax
    if (min == null && max == null) return ""
    fun n(x: Double): String = if (x == x.toLong().toDouble()) x.toLong().toString() else x.toString().trimEnd('0').trimEnd('.')
    val unit = when (step.timeUnit) {
        "hour" -> "Hour"
        "day" -> "Day"
        "week" -> "Week"
        "month" -> "Month"
        "followup" -> return "Follow-up"
        "admission" -> return "On admission"
        else -> return ""
    }
    return when {
        min != null && max != null && min != max -> "$unit ${n(min)}–${n(max)}"
        max != null -> "$unit ${n(max)}"
        min != null -> "$unit ${n(min)}"
        else -> ""
    }
}

/** "When" of one step: own timing_label → own structured onset → nearest ancestor's timing. */
internal fun effectiveTiming(step: PathStep, byId: Map<Long, PathStep>): String {
    var cur: PathStep? = step
    while (cur != null) {
        if (cur.timingLabel.isNotBlank()) return cur.timingLabel
        formatOnset(cur).takeIf { it.isNotBlank() }?.let { return it }
        cur = cur.parentId?.let { byId[it] }
    }
    return ""
}

private fun MainActivity.renderTimelineInto(container: LinearLayout, model: PathModel) {
    if (model.shipped.isEmpty() && model.local.isEmpty()) {
        container.addView(emptyCard("No steps yet", "Add the first phase to start sequencing this care path."),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        return
    }
    if (model.shipped.isNotEmpty()) {
        container.addView(sectionCaption("BUNDLED · DERIVED FROM THE SOURCES (READ-ONLY)"))
        renderTree(container, model.shipped, model)
    }
    if (model.local.isNotEmpty()) {
        if (model.shipped.isNotEmpty()) container.addView(sectionCaption("YOUR PATH · EDITABLE"))
        renderTree(container, model.local, model)
    }
}

// ───────────── summary mode (the main care-path view) ─────────────
// One concise derived line per step — path_attr key 'summary' for shipped rows, a synthesized
// fallback for local ones — reorganized by WHEN things happen (v32): the steps are grouped under
// their time window (the phase timing each step falls in; phases that share one window, like
// "Diagnose" and "Treat" on "Day 0–1", merge into a single group), the groups run in chronological
// order, and the header of each group carries the timing chip, the phases it spans and the step
// count. Tapping any summary line still opens the full structured tree.

/** One time window of the Summary view: its label, whether it is a real time label, the phase
 *  titles that fall into it and the steps (with their sort keys) to list. */
private class SummaryGroup(val key: String, val sort: Double, val timed: Boolean) {
    val phaseTitles = LinkedHashSet<String>()
    val lines = ArrayList<Pair<Double, PathStep>>()
}

private fun MainActivity.renderSummaryList(container: LinearLayout, model: PathModel) {
    var any = false
    fun layer(steps: List<PathStep>, editable: Boolean) {
        if (steps.isEmpty()) return
        container.addView(sectionCaption(if (editable) "YOUR PATH · EDITABLE" else "BUNDLED · DERIVED FROM THE SOURCES (READ-ONLY)"))
        val byId = steps.associateBy { it.id }
        val children = HashMap<Long, MutableList<PathStep>>()
        steps.forEach { s -> s.parentId?.let { p -> children.getOrPut(p) { ArrayList() }.add(s) } }
        children.values.forEach { it.sortWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
        // Collect every step under its time window: the nearest ancestor timing is the group key;
        // phases without any timing fall back to their title, so user-authored rows keep a group.
        val groups = LinkedHashMap<String, SummaryGroup>()
        fun visit(phase: PathStep, step: PathStep) {
            val t = effectiveTiming(step, byId)
            val g = groups.getOrPut(t.ifBlank { phase.title }) { SummaryGroup(t.ifBlank { phase.title }, phase.timingSort, t.isNotBlank()) }
            g.phaseTitles.add(phase.title)
            g.lines.add(step.timingSort to step)
            (children[step.id] ?: emptyList()).forEach { visit(phase, it) }
        }
        steps.filter { it.parentId == null && it.isPhase }
            .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
            .forEach { ph -> (children[ph.id] ?: emptyList()).forEach { visit(ph, it) } }
        // Top-level bare steps (no phase above them) keep their own group.
        steps.filter { it.parentId == null && !it.isPhase }
            .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
            .forEach { root ->
                val t = effectiveTiming(root, byId)
                val g = groups.getOrPut(t.ifBlank { "Steps" }) { SummaryGroup(t.ifBlank { "Steps" }, root.timingSort, t.isNotBlank()) }
                g.lines.add(root.timingSort to root)
            }
        groups.values.sortedWith(compareBy { it.sort }).forEach { g ->
            container.addView(summaryGroupRow(g))
            g.lines.sortWith(compareBy<Pair<Double, PathStep>> { it.first }.thenBy { it.second.id })
            g.lines.forEach { (_, st) -> container.addView(summaryStepRow(model, st, 0)) }
        }
        any = true
    }
    layer(model.shipped, false)
    layer(model.local, true)
    if (!any) container.addView(emptyCard("No steps yet", "Add the first phase to start sequencing this care path."),
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
}

/** Header of one time window: phase titles it spans, with the timing directly below the
 *  title (clean form, v60 release) and the step count at the right. */
private fun MainActivity.summaryGroupRow(g: SummaryGroup): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(2), dp(12), dp(2), dp(6))
        isClickable = true
        isFocusable = true
        foreground = selectableOverlay()
        contentDescription = "Open the full tree of the ${g.key} group"
        setOnClickListener { cmpPathView = 1; pathToggleRerender() }
    }
    val headRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    headRow.addView(TextView(this).apply {
        text = if (g.phaseTitles.isNotEmpty()) g.phaseTitles.joinToString("  ·  ") else g.key
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    }, LinearLayout.LayoutParams(0, -2, 1f))
    headRow.addView(TextView(this).apply {
        text = "${g.lines.size} step${if (g.lines.size == 1) "" else "s"}"
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setPadding(dp(8), 0, dp(2), 0)
    })
    row.addView(headRow, LinearLayout.LayoutParams(-1, -2))
    if (g.timed) row.addView(TextView(this).apply {
        text = g.key
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        setPadding(0, dp(3), 0, 0)
    }, LinearLayout.LayoutParams(-1, -2))
    if (g.phaseTitles.size > 1) row.addView(TextView(this).apply {
        text = "${g.phaseTitles.size} phases share this window"
        textSize = ts(TypeScale.SP_NANO)
        setTextColor(muted())
        setPadding(0, dp(1), 0, 0)
    }, LinearLayout.LayoutParams(-1, -2))
    return row
}

private fun MainActivity.summaryStepRow(model: PathModel, step: PathStep, depth: Int): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        minimumHeight = dp(31)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(6 + depth * 14), dp(5), dp(2), dp(5))
        isClickable = true
        isFocusable = true
        foreground = selectableOverlay()
        contentDescription = "Open the full detail of ${step.title}"
        setOnClickListener { cmpPathView = 1; pathCollapsed.clear(); pathToggleRerender() }
    }
    row.addView(View(this).apply { setBackgroundColor(lineColor()) },
        LinearLayout.LayoutParams(dp(2), -2).apply { topMargin = dp(4); bottomMargin = dp(4) })
    row.addView(TextView(this).apply {
        text = model.summaryOf(step)
        textSize = ts(TypeScale.SP_LABEL_LG)
        setTextColor(fg())
        setLineSpacing(0f, 1.25f)
        setPadding(dp(10), 0, 0, 0)
    }, LinearLayout.LayoutParams(0, -2, 1f))
    return row
}

private fun MainActivity.renderTree(container: LinearLayout, steps: List<PathStep>, model: PathModel) {
    val children = HashMap<Long, MutableList<PathStep>>()
    steps.forEach { s -> s.parentId?.let { p -> children.getOrPut(p) { ArrayList() }.add(s) } }
    children.values.forEach { it.sortWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
    val byId = steps.associateBy { it.id }
    steps.filter { it.parentId == null }
        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
        .forEach { root -> renderStepNode(container, root, 0, children, model, byId) }
}

private fun MainActivity.renderStepNode(container: LinearLayout, step: PathStep, depth: Int, children: Map<Long, List<PathStep>>, model: PathModel, byId: Map<Long, PathStep>) {
    val childSteps = children[step.id] ?: emptyList()
    container.addView(stepRow(step, depth, childSteps.size, model, byId),
        LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(0); marginStart = dp(depth * 12) })
    if (pathCollapsed.contains(pathKey(step))) return
    childSteps.forEach { child -> renderStepNode(container, child, depth + 1, children, model, byId) }
}

private fun MainActivity.stepRow(step: PathStep, depth: Int, childCount: Int, model: PathModel, byId: Map<Long, PathStep>): View {
    // Clean form (v60 release): a flat section, not a card — no container, no border, no
    // rail; depth shows only through indentation (renderStepNode's marginStart). The timing
    // sits directly below the title.
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(2), 0, dp(2))
        alpha = if (step.isHidden) 0.5f else 1f
    }

    val headRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    if (childCount > 0) {
        val collapsed = pathCollapsed.contains(pathKey(step))
        headRow.addView(iconAction(
            if (collapsed) "▸" else "▾", primary(), false,
            if (collapsed) "Expand $childCount sub-step${if (childCount == 1) "" else "s"}" else "Collapse $childCount sub-step${if (childCount == 1) "" else "s"}"
        ) {
            if (pathCollapsed.contains(pathKey(step))) pathCollapsed.remove(pathKey(step)) else pathCollapsed.add(pathKey(step))
            pathToggleRerender()
        }, LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(5) })
    }
    headRow.addView(TextView(this).apply {
        text = cleanDisplayText(step.title)
        textSize = ts(if (step.isPhase) TypeScale.SP_BODY_MD else TypeScale.SP_BODY_SM)
        setTypeface(typeface, if (step.isPhase) Typeface.BOLD else Typeface.NORMAL)
        setTextColor(fg())
    }, LinearLayout.LayoutParams(0, -2, 1f))
    card.addView(headRow, LinearLayout.LayoutParams(-1, -2))

    // v32: every step carries its "when" — own label, structured onset, or the nearest ancestor's
    // timing — shown below the title, not beside it (clean form, v60 release).
    val whenText = effectiveTiming(step, byId)
    if (whenText.isNotBlank()) card.addView(TextView(this).apply {
        text = whenText
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        setPadding(0, dp(3), 0, 0)
    }, LinearLayout.LayoutParams(-1, -2).apply { marginStart = if (childCount > 0) dp(39) else 0 })

    val tags = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(5) }
    if (step.refEntityId != null) {
        val refName = model.names[step.refEntityId] ?: step.refEntityId ?: ""
        tags.addView(refChip(step.refEntityId ?: "", refName))
    }
    if (step.line.isNotBlank()) tags.addView(miniTag(lineDisplay(step.line), primary()))
    if (step.population.isNotBlank() && step.population != "any") tags.addView(miniTag(populationDisplay(step.population), muted()))
    tags.addView(miniTag(
        when {
            step.shipped && step.reviewStatus == 1 -> "Curated"
            step.shipped -> "Review draft"
            else -> when (step.reviewStatus) {
                1 -> "Confirmed"
                2 -> "Hidden"
                else -> "Draft"
            }
        },
        if (step.shipped && step.reviewStatus == 1) catAccent() else muted()
    ))
    card.addView(tags, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

    if (cleanDisplayText(step.detail).isNotBlank()) {
        card.addView(TextView(this).apply {
            text = step.detail.noAdded()
            textSize = ts(TypeScale.SP_LABEL_LG)
            setTextColor(muted())
            setLineSpacing(0f, 1.15f)
            setPadding(0, dp(5), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
    }

    // v6/v7 shipped content: expected findings (diagnosis), structured dosing (treatment), generic
    // attributes (schema v7) and the verbatim source quotes every step is grounded in. Local steps
    // have none of these.
    val findings = model.findings[step.id]
    if (!findings.isNullOrEmpty()) {
        card.addView(TextView(this).apply {
            text = "Expected findings\n" + findings.joinToString("\n") { "\u2022 " + cleanDisplayText(it.text) }
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(fg())
            setLineSpacing(0f, 1.2f)
            setPadding(0, dp(5), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
    }
    val doses = model.doses[step.id]
    if (!doses.isNullOrEmpty()) {
        val lines = doses.mapNotNull { d ->
            val pop = populationDisplay(d.population)
            buildString {
                append("\u2022 ")
                if (pop.isNotBlank()) append(pop).append(" · ")
                if (!d.route.isNullOrBlank()) append(cleanDisplayText(d.route)).append(" · ")
                append(cleanDisplayText(d.doseText))
                d.frequencyText?.takeIf { it.isNotBlank() }?.let { append(" · ").append(it.noAdded()) }
                d.durationText?.takeIf { it.isNotBlank() }?.let { append(" · ").append(it.noAdded()) }
                if (d.maxDaily != null) append(" · max ").append(d.maxDaily).append(" ").append(d.maxUnit.orEmpty())
                append(" [").append(d.category.label).append("]")
            }
        }
        card.addView(TextView(this).apply {
            text = "Dosing (reference)\n" + lines.joinToString("\n")
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(fg())
            setLineSpacing(0f, 1.2f)
            setPadding(0, dp(5), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
        // v59: every stored formulation + strength for the drugs dosed here
        // (formulations[], not just the dosing[] lines), with a Calculate
        // button that opens the Dosing tab with the drug and this condition.
        val doseDrugIds = doses.mapNotNull { it.agentRef }.distinct()
        val formLines = doseDrugIds.mapNotNull { id ->
            val forms = model.drugFormulations[id].orEmpty()
            if (forms.isEmpty()) null else (model.names[id] ?: id) + " — " + formulationSummary(forms)
        }
        if (formLines.isNotEmpty()) {
            card.addView(TextView(this).apply {
                text = "Formulations & strengths\n" + formLines.joinToString("\n") { "• $it" }
                textSize = ts(TypeScale.SP_LABEL)
                setTextColor(fg())
                setLineSpacing(0f, 1.2f)
                setPadding(0, dp(5), 0, 0)
                setTextIsSelectable(true)
            }, LinearLayout.LayoutParams(-1, -2))
            val calcRow = FlowLayout(this).apply { horizontalGap = dp(5); verticalGap = dp(4) }
            doseDrugIds.forEach { id ->
                calcRow.addView(detailAction("Calculate: ${model.names[id] ?: id}") {
                    openDosingFor(id, model.e.id)
                })
            }
            card.addView(calcRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
        }
    }
    val attrs = model.attrs[step.id]?.filter { it.key != "summary" && it.key !in MT_HIDDEN_ATTRS }
    if (!attrs.isNullOrEmpty()) {
        card.addView(TextView(this).apply {
            text = "Details\n" + attrs.joinToString("\n") { "\u2022 " + attrKeyDisplay(it.key) + ": " + it.value.noAdded() }
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(fg())
            setLineSpacing(0f, 1.2f)
            setPadding(0, dp(5), 0, 0)
        }, LinearLayout.LayoutParams(-1, -2))
    }
    if (!step.shipped) {
        val acts = FlowLayout(this).apply { horizontalGap = dp(5); verticalGap = dp(4) }
        acts.addView(detailAction("Edit") { showStepEditor(model, step, step.parentId, step.kind) })
        acts.addView(detailAction("Move up") { pathMove(step.id, -1) })
        acts.addView(detailAction("Move down") { pathMove(step.id, 1) })
        acts.addView(detailAction("Add sub-step") { showStepEditor(model, null, step.id, "step") })
        acts.addView(detailAction(if (step.reviewStatus == 1) "Reopen" else "Confirm") {
            pathSetReview(step.id, if (step.reviewStatus == 1) 0 else 1)
        })
        acts.addView(detailAction(if (step.isHidden) "Show" else "Hide") {
            pathSetReview(step.id, if (step.isHidden) 0 else 2)
        })
        acts.addView(detailAction("Delete") { pathDelete(step.id, step.title) })
        card.addView(acts, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
    }

    return card
}

// ───────────── small builders ─────────────

private fun MainActivity.refChip(refId: String, refName: String): View = TextView(this).apply {
    this.text = refName
    textSize = ts(TypeScale.SP_NANO_LG)
    setTypeface(typeface, Typeface.BOLD)
    val tone = typeColor(refId.substringBefore(':'))
    setTextColor(tone)
    gravity = Gravity.CENTER
    minHeight = dp(30)
    setPadding(dp(10), dp(5), dp(10), dp(5))
    background = roundedBtn(blend(surfaceSoft(), tone, 0.07f), tone, 99)
    isClickable = true
    foreground = selectableOverlay()
    contentDescription = "Open $refName"
    setOnClickListener {
        closeCarePath()
        openEntity(refId)
    }
}

private fun MainActivity.miniTag(text: String, color: Int): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_NANO_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(color)
    setPadding(dp(7), dp(3), dp(7), dp(3))
    background = roundedBtn(surfaceSoft(), Color.TRANSPARENT, 99)
}

private fun MainActivity.sectionCaption(text: String): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_NANO_LG)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.10f
    setTextColor(muted())
    setPadding(0, dp(12), 0, dp(6))
}

// ───────────── step actions (async, all writes on Dispatchers.IO) ─────────────

internal fun MainActivity.pathMove(id: Long, delta: Int) {
    lifecycleScope.launch {
        val moved = withContext(Dispatchers.IO) { paths()?.move(id, delta) == true }
        if (!moved) toast("This step cannot move further.")
        pathRerender()
    }
}

internal fun MainActivity.pathSetReview(id: Long, status: Int) {
    lifecycleScope.launch {
        withContext(Dispatchers.IO) { paths()?.setReview(id, status) }
        pathRerender()
    }
}

internal fun MainActivity.pathDelete(id: Long, title: String = "this step") {
    AlertDialog.Builder(this)
        .setTitle("Delete care-path step?")
        .setMessage("\"$title\" and any sub-steps will be permanently removed from your device.")
        .setNegativeButton("Cancel", null)
        .setPositiveButton("Delete") { _, _ ->
            lifecycleScope.launch {
                runCatching { withContext(Dispatchers.IO) { paths()?.delete(id) } }
                    .onSuccess { toast("Step deleted."); pathRerender() }
                    .onFailure { toast("Could not delete step.") }
            }
        }
        .show()
}

// ───────────── step editor ─────────────

internal fun MainActivity.showStepEditor(model: PathModel, existing: PathStep?, parentId: Long?, kind: String) {
    closePathEditor()
    val form = ScrollView(this).apply {
        background = rounded(cardBg(), Color.TRANSPARENT, 20)
        clipToOutline = true
    }
    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(19), dp(17), dp(19), dp(19)) }

    body.addView(TextView(this).apply {
        text = when {
            existing != null -> "Edit step"
            kind == "phase" -> "Add phase"
            parentId == null -> "Add top-level step"
            else -> "Add sub-step"
        }
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    body.addView(TextView(this).apply {
        text = model.e.name
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setPadding(0, dp(3), 0, dp(8))
    }, LinearLayout.LayoutParams(-1, -2))

    fun fieldLabel(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = ts(TypeScale.SP_NANO_LG)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.08f
        setTextColor(muted())
        setPadding(0, dp(13), 0, dp(5))
    }

    fun input(lines: Int): EditText = EditText(this).apply {
        inputType = InputType.TYPE_CLASS_TEXT or
            (if (lines > 1) InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            else InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(fg())
        background = rounded(bg(), lineColor(), 12)
        setPadding(dp(13), dp(11), dp(13), dp(11))
        if (lines > 1) { minLines = lines; gravity = Gravity.TOP } else setSingleLine(true)
        setLineSpacing(0f, 1.15f)
    }

    val titleInput = input(1)
    titleInput.setText(existing?.title ?: "")
    body.addView(fieldLabel("TITLE"), LinearLayout.LayoutParams(-1, -2))
    body.addView(titleInput, LinearLayout.LayoutParams(-1, -2))

    val timingInput = input(1)
    timingInput.setText(existing?.timingLabel ?: "")
    body.addView(fieldLabel("TIMING — for example \"0–2 h\", \"Day 1–3\", \"Follow-up\""), LinearLayout.LayoutParams(-1, -2))
    body.addView(timingInput, LinearLayout.LayoutParams(-1, -2))

    body.addView(fieldLabel("THERAPY LINE"), LinearLayout.LayoutParams(-1, -2))
    val lineOpts = listOf("", "first", "second", "supportive")
    val lineLabels = listOf("Unassigned", "First-line", "Second-line", "Supportive")
    var chosenLine = existing?.line ?: ""
    body.addView(segmented(lineLabels, lineOpts.indexOf(chosenLine).coerceAtLeast(0)) { picked -> chosenLine = lineOpts[picked] },
        LinearLayout.LayoutParams(-1, -2))

    val detailInput = input(3)
    detailInput.setText(existing?.detail ?: "")
    body.addView(fieldLabel("NOTES"), LinearLayout.LayoutParams(-1, -2))
    body.addView(detailInput, LinearLayout.LayoutParams(-1, -2))

    val btns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(14), 0, 0) }
    btns.addView(detailAction("Cancel") { closePathEditor() })
    if (existing != null && !existing.shipped) {
        btns.addView(detailAction("Delete") {
            closePathEditor()
            pathDelete(existing.id, existing.title)
        })
    }
    btns.addView(primaryButton("Save step") {
        val title = titleInput.text.toString().trim()
        if (title.isEmpty()) { toast("Give the step a title."); return@primaryButton }
        val store = paths()
        if (store == null) { toast("The care-path store is not available."); return@primaryButton }
        val detail = detailInput.text.toString().trim()
        val timing = timingInput.text.toString().trim()
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (existing == null) store.addStep(model.e.id, parentId, kind, title, detail, timing, chosenLine, null)
                else store.setText(existing.id, title, detail, timing, chosenLine)
            }
            closePathEditor()
            pathRerender()
        }
    })
    body.addView(btns, LinearLayout.LayoutParams(-1, -2))

    form.addView(body, ViewGroup.LayoutParams(-1, -2))
    pathEditorOverlay = presentContentOverlay(form, 430, 86) { closePathEditor() }
}

private fun MainActivity.confirmRebuild(model: PathModel) {
    closePathEditor()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 20)
        setPadding(dp(19), dp(19), dp(19), dp(19))
    }
    card.addView(TextView(this).apply {
        text = "Rebuild draft?"
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    card.addView(TextView(this).apply {
        text = "All local steps of this care path — including confirmed ones — are replaced by a thin draft derived from the condition's linked organisms and therapies. Bundled shipped steps are not affected."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.15f)
        setPadding(0, dp(8), 0, 0)
    }, LinearLayout.LayoutParams(-1, -2))
    val btns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(14), 0, 0) }
    btns.addView(detailAction("Cancel") { closePathEditor() })
    btns.addView(primaryButton("Rebuild") {
        val store = paths()
        val k = knowledge()
        if (store == null || k == null) { toast("Not available."); return@primaryButton }
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { store.replaceDraft(k, model.e.id) }
            closePathEditor()
            toast("Draft rebuilt from linked data.")
            pathRerender()
        }
    })
    card.addView(btns, LinearLayout.LayoutParams(-1, -2))
    pathEditorOverlay = presentContentOverlay(card, 400, 60) { closePathEditor() }
}

// ───────────── export ─────────────

internal fun MainActivity.showPathMenu(anchor: View, model: PathModel) {
    val popup = PopupMenu(this, anchor)
    popup.menu.add(0, 1, 0, "Print / save as PDF")
    popup.menu.add(0, 2, 1, "Save as TXT")
    popup.menu.add(0, 3, 2, "Save as DOCX")
    popup.menu.add(0, 4, 3, "Share text")
    // Mind-map formats (problem 9); the image format lives on the map toolbar,
    // where the canvas view it renders is available.
    popup.menu.add(0, 5, 4, "Share map (interactive HTML)")
    popup.menu.add(0, 6, 5, "Share map outline")
    popup.setOnMenuItemClickListener { item ->
        exportCarePath(model, item.itemId)
        true
    }
    popup.show()
}

internal fun MainActivity.exportCarePath(model: PathModel, action: Int) {
    if (action == 5 || action == 6) {
        val stages = buildMindStagesCached(model)
        if (stages.isEmpty()) {
            toast("No mind map yet for this condition")
            return
        }
        if (action == 5) shareMindMapHtml(model.e.name, stages)
        else shareMindMapOutline(model.e.name, stages)
        return
    }
    lifecycleScope.launch {
        val text = withContext(Dispatchers.IO) { pathPlainText(model) }
        val safe = model.e.name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "care-path" }
        when (action) {
            1 -> printPdf("Care path — ${model.e.name}", text)
            2 -> createFile("text/plain", "$safe-care-path.txt", text)
            // DOCX parity with the entity page / comparison exports: same
            // gated pathPlainText as PDF/TXT/Share, wrapped by docxBytes.
            3 -> createBinaryFile(
                DOCX_MIME, "$safe-care-path.docx",
                withContext(Dispatchers.IO) { docxBytes(text) }
            )
            4 -> share("Omni Path — care path ${model.e.name}", text)
        }
    }
}

/**
 * The single care-path export text behind PDF/TXT/DOCX/Share. It reads only
 * [model], which loadPathModel already Krabbe-gated (steps, findings,
 * sources, attrs), so every format carries the same gated text.
 */
internal fun pathPlainText(model: PathModel): String = buildString {
    append("Care path — ").append(model.e.name).append('\n')
    append("Sequenced steps with timing. Bundled steps are automatic derivations that quote the bundled sources and are not a reviewed guideline.\n\n")
    fun emit(steps: List<PathStep>) {
        val children = HashMap<Long, MutableList<PathStep>>()
        steps.forEach { s -> s.parentId?.let { p -> children.getOrPut(p) { ArrayList() }.add(s) } }
        children.values.forEach { it.sortWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
        var n = 0
        fun walk(s: PathStep, depth: Int) {
            n += 1
            append("  ".repeat(depth)).append(n).append(". ").append(s.title)
            if (s.timingLabel.isNotBlank()) append(" [").append(s.timingLabel).append(']')
            if (s.line.isNotBlank()) append(" (").append(lineDisplay(s.line)).append(')')
            append(when {
                s.shipped && s.reviewStatus == 1 -> " [curated]"
                s.reviewStatus == 1 -> " [confirmed]"
                s.reviewStatus == 2 -> " [hidden]"
                else -> " [draft]"
            })
            val refName = s.refEntityId?.let { model.names[it] }
            if (refName != null) append(" — see: ").append(refName)
            append('\n')
            // v30: the per-step summary leads every exported entry (same line the Compare tab shows).
            val sum = model.summaryOf(s).replace("\n", " ")
            if (sum.isNotBlank() && sum != s.title) append("  ".repeat(depth)).append("   ").append(sum).append('\n')
            if (s.detail.isNotBlank()) append("  ".repeat(depth)).append("   ").append(s.detail.noAdded().replace("\n", " ")).append('\n')
            // v6/v7 shipped content in exports: findings, dosing, attributes, then provenance.
            model.findings[s.id]?.takeIf { it.isNotEmpty() }?.let { fs ->
                append("  ".repeat(depth)).append("   Expected findings:\n")
                fs.forEach { f -> append("  ".repeat(depth)).append("     • ").append(f.text).append('\n') }
            }
            model.doses[s.id]?.takeIf { it.isNotEmpty() }?.let { ds ->
                append("  ".repeat(depth)).append("   Dosing (reference):\n")
                ds.forEach { d ->
                    val pop = populationDisplay(d.population)
                    append("  ".repeat(depth)).append("     • ")
                    if (pop.isNotBlank()) append(pop).append(": ")
                    if (!d.route.isNullOrBlank()) append(d.route).append(" ")
                    append(d.doseText.noAdded())
                    d.frequencyText?.takeIf { it.isNotBlank() }?.let { append(", ").append(it.noAdded()) }
                    d.durationText?.takeIf { it.isNotBlank() }?.let { append(" — ").append(it.noAdded()) }
                    d.sourceTag?.takeIf { it.isNotBlank() }?.let { append("  (").append(it).append(')') }
                    append("  [").append(d.category.label).append(']')
                    append('\n')
                }
            }
            model.attrs[s.id]?.filter { it.key !in MT_HIDDEN_ATTRS }?.takeIf { it.isNotEmpty() }?.let { at ->
                append("  ".repeat(depth)).append("   Details:\n")
                at.forEach { a -> append("  ".repeat(depth)).append("     • ").append(attrKeyDisplay(a.key)).append(": ").append(a.value.noAdded()).append('\n') }
            }
            model.sources[s.id]?.takeIf { it.isNotEmpty() }?.let { ps ->
                append("  ".repeat(depth)).append("   Sources:\n")
                ps.forEach { p ->
                    append("  ".repeat(depth)).append("     • ").append(p.source)
                    p.quote?.takeIf { it.isNotBlank() }?.let { append(" — \"").append(it).append('"') }
                    append('\n')
                }
            }
            (children[s.id] ?: emptyList()).forEach { walk(it, depth + 1) }
        }
        steps.filter { it.parentId == null }
            .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
            .forEach { walk(it, 0) }
    }
    if (model.shipped.isNotEmpty()) { append("== Bundled (derived, read-only) ==\n"); emit(model.shipped); append('\n') }
    if (model.local.isNotEmpty()) { append("== Your path ==\n"); emit(model.local); append('\n') }
    append("Exported from Omni Path")
}
