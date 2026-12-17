package com.pathogenguide.app

import org.json.JSONObject

/**
 * Specialty-based Explore (v60 Phase 4): the pure, Android-free model behind the specialty
 * navigation. Taxonomy is data, not code — the tree (specialties, branches, order, the frozen
 * obstetrics list, the to-build branches) comes from `specialty_taxonomy.json` in the app
 * assets; this file only turns that data into the navigation the UI renders, derives the
 * adult/paediatric/shared split from the age facets, and owns the small display rules
 * (age-tag labels, specialty glyphs).
 *
 * No Android types are used here (other than org.json for the one asset parse), so the rules
 * are covered by plain JVM tests. The database side lives in [KnowledgeDb]: BrowseSpec
 * carries `specialty` / `subspecialty` (facet kinds read through `v_facet_resolved`, the
 * merged facet surface — the overlay layer is invisible to the plain `facet` view) and
 * `ageGroup`, which is derived from the kind='age' facets.
 */
internal enum class AgeGroup {
    ADULT_ONLY, PAEDIATRIC_ONLY, SHARED;

    /** The id used in the database age-group derivation and in the demo spec. */
    val id: String
        get() = when (this) {
            ADULT_ONLY -> "adult-only"
            PAEDIATRIC_ONLY -> "paediatric-only"
            SHARED -> "shared"
        }

    /** Display label, as approved in the demo: "Adult only" / "Paediatric only" / "Shared". */
    val label: String
        get() = when (this) {
            ADULT_ONLY -> "Adult only"
            PAEDIATRIC_ONLY -> "Paediatric only"
            SHARED -> "Shared"
        }
}

/** The three age groups in display order: adult-only, paediatric-only, shared. */
internal val AGE_GROUPS_IN_ORDER = listOf(AgeGroup.ADULT_ONLY, AgeGroup.PAEDIATRIC_ONLY, AgeGroup.SHARED)

/**
 * Derives the age group from an entity's kind='age' facet values. The shipped database only
 * carries `Adult` and `Paediatric` values; any other value (e.g. a future `Child` facet) is
 * treated as paediatric, so an entity is never left without a group. An entity with no age
 * facet at all cannot be placed — callers treat a null as "show under Shared" only as a last
 * resort; the build guarantees every condition has an age facet, so this should not happen.
 */
internal fun ageGroupFromAgeValues(values: Collection<String>): AgeGroup? {
    val hasAdult = values.any { it.equals("Adult", ignoreCase = true) }
    val hasPaediatric = values.any {
        it.equals("Paediatric", ignoreCase = true) ||
            it.equals("Child", ignoreCase = true) ||
            it.equals("Neonate", ignoreCase = true)
    }
    return when {
        hasAdult && hasPaediatric -> AgeGroup.SHARED
        hasAdult -> AgeGroup.ADULT_ONLY
        hasPaediatric -> AgeGroup.PAEDIATRIC_ONLY
        else -> null
    }
}

/**
 * Derives the age group from the `tags` column of a browse row ("Adult", "Paediatric",
 * "Adult · Paediatric"). The tags column is built from the same age facets, so this agrees
 * with [ageGroupFromAgeValues]; it exists so the UI can group rows it already holds without
 * another query.
 */
internal fun ageGroupFromTags(tags: String): AgeGroup? {
    val parts = tags.split("·").map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.isEmpty()) return null
    return ageGroupFromAgeValues(parts)
}

/** One sub-specialty (branch) of the taxonomy: live branches list topics, to-build ones do not. */
internal data class Subspecialty(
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
internal data class Specialty(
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
internal data class SpecialtyTaxonomy(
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
 * The glyph drawn on a specialty / branch button. The app's visual language is font glyphs
 * (see the tab bar: "✚" for Tools); these are the same kind of single-glyph marks, kept in
 * data so a new specialty never needs a code change to get a sensible mark. Unknown ids
 * fall back to a neutral diamond.
 */
internal fun specialtyGlyph(specialtyId: String): String = when (specialtyId) {
    "internal-medicine" -> "⚕"
    "paediatrics" -> "☺"
    "surgery" -> "✂"
    "obstetrics-gynaecology" -> "♀"
    "dermatology" -> "✿"
    "psychiatry" -> "♥"
    "emergency-medicine" -> "⚡"
    else -> "◆"
}

/** Glyph for a branch button: the parent specialty's glyph (as in the approved demo). */
internal fun branchGlyph(taxonomy: SpecialtyTaxonomy, subspecialtyId: String): String {
    val parent = taxonomy.parentSpecialtyOf(subspecialtyId)
    // Standalone branches (the cross-cutting group) carry their own glyph: the
    // cross-cutting group itself has no glyph, so the parent's mark would be the
    // neutral diamond instead of the branch's own mark.
    if (parent != null && parent.id != SpecialtyTaxonomy.CROSS_CUTTING_ID) return specialtyGlyph(parent.id)
    return specialtyGlyph(subspecialtyId)
}

/**
 * Splits already-loaded branch rows into the three age lists, in display order. A row whose
 * age group cannot be derived (no age tag — the build guarantees this does not happen) is
 * placed under Shared so it is never dropped silently. Within each group the input order is
 * kept: callers load each group Suggested-first, so Suggested stays first inside its group.
 */
internal fun splitRowsByAgeGroup(rows: List<KnowledgeDb.Row>): Map<AgeGroup, List<KnowledgeDb.Row>> {
    val out = LinkedHashMap<AgeGroup, MutableList<KnowledgeDb.Row>>()
    AGE_GROUPS_IN_ORDER.forEach { out[it] = ArrayList() }
    for (row in rows) {
        val group = ageGroupFromTags(row.tags) ?: AgeGroup.SHARED
        out.getValue(group).add(row)
    }
    return out
}
