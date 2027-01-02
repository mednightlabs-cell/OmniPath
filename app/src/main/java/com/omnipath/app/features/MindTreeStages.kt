package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*
import com.omnipath.app.features.pathway.PathwayEngine
import com.omnipath.app.features.pathway.PathwayGraph

/**
 * AKI-style mind-tree derivation (v51).
 *
 * Canonical blocks, in order: Definition, Causes, Pathophysiology, Clinical
 * assessment, Investigations, Management, Complications, Recovery & follow-up,
 * Your path. Definition is universal (from the stored entity summary, plus any
 * classification/staging steps moved out of Causes/Investigations); every other
 * empty block is omitted, and titles adapt only where stored data supports a
 * genuinely different pathway (immediate/escalation, maternal & fetal, risk).
 * Top-level branches are subcategory lanes. Management is one stage: Immediate,
 * then medical treatment class-first (class lane, then drug branches each with
 * a one-line regimen), then non-medical lanes named by what they entail
 * (Surgical, Procedural/interventional, Supportive care, ... — never
 * "Non-medical"), then Cautions last.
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
 * Causes precipitants when the evidence is precipitant/causal, otherwise to
 * the Management Cautions lane. The evidence sentence is kept so no clinical information is
 * silently deleted.
 */
/**
 * Stage derivation context (slice 2 of the three-layer split): the mind map's
 * structure — which steps are visible, their parents, roots and children, in
 * both layers — comes from the pathway layer's [PathwayGraph], the same data
 * chain and graph will consume, instead of being re-derived from [PathModel].
 * The graph keeps hidden steps; this presentation filters them out. Graph
 * nodes are already in (timingSort, id) order within each layer, so kids and
 * roots keep their previous order; [all] keeps model order, which the
 * wrong-context evidence scan reads. Clinical routing below is unchanged.
 */
internal class MtBuildCtx(
    val model: PathModel,
    val graph: PathwayGraph = PathwayEngine.build(model)
) {
    private val shippedById: Map<Long, PathStep> = model.shipped.associateBy { it.id }
    private val localById: Map<Long, PathStep> = model.local.associateBy { it.id }
    private val shippedOrder: Map<Long, Int> =
        model.shipped.mapIndexed { index, step -> step.id to index }.toMap()

    /** Visible shipped steps, in model order. */
    val all: List<PathStep> = graph.nodes
        .filter { it.shipped && !it.hidden }
        .mapNotNull { shippedById[it.stepId] }
        .sortedBy { shippedOrder[it.id] ?: Int.MAX_VALUE }
    val byId: Map<Long, PathStep> = all.associateBy { it.id }

    // Children keyed by shipped parent id. A child whose parent resolves to
    // the local layer (cross-layer parent, no shipped step with that id) is
    // not part of the shipped tree, exactly as before.
    val kids: Map<Long, List<PathStep>> = graph.nodes
        .filter { it.shipped && !it.hidden && it.parentKey?.startsWith("shipped:") == true }
        .groupBy { it.parentKey!!.removePrefix("shipped:").toLong() }
        .mapValues { (_, v) -> v.mapNotNull { shippedById[it.stepId] } }
    val roots: List<PathStep> = graph.nodes
        .filter { it.shipped && !it.hidden && it.parentKey == null }
        .mapNotNull { shippedById[it.stepId] }

    /** Visible local steps and their structure, for the "Your path" stage. */
    val localAll: List<PathStep> = graph.nodes
        .filter { !it.shipped && !it.hidden }
        .mapNotNull { localById[it.stepId] }
    val localKids: Map<Long, List<PathStep>> = graph.nodes
        .filter { !it.shipped && !it.hidden && it.parentKey?.startsWith("local:") == true }
        .groupBy { it.parentKey!!.removePrefix("local:").toLong() }
        .mapValues { (_, v) -> v.mapNotNull { localById[it.stepId] } }
    val localRoots: List<PathStep> = graph.nodes
        .filter { !it.shipped && !it.hidden && it.parentKey == null }
        .mapNotNull { localById[it.stepId] }

    fun attr(s: PathStep, k: String): String =
        model.attrs[s.id]?.firstOrNull { it.key == k }?.value ?: ""

    /** Own-step confidence from the pathway graph; local steps never inherit a shipped score. */
    fun confidenceOf(s: PathStep): Double? =
        if (!s.shipped) null
        else graph.nodes.firstOrNull { it.shipped && it.stepId == s.id }?.confidence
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

    /**
     * Classification/staging steps moved from Causes/Investigations into the
     * universal Definition stage (with their descendants, so they are not
     * duplicated in a later block).
     */
    val definitionSteps: List<PathStep> by lazy {
        val sources = listOfNotNull(phase("recognise"), phase("diagnose"))
        val moved = sources.flatMap { descendants(it) }
            .filter { it.kind == "step" && it.domain != "pathogenesis" && isDefinitionStep(it) }
        // Keep only the topmost moved step; descendants render under it.
        moved.filter { s -> ancestors(s).none { a -> moved.any { it.id == a.id } } }
    }
    val definitionMovedIds: Set<Long> by lazy {
        definitionSteps.flatMap { s -> listOf(s.id) + descendants(s).map { it.id } }.toSet()
    }

    /**
     * Child steps routed to their own lane/stage (organisms, pathogenesis,
     * definition classification): excluded from a parent branch's detail layers
     * so the same fact is not drawn twice.
     */
    val routedChildIds: Set<Long> by lazy {
        val recognise = phase("recognise")
        val routed = if (recognise == null) emptyList() else descendants(recognise).filter {
            it.kind == "step" && (it.domain == "pathogenesis" ||
                it.refEntityId?.startsWith("ORG:") == true)
        }
        routed.map { it.id }.toSet() + definitionMovedIds
    }
}

internal data class NegEvidence(val sentence: String, val precipitant: Boolean)

internal fun buildMindStages(model: PathModel): List<MtStage> {
    val ctx = MtBuildCtx(model)
    val out = mutableListOf<MtStage>()
    ctx.stageDefinition(out)
    ctx.stageCauses(out)
    ctx.stagePathophysiology(out)
    ctx.stageClinicalAssessment(out)
    ctx.stageInvestigations(out)
    ctx.stageManagement(out)
    ctx.stageComplications(out)
    ctx.stageRecovery(out)
    ctx.stageLocal(out)
    // Central no-filler / dedupe gate for every block, then omit empty blocks.
    // Definition is universal, so it is never omitted in practice.
    return out.map { st ->
        val maxDepth = if (st.typeLabel == "Your path") 6 else 3
        val cap = if (st.typeLabel == "Management") 32 else 16
        st.copy(branches = ctx.cleanBranches(st.title, "", st.branches, 0, maxDepth, cap))
    }.filter { it.branches.isNotEmpty() }
}

// Keep the last 3 conditions' derived stage lists; invalidate on any overlay write.
private val mtStageCache = android.util.LruCache<String, List<MtStage>>(3)

internal fun buildMindStagesCached(model: PathModel): List<MtStage> =
    mtStageCache.get(model.e.id) ?: buildMindStages(model).also { mtStageCache.put(model.e.id, it) }

internal fun invalidateMindStages(conditionId: String) {
    mtStageCache.remove(conditionId)
    PathStore.bumpLocalPathRevision(conditionId)
}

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
        // Krabbe vaccine warning gate (HumanSignOffGate.kt): the mind map's
        // Red flags lane must not show the unsigned caution, whatever model
        // the caller built. Display only; stored step text is untouched.
        val label = suppressUnsignedKrabbeVaccineWarning(model.e.id, mtClean(b.label))
        val body = suppressUnsignedKrabbeVaccineWarning(model.e.id, cleanDisplayText(b.body))
        if (label.isBlank() && body.isBlank()) return@mapNotNull null
        if (mtNorm(label) in FILLER_LABELS && b.subs.isEmpty()) return@mapNotNull null
        if (mtNorm(label) == conditionNorm && body.isBlank() && b.subs.isEmpty()) return@mapNotNull null
        val selfNorm = mtNorm(label + " " + body)
        // A lane whose label repeats the stage title is kept when it carries
        // sub-branches; only a bare self-duplicate cell is dropped.
        if (b.subs.isEmpty() && selfNorm.isNotBlank() && parentNorm.isNotBlank() &&
            (selfNorm == parentNorm || (mtNorm(label) == mtNorm(parentLabel) && " $parentNorm ".contains(" ${mtNorm(body)} ") && body.isNotBlank()))
        ) return@mapNotNull null
        val subs = if (depth >= maxDepth) emptyList()
            else cleanBranches(label, body, b.subs, depth + 1, maxDepth,
                if (depth == 0) minOf(cap, 24) else minOf(cap, 12))
        if (label.isBlank() && body.isBlank() && subs.isEmpty()) null
        else MtBranch(label, body, b.src, subs, b.warn, b.confidence)
    }
    // De-duplicate: exact label+body once (merging sub-branches, so a repeated
    // lane never loses its members); same label keeps the longer body.
    fun merged(a: MtBranch, b: MtBranch): MtBranch = a.copy(
        subs = (a.subs + b.subs).distinctBy { mtNorm(it.label) + "|" + mtNorm(it.body) }
            .take(minOf(cap, 24)),
        warn = a.warn || b.warn,
        // No invented aggregate: a merged duplicate keeps a score only when both agree.
        confidence = if (a.confidence == b.confidence) a.confidence else null
    )
    val byKey = linkedMapOf<String, MtBranch>()
    for (b in cleaned) {
        val key = mtNorm(b.label) + "|" + mtNorm(b.body)
        val labelKey = mtNorm(b.label)
        val existingSameLabel = byKey.values.firstOrNull { mtNorm(it.label) == labelKey && labelKey.isNotBlank() }
        when {
            byKey.containsKey(key) -> byKey[key] = merged(byKey.getValue(key), b)
            existingSameLabel != null && mtNorm(existingSameLabel.body).contains(mtNorm(b.body)) && b.body.isNotBlank() -> {
                val k = mtNorm(existingSameLabel.label) + "|" + mtNorm(existingSameLabel.body)
                byKey[k] = merged(existingSameLabel, b)
            }
            existingSameLabel != null && mtNorm(b.body).contains(mtNorm(existingSameLabel.body)) && existingSameLabel.body.isNotBlank() -> {
                byKey.remove(mtNorm(existingSameLabel.label) + "|" + mtNorm(existingSameLabel.body))
                byKey[key] = merged(b, existingSameLabel)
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
        // v61 Q6/R-D6: category label travels with the dose (display + share).
        sb.append(" [").append(d.category.label).append("]")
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
    (kids[s.id] ?: emptyList()).filter {
        it.kind == "step" && it.id !in seen &&
            !(it.id in routedChildIds && s.id !in routedChildIds)
    }.take(8).forEach { child ->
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
    return MtBranch(label, b, srcOf(s, b), merged, warn = isCaution(s), confidence = confidenceOf(s))
}

internal fun MtBuildCtx.leafDesc(s: PathStep): String = mtShort(s.detail.ifBlank { mtClean(s.title) }, 30)

/** Step label unless the stored title is a generic heading, where the detail lead is clearer. */
internal fun MtBuildCtx.meaningfulLabel(s: PathStep): String {
    val generic = setOf("aetiology", "etiology", "pathogenesis", "prognosis", "follow-up", "follow up",
        "investigations", "diagnosis", "management", "treatment", "general measures")
    val title = displayLabel(s).substringBefore(" ·").trim()
    return if (title.lowercase() in generic) leafDesc(s) else displayLabel(s)
}

/** Stored titles that name a lane rather than a distinct fact under it. */
private val GENERIC_LANE_TITLES = setOf(
    "aetiology", "etiology", "pathogenesis", "prognosis", "follow up", "investigations",
    "investigation", "diagnosis", "management", "treatment", "general measures",
    "supportive care", "surgery procedures", "fluids electrolytes", "nutrition",
    "vaccination prophylaxis", "blood products phototherapy", "antibiotics",
    "corticosteroids", "cardiovascular drugs", "hormonal therapy", "analgesia",
    "immunosuppressants", "anticonvulsants", "antivirals", "antifungals",
    "anticoagulants thrombolysis", "antiplatelets", "immunoglobulins", "antiparasitics",
    "bronchodilators", "iron haematinics", "vitamins minerals", "gold standard investigation",
    "differentials", "differential diagnosis", "clinical features", "mechanism"
)

private fun MtBuildCtx.isGenericLaneTitle(s: PathStep, lane: String): Boolean {
    val title = mtNorm(mtClean(s.title))
    return title == mtNorm(lane) || title in GENERIC_LANE_TITLES ||
        title.startsWith("gold standard investigation") ||
        title.startsWith("investigations ")
}

/**
 * A subcategory lane. A single stored step whose title merely names the lane
 * (Aetiology, Surgery & procedures, Pathogenesis, ...) carries its detail on
 * the lane itself instead of repeating the lane name as a sub-branch.
 */
private fun MtBuildCtx.groupBranch(
    name: String,
    steps: List<PathStep>,
    labelOf: (PathStep) -> String = { displayLabel(it) },
    withTiming: Boolean = false,
    cap: Int = 12
): MtBranch? {
    if (steps.isEmpty()) return null
    if (steps.size == 1 && isGenericLaneTitle(steps[0], name)) {
        val s = steps[0]
        val body = bodyOf(s, withTiming, name)
        return MtBranch(
            name, body, srcOf(s, body),
            cleanBranches(name, body, detailLayers(s, depth = 1), 1, cap = cap),
            warn = isCaution(s), confidence = confidenceOf(s)
        )
    }
    val subs = steps.map { branchOf(it, label = labelOf(it), withTiming = withTiming, depth = 1) }
    return MtBranch(name, "", "", cleanBranches(name, "", subs, 1, cap = cap))
}

// ───────────────────────── canonical blocks ─────────────────────────

/** Classification/staging-like step that belongs in Definition, not later blocks. */
internal fun MtBuildCtx.isDefinitionStep(s: PathStep): Boolean {
    val title = s.title.lowercase()
    if (title.contains("differential")) return false
    val marker = title + " " + s.category.lowercase() + " " + attr(s, "group").lowercase()
    if (Regex("\\b(classification|classified|staging|severity grading|grading system)\\b")
            .containsMatchIn(marker)
    ) return true
    if (Regex("\\b(stage|grade)\\s+(i{1,3}v?|v|[0-9])\\b").containsMatchIn(title)) return true
    return Regex("(criteria.*(stage|staging|classification|severity)|" +
        "(stage|staging|classification|severity).*criteria)").containsMatchIn(title)
}

private fun definitionLane(s: PathStep): String {
    val title = s.title.lowercase()
    return when {
        Regex("severity grading|grading|\\bgrade\\s+(i{1,3}v?|v|[0-9])\\b").containsMatchIn(title) ->
            "Severity grading"
        Regex("staging|\\bstage\\s+(i{1,3}v?|v|[0-9])\\b").containsMatchIn(title) -> "Staging"
        else -> "Classification"
    }
}

/** Universal first block: stored summary, plus moved classification/staging. */
internal fun MtBuildCtx.stageDefinition(out: MutableList<MtStage>) {
    val summary = cleanDisplayText(model.e.summary)
        .ifBlank { cleanDisplayText(model.e.subtitle) }
        .ifBlank { cleanDisplayText(model.e.name) }
        .ifBlank { cleanDisplayText(model.e.id) }
    val branches = mutableListOf(
        MtBranch("Definition", mtShort(summary, MT_CARD_BODY_MAX_CHARS), "")
    )
    val lanes = definitionSteps.groupBy { definitionLane(it) }
    listOf("Classification", "Staging", "Severity grading").forEach { name ->
        lanes[name]?.let { xs ->
            groupBranch(name, xs, labelOf = { meaningfulLabel(it) })?.let { branches += it }
        }
    }
    val title = if (lanes.isEmpty()) "Definition" else "Definition & staging"
    out.add(MtStage("def", "Definition", title, "", branches))
}

internal fun MtBuildCtx.stageCauses(out: MutableList<MtStage>) {
    val ph = phase("recognise")
    val steps = if (ph == null) emptyList() else descendants(ph).filter {
        it.kind == "step" && it.domain != "pathogenesis" && it.id !in definitionMovedIds
    }
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        // Risk factors is its own lane only where a stored step/group is
        // actually about risk; a passing detail mention stays in Causes.
        val text = (s.title + " " + attr(s, "group")).lowercase()
        val group = when {
            s.refEntityId?.startsWith("ORG:") == true -> "Organisms"
            Regex("risk factor|predispos|susceptib").containsMatchIn(text) -> "Risk factors"
            Regex("classification|classified|types? of|subtype")
                .containsMatchIn(s.title.lowercase()) -> "Classification"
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
            cleanBranches(
                "Precipitants", "",
                precipitants.map { branchOf(it, depth = 1) }, 1, cap = 24
            ),
            warn = true
        )
    }
    listOf("Organisms", "Causes", "Risk factors", "Classification").forEach { name ->
        groups[name]?.let { xs ->
            groupBranch(name, xs, labelOf = { s ->
                s.refEntityId?.let { model.names[it] } ?: meaningfulLabel(s)
            }, cap = 24)?.let { branches += it }
        }
    }
    if (branches.isNotEmpty()) {
        val title = if (groups.containsKey("Classification")) "Causes / classification" else "Causes"
        out.add(
            MtStage(
                "exp", "Causes", title,
                ph?.timingLabel?.ifBlank { "Day 0" } ?: "Day 0", branches
            )
        )
    }
}

/** Pathogenesis is its own block, grouped by parent/title where stored. */
internal fun MtBuildCtx.stagePathophysiology(out: MutableList<MtStage>) {
    val ph = phase("recognise") ?: return
    val steps = descendants(ph).filter {
        it.kind == "step" && it.domain == "pathogenesis" && it.id !in definitionMovedIds
    }
    if (steps.isEmpty()) return
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val parent = s.parentId?.let { byId[it] }?.takeIf { it.parentId != null }
        val lane = when {
            parent != null && !isGenericLaneTitle(parent, "Mechanism") -> mtClean(parent.title)
            !isGenericLaneTitle(s, "Mechanism") -> mtClean(s.title)
            else -> "Mechanism"
        }
        groups.getOrPut(lane) { mutableListOf() }.add(s)
    }
    val branches = groups.mapNotNull { (name, xs) -> groupBranch(name, xs) }
    if (branches.isNotEmpty()) {
        out.add(MtStage("exp", "Pathophysiology", "Pathophysiology", ph.timingLabel, branches))
    }
}

private fun MtBuildCtx.isRiskStep(s: PathStep): Boolean =
    Regex("(?i)suicid|self.harm|harm to others|risk to others|safeguarding|violence risk")
        .containsMatchIn(attr(s, "group") + " " + s.title + " " + s.detail)

internal fun MtBuildCtx.stageClinicalAssessment(out: MutableList<MtStage>) {
    val ph = phase("presentation") ?: return
    val steps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
    if (steps.isEmpty()) return
    fun isRedFlag(s: PathStep): Boolean =
        s.severity == "life_threatening" ||
            Regex("(?i)red flag|danger sign|warning sign")
                .containsMatchIn(attr(s, "group") + " " + s.title)
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val stored = attr(s, "group").trim()
        val text = (stored + " " + s.title).lowercase()
        val group = when {
            isRedFlag(s) -> "Red flags"
            Regex("\\brisk\\b|suicide|self.harm|safeguarding").containsMatchIn(text) ->
                "Risk assessment"
            Regex("\\bhistory\\b|presenting complaint").containsMatchIn(text) -> "History"
            Regex("examination|\\bexam\\b|\\bsigns\\b|vital signs|observations|inspection|" +
                "palpation|auscultation|percussion").containsMatchIn(text) -> "Examination"
            stored.isNotBlank() -> stored
            s.severity == "severe" -> "Severe features"
            else -> "Clinical features"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    fun groupRank(name: String): Int = when {
        name == "Red flags" -> 0
        name == "History" -> 1
        name == "Examination" -> 2
        name == "Risk assessment" -> 3
        name.contains("Cardinal", true) || name.contains("Major", true) -> 4
        name.contains("Classic", true) || name.contains("Recognition", true) -> 5
        name == "Clinical features" -> 6
        name.contains("Minor", true) -> 8
        name.contains("Course", true) || name.contains("Late", true) -> 9
        else -> 7
    }
    val branches = groups.entries.sortedBy { groupRank(it.key) }.mapNotNull { (name, xs) ->
        val ordered = xs.sortedWith(
            compareByDescending<PathStep> { isRedFlag(it) }
                .thenByDescending { it.severity == "severe" }
                .thenBy { it.timingSort }.thenBy { it.id }
        )
        groupBranch(name, ordered, withTiming = true, cap = 24)?.let {
            // Red flags is the caution lane: warning tint + ⚠ header (the
            // same warn mechanism as the Management Cautions lane). Only the
            // lane is flagged; its steps keep warn = isCaution.
            if (name == "Red flags") it.copy(warn = true) else it
        }
    }
    if (branches.isNotEmpty()) {
        val title = if (model.e.system == "psychiatry" && steps.any { isRiskStep(it) }) {
            "Clinical assessment & risk"
        } else {
            "Clinical assessment"
        }
        out.add(MtStage("pat", "Clinical assessment", title, ph.timingLabel, branches))
    }
}

/** Investigation lane for a Diagnose step, from its stored title/category. */
internal fun investigationGroup(title: String, category: String): String {
    val t = title.lowercase()
    return when {
        t.contains("differential") -> "Differentials"
        category == "gold_standard" -> "Gold standard"
        Regex("criteria|\\bscore\\b|scoring|clinical diagnosis|diagnosis is clinical|" +
            "diagnosed clinically|primarily clinical").containsMatchIn(t) -> "Criteria and scores"
        Regex("immediate|serial|baseline|\\btrend\\b|monitor|abcde").containsMatchIn(t) ->
            "Immediate / serial"
        Regex("urine|urinalysis|dipstick").containsMatchIn(t) -> "Urine"
        Regex("\\bct\\b|\\bmri\\b|ultrasound|sonograph|x-ray|radiograph|imaging|\\bscan\\b|" +
            "echocardiograph|mammograph|angiograph|\\bpet\\b|dexa|doppler").containsMatchIn(t) ->
            "Imaging"
        Regex("blood|serum|plasma|\\bfbc\\b|full blood|urea|creatinine|electrolyte|" +
            "liver function|\\blft\\b|renal function|\\bcrp\\b|\\besr\\b|glucose|ketone|" +
            "lactate|blood gas|\\babg\\b|\\bvbg\\b|culture|serology|antibod|\\bpcr\\b|assay|" +
            "thyroid function|coagulation|\\binr\\b|platelet|haemoglobin|hemoglobin|ferritin|" +
            "iron studies|lipid|hba1c|troponin|\\bbnp\\b|natriuretic|\\blab\\b|laboratory|" +
            "biochemistry|microbiology|swab|stool|faecal|fecal").containsMatchIn(t) ->
            "Laboratory & blood"
        else -> "Targeted tests"
    }
}

internal fun MtBuildCtx.stageInvestigations(out: MutableList<MtStage>) {
    val ph = phase("diagnose") ?: return
    val steps = descendants(ph).filter {
        it.kind == "step" && it.id !in definitionMovedIds
    }
    if (steps.isEmpty()) return
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        var group = investigationGroup(s.title, s.category)
        // A generic "Investigations" step is classified by what its stored
        // detail actually lists, rather than left as a targeted test.
        if (group == "Targeted tests" && isGenericLaneTitle(s, "Investigations")) {
            group = investigationGroup(s.detail, "")
            if (group == "Differentials" || group == "Criteria and scores") {
                group = "Targeted tests"
            }
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    val order = listOf(
        "Gold standard", "Immediate / serial", "Laboratory & blood", "Urine",
        "Imaging", "Targeted tests", "Criteria and scores", "Differentials"
    )
    val branches = order.mapNotNull { name ->
        groups[name]?.let {
            groupBranch(name, it, labelOf = { s -> meaningfulLabel(s) }, cap = 24)
        }
    }
    if (branches.isNotEmpty()) {
        out.add(MtStage("dx", "Investigations", "Investigations", ph.timingLabel, branches))
    }
}

// ───────────────────────── management ─────────────────────────

/** Category -> class-like lane name, for drug/class leaves without a class label. */
internal fun categoryClassName(category: String): String? = when (category) {
    "antibiotic" -> "Antibacterial"
    "corticosteroid" -> "Corticosteroid"
    "cardiovascular" -> "Cardiovascular drugs"
    "analgesic" -> "Analgesic"
    "immunosuppressant" -> "Immunosuppressant"
    "anticonvulsant" -> "Antiepileptic"
    "hormone" -> "Hormonal therapy"
    "antiviral" -> "Antiviral"
    "antifungal" -> "Antifungal"
    "anticoagulant" -> "Anticoagulant"
    "antiplatelet" -> "Antiplatelet"
    "antiparasitic" -> "Antiparasitic"
    "bronchodilator" -> "Bronchodilator"
    "immunoglobulin" -> "Immunoglobulin"
    "haematinic" -> "Haematinic"
    "vitamin" -> "Vitamin"
    "antimycobacterial" -> "Antimycobacterial"
    "thrombolytic" -> "Thrombolytic"
    "anti-inflammatory" -> "Anti-inflammatory"
    "insulin" -> "Insulin"
    else -> null
}

private val NON_CLASS_PARENT_TITLES = setOf(
    "general measures", "supportive care", "surgery procedures", "fluids electrolytes",
    "nutrition", "vaccination prophylaxis", "blood products phototherapy", "general",
    "options", "treatment", "management"
)

/** Parent step title when it names a drug class/grouping, else null. */
internal fun MtBuildCtx.parentClassTitle(s: PathStep): String? {
    val parent = s.parentId?.let { byId[it] }?.takeIf { it.parentId != null } ?: return null
    val title = mtClean(parent.title)
    val norm = mtNorm(title)
    if (norm in NON_CLASS_PARENT_TITLES) return null
    if (Regex("^(avoid|stop|do not|withhold|discontinue|immediate|caution)").containsMatchIn(norm)) {
        return null
    }
    return title.ifBlank { null }
}

/**
 * Class lane for a drug leaf: expanded_from_class name, else first stored class
 * label, else parent class title, else category mapped to a class-like name.
 * The Boolean is true when the class is actually known from stored data (the
 * first three sources), which is what the class-first audit measures.
 */
internal fun MtBuildCtx.classNameFor(s: PathStep): Pair<String, Boolean> {
    val expanded = attr(s, "expanded_from_class")
    if (expanded.isNotBlank()) {
        val slug = expanded.substringAfter(':').replace('-', ' ')
        val name = model.names[expanded]
            ?: s.refEntityId?.let { ref ->
                model.classNames[ref]?.firstOrNull { mtNorm(it).contains(mtNorm(slug)) }
            }
            ?: slug.replaceFirstChar { it.uppercase() }
        return name to true
    }
    s.refEntityId?.let { ref ->
        model.classNames[ref]?.firstOrNull { it.isNotBlank() }?.let { return it to true }
    }
    parentClassTitle(s)?.let { return it to true }
    categoryClassName(s.category)?.let { return it to false }
    return "Drug treatment" to false
}

internal fun MtBuildCtx.isDrugLeaf(s: PathStep): Boolean =
    s.refEntityId?.startsWith("DRG:") == true || s.refEntityId?.startsWith("CLS:") == true

internal fun MtBuildCtx.isImmediateLeaf(s: PathStep): Boolean {
    if (isCaution(s)) return false
    val parent = s.parentId?.let { byId[it] }?.takeIf { it.parentId != null }
    val text = (s.title + " " + (parent?.title ?: "")).lowercase()
    return s.severity == "life_threatening" ||
        Regex("immediate|at once|resuscitation|abcde|life-threatening|stabilis|stabiliz|airway")
            .containsMatchIn(text)
}

/** Non-medical lane named by what the step entails; never "Non-medical". */
internal fun nonMedicalLane(title: String, category: String, parentTitle: String): String {
    val t = (title + " " + parentTitle).lowercase()
    return when {
        category == "surgical" ||
            Regex("\\bsurgery\\b|surgical|\\boperation\\b|operative").containsMatchIn(t) -> "Surgical"
        category == "interventional" || category == "procedural" ||
            Regex("procedure|intervention|catheter|drainage|endoscop|intubation|ventilation|dialysis")
                .containsMatchIn(t) -> "Procedural / interventional"
        category == "fluid" || category == "electrolyte" || category == "glucose" ||
            Regex("fluids?|electrolytes?|hydration|rehydration|dextrose|saline")
                .containsMatchIn(t) -> "Fluids & electrolytes"
        category == "transfusion" ||
            Regex("transfusion|blood products|phototherapy").containsMatchIn(t) ->
            "Transfusion & blood products"
        Regex("\\blifestyle\\b").containsMatchIn(t) -> "Lifestyle"
        category == "nutrition" ||
            Regex("nutrition|\\bdiet\\b|feeding|enteral|parenteral").containsMatchIn(t) -> "Nutrition"
        Regex("rehab|physiotherapy|occupational therapy|speech.*therapy|mobility|exercise therapy")
            .containsMatchIn(t) -> "Rehabilitation"
        Regex("psychological|psychotherapy|\\bcbt\\b|cognitive|counselling|counseling|" +
            "behavioural|behavioral").containsMatchIn(t) -> "Psychological"
        Regex("lifestyle|smoking|alcohol|weight loss|\\bexercise\\b|sleep hygiene")
            .containsMatchIn(t) -> "Lifestyle"
        category == "monitoring" || category == "medication review" || category == "follow-up" ||
            Regex("\\bmonitor|observation|serial measurement").containsMatchIn(t) -> "Monitoring"
        Regex("\\brefer|referral|escalat|specialist|\\bicu\\b|\\bhdu\\b|critical care|admission|\\badmit\\b")
            .containsMatchIn(t) -> "Referral & escalation"
        category == "prophylaxis" || category == "vaccine" ||
            category == "secondary prevention" || category == "public health" ||
            Regex("prophylaxis|prevention|vaccin|immunisation|immunization").containsMatchIn(t) ->
            "Prophylaxis / prevention"
        category == "supportive" || category == "general" ||
            Regex("supportive|general measures|\\brest\\b|oxygen").containsMatchIn(t) ->
            "Supportive care"
        category.isNotBlank() && category !in setOf("option", "treatment", "general") ->
            category.replace('_', ' ').replace('-', ' ')
                .replaceFirstChar { it.uppercase() }
        else -> "Supportive care"
    }
}

private val NON_MEDICAL_ORDER = listOf(
    "Surgical", "Procedural / interventional", "Supportive care",
    "Fluids & electrolytes", "Transfusion & blood products", "Nutrition",
    "Rehabilitation", "Psychological", "Lifestyle", "Monitoring",
    "Referral & escalation", "Prophylaxis / prevention"
)

internal fun MtBuildCtx.stageManagement(out: MutableList<MtStage>) {
    val ph = phase("treat") ?: return
    var leaves = descendants(ph).filter {
        it.kind == "step" && (kids[it.id]?.none { c -> c.kind == "step" } != false) &&
            negEvidence[it.id]?.precipitant != true
    }
    if (leaves.isEmpty()) return
    // Class-gap placeholders are dropped when real treatment leaves exist.
    val gap = { s: PathStep ->
        s.detail.contains("(gap)") && s.refEntityId?.startsWith("CLS:") == true
    }
    if (leaves.any { !gap(it) }) leaves = leaves.filter { !gap(it) }

    fun ordered(xs: List<PathStep>): List<PathStep> = xs.sortedWith(
        compareBy<PathStep> { attr(it, "rank").toIntOrNull() ?: Int.MAX_VALUE }
            .thenBy { it.timingSort }.thenBy { it.id }
    )

    val cautions = ordered(leaves.filter { isCaution(it) })
    val active = leaves.filter { !isCaution(it) }
    val immediate = ordered(active.filter { isImmediateLeaf(it) })
    val rest = active.filter { !isImmediateLeaf(it) }

    val branches = mutableListOf<MtBranch>()

    // 1. Immediate / stabilise. Drug leaves stay under their class branch
    //    inside the lane, so class-first holds there too.
    if (immediate.isNotEmpty()) {
        val subs = mutableListOf<MtBranch>()
        val byClass = linkedMapOf<String, MutableList<PathStep>>()
        immediate.forEach { s ->
            if (isDrugLeaf(s)) byClass.getOrPut(classNameFor(s).first) { mutableListOf() }.add(s)
            else subs += branchOf(s, label = meaningfulLabel(s), withTiming = true, depth = 1)
        }
        byClass.forEach { (name, members) ->
            subs += MtBranch(
                name, "", "",
                cleanBranches(
                    name, "",
                    ordered(members).map { branchOf(it, withTiming = true, depth = 2) },
                    2, cap = 24
                )
            )
        }
        branches += MtBranch(
            "Immediate / stabilise", "", "",
            cleanBranches("Immediate / stabilise", "", subs, 1, cap = 24)
        )
    }

    // 2. Medical treatment, class first: class lane, then drug branches.
    //    Non-drug class/category leaves (e.g. an "Antibiotics" step) join the
    //    same class-lane ordering.
    val classLanes = linkedMapOf<String, MutableList<PathStep>>()
    val nonMedical = linkedMapOf<String, MutableList<PathStep>>()
    rest.forEach { s ->
        when {
            isDrugLeaf(s) ->
                classLanes.getOrPut(classNameFor(s).first) { mutableListOf() }.add(s)
            categoryClassName(s.category) != null ->
                classLanes.getOrPut(categoryClassName(s.category)!!) { mutableListOf() }.add(s)
            else -> {
                val parent = s.parentId?.let { byId[it] }?.takeIf { it.parentId != null }
                val lane = nonMedicalLane(s.title, s.category, parent?.title ?: "")
                nonMedical.getOrPut(lane) { mutableListOf() }.add(s)
            }
        }
    }
    // Class lanes in the order their best-ranked member appears.
    val laneOrder = classLanes.entries.sortedWith(
        compareBy<Map.Entry<String, MutableList<PathStep>>> { e ->
            e.value.minOfOrNull { attr(it, "rank").toIntOrNull() ?: Int.MAX_VALUE }
                ?: Int.MAX_VALUE
        }.thenBy { e -> e.value.minOfOrNull { it.timingSort } ?: Double.MAX_VALUE }
            .thenBy { it.key }
    )
    laneOrder.forEach { (name, members) ->
        val xs = ordered(members)
        val lane = if (xs.size == 1 && !isDrugLeaf(xs[0]) && isGenericLaneTitle(xs[0], name)) {
            groupBranch(name, xs, cap = 24)
        } else {
            MtBranch(
                name, "", "",
                cleanBranches(
                    name, "",
                    xs.map { s ->
                        if (isDrugLeaf(s)) branchOf(s, withTiming = true, depth = 1)
                        else branchOf(s, label = meaningfulLabel(s), withTiming = true, depth = 1)
                    },
                    1, cap = 24
                )
            )
        }
        lane?.let { branches += it }
    }

    // 3. Non-medical lanes, named by entailment, in pathway order.
    val extraLanes = nonMedical.keys.filter { it !in NON_MEDICAL_ORDER }.sorted()
    (NON_MEDICAL_ORDER + extraLanes).forEach { name ->
        nonMedical[name]?.let { xs ->
            groupBranch(
                name, ordered(xs),
                labelOf = { meaningfulLabel(it) }, withTiming = true, cap = 24
            )?.let { branches += it }
        }
    }

    // 4. Cautions last: unranked, warn, no dose line (wrong-context safeguard).
    if (cautions.isNotEmpty()) {
        branches += MtBranch(
            "Cautions", "", "",
            cleanBranches(
                "Cautions", "",
                cautions.sortedBy { displayLabel(it) }.map { branchOf(it, depth = 1) },
                1, cap = 24
            ),
            warn = true
        )
    }
    if (branches.isEmpty()) return

    // Obstetric pathway only where stored steps are actually about
    // pregnancy/fetal care (step titles), not a passing detail mention.
    val obstetric = model.e.system == "female" && all.any { s ->
        Regex("(?i)pregnan|fetal|foetal|\\blabour\\b|\\blabor\\b|postpartum|antenatal|obstetric")
            .containsMatchIn(s.title)
    }
    val title = when {
        obstetric && (model.e.system == "emergency" || immediate.isNotEmpty()) ->
            "Immediate maternal & fetal management & escalation"
        obstetric -> "Maternal & fetal management"
        model.e.system == "emergency" || immediate.isNotEmpty() ->
            "Immediate management & escalation"
        else -> "Management pathway"
    }
    out.add(MtStage("tx", "Management", title, ph.timingLabel, branches))
}

/** One stage; each complication is a branch, capped with a More branch. */
internal fun MtBuildCtx.stageComplications(out: MutableList<MtStage>) {
    val ph = phase("complication") ?: return
    val comps = (kids[ph.id] ?: emptyList()).filter { it.kind == "step" }
        .sortedWith(compareBy<PathStep> { it.timingSort }.thenBy { it.id })
    if (comps.isEmpty()) return

    fun complicationBranch(c: PathStep): MtBranch {
        val ch = (kids[c.id] ?: emptyList()).filter { it.kind == "step" }
        val cause = ch.firstOrNull { it.title == "Caused by" }
        val treat = ch.filter { it.title != "Caused by" }
        val subs = mutableListOf<MtBranch>()
        var body = ""
        if (cause != null) {
            val mech = if (c.detail.isNotBlank() && mtNorm(c.detail) != mtNorm(cause.detail)) {
                listOf(MtBranch("Mechanism", mtShort(c.detail, 300), srcOf(c, c.detail)))
            } else emptyList()
            subs += MtBranch(
                "Caused by", cleanDisplayText(cause.detail),
                srcOf(cause, cause.detail), mech
            )
        } else if (c.detail.isNotBlank()) {
            body = mtShort(cleanDisplayText(c.detail), 300)
        }
        if (treat.isNotEmpty()) {
            subs += MtBranch(
                "Management", "", "",
                cleanBranches(
                    "Management", "",
                    treat.map { branchOf(it, label = meaningfulLabel(it), depth = 2) },
                    2, cap = 24
                )
            )
        }
        return MtBranch(mtClean(c.title), body, srcOf(c, body), subs, confidence = confidenceOf(c))
    }

    val branches = comps.take(8).map { complicationBranch(it) }.toMutableList()
    val more = comps.drop(8)
    if (more.isNotEmpty()) {
        branches += MtBranch(
            "More complications", "", "",
            cleanBranches(
                "More complications", "",
                more.map { complicationBranch(it) }, 1, cap = 24
            )
        )
    }
    out.add(
        MtStage(
            "cmp", "Complications", "Complications & escalation",
            ph.timingLabel, branches
        )
    )
}

internal fun MtBuildCtx.stageRecovery(out: MutableList<MtStage>) {
    val ph = phase("follow") ?: return
    val steps = descendants(ph).filter { it.kind == "step" }
    if (steps.isEmpty()) return
    val groups = linkedMapOf<String, MutableList<PathStep>>()
    steps.forEach { s ->
        val title = s.title.lowercase()
        val text = (s.title + " " + s.detail).lowercase()
        val group = when {
            title.contains("discharge") -> "Discharge"
            Regex("recovery|convalescence|return to").containsMatchIn(title) -> "Recovery"
            s.title.startsWith("Prognosis", true) ||
                Regex("prognosis|survival|outcome").containsMatchIn(title) -> "Prognosis"
            Regex("safety.net|return if|seek (help|care)|warning sign")
                .containsMatchIn(text) -> "Safety-net"
            Regex("prevent recurrence|prophylaxis|vaccin").containsMatchIn(text) ->
                "Prevent recurrence"
            Regex("monitor|review interval|screening|surveillance").containsMatchIn(text) ->
                "Monitoring"
            else -> "Follow-up"
        }
        groups.getOrPut(group) { mutableListOf() }.add(s)
    }
    val order = listOf(
        "Recovery", "Discharge", "Prognosis", "Monitoring",
        "Prevent recurrence", "Safety-net", "Follow-up"
    )
    val branches = order.mapNotNull { name ->
        groups[name]?.let {
            groupBranch(name, it, labelOf = { s -> meaningfulLabel(s) }, cap = 24)
        }
    }
    if (branches.isNotEmpty()) {
        val title = if (groups.containsKey("Discharge") || groups.containsKey("Recovery")) {
            "Recovery, discharge & follow-up"
        } else {
            "Recovery & follow-up"
        }
        out.add(
            MtStage(
                "exp", "Recovery & follow-up", title, ph.timingLabel, branches
            )
        )
    }
}

// The user's own steps live in paths.db (model.local). Local rows share the shipped
// id space, so they are never merged into the shipped tree or its id-keyed maps;
// they keep their own stage, built only from each step's own fields.
internal fun MtBuildCtx.stageLocal(out: MutableList<MtStage>) {
    if (localAll.isEmpty()) return
    val branches = localRoots.map { r -> localBranch(r, localKids) }
    val time = localRoots.firstOrNull()?.timingLabel.orEmpty()
    out.add(MtStage("exp", "Your path", "Your path", time, branches))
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
