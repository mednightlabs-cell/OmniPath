package com.pathogenguide.app

/**
 * v40 (item 9): buildMindStages() was one long function closing over a dozen locals, which made the
 * six phase mappings impossible to test in isolation. The shared derivation state is now [MtBuildCtx]
 * and each phase is a top-level internal function taking the context — pure, JVM-testable, no Android.
 * The mapping logic inside each function is moved VERBATIM from the old buildMindStages(); only the
 * closure captures become ctx.* references. The mind-tree output is byte-for-byte identical.
 * Corrections from the Part 2 addendum: the presentation phase keys on phase("presentation") and
 * reads direct children kids[ph.id] (not descendants), and descendants() stays the original
 * depth-first flatMap (not a stack rewrite).
 */
internal class MtBuildCtx(val model: PathModel) {
    val all: List<PathStep> = model.shipped.filter { !it.isHidden }
    val byId: Map<Long, PathStep> = all.associateBy { it.id }
    val kids: Map<Long, List<PathStep>> = all.filter { it.parentId != null }
        .groupBy { it.parentId!! }
        .mapValues { (_, v) -> v.sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
    val roots: List<PathStep> = all.filter { it.parentId == null }
        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })

    fun attr(s: PathStep, k: String): String =
        model.attrs[s.id]?.firstOrNull { it.key == k }?.value ?: ""
    fun timeOf(s: PathStep): String = effectiveTiming(s, byId)
    fun phase(prefix: String): PathStep? =
        roots.firstOrNull { it.title.lowercase().startsWith(prefix) }
    fun descendants(p: PathStep): List<PathStep> =
        (kids[p.id] ?: emptyList()).flatMap { listOf(it) + descendants(it) }
}

internal fun buildMindStages(model: PathModel): List<MtStage> {
    val ctx = MtBuildCtx(model)
    val out = mutableListOf<MtStage>()
    ctx.stageCause(out)
    ctx.stagePresentation(out)
    ctx.stageDiagnosis(out)
    ctx.stageTreatment(out)
    ctx.stageComplications(out)
    ctx.stageFollowup(out)
    ctx.stageLocal(out)
    return out
}

// v40 (item 12): keep the last 3 conditions' derived stage lists, keyed by condition id, so
// re-opening a recently viewed care path skips re-deriving buildMindStages(). The output is a pure
// function of the shipped model, so the key is the condition id; invalidate on any overlay write.
private val mtStageCache = android.util.LruCache<String, List<MtStage>>(3)

internal fun buildMindStagesCached(model: PathModel): List<MtStage> =
    mtStageCache.get(model.e.id) ?: buildMindStages(model).also { mtStageCache.put(model.e.id, it) }

internal fun invalidateMindStages(conditionId: String) { mtStageCache.remove(conditionId) }

internal fun MtBuildCtx.srcOf(s: PathStep, body: String): String = when {
    body.isNotBlank() && attr(s, "added") == "1" -> "Needs review"
    attr(s, "added") == "1" -> "Needs review"
    else -> ""
}

/** The card text of a step: its detail, then role/switch, then dated timing and expected findings. */

internal fun MtBuildCtx.bodyOf(s: PathStep, withTiming: Boolean): String {
    val sb = StringBuilder()
    var d = cleanDisplayText(s.detail)
    if (d.length > MT_CARD_BODY_MAX_CHARS) d = d.take(MT_CARD_BODY_MAX_CHARS - 1).trimEnd() + "\u2026"
    if (d.isNotBlank()) sb.append(d)
    when (attr(s, "role")) {
        "first-line" -> sb.append("\n<b>First line.</b>")
        else -> attr(s, "switch").takeIf { it.isNotBlank() }?.let { sb.append("\n<b>Switch:</b> ").append(it) }
    }
    if (withTiming) {
        val t = timeOf(s)
        if (t.isNotBlank()) {
            sb.append("\n<b>When:</b> ").append(cleanDisplayText(t))
        }
    }
    s.refEntityId?.let { r -> model.names[r]?.let { n -> if (!d.contains(n)) sb.append("\n\u27e6").append(r).append('|').append(n).append(" \u203a\u27e7") } }
    return sb.toString().trim()
}

private fun doseNumber(v: Double?): String = v?.let {
    if (it % 1.0 == 0.0) it.toLong().toString() else it.toString().trimEnd('0').trimEnd('.')
} ?: ""

internal fun MtBuildCtx.doseSubs(s: PathStep): List<MtBranch> = (model.doses[s.id] ?: emptyList()).take(6).map { d ->
    val txt = buildString {
        if (!d.route.isNullOrBlank()) append(d.route).append(' ')
        append(cleanDisplayText(d.doseText))
        d.frequencyText?.takeIf { it.isNotBlank() }?.let { append(", ").append(it) }
        d.durationText?.takeIf { it.isNotBlank() }?.let { append(" \u2014 ").append(it) }
    }
    fun field(name: String, value: String?): MtBranch? =
        value?.trim()?.takeIf { it.isNotBlank() }?.let { MtBranch(name, cleanDisplayText(it), "") }
    val maximum = listOf(doseNumber(d.maxDaily), d.maxUnit.orEmpty()).filter { it.isNotBlank() }.joinToString(" ")
    val fields = listOfNotNull(
        field("Population", popLabel(d.population)),
        field("Route", d.route),
        field("Dose", d.doseText),
        field("Frequency", d.frequencyText),
        field("Duration", d.durationText),
        field("Maximum", maximum)
    )
    MtBranch(popLabel(d.population), cleanDisplayText(txt), d.sourceTag?.takeIf { t -> t.isNotBlank() } ?: "", fields)
}

/**
 * Deeper layers for a step, created only from content that actually exists: direct child steps
 * (recursively), expected findings, structured dose rows, timing/severity/population and
 * non-hidden attributes. Depth and breadth are capped so a dense path remains readable.
 */
internal fun MtBuildCtx.detailLayers(
    s: PathStep,
    depth: Int = 0,
    seen: Set<Long> = setOf(s.id),
    includeTiming: Boolean = true
): List<MtBranch> {
    if (depth >= 3) return emptyList()
    val out = mutableListOf<MtBranch>()
    (kids[s.id] ?: emptyList()).filter { it.kind == "step" && it.id !in seen }.take(8).forEach { child ->
        out += branchOf(child, label = mtClean(child.title), withTiming = true, depth = depth + 1, seen = seen + child.id)
    }
    model.findings[s.id]?.take(6)?.forEach { f ->
        val ref = f.refEntityId?.let { r -> model.names[r]?.let { n -> "\n\u27e6$r|$n \u203a\u27e7" } } ?: ""
        out += MtBranch("Expected finding", cleanDisplayText(f.text) + ref, "")
    }
    out += doseSubs(s)
    if (includeTiming && s.timingLabel.isNotBlank()) out += MtBranch("When", cleanDisplayText(s.timingLabel), "")
    if (s.severity.isNotBlank()) out += MtBranch("Severity", cleanDisplayText(s.severity), "")
    if (s.population.isNotBlank() && s.population != "any") out += MtBranch("Population", popLabel(s.population), "")
    model.attrs[s.id]?.filter { it.key != "summary" && it.key !in MT_HIDDEN_ATTRS && it.value.isNotBlank() }
        ?.take(4)?.forEach { a ->
            out += MtBranch(a.key.replace('_', ' ').replaceFirstChar { it.uppercase() }, cleanDisplayText(a.value), "")
        }
    return out.distinctBy { it.label.lowercase() + "|" + it.body.lowercase() }.take(12)
}

internal fun MtBuildCtx.branchOf(
    s: PathStep,
    label: String = mtClean(s.title),
    subs: List<MtBranch> = emptyList(),
    withTiming: Boolean = false,
    depth: Int = 0,
    seen: Set<Long> = setOf(s.id)
): MtBranch {
    val b = bodyOf(s, withTiming)
    val merged = (subs + detailLayers(s, depth, seen, includeTiming = !withTiming))
        .distinctBy { it.label.lowercase() + "|" + it.body.lowercase() }
        .take(12)
    return MtBranch(label, b, srcOf(s, b), merged)
}

internal fun MtBuildCtx.leafDesc(s: PathStep): String = mtShort(s.detail.ifBlank { mtClean(s.title) }, 30)

internal fun MtBuildCtx.stageCause(out: MutableList<MtStage>) {
    // 1 · Cause and mechanism (aetiology left, pathogenesis right)
    phase("recognise")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        fun side(domain: String, name: String): List<MtBranch> {
            val xs = steps.filter { it.domain == domain }
            if (xs.isEmpty()) return emptyList()
            val head = xs.first()
            val rest = xs.drop(1).map { s -> branchOf(s, label = if (s.refEntityId != null) (model.names[s.refEntityId] ?: mtClean(s.title)) else leafDesc(s)) }
            val nested = (rest + detailLayers(head)).distinctBy { it.label.lowercase() + "|" + it.body.lowercase() }.take(12)
            return listOf(MtBranch(name, bodyOf(head, false), srcOf(head, head.detail), nested))
        }
        val l = side("etiology", "Aetiology")
        val r = side("pathogenesis", "Pathogenesis")
        if (l.isNotEmpty() || r.isNotEmpty())
            out.add(MtStage("exp", "Cause", "Cause and mechanism", ph.timingLabel.ifBlank { "Day 0" }, l, r))
    }
}

internal fun MtBuildCtx.stagePresentation(out: MutableList<MtStage>) {
    // 2 · Presentation (grouped features, each timed)
    phase("presentation")?.let { ph ->
        val steps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val groups = linkedMapOf<String, MutableList<PathStep>>()
            steps.forEach { groups.getOrPut(attr(it, "group").ifBlank { "Clinical features" }) { mutableListOf() }.add(it) }
            val branches = mutableListOf<MtBranch>()
            groups.forEach { (g, xs) ->
                val subs = xs.map { s -> branchOf(s, withTiming = true) }
                branches.add(MtBranch(g, "", "", subs))
            }
            if (groups.size == 1) branches.add(MtBranch("Onset", cleanDisplayText(ph.timingLabel.ifBlank { "Onset varies" }), ""))
            val l = branches.filterIndexed { i, _ -> i % 2 == 0 }
            val r = branches.filterIndexed { i, _ -> i % 2 == 1 }
            out.add(MtStage("pat", "Presentation", "Clinical presentation", ph.timingLabel, l, r))
        }
    }
}

internal fun MtBuildCtx.stageDiagnosis(out: MutableList<MtStage>) {
    // 3 · Diagnosis (investigations left, criteria and differential right)
    phase("diagnose")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val crit = Regex("criteria|differential|clinical diagnosis|score", RegexOption.IGNORE_CASE)
            val rs = steps.filter { crit.containsMatchIn(it.title) || crit.containsMatchIn(it.detail.take(60)) }
            val ls = steps.filter { it !in rs }.sortedBy { if (it.category == "gold_standard") 0 else 1 }
            val l = if (ls.isEmpty()) emptyList() else listOf(MtBranch("Investigations",
                if (ls.first().category == "gold_standard") "<b>Gold standard:</b> " + mtClean(ls.first().title) else "",
                "", ls.map { s -> branchOf(s, label = leafDesc(s)) }))
            val r = if (rs.isEmpty()) emptyList() else listOf(MtBranch("Criteria",
                "", "", rs.map { s -> branchOf(s, label = leafDesc(s)) }))
            if (l.isNotEmpty() || r.isNotEmpty()) out.add(MtStage("dx", "Diagnosis", "Diagnose", ph.timingLabel, l, r))
        }
    }
}

internal fun MtBuildCtx.stageTreatment(out: MutableList<MtStage>) {
    // 4 · Treatment: one stage per category (first-line category first, prophylaxis and supportive last)
    phase("treat")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" && (kids[it.id]?.none { c -> c.kind == "step" } != false) }
        val buckets = linkedMapOf<String, MutableList<PathStep>>()
        steps.forEach { buckets.getOrPut(it.category.ifBlank { "general" }) { mutableListOf() }.add(it) }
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
}

internal fun MtBuildCtx.stageComplications(out: MutableList<MtStage>) {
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
}

internal fun MtBuildCtx.stageFollowup(out: MutableList<MtStage>) {
    // 6 · Follow-up and prognosis
    phase("follow")?.let { ph ->
        val steps = descendants(ph).filter { it.kind == "step" }
        if (steps.isNotEmpty()) {
            val prog = steps.filter { it.title.startsWith("Prognosis", true) }
            val fol = steps.filter { it !in prog }
            fun side(name: String, xs: List<PathStep>): List<MtBranch> =
                if (xs.isEmpty()) emptyList() else listOf(MtBranch(name, bodyOf(xs.first(), false), srcOf(xs.first(), xs.first().detail),
                    (xs.drop(1).map { s -> branchOf(s, label = leafDesc(s)) } + detailLayers(xs.first()))
                        .distinctBy { it.label.lowercase() + "|" + it.body.lowercase() }.take(12)))
            out.add(MtStage("exp", "Follow-up", "Follow-up and prognosis", ph.timingLabel, side("Prognosis", prog), side("Follow-up", fol)))
        }
    }
}

// v41: the user's own steps live in paths.db (model.local) and were never drawn —
// buildMindStages() only ever read model.shipped, so a locally added step showed in
// Full tree but never in the mind map. Local rows share the shipped id space
// (shipped path_step ids run 1..18115, local ids start at 1), so local steps must
// NOT be merged into the shipped tree: their ids would collide with shipped ids
// and inherit the wrong findings, doses and attributes through the id-keyed maps.
// Instead they get their own stage, built only from each step's own fields, and
// the v40 stages cache is invalidated on every PathStore write (see PathStore).
internal fun MtBuildCtx.stageLocal(out: MutableList<MtStage>) {
    val local = model.local.filter { !it.isHidden }
    if (local.isEmpty()) return
    val kidsByParent = local.filter { it.parentId != null }
        .groupBy { it.parentId!! }
        .mapValues { (_, v) -> v.sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id }) }
    val roots = local.filter { it.parentId == null }
        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
    val branches = roots.map { r -> localBranch(r, kidsByParent) }
    val time = roots.firstOrNull()?.timingLabel.orEmpty()
    out.add(
        MtStage(
            "exp", "Your path", "Your path", time,
            branches.filterIndexed { i, _ -> i % 2 == 0 },
            branches.filterIndexed { i, _ -> i % 2 == 1 }
        )
    )
}

/** A mind-tree branch for a local step, built only from the step's own fields. */
private fun localBranch(
    s: PathStep,
    kidsByParent: Map<Long, List<PathStep>>,
    depth: Int = 0,
    seen: Set<Long> = setOf(s.id)
): MtBranch {
    val subs = if (depth >= 6) emptyList() else (kidsByParent[s.id] ?: emptyList())
        .filter { it.id !in seen }.take(12)
        .map { c -> localBranch(c, kidsByParent, depth + 1, seen + c.id) }
    return MtBranch(mtClean(s.title), localBody(s), "Your path", subs)
}

/** Card text for a local step: its own detail and timing only — never the id-keyed
 * shipped maps (findings, doses, attributes), whose ids collide with local ids. */
private fun localBody(s: PathStep): String {
    val sb = StringBuilder()
    val d = cleanDisplayText(s.detail)
    if (d.length > MT_CARD_BODY_MAX_CHARS) sb.append(d.take(MT_CARD_BODY_MAX_CHARS - 1).trimEnd()).append("…")
    else if (d.isNotBlank()) sb.append(d)
    val t = s.timingLabel.trim()
    if (t.isNotBlank()) sb.append("\n<b>When:</b> ").append(t)
    return cleanDisplayText(sb.toString())
}

