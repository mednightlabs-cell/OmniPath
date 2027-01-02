package com.omnipath.app.features

import java.text.Normalizer

/**
 * Section 6C task 23 — search inside the loaded mind map and jump to a node.
 *
 * The Omni path tab's search bar only finds a condition to load; once a map is
 * drawn there was no way to find a node inside it. This is the pure half:
 * matching over the already-derived [MtStage] tree (which is built from the
 * gated care-path model) plus the open-set change that reveals a hit. The
 * view layer (MindTreeView.kt) owns the dialog, highlight and scrolling.
 *
 * Node keys match the renderer's refs exactly: "root", "blk<i>" for a block,
 * "<i>:<j>" for a branch and "<parent>s<m>" for each sub-branch level, so a
 * hit can be revealed/highlighted without a second identity scheme.
 *
 * Gate: label/body text is passed through
 * [suppressUnsignedKrabbeVaccineWarning] before matching, on top of the model
 * gate, so suppressed text is never findable through map search either.
 * Everything searched here is needs-review content, as drawn.
 */

/** One findable node: its renderer [key], display [label] and breadcrumb [path]. */
internal data class MtSearchHit(
    val key: String,
    val label: String,
    /** Breadcrumb labels from block down to (excluding) this node. */
    val path: List<String>,
    val stageIdx: Int,
    /** Ancestor keys root-first, excluding this node; revealed on jump. */
    val ancestors: List<String>,
    /** 0 label prefix, 1 label contains, 2 body contains — lower ranks first. */
    val rank: Int
)

/** Most hits shown for one query; the map is one condition, so this is generous. */
internal const val MT_SEARCH_MAX_HITS = 30

private val MT_LINK_MARKUP = Regex("⟦[^|⟧]*\\|([^⟧]*)⟧")
private val MT_DIACRITICS = Regex("\\p{Mn}+")

/** Plain searchable text: link markup reduced to its label, review braces dropped. */
internal fun mtSearchPlainText(raw: String): String =
    MT_LINK_MARKUP.replace(raw) { it.groupValues[1] }
        .replace("{{", "").replace("}}", "")

/** Case/diacritic-insensitive normal form with collapsed whitespace. */
internal fun mtSearchNorm(raw: String): String =
    MT_DIACRITICS.replace(Normalizer.normalize(raw, Normalizer.Form.NFD), "")
        .lowercase()
        .replace(Regex("\\s+"), " ")
        .trim()

/**
 * Finds nodes in [stages] whose label or body contains [query]
 * (case/diacritic-insensitive). Blocks match on title/type label, branches on
 * label/body. Queries under 2 characters match nothing. Label matches rank
 * before body-only matches; document order is kept inside a rank.
 */
internal fun mtSearchStages(
    entityId: String,
    stages: List<MtStage>,
    query: String,
    maxHits: Int = MT_SEARCH_MAX_HITS
): List<MtSearchHit> {
    val q = mtSearchNorm(query)
    if (q.length < 2 || maxHits <= 0) return emptyList()
    val hits = mutableListOf<MtSearchHit>()

    fun rankOf(label: String, body: String): Int? {
        val l = mtSearchNorm(mtSearchPlainText(
            suppressUnsignedKrabbeVaccineWarning(entityId, label)))
        if (l.startsWith(q)) return 0
        if (l.contains(q)) return 1
        val b = mtSearchNorm(mtSearchPlainText(
            suppressUnsignedKrabbeVaccineWarning(entityId, body)))
        return if (b.contains(q)) 2 else null
    }

    fun walkBranch(
        b: MtBranch, key: String, stageIdx: Int,
        path: List<String>, ancestors: List<String>
    ) {
        rankOf(b.label, b.body)?.let { rank ->
            hits += MtSearchHit(
                key, mtSearchPlainText(
                    suppressUnsignedKrabbeVaccineWarning(entityId, b.label)).trim(),
                path, stageIdx, ancestors, rank
            )
        }
        b.subs.forEachIndexed { m, sb ->
            walkBranch(sb, key + "s" + m, stageIdx, path + b.label, ancestors + key)
        }
    }

    stages.forEachIndexed { i, s ->
        rankOf(s.title, s.typeLabel)?.let { rank ->
            hits += MtSearchHit("blk$i", s.title, emptyList(), i, listOf("root"), rank)
        }
        s.branches.forEachIndexed { j, b ->
            walkBranch(b, "$i:$j", i, listOf(s.title), listOf("root", "blk$i"))
        }
    }
    return hits.sortedBy { it.rank }.take(maxHits)
}

/**
 * Reveals [hit] in the shared open-set: every ancestor shows its daughters
 * (and its detail), and the hit itself shows its detail. The hit's own
 * daughters flag is left as-is, so jumping to a branch does not force its
 * whole subtree open. Nothing is primed, so the next tap follows the normal
 * cycle from the revealed state.
 */
internal fun mtRevealHit(open: MutableSet<String>, hit: MtSearchHit) {
    for (key in hit.ancestors) {
        val f = mtFlagsOf(open, key)
        mtSetFlags(open, key, f.copy(detail = true, daughters = true, primed = false))
    }
    val f = mtFlagsOf(open, hit.key)
    mtSetFlags(open, hit.key, f.copy(detail = true, primed = false))
}
