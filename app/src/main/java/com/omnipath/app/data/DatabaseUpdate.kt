package com.omnipath.app.data

import com.omnipath.app.core.MainActivity
import com.omnipath.app.ui.toast

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.Base64
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/**
 * Controlled incremental database updates (v61 section 6D).
 *
 * A delta package is a ZIP with manifest.json + delta.json, produced by
 * tools/db_update.py. The manifest pins the exact source/target build,
 * schema, monotonic pack sequence, payload SHA-256 and the clinical entities
 * whose information changed. Applying works on a staging copy, verifies
 * SQLite integrity and foreign keys, then atomically swaps the database and
 * retains knowledge.db.previous for rollback.
 *
 * User data is not in knowledge.db: bookmarks/history/recents live in
 * SharedPreferences and care-path edits in paths.db. This updater never
 * opens those stores; callers may pass their files for before/after hashing.
 *
 * There is deliberately no invented update server or INTERNET permission.
 * Packages arrive through a trusted channel (signed app release, or a file
 * the user imports in Settings) and are staged to apply on next launch,
 * before the database is opened. See docs/DATABASE_UPDATES.md.
 */
data class DatabaseIdentity(
    val buildId: String,
    val schemaVersion: Int,
    val seq: Int,
    val packId: String = ""
)

data class DatabaseUpdateManifest(
    val fromBuildId: String,
    val toBuildId: String,
    val fromSeq: Int,
    val toSeq: Int,
    val schemaVersion: Int,
    val built: String,
    val operationCount: Int,
    val payloadSha256: String,
    val payloadSize: Long,
    val clinicalChanges: JSONObject,
    val contentPack: JSONObject?,
    val raw: JSONObject
) {
    /** Short human-readable identification of changed clinical information. */
    fun clinicalChangeSummary(): String {
        val count = clinicalChanges.optInt("changed_entity_count", 0)
        val entities = clinicalChanges.optJSONArray("changed_entities") ?: JSONArray()
        val names = (0 until minOf(entities.length(), 5)).mapNotNull { i ->
            entities.optJSONObject(i)?.optString("name")?.takeIf { it.isNotBlank() }
        }
        return buildString {
            append(count).append(if (count == 1) " clinical entry changed" else " clinical entries changed")
            if (names.isNotEmpty()) {
                append(": ").append(names.joinToString(", "))
                if (count > names.size) append(", and ").append(count - names.size).append(" more")
            }
            append('.')
        }
    }
}

enum class DatabaseUpdateDecision { UP_TO_DATE, UPDATE_AVAILABLE, INCOMPATIBLE }

data class DatabaseUpdateCheck(
    val decision: DatabaseUpdateDecision,
    val reason: String,
    val manifest: DatabaseUpdateManifest
)

data class DatabaseUpdateResult(
    val fromBuildId: String,
    val toBuildId: String,
    val toSeq: Int,
    val operationCount: Int,
    val clinicalChangeSummary: String,
    val rollbackAvailable: Boolean
)

class DatabaseUpdateException(message: String) : Exception(message)

object DatabaseUpdatePackage {
    const val FORMAT_VERSION = 1
    private const val MANIFEST_NAME = "manifest.json"
    private const val DELTA_NAME = "delta.json"

    // Content tables only, never user data. Clinical gate tables
    // (clinical_review, clinical_review_event, dose_validation) are excluded:
    // a delta must never promote doses/reviews to verified (QA HOLD 2026-12-24);
    // they change only via a full signed database/app release.
    const val MAX_PACKAGE_BYTES = 64L * 1024 * 1024
    const val MAX_DELTA_BYTES = 64 * 1024 * 1024
    val ALLOWED_TABLES = setOf(
        "k_entity_type", "k_identity", "k_entity", "k_entity_alias", "entity_redirect",
        "external_identity", "source", "assertion", "term", "term_alias", "k_entity_facet",
        "content_blob", "section_pack", "k_section", "perspective", "organism_doc",
        "rel_inverse", "k_edge", "care_path", "path_node", "path_node_finding",
        "path_node_dose", "source_locator_pair", "path_node_source", "path_node_attr", "path_node_link",
        "k_system", "k_layer", "o_entity", "o_section", "o_facet", "o_edge", "o_path_node",
        "o_organism_doc", "k_document", "k_order_system", "k_entity_order", "k_field_registry", "text_dict"
    )

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(1 shl 20)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun parseManifest(json: String): DatabaseUpdateManifest {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            throw DatabaseUpdateException("Update manifest is not valid JSON")
        }
        if (root.optInt("format_version", -1) != FORMAT_VERSION) {
            throw DatabaseUpdateException("Unsupported database update format")
        }
        if (root.optString("kind") != "omnipath-database-delta") {
            throw DatabaseUpdateException("Not an OmniPath database update package")
        }
        val payload = root.optJSONObject("payload")
            ?: throw DatabaseUpdateException("Update manifest has no payload")
        if (payload.optString("file") != DELTA_NAME) {
            throw DatabaseUpdateException("Update payload name mismatch")
        }
        return DatabaseUpdateManifest(
            fromBuildId = root.optString("from_build_id"),
            toBuildId = root.optString("to_build_id"),
            fromSeq = root.optInt("from_seq", -1),
            toSeq = root.optInt("to_seq", -1),
            schemaVersion = root.optInt("schema_version", -1),
            built = root.optString("built"),
            operationCount = root.optInt("operation_count", -1),
            payloadSha256 = payload.optString("sha256"),
            payloadSize = payload.optLong("size", -1),
            clinicalChanges = root.optJSONObject("clinical_changes") ?: JSONObject(),
            contentPack = root.optJSONObject("content_pack"),
            raw = root
        )
    }

    /** Reads and fully verifies a package; returns manifest + delta JSON. */
    fun readVerified(packageFile: File): Pair<DatabaseUpdateManifest, JSONObject> {
        if (packageFile.length() > MAX_PACKAGE_BYTES) {
            throw DatabaseUpdateException("Update package exceeds size cap")
        }
        val entries = mutableMapOf<String, ByteArray>()
        try {
            ZipFile(packageFile).use { zip ->
                val names = zip.entries().toList().map { it.name }
                if (names.sorted() != listOf(DELTA_NAME, MANIFEST_NAME).sorted()) {
                    throw DatabaseUpdateException(
                        "Update package must contain exactly manifest.json and delta.json")
                }
                for (name in names) {
                    entries[name] = zip.getInputStream(zip.getEntry(name)).use { it.readBytes() }
                }
            }
        } catch (e: DatabaseUpdateException) {
            throw e
        } catch (e: Exception) {
            throw DatabaseUpdateException("Cannot read update package: ${e.message}")
        }
        val manifest = parseManifest(entries.getValue(MANIFEST_NAME).toString(Charsets.UTF_8))
        val deltaBytes = entries.getValue(DELTA_NAME)
        if (deltaBytes.size > MAX_DELTA_BYTES) {
            throw DatabaseUpdateException("Update payload exceeds size cap")
        }
        if (deltaBytes.size.toLong() != manifest.payloadSize) {
            throw DatabaseUpdateException("Update payload size mismatch")
        }
        if (sha256(deltaBytes) != manifest.payloadSha256) {
            throw DatabaseUpdateException("Update payload SHA-256 mismatch")
        }
        val delta = try {
            JSONObject(deltaBytes.toString(Charsets.UTF_8))
        } catch (e: Exception) {
            throw DatabaseUpdateException("Update delta is not valid JSON")
        }
        if (delta.optInt("format_version", -1) != FORMAT_VERSION) {
            throw DatabaseUpdateException("Unsupported database delta format")
        }
        val operations = delta.optJSONArray("operations")
            ?: throw DatabaseUpdateException("Update delta has no operations")
        if (operations.length() != manifest.operationCount) {
            throw DatabaseUpdateException("Update operation count does not match manifest")
        }
        for (i in 0 until operations.length()) {
            val op = operations.optJSONObject(i)
                ?: throw DatabaseUpdateException("Invalid update operation")
            val table = op.optString("table")
            if (table !in ALLOWED_TABLES) {
                throw DatabaseUpdateException("Update touches a non-allow-listed table: $table")
            }
            if (op.optString("op") !in setOf("upsert", "delete")) {
                throw DatabaseUpdateException("Unknown update operation")
            }
            if ((op.optJSONObject("key")?.length() ?: 0) == 0) {
                throw DatabaseUpdateException("Update operation without key for $table")
            }
            if (op.optString("op") == "upsert" && op.optJSONObject("row") == null) {
                throw DatabaseUpdateException("Upsert without row for $table")
            }
        }
        return manifest to delta
    }

    fun check(current: DatabaseIdentity, manifest: DatabaseUpdateManifest): DatabaseUpdateCheck =
        when {
            current.buildId == manifest.toBuildId -> DatabaseUpdateCheck(
                DatabaseUpdateDecision.UP_TO_DATE, "Already on the target database build", manifest)
            current.schemaVersion != manifest.schemaVersion -> DatabaseUpdateCheck(
                DatabaseUpdateDecision.INCOMPATIBLE,
                "Schema mismatch; a full database/app update is required", manifest)
            current.buildId != manifest.fromBuildId -> DatabaseUpdateCheck(
                DatabaseUpdateDecision.INCOMPATIBLE,
                "This delta does not start from the installed database build", manifest)
            manifest.toSeq <= current.seq -> DatabaseUpdateCheck(
                DatabaseUpdateDecision.INCOMPATIBLE,
                "This delta is not newer than the installed database", manifest)
            else -> DatabaseUpdateCheck(
                DatabaseUpdateDecision.UPDATE_AVAILABLE,
                "Delta applies to the installed database", manifest)
        }
}

object DatabaseUpdater {
    private const val TAG = "DatabaseUpdate"
    const val PENDING_FILE = "pending-database-update.zip"
    const val FAILED_FILE = "failed-database-update.zip"

    fun identity(databaseFile: File): DatabaseIdentity {
        val db = SQLiteDatabase.openDatabase(
            databaseFile.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val meta = mutableMapOf<String, String>()
            db.rawQuery("SELECT key, value FROM meta", null).use { c ->
                while (c.moveToNext()) meta[c.getString(0)] = c.getString(1) ?: ""
            }
            var packId = ""
            var packSeq = 1
            db.rawQuery(
                "SELECT pack_id, seq FROM content_pack WHERE status='active' " +
                    "ORDER BY seq DESC LIMIT 1", null).use { c ->
                if (c.moveToFirst()) {
                    packId = c.getString(0) ?: ""
                    packSeq = c.getInt(1)
                }
            }
            val buildId = meta["build_id"].orEmpty()
            if (buildId.isBlank()) throw DatabaseUpdateException("Database has no build_id")
            return DatabaseIdentity(
                buildId = buildId,
                schemaVersion = meta["schema"]?.toIntOrNull() ?: db.version,
                seq = meta["build_seq"]?.toIntOrNull() ?: packSeq,
                packId = packId
            )
        } finally {
            db.close()
        }
    }

    fun identityOrNull(databaseFile: File): DatabaseIdentity? =
        if (!databaseFile.exists()) null else try {
            identity(databaseFile)
        } catch (e: Exception) {
            Log.e(TAG, "installed database identity unreadable", e)
            null
        }

    private fun tableColumnsAndPk(db: SQLiteDatabase, table: String): Pair<List<String>, List<String>> {
        val columns = mutableListOf<String>()
        val pk = mutableListOf<Pair<Int, String>>()
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            while (c.moveToNext()) {
                columns.add(c.getString(1))
                val pkIndex = c.getInt(5)
                if (pkIndex > 0) pk.add(pkIndex to c.getString(1))
            }
        }
        if (columns.isEmpty()) throw DatabaseUpdateException("Missing table: $table")
        if (pk.isEmpty()) throw DatabaseUpdateException("Table has no primary key: $table")
        return columns to pk.sortedBy { it.first }.map { it.second }
    }

    private fun decodeValue(value: Any?): Any? = when {
        value == null || value == JSONObject.NULL -> null
        value is JSONObject && value.length() == 1 && value.has("\$blob") ->
            Base64.decode(value.optString("\$blob"), Base64.DEFAULT)
        value is Int -> value.toLong()
        else -> value
    }

    private fun jsonObjectMap(obj: JSONObject): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            out[key] = decodeValue(obj.opt(key))
        }
        return out
    }

    private fun validate(databaseFile: File) {
        val db = SQLiteDatabase.openDatabase(
            databaseFile.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val problems = mutableListOf<String>()
            db.rawQuery("PRAGMA integrity_check", null).use { c ->
                while (c.moveToNext()) {
                    val row = c.getString(0) ?: ""
                    if (row != "ok" && !row.contains("inverted index")) problems.add(row)
                }
            }
            if (problems.isNotEmpty()) {
                throw DatabaseUpdateException("Database integrity check failed: ${problems.first()}")
            }
            db.rawQuery("PRAGMA foreign_key_check", null).use { c ->
                if (c.moveToFirst()) {
                    throw DatabaseUpdateException("Database foreign-key check failed")
                }
            }
        } finally {
            db.close()
        }
    }

    private fun applyOperations(
        db: SQLiteDatabase,
        manifest: DatabaseUpdateManifest,
        delta: JSONObject
    ) {
        db.execSQL("PRAGMA foreign_keys = OFF")
        db.beginTransaction()
        try {
            val operations = delta.getJSONArray("operations")
            for (i in 0 until operations.length()) {
                val op = operations.getJSONObject(i)
                val table = op.getString("table")
                val (columns, pk) = tableColumnsAndPk(db, table)
                val key = jsonObjectMap(op.getJSONObject("key"))
                if (key.keys != pk.toSet()) {
                    throw DatabaseUpdateException("Key mismatch for $table")
                }
                if (op.getString("op") == "delete") {
                    val where = pk.joinToString(" AND ") { "\"$it\" IS ?" }
                    db.execSQL(
                        "DELETE FROM \"$table\" WHERE $where",
                        pk.map { key[it] }.toTypedArray())
                } else {
                    val row = jsonObjectMap(op.getJSONObject("row"))
                    if (row.keys != columns.toSet()) {
                        throw DatabaseUpdateException("Row shape mismatch for $table")
                    }
                    val placeholders = columns.joinToString(", ") { "?" }
                    db.execSQL(
                        "INSERT OR REPLACE INTO \"$table\" " +
                            "(${columns.joinToString(", ") { "\"$it\"" }}) VALUES ($placeholders)",
                        columns.map { row[it] }.toTypedArray())
                }
                db.execSQL(
                    "INSERT INTO k_change_log(pack_seq, table_name, row_key, op, content_hash) " +
                        "VALUES (?, ?, ?, ?, ?)",
                    arrayOf<Any?>(
                        manifest.toSeq.toLong(), table,
                        pk.joinToString("|") { key[it].toString() },
                        op.getString("op"), op.optString("row_hash")))
            }
            manifest.contentPack?.let { pack ->
                db.execSQL("UPDATE content_pack SET status='retired' WHERE status='active'")
                db.execSQL(
                    "INSERT OR REPLACE INTO content_pack VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    arrayOf<Any?>(
                        pack.optString("pack_id"), pack.optInt("schema_version").toLong(),
                        pack.optInt("seq").toLong(), pack.optString("pack_kind"),
                        pack.optString("parent_pack_id").takeIf { it.isNotBlank() },
                        pack.optString("content_hash"), pack.optString("built_at"),
                        pack.optString("generator"), pack.optString("status")))
            }
            for ((key, value) in listOf(
                "build_id" to manifest.toBuildId,
                "build_seq" to manifest.toSeq.toString(),
                "schema" to manifest.schemaVersion.toString(),
                "built" to manifest.built
            )) {
                db.execSQL(
                    "INSERT OR REPLACE INTO meta(key, value) VALUES (?, ?)",
                    arrayOf<Any?>(key, value))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Applies a verified package atomically. The previous database is kept
     * as `<database>.previous`; any failure before the swap leaves the
     * installed database untouched.
     */
    fun apply(
        databaseFile: File,
        packageFile: File,
        userDataFiles: List<File> = emptyList()
    ): DatabaseUpdateResult {
        val (manifest, delta) = DatabaseUpdatePackage.readVerified(packageFile)
        val current = identity(databaseFile)
        val check = DatabaseUpdatePackage.check(current, manifest)
        if (check.decision != DatabaseUpdateDecision.UPDATE_AVAILABLE) {
            throw DatabaseUpdateException("Update not applicable: ${check.reason}")
        }
        val userHashes = userDataFiles.filter { it.exists() }
            .associateWith { DatabaseUpdatePackage.sha256(it) }
        val directory = databaseFile.absoluteFile.parentFile
            ?: throw DatabaseUpdateException("Database has no parent directory")
        directory.mkdirs()
        val staging = File.createTempFile(".knowledge-update-", ".db", directory)
        val backup = File(databaseFile.path + ".previous")
        try {
            databaseFile.inputStream().use { input ->
                staging.outputStream().use { output -> input.copyTo(output) }
            }
            val db = SQLiteDatabase.openDatabase(
                staging.path, null, SQLiteDatabase.OPEN_READWRITE)
            try {
                applyOperations(db, manifest, delta)
            } finally {
                db.close()
            }
            validate(staging)
            val staged = identity(staging)
            if (staged.buildId != manifest.toBuildId || staged.seq != manifest.toSeq) {
                throw DatabaseUpdateException("Staged database identity does not match manifest")
            }
            if (backup.exists()) backup.delete()
            check(databaseFile.renameTo(backup)) { "Could not preserve previous database" }
            if (!staging.renameTo(databaseFile)) {
                backup.renameTo(databaseFile)
                throw DatabaseUpdateException("Could not move updated database into place")
            }
            for ((file, before) in userHashes) {
                if (!file.exists() || DatabaseUpdatePackage.sha256(file) != before) {
                    rollback(databaseFile)
                    throw DatabaseUpdateException(
                        "User data changed during update; rolled back: ${file.name}")
                }
            }
        } catch (e: Exception) {
            if (staging.exists()) staging.delete()
            if (e is DatabaseUpdateException) throw e
            throw DatabaseUpdateException("Database update failed: ${e.message}")
        }
        return DatabaseUpdateResult(
            fromBuildId = manifest.fromBuildId,
            toBuildId = manifest.toBuildId,
            toSeq = manifest.toSeq,
            operationCount = manifest.operationCount,
            clinicalChangeSummary = manifest.clinicalChangeSummary(),
            rollbackAvailable = backup.exists()
        )
    }

    /** Restores `<database>.previous`; reversible (the replaced DB becomes .previous). */
    fun rollback(databaseFile: File): DatabaseIdentity {
        val backup = File(databaseFile.path + ".previous")
        if (!backup.exists()) {
            throw DatabaseUpdateException("No previous database available for rollback")
        }
        validate(backup)
        val failed = File(databaseFile.path + ".failed")
        if (failed.exists()) failed.delete()
        if (databaseFile.exists()) {
            check(databaseFile.renameTo(failed)) { "Could not set current database aside" }
        }
        if (!backup.renameTo(databaseFile)) {
            if (failed.exists()) failed.renameTo(databaseFile)
            throw DatabaseUpdateException("Could not restore previous database")
        }
        if (failed.exists()) failed.renameTo(backup)
        return identity(databaseFile)
    }

    /** Copies a user-picked package into private storage for next-launch apply. */
    fun stagePending(context: Context, uri: Uri): DatabaseUpdateManifest {
        val pending = File(context.filesDir, PENDING_FILE)
        val tmp = File(context.filesDir, "$PENDING_FILE.tmp")
        context.contentResolver.openInputStream(uri)?.use { input ->
            tmp.outputStream().use { output -> input.copyTo(output) }
        } ?: throw DatabaseUpdateException("Could not read the selected update package")
        val manifest = try {
            DatabaseUpdatePackage.readVerified(tmp).first
        } catch (e: Exception) {
            tmp.delete()
            throw e
        }
        if (pending.exists()) pending.delete()
        check(tmp.renameTo(pending)) { "Could not stage database update" }
        return manifest
    }

    /**
     * Applies a staged package before the database is opened. A failed
     * package is quarantined and the installed database is left untouched,
     * so a bad update can never block offline use.
     */
    fun applyPendingIfAny(context: Context, databaseFile: File): DatabaseUpdateResult? {
        val pending = File(context.filesDir, PENDING_FILE)
        if (!pending.exists()) return null
        return try {
            val userData = listOf(context.getDatabasePath("paths.db"))
            val result = apply(databaseFile, pending, userData)
            pending.delete()
            context.getSharedPreferences("knowledge_meta", Context.MODE_PRIVATE).edit()
                .putString("version", result.toBuildId)
                .putString("last_update_summary", result.clinicalChangeSummary)
                .putString("last_update_build", result.toBuildId)
                .apply()
            Log.i(TAG, "applied database update to ${result.toBuildId}: " +
                result.clinicalChangeSummary)
            result
        } catch (e: Exception) {
            Log.e(TAG, "pending database update failed; installed database kept", e)
            val failed = File(context.filesDir, FAILED_FILE)
            if (failed.exists()) failed.delete()
            pending.renameTo(failed)
            context.getSharedPreferences("knowledge_meta", Context.MODE_PRIVATE).edit()
                .putString("last_update_error", e.message ?: "Database update failed")
                .apply()
            null
        }
    }
}

/** Settings entry point: pick a delta package; it applies on next launch. */
internal fun MainActivity.launchDatabaseUpdateImport() {
    try {
        startActivityForResult(
            Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                    "application/zip", "application/x-zip-compressed",
                    "application/octet-stream"))
                addCategory(Intent.CATEGORY_OPENABLE)
            },
            DATABASE_UPDATE_REQUEST
        )
    } catch (e: Exception) {
        toast("No file picker is available on this device")
    }
}

internal const val DATABASE_UPDATE_REQUEST = 9002
