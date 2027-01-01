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

// Linked entity pages (conditions, drugs, classes, organisms) with hot links and back stack.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.systemName(id: String): String {
    // v56: one merged Explore field name, not the database's comma label.
    if (id == EMERGENCY_SYSTEM_ID) return EMERGENCY_FIELD_LABEL
    val cache = systemCache ?: (knowledge()?.systems()?.toMap() ?: emptyMap()).also { systemCache = it }
    return cache[id] ?: id
}

internal fun MainActivity.typeLabel(type: String): String = when (type) {
    "CON" -> "Condition"
    "DRG" -> "Drug"
    "ORG" -> "Organism"
    "CLS" -> "Drug class"
    else -> type
}

internal fun MainActivity.typeColor(type: String): Int = when (type) {
    "ORG" -> typeOrgColor()
    "DRG" -> typeDrgColor()
    "CLS" -> typeClsColor()
    else -> primary()
}

/** Turns "⟦TYPE:id|label⟧" markup (written by the build pipeline) into tappable spans. */
internal fun MainActivity.linked(rawMarkup: String): CharSequence {
    val markup = cleanDisplayText(rawMarkup)
    val sb = android.text.SpannableStringBuilder()
    var i = 0
    while (i < markup.length) {
        val open = markup.indexOf('\u27e6', i)
        if (open < 0) { sb.append(markup, i, markup.length); break }
        val close = markup.indexOf('\u27e7', open)
        if (close < 0) { sb.append(markup, i, markup.length); break }
        sb.append(markup, i, open)
        val inner = markup.substring(open + 1, close)
        val bar = inner.indexOf('|')
        if (bar < 0) {
            sb.append(inner)
        } else {
            val id = inner.substring(0, bar)
            val start = sb.length
            sb.append(inner.substring(bar + 1))
            val color = typeColor(id.substringBefore(':'))
            sb.setSpan(object : android.text.style.ClickableSpan() {
                override fun onClick(widget: View) { openEntity(id) }
                override fun updateDrawState(ds: android.text.TextPaint) {
                    ds.color = color
                    ds.isUnderlineText = true
                }
            }, start, sb.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        i = close + 1
    }
    return sb
}

internal fun MainActivity.linkedBody(markup: String): TextView = TextView(this).apply {
    text = linked(markup)
    textSize = ts(TypeScale.SP_BODY)
    setTextColor(fg())
    setLineSpacing(0f, 1.32f)
    movementMethod = android.text.method.LinkMovementMethod.getInstance()
    highlightColor = Color.TRANSPARENT
}

internal fun MainActivity.openEntity(id: String) {
    val k = knowledgeOrToast() ?: return
    if (k.entity(id) == null) { toast("This entry could not be found."); return }
    if (navStack.lastOrNull() != id) navStack.add(id)
    while (navStack.size > 60) navStack.removeAt(0)
    recent.remove(id)
    recent.addFirst(id)
    while (recent.size > 20) recent.removeLast()
    persist()
    renderEntity(false)
}

internal fun MainActivity.entityBack() {
    if (navStack.isNotEmpty()) navStack.removeAt(navStack.size - 1)
    if (navStack.isEmpty()) closeEntityOverlay() else renderEntity(false)
}

internal fun MainActivity.closeEntities() {
    navStack.clear()
    closeEntityOverlay()
}

internal fun MainActivity.closeEntityOverlay() {
    entityOverlay?.let { overlay -> (overlay.parent as? ViewGroup)?.removeView(overlay) }
    entityOverlay = null
    entityScroll = null
}

/** Severity tier of a condition as a coloured card, then when it develops, how soon to treat and its course. */
private fun MainActivity.profileCard(profile: Map<String, String>): View {
    val severity = profile["severity"].orEmpty()
    val tone = severityColor(severity)
    // Clean form (v60 release): flat, no container or border — the severity and its timing
    // sit directly on the page like every other detail section.
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(12), 0, 0)
    }
    card.addView(eyebrow("SEVERITY AND TIMING"))
    card.addView(TextView(this).apply {
        text = severity
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(tone)
        setPadding(0, dp(5), 0, dp(6))
    })
    listOf("onset" to "Onset", "urgency" to "Treatment", "course" to "Course").forEach { (kind, label) ->
        profile[kind]?.let { value ->
            card.addView(TextView(this).apply {
                text = "$label: $value"
                textSize = ts(TypeScale.SP_BODY_SM_LG)
                setTextColor(fg())
                setLineSpacing(0f, 1.22f)
            })
        }
    }
    profile["window"]?.takeIf { it.isNotBlank() }?.let { target ->
        card.addView(TextView(this).apply {
            text = "Time target: $target"
            textSize = ts(TypeScale.SP_BODY_SM_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(3), 0, 0)
        })
    }
    card.addView(TextView(this).apply {
        text = "AI-drafted reference classification, not clinically reviewed. Confirm against local guidance."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setPadding(0, dp(6), 0, 0)
    })
    return card
}

/**
 * Light, unboxed section heading (v32): the same typography a detail card uses for its title, but
 * standing directly on the page so whole blocks (the care path) can shed their outer container.
 */
internal fun MainActivity.sectionHeading(text: String): View = TextView(this).apply {
    this.text = text.uppercase(Locale.US)
    textSize = ts(TypeScale.SP_LABEL)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.1f
    setTextColor(primary())
    maxLines = Int.MAX_VALUE
    setPadding(0, dp(12), dp(4), dp(6))
}

internal fun MainActivity.relGroups(type: String): List<Pair<String, String>> = when (type) {
    "ORG" -> listOf("CAUSES" to "Associated conditions", "TREATED_WITH" to "Treated with", "MENTIONS" to "Mentions", "MENTIONED_IN" to "Mentioned in")
    "CON" -> listOf("CAUSED_BY" to "Organisms", "TREATED_BY" to "Treatments", "MENTIONS" to "See also", "MENTIONED_IN" to "Mentioned in")
    "DRG" -> listOf("TREATS" to "Used for", "ACTIVE_AGAINST" to "Active against", "MEMBER_OF" to "Class", "INTERACTS_WITH" to "Interacts with", "MENTIONS" to "Mentions", "MENTIONED_IN" to "Mentioned in")
    else -> listOf("HAS_MEMBER" to "Drugs in this class", "MEMBER_OF" to "Part of", "TREATS" to "Used for", "MENTIONED_IN" to "Mentioned in")
}

internal fun MainActivity.relChip(r: KnowledgeDb.Related): View = TextView(this).apply {
    text = r.name
    textSize = ts(TypeScale.SP_LABEL)
    setTextColor(typeColor(r.type))
    // Minimum touch height only; the chip wraps its content and long names take a second
    // line instead of clipping (problem 3).
    minHeight = dp(36)
    maxLines = Int.MAX_VALUE
    gravity = Gravity.CENTER
    setPadding(dp(13), dp(7), dp(13), dp(7))
    background = roundedBtn(if (r.how == "mention") cardBg() else blend(surfaceSoft(), typeColor(r.type), 0.08f), if (r.how == "mention") lineColor() else typeColor(r.type), 99)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { openEntity(r.id) }
}

/** Expand all / Collapse all for the detail-page prose sections (clean form, v60 release).
 * Toggles the already-built section cards in place — no database reload, no page rebuild.
 * Each card's tag carries its heading, which keys the collapsed-state set. */
private fun MainActivity.detailSectionControls(id: String, cards: List<DetailCard>): View {
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    row.addView(textButton("Expand all") {
        cards.forEach { card ->
            collapsedDetailSections.remove("$id|${card.tag as? String}")
            card.setCollapsed(false)
        }
    })
    row.addView(textButton("Collapse all") {
        cards.forEach { card ->
            collapsedDetailSections.add("$id|${card.tag as? String}")
            card.setCollapsed(true)
        }
    })
    return row
}

internal fun MainActivity.addConnections(body: LinearLayout, e: KnowledgeDb.Entity, data: EntityPageData) {
    // Mention relations (MENTIONS / MENTIONED_IN) live in the See-also hub
    // (addSeeAlsoHub, v61 6C task 22); Connections keeps the structured links.
    val groups = relGroups(e.type).filter {
        it.first != "MENTIONS" && it.first != "MENTIONED_IN" && (data.counts[it.first] ?: 0) > 0
    }
    if (groups.isEmpty()) return
    // Phase 4 fix (1): Show all/fewer rebuilds only this card from loaded data,
    // instead of renderEntity(true) reloading the whole page.
    val holder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(holder)
    fun build() {
    holder.removeAllViews()
    val card = detailCardContainer("Connections")
    groups.forEach { (rel, label) ->
        val n = data.counts[rel] ?: 0
        val key = e.id + "|" + rel
        val expanded = expandedRel.contains(key)
        card.content.addView(TextView(this).apply {
            text = "$label · $n"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(12), 0, dp(6))
        })
        val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
        (data.related[rel] ?: emptyList()).forEach { flow.addView(relChip(it)) }
        card.content.addView(flow, LinearLayout.LayoutParams(-1, -2))
        if (n > 24) {
            card.content.addView(textButton(if (expanded) "Show fewer" else "Show all $n") {
                if (expanded) expandedRel.remove(key) else expandedRel.add(key)
                build()
            })
        }
    }
    card.content.addView(TextView(this).apply {
        text = "Solid outline: documented link. Light outline: mentioned in the text."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setPadding(0, dp(12), 0, 0)
    })
    holder.addView(card)
    }
    build()
}

/**
 * See-also hub (v61 6C task 22): one deduped card for every mention-linked
 * related topic, grouped by topic type, for all entity types — replacing the
 * scattered "See also" / "Mentions" / "Mentioned in" groups (drug classes
 * previously loaded no MENTIONS at all). The twin counterpart and specialty
 * siblings are excluded: they already have their own links on this page.
 * Existing stored links only, labelled needs-review; no new clinical claim.
 */
internal fun MainActivity.addSeeAlsoHub(body: LinearLayout, e: KnowledgeDb.Entity, data: EntityPageData) {
    val mentions = data.related["MENTIONS"].orEmpty()
    val mentionedIn = data.related["MENTIONED_IN"].orEmpty()
    if (mentions.isEmpty() && mentionedIn.isEmpty()) return
    val exclude = buildSet {
        data.counterpart?.let { add(it.id) }
        data.siblingGroups.forEach { group -> group.topics.forEach { add(it.id) } }
    }
    val expanded = expandedRel.contains(e.id + "|MENTIONS") ||
        expandedRel.contains(e.id + "|MENTIONED_IN")
    val groups = seeAlsoHubGroups(
        selfId = e.id,
        excludeIds = exclude,
        mentions = mentions,
        mentionedIn = mentionedIn,
        capPerGroup = if (expanded) 500 else SEE_ALSO_PER_GROUP
    )
    if (groups.isEmpty()) return
    val shown = groups.sumOf { it.topics.size }
    val unique = groups.sumOf { it.total }
    val card = detailCardContainer("See also")
    card.content.addView(TextView(this).apply {
        text = "Related topics linked from or mentioning this page · $unique · needs review"
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setPadding(0, 0, 0, dp(2))
    })
    groups.forEach { group ->
        card.content.addView(TextView(this).apply {
            text = "${group.label} · ${group.total}"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            maxLines = Int.MAX_VALUE
            setPadding(0, dp(12), 0, dp(6))
        })
        val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
        group.topics.forEach { topic ->
            val chip = relChip(topic.related)
            chip.contentDescription =
                topic.related.name + " — " + topic.relations.joinToString(", ")
            flow.addView(chip)
        }
        card.content.addView(flow, LinearLayout.LayoutParams(-1, -2))
    }
    // More mention links exist than were loaded (per-relation cap at load time):
    // expanding reloads the page with the full lists, keeping scroll position.
    val stored = (data.counts["MENTIONS"] ?: 0) + (data.counts["MENTIONED_IN"] ?: 0)
    val loaded = mentions.size + mentionedIn.size
    if (expanded || shown < unique || loaded < stored) {
        card.content.addView(textButton(if (expanded) "Show fewer" else "Show all linked topics") {
            if (expanded) {
                expandedRel.remove(e.id + "|MENTIONS")
                expandedRel.remove(e.id + "|MENTIONED_IN")
            } else {
                expandedRel.add(e.id + "|MENTIONS")
                expandedRel.add(e.id + "|MENTIONED_IN")
            }
            renderEntity(true)
        })
    }
    card.content.addView(TextView(this).apply {
        text = "Solid outline: documented link. Light outline: mentioned in the text."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setPadding(0, dp(12), 0, 0)
    })
    body.addView(card)
}

/**
 * Specialty membership chips below the title (v61 6C task 20): every specialty/branch
 * this topic is filed under, from its stored facets. Tapping a chip jumps across to
 * that branch in Explore ([openSpecialtyMembership]) — the same flat category chips
 * the related-tool links use, no new colours or motion.
 */
internal fun MainActivity.addSpecialtyMembershipLinks(body: LinearLayout, data: EntityPageData) {
    if (data.specialties.isEmpty()) return
    body.addView(sectionHeading("Specialties"))
    val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    data.specialties.forEach { membership ->
        val chip = categoryChip(membership.chipLabel + " ›", false) {
            openSpecialtyMembership(membership)
        }
        // Wrap content: a long membership label wraps inside its chip, never clips.
        chip.layoutParams = ViewGroup.MarginLayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        (chip as? TextView)?.maxLines = Int.MAX_VALUE
        flow.addView(chip)
    }
    body.addView(flow, LinearLayout.LayoutParams(-1, -2))
}

/**
 * Sibling topics (v61 6C task 20): other topics filed under the same specialty
 * branch, grouped by membership and capped, each chip jumping straight to that
 * topic; "Browse all" jumps to the full branch list in Explore. Membership-derived
 * navigation only — no relatedness or clinical claim is made about the siblings.
 */
internal fun MainActivity.addSiblingTopics(body: LinearLayout, data: EntityPageData) {
    if (data.siblingGroups.isEmpty()) return
    val card = detailCardContainer("More in this specialty")
    data.siblingGroups.forEach { group ->
        card.content.addView(TextView(this).apply {
            text = "${group.membership.chipLabel} · ${group.total}"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            maxLines = Int.MAX_VALUE
            setPadding(0, dp(12), 0, dp(6))
        })
        val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
        group.topics.forEach { row ->
            flow.addView(relChip(KnowledgeDb.Related(row.id, row.name, row.type, "structured")))
        }
        card.content.addView(flow, LinearLayout.LayoutParams(-1, -2))
        if (group.total > group.topics.size) {
            card.content.addView(textButton("Browse all ${group.total} in ${group.membership.siblingLabel}") {
                openSpecialtyMembership(group.membership)
            })
        }
    }
    body.addView(card)
}

/**
 * Clinical-first ordering of existing, explicitly labelled source sections.
 * This changes presentation only; it does not infer, rewrite or manufacture clinical advice.
 */
private fun clinicalSectionRank(type: String, heading: String): Int {
    val h = heading.trim().lowercase(Locale.US).replace(Regex("\\s+"), " ")
    val order = when (type) {
        "CON" -> listOf(
            "clinical features", "diagnosis", "management", "treatment",
            "non-pharmacological treatment", "pharmacological treatment", "aetiology",
            "prognosis", "high-yield note", "notes", "pathogenesis", "morphology"
        )
        "DRG" -> listOf(
            "overview", "indications", "dosing (reference)", "monitoring", "contraindications",
            "interactions", "adverse effects", "pregnancy & breastfeeding",
            "mechanism of action", "pharmacokinetics"
        )
        "ORG" -> listOf(
            "description", "clinical spectrum", "diagnosis", "diagnostic approach",
            "laboratory diagnosis", "treatment", "treatment guidelines", "management",
            "antimicrobial resistance", "antiviral resistance", "antiparasitic resistance",
            "infection control", "prevention", "epidemiology", "pathogenesis",
            "pathogenesis clinical outcomes", "virulence factors", "special notes",
            "morphology", "culture characteristics", "biochemical properties", "susceptibility testing",
            "replication cycle"
        )
        else -> emptyList()
    }
    val rank = order.indexOf(h)
    return if (rank < 0) 10_000 else rank
}

private fun clinicalSectionLabel(type: String, heading: String): String = when {
    type == "DRG" && heading.equals("Dosing (reference)", true) -> "Dosing"
    type == "ORG" && heading.equals("Clinical Spectrum", true) -> "Clinical spectrum"
    type == "ORG" && heading.equals("Diagnostic Approach", true) -> "Diagnosis"
    else -> heading
}

/**
 * Everything one entity page needs from the database. Fetched in a single background pass by
 * [loadEntityPageData]; building the views then never touches the database on the main thread.
 * For conditions, [pathModel] carries the FULL care-path model (both layers, findings, dosing
 * rows, provenance and v7 attributes) so the page embeds the same dual-view block the Omni path
 * tab hosts (v31).
 */
internal class EntityPageData(
    val e: KnowledgeDb.Entity,
    val crumbNames: List<String>,
    val persps: List<KnowledgeDb.Perspective>,
    val chosen: String,
    val sections: List<KnowledgeDb.Section>,
    val counts: Map<String, Int>,
    val related: Map<String, List<KnowledgeDb.Related>>,
    val built: String,
    val buildId: String,
    val disclaimer: String,
    val pathModel: PathModel? = null,
    val profile: Map<String, String> = emptyMap(),
    val references: List<String> = emptyList(),
    /**
     * The adult/paediatric twin counterpart of this condition (SPEC §5.3), read from the
     * systematic bidirectional twin MENTIONS edges via [KnowledgeDb.counterpart]. Only
     * set for single-perspective conditions: multi-perspective entities keep the
     * perspective switcher instead. Null when the entity has no twin.
     */
    val counterpart: KnowledgeDb.Related? = null,
    /** True when [counterpart] is the paediatric twin (this entity is the adult twin). */
    val counterpartIsPaediatric: Boolean = false,
    /**
     * Stored specialty membership (v61 6C task 20), resolved against the taxonomy.
     * Conditions only — the specialty facets file conditions; other types stay empty.
     */
    val specialties: List<SpecialtyMembership> = emptyList(),
    /** Sibling topics per membership (same branch, self excluded, capped). */
    val siblingGroups: List<SiblingGroup> = emptyList()
)

/** Chip label for a care-path step category; the one vocabulary shared by the entity page and the path timeline. */
internal fun carePathCategoryLabel(category: String): String = when (category) {
    "gold_standard" -> "Gold standard"
    "antibiotic" -> "Antibiotic"
    "antiviral" -> "Antiviral"
    "antifungal" -> "Antifungal"
    "antiparasitic" -> "Antiparasitic"
    "corticosteroid" -> "Corticosteroid"
    "anticonvulsant" -> "Anticonvulsant"
    "immunosuppressant" -> "Immunosuppressant"
    "immunoglobulin" -> "Immunoglobulin"
    "anticoagulant" -> "Anticoagulant"
    "antiplatelet" -> "Antiplatelet"
    "cardiovascular" -> "Cardiovascular"
    "bronchodilator" -> "Bronchodilator"
    "analgesic" -> "Analgesia"
    "transfusion" -> "Blood products"
    "haematinic" -> "Iron / haematinic"
    "vitamin" -> "Vitamins"
    "hormone" -> "Hormonal"
    "fluid" -> "Fluids"
    "nutrition" -> "Nutrition"
    "vaccine" -> "Vaccination"
    "supportive" -> "Supportive"
    "surgical" -> "Surgical"
    "general" -> "General measures"
    else -> category
}

/** One stored investigation/differential step surfaced on the condition page (M8 task 17). */
internal data class InvestigationItem(
    val title: String,
    val detail: String,
    val findings: List<String>,
    val refEntityId: String?,
    val needsReview: Boolean
)

/** A labelled lane (Gold standard, Laboratory & blood, Differentials, …) of [InvestigationItem]s. */
internal data class InvestigationLane(val name: String, val items: List<InvestigationItem>)

/** Headings whose prose is surfaced in the Investigations & differential block instead of Reference details. */
internal fun isDiagnosisHeading(heading: String): Boolean =
    heading.trim().lowercase(Locale.US).replace(Regex("\\s+"), " ") in setOf(
        "diagnosis", "diagnostic approach", "laboratory diagnosis", "investigations"
    )

/**
 * M8 task 17 (UI slice only): group the Diagnose phase's already-loaded care-path steps into the
 * same investigation lanes the mind map uses ([investigationGroup]), attaching each step's stored
 * expected findings. Presentation only — no registry (6A/6B) data is read, no clinical claim is
 * added or rewritten, conflicts are shown as stored rather than resolved, and dose rows are
 * never surfaced here. Steps the mind map moves into Definition are excluded, as there.
 */
internal fun investigationDifferentialLanes(model: PathModel?): List<InvestigationLane> {
    if (model == null) return emptyList()
    val ctx = MtBuildCtx(model)
    val phase = ctx.phase("diagnose") ?: return emptyList()
    val steps = ctx.descendants(phase).filter {
        it.kind == "step" && it.id !in ctx.definitionMovedIds
    }
    if (steps.isEmpty()) return emptyList()
    val groups = linkedMapOf<String, MutableList<InvestigationItem>>()
    steps.forEach { step ->
        val group = investigationGroup(step.title, step.category)
        groups.getOrPut(group) { mutableListOf() }.add(
            InvestigationItem(
                title = cleanDisplayText(step.title),
                detail = cleanDisplayText(step.detail),
                findings = model.findings[step.id].orEmpty()
                    .map { cleanDisplayText(it.text) }.filter { it.isNotBlank() },
                refEntityId = step.refEntityId,
                needsReview = (step.shipped && step.reviewStatus == 0) ||
                    ctx.attr(step, "added") == "1"
            )
        )
    }
    val order = listOf(
        "Gold standard", "Immediate / serial", "Laboratory & blood", "Urine",
        "Imaging", "Targeted tests", "Criteria and scores", "Differentials"
    )
    return order.mapNotNull { name ->
        groups[name]?.takeIf { it.isNotEmpty() }?.let { InvestigationLane(name, it.take(24)) }
    }
}

/**
 * The labelled "Investigations & differential" block on a condition page: the stored Diagnosis
 * prose, then the investigation lanes with expected findings. Everything shown is existing
 * needs-review content, labelled as such; nothing is promoted or newly claimed.
 */
private fun MainActivity.addInvestigationsDifferential(
    body: LinearLayout,
    data: EntityPageData
): View? {
    val diagnosis = data.sections.filter { isDiagnosisHeading(it.heading) && it.body.isNotBlank() }
    val lanes = investigationDifferentialLanes(data.pathModel)
    if (diagnosis.isEmpty() && lanes.isEmpty()) return null
    val card = detailCardContainer("Investigations & differential")
    (card as View).tag = "anchor:investigations-differential"
    card.content.addView(TextView(this).apply {
        text = "Needs review — stored reference content, confirm against local protocols before clinical use."
        textSize = ts(TypeScale.SP_CAPTION_LG)
        setTextColor(muted())
        setPadding(0, 0, 0, dp(6))
    })
    diagnosis.forEach { section ->
        card.content.addView(linkedBody(section.body))
    }
    lanes.forEach { lane ->
        card.content.addView(TextView(this).apply {
            text = lane.name.uppercase(Locale.US)
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(12), 0, dp(4))
        })
        lane.items.forEach { item ->
            val label = item.title +
                (if (item.needsReview) " · needs review" else "") +
                (if (item.detail.isNotBlank() && item.detail != item.title) "\n" + item.detail else "") +
                (if (item.findings.isNotEmpty())
                    "\nExpected findings\n" + item.findings.joinToString("\n") { "• $it" } else "")
            val ref = item.refEntityId
            card.content.addView(TextView(this).apply {
                text = label
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(fg())
                setLineSpacing(0f, 1.2f)
                setPadding(0, dp(3), 0, dp(3))
                if (ref != null) {
                    isClickable = true
                    setOnClickListener { openEntity(ref) }
                }
            })
        }
    }
    body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    return card
}

internal fun MainActivity.renderEntity(keepScroll: Boolean) {
    val k = knowledge() ?: return
    val id = navStack.lastOrNull() ?: return
    val gen = ++entityRenderGen
    val keepY = if (keepScroll) (entityScroll?.scrollY ?: 0) else 0
    hideKeyboard()
    lifecycleScope.launch {
        val data = withContext(Dispatchers.IO) { loadEntityPageData(k, id) }
        if (gen != entityRenderGen || isFinishing || data == null) return@launch
        buildEntityPage(id, data, keepY)
    }
}

/** All queries and zlib inflations for one entity page, off the main thread. */
private fun MainActivity.loadEntityPageData(k: KnowledgeRepository, id: String): EntityPageData? {
    val e = k.entity(id) ?: return null
    val crumbNames = navStack.dropLast(1).map { sid -> k.entity(sid)?.name ?: sid }
    val persps = k.perspectives(id)
    val chosen = perspChoice[id]?.takeIf { c -> persps.any { it.key == c } } ?: persps.firstOrNull()?.key ?: "main"
    // Krabbe vaccine warning: suppressed in the condition page's section
    // text (incl. the collapsible Red flags card) while unsigned
    // (HumanSignOffGate.kt); stored section text is untouched.
    val sections = k.sections(id, chosen).map {
        it.copy(body = suppressUnsignedKrabbeVaccineWarning(id, it.body))
    }
    val counts = k.relationCounts(id)
    val related = HashMap<String, List<KnowledgeDb.Related>>()
    relGroups(e.type).forEach { (rel, _) ->
        val n = counts[rel] ?: 0
        if (n > 0) related[rel] = k.related(id, rel, if (expandedRel.contains(e.id + "|" + rel)) 500 else 24)
    }
    // See-also hub (v61 6C task 22): mention links load for every type, including
    // drug classes whose relGroups carry no MENTIONS entry.
    listOf("MENTIONS", "MENTIONED_IN").forEach { rel ->
        val n = counts[rel] ?: 0
        if (n > 0 && rel !in related) {
            related[rel] = k.related(id, rel, if (expandedRel.contains(e.id + "|" + rel)) 500 else 24)
        }
    }
    val wantsFooter = e.type == "DRG" || e.type == "CON" || e.type == "ORG"
    // Care path (schema v7): conditions carry a derived, timed step tree in the shipped database.
    // v31 loads the FULL model (shipped + local layers, child content, summaries) so the page can
    // embed the same dual-view block the Omni path tab shows. Read-only on purpose: no ensureDraft()
    // here — merely opening a page must never write to the user's path store.
    val pathModel = if (e.type == "CON") {
        loadPathModel(k, paths(), e).takeIf { it.shipped.isNotEmpty() || it.local.isNotEmpty() }
    } else null
    val references = LinkedHashSet<String>()
    references.addAll(k.entityReferences(id))
    // Existing source labels in section text (BNF/BNFC/NICE etc.), packed as references.
    val sourceLabel = Regex("\\b(?:BNFC?|NICE)(?:\\s+\\d{2,4}(?:[-–]\\d{2,4})?)?\\b")
    sections.forEach { section -> sourceLabel.findAll(section.body).forEach { references.add(it.value) } }
    if (references.isEmpty()) {
        val perspectiveLabel = persps.firstOrNull { it.key == chosen }?.label?.takeIf { it.isNotBlank() } ?: "Overview"
        val headings = sections.map { it.heading }.distinct().joinToString(", ")
        references.add("Supplied teaching dataset — $perspectiveLabel" + if (headings.isNotBlank()) ": $headings" else "")
    }
    // Twin counterpart (SPEC §5.3): single-perspective conditions get a link to the other
    // twin instead of the perspective switcher. Multi-perspective entities keep the
    // switcher, so no counterpart is loaded for them.
    val counterpart = if (e.type == "CON" && persps.size <= 1) k.counterpart(id) else null
    val counterpartIsPaediatric = counterpart?.let { twin ->
        k.ageFacetValues(twin.id).any { it.equals("Paediatric", ignoreCase = true) }
    } ?: false
    // Specialty membership + sibling jump (v61 6C task 20): membership is the stored
    // specialty/subspecialty facets resolved against the taxonomy; siblings are the
    // other topics filed under the same branch, browsed A–Z in this topic's own age
    // group (the branch lists' split, so twins never duplicate) and capped per group.
    // Derived from existing membership data only — no new clinical content or claim.
    val membershipList: List<SpecialtyMembership>
    val siblingList: List<SiblingGroup>
    if (e.type == "CON") {
        val (specialtyIds, subspecialtyIds) = k.specialtyFacets(id)
        membershipList = resolveSpecialtyMemberships(specialtyTaxonomy(), specialtyIds, subspecialtyIds)
        val ageGroup = ageGroupFromAgeValues(k.ageFacetValues(id))
        siblingList = siblingGroups(
            selfId = id,
            candidates = membershipList.map { membership ->
                // The branch facet is authoritative for siblings; the specialty filter
                // is only for branch-less membership. One extra row covers self.
                val spec = KnowledgeDb.BrowseSpec(
                    types = listOf("CON"),
                    specialty = if (membership.subspecialtyId == null) membership.specialtyId else null,
                    subspecialty = membership.subspecialtyId,
                    ageGroup = ageGroup
                )
                membership to k.browseWithCount(spec, SIBLING_TOPICS_PER_GROUP + 1, 0)
            }
        )
    } else {
        membershipList = emptyList()
        siblingList = emptyList()
    }
    return EntityPageData(
        e = e,
        crumbNames = crumbNames,
        persps = persps,
        chosen = chosen,
        sections = sections,
        counts = counts,
        related = related,
        built = if (wantsFooter) k.meta("built") else "",
        buildId = if (wantsFooter) k.meta("build_id") else "",
        disclaimer = if (e.type == "DRG" || e.type == "CON") k.meta("disclaimer") else "",
        pathModel = pathModel,
        profile = if (e.type == "CON") k.profile(id) else emptyMap(),
        references = references.toList(),
        counterpart = counterpart,
        counterpartIsPaediatric = counterpartIsPaediatric,
        specialties = membershipList,
        siblingGroups = siblingList
    )
}

/** References packed at the end of every detail page from existing source metadata. */
private fun MainActivity.addReferences(body: LinearLayout, data: EntityPageData): View {
    val card = detailCardContainer("References")
    card.tag = "anchor:references"
    val refs = data.references.map { cleanDisplayText(it) }.filter { it.isNotBlank() }.distinct()
    if (refs.isEmpty()) {
        card.content.addView(TextView(this).apply {
            text = "Supplied teaching dataset."
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.2f)
        })
    } else {
        refs.forEachIndexed { index, ref ->
            card.content.addView(TextView(this).apply {
                text = "${index + 1}. $ref"
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(fg())
                setLineSpacing(0f, 1.2f)
                setPadding(0, if (index == 0) 0 else dp(5), 0, 0)
            })
        }
    }
    body.addView(card)
    return card
}

private fun MainActivity.buildEntityPage(id: String, data: EntityPageData, keepY: Int) {
    val k = knowledge() ?: return
    val e = data.e
    closeEntityOverlay()

    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        clipToOutline = true
    }
    val header = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(4))
    }
    val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    if (navStack.size > 1) top.addView(iconAction("←", fg(), false, "Back") { entityBack() })
    val crumbTitle = typeLabel(e.type).uppercase(Locale.US) + (if (e.system.isNotEmpty()) "  ·  " + systemName(e.system).uppercase(Locale.US) else "")
    top.addView(eyebrow(crumbTitle), LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
    val itemKey = if (e.type == "ORG") id.substringAfter(':') else id
    // Phase 4 fix (1): compare/bookmark update their own icon in place; the page
    // (and its loaded PathModel) is not rebuilt for an icon change.
    if (e.type != "CLS") {
        lateinit var compareBtn: View
        fun paintCompare() {
            val picked = selectedCompare.contains(itemKey)
            (compareBtn as TextView).text = if (picked) "✓" else "+"
            compareBtn.background = roundedBtn(
                if (picked) blend(surfaceSoft(), primary(), 0.12f) else cardBg(),
                if (picked) primary() else lineColor(), 11, if (picked) 2 else 1
            )
            compareBtn.contentDescription = if (picked) "Remove from comparison" else "Add to comparison"
        }
        compareBtn = iconAction(
            if (selectedCompare.contains(itemKey)) "✓" else "+", primary(),
            selectedCompare.contains(itemKey),
            if (selectedCompare.contains(itemKey)) "Remove from comparison" else "Add to comparison"
        ) {
            if (toggleCompare(itemKey)) { onSelectionChanged(); paintCompare() }
        }
        top.addView(compareBtn)
    }
    lateinit var bookmarkBtn: View
    fun paintBookmark() {
        val saved = bookmarks.contains(itemKey)
        (bookmarkBtn as TextView).text = if (saved) "★" else "☆"
        bookmarkBtn.background = roundedBtn(
            if (saved) blend(surfaceSoft(), primary(), 0.12f) else cardBg(),
            if (saved) primary() else lineColor(), 11, if (saved) 2 else 1
        )
        bookmarkBtn.contentDescription = if (saved) "Remove bookmark" else "Save bookmark"
    }
    bookmarkBtn = iconAction(
        if (bookmarks.contains(itemKey)) "★" else "☆", accent(), bookmarks.contains(itemKey),
        if (bookmarks.contains(itemKey)) "Remove bookmark" else "Save bookmark"
    ) {
        toggleBookmark(itemKey)
        paintBookmark()
    }
    top.addView(bookmarkBtn, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginStart = dp(6); marginEnd = dp(6) })
    val menuButton = iconAction("⋯", fg(), false, "More options") { }
    menuButton.setOnClickListener { showEntityMenu(menuButton, e) }
    top.addView(menuButton)
    top.addView(iconAction("×", fg(), false, "Close page") { closeEntities() })
    header.addView(top, LinearLayout.LayoutParams(-1, -2))
    // Problem 3: link buttons (breadcrumb trail, section navigation, related-tool chips) sit
    // BELOW the topic title, not above it. The header keeps only page chrome (back, compare,
    // bookmark, menu, close); the links are built into the scroll body under the title.
    surface.addView(header, LinearLayout.LayoutParams(-1, -2))
    surface.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)))

    val scroll = ScrollView(this).apply { clipToPadding = false; isFillViewport = false }
    entityScroll = scroll
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        // Tighter page padding (problem 3): with the card padding inside, the old 21dp sides
        // left detail text in an oversized inset container.
        setPadding(dp(16), dp(4), dp(16), dp(38))
    }
    body.addView(TextView(this).apply {
        text = e.name
        textSize = ts(TypeScale.SP_TITLE)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        letterSpacing = -0.02f
        setLineSpacing(0f, 1.08f)
        maxLines = Int.MAX_VALUE
    })
    val chips = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    // Badges wrap their content: badge() pins a fixed height, which clipped a long subtitle
    // onto a second line, so override it with wrap-content height and vertical padding.
    fun wrapBadge(text: String, mutedBadge: Boolean): View = badge(text, mutedBadge).apply {
        layoutParams = LinearLayout.LayoutParams(-2, -2)
        setPadding(dp(10), dp(5), dp(10), dp(5))
        (this as? TextView)?.maxLines = Int.MAX_VALUE
    }
    chips.addView(wrapBadge(typeLabel(e.type), false))
    if (e.subtitle.isNotBlank()) chips.addView(wrapBadge(e.subtitle, true))
    body.addView(chips, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    // Link buttons below the title (problem 3): breadcrumb trail first, then the section
    // navigation row (populated once the section anchors exist, further down), then the
    // related scores/calculators quick links (problem 2).
    val belowTitleLinks = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    if (navStack.size > 1) {
        val crumbs = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        for (i in 0 until navStack.size - 1) {
            val sid = navStack[i]
            val nm = data.crumbNames.getOrNull(i) ?: sid
            crumbs.addView(TextView(this).apply {
                text = if (nm.length > 22) nm.take(21) + "…" else nm
                textSize = ts(TypeScale.SP_LABEL)
                setTextColor(typeColor(sid.substringBefore(':')))
                minHeight = dp(34)
                maxLines = Int.MAX_VALUE
                gravity = Gravity.CENTER
                setPadding(dp(11), dp(6), dp(11), dp(6))
                background = roundedBtn(surfaceSoft(), blend(lineColor(), typeColor(sid.substringBefore(':')), 0.40f), 11)
                isClickable = true
                setOnClickListener {
                    while (navStack.size > i + 1) navStack.removeAt(navStack.size - 1)
                    renderEntity(false)
                }
            })
            crumbs.addView(TextView(this).apply {
                text = "›"
                textSize = ts(TypeScale.SP_BODY_MD)
                setTextColor(muted())
                setPadding(dp(4), 0, dp(4), 0)
            })
        }
        val crumbScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(crumbs)
        }
        crumbScroll.post { crumbScroll.fullScroll(View.FOCUS_RIGHT) }
        belowTitleLinks.addView(crumbScroll, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }
    // Section navigation chips are appended here once their anchors are known (below).
    val sectionNavHolder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    belowTitleLinks.addView(sectionNavHolder, LinearLayout.LayoutParams(-1, -2))
    addSpecialtyMembershipLinks(belowTitleLinks, data)
    addRelatedToolLinks(belowTitleLinks, e)

    if (e.summary.isNotBlank()) {
        body.addView(TextView(this).apply {
            text = cleanDisplayText(e.summary)
            textSize = ts(TypeScale.SP_BODY)
            setTextColor(muted())
            setLineSpacing(0f, 1.28f)
            maxLines = Int.MAX_VALUE
            setPadding(0, dp(4), 0, dp(6))
        })
    }
    // Title, badges and summary first; every link button follows below them (problem 3).
    body.addView(belowTitleLinks, LinearLayout.LayoutParams(-1, -2))

    // M8 task 11: drug page entry into the dosing calculator, pre-loaded with
    // this drug (mirrors the care-path Calculate button in PathScreen).
    if (e.type == "DRG") {
        body.addView(detailAction("Calculate dose") {
            closeEntities()
            openDosingFor(e.id)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }

    if (data.profile.isNotEmpty()) {
        body.addView(profileCard(data.profile), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10); bottomMargin = dp(0) })
    }

    // v32: the care path IS the condition page's content — and it now renders directly on the page
    // with no outer card container: a light section heading marks the block (the "Care path" chip in
    // the below-title navigation row jumps here), the shared dual-view content follows, and a thin divider
    // hands over to the prose sections below. The connections block stays last.
    var carePathAnchor: View? = null
    if (e.type == "CON") {
        val model = data.pathModel
        val pathBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "anchor:carepath"
        }
        carePathAnchor = pathBlock
        pathBlock.addView(sectionHeading("Care path"))
        if (model == null || (model.shipped.isEmpty() && model.local.isEmpty())) {
            pathBlock.addView(TextView(this).apply {
                text = "Sequence this condition into timed steps — recognise, confirm, treat, follow up. It starts as a draft built from the linked organisms and therapies; reorder, time, confirm and extend each step yourself."
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(muted())
                setLineSpacing(0f, 1.15f)
                setPadding(0, dp(4), 0, dp(8))
            })
            pathBlock.addView(textButton("Open the mind map in the Omni path tab") { openCarePath(e.id) })
        } else {
            // The shared dual-view content: Summary | Full toggle, draft banner, the view itself,
            // the editing foot actions and the fine print. A view switch or edit reruns
            // renderEntity(true), which rebuilds the page and preserves the scroll position.
            carePathContent(pathBlock, model) { renderEntity(true) }
            pathBlock.addView(textButton("Open the mind map in the Omni path tab") { openCarePath(e.id) })
        }
        body.addView(pathBlock)
        body.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(12); bottomMargin = dp(0) })
    }

    // M8 task 17: Investigations & differential, surfaced from data already loaded above.
    val investigationsAnchor = if (e.type == "CON") addInvestigationsDifferential(body, data) else null

    val persps = data.persps
    val chosen = data.chosen
    // Perspectives switch which prose sections are shown (adult vs paediatric, one view per
    // system …). Since v32 conditions carry their prose sections again, so the switch matters
    // for them too. The switcher stays for multi-perspective (multi-system) entities; for
    // single-perspective twins it is replaced by a counterpart link to the other twin
    // (SPEC §5.3), read from the bidirectional twin MENTIONS edges.
    if (persps.size > 1) {
        body.addView(segmented(persps.map { it.label }, persps.indexOfFirst { it.key == chosen }) { i ->
            perspChoice[id] = persps[i].key
            if (e.type == "CON") referenceDetailsOpen.add(id)
            renderEntity(true)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12); bottomMargin = dp(4) })
    } else if (e.type == "CON" && data.counterpart != null) {
        // DEMO DETAIL — copy unreviewed, do not present as approved wording: the proposed
        // labels "See paediatric version" / "See adult version" go to the demo first for
        // Ahmed; the link mechanism itself (counterpart MENTIONS edge) is the shipped part.
        val twin = data.counterpart
        val counterpartLabel =
            if (data.counterpartIsPaediatric) "See paediatric version" else "See adult version"
        body.addView(textButton(counterpartLabel) { openEntity(twin.id) },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12); bottomMargin = dp(4) })
    }
    body.addView(View(this), LinearLayout.LayoutParams(-1, dp(4)))
    // Diagnosis prose moved into the Investigations & differential block above (CON only);
    // every other section keeps its Reference details card exactly as before.
    val sourceSections = if (e.type == "CON" && investigationsAnchor != null)
        data.sections.filterNot { isDiagnosisHeading(it.heading) } else data.sections
    val shownHeading = displayHeadings(e.type, sourceSections.map { it.heading })
    // v32: conditions carry their prose sections again — the main text with the inline hot links
    // (all 17,671 of them live in these bodies) that v31 removed together with the preview card.
    // The unboxed care path above stays the leading content; organisms, drugs and classes keep
    // their sections exactly as before.
    val sectionCards = sourceSections
        .sortedWith(compareBy<KnowledgeDb.Section> { clinicalSectionRank(e.type, it.heading) }
            .thenBy { sourceSections.indexOf(it) })
        .map { section ->
            val key = "$id|${section.heading}"
            val card = detailCardContainer(
                shownHeading[section.heading] ?: section.heading,
                collapsible = true,
                collapsed = collapsedDetailSections.contains(key),
                onToggle = {
                    // State only — the body and chevron already toggled in place in
                    // detailCardContainer, so no reload and no page rebuild here.
                    if (collapsedDetailSections.contains(key)) collapsedDetailSections.remove(key)
                    else collapsedDetailSections.add(key)
                }
            )
            card.content.addView(linkedBody(section.body))
            // v61 Q6: stored dosing text carries its category label. Drug-page
            // dosing lines are section text, not dose_validation rows, so they
            // stay at the default UNVERIFIED until human review records a
            // verified structured dose — a source tag never promotes them.
            if (section.heading.startsWith("Dosing", ignoreCase = true)) {
                card.content.addView(TextView(this).apply {
                    text = DoseValidationCategory.UNVERIFIED.label
                    textSize = ts(TypeScale.SP_CAPTION_LG)
                    setTextColor(muted())
                    setPadding(0, dp(8), 0, 0)
                })
            }
            (card as View).tag = section.heading
            card
        }

    if (e.type == "DRG") {
        val safety = detailCardContainer("Prescribing safety")
        safety.content.addView(TextView(this).apply {
            text = "Confirm the indication, patient age and weight, route, interval, maximum dose, renal/hepatic function and local protocol. Reference dosing is not a patient-specific prescription. Check formulation and units before administration."
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.15f)
        })
        body.addView(safety)
    }
    if (e.type == "DRG" || e.type == "ORG") {
        val essentials = TextView(this).apply {
            text = when (e.type) {
                "DRG" -> "PRESCRIBING READING ORDER  ·  Indications → dosing → monitoring → safety"
                else -> "CLINICAL MICROBIOLOGY ORDER  ·  Clinical spectrum → diagnosis → treatment → prevention"
            }
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(8), 0, dp(8))
        }
        body.addView(essentials)
    }
    var referenceDetailsAnchor: View? = null
    if (e.type == "CON") {
        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "anchor:reference-details"
            visibility = if (referenceDetailsOpen.contains(id)) View.VISIBLE else View.GONE
        }
        referenceDetailsAnchor = details
        details.addView(TextView(this).apply {
            text = "CLINICAL READING ORDER  ·  Clinical features → diagnosis → treatment → aetiology → prognosis → pathogenesis → morphology"
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setPadding(0, dp(8), 0, dp(8))
        })
        details.addView(detailSectionControls(id, sectionCards), LinearLayout.LayoutParams(-1, -2))
        sectionCards.forEach { details.addView(it) }
        lateinit var toggle: View
        toggle = detailAction(if (details.visibility == View.VISIBLE) "Reference details ▾" else "Reference details ▸") {
            val open = details.visibility != View.VISIBLE
            details.visibility = if (open) View.VISIBLE else View.GONE
            if (open) referenceDetailsOpen.add(id) else referenceDetailsOpen.remove(id)
            (toggle as TextView).text = if (open) "Reference details ▾" else "Reference details ▸"
        }
        // Wrap-content height (problem 3): detailAction's minimum height keeps the touch
        // target, but a fixed 42dp height clipped the label at large font scales.
        (toggle as? TextView)?.maxLines = Int.MAX_VALUE
        body.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8); bottomMargin = dp(8) })
        body.addView(details)
    } else {
        body.addView(detailSectionControls(id, sectionCards), LinearLayout.LayoutParams(-1, -2))
        sectionCards.forEach { body.addView(it) }
    }
    addSiblingTopics(body, data)
    addSeeAlsoHub(body, e, data)
    addConnections(body, e, data)
    val referencesAnchor = addReferences(body, data)
    if (e.type == "DRG" || e.type == "CON" || e.type == "ORG") {
        body.addView(TextView(this).apply {
            text = "Offline reference database${if (data.built.isNotBlank()) " · built ${data.built}" else ""}${if (data.buildId.isNotBlank()) " · ${data.buildId.take(14)}" else ""}"
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(muted())
            setPadding(0, dp(10), 0, dp(2))
        })
    }
    if (e.type == "DRG" || e.type == "CON") {
        if (data.disclaimer.isNotBlank()) body.addView(TextView(this).apply {
            text = data.disclaimer
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            setLineSpacing(0f, 1.15f)
            setPadding(0, dp(6), 0, 0)
        })
    }

    scroll.addView(body, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    val sectionViews = sectionCards
    val navLabels = sectionViews.map { (it.tag as? String).orEmpty() }
    // Section navigation chips (v32; moved below the title for problem 3) — a leading
    // "Care path" chip jumps to the unboxed block, the rest mirror the prose sections
    // (pathogenesis, diagnosis, …) exactly like the section navigator on organism/drug pages.
    // They live in sectionNavHolder under the title, inside the scroll, not above the title.
    if (navLabels.any { it.isNotBlank() } || carePathAnchor != null || investigationsAnchor != null) {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = rounded(surfaceSoft(), Color.TRANSPARENT, 12)
        }
        carePathAnchor?.let { anchor ->
            nav.addView(categoryChip("Care path", false) {
                val y = anchor.top - dp(12)
                scroll.post { scroll.smoothScrollTo(0, y.coerceAtLeast(0)) }
            }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        }
        if (e.type == "CON") {
            investigationsAnchor?.let { anchor ->
                nav.addView(categoryChip("Investigations & differential", false) {
                    val y = anchor.top - dp(12)
                    scroll.post { scroll.smoothScrollTo(0, y.coerceAtLeast(0)) }
                }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
            }
            referenceDetailsAnchor?.let { anchor ->
                nav.addView(categoryChip("Reference details", false) {
                    referenceDetailsOpen.add(id)
                    renderEntity(true)
                    val y = anchor.top - dp(12)
                    scroll.post { scroll.smoothScrollTo(0, y.coerceAtLeast(0)) }
                }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
            }
            nav.addView(categoryChip("References", false) {
                val y = referencesAnchor.top - dp(12)
                scroll.post { scroll.smoothScrollTo(0, y.coerceAtLeast(0)) }
            }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        } else sectionViews.forEachIndexed { index, view ->
            val rawLabel = navLabels.getOrNull(index)?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
            val label = shownHeading[rawLabel]?.takeIf { it != rawLabel } ?: clinicalSectionLabel(e.type, rawLabel)
            nav.addView(categoryChip(label, false) {
                val y = view.top - dp(12)
                scroll.post { scroll.smoothScrollTo(0, y.coerceAtLeast(0)) }
            }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) })
        }
        sectionNavHolder.addView(
            horizontalScroll(nav),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10); bottomMargin = dp(4) }
        )
    }
    // v33: the fast-scroll rail on the right — tap anywhere on the track to glide there with
    // quick motion, drag to scrub; no end buttons; synced both ways with the scroll.
    // The row is pinned LTR so an RTL device locale cannot mirror the rail to the left;
    // the page itself keeps the locale direction so its content lays out as before.
    scroll.layoutDirection = View.LAYOUT_DIRECTION_LOCALE
    val pageColumn = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_LTR }
    pageColumn.addView(scroll, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
    pageColumn.addView(scrollRail(scroll), LinearLayout.LayoutParams(dp(32), ViewGroup.LayoutParams.MATCH_PARENT))
    surface.addView(pageColumn, LinearLayout.LayoutParams(-1, 0, 1f))
    entityOverlay = presentContentOverlay(surface, 760, 92) { closeEntities() }
    if (keepY > 0) scroll.post { scroll.scrollTo(0, keepY) }
}


// ── unified section names (display only; the stored headings are unchanged) ──

private val ORG_HEADING_ALIASES = mapOf(
    "diagnostic approach" to "Diagnosis",
    "laboratory diagnosis" to "Diagnosis",
    "treatment guidelines" to "Treatment",
    "management" to "Treatment",
    "antimicrobial resistance" to "Resistance",
    "antiviral resistance" to "Resistance",
    "antiparasitic resistance" to "Resistance",
    "antifungal resistance" to "Resistance",
    "pathogenesis clinical outcomes" to "Pathogenesis"
)

/**
 * Organism pages arrive with several names for the same section (Diagnostic Approach, Laboratory Diagnosis, Diagnosis).
 * They are shown under one name. If one page carries two headings that would collapse into the same name, both keep
 * their own, so no section is ever hidden or merged.
 */
internal fun displayHeadings(type: String, raw: List<String>): Map<String, String> {
    val shown = LinkedHashMap<String, String>()
    raw.forEach { shown[it] = it }
    if (type != "ORG") return shown
    val mapped = raw.associateWith { ORG_HEADING_ALIASES[it.trim().lowercase(Locale.US)] ?: it }
    val clashing = mapped.values.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    raw.forEach { h ->
        val name = mapped.getValue(h)
        shown[h] = if (name in clashing) h else name
    }
    return shown
}

// ── page menu: print and export for every entity page ──

internal fun MainActivity.showEntityMenu(anchor: View, e: KnowledgeDb.Entity) {
    val popup = PopupMenu(this, anchor)
    popup.menu.add(0, 1, 0, "Print / save as PDF")
    popup.menu.add(0, 2, 1, "Save as TXT")
    popup.menu.add(0, 3, 2, "Save as DOCX")
    popup.menu.add(0, 4, 3, "Share text")
    popup.setOnMenuItemClickListener { item ->
        exportEntity(e, item.itemId)
        true
    }
    popup.show()
}

internal fun MainActivity.entityPlainText(k: KnowledgeRepository, e: KnowledgeDb.Entity): String = buildString {
    append(e.name).append('\n')
    append(typeLabel(e.type))
    if (e.subtitle.isNotBlank()) append(" · ").append(e.subtitle)
    append("\n\n")
    if (e.summary.isNotBlank()) append(stripLinks(e.summary).trim()).append("\n\n")
    // Conditions lead with their care-path outline (titles, timing and each step's summary line —
    // the same per-step summaries the page's Summary view shows; the full tree stays in the app).
    if (e.type == "CON") {
        // Krabbe vaccine warning gate (HumanSignOffGate.kt): this outline
        // reads steps/attrs directly instead of via loadPathModel, so gate
        // titles and summary attrs here too — a step's summary is the lead
        // sentence of its detail and would otherwise re-show the unsigned
        // caution in export/share/print. Stored rows are untouched.
        val shipped = gateKrabbeShippedSteps(e.id, k.pathSteps(e.id))
        if (shipped.isNotEmpty()) {
            append("== CARE PATH ==\n\n")
            val byParent = shipped.filter { it.parentId != null }.groupBy { it.parentId!! }
            val attrs = gateKrabbeAttrs(e.id, k.pathAttrs(shipped.map { it.id }))
            fun summaryOf(s: PathStep): String =
                attrs[s.id]?.firstOrNull { it.key == "summary" }?.value ?: ""
            shipped.filter { it.parentId == null }
                .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
                .forEachIndexed { i, ph ->
                    append(i + 1).append(". ").append(ph.title)
                    if (ph.timingLabel.isNotBlank()) append(" [").append(ph.timingLabel).append(']')
                    append('\n')
                    val phSum = summaryOf(ph)
                    if (phSum.isNotBlank() && phSum != ph.title) append("   ").append(phSum.replace("\n", " ")).append('\n')
                    (byParent[ph.id] ?: emptyList())
                        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
                        .forEach { st ->
                            append("   • ").append(st.title)
                            if (st.timingLabel.isNotBlank()) append(" [").append(st.timingLabel).append(']')
                            append('\n')
                            val sum = summaryOf(st)
                            if (sum.isNotBlank() && sum != st.title) append("     ").append(sum.replace("\n", " ")).append('\n')
                        }
                }
            append("\n")
        }
    }
    val persps = k.perspectives(e.id)
    // Export inflates every perspective of THIS entity only (per twin after the split).
    // It never follows the counterpart MENTIONS link, so exporting one twin never
    // inflates the other twin's sections.
    val keys = if (persps.isEmpty()) listOf(KnowledgeDb.Perspective("main", "")) else persps
    keys.forEach { p ->
        if (persps.size > 1) append("== ").append(p.label.uppercase(Locale.US)).append(" ==\n\n")
        val sections = k.sections(e.id, p.key)
        val shown = displayHeadings(e.type, sections.map { it.heading })
        sections.sortedWith(compareBy<KnowledgeDb.Section> { clinicalSectionRank(e.type, it.heading) }).forEach { s ->
            append((shown[s.heading] ?: s.heading).uppercase(Locale.US)).append('\n')
            // v61 R-D6: export/share/print carries the category label with
            // stored dosing text, and never raw needs-review markers.
            append(doseDisplayText(stripLinks(
                suppressUnsignedKrabbeVaccineWarning(e.id, s.body))).trim()).append('\n')
            if (s.heading.startsWith("Dosing", ignoreCase = true)) {
                append(DoseValidationCategory.UNVERIFIED.label).append('\n')
            }
            append('\n')
        }
    }
    val note = k.meta("disclaimer")
    if (note.isNotBlank() && (e.type == "DRG" || e.type == "CON")) append(note.trim()).append("\n\n")
    append("Exported from Omni Path")
}

internal fun MainActivity.exportEntity(e: KnowledgeDb.Entity, action: Int) {
    val k = knowledge() ?: return
    // The export text inflates every section of every perspective; do that off the main thread.
    lifecycleScope.launch {
        val text = withContext(Dispatchers.IO) { entityPlainText(k, e) }
        val safe = e.name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "omni-path" }
        when (action) {
            1 -> printPdf(e.name, text)
            2 -> createFile("text/plain", "$safe.txt", text)
            3 -> createBinaryFile(DOCX_MIME, "$safe.docx", docxBytes(text))
            4 -> share("Omni Path — ${e.name}", text)
        }
    }
}
