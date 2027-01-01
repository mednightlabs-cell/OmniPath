package com.omnipath.app.data

import com.omnipath.app.core.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.json.JSONObject

/**
 * Specialty-based Explore (v60 Phase 4): the pure, Android-free model behind the specialty
 * navigation. Taxonomy is data, not code — the tree (specialties, branches, order, the frozen
 * obstetrics list, the to-build branches) comes from `specialty_taxonomy.json` in the app
 * assets; this file only turns that data into the navigation the UI renders, derives the
 * adult/paediatric split from the age facets, and owns the small display rules
 * (age-tag labels).
 *
 * No Android types are used here (other than org.json for the one asset parse), so the rules
 * are covered by plain JVM tests. The database side lives in [KnowledgeDb]: BrowseSpec
 * carries `specialty` / `subspecialty` (facet kinds read through `v_facet_resolved`, the
 * merged facet surface — the overlay layer is invisible to the plain `facet` view) and
 * `ageGroup`, which is derived from the kind='age' facets.
 */
/**
 * The two age groups after the v60 paediatric split: every entity carries exactly one
 * kind='age' facet, 'Adult' XOR 'Paediatric'. There is no Shared group any more — the
 * split twins a former shared entity into an adult twin (bare id) and a paediatric twin.
 */
enum class AgeGroup {
    ADULT_ONLY, PAEDIATRIC_ONLY;

    /** The id used in the database age-group derivation and in the demo spec. */
    val id: String
        get() = when (this) {
            ADULT_ONLY -> "adult-only"
            PAEDIATRIC_ONLY -> "paediatric-only"
        }

    /** Display label, as approved in the demo: "Adult only" / "Paediatric only". */
    val label: String
        get() = when (this) {
            ADULT_ONLY -> "Adult only"
            PAEDIATRIC_ONLY -> "Paediatric only"
        }
}

/** The two age groups in display order: adult-only, paediatric-only. */
internal val AGE_GROUPS_IN_ORDER = listOf(AgeGroup.ADULT_ONLY, AgeGroup.PAEDIATRIC_ONLY)

/**
 * Derives the age group from an entity's kind='age' facet values. The split database
 * carries exactly one value per entity (`Adult` or `Paediatric`); any other value (e.g.
 * a future `Child` facet) is treated as paediatric, so an entity is never left without
 * a group. Both values at once cannot happen after the split — the build asserts a
 * single age facet per entity — so if it ever does, the Adult branch wins
 * deterministically and the build failure that let it through must be filed; do not
 * invent a third bucket. An entity with no age facet at all cannot be placed — callers
 * treat a null as a data bug (see [splitRowsByAgeGroup]); the build guarantees every
 * condition has an age facet, so this should not happen.
 */
internal fun ageGroupFromAgeValues(values: Collection<String>): AgeGroup? {
    val hasAdult = values.any { it.equals("Adult", ignoreCase = true) }
    val hasPaediatric = values.any {
        it.equals("Paediatric", ignoreCase = true) ||
            it.equals("Child", ignoreCase = true) ||
            it.equals("Neonate", ignoreCase = true)
    }
    return when {
        hasAdult -> AgeGroup.ADULT_ONLY
        hasPaediatric -> AgeGroup.PAEDIATRIC_ONLY
        else -> null
    }
}

/**
 * Derives the age group from the `tags` column of a browse row ("Adult" or "Paediatric").
 * The tags column is built by the loader from the same kind='age' facets, so this agrees
 * with [ageGroupFromAgeValues]; it exists so the UI can group rows it already holds without
 * another query. It reads facet values, never the entity id — a paediatric-only entity
 * keeps a bare id, and only the twin carries the `-paediatric` suffix.
 */
internal fun ageGroupFromTags(tags: String): AgeGroup? {
    val parts = tags.split("·").map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.isEmpty()) return null
    return ageGroupFromAgeValues(parts)
}

/** One sub-specialty (branch) of the taxonomy: live branches list topics, to-build ones do not. */
data class Subspecialty(
    val id: String,
    val label: String,
    val ord: Int,
    /** Systems filed under this branch (the v60 branches carry their own system id). */
    val systems: List<String>,
    /** True when this branch is in `missing_subspecialties`: "coming in a later update". */
    val toBuild: Boolean = false,
    /** The frozen entity list, only present on the Obstetrics branch. */
    val frozenEntities: List<String> = emptyList()
)

/** One top-level specialty of the taxonomy. */
data class Specialty(
    val id: String,
    val label: String,
    val ord: Int,
    val subspecialties: List<Subspecialty>
)

/**
 * The parsed specialty taxonomy: the four specialties plus the cross-cutting group whose
 * branches render as standalone cards. The parse is deliberately tolerant: unknown fields
 * are ignored, a missing or malformed asset yields an empty taxonomy (the UI then explains
 * that specialty navigation is unavailable instead of crashing), and `ord` falls back to
 * file order.
 */
data class SpecialtyTaxonomy(
    val specialties: List<Specialty>,
    /** Branches with no topics yet, keyed by the specialty they belong to. */
    val toBuildBySpecialty: Map<String, List<Subspecialty>>,
    val version: Int = 1
) {
    /** The four specialties, in taxonomy order (cross-cutting last — its branches are standalone). */
    val mainSpecialties: List<Specialty>
        get() = specialties.filter { it.id != CROSS_CUTTING_ID }.sortedBy { it.ord }

    /** The standalone cards: Dermatology, Psychiatry, Emergency Medicine (+ Child Psychiatry to-build). */
    val standalone: List<Subspecialty>
        get() = specialties.firstOrNull { it.id == CROSS_CUTTING_ID }?.subspecialties.orEmpty()

    /** To-build branches of one specialty, in taxonomy order. */
    fun toBuildFor(specialtyId: String): List<Subspecialty> =
        toBuildBySpecialty[specialtyId].orEmpty()

    /** Every live branch of a specialty, in taxonomy order. */
    fun branchesOf(specialtyId: String): List<Subspecialty> =
        specialties.firstOrNull { it.id == specialtyId }?.subspecialties.orEmpty()

    fun specialty(id: String): Specialty? = specialties.firstOrNull { it.id == id }

    fun subspecialty(id: String): Subspecialty? =
        specialties.flatMap { it.subspecialties }.firstOrNull { it.id == id }

    /** The specialty a branch belongs to, or null for a standalone / to-build branch. */
    fun parentSpecialtyOf(subspecialtyId: String): Specialty? =
        specialties.firstOrNull { spec -> spec.subspecialties.any { it.id == subspecialtyId } }

    /** True when the branch is to-build (live branches are never in the missing list). */
    fun isToBuild(subspecialtyId: String): Boolean =
        toBuildBySpecialty.values.flatten().any { it.id == subspecialtyId }

    /** The frozen obstetrics entity list (28 ids), empty when the taxonomy carries none. */
    val frozenObstetrics: List<String>
        get() = subspecialty(OBSTETRICS_ID)?.frozenEntities.orEmpty()

    companion object {
        const val CROSS_CUTTING_ID = "cross-cutting"
        const val OBSTETRICS_ID = "obstetrics"
        const val PAEDIATRICS_ID = "paediatrics"
        const val EMERGENCY_MEDICINE_ID = "emergency-medicine"
        const val EMERGENCY_SURGERY_ID = "emergency-surgery"

        /** An empty taxonomy: renders no specialty navigation. */
        fun empty() = SpecialtyTaxonomy(emptyList(), emptyMap())

        /**
         * Parses the `specialty_taxonomy.json` asset. `missing_subspecialties` become
         * to-build branches of their parent specialty; a branch listed both as live and as
         * missing is treated as live (the missing entry is ignored).
         */
        fun fromJsonObject(json: JSONObject): SpecialtyTaxonomy {
            val liveIds = HashSet<String>()
            val specialties = ArrayList<Specialty>()
            val specArray = json.optJSONArray("specialties") ?: return empty()
            for (i in 0 until specArray.length()) {
                val specObj = specArray.optJSONObject(i) ?: continue
                val subs = ArrayList<Subspecialty>()
                val subArray = specObj.optJSONArray("subspecialties")
                if (subArray != null) {
                    for (j in 0 until subArray.length()) {
                        val subObj = subArray.optJSONObject(j) ?: continue
                        val id = subObj.optString("id").trim()
                        if (id.isEmpty()) continue
                        liveIds.add(id)
                        val systems = ArrayList<String>()
                        val sysArray = subObj.optJSONArray("systems")
                        if (sysArray != null) for (k in 0 until sysArray.length()) {
                            sysArray.optString(k).takeIf { it.isNotBlank() }?.let { systems.add(it) }
                        }
                        val frozen = ArrayList<String>()
                        val entArray = subObj.optJSONArray("entities")
                        if (entArray != null) for (k in 0 until entArray.length()) {
                            entArray.optString(k).takeIf { it.isNotBlank() }?.let { frozen.add(it) }
                        }
                        subs.add(
                            Subspecialty(
                                id = id,
                                label = subObj.optString("label").ifBlank { id },
                                ord = if (subObj.has("ord")) subObj.optInt("ord", j + 1) else j + 1,
                                systems = systems,
                                frozenEntities = frozen
                            )
                        )
                    }
                }
                val id = specObj.optString("id").trim()
                if (id.isEmpty()) continue
                specialties.add(
                    Specialty(
                        id = id,
                        label = specObj.optString("label").ifBlank { id },
                        ord = if (specObj.has("ord")) specObj.optInt("ord", i + 1) else i + 1,
                        subspecialties = subs.sortedBy { it.ord }
                    )
                )
            }
            val toBuild = LinkedHashMap<String, MutableList<Subspecialty>>()
            val missingArray = json.optJSONArray("missing_subspecialties")
            if (missingArray != null) {
                for (i in 0 until missingArray.length()) {
                    val item = missingArray.optJSONObject(i) ?: continue
                    val id = item.optString("id").trim()
                    val parent = item.optString("specialty").trim()
                    if (id.isEmpty() || parent.isEmpty() || id in liveIds) continue
                    toBuild.getOrPut(parent) { ArrayList() }.add(
                        Subspecialty(
                            id = id,
                            label = item.optString("label").ifBlank { id },
                            ord = Int.MAX_VALUE,
                            systems = emptyList(),
                            toBuild = true
                        )
                    )
                }
            }
            return SpecialtyTaxonomy(
                specialties = specialties.sortedBy { it.ord },
                toBuildBySpecialty = toBuild,
                version = json.optInt("version", 1)
            )
        }
    }
}

/**
 * Splits already-loaded branch rows into the two age lists, in display order. A row whose
 * age group cannot be derived (no age tag) is a data bug — the build asserts exactly one
 * age facet per entity — so it is logged and placed under Adult only so it is never
 * dropped silently; do not invent a third bucket. Within each group the input order is
 * kept: callers load each group Suggested-first, so Suggested stays first inside its group.
 * This file stays Android-free for plain JVM tests, so the warning goes to stderr rather
 * than android.util.Log.
 */
internal fun splitRowsByAgeGroup(rows: List<KnowledgeDb.Row>): Map<AgeGroup, List<KnowledgeDb.Row>> {
    val out = LinkedHashMap<AgeGroup, MutableList<KnowledgeDb.Row>>()
    AGE_GROUPS_IN_ORDER.forEach { out[it] = ArrayList() }
    for (row in rows) {
        val group = ageGroupFromTags(row.tags) ?: run {
            System.err.println(
                "[SpecialtyExplore] row ${row.id} has no age facet; " +
                    "placing under Adult only — the build must assert one age facet per entity"
            )
            AgeGroup.ADULT_ONLY
        }
        out.getValue(group).add(row)
    }
    return out
}

/**
 * One specialty a topic belongs to (v61 6C task 20): a branch (subspecialty) resolved
 * against the taxonomy, or a specialty with no branch facet. Ids are the facet values
 * stored in the database; labels come from the taxonomy, never invented. A facet value
 * the taxonomy does not know keeps a prettified form of its own id as the label and a
 * null specialty, so membership is shown as stored instead of silently dropped; the
 * build validates facet values against the taxonomy, so that path is a data-bug guard.
 */
data class SpecialtyMembership(
    val specialtyId: String?,
    val specialtyLabel: String?,
    val subspecialtyId: String?,
    val subspecialtyLabel: String?,
    /** True when the branch is to-build (no topics yet): browsing it shows the coming-soon list. */
    val toBuild: Boolean = false
) {
    /** Chip text: "Internal Medicine › Cardiology"; a standalone branch stands alone. */
    val chipLabel: String
        get() = when {
            subspecialtyLabel == null -> specialtyLabel.orEmpty()
            specialtyId == null || specialtyId == SpecialtyTaxonomy.CROSS_CUTTING_ID ->
                subspecialtyLabel
            else -> "$specialtyLabel › $subspecialtyLabel"
        }

    /** Heading for this membership's sibling topics. */
    val siblingLabel: String
        get() = subspecialtyLabel ?: specialtyLabel.orEmpty()
}

/** Sibling topics of one membership: same branch/specialty, self excluded, capped. */
data class SiblingGroup(
    val membership: SpecialtyMembership,
    val topics: List<KnowledgeDb.Row>,
    /** Total sibling topics in the branch (before the cap), for the browse-all label. */
    val total: Int
)

/** Topics shown per sibling group before the browse-all jump takes over. */
internal const val SIBLING_TOPICS_PER_GROUP = 12

/** Sibling groups shown on one detail page (a topic in more branches keeps its chips). */
internal const val SIBLING_GROUPS_MAX = 4

private fun prettifyFacetId(id: String): String =
    id.replace('-', ' ').replaceFirstChar { it.uppercase() }

/**
 * Resolves an entity's stored specialty/subspecialty facet values into displayable
 * memberships, in taxonomy order (specialty order, then branch order; values the
 * taxonomy does not know sort last, alphabetically). Each branch facet becomes one
 * membership under its taxonomy parent (to-build branches included); a specialty facet
 * with no branch under it becomes a specialty-only membership. Duplicates collapse.
 * Pure presentation of stored membership — no clinical content is derived or claimed.
 */
internal fun resolveSpecialtyMemberships(
    taxonomy: SpecialtyTaxonomy,
    specialtyIds: Collection<String>,
    subspecialtyIds: Collection<String>
): List<SpecialtyMembership> {
    val specialtyOrd = taxonomy.specialties.associate { it.id to it.ord }
    val branchOrd = taxonomy.specialties.flatMap { it.subspecialties }
        .associate { it.id to it.ord }
    val toBuildParent = HashMap<String, String>()
    taxonomy.toBuildBySpecialty.forEach { (parent, subs) ->
        subs.forEach { toBuildParent[it.id] = parent }
    }
    val out = ArrayList<SpecialtyMembership>()
    val coveredSpecialties = HashSet<String>()
    for (subId in subspecialtyIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()) {
        val live = taxonomy.subspecialty(subId)
        val parent = taxonomy.parentSpecialtyOf(subId)
        val toBuildSpecialtyId = toBuildParent[subId]
        when {
            live != null && parent != null -> {
                coveredSpecialties.add(parent.id)
                out.add(
                    SpecialtyMembership(
                        specialtyId = parent.id,
                        specialtyLabel = parent.label,
                        subspecialtyId = live.id,
                        subspecialtyLabel = live.label
                    )
                )
            }
            toBuildSpecialtyId != null -> {
                coveredSpecialties.add(toBuildSpecialtyId)
                val label = taxonomy.toBuildBySpecialty[toBuildSpecialtyId]
                    ?.firstOrNull { it.id == subId }?.label ?: prettifyFacetId(subId)
                out.add(
                    SpecialtyMembership(
                        specialtyId = toBuildSpecialtyId,
                        specialtyLabel = taxonomy.specialty(toBuildSpecialtyId)?.label
                            ?: prettifyFacetId(toBuildSpecialtyId),
                        subspecialtyId = subId,
                        subspecialtyLabel = label,
                        toBuild = true
                    )
                )
            }
            else -> out.add(
                SpecialtyMembership(
                    specialtyId = null,
                    specialtyLabel = null,
                    subspecialtyId = subId,
                    subspecialtyLabel = prettifyFacetId(subId)
                )
            )
        }
    }
    for (specId in specialtyIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()) {
        if (specId in coveredSpecialties) continue
        out.add(
            SpecialtyMembership(
                specialtyId = specId,
                specialtyLabel = taxonomy.specialty(specId)?.label ?: prettifyFacetId(specId),
                subspecialtyId = null,
                subspecialtyLabel = null
            )
        )
    }
    return out.distinct().sortedWith(
        compareBy<SpecialtyMembership> { specialtyOrd[it.specialtyId] ?: Int.MAX_VALUE }
            .thenBy { branchOrd[it.subspecialtyId] ?: Int.MAX_VALUE }
            .thenBy { it.chipLabel.lowercase() }
    )
}

/**
 * Turns per-membership browse results into sibling groups: the topic itself is
 * excluded, a topic already shown under an earlier membership is not repeated, and
 * each group is capped at [capPerGroup]. Input order is kept (callers browse A–Z),
 * so the result is deterministic. Groups left empty are dropped; [SiblingGroup.total]
 * keeps the branch's full sibling count for the browse-all label.
 */
internal fun siblingGroups(
    selfId: String,
    candidates: List<Pair<SpecialtyMembership, Pair<List<KnowledgeDb.Row>, Int>>>,
    capPerGroup: Int = SIBLING_TOPICS_PER_GROUP,
    maxGroups: Int = SIBLING_GROUPS_MAX
): List<SiblingGroup> {
    val seen = HashSet<String>()
    seen.add(selfId)
    val out = ArrayList<SiblingGroup>()
    for ((membership, rowsAndTotal) in candidates) {
        if (out.size >= maxGroups) break
        val (rows, totalWithSelf) = rowsAndTotal
        val topics = rows.filter { seen.add(it.id) }.take(capPerGroup)
        if (topics.isEmpty()) continue
        // Candidates are browsed by the topic's own membership, so the browse total
        // counts the topic itself; siblings are everyone else in the branch.
        val total = (totalWithSelf - 1).coerceAtLeast(topics.size)
        out.add(SiblingGroup(membership, topics, total))
    }
    return out
}
