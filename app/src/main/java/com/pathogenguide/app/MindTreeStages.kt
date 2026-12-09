package com.pathogenguide.app

/**
 * Guideline-based mind-tree derivation (v50).
 *
 * Canonical decision-ordered blocks: Cause, Presentation, Diagnosis, Treatment,
 * Complications, Follow-up, Your path. Empty blocks are omitted. Treatment is
 * ordered Immediate, First-line, Alternatives, Options, Supportive, Prophylaxis,
 * Cautions where the stored path supports that distinction.
 *
 * A drug branch carries its regimen in one concise line (population, route, dose,
 * frequency, duration, maximum). There is deliberately no second layer splitting
 * those fields into Population/Route/Dose/Frequency/Duration/Maximum branches:
 * the parent drug branch already explains them. Sub-branches are added only for a
 * distinct stored fact: child steps, expected findings, bullet items already in
 * the detail, explicit switch/monitor sentences, or meaningful grouping.
 *
 * Wrong-context safeguard: a drug/class mentioned in a stop, avoid, withhold,
 * contraindicated, not-recommended or precipitant context is never rendered as a
 * ranked treatment option and never gets a dose line. It is routed, unranked, to
 * Cause precipitants when the evidence is precipitant/causal, otherwise to
 * Treatment cautions. The evidence sentence is kept so no clinical information is
 * silently deleted.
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
    fun ancestors(s: PathStep): List<PathStep> {
        val out = mutableListOf<PathStep>()
        var cur = s.parentId?.let { byId[it] }
        while (cur != null && cur.parentId != null) {
            out += cur
            cur = cur.parentId?.let { byId[it] }
        }
        return out
    }

    /** step id -> wrong-context evidence, computed once per condition. */
    val negEvidence: Map<Long, NegEvidence> by lazy { computeNegEvidence() }
}

internal data class NegEvidence(val sentence: String, val precipitant: Boolean)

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
    // Central no-filler / dedupe gate for every block, then omit empty blocks.
    return out.map { st ->
        val maxDepth = if (st.typeLabel == "Your path") 6 else 3
        st.copy(
            left = ctx.cleanBranches(st.title, "", st.left, 0, maxDepth),
            right = ctx.cleanBranches(st.title, "", st.right, 0, maxDepth)
        )
    }.filter { it.left.isNotEmpty() || it.right.isNotEmpty() }
}

// Keep the last 3 conditions' derived stage lists; invalidate on any overlay write.
private val mtStageCache = android.util.LruCache<String, List<MtStage>>(3)

internal fun buildMindStagesCached(model: PathModel): List<MtStage> =
    mtStageCache.get(model.e.id) ?: buildMindStages(model).also { mtStageCache.put(model.e.id, it) }

internal fun invalidateMindStages(conditionId: String) { mtStageCache.remove(conditionId) }

internal fun MtBuildCtx.srcOf(s: PathStep, body: String): String =
    if (attr(s, "added") == "1") "Needs review" else ""

// ───────────────────────── text normalisation / dedupe ─────────────────────────

private val LINK_MARKUP = Regex("⟦[^|⟧]+\\|([^⟧]+)⟧")
private val HTML_TAG = Regex("<[^>]+>")

internal fun mtNorm(s: String): String =
    HTML_TAG.replace(LINK_MARKUP.replace(cleanDisplayText(s), "$1"), " ")
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")

private val FILLER_LABELS = setOf(
    "expected finding", "when", "severity", "population", "route", "dose",
    "frequency", "duration", "maximum", "detail", "details", "general"
)

/**
 * Central gate: drop empty/filler/condition-name-only branches, drop a child that
 * merely repeats its parent, de-duplicate by normalised label+body (keeping the
 * longer body for a repeated label), cap depth, and cap breadth while preserving
 * later branches that carry their own sub-branches (meaningful pairs).
 */
internal fun MtBuildCtx.cleanBranches(
    parentLabel: String,
    parentBody: String,
    branches: List<MtBranch>,
    depth: Int,
    maxDepth: Int = 3,
    cap: Int = 12
): List<MtBranch> {
    val parentNorm = mtNorm(parentLabel + " " + parentBody)
    val conditionNorm = mtNorm(model.e.name)
    val cleaned = branches.mapNotNull { b ->
        val label = mtClean(b.label)
        val body = cleanDisplayText(b.body)
        if (label.isBlank() && body.isBlank()) return@mapNotNull null
        if (mtNorm(label) in FILLER_LABELS && b.subs.isEmpty()) return@mapNotNull null
        if (mtNorm(label) == conditionNorm && body.isBlank() && b.subs.isEmpty()) return@mapNotNull null
        val selfNorm = mtNorm(label + " " + body)
        if (selfNorm.isNotBlank() && parentNorm.isNotBlank() &&
            (selfNorm == parentNorm || (mtNorm(label) == mtNorm(parentLabel) && parentNorm.contains(mtNorm(body)) && body.isNotBlank()))
        ) return@mapNotNull null
        val subs = if (depth >= maxDepth) emptyList()
            else cleanBranches(label, body, b.subs, depth + 1, maxDepth, cap)
        if (label.isBlank() && body.isBlank() && subs.isEmpty()) null
        else MtBranch(label, body, b.src, subs, b.warn)
    }
    // De-duplicate: exact label+body once; same label keeps the longer body.
    val byKey = linkedMapOf<String, MtBranch>()
    for (b in cleaned) {
        val key = mtNorm(b.label) + "|" + mtNorm(b.body)
        val labelKey = mtNorm(b.label)
        val existingSameLabel = byKey.values.firstOrNull { mtNorm(it.label) == labelKey && labelKey.isNotBlank() }
        when {
            byKey.containsKey(key) -> Unit
            existingSameLabel != null && mtNorm(existingSameLabel.body).contains(mtNorm(b.body)) && b.body.isNotBlank() -> Unit
            existingSameLabel != null && mtNorm(b.body).contains(mtNorm(existingSameLabel.body)) && existingSameLabel.body.isNotBlank() -> {
                byKey.remove(mtNorm(existingSameLabel.label) + "|" + mtNorm(existingSameLabel.body))
                byKey[key] = b
            }
            else -> byKey[key] = b
        }
    }
    val deduped = byKey.values.toList()
    if (deduped.size <= cap) return deduped
    val head = deduped.take(cap - 2)
    val tailPairs = deduped.drop(cap - 2).filter { it.subs.isNotEmpty() }.take(2)
    return (head + tailPairs + deduped.drop(cap - 2).filter { it !in tailPairs })
        .distinctBy { mtNorm(it.label) + "|" + mtNorm(it.body) }.take(cap)
}

// ───────────────────────── wrong-context safeguard ─────────────────────────

private fun MtBuildCtx.aliasesFor(s: PathStep): Set<String> {
    val out = linkedSetOf<String>()
    fun add(raw: String) {
        val n = mtNorm(raw)
        if (n.length > 2) out += n
    }
    val title = s.title.replace(Regex("^\\d+\\.\\s*"), "")
    add(title)
    add(title.replace(Regex("(?i)\\b(sodium|hydrochloride|mesylate|phosphate|sulfate|sulphate|acetate|maleate|tartrate)\\b"), ""))
    s.refEntityId?.let { ref ->
        model.names[ref]?.let { add(it) }
        add(ref.substringAfter(':').replace('-', ' '))
    }
    attr(s, "expanded_from_class").takeIf { it.isNotBlank() }?.let { add(it.substringAfter(':').replace('-', ' ')) }
    s.refEntityId?.let { ref ->
        model.classNames[ref]?.forEach { label ->
            add(label)
            // "Sodium-Glucose Cotransporter 2 (SGLT2) Inhibitor" -> "sglt2 inhibitor";
            // "Nonsteroidal Anti-inflammatory Drug (NSAID)" -> "nsaid".
            Regex("\\(([^)]+)\\)\\s*(\\w+)?").find(label)?.let { m ->
                val acronym = m.groupValues[1]
                val next = m.groupValues.getOrNull(2).orEmpty()
                add(acronym)
                if (next.isNotBlank()) add("$acronym $next")
            }
        }
    }
    return out
}

private fun sentencesOf(s: PathStep): List<String> =
    (s.title + ". " + s.detail).split(Regex("(?<=[.!?;])\\s+|\\n|•|·"))
        .map { cleanDisplayText(it) }.filter { it.isNotBlank() }

private val NEG_QUALIFIERS = setOf(
    "routine", "long", "term", "all", "any", "culprit", "potentially", "hepatotoxic",
    "deliriogenic", "neurotoxic", "sedating", "antiplatelet", "medications", "medication",
    "medicines", "medicine", "drugs", "drug", "therapy", "preparations", "excess",
    "beta", "blocker", "other", "or", "and", "excessive", "systemic", "use", "using",
    "give", "giving", "administer", "start", "starting", "prescribe", "prescribing"
)

/** True when a negative instruction in [sentenceNorm] actually governs [alias]. */
private fun negGoverns(sentenceNorm: String, alias: String): Boolean {
    val words = sentenceNorm.split(' ').filter { it.isNotBlank() }
    val aliasWords = alias.split(' ').filter { it.isNotBlank() }
    if (aliasWords.isEmpty()) return false
    val starts = mutableListOf<Int>()
    for (i in 0..words.size - aliasWords.size) {
        if (words.subList(i, i + aliasWords.size) == aliasWords) starts += i
    }
    // Plural class mention: "benzodiazepines" for alias "benzodiazepine".
    if (starts.isEmpty() && aliasWords.last().length > 3) {
        val plural = aliasWords.dropLast(1) + (aliasWords.last() + "s")
        for (i in 0..words.size - plural.size) {
            if (words.subList(i, i + plural.size) == plural) starts += i
        }
    }
    for (start in starts) {
        val before = words.subList(maxOf(0, start - 9), start)
        val after = words.subList(start + aliasWords.size, minOf(words.size, start + aliasWords.size + 6))
        val beforeText = before.joinToString(" ")
        if (beforeText.contains("unless") || beforeText.contains("except") ||
            beforeText.endsWith("not") && after.firstOrNull() == "contraindicated"
        ) continue
        // Mention-first forms: "antihistamines do not help", "X is contraindicated", "X-induced".
        val afterText = after.joinToString(" ")
        if (Regex("^(is |are )?(contraindicated|not recommended)\\b").containsMatchIn(afterText)) return true
        if (Regex("^do not (help|require|replace)\\b").containsMatchIn(afterText)) return true
        if (after.firstOrNull() == "induced") return true
        // Subject-first precipitant forms: "SGLT2 inhibitor use can precipitate
        // euglycaemic ketoacidosis", "X may trigger ...", "X is a precipitant".
        if (Regex("^(use )?(can |may |could )?(precipitate|precipitates|trigger|triggers|cause|causes)\\b").containsMatchIn(afterText)) return true
        if (Regex("^(is|are) (a |an |the )?(precipitant|trigger|cause)\\b").containsMatchIn(afterText)) return true
        // Instruction-first forms, with only qualifiers / list glue in between.
        val negPhrases = listOf(
            "not recommended", "contraindicated", "discontinue", "stopping", "stop",
            "withhold", "avoid", "never", "precipitated by", "triggered by", "caused by",
            "precipitant", "nephrotoxins", "nephrotoxin", "do not", "review"
        )
        for (phrase in negPhrases) {
            val pw = phrase.split(' ')
            var idx = -1
            for (i in 0..before.size - pw.size) {
                if (before.subList(i, i + pw.size) == pw) idx = i
            }
            if (idx < 0) continue
            val between = before.subList(idx + pw.size, before.size)
            if (phrase == "do not" && between.any { it !in NEG_QUALIFIERS }) continue
            if (phrase == "review") {
                val hasMedicineWord = words.any { it in setOf("medicine", "medicines", "drug", "drugs", "therapy") }
                if (!hasMedicineWord) continue
                if (between.size > 3 && "including" !in between) continue
            }
            val listGlue = between.contains("such") && between.contains("as") ||
                "including" in between || "like" in between
            val qualifierOnly = between.all { it in NEG_QUALIFIERS }
            val listContinuation = between.size <= 5 && ("or" in between || "and" in between) &&
                between.firstOrNull() in NEG_QUALIFIERS + setOf("laxative", "aspirin")
            if (between.isEmpty() || qualifierOnly || listGlue || listContinuation ||
                (phrase.startsWith("nephrotoxin") && between.size <= 5)) return true
        }
    }
    return false
}

private fun MtBuildCtx.computeNegEvidence(): Map<Long, NegEvidence> {
    val sentencePool = all.flatMap { src -> sentencesOf(src).map { src to it } }
    val out = mutableMapOf<Long, NegEvidence>()
    for (s in all) {
        val ref = s.refEntityId ?: continue
        if (!ref.startsWith("DRG:")) continue
        // Only treatment leaves can be wrongly ranked as treatment.
        val root = generateSequence(s) { it.parentId?.let { p -> byId[p] } }.last()
        if (!root.title.lowercase().startsWith("treat")) continue
        if ((kids[s.id] ?: emptyList()).any { it.kind == "step" }) continue
        val aliases = aliasesFor(s)
        if (aliases.isEmpty()) continue
        // Direct ancestor instruction, e.g. a parent titled "Avoid …".
        val directAncestor = ancestors(s).firstOrNull {
            Regex("(?i)^(avoid|stop|do not|withhold|discontinue)\\b").containsMatchIn(it.title.trim())
        }
        var best: NegEvidence? = directAncestor?.let { NegEvidence(cleanDisplayText(it.title), false) }
        if (best == null && attr(s, "role") != "first-line") {
            for ((src, sentence) in sentencePool) {
                if (src.id == s.id) continue
                val norm = mtNorm(sentence)
                if (aliases.none { negGoverns(norm, it) }) continue
                val precipitant = src.domain in setOf("etiology", "pathogenesis") ||
                    Regex("(?i)precipitant|trigger|caused by|induced|nephrotoxin").containsMatchIn(sentence)
                val evidence = NegEvidence(mtShort(sentence, 220), precipitant)
                if (best == null || (evidence.precipitant && !best.precipitant)) best = evidence
                if (best.precipitant) break
            }
        }
        if (best != null) out[s.id] = best
    }
    return out
}

internal fun MtBuildCtx.isCaution(s: PathStep): Boolean = negEvidence.containsKey(s.id)

// ───────────────────────── drug one-line regimen ─────────────────────────

private fun doseNumber(v: Double?): String = v?.let {
    if (it % 1.0 == 0.0) it.toLong().toString() else it.toString().trimEnd('0').trimEnd('.')
} ?: ""

/** One concise regimen line per distinct stored dose row; no field sub-branches. */
internal fun MtBuildCtx.doseLines(s: PathStep): List<String> {
    if (isCaution(s)) return emptyList()
    val detailNorm = mtNorm(s.detail)
    return (model.doses[s.id] ?: emptyList()).mapNotNull { d ->
        val doseText = cleanDisplayText(d.doseText)
        if (doseText.isBlank()) return@mapNotNull null
        if (detailNorm.contains(mtNorm(doseText))) return@mapNotNull null
        val head = listOfNotNull(
            popLabel(d.population).takeIf { it != "Dose" },
            d.route?.trim()?.takeIf { it.isNotBlank() },
            doseText
        ).joinToString(" · ")
        val sb = StringBuilder(head)
        d.frequencyText?.trim()?.takeIf { it.isNotBlank() && !mtNorm(doseText).contains(mtNorm(it)) }
            ?.let { sb.append(", ").append(cleanDisplayText(it)) }
        d.durationText?.trim()?.takeIf { it.isNotBlank() && !mtNorm(doseText).contains(mtNorm(it)) }
            ?.let { sb.append(" — ").append(cleanDisplayText(it)) }
        val maximum = listOf(doseNumber(d.maxDaily), d.maxUnit.orEmpty())
            .filter { it.isNotBlank() }.joinToString(" ")
        if (maximum.isNotBlank() && !mtNorm(sb.toString()).contains(mtNorm(maximum)) &&
            !sb.toString().contains("max", ignoreCase = true)
        ) sb.append("; max ").append(maximum)
        sb.toString()
    }.distinctBy { mtNorm(it) }.take(4)
}

// ───────────────────────── branch construction ─────────────────────────

/** Explicit switch/monitor sentences already stored in the detail/attrs. */
private fun MtBuildCtx.explicitSubs(s: PathStep): List<MtBranch> {
    val out = mutableListOf<MtBranch>()
    attr(s, "switch").takeIf { it.isNotBlank() }?.let {
        out += MtBranch("Switch", cleanDisplayText(it), srcOf(s, it))
    }
    sentencesOf(s).forEach { sentence ->
        val label = when {
            Regex("(?i)\\b(switch|if resistant|if .* fails|second.line|alternative)\\b").containsMatchIn(sentence) &&
                s.domain == "treatment" -> "Switch"
            Regex("(?i)\\bmonitor(ing)?\\b").containsMatchIn(sentence) -> "Monitor"
            else -> null
        }
        if (label != null && mtNorm(sentence) != mtNorm(s.title)) {
            out += MtBranch(label, mtShort(sentence, 220), srcOf(s, sentence))
        }
    }
    return out.distinctBy { it.label + "|" + mtNorm(it.body) }.take(3)
}

/** Bullet items already present in a detail become sub-branches; nothing is invented. */
private fun bulletItems(detail: String): List<String> {
    if (!detail.contains('•') && !detail.contains("\n-")) return emptyList()
    return detail.split(Regex("•|\\n-\\s*"))
        .map { cleanDisplayText(it) }
        .filter { it.length >= 12 }
        .distinctBy { mtNorm(it) }
        .take(8)
}

internal fun MtBuildCtx.bodyOf(s: PathStep, withTiming: Boolean, label: String = ""): String {
    val caution = negEvidence[s.id]
    if (caution != null) return caution.sentence
    var d = cleanDisplayText(s.detail)
    val doses = doseLines(s)
    val bullets = if (s.refEntityId?.startsWith("DRG:") == true) emptyList() else bulletItems(s.detail)
    if (bullets.size >= 2) {
        // Parent keeps only the lead before the bullets; items live as sub-branches.
        d = cleanDisplayText(s.detail.substringBefore('•').substringBefore("\n-"))
    }
    val detailCap = if (doses.isNotEmpty()) 180 else MT_CARD_BODY_MAX_CHARS
    if (d.length > detailCap) d = d.take(detailCap - 1).trimEnd() + "…"
    // Switch/monitor sentences move to their own sub-branch, not repeated here.
    explicitSubs(s).forEach { sub ->
        if (sub.body.isNotBlank()) d = d.replace(sub.body, "").replace(Regex("\\s+"), " ").trim()
    }
    val sb = StringBuilder()
    if (d.isNotBlank() && mtNorm(d) != mtNorm(label)) sb.append(d)
    doses.forEach { line ->
        if (sb.isNotEmpty()) sb.append("\n")
        sb.append(line)
    }
    if (withTiming) {
        val t = timeOf(s)
        if (t.isNotBlank() && !mtNorm(sb.toString()).contains(mtNorm(t))) {
            if (sb.isNotEmpty()) sb.append("\n")
            sb.append("<b>When:</b> ").append(cleanDisplayText(t))
        }
    }
    s.refEntityId?.let { r ->
        model.names[r]?.let { n ->
            if (!mtNorm(sb.toString()).contains(mtNorm(n)) && mtNorm(label) != mtNorm(n)) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append("⟦").append(r).append('|').append(n).append(" ›⟧")
            }
        }
    }
    return sb.toString().trim()
}

/**
 * Meaningful deeper layers only: child steps, expected findings, stored bullet
 * items, explicit switch/monitor sentences and non-hidden attributes. No dose
 * field layers and no When/Severity/Population field branches.
 */
internal fun MtBuildCtx.detailLayers(
    s: PathStep,
    depth: Int = 0,
    seen: Set<Long> = setOf(s.id)
): List<MtBranch> {
    if (depth >= 3) return emptyList()
    val out = mutableListOf<MtBranch>()
    (kids[s.id] ?: emptyList()).filter { it.kind == "step" && it.id !in seen }.take(8).forEach { child ->
        out += branchOf(child, label = displayLabel(child), withTiming = true, depth = depth + 1, seen = seen + child.id)
    }
    model.findings[s.id]?.take(6)?.forEach { f ->
        val text = cleanDisplayText(f.text)
        if (text.isBlank()) return@forEach
        val ref = f.refEntityId?.let { r -> model.names[r]?.let { n -> "\n⟦$r|$n ›⟧" } } ?: ""
        out += MtBranch(mtShort(text, 42), if (text.length > 42) text + ref else ref.trim(), "")
    }
    if (s.refEntityId?.startsWith("DRG:") != true) {
        val bullets = bulletItems(s.detail)
        if (bullets.size >= 2) bullets.forEach { item ->
            out += MtBranch(mtShort(item, 42), if (item.length > 42) item else "", srcOf(s, item))
        }
    }
    out += explicitSubs(s)
    model.attrs[s.id]?.filter { it.key != "summary" && it.key !in MT_HIDDEN_ATTRS && it.value.isNotBlank() }
        ?.take(4)?.forEach { a ->
            out += MtBranch(a.key.replace('_', ' ').replaceFirstChar { it.uppercase() }, cleanDisplayText(a.value), "")
        }
    return cleanBranches(displayLabel(s), bodyOf(s, false), out, depth + 1)
}

internal fun MtBuildCtx.displayLabel(s: PathStep): String {
    val raw = mtClean(s.title)
    return if (isCaution(s)) raw.replace(Regex("^\\d+\\.\\s*"), "") else raw
}

internal fun MtBuildCtx.branchOf(
    s: PathStep,
    label: String = displayLabel(s),
    subs: List<MtBranch> = emptyList(),
    withTiming: Boolean = false,
    depth: Int = 0,
    seen: Set<Long> = setOf(s.id)
): MtBranch {
    val b = bodyOf(s, withTiming, label)
    val merged = cleanBranches(label, b, subs + detailLayers(s, depth, seen), depth + 1)
    return MtBranch(label, b, srcOf(s, b), merged, warn = isCaution(s))
}

internal fun MtBuildCtx.leafDesc(s: PathStep): String = mtShort(s.detail.ifBlank { mtClean(s.title) }, 30)

/** Step label unless the stored title is a generic heading, where the detail lead is clearer. */
internal fun MtBuildCtx.meaningfulLabel(s: PathStep): String {
    val generic = setOf("aetiology", "etiology", "pathogenesis", "prognosis", "follow-up", "follow up",
        "investigations", "diagnosis", "management", "treatment", "general measures")
    val title = displayLabel(s).substringBefore(" ·").trim()
    return if (title.lowercase() in generic) leafDesc(s) else displayLabel(s)
}

private fun splitSides(branches: List<MtBranch>): Pair<List<MtBranch>, List<MtBranch>> =
    branches.filterIndexed { i, _ -> i % 2 == 0 } to branches.filterIndexed { i, _ -> i % 2 == 1 }

/** A meaningful group branch; a single step is shown directly under the group name. */
private fun MtBuildCtx.groupBranch(
    name: String,
    steps: List<PathStep>,
    labelOf: (PathStep) -> String = { displayLabel(it) },
    withTiming: Boolean = false
): MtBranch? {
    if (steps.isEmpty()) return null
    val subs = steps.map { branchOf(it, label = labelOf(it), withTiming = withTiming, depth = 1) }
    return MtBranch(name, "", "", cleanBranches(name, "", subs, 1))
}

// ───────────────────────── canonical blocks ─────────────────────────

internal fun MtBuildCtx.stageCause(out: MutableList<MtStage>) {
    val ph = phase("recognise") ?: return
    val steps = descendants(ph).filter { it.kind == "step" }
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val text = (s.title + " " + s.detail).lowercase()
        val group = when {
            s.refEntityId?.startsWith("ORG:") == true -> "Organisms"
            s.domain == "pathogenesis" -> "Mechanism"
            Regex("risk factor|predispos|susceptib").containsMatchIn(text) -> "Risk factors"
            Regex("classification|classified|types? of|subtype").containsMatchIn(s.title.lowercase()) -> "Classification"
            else -> "Causes"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    val branches = mutableListOf<MtBranch>()
    // Precipitant cautions routed here, unranked, with their evidence sentence.
    val precipitants = negEvidence.entries.filter { it.value.precipitant }
        .mapNotNull { byId[it.key] }
        .sortedBy { displayLabel(it) }
    if (precipitants.isNotEmpty()) {
        branches += MtBranch(
            "Precipitants", "", "",
            precipitants.map { branchOf(it, depth = 1) }, warn = true
        )
    }
    listOf("Organisms", "Causes", "Risk factors", "Classification", "Mechanism").forEach { name ->
        groups[name]?.let { xs ->
            groupBranch(name, xs, labelOf = { s ->
                s.refEntityId?.let { model.names[it] } ?: leafDesc(s)
            })?.let { branches += it }
        }
    }
    if (branches.isNotEmpty()) {
        val (l, r) = splitSides(branches)
        out.add(MtStage("exp", "Cause", "Cause and mechanism", ph.timingLabel.ifBlank { "Day 0" }, l, r))
    }
}

internal fun MtBuildCtx.stagePresentation(out: MutableList<MtStage>) {
    val ph = phase("presentation") ?: return
    val steps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
    if (steps.isEmpty()) return
    fun isRedFlag(s: PathStep): Boolean =
        s.severity == "life_threatening" ||
            Regex("(?i)red flag|danger sign|warning sign").containsMatchIn(attr(s, "group") + " " + s.title)
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val group = when {
            isRedFlag(s) -> "Red flags"
            attr(s, "group").isNotBlank() -> attr(s, "group")
            s.severity == "severe" -> "Severe features"
            else -> "Clinical features"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    fun groupRank(name: String): Int = when {
        name == "Red flags" -> 0
        name.contains("Cardinal", true) || name.contains("Major", true) -> 1
        name.contains("Classic", true) || name.contains("Recognition", true) -> 2
        name.contains("Minor", true) -> 5
        name.contains("Course", true) || name.contains("Late", true) -> 6
        else -> 3
    }
    val branches = groups.entries.sortedBy { groupRank(it.key) }.mapNotNull { (name, xs) ->
        val ordered = xs.sortedWith(
            compareByDescending<PathStep> { isRedFlag(it) }
                .thenByDescending { it.severity == "severe" }
                .thenBy { it.timingSort }.thenBy { it.id }
        )
        groupBranch(name, ordered, withTiming = true)
    }
    if (branches.isNotEmpty()) {
        val (l, r) = splitSides(branches)
        out.add(MtStage("pat", "Presentation", "Clinical presentation", ph.timingLabel, l, r))
    }
}

internal fun MtBuildCtx.stageDiagnosis(out: MutableList<MtStage>) {
    val ph = phase("diagnose") ?: return
    val steps = descendants(ph).filter { it.kind == "step" }
    if (steps.isEmpty()) return
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val title = s.title.lowercase()
        val group = when {
            s.category == "gold_standard" -> "Gold standard"
            Regex("differential").containsMatchIn(title) -> "Differentials"
            Regex("staging|severity assessment|risk stratification").containsMatchIn(title) -> "Staging and severity"
            Regex("criteria|score|clinical diagnosis").containsMatchIn(title) -> "Criteria and scores"
            else -> "Investigations"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    val branches = listOf("Gold standard", "Investigations", "Criteria and scores", "Staging and severity", "Differentials")
        .mapNotNull { name -> groups[name]?.let { groupBranch(name, it, labelOf = { s -> meaningfulLabel(s) }) } }
    if (branches.isNotEmpty()) {
        val (l, r) = splitSides(branches)
        out.add(MtStage("dx", "Diagnosis", "Diagnose", ph.timingLabel, l, r))
    }
}

private fun MtBuildCtx.treatmentOrder(s: PathStep): String {
    if (isCaution(s)) return "Cautions"
    val parent = s.parentId?.let { byId[it] }
    val parentTitle = parent?.takeIf { it.parentId != null }?.title.orEmpty()
    val titleText = (s.title + " " + parentTitle).lowercase()
    return when {
        s.category == "prophylaxis" || Regex("prophylaxis|secondary prevention").containsMatchIn(titleText) -> "Prophylaxis"
        Regex("immediate|at once|resuscitation|abcde|airway").containsMatchIn(titleText) ||
            s.severity == "life_threatening" -> "Immediate"
        attr(s, "role") == "first-line" -> "First-line"
        attr(s, "role") == "alternative" ||
            Regex("second.line|alternative|switch").containsMatchIn(titleText) -> "Alternatives"
        s.category in setOf("supportive", "general") ||
            Regex("supportive|general measures").containsMatchIn(parentTitle.lowercase()) -> "Supportive"
        else -> "Options"
    }
}

internal fun MtBuildCtx.stageTreatment(out: MutableList<MtStage>) {
    val ph = phase("treat") ?: return
    val steps = descendants(ph).filter {
        it.kind == "step" && (kids[it.id]?.none { c -> c.kind == "step" } != false) &&
            negEvidence[it.id]?.precipitant != true
    }
    if (steps.isEmpty()) return
    val gap = { s: PathStep -> s.detail.contains("(gap)") && s.refEntityId?.startsWith("CLS:") == true }
    val byOrder = steps.groupBy { treatmentOrder(it) }
    val orderNames = listOf("Immediate", "First-line", "Alternatives", "Options", "Supportive", "Prophylaxis", "Cautions")
    for (order in orderNames) {
        var xs = byOrder[order].orEmpty()
        if (xs.isEmpty()) continue
        if (xs.any { !gap(it) }) xs = xs.filter { !gap(it) }
        val ordered = xs.sortedWith(
            compareBy<PathStep> { attr(it, "rank").toIntOrNull() ?: Int.MAX_VALUE }
                .thenBy { it.timingSort }.thenBy { it.id }
        )
        // Group by stored category/parent only when that adds a distinct fact.
        val grouped = ordered.groupBy { s ->
            val parent = s.parentId?.let { byId[it] }?.takeIf { it.parentId != null }
            val expanded = attr(s, "expanded_from_class")
            when {
                parent != null -> mtClean(parent.title)
                expanded.isNotBlank() -> model.names[expanded]
                    ?: s.refEntityId?.let { ref ->
                        model.classNames[ref]?.firstOrNull { label ->
                            mtNorm(label).contains(mtNorm(expanded.substringAfter(':').replace('-', ' ')))
                        }
                    }
                    ?: expanded.substringAfter(':').replace('-', ' ')
                        .replaceFirstChar { it.uppercase() }
                else -> s.category.replace('_', ' ').replaceFirstChar { it.uppercase() }
            }
        }
        val branches = if (grouped.size <= 1 || ordered.size <= 6) {
            ordered.map { branchOf(it, withTiming = true) }
        } else {
            grouped.entries.flatMap { (name, members) ->
                if (mtNorm(name) == mtNorm(order) || name.isBlank() ||
                    mtNorm(name) in setOf("option", "general", "treatment")) {
                    members.map { branchOf(it, withTiming = true) }
                } else {
                    listOf(MtBranch(name, "", "", cleanBranches(name, "", members.map { branchOf(it, withTiming = true, depth = 1) }, 1)))
                }
            }.ifEmpty { ordered.map { branchOf(it, withTiming = true) } }
        }
        val time = ordered.firstOrNull()?.let { timeOf(it) }?.ifBlank { ph.timingLabel } ?: ph.timingLabel
        val (l, r) = splitSides(branches)
        out.add(MtStage("tx", "Treatment", order, time, l, r))
    }
}

internal fun MtBuildCtx.stageComplications(out: MutableList<MtStage>) {
    val ph = phase("complication") ?: return
    val comps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
    fun stage(c: PathStep): MtStage {
        val ch = (kids[c.id] ?: emptyList()).filter { it.kind == "step" }
        val cause = ch.firstOrNull { it.title == "Caused by" }
        val treat = ch.filter { it.title != "Caused by" }
        val left = mutableListOf<MtBranch>()
        if (cause != null) {
            val mech = if (c.detail.isNotBlank() && mtNorm(c.detail) != mtNorm(cause.detail)) {
                listOf(MtBranch("Mechanism", mtShort(c.detail, 300), srcOf(c, c.detail)))
            } else emptyList()
            left += MtBranch("Caused by", cleanDisplayText(cause.detail), srcOf(cause, cause.detail), mech)
        } else if (c.detail.isNotBlank()) {
            left += MtBranch("What happens", mtShort(c.detail, 300), srcOf(c, c.detail))
        }
        val right = if (treat.isEmpty()) emptyList() else listOf(
            MtBranch(
                "Management", "", "",
                cleanBranches("Management", "", treat.map { branchOf(it, label = meaningfulLabel(it), depth = 1) }, 1)
            )
        )
        return MtStage("cmp", "Complications", mtClean(c.title), timeOf(c), left, right)
    }
    comps.take(6).forEach { out.add(stage(it)) }
    val more = comps.drop(6)
    if (more.isNotEmpty()) {
        val br = more.map { c ->
            branchOf(
                c, label = mtShort(mtClean(c.title), 26),
                subs = (kids[c.id] ?: emptyList()).filter { it.kind == "step" }
                    .map { s -> branchOf(s, label = meaningfulLabel(s), depth = 1) },
                withTiming = true
            )
        }
        val (l, r) = splitSides(br)
        out.add(MtStage("cmp", "Complications", "More complications", ph.timingLabel, l, r))
    }
}

internal fun MtBuildCtx.stageFollowup(out: MutableList<MtStage>) {
    val ph = phase("follow") ?: return
    val steps = descendants(ph).filter { it.kind == "step" }
    if (steps.isEmpty()) return
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val text = (s.title + " " + s.detail).lowercase()
        val group = when {
            s.title.startsWith("Prognosis", true) || Regex("prognosis|survival|outcome").containsMatchIn(s.title.lowercase()) -> "Prognosis"
            Regex("safety.net|return if|seek (help|care)|warning sign").containsMatchIn(text) -> "Safety-net"
            Regex("prevent recurrence|prophylaxis|vaccin").containsMatchIn(text) -> "Prevent recurrence"
            Regex("monitor|review interval|screening|surveillance").containsMatchIn(text) -> "Monitoring"
            else -> "Follow-up"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    val branches = listOf("Prognosis", "Monitoring", "Prevent recurrence", "Safety-net", "Follow-up")
        .mapNotNull { name -> groups[name]?.let { groupBranch(name, it, labelOf = { s -> meaningfulLabel(s) }) } }
    if (branches.isNotEmpty()) {
        val (l, r) = splitSides(branches)
        out.add(MtStage("exp", "Follow-up", "Follow-up and prognosis", ph.timingLabel, l, r))
    }
}

// The user's own steps live in paths.db (model.local). Local rows share the shipped
// id space, so they are never merged into the shipped tree or its id-keyed maps;
// they keep their own stage, built only from each step's own fields.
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
    val (l, r) = splitSides(branches)
    out.add(MtStage("exp", "Your path", "Your path", time, l, r))
}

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

private fun localBody(s: PathStep): String {
    val sb = StringBuilder()
    val d = cleanDisplayText(s.detail)
    if (d.length > MT_CARD_BODY_MAX_CHARS) sb.append(d.take(MT_CARD_BODY_MAX_CHARS - 1).trimEnd()).append("…")
    else if (d.isNotBlank()) sb.append(d)
    val t = s.timingLabel.trim()
    if (t.isNotBlank()) sb.append("\n<b>When:</b> ").append(t)
    return cleanDisplayText(sb.toString())
}
