package com.omnipath.app.data

import com.omnipath.app.core.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import android.util.LruCache
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.text.Normalizer
import java.util.Locale
import java.util.zip.InflaterInputStream

/**
 * Shown in place of a section, profile or packed text that could not be decompressed. A corrupt or
 * truncated blob is a storage/install fault, not a logic error: the app degrades to a readable
 * notice rather than crashing in the middle of a clinical lookup.
 */
internal const val CONTENT_UNAVAILABLE =
    "Content unavailable. This entry could not be read from the offline database. " +
        "Reinstalling or updating the app restores it."

/**
 * Read-only access to the offline knowledge graph shipped as assets/knowledge.db
 * (organisms, conditions, drugs, drug classes + typed relations). Built by tools/build_v11.py from the
 * v7 intermediate that tools/build_knowledge.py produces from data-src/.
 *
 * Relations are read through the `link` view, which exposes both directions of every stored edge.
 * Section text is read from per-entity packs (see [TextPack]); care paths (path_* views) are read by the timeline layer. All queries are safe to
 * run on a background thread.
 */
class KnowledgeDb private constructor(private val db: SQLiteDatabase) : KnowledgeRepository {

    data class Entity(val id: String, val type: String, val name: String, val subtitle: String, val system: String, val summary: String)
    data class Perspective(val key: String, val label: String)
    data class Section(val perspective: String, val heading: String, val body: String)
    data class Related(val id: String, val name: String, val type: String, val how: String)
    data class Row(
        val id: String, val name: String, val type: String, val subtitle: String, val system: String,
        val summary: String = "", val tags: String = ""
    )
    data class Count(val id: String, val name: String, val n: Int)

    /**
     * What a list screen shows. Facet filters are AND across kinds and OR within a kind.
     * An empty [types] list means every entity type. With [deep], text also matches inside organism profiles
     * (organism_fts) instead of only names and aliases.
     */
    data class BrowseSpec(
        val types: List<String> = emptyList(),
        val text: String = "",
        val system: String? = null,
        val classId: String? = null,
        val filters: Map<String, Set<String>> = emptyMap(),
        val deep: Boolean = false,
        val entityIds: Set<String> = emptySet(),
        /** Exact entity IDs to rank first, in order (Suggested-first / Recently viewed).
         *  Applied in the query ORDER BY, before LIMIT/OFFSET paging. Empty = A–Z. */
        val sortIds: List<String> = emptyList(),
        /**
         * v60 specialty Explore: facet kind='specialty' / 'subspecialty' membership. These
         * facets live in the `specialty-v60` overlay layer, so they are read through
         * `v_facet_resolved` (the merged facet surface), not the plain `facet` view, which
         * only exposes the base `k_entity_facet` rows.
         */
        val specialty: String? = null,
        val subspecialty: String? = null,
        /**
         * v60 age split, derived from the kind='age' facets. After the paediatric split
         * every entity carries exactly one age facet: ADULT_ONLY = has Adult and not
         * Paediatric; PAEDIATRIC_ONLY = the reverse. One entity is in exactly one group,
         * so the two branch lists never overlap.
         */
        val ageGroup: AgeGroup? = null
    )

    private fun <T> query(sql: String, args: List<String> = emptyList(), read: (Cursor) -> T): List<T> {
        val out = mutableListOf<T>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) out.add(read(c))
        }
        return out
    }

    private fun str(c: Cursor, i: Int): String = if (c.isNull(i)) "" else c.getString(i)

    /** Text columns stored zlib-compressed (section bodies, organism profiles). */
    private fun inflate(blob: ByteArray): String = try {
        InflaterInputStream(ByteArrayInputStream(blob)).bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (e: IOException) {
        // ZipException (corrupt/truncated stream) and EOFException both land here.
        Log.e("KnowledgeDb", "inflate failed for a ${blob.size}-byte blob", e)
        CONTENT_UNAVAILABLE
    }

    private fun row(c: Cursor) = Row(str(c, 0), str(c, 1), str(c, 2), str(c, 3), str(c, 4), str(c, 5), str(c, 6))

    // ───────────── single entity ─────────────

    override fun entity(id: String): Entity? = query(
        "SELECT id, type, name, subtitle, system, summary FROM entity WHERE id = ?", listOf(id)
    ) { c -> Entity(str(c, 0), str(c, 1), str(c, 2), str(c, 3), str(c, 4), str(c, 5)) }.firstOrNull()

    /** Names for many entities in one query (care-path referenced entities). */
    override fun entityNames(ids: Collection<String>): Map<String, String> {
        val distinct = ids.distinct()
        if (distinct.isEmpty()) return emptyMap()
        return query(
            "SELECT id, name FROM entity WHERE id IN (${placeholders(distinct.size)})", distinct
        ) { c -> str(c, 0) to str(c, 1) }.toMap()
    }

    /**
     * Formulations sections for many drugs in two queries (section rows + packs),
     * instead of unpacking every section of every drug on a care path. Only the
     * headings [parseDrugFormulations] reads are returned, in source order.
     */
    override fun formulationSections(ids: Collection<String>): Map<String, List<Pair<String, String>>> {
        val distinct = ids.distinct()
        if (distinct.isEmpty()) return emptyMap()
        val packs = query(
            "SELECT entity_id, body, dict_id FROM section_pack WHERE entity_id IN (${placeholders(distinct.size)})",
            distinct
        ) { c -> Triple(str(c, 0), c.getBlob(1), c.getInt(2)) }
            .associate { (id, blob, dictId) -> id to TextPack.unpack(blob, dictionary(dictId)) }
        return query(
            "SELECT entity_id, heading, body, pack_idx FROM section " +
                "WHERE entity_id IN (${placeholders(distinct.size)}) AND heading LIKE 'Formulations%' " +
                "ORDER BY entity_id, perspective, ord",
            distinct
        ) { c ->
            val text = if (c.isNull(3)) inflate(c.getBlob(2))
                else packs[str(c, 0)]?.getOrElse(c.getInt(3)) { "" } ?: ""
            str(c, 0) to (str(c, 1) to text)
        }.groupBy({ it.first }, { it.second })
    }

    override fun perspectives(id: String): List<Perspective> = query(
        "SELECT key, label FROM perspective WHERE entity_id = ? ORDER BY ord", listOf(id)
    ) { c -> Perspective(str(c, 0), str(c, 1)) }

    override fun sections(id: String, perspective: String): List<Section> = loadSections(id, perspective)

    /** All sections of an entity, ordered by perspective and source order. */
    override fun allSections(id: String): List<Section> = loadSections(id, null)

    /**
     * The one place section text is read. Since schema v11 the text lives in one packed, dictionary-
     * compressed stream per entity (section_pack); a section row only carries its index into it.
     */
    private fun loadSections(id: String, perspective: String?): List<Section> {
        val sql = "SELECT perspective, heading, body, pack_idx FROM section WHERE entity_id = ?" +
            (if (perspective != null) " AND perspective = ?" else "") + " ORDER BY perspective, ord"
        val args = if (perspective != null) listOf(id, perspective) else listOf(id)
        val packed by lazy { packedTexts(id) }
        return query(sql, args) { c ->
            val text = if (c.isNull(3)) inflate(c.getBlob(2)) else packed.getOrElse(c.getInt(3)) { "" }
            Section(str(c, 0), str(c, 1), text)
        }
    }

    private val dictionaries = mutableMapOf<Int, ByteArray>()

    @Synchronized
    private fun dictionary(dictId: Int): ByteArray = dictionaries.getOrPut(dictId) {
        query("SELECT body FROM text_dict WHERE dict_id = ?", listOf(dictId.toString())) { c -> c.getBlob(0) }.first()
    }

    private fun packedTexts(id: String): List<String> =
        query("SELECT body, dict_id FROM section_pack WHERE entity_id = ?", listOf(id)) { c -> c.getBlob(0) to c.getInt(1) }
            .firstOrNull()?.let { (blob, dictId) -> TextPack.unpack(blob, dictionary(dictId)) } ?: emptyList()

    /**
     * Structured references packed for the end of a detail page. These are existing
     * source tags/locators only; no bibliographic detail is invented.
     */
    override fun entityReferences(id: String): List<String> {
        val refs = LinkedHashSet<String>()
        runCatching {
            query(
                "SELECT DISTINCT s.tag, s.title, s.edition, pr.locator FROM path_node_source pns " +
                    "JOIN source_locator_pair pr ON pr.pair_id = pns.pair_id " +
                    "JOIN path_node n ON n.node_id = pns.node_id JOIN care_path cp ON cp.path_id = n.path_id " +
                    "JOIN source s ON s.source_id = pr.source_id WHERE cp.condition_id = ? ORDER BY s.tag, pr.locator",
                listOf(id)
            ) { c -> listOf(str(c, 0), str(c, 1), str(c, 2), str(c, 3)) }
        }.getOrDefault(emptyList()).forEach { parts ->
            val label = parts.filter { it.isNotBlank() }.distinct().joinToString(" — ")
            if (label.isNotBlank()) refs.add(label)
        }
        runCatching {
            query(
                "SELECT DISTINCT source_tag FROM path_node_dose WHERE agent_ref = ? AND source_tag IS NOT NULL AND TRIM(source_tag) <> '' ORDER BY source_tag",
                listOf(id)
            ) { c -> str(c, 0) }
        }.getOrDefault(emptyList()).forEach { refs.add(it) }
        return refs.toList()
    }

    /** Severity and timing of a condition (facet kinds written from data-src/condition_profile.txt); empty for concepts. */
    override fun profile(id: String): Map<String, String> = query(
        "SELECT kind, value FROM facet WHERE entity_id = ? AND kind IN ('severity','onset','urgency','course','window')", listOf(id)
    ) { c -> str(c, 0) to str(c, 1) }.toMap()

    // ───────────── organism profiles ─────────────

    // Recently used profiles, so reopening a card or detail page does not inflate and parse the JSON again.
    // v40: android.util.LruCache — bounded, thread-safe, and self-documenting.
    private val docCache = LruCache<String, JSONObject>(DOC_CACHE_SIZE)

    /** The full profile of an organism by entity id ("ORG:…"), or null if unknown. */
    override fun organismDoc(entityId: String): JSONObject? = organismDocs(listOf(entityId))[entityId]

    /** Profiles for several organisms in one query. Ids that are not organisms are ignored. */
    override fun organismDocs(entityIds: List<String>): Map<String, JSONObject> {
        if (entityIds.isEmpty()) return emptyMap()
        val found = mutableMapOf<String, JSONObject>()
        val missing = mutableListOf<String>()
        entityIds.forEach { id -> docCache.get(id)?.let { found[id] = it } ?: missing.add(id) }
        if (missing.isNotEmpty()) {
            val loaded = query("SELECT entity_id, doc FROM organism_doc WHERE entity_id IN (${placeholders(missing.size)})", missing) { c ->
                str(c, 0) to runCatching { JSONObject(inflate(c.getBlob(1))) }.getOrElse { e ->
                    Log.e("KnowledgeDb", "organism_doc unreadable for ${str(c, 0)}", e)
                    JSONObject()
                }
            }
            loaded.forEach { (id, doc) -> docCache.put(id, doc); found[id] = doc }
        }
        return found
    }

    /** Relations present for an entity as (relation, count). */
    override fun relationCounts(id: String): Map<String, Int> =
        query("SELECT rel, COUNT(*) FROM link WHERE src = ? GROUP BY rel", listOf(id)) { c -> str(c, 0) to c.getInt(1) }.toMap()

    /** Linked entities for one relation. Structured/indication-based links sort before plain text mentions. */
    override fun related(id: String, rel: String, limit: Int): List<Related> = query(
        "SELECT e.id, e.name, e.type, x.how FROM link x JOIN entity e ON e.id = x.dst " +
            "WHERE x.src = ? AND x.rel = ? " +
            "ORDER BY CASE x.how WHEN 'structured' THEN 0 WHEN 'indication' THEN 1 ELSE 2 END, e.name_norm LIMIT $limit",
        listOf(id, rel)
    ) { c -> Related(str(c, 0), str(c, 1), str(c, 2), str(c, 3)) }

    /**
     * The kind='age' facet values of one entity, read from the base `facet` table.
     * After the paediatric split this is exactly one value, 'Adult' or 'Paediatric'.
     * Never infer age from the entity id: 550 paediatric-only entities keep bare ids
     * and only the paediatric twin carries the `-paediatric` suffix.
     */
    override fun ageFacetValues(id: String): List<String> = query(
        "SELECT value FROM facet WHERE entity_id = ? AND kind = 'age'", listOf(id)
    ) { c -> str(c, 0) }

    /**
     * The stored specialty membership of one entity (v61 6C task 20) as
     * (specialty ids, subspecialty ids), read through `v_facet_resolved` like the
     * Explore branch browse — those facets live in the `specialty-v60` overlay layer.
     * Values are taxonomy ids; labels are resolved against the taxonomy by
     * [resolveSpecialtyMemberships]. A database without the resolved view yields no
     * membership rather than failing the detail page (same guard as entityReferences).
     */
    override fun specialtyFacets(id: String): Pair<List<String>, List<String>> {
        val rows = runCatching {
            query(
                "SELECT kind, value FROM v_facet_resolved WHERE entity_id = ? " +
                    "AND kind IN ('specialty', 'subspecialty')",
                listOf(id)
            ) { c -> str(c, 0) to str(c, 1) }
        }.getOrDefault(emptyList())
        return rows.filter { it.first == "specialty" }.map { it.second }.distinct() to
            rows.filter { it.first == "subspecialty" }.map { it.second }.distinct()
    }

    /**
     * The adult/paediatric twin counterpart of a condition, read through the systematic
     * bidirectional twin MENTIONS edges the loader adds for every split pair (SPEC §2.3).
     * The twin is the MENTIONS-linked condition with the same name whose single age facet
     * is the opposite of this entity's — matched on name + facet, never on the id suffix.
     * Returns null for entities with no twin (adult-only / paediatric-only), for entities
     * with no readable age facet, and when the loader has not yet added the twin edges.
     * Edges the loader marked as counterpart links sort first; other same-name MENTIONS
     * targets only match when they also carry the opposite single age facet.
     */
    override fun counterpart(id: String): Related? {
        val age = ageFacetValues(id).firstOrNull() ?: return null
        val otherAge = if (age.equals("Paediatric", ignoreCase = true)) "Adult" else "Paediatric"
        return query(
            "SELECT e.id, e.name, e.type, x.how FROM link x JOIN entity e ON e.id = x.dst " +
                "WHERE x.src = ? AND x.rel = 'MENTIONS' AND e.type = 'CON' AND e.id <> ? " +
                "AND e.name_norm = (SELECT name_norm FROM entity WHERE id = ?) " +
                "AND EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value = ?) " +
                "AND NOT EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value <> ?) " +
                "ORDER BY CASE WHEN x.note LIKE '%counterpart%' THEN 0 ELSE 1 END, e.name_norm LIMIT 1",
            listOf(id, id, id, otherAge, otherAge)
        ) { c -> Related(str(c, 0), str(c, 1), str(c, 2), str(c, 3)) }.firstOrNull()
    }

    /**
     * Twin-expand a curated id set: each id plus its counterpart twin (when one
     * exists). Curated maps (e.g. EmergencyConditionMap) hardcode bare adult ids;
     * after the split the paediatric twin would otherwise vanish from the
     * Paediatric chip, because the age filter excludes the adult twin. The
     * caller's age filter keeps the right twin. System-derived id sets are
     * already complete (both twins carry the inherited system) and need no
     * expansion, but expanding them is a no-op, so this is safe to apply to a
     * merged set.
     */
    override fun expandTwins(ids: Set<String>): Set<String> {
        val out = ids.toMutableSet()
        for (id in ids) {
            counterpart(id)?.let { out.add(it.id) }
        }
        return out
    }

    /** Merged Emergency field ids for [age] (see mergedEmergencyConditionIds),
     * twin-expanded so the curated emergencies survive the age filter. */
    override fun emergencyIds(age: String, systemIds: Set<String>, subsystem: String?): Set<String> =
        expandTwins(mergedEmergencyConditionIds(age, systemIds, subsystem))

    // ───────────── v43: drug interaction reads ─────────────

    /** A linked entity reduced to the two fields the interaction surfaces need. */
    data class NamedRef(val id: String, val name: String)

    /** Measured interaction-data coverage, counted from the shipped database. */
    data class InteractionCoverage(
        val totalDrugs: Int,
        val withClassParent: Int,
        val withInteractionText: Int,
        val withContraindicationText: Int,
        val withMentionLink: Int
    )

    /** Class parents of a drug (MEMBER_OF → CLS), alphabetical. Empty for a drug with no class. */
    override fun classParents(drugId: String): List<NamedRef> = query(
        "SELECT DISTINCT e.id, e.name FROM link x JOIN entity e ON e.id = x.dst " +
            "WHERE x.src = ? AND x.rel = 'MEMBER_OF' AND e.type = 'CLS' ORDER BY e.name_norm",
        listOf(drugId)
    ) { c -> NamedRef(str(c, 0), str(c, 1)) }

    /** Batched class labels for drugs on a care path, used by the mind-tree caution safeguard. */
    override fun classLabels(drugIds: Collection<String>): Map<String, List<String>> {
        val ids = drugIds.distinct().take(500)
        if (ids.isEmpty()) return emptyMap()
        return query(
            "SELECT DISTINCT x.src, e.name FROM link x JOIN entity e ON e.id = x.dst " +
                "WHERE x.src IN (${placeholders(ids.size)}) AND x.rel = 'MEMBER_OF' AND e.type = 'CLS' " +
                "ORDER BY x.src, e.name_norm",
            ids
        ) { c -> str(c, 0) to str(c, 1) }.groupBy({ it.first }, { it.second })
    }

    /**
     * Drugs joined to this one by an INTERACTS_WITH edge. These are mention-derived links built from
     * interaction text, not severity-graded interaction records, and the UI must label them as such.
     */
    override fun mentionLinkedDrugs(drugId: String, limit: Int): List<NamedRef> = query(
        "SELECT DISTINCT e.id, e.name FROM link x JOIN entity e ON e.id = x.dst " +
            "WHERE x.src = ? AND x.rel = 'INTERACTS_WITH' AND e.type = 'DRG' ORDER BY e.name_norm LIMIT $limit",
        listOf(drugId)
    ) { c -> NamedRef(str(c, 0), str(c, 1)) }

    /** Normalised aliases of an entity, used to name-match it inside another entity's text. */
    override fun aliases(id: String, limit: Int): List<String> = query(
        "SELECT DISTINCT alias_norm FROM alias WHERE entity_id = ? LIMIT $limit", listOf(id)
    ) { c -> str(c, 0) }.filter { it.isNotBlank() }

    /**
     * Counted once per process. Section bodies live in section_pack, but `heading` is a plain column,
     * so presence of a heading can be counted in SQL without decoding any text.
     */
    override val interactionCoverage: InteractionCoverage by lazy {
        fun one(sql: String): Int = query(sql) { c -> c.getInt(0) }.firstOrNull() ?: 0
        InteractionCoverage(
            totalDrugs = one("SELECT COUNT(*) FROM entity WHERE type = 'DRG'"),
            withClassParent = one(
                "SELECT COUNT(DISTINCT x.src) FROM link x JOIN entity e ON e.id = x.dst " +
                    "WHERE x.rel = 'MEMBER_OF' AND e.type = 'CLS' AND x.src LIKE 'DRG:%'"
            ),
            withInteractionText = one(
                "SELECT COUNT(DISTINCT entity_id) FROM section WHERE heading = 'Interactions' AND entity_id LIKE 'DRG:%'"
            ),
            withContraindicationText = one(
                "SELECT COUNT(DISTINCT entity_id) FROM section WHERE heading = 'Contraindications' AND entity_id LIKE 'DRG:%'"
            ),
            withMentionLink = one(
                "SELECT COUNT(DISTINCT x.src) FROM link x WHERE x.rel = 'INTERACTS_WITH' AND x.src LIKE 'DRG:%'"
            )
        )
    }

    // ───────────── lists: browse, search, count ─────────────

    // v40 (item 20): a blank free-text query with no type/system/class/filter narrowing would scan the
    // whole entity table; short-circuit to an empty result so the UI falls back to bookmarks/history.
    private fun BrowseSpec.isEmptyQuery(): Boolean =
        text.isBlank() && types.isEmpty() && system == null && classId == null &&
            specialty == null && subspecialty == null && ageGroup == null &&
            filters.all { it.value.isEmpty() } && entityIds.isEmpty()

    // v40: some Android builds ship SQLite without FTS5. Probe once; if MATCH is unavailable, the app
    // keeps working via the alias-LIKE fallback already in addTextFilter.
    val fts5Available: Boolean by lazy {
        try { db.rawQuery("SELECT count(*) FROM entity_fts WHERE entity_fts MATCH 'a*'", null).use { it.moveToFirst() }; true }
        catch (e: android.database.SQLException) { false }
    }

    // FTS hit probe, memoised per (table, match): browse() and addTextFilter() used
    // to probe the same MATCH twice per search, and count() probed a third time.
    private val ftsProbeCache = LinkedHashMap<String, Boolean>()

    private fun ftsHit(ftsTable: String, match: String): Boolean {
        if (!fts5Available) return false
        val key = "$ftsTable|$match"
        synchronized(ftsProbeCache) {
            ftsProbeCache[key]?.let { return it }
            val hit = query(
                "SELECT 1 FROM $ftsTable WHERE $ftsTable MATCH ? LIMIT 1", listOf(match)
            ) { 1 }.isNotEmpty()
            if (ftsProbeCache.size >= 64) ftsProbeCache.remove(ftsProbeCache.keys.first())
            ftsProbeCache[key] = hit
            return hit
        }
    }

    /** One page of [spec] results. Blank text browses alphabetically; otherwise best matches first,
     *  with FTS5 bm25 relevance breaking ties inside each name-match tier (v40). */
    override fun browse(spec: BrowseSpec, limit: Int, offset: Int): List<Row> =
        browsePage(spec, limit, offset, withTotal = false).first

    /**
     * One page plus the total result count in a single query (COUNT(*) OVER()),
     * replacing the browse()+count() pair every search used to run. An empty page
     * past the end carries no window count, so only then does it fall back to count().
     */
    override fun browseWithCount(spec: BrowseSpec, limit: Int, offset: Int): Pair<List<Row>, Int> {
        val (rows, total) = browsePage(spec, limit, offset, withTotal = true)
        return rows to (total ?: if (offset == 0) 0 else count(spec))
    }

    private fun browsePage(
        spec: BrowseSpec, limit: Int, offset: Int, withTotal: Boolean
    ): Pair<List<Row>, Int?> {
        if (spec.isEmptyQuery()) return emptyList<Row>() to 0
        val where = Where().also { addFilters(it, spec) }
        val words = normalize(spec.text).split(' ').filter { it.isNotEmpty() }.take(MAX_QUERY_WORDS)
        // Rank on the same capped words the filter uses, so ranking and filtering
        // never disagree about which words count (finding 5).
        val phrase = words.joinToString(" ")
        val ftsTable = if (spec.deep) "organism_fts" else "entity_fts"
        val match = words.joinToString(" ") { "$it*" }
        // bm25 is only valid when a MATCH actually hit; mirror addTextFilter's probe so the
        // alias-LIKE fallback path never tries to bm25() (which would be a query error).
        val useFts = phrase.isNotEmpty() && words.isNotEmpty() && ftsHit(ftsTable, match)
        val order = when {
            phrase.isEmpty() && spec.sortIds.isNotEmpty() ->
                "CASE e.id " + spec.sortIds.indices.joinToString(" ") { "WHEN ? THEN $it" } +
                    " ELSE ${spec.sortIds.size} END, e.name_norm, e.id"
            phrase.isEmpty() -> "e.name_norm, e.id"
            useFts -> "${rankExpression()}, " +
                // COALESCE: substring-only hits merged in by addTextFilter have no bm25
                // row; NULL would sort first in SQLite, ahead of real prefix hits.
                "COALESCE((SELECT bm25($ftsTable) FROM $ftsTable WHERE $ftsTable MATCH ? AND rowid = e.rowid), 0.0), " +
                "length(e.name), e.name_norm, e.id"
            else -> "${rankExpression()}, length(e.name), e.name_norm, e.id"
        }
        val args = where.args.toMutableList()
        if (phrase.isNotEmpty()) {
            args.addAll(rankArgs(phrase))      // 4 placeholders in rankExpression()
            if (useFts) args.add(match)        // 1 placeholder in the bm25 subquery, after the rank args
        } else if (spec.sortIds.isNotEmpty()) {
            args.addAll(spec.sortIds)          // placeholders in the CASE rank, after WHERE args
        }
        var total: Int? = null
        val rows = query(
            "SELECT e.id, e.name, e.type, e.subtitle, e.system, e.summary, e.tags" +
                (if (withTotal) ", COUNT(*) OVER()" else "") +
                " FROM entity e WHERE ${where.sql()} ORDER BY $order LIMIT $limit OFFSET $offset",
            args
        ) { c -> if (withTotal) total = c.getInt(7); row(c) }
        if (rows.isNotEmpty() || phrase.isEmpty() || spec.deep) return rows to total
        // Typo fallback: exact prefix/alias search found nothing (an empty
        // page past the end is not a miss, so later pages check the exact
        // count first). Fuzzy ids re-enter through the same spec with the
        // text cleared, so every type/system/facet filter still applies
        // and plain search ordering is never touched.
        if (offset > 0 && countExact(spec) > 0) return rows to total
        val fuzzy = fuzzySpec(spec, words) ?: return rows to total
        return browsePage(fuzzy, limit, offset, withTotal)
    }

    /** Name/alias token index for the typo fallback, built once per database. */
    private val searchTokenIndex: Map<String, Set<String>> by lazy {
        buildSearchTokenIndex(
            query("SELECT entity_id, alias_norm FROM alias") { c -> str(c, 0) to str(c, 1) } +
                query("SELECT id, name_norm FROM entity") { c -> str(c, 0) to str(c, 1) }
        )
    }

    /** [spec] narrowed to its typo-fallback ids, or null when there are none. */
    private fun fuzzySpec(spec: BrowseSpec, words: List<String>): BrowseSpec? =
        narrowToFuzzyIds(spec, fuzzySearchIds(words, searchTokenIndex))

    /**
     * [spec] narrowed to the typo-fallback ids its contextual counts
     * (facetCounts/classCounts) should describe, or null when the counts
     * stay exact: they fall back only when their own relaxed exact
     * search found nothing, mirroring count() (see
     * [typoCountsFallbackIds]).
     */
    private fun fuzzyCountsSpec(spec: BrowseSpec): BrowseSpec? {
        if (spec.deep) return null
        val words = normalize(spec.text).split(' ').filter { it.isNotEmpty() }
            .take(MAX_QUERY_WORDS)
        if (words.isEmpty()) return null
        return narrowToFuzzyIds(
            spec, typoCountsFallbackIds(words, countExact(spec), spec.deep, searchTokenIndex)
        )
    }

    /** [spec] with its text replaced by the fuzzy [ids], or null when none survive. */
    private fun narrowToFuzzyIds(spec: BrowseSpec, ids: List<String>): BrowseSpec? {
        if (ids.isEmpty()) return null
        val narrowed = if (spec.entityIds.isEmpty()) ids.toSet()
            else ids.filter { it in spec.entityIds }.toSet()
        if (narrowed.isEmpty()) return null
        return spec.copy(text = "", entityIds = narrowed, sortIds = ids)
    }

    /**
     * How many results of [spec] carry each value of facet [kind], ignoring any filter on that same kind
     * (so the options of one filter show what choosing them would add to the others).
     * Specialty/subspecialty counts read `v_facet_resolved`: those facets live in the overlay layer.
     */
    override fun facetCounts(spec: BrowseSpec, kind: String): Map<String, Int> {
        val relaxed = spec.copy(filters = spec.filters - kind)
        val exact = facetCountsExact(relaxed, kind)
        if (exact.isNotEmpty()) return exact
        // Typo query: the exact text matches nothing, so the counts would
        // read zero and hide this filter kind even though browse() shows
        // fuzzy results. Describe that fuzzy set instead (same relaxed
        // spec, text replaced by the fallback ids).
        val fuzzy = fuzzyCountsSpec(relaxed) ?: return exact
        return facetCountsExact(fuzzy, kind)
    }

    /** [facetCounts] for one already-relaxed spec, exact text only. */
    private fun facetCountsExact(spec: BrowseSpec, kind: String): Map<String, Int> {
        val where = Where().also { addFilters(it, spec) }
        val facetTable = if (kind == "specialty" || kind == "subspecialty") "v_facet_resolved" else "facet"
        return query(
            "SELECT f.value, COUNT(DISTINCT e.id) FROM entity e JOIN $facetTable f ON f.entity_id = e.id AND f.kind = ? " +
                "WHERE ${where.sql()} GROUP BY f.value",
            listOf(kind) + where.args
        ) { c -> str(c, 0) to c.getInt(1) }.toMap()
    }

    /** Total number of results for [spec], for the result counter. */
    override fun count(spec: BrowseSpec): Int {
        val exact = countExact(spec)
        if (exact > 0 || spec.deep) return exact
        // Keep the counter in step with browse()'s typo fallback.
        val words = normalize(spec.text).split(' ').filter { it.isNotEmpty() }
            .take(MAX_QUERY_WORDS)
        if (words.isEmpty()) return 0
        val fuzzy = fuzzySpec(spec, words) ?: return 0
        return countExact(fuzzy)
    }

    /** Exact-search count only; the typo fallback never feeds back into it. */
    private fun countExact(spec: BrowseSpec): Int {
        if (spec.isEmptyQuery()) return 0
        val where = Where().also { addFilters(it, spec) }
        return query("SELECT COUNT(*) FROM entity e WHERE ${where.sql()}", where.args) { c -> c.getInt(0) }.first()
    }

    private class Where {
        private val clauses = mutableListOf<String>()
        val args = mutableListOf<String>()
        fun add(clause: String, vararg values: String) { clauses.add(clause); args.addAll(values) }
        fun sql(): String = if (clauses.isEmpty()) "1 = 1" else clauses.joinToString(" AND ")
    }

    /**
     * Restrict to [ids] without one giant IN list: chunked OR-IN groups of at most
     * [ID_CHUNK] placeholders each (the same 500 cap the batched reads elsewhere in
     * this file use), so no single IN list grows with the set. The groups are
     * parenthesised as one clause, keeping the surrounding AND semantics.
     */
    private fun addIdFilter(where: Where, ids: Collection<String>) {
        if (ids.isEmpty()) return
        val clause = ids.chunked(ID_CHUNK)
            .joinToString(" OR ") { "e.id IN (${placeholders(it.size)})" }
        where.add("($clause)", *ids.toTypedArray())
    }

    private fun addFilters(where: Where, spec: BrowseSpec) {
        if (spec.types.isNotEmpty()) where.add("e.type IN (${placeholders(spec.types.size)})", *spec.types.toTypedArray())
        addIdFilter(where, spec.entityIds)
        addTextFilter(where, normalize(spec.text), if (spec.deep) "organism_fts" else "entity_fts")
        spec.system?.let {
            where.add("(e.system = ? OR e.id IN (SELECT entity_id FROM facet WHERE kind = 'system' AND value = ?))", it, it)
        }
        // v60 specialty Explore: specialty/subspecialty facets live in the overlay layer
        // (v_facet_resolved); the age split is derived from the base kind='age' facets.
        spec.specialty?.let {
            where.add("EXISTS (SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.id AND f.kind = 'specialty' AND f.value = ?)", it)
        }
        spec.subspecialty?.let {
            where.add("EXISTS (SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.id AND f.kind = 'subspecialty' AND f.value = ?)", it)
        }
        spec.ageGroup?.let { group ->
            when (group) {
                AgeGroup.ADULT_ONLY -> where.add(
                    "EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value = 'Adult') " +
                        "AND NOT EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value = 'Paediatric')"
                )
                AgeGroup.PAEDIATRIC_ONLY -> where.add(
                    "EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value = 'Paediatric') " +
                        "AND NOT EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = 'age' AND f.value = 'Adult')"
                )
            }
        }
        spec.classId?.let { classId ->
            // A class contains its subclasses' drugs too: membership is the descendant
            // closure. Expand it in SQL with a recursive CTE over the MEMBER_OF edges
            // (one bound variable) instead of binding every drug id of the closure as
            // its own placeholder. UNION dedups the class set, so a cycle in the class
            // graph terminates, matching classIndex's visited-set closure; an unknown
            // or empty class yields no rows, as the old empty-set branch did.
            where.add(
                "e.id IN (" +
                    "WITH RECURSIVE cls(id) AS (" +
                    "SELECT ? " +
                    "UNION " +
                    "SELECT l.src FROM link l JOIN cls ON l.dst = cls.id " +
                    "WHERE l.rel = 'MEMBER_OF' AND l.src LIKE 'CLS:%'" +
                    ") " +
                    "SELECT m.src FROM link m JOIN cls ON m.dst = cls.id " +
                    "WHERE m.rel = 'MEMBER_OF' AND m.src LIKE 'DRG:%'" +
                    ")",
                classId
            )
        }
        spec.filters.forEach { (kind, values) ->
            if (values.isEmpty()) return@forEach
            where.add(
                "EXISTS (SELECT 1 FROM facet f WHERE f.entity_id = e.id AND f.kind = ? AND f.value IN (${placeholders(values.size)}))",
                kind, *values.toTypedArray()
            )
        }
    }

    /**
     * Word-prefix match over names and aliases through the FTS index, merged with a
     * substring scan over aliases so that "mycin" still finds antibiotics even when
     * some other entity prefix-matches. Prefix hits rank first (rankExpression tiers,
     * then bm25 with substring-only hits coalesced last in [browse]).
     * The substring branch only runs when every word is at least
     * [MIN_SUBSTRING_WORD] chars: shorter substrings match most of the catalogue
     * and the LIKE scan is the expensive part of the query.
     */
    private fun addTextFilter(where: Where, phrase: String, ftsTable: String) {
        val words = phrase.split(' ').filter { it.isNotEmpty() }.take(MAX_QUERY_WORDS)
        if (words.isEmpty()) return
        val match = words.joinToString(" ") { "$it*" }
        val substring = words.all { it.length >= MIN_SUBSTRING_WORD }
        val aliasSubstring = "(" + words.joinToString(" AND ") {
            "e.id IN (SELECT entity_id FROM alias WHERE alias_norm LIKE ?)"
        } + ")"
        if (ftsHit(ftsTable, match)) {
            if (substring) {
                where.add(
                    "(e.rowid IN (SELECT rowid FROM $ftsTable WHERE $ftsTable MATCH ?) OR $aliasSubstring)",
                    match, *words.map { "%$it%" }.toTypedArray()
                )
            } else {
                where.add("e.rowid IN (SELECT rowid FROM $ftsTable WHERE $ftsTable MATCH ?)", match)
            }
        } else {
            words.forEach { where.add("e.id IN (SELECT entity_id FROM alias WHERE alias_norm LIKE ?)", "%$it%") }
        }
    }

    /** 0 exact name/alias, 1 name prefix, 2 word prefix, 3 anything else the filter let through. */
    private fun rankExpression(): String =
        "CASE WHEN e.name_norm = ? OR EXISTS (SELECT 1 FROM alias a WHERE a.alias_norm = ? AND a.entity_id = e.id) THEN 0 " +
            "WHEN e.name_norm LIKE ? THEN 1 WHEN e.name_norm LIKE ? THEN 2 ELSE 3 END"

    private fun rankArgs(phrase: String) = listOf(phrase, phrase, "$phrase%", "% $phrase%")

    // ───────────── filter panels (static data, cached for the life of the database) ─────────────

    private val systemList by lazy { query("SELECT id, name FROM system ORDER BY ord") { c -> Pair(str(c, 0), str(c, 1)) } }
    private val typeCounts by lazy { query("SELECT type, COUNT(*) FROM entity GROUP BY type") { c -> str(c, 0) to c.getInt(1) }.toMap() }

    /**
     * Drug-class hierarchy closure, built once from the MEMBER_OF edges.
     *
     * The class graph is a multi-parent DAG and a drug is not always a direct member of its
     * top-level class (it may only be filed under a subclass), so direct-member counts disagreed
     * with what browsing the class showed. [ClassIndex.drugsByClass] is every drug in a class
     * including all descendant subclasses; [ClassIndex.classesByDrug] is the inverse (a drug's
     * classes plus all their ancestors) for contextual counting. Both are small (hundreds of
     * classes, ~1k drugs) and cycle-safe via visited sets.
     */
    private class ClassIndex(
        val drugsByClass: Map<String, Set<String>>,
        val classesByDrug: Map<String, Set<String>>
    )

    private val classIndex: ClassIndex by lazy {
        val childrenByClass = HashMap<String, MutableSet<String>>()
        val directDrugsByClass = HashMap<String, MutableSet<String>>()
        val directClassesByDrug = HashMap<String, MutableSet<String>>()
        val parentsByClass = HashMap<String, MutableSet<String>>()
        query(
            "SELECT src, dst FROM link WHERE rel = 'MEMBER_OF' AND dst LIKE 'CLS:%' " +
                "AND (src LIKE 'DRG:%' OR src LIKE 'CLS:%')"
        ) { c -> str(c, 0) to str(c, 1) }.forEach { (src, dst) ->
            if (src.startsWith("DRG:")) {
                directDrugsByClass.getOrPut(dst) { LinkedHashSet() }.add(src)
                directClassesByDrug.getOrPut(src) { LinkedHashSet() }.add(dst)
            } else {
                childrenByClass.getOrPut(dst) { LinkedHashSet() }.add(src)
                parentsByClass.getOrPut(src) { LinkedHashSet() }.add(dst)
            }
        }
        val allClasses = childrenByClass.keys + parentsByClass.keys + directDrugsByClass.keys
        val drugsByClass = HashMap<String, Set<String>>()
        for (classId in allClasses) {
            val drugs = LinkedHashSet<String>()
            val visited = HashSet<String>()
            val stack = ArrayDeque<String>().apply { add(classId) }
            while (stack.isNotEmpty()) {
                val current = stack.removeLast()
                if (!visited.add(current)) continue
                drugs.addAll(directDrugsByClass[current].orEmpty())
                stack.addAll(childrenByClass[current].orEmpty())
            }
            drugsByClass[classId] = drugs
        }
        val classesByDrug = HashMap<String, Set<String>>()
        for ((drugId, direct) in directClassesByDrug) {
            val classes = LinkedHashSet<String>()
            val stack = ArrayDeque<String>().apply { addAll(direct) }
            while (stack.isNotEmpty()) {
                val current = stack.removeLast()
                if (!classes.add(current)) continue
                stack.addAll(parentsByClass[current].orEmpty())
            }
            classesByDrug[drugId] = classes
        }
        ClassIndex(drugsByClass, classesByDrug)
    }

    private val topClassList by lazy {
        query(
            "SELECT c.id, c.name FROM entity c WHERE c.type = 'CLS' " +
                "AND NOT EXISTS (SELECT 1 FROM link WHERE src = c.id AND rel = 'MEMBER_OF') ORDER BY c.name_norm"
        ) { c -> Count(str(c, 0), str(c, 1), classIndex.drugsByClass[str(c, 0)]?.size ?: 0) }
            .filter { it.n > 0 }
            .sortedWith(compareByDescending<Count> { it.n }.thenBy { it.name.lowercase(Locale.US) })
    }

    override fun systems(): List<Pair<String, String>> = systemList

    private val systemIdCache = HashMap<String, Set<String>>()

    /**
     * Every entity id filed under body system [system] (facet kind 'system', the
     * same membership [systemCounts] counts). Cached for the life of the database:
     * the merged Emergency & Toxicology & Trauma field (v56) unions these ids with
     * the curated emergency map on every browse-spec build, including on the main
     * thread, so it must not re-query. Callers warm it from Dispatchers.IO first.
     */
    override fun systemEntityIds(system: String): Set<String> = synchronized(systemIdCache) {
        systemIdCache.getOrPut(system) {
            query(
                "SELECT DISTINCT entity_id FROM facet WHERE kind = 'system' AND value = ?",
                listOf(system)
            ) { c -> str(c, 0) }.toSet()
        }
    }

    override fun counts(): Map<String, Int> = typeCounts

    /** Top-level drug classes with the number of drugs in each (subclasses included), largest first. */
    override fun topClasses(): List<Count> = topClassList

    /**
     * Contextual drug counts per class under [spec]'s other constraints (its own classId is
     * ignored, mirroring [facetCounts]): how many of the currently-matching drugs sit in each
     * class or its subclasses. One filtered-id query plus the cached closure, instead of one
     * count query per class.
     */
    override fun classCounts(spec: BrowseSpec): Map<String, Int> {
        val relaxed = spec.copy(classId = null)
        val exact = classCountsExact(relaxed)
        if (exact.isNotEmpty()) return exact
        // Typo query, as in facetCounts: describe browse()'s fuzzy
        // result set instead of reading zero under the misspelling.
        val fuzzy = fuzzyCountsSpec(relaxed) ?: return exact
        return classCountsExact(fuzzy)
    }

    /** [classCounts] for one already-relaxed spec, exact text only. */
    private fun classCountsExact(spec: BrowseSpec): Map<String, Int> {
        val where = Where().also { addFilters(it, spec) }
        val counts = HashMap<String, Int>()
        query("SELECT e.id FROM entity e WHERE ${where.sql()}", where.args) { c -> str(c, 0) }
            .forEach { drugId ->
                classIndex.classesByDrug[drugId].orEmpty().forEach { classId ->
                    counts[classId] = (counts[classId] ?: 0) + 1
                }
            }
        return counts
    }

    /** Organism category id → pathogen-group id, from the facet co-occurrence in the data. Cached. */
    override fun organismCategoryParents(): Map<String, String> = organismCategoryParentMap

    private val organismCategoryParentMap: Map<String, String> by lazy { query(
        "SELECT DISTINCT cat.value, typ.value FROM entity e " +
            "JOIN facet cat ON cat.entity_id = e.id AND cat.kind = 'category' " +
            "JOIN facet typ ON typ.entity_id = e.id AND typ.kind = 'pathogenType' " +
            "WHERE e.type = 'ORG' ORDER BY cat.value, typ.value"
    ) { c -> str(c, 0) to str(c, 1) }
        .fold(LinkedHashMap<String, String>()) { map, (category, type) ->
            if (category !in map) map[category] = type
            map
        }
    }

    override fun systemCounts(type: String): List<Count> = query(
        "SELECT s.id, s.name, COUNT(DISTINCT f.entity_id) FROM system s " +
            "JOIN facet f ON f.kind = 'system' AND f.value = s.id " +
            "JOIN entity e ON e.id = f.entity_id WHERE e.type = ? GROUP BY s.id ORDER BY s.ord",
        listOf(type)
    ) { c -> Count(str(c, 0), str(c, 1), c.getInt(2)) }

    /** Direct subclasses of a class, each with its descendant-inclusive drug count. */
    override fun subclasses(classId: String): List<Count> = query(
        "SELECT c.id, c.name FROM entity c JOIN link x ON x.src = c.id AND x.rel = 'MEMBER_OF' AND x.dst = ? " +
            "WHERE c.type = 'CLS' ORDER BY c.name_norm",
        listOf(classId)
    ) { c -> Count(str(c, 0), str(c, 1), classIndex.drugsByClass[str(c, 0)]?.size ?: 0) }

    override fun facetKinds(type: String): List<String> = query(
        "SELECT DISTINCT f.kind FROM facet f JOIN entity e ON e.id = f.entity_id WHERE e.type = ?", listOf(type)
    ) { c -> str(c, 0) }

    override fun facetValues(type: String, kind: String): List<Count> = query(
        "SELECT f.value, f.value, COUNT(*) FROM facet f JOIN entity e ON e.id = f.entity_id " +
            "WHERE e.type = ? AND f.kind = ? GROUP BY f.value ORDER BY COUNT(*) DESC, f.value",
        listOf(type, kind)
    ) { c -> Count(str(c, 0), str(c, 1), c.getInt(2)) }

    /** Clinical-feature facet values per condition (lower-cased), used by the symptom matcher. Cached. */
    private val clinicalByCondition by lazy {
        val map = HashMap<String, MutableList<String>>()
        query("SELECT f.entity_id, f.value FROM facet f WHERE f.kind = 'clinical' AND f.entity_id LIKE 'CON:%'") { c -> str(c, 0) to str(c, 1) }
            .forEach { (id, value) -> map.getOrPut(id) { ArrayList() }.add(value.lowercase(Locale.ROOT)) }
        map as Map<String, List<String>>
    }

    override fun clinicalFeatures(id: String): List<String> = clinicalByCondition[id].orEmpty()

    /** Search drug entities and return their full indexed detail sections for prescribing support. */
    override fun searchDrugs(text: String, limit: Int): List<Row> = browse(BrowseSpec(types = listOf("DRG"), text = text), limit, 0)

    // ───────────── care paths (schema v5 base + v6 content + v7 attrs) ─────────────

    /**
     * Shipped timeline steps for a condition. Since v29 the asset database carries a full derived
     * care-path tree for every condition (tools/carepath.py, compiled by build_knowledge.py), and
     * v6 rows carry the domain/category content (docs/schema_v6_additions.sql). All shipped rows
     * are review drafts (review_status = 0): they quote the bundled sources verbatim but are not
     * a clinically reviewed guideline. Empty when the path-schema migration did not run, so a
     * failed migration can never break this query.
     */
    override fun pathSteps(entityId: String): List<PathStep> {
        if (db.version < PATH_SCHEMA_VERSION) return emptyList()
        return query(
            "SELECT id, entity_id, parent_id, kind, title, detail, ref_entity_id, ref_relation, timing_label, timing_sort, line, review_status, " +
                "domain, category, population, onset_min, onset_max, time_unit, severity " +
                "FROM path_step WHERE entity_id = ? ORDER BY timing_sort, id", listOf(entityId)
        ) { c -> PathStep(
            id = c.getLong(0), entityId = str(c, 1),
            parentId = if (c.isNull(2)) null else c.getLong(2),
            kind = str(c, 3), title = str(c, 4), detail = str(c, 5),
            refEntityId = if (c.isNull(6)) null else str(c, 6), refRelation = str(c, 7),
            timingLabel = str(c, 8), timingSort = c.getDouble(9), line = str(c, 10),
            reviewStatus = c.getInt(11), shipped = true,
            domain = str(c, 12), category = str(c, 13), population = str(c, 14),
            onsetMin = if (c.isNull(15)) null else c.getDouble(15),
            onsetMax = if (c.isNull(16)) null else c.getDouble(16),
            timeUnit = str(c, 17), severity = str(c, 18)
        ) }
    }

    /** Expected findings of a diagnosis step (path_step_finding), ordered. */
    data class PathFinding(val stepId: Long, val ord: Int, val text: String, val refEntityId: String?)

    /**
     * One dosage row of a treatment step (path_step_dose): verbatim text +
     * structured mirrors + v61 dose_validation category read at runtime via
     * dose_key (default UNVERIFIED when no validation row matches — a missing
     * row never promotes a dose).
     */
    data class PathDose(
        val stepId: Long, val agentRef: String?, val population: String, val route: String?,
        val doseText: String, val doseMin: Double?, val doseMax: Double?, val doseUnit: String?,
        val frequencyText: String?, val durationText: String?,
        val maxDaily: Double?, val maxUnit: String?, val sourceTag: String?,
        val category: DoseValidationCategory = DoseValidationCategory.UNVERIFIED
    )

    /** Provenance of a step: bundled source + locator + verbatim quote (docs/schema_v6_additions.sql). */
    data class PathSource(val stepId: Long, val source: String, val locator: String?, val quote: String?)

    /** Generic per-step attribute (path_attr, schema v7): future information is a new key. */
    data class PathAttr(val stepId: Long, val key: String, val value: String)

    /** Findings of several steps in one query (batched for the timeline screens). */
    override fun pathFindings(stepIds: Collection<Long>): Map<Long, List<PathFinding>> {
        if (stepIds.isEmpty() || db.version < PATH_SCHEMA_VERSION) return emptyMap()
        val ids = stepIds.take(500)
        return query(
            "SELECT step_id, ord, text, ref_entity_id FROM path_step_finding WHERE step_id IN (${placeholders(ids.size)}) ORDER BY step_id, ord",
            ids.map { it.toString() }
        ) { c -> PathFinding(c.getLong(0), c.getInt(1), str(c, 2), if (c.isNull(3)) null else str(c, 3)) }
            .groupBy { it.stepId }
    }

    /**
     * v59 (demo behaviour): conditions related to a drug — the conditions whose
     * care path actually prescribes this drug (a path_step_dose row with
     * agent_ref = the drug, on a step of that condition). Used by the Dosing
     * calculator so the condition list narrows to the selected drug instead of
     * showing every unrelated condition. Optional [text] filters by condition
     * name; empty text lists the drug's conditions A–Z, capped at [limit].
     */
    override fun conditionsForDrug(drugId: String, text: String, limit: Int): List<Row> {
        // Single string literal: build_v11.py extracts each literal as a query for
        // its app-query gate, so a concatenated fragment would be gated on its own.
        val sql = "SELECT DISTINCT e.id, e.name, e.type, e.subtitle, e.system, e.summary, '' FROM entity e JOIN path_step s ON s.entity_id = e.id JOIN path_step_dose d ON d.step_id = s.id WHERE d.agent_ref = ? AND e.type = 'CON' AND e.name LIKE ? ORDER BY e.name LIMIT ?"
        return query(sql, listOf(drugId, "%$text%", limit.toString())) { c -> row(c) }
    }

    /** v59: true when a condition's care path prescribes this drug (see [conditionsForDrug]). */
    override fun isConditionRelatedToDrug(drugId: String, conditionId: String): Boolean = query(
        "SELECT 1 FROM path_step s JOIN path_step_dose d ON d.step_id = s.id WHERE s.entity_id = ? AND d.agent_ref = ? LIMIT 1",
        listOf(conditionId, drugId)
    ) { c -> c.getInt(0) }.isNotEmpty()

    /** Dosage rows of several treatment steps in one query, in display order. */
    override fun pathDoses(stepIds: Collection<Long>): Map<Long, List<PathDose>> {
        if (stepIds.isEmpty() || db.version < PATH_SCHEMA_VERSION) return emptyMap()
        val ids = stepIds.take(500)
        // Single string literal so build_v11.py's app-query gate validates the
        // whole join (dose_validation category via dose_key, v61 R-D1/Q6).
        val sql = "SELECT d.step_id, d.agent_ref, d.population, d.route, d.dose_text, d.dose_min, d.dose_max, d.dose_unit, d.frequency_text, d.duration_text, d.max_daily, d.max_unit, d.source_tag, COALESCE(v.category, 'unverified') FROM path_step_dose d LEFT JOIN dose_validation v ON v.dose_key = d.dose_key WHERE d.step_id IN (${placeholders(ids.size)}) ORDER BY d.step_id, d.ord"
        return query(sql, ids.map { it.toString() }) { c -> PathDose(
            stepId = c.getLong(0), agentRef = if (c.isNull(1)) null else str(c, 1), population = str(c, 2),
            route = if (c.isNull(3)) null else str(c, 3), doseText = str(c, 4),
            doseMin = if (c.isNull(5)) null else c.getDouble(5), doseMax = if (c.isNull(6)) null else c.getDouble(6),
            doseUnit = if (c.isNull(7)) null else str(c, 7),
            frequencyText = if (c.isNull(8)) null else str(c, 8),
            durationText = if (c.isNull(9)) null else str(c, 9),
            maxDaily = if (c.isNull(10)) null else c.getDouble(10),
            maxUnit = if (c.isNull(11)) null else str(c, 11),
            sourceTag = if (c.isNull(12)) null else str(c, 12),
            category = DoseValidationCategory.fromStorage(if (c.isNull(13)) null else str(c, 13))
        ) }.groupBy { it.stepId }
    }

    /** Provenance rows of several steps in one query, in order. */
    override fun pathSources(stepIds: Collection<Long>): Map<Long, List<PathSource>> {
        if (stepIds.isEmpty() || db.version < PATH_SCHEMA_VERSION) return emptyMap()
        val ids = stepIds.take(500)
        return query(
            "SELECT step_id, source, locator, quote FROM path_source WHERE step_id IN (${placeholders(ids.size)}) ORDER BY step_id, ord",
            ids.map { it.toString() }
        ) { c -> PathSource(c.getLong(0), str(c, 1), if (c.isNull(2)) null else str(c, 2), if (c.isNull(3)) null else str(c, 3)) }
            .groupBy { it.stepId }
    }

    /** Generic attributes of several steps in one query, ordered by key (schema v7). */
    override fun pathAttrs(stepIds: Collection<Long>): Map<Long, List<PathAttr>> {
        if (stepIds.isEmpty() || db.version < PATH_SCHEMA_VERSION) return emptyMap()
        val ids = stepIds.take(500)
        return query(
            "SELECT step_id, key, value FROM path_attr WHERE step_id IN (${placeholders(ids.size)}) ORDER BY step_id, key",
            ids.map { it.toString() }
        ) { c -> PathAttr(c.getLong(0), str(c, 1), str(c, 2)) }
            .groupBy { it.stepId }
    }

    /** Care-path content pack metadata (path_pack): which derivation generation the DB carries. */
    override fun pathPack(): Triple<String, Int, String>? = query(
        "SELECT id, version, content_hash FROM path_pack ORDER BY id LIMIT 1"
    ) { c -> Triple(str(c, 0), c.getInt(1), str(c, 2)) }.firstOrNull()

    override fun meta(key: String): String = query("SELECT value FROM meta WHERE key = ?", listOf(key)) { c -> str(c, 0) }.firstOrNull() ?: ""

    override fun close() = db.close()

    private fun placeholders(n: Int) = List(n) { "?" }.joinToString(",")

    private fun normalize(s: String): String = normalizeSearchText(s)

    companion object {
        private const val TAG = "KnowledgeDb"
        private const val ASSET_DB = "knowledge.db"
        private const val ASSET_VERSION = "knowledge.version"
        // Raised from 5 (finding 5): long specific names/queries were silently
        // truncated. Still bounded so a pasted paragraph cannot build an
        // unbounded FTS/LIKE clause on every debounced keystroke.
        private const val MAX_QUERY_WORDS = 12
        private const val MIN_SUBSTRING_WORD = 3
        // Largest single IN list addIdFilter builds; matches the take(500) caps on
        // the batched reads in this file.
        private const val ID_CHUNK = 500
        // Organism profiles are large JSON trees; 24 covers a browsing session while keeping
        // the retained memory in the low tens of megabytes instead of ~10 MB+ per 64 entries.
        private const val DOC_CACHE_SIZE = 24

        /** Minimum database schema that carries the care-path tables (the v11 asset reports 11). */
        const val PATH_SCHEMA_VERSION = 7

        /**
         * Opens the installed database read-only, installing the packaged database
         * on first run and applying a staged delta update (section 6D) before opening.
         * A bundled database never downgrades a newer delta-updated database: pack
         * sequence decides, with legacy seq-1 builds still replacing each other on app
         * update. The previous database is retained as knowledge.db.previous for rollback.
         *
         * Self-heal: a corrupt installed copy is replaced once from the packaged asset,
         * or rolled back to the retained previous database when that is the newer copy.
         * Only knowledge.db is replaced; user care-path steps live in paths.db and are
         * untouched. Blocking: call off the main thread.
         */
        fun open(context: Context): KnowledgeDb? {
            return try {
            val version = context.assets.open(ASSET_VERSION).bufferedReader().use { it.readText().trim() }
            val target = context.getDatabasePath(ASSET_DB)
            target.parentFile?.mkdirs()
            val prefs = context.getSharedPreferences("knowledge_meta", Context.MODE_PRIVATE)
            if (target.exists()) {
                // Staged delta updates apply before opening; a failed package is
                // quarantined and the installed database keeps serving offline.
                DatabaseUpdater.applyPendingIfAny(context, target)
            }
            val installed = DatabaseUpdater.identityOrNull(target)
            if (installed == null) {
                // First run or an unreadable/corrupt installed copy: self-heal
                // from the validated packaged asset.
                installFromAsset(context, target, version, prefs, keepPrevious = true)
                return openInstalled(target, version)
            }
            if (installed.buildId == version) {
                return openInstalled(target, version) ?: run {
                    Log.w(TAG, "installed knowledge database unusable; re-copying packaged asset once")
                    installFromAsset(context, target, version, prefs, keepPrevious = true)
                    openInstalled(target, version)
                }
            }
            // A different build is installed. Stage and validate the bundled
            // asset, then let sequence decide so an app update cannot downgrade
            // a newer delta-updated database.
            val tmp = File(target.parentFile, "$ASSET_DB.$version.tmp")
            if (tmp.exists()) tmp.delete()
            context.assets.open(ASSET_DB).use { input ->
                tmp.outputStream().buffered().use { output -> input.copyTo(output); output.flush() }
            }
            val bundled = try {
                validateAsset(tmp, version)
                DatabaseUpdater.identity(tmp)
            } catch (e: Exception) {
                tmp.delete()
                throw e
            }
            val replace = bundled.seq > installed.seq ||
                (bundled.seq == installed.seq && bundled.seq <= 1)
            if (replace) {
                val backup = File(target.path + ".previous")
                if (backup.exists()) backup.delete()
                check(target.renameTo(backup)) { "could not preserve previous database" }
                if (!tmp.renameTo(target)) {
                    backup.renameTo(target)
                    error("could not move validated database into place")
                }
                prefs.edit().putString("version", version).apply()
                return openInstalled(target, version) ?: run {
                    Log.e(TAG, "bundled database unusable after install; rolling back")
                    val restored = DatabaseUpdater.rollback(target)
                    openInstalled(target, restored.buildId)
                }
            }
            tmp.delete()
            Log.i(TAG, "keeping delta-updated database ${installed.buildId} " +
                "(seq ${installed.seq}) over bundled $version (seq ${bundled.seq})")
            openInstalled(target, installed.buildId) ?: run {
                val backup = File(target.path + ".previous")
                if (backup.exists()) {
                    Log.e(TAG, "delta-updated database unusable; rolling back")
                    val restored = DatabaseUpdater.rollback(target)
                    openInstalled(target, restored.buildId)
                } else {
                    Log.w(TAG, "delta-updated database unusable and no rollback copy; re-copying asset")
                    installFromAsset(context, target, version, prefs, keepPrevious = true)
                    openInstalled(target, version)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "knowledge database unavailable", e)
            null
        }
        }

        /** Opens the installed copy and probes it; null when corrupt or build id mismatches. */
        private fun openInstalled(target: File, version: String): KnowledgeDb? {
            var db: SQLiteDatabase? = null
            return try {
                db = SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY)
                db.execSQL("PRAGMA foreign_keys = ON")
                // A corrupt file can open lazily and only fail on first read, so probe
                // the build id the same way install validation does.
                val buildId = db.rawQuery("SELECT value FROM meta WHERE key='build_id'", null)
                    .use { c -> if (c.moveToFirst()) c.getString(0) else null }
                if (buildId == version) KnowledgeDb(db) else {
                    Log.w(TAG, "installed knowledge database build id mismatch")
                    db?.close(); null
                }
            } catch (e: Exception) {
                Log.w(TAG, "installed knowledge database failed to open", e)
                runCatching { db?.close() }
                null
            }
        }

        /** Copies + validates the packaged asset, then swaps it into place (previous copy kept until then). */
        private fun validateAsset(tmp: File, version: String) {
            val checkDb = SQLiteDatabase.openDatabase(tmp.path, null, SQLiteDatabase.OPEN_READONLY)
            try {
                check(checkDb.rawQuery("PRAGMA quick_check(entity)", null).use { c -> c.moveToFirst() && c.getString(0) == "ok" }) {
                    "packaged knowledge database failed quick_check"
                }
                check(checkDb.rawQuery("SELECT value FROM meta WHERE key='build_id'", null).use { c -> c.moveToFirst() && c.getString(0) == version }) {
                    "database build id does not match knowledge.version"
                }
            } finally { checkDb.close() }
        }

        private fun installFromAsset(
            context: Context, target: File, version: String,
            prefs: android.content.SharedPreferences,
            keepPrevious: Boolean = false
        ) {
            val tmp = File(target.parentFile, "$ASSET_DB.$version.tmp")
            if (tmp.exists()) tmp.delete()
            context.assets.open(ASSET_DB).use { input -> tmp.outputStream().buffered().use { output -> input.copyTo(output); output.flush() } }
            // Validate the copied asset before touching the last known-good database.
            validateAsset(tmp, version)
            val backup = File(target.path + ".previous")
            if (target.exists()) {
                if (backup.exists()) backup.delete()
                check(target.renameTo(backup)) { "could not preserve previous database" }
            }
            if (!tmp.renameTo(target)) {
                if (backup.exists()) backup.renameTo(target)
                error("could not move validated database into place")
            }
            prefs.edit().putString("version", version).apply()
            if (!keepPrevious && backup.exists()) backup.delete()
        }
    }
}

private val SEARCH_NON_ALNUM = Regex("[^a-z0-9]+")
private val SEARCH_COMBINING_MARKS = Regex("\\p{Mn}+")

/**
 * Search-query normalisation, mirroring the build side (tools/kb_common.py `norm`,
 * which writes name_norm/alias_norm): NFKD-decompose and strip combining marks so
 * accented spellings fold to ASCII ("Ménière" -> "meniere", matching the indexed
 * form) instead of being split at every non-ASCII letter. Scripts with no ASCII
 * decomposition (e.g. Arabic) still normalise away, as they do in the index.
 */
internal fun normalizeSearchText(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFKD)
        .replace(SEARCH_COMBINING_MARKS, "")
        .lowercase(Locale.US)
        .replace(SEARCH_NON_ALNUM, " ")
        .trim()
