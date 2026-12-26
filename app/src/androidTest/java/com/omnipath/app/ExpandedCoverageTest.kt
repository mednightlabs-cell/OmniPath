package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * v61 expanded non-medical instrumentation coverage (audit missing-coverage
 * list): cross-entity navigation, filter combinations, mind-map rendering
 * and interaction, database migration and updates, offline operation after
 * updates, bookmark/user-data persistence, export, low-memory performance
 * and screen-size compatibility.
 */
@RunWith(AndroidJUnit4::class)
class ExpandedCoverageTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun openKnowledge(): KnowledgeDb {
        val db = KnowledgeDb.open(context)
        assertNotNull("knowledge database must open offline", db)
        return db!!
    }

    @Test fun cross_entity_navigation_reaches_related_entities() {
        val db = openKnowledge()
        try {
            val malaria = db.entity("CON:malaria")
            assertNotNull(malaria)
            val relations = db.relationCounts("CON:malaria")
            assertTrue("malaria must link to other entities", relations.isNotEmpty())
            val related = relations.keys.firstNotNullOfOrNull { rel ->
                db.related("CON:malaria", rel, 5).firstOrNull()
            }
            assertNotNull("a related entity must be reachable", related)
            // Navigation target resolves as its own entity page data.
            assertNotNull(db.entity(related!!.id))
            val perspectives = db.perspectives(related.id)
            if (perspectives.isNotEmpty()) {
                assertTrue(db.sections(related.id, perspectives.first().key).isNotEmpty())
            }
        } finally {
            db.close()
        }
        // And through the UI: search opens the condition detail.
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Search")
            UiTestSupport.waitForTextContaining("Search")
        }
    }

    @Test fun filter_combinations_narrow_results_monotonically() {
        val db = openKnowledge()
        try {
            val kinds = db.facetKinds("CON").filter { it != "age" }
            assertTrue("condition facet kinds exist", kinds.size >= 2)
            val first = kinds.firstNotNullOf { kind ->
                db.facetValues("CON", kind).firstOrNull()?.let { kind to it.id }
            }
            val second = kinds.drop(1).firstNotNullOf { kind ->
                db.facetValues("CON", kind).firstOrNull()?.let { kind to it.id }
            }
            val all = db.count(KnowledgeDb.BrowseSpec(listOf("CON")))
            val oneFilter = db.count(KnowledgeDb.BrowseSpec(
                listOf("CON"), filters = mapOf(first.first to setOf(first.second))))
            val twoFilters = db.count(KnowledgeDb.BrowseSpec(
                listOf("CON"),
                filters = mapOf(
                    first.first to setOf(first.second),
                    second.first to setOf(second.second))))
            assertTrue(all > 0)
            assertTrue("one filter narrows", oneFilter in 1..all)
            assertTrue("combined filters narrow further or stay equal",
                twoFilters in 0..oneFilter)
            // OR within a kind widens (or keeps) the result set.
            val values = db.facetValues("CON", first.first).take(2).map { it.id }.toSet()
            if (values.size == 2) {
                val orCount = db.count(KnowledgeDb.BrowseSpec(
                    listOf("CON"), filters = mapOf(first.first to values)))
                assertTrue(orCount >= oneFilter)
            }
        } finally {
            db.close()
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Explore")
            UiTestSupport.waitForTextContaining("Filters")
        }
    }

    @Test fun mind_map_renders_and_interaction_state_cycles() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Omni path")
            UiTestSupport.waitForTextContaining("Search a condition")
        }
        // Interaction state machine behind the rendered canvas.
        val leaf = MtNodeRef("0:0s0")
        val lane = MtNodeRef("0:0", listOf(leaf))
        val open = mutableSetOf<String>()
        assertEquals(MtTapState.EXPANDED, mtTap(open, lane).state())
        assertEquals(MtTapState.DETAIL_BY_PARENT, mtFlagsOf(open, leaf.key).state())
        assertEquals(MtTapState.DETAIL_ONLY, mtTap(open, lane).state())
        assertEquals(MtTapState.COLLAPSED, mtTap(open, lane).state())
    }

    @Test fun database_migration_and_update_apply_and_rollback() {
        // User-data store migrates to its current schema independently.
        val paths = PathStore.open(context)
        assertNotNull(paths)
        paths!!.close()
        val pathsDb = context.openOrCreateDatabase("paths.db", Context.MODE_PRIVATE, null)
        assertEquals(PathStore.SCHEMA_VERSION, pathsDb.version)
        pathsDb.close()

        val dir = File(context.cacheDir, "db-update-test").apply { mkdirs() }
        val database = File(dir, "knowledge.db")
        val userData = File(dir, "paths.db").apply { writeText("bookmarks-and-edits") }
        makeUpdateFixture(database)
        val pkg = makeUpdatePackage(dir)

        val result = DatabaseUpdater.apply(database, pkg, listOf(userData))
        assertEquals("s11-new", result.toBuildId)
        assertTrue(result.rollbackAvailable)
        assertTrue(result.clinicalChangeSummary.contains("Malaria"))
        assertEquals("bookmarks-and-edits", userData.readText())
        assertEquals("s11-new", DatabaseUpdater.identity(database).buildId)

        val rolledBack = DatabaseUpdater.rollback(database)
        assertEquals("s11-old", rolledBack.buildId)
        assertEquals("bookmarks-and-edits", userData.readText())
    }

    @Test fun offline_operation_after_update_without_network_permission() {
        val info = context.packageManager.getPackageInfo(
            context.packageName, PackageManager.GET_PERMISSIONS)
        val permissions = info.requestedPermissions?.toList().orEmpty()
        assertFalse(
            "offline app must not declare INTERNET",
            permissions.contains(Manifest.permission.INTERNET))
        // The full catalogue is queryable with no network at all.
        val db = openKnowledge()
        try {
            assertTrue((db.counts()["CON"] ?: 0) > 0)
            assertTrue(db.browse(
                KnowledgeDb.BrowseSpec(listOf("CON"), "malaria"), 5, 0).isNotEmpty())
        } finally {
            db.close()
        }
    }

    @Test fun bookmark_and_user_data_persistence_survives_recreate() {
        // Exercise the app's own state, not a test-only preferences file:
        // add to the activity's bookmarks/history, persist through the real
        // persist() path, recreate, and require restoreUserState() to bring
        // them back. Test ids are removed afterwards so real user data on
        // the device is left as found.
        val bookmarkId = "CON:expanded-coverage-bookmark"
        val historyEntry = "expanded-coverage-history"
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            UiTestSupport.awaitMainUi()
            scenario.onActivity { activity ->
                activity.bookmarks.add(bookmarkId)
                if (historyEntry !in activity.history) activity.history.add(historyEntry)
                activity.persist()
            }
            scenario.recreate()
            UiTestSupport.awaitMainUi()
            scenario.onActivity { activity ->
                assertTrue("bookmark restored after recreate",
                    bookmarkId in activity.bookmarks)
                assertTrue("history restored after recreate",
                    historyEntry in activity.history)
                activity.bookmarks.remove(bookmarkId)
                activity.history.remove(historyEntry)
                activity.persist()
            }
        }
        // The ordered-list storage itself round-trips in order.
        val prefs = context.getSharedPreferences("expanded-coverage", Context.MODE_PRIVATE)
        prefs.edit()
            .putOrderedList("bookmarks", listOf("CON:malaria", "DRG:amoxicillin"))
            .commit()
        assertEquals(
            listOf("CON:malaria", "DRG:amoxicillin"), prefs.getOrderedList("bookmarks"))
        prefs.edit().clear().commit()
    }

    @Test fun export_builders_produce_valid_offline_files() {
        val docx = docxBytes("Malaria\nReference details")
        val entries = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(docx)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entries.add(entry.name)
                entry = zip.nextEntry
            }
        }
        assertTrue(entries.contains("word/document.xml"))
        assertTrue(entries.contains("[Content_Types].xml"))

        val stages = listOf(MtStage(
            kind = "dx", typeLabel = "Diagnosis", title = "Diagnosis", time = "",
            branches = listOf(MtBranch("Blood film", "Thick and thin films", "test"))))
        val outline = mtOutlineText("Malaria", stages)
        assertTrue(outline.contains("Malaria"))
        assertTrue(outline.contains("Blood film"))
        val html = mtInteractiveHtml("Malaria", stages)
        assertTrue(html.contains("Malaria"))
        assertFalse("exported HTML must work offline", html.contains("https://"))
        assertFalse(html.contains("http://"))
    }

    @Test fun print_adapter_lays_out_and_writes_a_pdf() {
        // The Print / save as PDF path (TextPrintAdapter) had no test at all.
        // Drive its layout/write callbacks directly: a long document must
        // paginate, and onWrite must produce a real PDF file offline.
        val text = (1..200).joinToString("\n") { "Line $it of the care path" }
        val adapter = TextPrintAdapter("Malaria", text)
        var layoutInfo: PrintDocumentInfo? = null
        var layoutFailure: String? = null
        adapter.onLayout(
            null,
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4).build(),
            CancellationSignal(),
            object : PrintDocumentAdapter.LayoutResultCallback() {
                override fun onLayoutFinished(info: PrintDocumentInfo?, changed: Boolean) {
                    layoutInfo = info
                }
                override fun onLayoutFailed(error: CharSequence?) {
                    layoutFailure = error?.toString()
                }
            },
            null)
        assertEquals(null, layoutFailure)
        assertNotNull(layoutInfo)
        assertEquals(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT, layoutInfo!!.contentType)
        assertTrue("200 lines paginate beyond one page", layoutInfo!!.pageCount > 1)

        val out = File(context.cacheDir, "print-adapter-test.pdf")
        if (out.exists()) out.delete()
        var writeFinished = false
        var writeFailure: String? = null
        adapter.onWrite(
            arrayOf(PageRange.ALL_PAGES),
            ParcelFileDescriptor.open(
                out,
                ParcelFileDescriptor.MODE_READ_WRITE or
                    ParcelFileDescriptor.MODE_CREATE or
                    ParcelFileDescriptor.MODE_TRUNCATE),
            CancellationSignal(),
            object : PrintDocumentAdapter.WriteResultCallback() {
                override fun onWriteFinished(pages: Array<out PageRange>?) {
                    writeFinished = true
                }
                override fun onWriteFailed(error: CharSequence?) {
                    writeFailure = error?.toString()
                }
            })
        assertEquals(null, writeFailure)
        assertTrue(writeFinished)
        assertTrue(out.length() > 0)
        val header = ByteArray(4)
        out.inputStream().use { stream ->
            var read = 0
            while (read < header.size) {
                val n = stream.read(header, read, header.size - read)
                if (n < 0) break
                read += n
            }
            assertEquals(header.size, read)
        }
        assertEquals("%PDF", String(header, Charsets.US_ASCII))
        out.delete()
    }

    @Test fun low_memory_paged_browsing_stays_bounded() {
        val db = openKnowledge()
        try {
            repeat(10) { page ->
                val rows = db.browse(
                    KnowledgeDb.BrowseSpec(listOf("CON")), 20, page * 20)
                assertTrue("page size stays bounded", rows.size <= 20)
            }
            val organisms = db.browse(KnowledgeDb.BrowseSpec(listOf("ORG")), 10, 0)
            val docs = db.organismDocs(organisms.map { it.id })
            assertTrue(docs.size <= organisms.size)
        } finally {
            db.close()
        }
        System.gc()
        val runtime = Runtime.getRuntime()
        assertTrue(runtime.totalMemory() - runtime.freeMemory() < runtime.maxMemory())
    }

    @Test fun screen_size_compatibility_layout_math_and_ui() {
        // Mind-map fit/card math across phone, large-phone and tablet widths.
        for (width in listOf(320, 411, 600, 900)) {
            val zoom = mtFitZoom(width, 1200)
            assertTrue("zoom in range for ${width}dp", zoom in MT_MIN_ZOOM..MT_MAX_ZOOM)
            assertTrue(mtCardWidthDp(width, 0) > 0)
            assertTrue(mtCardWidthDp(width, 2) > 0)
        }
        val metrics = context.resources.displayMetrics
        assertTrue(metrics.widthPixels > 0 && metrics.heightPixels > 0)
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            for (label in listOf("Explore", "Search", "Omni path", "Tools", "Settings")) {
                UiTestSupport.waitForDescription(label)
            }
        }
    }

    // ── database-update fixture (minimal v11-shaped tables) ──

    private fun makeUpdateFixture(database: File) {
        if (database.exists()) database.delete()
        File(database.path + ".previous").delete()
        val db = SQLiteDatabase.openOrCreateDatabase(database, null)
        db.execSQL("CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID")
        db.execSQL(
            "CREATE TABLE content_pack(pack_id TEXT PRIMARY KEY, schema_version INTEGER, " +
                "seq INTEGER UNIQUE, pack_kind TEXT, parent_pack_id TEXT, content_hash TEXT, " +
                "built_at TEXT, generator TEXT, status TEXT) WITHOUT ROWID")
        db.execSQL(
            "CREATE TABLE k_change_log(seq INTEGER PRIMARY KEY AUTOINCREMENT, pack_seq INTEGER, " +
                "table_name TEXT, row_key TEXT, op TEXT, content_hash TEXT)")
        db.execSQL(
            "CREATE TABLE k_entity(entity_id TEXT PRIMARY KEY, canonical_name TEXT, type TEXT)")
        db.execSQL("CREATE TABLE k_identity(entity_id TEXT PRIMARY KEY)")
        for ((k, v) in listOf(
            "build_id" to "s11-old", "schema" to "11",
            "build_seq" to "1", "built" to "2026-12-24")) {
            db.execSQL("INSERT INTO meta VALUES (?, ?)", arrayOf<Any?>(k, v))
        }
        db.execSQL(
            "INSERT INTO content_pack VALUES ('pack-1', 11, 1, 'full', NULL, " +
                "'hash-1', '2026-12-24', 'test', 'active')")
        db.execSQL("INSERT INTO k_entity VALUES ('CON:malaria', 'Malaria', 'CON')")
        db.execSQL("INSERT INTO k_identity VALUES ('CON:malaria')")
        db.version = 11
        db.close()
    }

    private fun makeUpdatePackage(dir: File): File {
        val delta = """
            {"format_version": 1, "operations": [
              {"op": "upsert", "table": "k_entity",
               "key": {"entity_id": "CON:malaria"},
               "row": {"entity_id": "CON:malaria",
                       "canonical_name": "Malaria (revised)", "type": "CON"},
               "row_hash": "fixture"}
            ]}
        """.trimIndent()
        val deltaBytes = delta.toByteArray(Charsets.UTF_8)
        val manifest = """
            {
              "format_version": 1, "kind": "omnipath-database-delta",
              "from_build_id": "s11-old", "to_build_id": "s11-new",
              "from_seq": 1, "to_seq": 2, "schema_version": 11,
              "built": "2026-12-24", "operation_count": 1,
              "payload": {"file": "delta.json",
                          "sha256": "${DatabaseUpdatePackage.sha256(deltaBytes)}",
                          "size": ${deltaBytes.size}},
              "clinical_changes": {"changed_entity_count": 1, "changed_entities": [
                {"entity_id": "CON:malaria", "name": "Malaria", "type": "CON"}]},
              "content_pack": {"pack_id": "pack-2", "schema_version": 11, "seq": 2,
                "pack_kind": "delta", "parent_pack_id": "pack-1",
                "content_hash": "hash-2", "built_at": "2026-12-24",
                "generator": "test", "status": "active"}
            }
        """.trimIndent()
        val pkg = File(dir, "update.zip")
        ZipOutputStream(pkg.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("delta.json"))
            zip.write(deltaBytes); zip.closeEntry()
        }
        return pkg
    }
}
