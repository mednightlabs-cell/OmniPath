package com.omnipath.app.features

import com.omnipath.app.data.KnowledgeDb
import java.util.Locale

/**
 * Related-topic See-also hub (v61 6C task 22): the pure aggregation behind the
 * entity page's "See also" card.
 *
 * Before this, mention links were scattered: conditions labelled MENTIONS
 * "See also", organisms/drugs labelled it "Mentions", drug classes never
 * loaded MENTIONS at all, and a topic linked in both directions appeared
 * twice (once under each relation). The hub aggregates the two mention
 * relations for every entity type into one deduped list grouped by topic
 * type, while the structured relations stay in the Connections card.
 *
 * Navigation only: every topic here is an existing stored link to an existing
 * needs-review record. No relatedness or clinical claim is added.
 */

/** Topics shown per type group before the reader expands the hub. */
internal const val SEE_ALSO_PER_GROUP = 24

/** One deduped See-also topic, with the direction(s) it was linked in. */
internal data class SeeAlsoTopic(
    val related: KnowledgeDb.Related,
    /** "See also" (this page mentions it) and/or "Mentioned in" (it mentions this page). */
    val relations: List<String>
)

/** See-also topics of one entity type, capped for display with the full unique total kept. */
internal data class SeeAlsoGroup(
    val type: String,
    val label: String,
    val topics: List<SeeAlsoTopic>,
    val total: Int
)

private fun seeAlsoTypeLabel(type: String): String = when (type) {
    "CON" -> "Conditions"
    "DRG" -> "Drugs"
    "CLS" -> "Drug classes"
    "ORG" -> "Organisms"
    else -> "Other topics"
}

private fun seeAlsoTypeRank(type: String): Int = when (type) {
    "CON" -> 0
    "DRG" -> 1
    "CLS" -> 2
    "ORG" -> 3
    else -> 4
}

/** Documented links outrank plain text mentions, as in KnowledgeDb.related ordering. */
private fun seeAlsoHowRank(how: String): Int = when (how) {
    "structured" -> 0
    "indication" -> 1
    else -> 2
}

/**
 * Aggregate [mentions] (MENTIONS) and [mentionedIn] (MENTIONED_IN) into the hub:
 * deduped by entity id (strongest link style kept, both directions recorded),
 * self and [excludeIds] removed (the twin counterpart and specialty siblings
 * already have their own links on the page), grouped by topic type in a fixed
 * order, each group sorted documented-first then A–Z and capped at
 * [capPerGroup] with the unique total preserved.
 */
internal fun seeAlsoHubGroups(
    selfId: String,
    excludeIds: Set<String>,
    mentions: List<KnowledgeDb.Related>,
    mentionedIn: List<KnowledgeDb.Related>,
    capPerGroup: Int = SEE_ALSO_PER_GROUP
): List<SeeAlsoGroup> {
    val byId = LinkedHashMap<String, SeeAlsoTopic>()
    fun addAll(rows: List<KnowledgeDb.Related>, relationLabel: String) {
        rows.forEach { row ->
            if (row.id.isBlank() || row.name.isBlank()) return@forEach
            if (row.id == selfId || row.id in excludeIds) return@forEach
            val existing = byId[row.id]
            if (existing == null) {
                byId[row.id] = SeeAlsoTopic(row, listOf(relationLabel))
            } else {
                val strongest =
                    if (seeAlsoHowRank(row.how) < seeAlsoHowRank(existing.related.how)) row
                    else existing.related
                val relations =
                    if (relationLabel in existing.relations) existing.relations
                    else existing.relations + relationLabel
                byId[row.id] = SeeAlsoTopic(strongest, relations)
            }
        }
    }
    addAll(mentions, "See also")
    addAll(mentionedIn, "Mentioned in")

    return byId.values
        .groupBy { it.related.type }
        .entries
        .sortedWith(compareBy({ seeAlsoTypeRank(it.key) }, { it.key }))
        .map { (type, topics) ->
            val sorted = topics.sortedWith(
                compareBy(
                    { seeAlsoHowRank(it.related.how) },
                    { it.related.name.lowercase(Locale.US) },
                    { it.related.id }
                )
            )
            SeeAlsoGroup(
                type = type,
                label = seeAlsoTypeLabel(type),
                topics = sorted.take(capPerGroup.coerceAtLeast(0)),
                total = sorted.size
            )
        }
        .filter { it.total > 0 }
}
