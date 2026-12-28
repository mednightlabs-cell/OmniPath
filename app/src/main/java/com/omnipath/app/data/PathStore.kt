package com.omnipath.app.data

import com.omnipath.app.core.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log

/**
 * One step of a sequenced care path (schema v5 base + v6 content + v7 attrs, docs/schema_v5_additions.sql
 * + docs/schema_v6_additions.sql + docs/schema_v7_additions.sql). Shared by the shipped layer
 * (KnowledgeDb.pathSteps, shipped = true) and the writable local layer (PathStore, shipped = false).
 * The tree is formed by [parentId]; ordering within siblings is [timingSort] (compared numerically,
 * then by id); [timingLabel] is the display text ("0–2 h", "Day 1–3", …).
 *
 * v6 adds the content of the tree: [domain] says which branch of the care path the step belongs to
 * ('etiology', 'pathogenesis', 'diagnosis', 'treatment', 'complication', 'management', 'followup',
 * 'note'; '' = unspecified), [category] is the treatment/diagnosis grouping ('antibiotic',
 * 'corticosteroid', 'gold_standard', …), [population] mirrors therapy dosing, [onsetMin]/[onsetMax]
 * + [timeUnit] place complications on a real time axis, [severity] grades complications.
 * The values are data, not schema: new domains/categories need no migration.
 *
 * v7 adds generic per-step attributes (path_attr) — read separately, not carried here.
 */
data class PathStep(
    val id: Long,
    val entityId: String,
    val parentId: Long?,
    val kind: String,
    val title: String,
    val detail: String,
    val refEntityId: String?,
    val refRelation: String,
    val timingLabel: String,
    val timingSort: Double,
    val line: String,
    val reviewStatus: Int,
    val shipped: Boolean,
    val domain: String = "",
    val category: String = "",
    val population: String = "any",
    val onsetMin: Double? = null,
    val onsetMax: Double? = null,
    val timeUnit: String = "",
    val severity: String = ""
) {
    val isPhase: Boolean get() = kind == "phase"
    val isDraft: Boolean get() = reviewStatus == 0
    val isHidden: Boolean get() = reviewStatus == 2
}

/** One derived step while building a draft, before rows are written. */
class DraftStep(val kind: String, val title: String, val refEntityId: String?, val refRelation: String, val timingSort: Double) {
    val children = mutableListOf<DraftStep>()
}

/**
 * Writable store for care-path timelines (schema v5 base + v6 content + v7 attrs) in its own
 * paths.db, so user edits survive the wholesale replacement of knowledge.db on app updates. The
 * shipped knowledge.db carries the derived care-path trees as a read-only layer (KnowledgeDb):
 * shipped rows are shown by the timeline above the user's own steps and never overwritten by
 * anything stored here. The child tables (findings/doses/links/sources/attrs) hold shipped
 * curated content only; they exist here too so future local features can use the same shape.
 *
 * All methods are blocking — call them from Dispatchers.IO (see PathScreen.kt).
 */
class PathStore private constructor(private val db: SQLiteDatabase) {

    // ───────────── lifecycle ─────────────

    companion object {
        private const val TAG = "PathStore"

        // Per-condition local-path revision, bumped on every overlay write (via
        // invalidateMindStages). The Omni panel cache key includes it, so editing
        // a local step anywhere rebuilds the cached map instead of showing the
        // pre-edit tree. Process-lifetime only: panels are process-lifetime too.
        private val localPathRevisions = HashMap<String, Long>()

        @Synchronized
        fun localPathRevision(entityId: String): Long = localPathRevisions[entityId] ?: 0L

        @Synchronized
        fun bumpLocalPathRevision(entityId: String) {
            localPathRevisions[entityId] = (localPathRevisions[entityId] ?: 0L) + 1L
        }

        private const val FILE = "paths.db"
        const val SCHEMA_VERSION = 7

        private val V5_DDL = listOf(
            "CREATE TABLE IF NOT EXISTS path_step(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "entity_id TEXT NOT NULL, " +
                "parent_id INTEGER REFERENCES path_step(id) ON DELETE CASCADE, " +
                "kind TEXT NOT NULL DEFAULT 'step' CHECK(kind IN ('phase','step','note')), " +
                "title TEXT NOT NULL, " +
                "detail TEXT NOT NULL DEFAULT '', " +
                "ref_entity_id TEXT, " +
                "ref_relation TEXT NOT NULL DEFAULT 'manual', " +
                "timing_label TEXT NOT NULL DEFAULT '', " +
                "timing_sort REAL NOT NULL DEFAULT 0, " +
                "line TEXT NOT NULL DEFAULT '', " +
                "review_status INTEGER NOT NULL DEFAULT 0 CHECK(review_status IN (0,1,2)), " +
                "updated_at INTEGER NOT NULL DEFAULT 0)",
            "CREATE INDEX IF NOT EXISTS idx_path_step_entity ON path_step(entity_id, timing_sort)",
            "CREATE INDEX IF NOT EXISTS idx_path_step_parent ON path_step(parent_id)",
            "CREATE TABLE IF NOT EXISTS path_meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID"
        )

        // v6 content columns (docs/schema_v6_additions.sql). ALTER TABLE ADD COLUMN fails when the
        // column already exists, so every ALTER is gated on the live column list — this makes the
        // upgrade idempotent for any history (fresh, v5, or a v6 database).
        private val V6_COLUMNS = listOf(
            "domain TEXT NOT NULL DEFAULT ''",
            "category TEXT NOT NULL DEFAULT ''",
            "population TEXT NOT NULL DEFAULT 'any'",
            "onset_min REAL",
            "onset_max REAL",
            "time_unit TEXT NOT NULL DEFAULT ''",
            "severity TEXT NOT NULL DEFAULT ''"
        )

        private val V6_DDL = listOf(
            "CREATE INDEX IF NOT EXISTS idx_path_step_entity_time ON path_step(entity_id, domain, onset_min, timing_sort)",
            "CREATE TABLE IF NOT EXISTS path_step_finding(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "ord INTEGER NOT NULL DEFAULT 0, " +
                "text TEXT NOT NULL, " +
                "ref_entity_id TEXT, " +
                "UNIQUE(step_id, ord))",
            "CREATE INDEX IF NOT EXISTS idx_path_finding_step ON path_step_finding(step_id)",
            "CREATE TABLE IF NOT EXISTS path_step_dose(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "agent_ref TEXT, " +
                "population TEXT NOT NULL DEFAULT 'any', " +
                "route TEXT, " +
                "dose_text TEXT NOT NULL, " +
                "dose_min REAL, dose_max REAL, dose_unit TEXT, " +
                "frequency_text TEXT, duration_text TEXT, " +
                "max_single REAL, max_daily REAL, max_unit TEXT, " +
                "source_tag TEXT, " +
                "ord INTEGER NOT NULL DEFAULT 0, " +
                "UNIQUE(step_id, ord))",
            "CREATE INDEX IF NOT EXISTS idx_path_dose_step ON path_step_dose(step_id)",
            "CREATE TABLE IF NOT EXISTS path_link(" +
                "src_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "rel TEXT NOT NULL, " +
                "dst_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "note TEXT, " +
                "PRIMARY KEY(src_step_id, rel, dst_step_id))",
            "CREATE TABLE IF NOT EXISTS path_source(" +
                "step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "source TEXT NOT NULL, " +
                "locator TEXT, quote TEXT, " +
                "ord INTEGER NOT NULL DEFAULT 0, " +
                "PRIMARY KEY(step_id, ord))",
            "CREATE TABLE IF NOT EXISTS path_pack(" +
                "id TEXT PRIMARY KEY, version INTEGER NOT NULL, content_hash TEXT NOT NULL, built TEXT NOT NULL)"
        )

        // v7 generic attributes (docs/schema_v7_additions.sql): future per-step information is a
        // new key in this table — no schema change, no migration beyond creating the table.
        private val V7_DDL = listOf(
            "CREATE TABLE IF NOT EXISTS path_attr(" +
                "step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE, " +
                "key TEXT NOT NULL, " +
                "value TEXT NOT NULL, " +
                "PRIMARY KEY(step_id, key))",
            "CREATE INDEX IF NOT EXISTS idx_path_attr_key ON path_attr(key, value)"
        )

        private fun existingColumns(db: SQLiteDatabase, table: String): Set<String> {
            val cols = mutableSetOf<String>()
            db.rawQuery("PRAGMA table_info($table)", null).use { c ->
                while (c.moveToNext()) cols.add(c.getString(1))
            }
            return cols
        }

        /** Blocking: run off the main thread. */
        fun open(context: Context): PathStore? = try {
            val db = context.openOrCreateDatabase(FILE, Context.MODE_PRIVATE, null)
            // SQLite foreign-key enforcement is connection-local; schema declarations alone do
            // not activate it. Older stores are also cleaned explicitly by delete().
            db.execSQL("PRAGMA foreign_keys = ON")
            if (db.version < SCHEMA_VERSION) {
                db.beginTransaction()
                try {
                    val current = db.version
                    V5_DDL.forEach { db.execSQL(it) }
                    if (current < 6) {
                        val cols = existingColumns(db, "path_step")
                        V6_COLUMNS.forEach { col ->
                            val name = col.substringBefore(' ').trim()
                            if (!cols.contains(name)) db.execSQL("ALTER TABLE path_step ADD COLUMN $col")
                        }
                        V6_DDL.forEach { db.execSQL(it) }
                    }
                    if (current < 7) V7_DDL.forEach { db.execSQL(it) }
                    db.version = SCHEMA_VERSION
                    db.setTransactionSuccessful()
                } finally { db.endTransaction() }
            }
            PathStore(db)
        } catch (e: Exception) {
            Log.e(TAG, "care-path store unavailable; timelines stay empty", e)
            null
        }
    }

    fun close() = db.close()

    // ───────────── reads ─────────────

    private fun read(c: Cursor) = PathStep(
        id = c.getLong(0), entityId = c.getString(1),
        parentId = if (c.isNull(2)) null else c.getLong(2),
        kind = c.getString(3), title = c.getString(4), detail = c.getString(5),
        refEntityId = if (c.isNull(6)) null else c.getString(6), refRelation = c.getString(7),
        timingLabel = c.getString(8), timingSort = c.getDouble(9), line = c.getString(10),
        reviewStatus = c.getInt(11), shipped = false,
        domain = c.getString(12), category = c.getString(13), population = c.getString(14),
        onsetMin = if (c.isNull(15)) null else c.getDouble(15),
        onsetMax = if (c.isNull(16)) null else c.getDouble(16),
        timeUnit = c.getString(17), severity = c.getString(18)
    )

    private fun <T> query(sql: String, args: List<String> = emptyList(), read: (Cursor) -> T): List<T> {
        val out = mutableListOf<T>()
        db.rawQuery(sql, args.toTypedArray()).use { c -> while (c.moveToNext()) out.add(read(c)) }
        return out
    }

    private fun str(c: Cursor, i: Int): String = if (c.isNull(i)) "" else c.getString(i)

    private val STEP_COLUMNS = "id, entity_id, parent_id, kind, title, detail, ref_entity_id, ref_relation, " +
        "timing_label, timing_sort, line, review_status, domain, category, population, onset_min, onset_max, time_unit, severity"

    /** Local steps of one condition, ordered by timing_sort then insertion id. */
    fun localSteps(entityId: String): List<PathStep> = query(
        "SELECT $STEP_COLUMNS FROM path_step WHERE entity_id = ? ORDER BY timing_sort, id", listOf(entityId)
    ) { read(it) }

    fun step(id: Long): PathStep? = query(
        "SELECT $STEP_COLUMNS FROM path_step WHERE id = ?", listOf(id.toString())
    ) { read(it) }.firstOrNull()

    /** True when at least one local row exists for the condition. */
    fun hasAny(entityId: String): Boolean = query(
        "SELECT 1 FROM path_step WHERE entity_id = ? LIMIT 1", listOf(entityId)
    ) { 1 }.isNotEmpty()

    /** Number of local draft rows (review_status = 0) for the condition, for the draft banner. */
    fun draftCount(entityId: String): Int = query(
        "SELECT COUNT(*) FROM path_step WHERE entity_id = ? AND review_status = 0", listOf(entityId)
    ) { c -> c.getInt(0) }.first()

    // ───────────── draft derivation ─────────────

    /**
     * Draft structure derived from the condition's existing relations — nothing is invented:
     * phases for "Recognise and confirm" (linked organisms, CAUSED_BY) and "Treat" (linked
     * therapies, TREATED_BY), one child step per link, all stored as review_status = 0.
     *
     * This is the thin fallback only: since v29 the shipped database carries the full derived
     * care-path trees (tools/carepath.py), and [ensureDraft] keeps the local layer empty while
     * shipped rows exist, so this rarely runs.
     */
    fun deriveDraft(k: KnowledgeRepository, entityId: String): List<DraftStep> {
        val phases = mutableListOf<DraftStep>()
        val orgs = k.related(entityId, "CAUSED_BY", 8)
        if (orgs.isNotEmpty()) {
            val p = DraftStep("phase", "Recognise and confirm", null, "manual", 0.0)
            orgs.forEachIndexed { i, r ->
                p.children.add(DraftStep("step", "Consider or exclude ${r.name}", r.id, "CAUSED_BY", (i + 1) * 10.0))
            }
            phases.add(p)
        }
        val treatments = k.related(entityId, "TREATED_BY", 16)
        if (treatments.isNotEmpty()) {
            val p = DraftStep("phase", "Treat", null, "manual", 1000.0)
            treatments.forEachIndexed { i, r ->
                val verb = when (r.type) {
                    "DRG" -> "Treat with"
                    "CLS" -> "Consider class"
                    else -> "Address"
                }
                p.children.add(DraftStep("step", "$verb ${r.name}", r.id, "TREATED_BY", (i + 1) * 10.0))
            }
            phases.add(p)
        }
        return phases
    }

    /**
     * Creates the draft for [entityId] unless rows already exist locally or shipped rows are
     * present (the shipped tree replaces the need for a thin local derivation).
     */
    fun ensureDraft(k: KnowledgeRepository, entityId: String) {
        if (hasAny(entityId)) return
        if (k.pathSteps(entityId).isNotEmpty()) return
        replaceDraft(k, entityId)
    }

    /** Replaces all local rows of the condition with a freshly derived draft (user rows are lost). */
    fun replaceDraft(k: KnowledgeRepository, entityId: String) {
        val draft = deriveDraft(k, entityId)
        val now = System.currentTimeMillis() / 1000
        db.beginTransaction()
        try {
            db.delete("path_step", "entity_id = ?", arrayOf(entityId))
            draft.forEach { phase ->
                val pid = db.insert("path_step", null, cv(entityId, null, phase.kind, phase.title, "", null, phase.refRelation, "", phase.timingSort, now))
                phase.children.forEach { ch ->
                    db.insert("path_step", null, cv(entityId, pid, ch.kind, ch.title, "", ch.refEntityId, ch.refRelation, "", ch.timingSort, now))
                }
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        // v41: the mind-tree stages cache is keyed by condition — drop this
        // condition's entry so the next render rebuilds it from the new rows.
        invalidateMindStages(entityId)
    }

    // ───────────── writes ─────────────

    private fun cv(
        entityId: String, parentId: Long?, kind: String, title: String, detail: String,
        refEntityId: String?, refRelation: String, timingLabel: String, timingSort: Double,
        now: Long, line: String = ""
    ): ContentValues = ContentValues().apply {
        put("entity_id", entityId)
        if (parentId == null) putNull("parent_id") else put("parent_id", parentId)
        put("kind", kind)
        put("title", title)
        put("detail", detail)
        if (refEntityId == null) putNull("ref_entity_id") else put("ref_entity_id", refEntityId)
        put("ref_relation", refRelation)
        put("timing_label", timingLabel)
        put("timing_sort", timingSort)
        put("line", line)
        put("updated_at", now)
    }

    private fun nextSort(entityId: String, parentId: Long?): Double {
        val sql = "SELECT COALESCE(MAX(timing_sort), -10) FROM path_step WHERE entity_id = ? AND parent_id IS " +
            (if (parentId == null) "NULL" else "?")
        val args = if (parentId == null) listOf(entityId) else listOf(entityId, parentId.toString())
        return (query(sql, args) { c -> c.getDouble(0) }.firstOrNull() ?: 0.0) + 10.0
    }

    /** Appends a step (or phase) under [parentId]; returns the new row id. */
    fun addStep(
        entityId: String, parentId: Long?, kind: String, title: String,
        detail: String, timingLabel: String, line: String, refEntityId: String?
    ): Long {
        val now = System.currentTimeMillis() / 1000
        val id = db.insert("path_step", null, cv(entityId, parentId, kind, title, detail, refEntityId, "manual", timingLabel, nextSort(entityId, parentId), now, line))
        check(id != -1L) { "Could not insert care-path step" }
        invalidateMindStages(entityId)
        return id
    }

    /** Updates the editable text fields of a local step. */
    fun setText(id: Long, title: String, detail: String, timingLabel: String, line: String) {
        val entityId = step(id)?.entityId
        val now = System.currentTimeMillis() / 1000
        val c = ContentValues().apply {
            put("title", title); put("detail", detail); put("timing_label", timingLabel)
            put("line", line); put("updated_at", now)
        }
        db.update("path_step", c, "id = ?", arrayOf(id.toString()))
        entityId?.let { invalidateMindStages(it) }
    }

    /** 0 = draft, 1 = confirmed, 2 = hidden. */
    fun setReview(id: Long, status: Int) {
        val entityId = step(id)?.entityId
        val c = ContentValues().apply {
            put("review_status", status); put("updated_at", System.currentTimeMillis() / 1000)
        }
        db.update("path_step", c, "id = ?", arrayOf(id.toString()))
        entityId?.let { invalidateMindStages(it) }
    }

    /** Moves a step one position up (delta = -1) or down (delta = +1) among its siblings. */
    fun move(id: Long, delta: Int): Boolean {
        val s = step(id) ?: return false
        val siblings = localSteps(s.entityId).filter { it.parentId == s.parentId }
        val i = siblings.indexOfFirst { it.id == id }
        val j = i + delta
        if (i < 0 || j < 0 || j >= siblings.size) return false
        val other = siblings[j]
        val now = System.currentTimeMillis() / 1000
        // When both siblings carry the same sort value, ordering falls back to the row id and a
        // plain swap would be a no-op — nudge the moved step instead.
        val mineSort = if (s.timingSort == other.timingSort) other.timingSort + delta * 5.0 else other.timingSort
        val mine = ContentValues().apply { put("timing_sort", mineSort); put("updated_at", now) }
        val theirs = ContentValues().apply { put("timing_sort", s.timingSort); put("updated_at", now) }
        db.beginTransaction()
        try {
            db.update("path_step", mine, "id = ?", arrayOf(s.id.toString()))
            db.update("path_step", theirs, "id = ?", arrayOf(other.id.toString()))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        invalidateMindStages(s.entityId)
        return true
    }

    /** Deletes a local step and everything below it in the tree. */
    fun delete(id: Long) {
        val entityId = step(id)?.entityId
        val doomed = mutableSetOf<Long>()
        doomed.add(id)
        var frontier = listOf(id.toString())
        while (frontier.isNotEmpty()) {
            val ph = List(frontier.size) { "?" }.joinToString(",")
            val next = query("SELECT id FROM path_step WHERE parent_id IN ($ph)", frontier) { c -> c.getLong(0).toString() }
                .filter { it !in frontier }
            next.forEach { doomed.add(it.toLong()) }
            frontier = next
        }
        val ph = List(doomed.size) { "?" }.joinToString(",")
        val args = doomed.map { it.toString() }.toTypedArray()
        db.beginTransaction()
        try {
            // Explicit cleanup keeps databases created before the cascade constraints correct.
            listOf("path_step_finding", "path_step_dose", "path_source", "path_attr").forEach { table ->
                db.delete(table, "step_id IN ($ph)", args)
            }
            db.delete("path_link", "src_step_id IN ($ph) OR dst_step_id IN ($ph)", arrayOf(*args, *args))
            check(db.delete("path_step", "id IN ($ph)", args) > 0) { "Care-path step not found" }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        entityId?.let { invalidateMindStages(it) }
    }
}
