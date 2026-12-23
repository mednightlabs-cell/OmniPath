package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v61 Phase 1 migration bridge evidence (Soi Fon QA condition 3 on
 * a3e114e2): seeded install -> export -> wiped install -> import ->
 * counts/content match; corrupted-bundle rollback; re-import
 * idempotence; fresh-install path; foreign-bundle rejection; stale
 * preference keys cleared on import.
 *
 * The "old install" and "new install" are the same Robolectric sandbox
 * at two points in time: seed, export, then wipe paths.db and both
 * preference files to simulate the fresh com.omnipath.app install
 * (which cannot read the old app's sandbox) before importing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationBridgeTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun wipeInstall() {
        context.deleteDatabase("paths.db")
        context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun seedOldInstall() {
        val store = PathStore.open(context) ?: throw AssertionError("PathStore unavailable")
        val parent = store.addStep(
            "CON:malaria", null, "phase", "First 24 hours", "", "0–24 h", "", null
        )
        store.addStep(
            "CON:malaria", parent, "step", "Blood film", "Thick and thin films",
            "0–2 h", "", null
        )
        store.addStep(
            "CON:asthma", null, "step", "Nebuliser", "", "0–1 h", "", null
        )
        store.close()
        context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE).edit()
            .putString("bookmarks_v2", "CON:malaria\nCON:asthma")
            .putString("history_v2", "malaria")
            .putString("recent_v2", "CON:malaria")
            .putString("mainCat", "CON")
            .putBoolean("dark", true)
            .commit()
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit()
            .putString("preset", "ocean")
            .putInt("uiScalePct", 110)
            .commit()
    }

    private fun localStepTitles(entityId: String): List<String> {
        val store = PathStore.open(context) ?: throw AssertionError("PathStore unavailable")
        val titles = store.localSteps(entityId).map { it.title }
        store.close()
        return titles
    }

    @Test
    fun seededExportThenImportIntoWipedInstallMatchesCountsAndContent() {
        seedOldInstall()
        val bundle = MigrationBridge.exportBundle(context)

        // Simulate the fresh new-applicationId install.
        wipeInstall()
        assertTrue(localStepTitles("CON:malaria").isEmpty())

        val result = MigrationBridge.importBundle(context, bundle)
        assertEquals(3, result.tableCounts["path_step"])
        assertEquals(5, result.preferenceCounts["MainActivity"])
        assertEquals(2, result.preferenceCounts["theme_prefs"])

        assertEquals(
            listOf("First 24 hours", "Blood film"), localStepTitles("CON:malaria")
        )
        assertEquals(listOf("Nebuliser"), localStepTitles("CON:asthma"))

        val activity = context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
        assertEquals("CON:malaria\nCON:asthma", activity.getString("bookmarks_v2", null))
        assertEquals("malaria", activity.getString("history_v2", null))
        assertTrue(activity.getBoolean("dark", false))
        val theme = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        assertEquals("ocean", theme.getString("preset", null))
        assertEquals(110, theme.getInt("uiScalePct", 0))
    }

    @Test
    fun corruptedBundleIsRejectedAndLiveDataUnchanged() {
        seedOldInstall()
        val bundle = MigrationBridge.exportBundle(context)
        // Tamper with the payload: the SHA-256 checksum must reject it
        // before any live data is touched.
        val tampered = JSONObject(bundle)
            .put("payload", JSONObject(bundle).getString("payload").replace("malaria", "dengue"))
            .toString()
        try {
            MigrationBridge.importBundle(context, tampered)
            fail("corrupted bundle must be rejected")
        } catch (expected: IllegalArgumentException) {
            // checksum mismatch
        }
        assertEquals(
            listOf("First 24 hours", "Blood film"), localStepTitles("CON:malaria")
        )
        val activity = context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
        assertEquals("CON:malaria\nCON:asthma", activity.getString("bookmarks_v2", null))
    }

    @Test
    fun reimportIsIdempotent() {
        seedOldInstall()
        val bundle = MigrationBridge.exportBundle(context)
        wipeInstall()
        val first = MigrationBridge.importBundle(context, bundle)
        val second = MigrationBridge.importBundle(context, bundle)
        assertEquals(first.tableCounts, second.tableCounts)
        assertEquals(3, second.tableCounts["path_step"])
        assertEquals(
            listOf("First 24 hours", "Blood film"), localStepTitles("CON:malaria")
        )
    }

    @Test
    fun freshInstallExportImportIsEmptyAndHarmless() {
        // No paths.db, no preferences: export must still produce a valid
        // bundle and importing it must succeed with zero counts.
        val bundle = MigrationBridge.exportBundle(context)
        val result = MigrationBridge.importBundle(context, bundle)
        assertTrue(result.tableCounts.values.all { it == 0 })
        assertTrue(result.preferenceCounts.values.all { it == 0 })
        assertTrue(localStepTitles("CON:malaria").isEmpty())
    }

    @Test
    fun foreignSourceBundleIsRejected() {
        seedOldInstall()
        val bundle = JSONObject(MigrationBridge.exportBundle(context))
        bundle.getJSONObject("manifest").put("sourceApplicationId", "com.example.other")
        try {
            MigrationBridge.importBundle(context, bundle.toString())
            fail("foreign bundle must be rejected")
        } catch (expected: IllegalArgumentException) {
            // source applicationId mismatch
        }
    }

    @Test
    fun importClearsStalePreferenceKeys() {
        seedOldInstall()
        val bundle = MigrationBridge.exportBundle(context)
        // Stale keys in the target install that are absent from the bundle:
        // a theme key (exact replace) and a migrated activity key, while a
        // non-migrated activity key (guided-tour state) must survive.
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE).edit()
            .putString("stale_theme_key", "x").commit()
        context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE).edit()
            .putString("exploreSort", "az")
            .putBoolean("demo_completed", true)
            .commit()

        MigrationBridge.importBundle(context, bundle)

        val theme = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        assertFalse(theme.contains("stale_theme_key"))
        assertEquals("ocean", theme.getString("preset", null))
        val activity = context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
        assertFalse(activity.contains("exploreSort"))
        assertTrue(activity.getBoolean("demo_completed", false))
    }
}
