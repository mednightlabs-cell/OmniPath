package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Import/export UI for the applicationId migration bridge (v61 Phase 1,
 * Soi Fon QA condition 2 on a3e114e2). The bridge itself
 * ([MigrationBridge]) is UI-free; this file wires it to the user:
 *
 *  - Settings entry points (Tabs.kt buildOptionsPanel): export a bundle via
 *    the system save-as picker, import a bundle via the system open picker.
 *    The same export entry point is what the Step A bridge release ships
 *    under the OLD applicationId (package adjusted on cherry-pick), so
 *    existing users can save a bundle before the new identity exists.
 *  - First-run import prompt in the new app: shown once, only when this
 *    install has no saved data of its own yet. Dismissing it never blocks
 *    the app — import stays available in Settings.
 *  - Import always asks for confirmation before replacing current data,
 *    then reports the migrated counts. The old app stays installed until
 *    the user has checked their data here; only then does the result
 *    dialog suggest uninstalling it.
 *
 * Prompt/imported state lives in its own "migration_state" preferences
 * file, deliberately outside the migrated set, so an import (which
 * replaces the activity and theme preferences) cannot erase it.
 */

internal const val MIGRATION_EXPORT_REQUEST = 9101
internal const val MIGRATION_IMPORT_REQUEST = 9102

private const val MIGRATION_STATE_PREFS = "migration_state"
private const val KEY_PROMPT_DONE = "first_run_prompt_done"
private const val KEY_IMPORTED_AT = "imported_at"

private fun MainActivity.migrationState() =
    getSharedPreferences(MIGRATION_STATE_PREFS, Context.MODE_PRIVATE)

/**
 * First-run import prompt. Returns true when the prompt was shown (the
 * caller then defers the first-run demo to a later launch). Shown once,
 * and only on an install with no saved data yet — an install that already
 * has bookmarks/history/recent is marked done silently.
 */
internal fun MainActivity.maybeShowMigrationImport(): Boolean {
    val state = migrationState()
    if (state.getBoolean(KEY_PROMPT_DONE, false)) return false
    if (state.getLong(KEY_IMPORTED_AT, 0L) != 0L) return false
    if (bookmarks.isNotEmpty() || history.isNotEmpty() || recent.isNotEmpty()) {
        state.edit().putBoolean(KEY_PROMPT_DONE, true).apply()
        return false
    }
    AlertDialog.Builder(this)
        .setTitle("Bring your data from the previous Omni Path?")
        .setMessage(
            "This is the new Omni Path app. If you used the previous app, " +
                "export a migration bundle there first (Settings → Export " +
                "migration bundle), then import it here to bring over your " +
                "bookmarks, history, care paths and theme.\n\n" +
                "Keep the previous app installed until you have checked " +
                "your data in this app. You can also do this later from " +
                "Settings."
        )
        .setPositiveButton("Import bundle") { _, _ ->
            state.edit().putBoolean(KEY_PROMPT_DONE, true).apply()
            launchMigrationImport()
        }
        .setNegativeButton("Not now") { _, _ ->
            state.edit().putBoolean(KEY_PROMPT_DONE, true).apply()
        }
        .setNeutralButton("I don't have the old app") { _, _ ->
            state.edit().putBoolean(KEY_PROMPT_DONE, true).apply()
        }
        .setCancelable(false)
        .show()
    return true
}

/** Opens the system save-as picker for a migration bundle export. */
internal fun MainActivity.launchMigrationExport() {
    try {
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            type = MigrationBridge.BUNDLE_MIME
            putExtra(Intent.EXTRA_TITLE, MigrationBridge.SUGGESTED_FILE_NAME)
        }, MIGRATION_EXPORT_REQUEST)
    } catch (e: ActivityNotFoundException) {
        toast("No file-saving app is available on this device")
    }
}

/** Opens the system picker to choose a migration bundle to import. */
internal fun MainActivity.launchMigrationImport() {
    try {
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }, MIGRATION_IMPORT_REQUEST)
    } catch (e: ActivityNotFoundException) {
        toast("No file-picker app is available on this device")
    }
}

/**
 * Activity-result dispatch for the migration pickers. Returns true when
 * the request code was a migration code (handled here), false otherwise.
 */
internal fun MainActivity.handleMigrationActivityResult(
    requestCode: Int, resultCode: Int, data: Intent?
): Boolean {
    when (requestCode) {
        MIGRATION_EXPORT_REQUEST -> {
            if (resultCode == Activity.RESULT_OK) {
                val uri = data?.data
                if (uri == null) toast("Export failed: no destination was selected")
                else runMigrationExport(uri)
            }
            return true
        }
        MIGRATION_IMPORT_REQUEST -> {
            if (resultCode == Activity.RESULT_OK) {
                val uri = data?.data
                if (uri == null) toast("Import failed: no file was selected")
                else confirmMigrationImport(uri)
            }
            return true
        }
        else -> return false
    }
}

private fun MainActivity.runMigrationExport(uri: Uri) {
    lifecycleScope.launch {
        try {
            withContext(Dispatchers.IO) { MigrationBridge.writeExportToUri(this@runMigrationExport, uri) }
            toast("Migration bundle exported")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            toast("Export failed: ${e.message ?: "unknown error"}")
        }
    }
}

private fun MainActivity.confirmMigrationImport(uri: Uri) {
    AlertDialog.Builder(this)
        .setTitle("Import migration bundle?")
        .setMessage(
            "This replaces the bookmarks, history, care paths and theme " +
                "currently in this app with the ones in the bundle. A " +
                "backup of the current data is kept on this device first."
        )
        .setPositiveButton("Import") { _, _ -> runMigrationImport(uri) }
        .setNegativeButton("Cancel", null)
        .show()
}

private fun MainActivity.runMigrationImport(uri: Uri) {
    lifecycleScope.launch {
        try {
            val result = withContext(Dispatchers.IO) {
                MigrationBridge.readImportFromUri(this@runMigrationImport, uri)
            }
            migrationState().edit()
                .putLong(KEY_IMPORTED_AT, System.currentTimeMillis())
                .putBoolean(KEY_PROMPT_DONE, true)
                .apply()
            showMigrationImportResult(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AlertDialog.Builder(this@runMigrationImport)
                .setTitle("Import failed")
                .setMessage(
                    "Nothing was changed. ${e.message ?: "The bundle could not be read."}"
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}

private fun MainActivity.showMigrationImportResult(result: MigrationBridge.MigrationResult) {
    val tableLines = result.tableCounts.entries
        .joinToString("\n") { (table, count) -> "• $table: $count" }
    val prefLines = result.preferenceCounts.entries
        .joinToString("\n") { (name, count) -> "• $name: $count settings" }
    AlertDialog.Builder(this)
        .setTitle("Migration complete")
        .setMessage(
            "Imported:\n$tableLines\n$prefLines\n\n" +
                "The app will restart to apply everything. Check your " +
                "bookmarks, history and care paths; once they look right, " +
                "you can uninstall the previous Omni Path app."
        )
        .setPositiveButton("Restart app") { _, _ -> recreate() }
        .setCancelable(false)
        .show()
}
