package com.pathogenguide.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ReplacementSpan

/**
 * v38 Omni path mind tree — model layer. A care path (PathModel) is mapped to a vertical trunk of
 * stages (cause → presentation → diagnosis → treatment → complications → follow-up). Each stage has
 * left/right branches and each branch has sub-branches; every cell carries a short card.
 *
 * Text markup inside a card: "⟦TYPE:id|label⟧" is a link (see linked()), "{{...}}" is text that was
 * added to fill a database gap and is drawn with a dotted underline until a clinician reviews it.
 */
internal class MtBranch(
    val label: String,
    val body: String,
    val src: String,
    val subs: List<MtBranch> = emptyList(),
    val warn: Boolean = false
)

internal class MtStage(
    val kind: String,            // exp | pat | dx | tx | cmp  (colour role)
    val typeLabel: String,
    val title: String,
    val time: String,
    val left: List<MtBranch>,
    val right: List<MtBranch>
)

/** Strips the {{added}} markers for the plain-text views (Summary, Full tree, exports). */
internal fun String.noAdded(): String = replace("{{", "").replace("}}", "")

/** v38 bookkeeping attributes that drive the tree but are not shown as step details. */
internal val MT_HIDDEN_ATTRS = setOf("added", "timing_src", "role", "group", "switch")

// ───────────── theme accessors (Theme Studio: "Omni path tree") ─────────────

internal val MT_KINDS = listOf("exp" to "Cause", "pat" to "Presentation", "dx" to "Diagnosis", "tx" to "Treatment", "cmp" to "Complication")

private fun mtDefault(kind: String, dark: Boolean): Int = when (kind) {
    "exp" -> if (dark) Color.rgb(62, 201, 182) else Color.rgb(11, 133, 119)
    "pat" -> if (dark) Color.rgb(187, 155, 242) else Color.rgb(109, 67, 184)
    "dx" -> if (dark) Color.rgb(130, 178, 255) else Color.rgb(39, 99, 198)
    "tx" -> if (dark) Color.rgb(95, 213, 152) else Color.rgb(23, 122, 75)
    else -> if (dark) Color.rgb(255, 135, 168) else Color.rgb(176, 30, 70)
}

/** Colour of a stage: the per-step colour, or one unified colour when the tree colour mode is "Unified". */
internal fun MainActivity.treeColor(kind: String): Int {
    val mode = if (dark) "dark." else "light."
    if (treeColorMode == 1) return colorOverrides[mode + "t_uni"] ?: cp.primary
    return colorOverrides[mode + "t_" + kind] ?: mtDefault(kind, dark)
}

/** Colour of the connecting lines: follows the stage colour, or one custom line colour. */
internal fun MainActivity.treeLineColor(kind: String): Int {
    if (treeLineMode == 1) return colorOverrides[(if (dark) "dark." else "light.") + "t_line"] ?: muted()
    return treeColor(kind)
}

internal fun MainActivity.treeRoleDefault(role: String): Int = when (role) {
    "t_uni" -> cp.primary
    "t_line" -> muted()
    else -> mtDefault(role.removePrefix("t_"), dark)
}

// ───────────── dotted "added text" span ─────────────

/** Draws one word (plus its trailing space) with a dotted underline: text added to fill a database gap. */
internal class DottedWordSpan(private val lineColor: Int, private val px: Float) : ReplacementSpan() {
    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int =
        Math.ceil(paint.measureText(text, start, end).toDouble()).toInt()

    override fun draw(canvas: Canvas, text: CharSequence, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
        canvas.drawText(text, start, end, x, y.toFloat(), paint)
        val w = paint.measureText(text, start, end)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = lineColor
        p.style = Paint.Style.STROKE
        p.strokeWidth = px
        p.strokeCap = Paint.Cap.ROUND
        p.pathEffect = DashPathEffect(floatArrayOf(px, px * 2.2f), 0f)
        val yy = y + paint.fontMetrics.descent * 0.55f + px
        canvas.drawLine(x, yy, x + w, yy, p)
    }
}

private val LINK_MARK = Regex("\u27e6[^|\u27e7]*\\|([^\u27e7]*)\u27e7")

/** Card text: links stay tappable, "{{added}}" segments (or the whole [raw] when [wholeAdded]) get dotted underlines. */
internal fun MainActivity.mtText(raw: String, wholeAdded: Boolean): CharSequence {
    val plainRaw = raw.replace("<b>", "").replace("</b>", "")
    val src = if (wholeAdded && !plainRaw.contains("{{")) "{{$plainRaw}}" else plainRaw
    val sb = SpannableStringBuilder()
    val dotColor = if (dark) Color.rgb(240, 192, 96) else Color.rgb(150, 96, 10)
    var i = 0
    while (i < src.length) {
        val o = src.indexOf("{{", i)
        if (o < 0) { sb.append(linked(src.substring(i))); break }
        sb.append(linked(src.substring(i, o)))
        val c = src.indexOf("}}", o + 2)
        val end = if (c < 0) src.length else c
        val seg = LINK_MARK.replace(src.substring(o + 2, end), "$1")
        val start = sb.length
        sb.append(seg)
        Regex("\\S+\\s*").findAll(seg).forEach { m ->
            sb.setSpan(DottedWordSpan(dotColor, dp(1).toFloat().coerceAtLeast(1.5f)), start + m.range.first, start + m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        i = if (c < 0) src.length else c + 2
    }
    return sb
}

// ───────────── mapping a care path to stages ─────────────

private val PAED = Regex("\\s*(\u00b7|\\()\\s*paediatric\\)?\\s*$", RegexOption.IGNORE_CASE)

internal fun mtClean(t: String): String {
    var s = PAED.replace(t.trim(), "")
    val open = s.count { it == '(' }
    val close = s.count { it == ')' }
    if (open > close) s += ")"
    return s.trim().removeSuffix("\u2026").trim()
}

private fun mtShort(s: String, n: Int): String {
    val t = s.trim().replace(Regex("\\s+"), " ")
    if (t.length <= n) return t
    val cut = t.take(n).substringBeforeLast(' ', t.take(n))
    return cut.trimEnd(',', ';', ':', '.', ' ') + "\u2026"
}

private fun popLabel(p: String): String = when (p) {
    "adult" -> "Adult"
    "child" -> "Child"
    "neonate" -> "Neonate"
    "pregnancy" -> "Pregnancy"
    else -> "Dose"
}

internal fun buildMindStages(model: PathModel): List<MtStage> {
    val all = model.shipped.filter { !it.isHidden }
    val byId = all.associateBy { it.id }
    val kids = all.filter { it.parentId != null }.groupBy { it.parentId!! }.mapValues { (_, v) -> v.sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
    val roots = all.filter { it.parentId == null }.sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
    fun attr(s: PathStep, k: String): String = model.attrs[s.id]?.firstOrNull { it.key == k }?.value ?: ""
    fun timeOf(s: PathStep): String = effectiveTiming(s, byId)
    fun phase(prefix: String): PathStep? = roots.firstOrNull { it.title.lowercase().startsWith(prefix) }
    fun descendants(p: PathStep): List<PathStep> = (kids[p.id] ?: emptyList()).flatMap { listOf(it) + descendants(it) }

    fun srcOf(s: PathStep, body: String): String = when {
        body.contains("{{") -> "Database + added"
        attr(s, "added") == "1" -> "Added \u00b7 needs review"
        else -> "Database"
    }

    /** The card text of a step: its detail, then role/switch, then dated timing and expected findings. */
    fun bodyOf(s: PathStep, withTiming: Boolean): String {
        val sb = StringBuilder()
        var d = s.detail.trim()
        d = d.replace("structured dosing rows are not available in the bundled drug data (gap).", "no dose rows are in the bundled data for this entry.")
        if (d.length > 520) d = d.take(519).trimEnd() + "\u2026"
        if (d.isNotBlank()) sb.append(d)
        when (attr(s, "role")) {
            "first-line" -> sb.append("\n<b>First line.</b>")
            else -> attr(s, "switch").takeIf { it.isNotBlank() }?.let { sb.append("\n<b>Switch:</b> ").append(it) }
        }
        if (withTiming) {
            val t = timeOf(s)
            if (t.isNotBlank()) {
                val derived = attr(s, "timing_src") == "derived"
                sb.append("\n<b>When:</b> ").append(if (derived) "{{$t}}" else t)
            }
        }
        model.findings[s.id]?.takeIf { it.isNotEmpty() }?.forEach { sb.append("\n\u2022 ").append(it.text) }
        s.refEntityId?.let { r -> model.names[r]?.let { n -> if (!d.contains(n)) sb.append("\n\u27e6").append(r).append('|').append(n).append(" \u203a\u27e7") } }
        return sb.toString().trim()
    }

    fun doseSubs(s: PathStep): List<MtBranch> = (model.doses[s.id] ?: emptyList()).take(6).map { d ->
        val txt = buildString {
            if (!d.route.isNullOrBlank()) append(d.route).append(' ')
            append(d.doseText)
            d.frequencyText?.takeIf { it.isNotBlank() }?.let { append(", ").append(it) }
            d.durationText?.takeIf { it.isNotBlank() }?.let { append(" \u2014 ").append(it) }
        }
        MtBranch(popLabel(d.population), txt, if (txt.contains("{{")) "Database + added" else (d.sourceTag?.takeIf { t -> t.isNotBlank() } ?: "Database"))
    }

    fun branchOf(s: PathStep, label: String = mtClean(s.title), subs: List<MtBranch> = emptyList(), withTiming: Boolean = false): MtBranch {
        val b = bodyOf(s, withTiming)
        return MtBranch(label, b.ifBlank { "Recorded for this condition." }, srcOf(s, b), subs)
    }

    fun leafDesc(s: PathStep): String = mtShort(s.detail.ifBlank { mtClean(s.title) }, 30)

    val out = ArrayList<MtStage>()

    // 1 · Cause and mechanism (aetiology left, pathogenesis right)
    phase("recognise")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        fun side(domain: String, name: String): List<MtBranch> {
            val xs = steps.filter { it.domain == domain }
            if (xs.isEmpty()) return emptyList()
            val head = xs.first()
            val rest = xs.drop(1).map { s -> branchOf(s, label = if (s.refEntityId != null) (model.names[s.refEntityId] ?: mtClean(s.title)) else leafDesc(s)) }
            return listOf(MtBranch(name, bodyOf(head, false).ifBlank { "Recorded for this condition." }, srcOf(head, head.detail), rest))
        }
        val l = side("etiology", "Aetiology")
        val r = side("pathogenesis", "Pathogenesis")
        if (l.isNotEmpty() || r.isNotEmpty())
            out.add(MtStage("exp", "Cause", "Cause and mechanism", ph.timingLabel.ifBlank { "Day 0" }, l, r))
    }

    // 2 · Presentation (grouped features, each timed)
    phase("presentation")?.let { ph ->
        val steps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val groups = LinkedHashMap<String, MutableList<PathStep>>()
            steps.forEach { groups.getOrPut(attr(it, "group").ifBlank { "Clinical features" }) { ArrayList() }.add(it) }
            val branches = ArrayList<MtBranch>()
            groups.forEach { (g, xs) ->
                val subs = xs.map { s -> branchOf(s, withTiming = true) }
                branches.add(MtBranch(g, "${xs.size} feature${if (xs.size == 1) "" else "s"}. Open the sub-branches for each, with timing.", "Database + added", subs))
            }
            if (groups.size == 1) branches.add(MtBranch("Onset", "{{${ph.timingLabel.ifBlank { "Onset varies" }}}}", "Database + added"))
            val l = branches.filterIndexed { i, _ -> i % 2 == 0 }
            val r = branches.filterIndexed { i, _ -> i % 2 == 1 }
            out.add(MtStage("pat", "Presentation", "Clinical presentation", ph.timingLabel, l, r))
        }
    }

    // 3 · Diagnosis (investigations left, criteria and differential right)
    phase("diagnose")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val crit = Regex("criteria|differential|clinical diagnosis|score", RegexOption.IGNORE_CASE)
            val rs = steps.filter { crit.containsMatchIn(it.title) || crit.containsMatchIn(it.detail.take(60)) }
            val ls = steps.filter { it !in rs }.sortedBy { if (it.category == "gold_standard") 0 else 1 }
            val l = if (ls.isEmpty()) emptyList() else listOf(MtBranch("Investigations",
                (if (ls.first().category == "gold_standard") "<b>Gold standard:</b> " else "") + mtShort(ls.first().detail.ifBlank { mtClean(ls.first().title) }, 160),
                "Database", ls.map { s -> branchOf(s, label = leafDesc(s)) }))
            val r = if (rs.isEmpty()) emptyList() else listOf(MtBranch("Criteria",
                mtShort(rs.first().detail.ifBlank { mtClean(rs.first().title) }, 220), "Database", rs.map { s -> branchOf(s, label = leafDesc(s)) }))
            if (l.isNotEmpty() || r.isNotEmpty()) out.add(MtStage("dx", "Diagnosis", "Diagnose", ph.timingLabel, l, r))
        }
    }

    // 4 · Treatment: one stage per category (first-line category first, prophylaxis and supportive last)
    phase("treat")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" && (kids[it.id]?.none { c -> c.kind == "step" } != false) }
        val buckets = LinkedHashMap<String, MutableList<PathStep>>()
        steps.forEach { buckets.getOrPut(it.category.ifBlank { "general" }) { ArrayList() }.add(it) }
        val gap = { s: PathStep -> s.detail.contains("(gap)") && s.refEntityId?.startsWith("CLS:") == true }
        val ordered = buckets.entries.sortedBy { (cat, xs) ->
            if (xs.any { attr(it, "role") == "first-line" } && cat != "prophylaxis") 0 else if (cat == "prophylaxis") 8 else if (cat == "supportive" || cat == "general") 9 else 5
        }
        var firstDone = false
        ordered.forEach { (cat, raw) ->
            val xs = raw.filter { !(gap(it) && raw.size > 1) }.ifEmpty { raw }
            val parentTitle = xs.firstOrNull()?.parentId?.let { byId[it] }?.takeIf { it.parentId != null }?.title
            val name = when (cat) {
                "prophylaxis" -> "Secondary prophylaxis"
                "supportive" -> "Supportive care"
                "general" -> "General measures"
                else -> mtClean(parentTitle ?: cat.replaceFirstChar { it.uppercase() })
            }
            val first = xs.filter { attr(it, "role") == "first-line" }
            val left = (if (first.isNotEmpty()) first else xs.take((xs.size + 1) / 2))
            val right = xs.filter { it !in left }
            fun br(s: PathStep) = branchOf(s, label = mtClean(s.title), subs = doseSubs(s), withTiming = true)
            val time = (left.firstOrNull() ?: xs.first()).let { timeOf(it) }.ifBlank { ph.timingLabel }
            val title = if (!firstDone && first.isNotEmpty() && cat != "prophylaxis") "First line \u00b7 $name" else name
            if (first.isNotEmpty() && cat != "prophylaxis") firstDone = true
            out.add(MtStage("tx", "Treatment", title, time, left.map(::br), right.map(::br)))
        }
    }

    // 5 · Complications: one stage each (time, cause, best treatment), the rest grouped
    phase("complication")?.let { ph ->
        val comps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
            .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
        fun stage(c: PathStep): MtStage {
            val ch = kids[c.id] ?: emptyList()
            val cause = ch.firstOrNull { it.title == "Caused by" }
            val treat = ch.filter { it.title != "Caused by" }
            val mech = if (cause != null && c.detail.isNotBlank()) listOf(MtBranch("Mechanism", mtShort(c.detail, 300), srcOf(c, c.detail))) else emptyList()
            val l = listOf(MtBranch(if (cause != null) "Caused by" else "What happens", (cause?.detail ?: c.detail).ifBlank { "See the cause and mechanism stage." },
                if (cause != null) srcOf(cause, cause.detail) else srcOf(c, c.detail), mech))
            val tSub = treat.drop(1).map { s -> branchOf(s, label = leafDesc(s), subs = doseSubs(s)) }
            val r = if (treat.isEmpty()) emptyList() else listOf(MtBranch("Best treated by",
                bodyOf(treat.first(), false).ifBlank { "Treat the underlying condition and manage the complication." }, srcOf(treat.first(), treat.first().detail), tSub + doseSubs(treat.first())))
            return MtStage("cmp", "Complication", mtClean(c.title), timeOf(c), l, r)
        }
        comps.take(6).forEach { out.add(stage(it)) }
        val more = comps.drop(6)
        if (more.isNotEmpty()) {
            val br = more.map { c -> branchOf(c, label = mtShort(mtClean(c.title), 26), subs = (kids[c.id] ?: emptyList()).map { s -> branchOf(s, label = leafDesc(s)) }, withTiming = true) }
            out.add(MtStage("cmp", "Complication", "More complications", ph.timingLabel, br.filterIndexed { i, _ -> i % 2 == 0 }, br.filterIndexed { i, _ -> i % 2 == 1 }))
        }
    }

    // 6 · Follow-up and prognosis
    phase("follow")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val prog = steps.filter { it.title.startsWith("Prognosis", true) }
            val fol = steps.filter { it !in prog }
            fun side(name: String, xs: List<PathStep>): List<MtBranch> =
                if (xs.isEmpty()) emptyList() else listOf(MtBranch(name, bodyOf(xs.first(), false).ifBlank { "Recorded for this condition." }, srcOf(xs.first(), xs.first().detail),
                    xs.drop(1).map { s -> branchOf(s, label = leafDesc(s)) }))
            out.add(MtStage("exp", "Follow-up", "Follow-up and prognosis", ph.timingLabel, side("Prognosis", prog), side("Follow-up", fol)))
        }
    }
    return out
}
