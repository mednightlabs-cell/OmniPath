package com.omnipath.app.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * Data-migration bridge for the applicationId rename
 * com.pathogenguide.app -> com.omnipath.app (v61 Phase 1, map section 8).
 *
 * A new applicationId is a different app: it cannot read the old app's private
 * sandbox. This bridge therefore moves user data through a user-controlled
 * bundle file (Storage Access Framework / share sheet):
 *
 *  - Step A (bridge release under the OLD applicationId): ship this file in
 *    the old app and offer [exportBundle] / [writeExportToUri] so existing
 *    users can save a bundle before the new identity exists.
 *  - Step B (new app, com.omnipath.app): first-run import offers
 *    [readImportFromUri] / [importBundle]. The bundle is validated (version,
 *    SHA-256 checksum, per-table and per-key counts) before any live data is
 *    touched; the paths.db tables are replaced in one transaction, so a
 *    corrupt or partial bundle rolls back with no partial state; re-running
 *    an import replaces rather than duplicates (idempotent). A pre-import
 *    backup of paths.db and both preference files is kept in filesDir.
 *  - Cutover: the old app stays installed until the user confirms the new
 *    app shows their data; only then is uninstalling the old app suggested.
 *
 * Migrated user data: paths.db (8 tables), activity preferences
 * (bookmarks/history/recent ordered lists, mainCat, dark, browseByExpanded,
 * exploreSort) and theme_prefs. The shipped knowledge.db is not user data
 * and is not migrated.
 *
 * All functions are blocking: call them off the main thread.
 */
object MigrationBridge {

    /** Intentional legacy reference: the pre-rename applicationId. */
    const val LEGACY_APPLICATION_ID = "com.pathogenguide.app"
    const val BUNDLE_VERSION = 1
    const val BUNDLE_MIME = "application/json"
    const val SUGGESTED_FILE_NAME = "omnipath-migration-bundle.json"

    private val TABLES = listOf(
        "path_step", "path_meta", "path_step_finding", "path_step_dose",
        "path_link", "path_source", "path_pack", "path_attr"
    )

    // Activity preferences live in the file Android derives from the activity
    // class simple name ("MainActivity"); the simple name is unchanged by the
    // package move, so the same file name is used on both sides.
    private const val ACTIVITY_PREFS = "MainActivity"
    private const val THEME_PREFS = "theme_prefs"
    private val ACTIVITY_KEYS = listOf(
        "bookmarks", "bookmarks_v2", "history", "history_v2",
        "recent", "recent_v2", "mainCat", "dark", "browseByExpanded", "exploreSort"
    )

    data class MigrationResult(
        val tableCounts: Map<String, Int>,
        val preferenceCounts: Map<String, Int>,
        val backupDir: String?
    )

    // ───────────── export (Step A, old applicationId) ─────────────

    fun exportBundle(context: Context): String {
        val payload = JSONObject()
        val tables = JSONObject()
        val dbFile = context.getDatabasePath("paths.db")
        if (dbFile.exists()) {
            val db = SQLiteDatabase.openDatabase(
                dbFile.path, null, SQLiteDatabase.OPEN_READONLY
            )
            try {
                for (table in TABLES) tables.put(table, readTable(db, table))
            } finally {
                db.close()
            }
        } else {
            for (table in TABLES) tables.put(table, JSONArray())
        }
        payload.put("tables", tables)
        val prefs = JSONObject()
        prefs.put(ACTIVITY_PREFS, readPrefs(context, ACTIVITY_PREFS, ACTIVITY_KEYS))
        prefs.put(THEME_PREFS, readPrefs(context, THEME_PREFS, null))
        payload.put("preferences", prefs)

        val payloadText = payload.toString()
        val manifest = JSONObject()
            .put("bundleVersion", BUNDLE_VERSION)
            .put("sourceApplicationId", context.packageName)
            .put("exportedAt", System.currentTimeMillis())
            .put("tableCounts", countsOf(tables))
            .put("preferenceCounts", JSONObject()
                .put(ACTIVITY_PREFS, prefs.getJSONObject(ACTIVITY_PREFS).length())
                .put(THEME_PREFS, prefs.getJSONObject(THEME_PREFS).length()))
        return JSONObject()
            .put("manifest", manifest)
            .put("payload", payloadText)
            .put("sha256", sha256(payloadText))
            .toString()
    }

    fun writeExportToUri(context: Context, uri: Uri) {
        val text = exportBundle(context)
        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
        } ?: throw IllegalStateException("Cannot open export destination")
    }

    // ───────────── import (Step B, new applicationId) ─────────────

    fun readImportFromUri(context: Context, uri: Uri): MigrationResult {
        val text = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(Charsets.UTF_8)
        } ?: throw IllegalStateException("Cannot open import bundle")
        return importBundle(context, text)
    }

    fun importBundle(context: Context, bundleText: String): MigrationResult {
        // Validate everything before touching live data.
        val bundle = JSONObject(bundleText)
        val manifest = bundle.getJSONObject("manifest")
        require(manifest.getInt("bundleVersion") == BUNDLE_VERSION) {
            "Unsupported migration bundle version"
        }
        val sourceApplicationId = manifest.optString("sourceApplicationId")
        require(
            sourceApplicationId == LEGACY_APPLICATION_ID ||
                sourceApplicationId == context.packageName
        ) {
            "Migration bundle is from a different app ($sourceApplicationId)"
        }
        val payloadText = bundle.getString("payload")
        require(sha256(payloadText) == bundle.getString("sha256")) {
            "Migration bundle checksum mismatch"
        }
        val payload = JSONObject(payloadText)
        val tables = payload.getJSONObject("tables")
        val expectedCounts = manifest.getJSONObject("tableCounts")
        val tableCounts = LinkedHashMap<String, Int>()
        for (table in TABLES) {
            val rows = tables.optJSONArray(table) ?: JSONArray()
            require(rows.length() == expectedCounts.optInt(table, -1)) {
                "Migration bundle row count mismatch for $table"
            }
            tableCounts[table] = rows.length()
        }
        val prefs = payload.getJSONObject("preferences")
        val expectedPrefCounts = manifest.getJSONObject("preferenceCounts")
        val preferenceCounts = LinkedHashMap<String, Int>()
        for (name in listOf(ACTIVITY_PREFS, THEME_PREFS)) {
            val entries = prefs.optJSONObject(name) ?: JSONObject()
            require(entries.length() == expectedPrefCounts.optInt(name, -1)) {
                "Migration bundle preference count mismatch for $name"
            }
            preferenceCounts[name] = entries.length()
        }

        val backupDir = backupCurrentData(context)

        // Ensure the current schema exists, then replace table contents in a
        // single transaction: failure anywhere rolls back to the prior state.
        PathStore.open(context)
        val dbFile = context.getDatabasePath("paths.db")
        val db = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            db.execSQL("PRAGMA foreign_keys = OFF")
            db.beginTransaction()
            try {
                for (table in TABLES.asReversed()) db.delete(table, null, null)
                for (table in TABLES) {
                    val rows = tables.optJSONArray(table) ?: JSONArray()
                    for (i in 0 until rows.length()) {
                        db.insertOrThrow(table, null, rowValues(rows.getJSONObject(i)))
                    }
                    val stored = countRows(db, table)
                    require(stored == tableCounts[table]) {
                        "Imported row count mismatch for $table"
                    }
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        } finally {
            db.close()
        }

        // Preferences after the database commit; values are replaced key by
        // key, so re-running the same import is idempotent.
        // Activity prefs: remove migrated keys absent from the bundle (exact
        // replace for the migrated set) but keep non-migrated keys such as
        // guided-tour state. Theme prefs are wholly user theme state, so
        // they are cleared and rewritten exactly.
        writePrefs(
            context, ACTIVITY_PREFS,
            prefs.optJSONObject(ACTIVITY_PREFS) ?: JSONObject(), ACTIVITY_KEYS
        )
        writePrefs(
            context, THEME_PREFS,
            prefs.optJSONObject(THEME_PREFS) ?: JSONObject(), null
        )

        return MigrationResult(tableCounts, preferenceCounts, backupDir)
    }

    // ───────────── internals ─────────────

    private fun readTable(db: SQLiteDatabase, table: String): JSONArray {
        val rows = JSONArray()
        val exists = db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(table)
        ).use { it.moveToFirst() }
        if (!exists) return rows
        db.rawQuery("SELECT * FROM \"$table\"", null).use { cursor ->
            while (cursor.moveToNext()) {
                val row = JSONObject()
                for (i in 0 until cursor.columnCount) {
                    row.put(cursor.getColumnName(i), encodeValue(cursor, i))
                }
                rows.put(row)
            }
        }
        return rows
    }

    private fun encodeValue(cursor: Cursor, index: Int): JSONObject = when (cursor.getType(index)) {
        Cursor.FIELD_TYPE_NULL -> JSONObject().put("t", "n")
        Cursor.FIELD_TYPE_INTEGER -> JSONObject().put("t", "i").put("v", cursor.getLong(index).toString())
        Cursor.FIELD_TYPE_FLOAT -> JSONObject().put("t", "f").put("v", cursor.getDouble(index).toString())
        Cursor.FIELD_TYPE_BLOB -> JSONObject().put("t", "b")
            .put("v", android.util.Base64.encodeToString(cursor.getBlob(index), android.util.Base64.NO_WRAP))
        else -> JSONObject().put("t", "s").put("v", cursor.getString(index) ?: "")
    }

    private fun rowValues(row: JSONObject): ContentValues {
        val values = ContentValues()
        val keys = row.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val cell = row.getJSONObject(key)
            when (cell.getString("t")) {
                "n" -> values.putNull(key)
                "i" -> values.put(key, cell.getString("v").toLong())
                "f" -> values.put(key, cell.getString("v").toDouble())
                "b" -> values.put(key, android.util.Base64.decode(cell.getString("v"), android.util.Base64.NO_WRAP))
                else -> values.put(key, cell.getString("v"))
            }
        }
        return values
    }

    private fun countRows(db: SQLiteDatabase, table: String): Int =
        db.rawQuery("SELECT COUNT(*) FROM \"$table\"", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }

    private fun countsOf(tables: JSONObject): JSONObject {
        val counts = JSONObject()
        for (table in TABLES) counts.put(table, tables.getJSONArray(table).length())
        return counts
    }

    private fun readPrefs(context: Context, name: String, onlyKeys: List<String>?): JSONObject {
        val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val out = JSONObject()
        for ((key, value) in prefs.all) {
            if (onlyKeys != null && key !in onlyKeys) continue
            out.put(key, encodePref(value))
        }
        return out
    }

    private fun encodePref(value: Any?): JSONObject = when (value) {
        is String -> JSONObject().put("t", "s").put("v", value)
        is Boolean -> JSONObject().put("t", "bool").put("v", value)
        is Int -> JSONObject().put("t", "int").put("v", value)
        is Long -> JSONObject().put("t", "long").put("v", value.toString())
        is Float -> JSONObject().put("t", "float").put("v", value.toDouble())
        is Set<*> -> JSONObject().put("t", "set")
            .put("v", JSONArray(value.map { it.toString() }))
        else -> JSONObject().put("t", "s").put("v", value?.toString() ?: "")
    }

    private fun writePrefs(
        context: Context, name: String, entries: JSONObject, clearKeys: List<String>?
    ) {
        val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
        if (clearKeys == null) {
            editor.clear()
        } else {
            for (key in clearKeys) if (!entries.has(key)) editor.remove(key)
        }
        val keys = entries.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val cell = entries.getJSONObject(key)
            when (cell.getString("t")) {
                "bool" -> editor.putBoolean(key, cell.getBoolean("v"))
                "int" -> editor.putInt(key, cell.getInt("v"))
                "long" -> editor.putLong(key, cell.getString("v").toLong())
                "float" -> editor.putFloat(key, cell.getDouble("v").toFloat())
                "set" -> {
                    val array = cell.getJSONArray("v")
                    editor.putStringSet(key, (0 until array.length()).map { array.getString(it) }.toSet())
                }
                else -> editor.putString(key, cell.getString("v"))
            }
        }
        check(editor.commit()) { "Failed to write imported preferences: $name" }
    }

    private fun backupCurrentData(context: Context): String? {
        val stamp = System.currentTimeMillis()
        val dir = File(context.filesDir, "migration-backup-$stamp")
        var copied = false
        val dbFile = context.getDatabasePath("paths.db")
        if (dbFile.exists()) {
            dir.mkdirs()
            dbFile.copyTo(File(dir, "paths.db"), overwrite = true)
            // WAL sidecars, if journal mode ever changes: without them the
            // backup could miss the most recent committed transactions.
            for (suffix in listOf("-wal", "-shm")) {
                val sidecar = File(dbFile.path + suffix)
                if (sidecar.exists()) {
                    sidecar.copyTo(File(dir, "paths.db$suffix"), overwrite = true)
                }
            }
            copied = true
        }
        for (name in listOf(ACTIVITY_PREFS, THEME_PREFS)) {
            val prefsFile = File(context.applicationInfo.dataDir, "shared_prefs/$name.xml")
            if (prefsFile.exists()) {
                dir.mkdirs()
                prefsFile.copyTo(File(dir, "$name.xml"), overwrite = true)
                copied = true
            }
        }
        return if (copied) dir.absolutePath else null
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
