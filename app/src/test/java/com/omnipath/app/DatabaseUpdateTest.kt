package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** v61 section 6D: manifest parsing, version checking and package integrity. */
@RunWith(RobolectricTestRunner::class)
class DatabaseUpdateTest {

    private fun manifestJson(payloadSha: String, payloadSize: Int) = """
        {
          "format_version": 1,
          "kind": "omnipath-database-delta",
          "from_build_id": "s11-old",
          "to_build_id": "s11-new",
          "from_seq": 1,
          "to_seq": 2,
          "schema_version": 11,
          "built": "2026-12-24",
          "operation_count": 1,
          "payload": {"file": "delta.json", "sha256": "$payloadSha", "size": $payloadSize},
          "clinical_changes": {
            "changed_entity_count": 2,
            "changed_entities": [
              {"entity_id": "CON:malaria", "name": "Malaria", "type": "CON"},
              {"entity_id": "DRG:amoxicillin", "name": "Amoxicillin", "type": "DRG"}
            ]
          },
          "content_pack": null
        }
    """.trimIndent()

    private fun deltaJson(table: String = "k_entity") = """
        {"format_version": 1, "operations": [
          {"op": "upsert", "table": "$table",
           "key": {"entity_id": "CON:malaria"},
           "row": {"entity_id": "CON:malaria"}, "row_hash": "abc"}
        ]}
    """.trimIndent()

    private fun packageFile(delta: String): File {
        val deltaBytes = delta.toByteArray(Charsets.UTF_8)
        val manifest = manifestJson(
            DatabaseUpdatePackage.sha256(deltaBytes), deltaBytes.size)
        val file = File.createTempFile("db-update", ".zip")
        ZipOutputStream(file.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("delta.json"))
            zip.write(deltaBytes); zip.closeEntry()
        }
        return file
    }

    @Test fun `manifest identifies changed clinical information`() {
        val manifest = DatabaseUpdatePackage.parseManifest(manifestJson("x", 1))
        assertEquals("s11-old", manifest.fromBuildId)
        assertEquals("s11-new", manifest.toBuildId)
        assertEquals(
            "2 clinical entries changed: Malaria, Amoxicillin.",
            manifest.clinicalChangeSummary())
    }

    @Test fun `version check distinguishes available up-to-date and incompatible`() {
        val manifest = DatabaseUpdatePackage.parseManifest(manifestJson("x", 1))
        assertEquals(
            DatabaseUpdateDecision.UPDATE_AVAILABLE,
            DatabaseUpdatePackage.check(
                DatabaseIdentity("s11-old", 11, 1), manifest).decision)
        assertEquals(
            DatabaseUpdateDecision.UP_TO_DATE,
            DatabaseUpdatePackage.check(
                DatabaseIdentity("s11-new", 11, 2), manifest).decision)
        assertEquals(
            DatabaseUpdateDecision.INCOMPATIBLE,
            DatabaseUpdatePackage.check(
                DatabaseIdentity("s11-other", 11, 1), manifest).decision)
        assertEquals(
            DatabaseUpdateDecision.INCOMPATIBLE,
            DatabaseUpdatePackage.check(
                DatabaseIdentity("s11-old", 12, 1), manifest).decision)
    }

    @Test fun `verified package reads and tampered payload is rejected`() {
        val good = packageFile(deltaJson())
        val (manifest, delta) = DatabaseUpdatePackage.readVerified(good)
        assertEquals(1, manifest.operationCount)
        assertEquals(1, delta.getJSONArray("operations").length())

        val tamperedDelta = deltaJson().replace("CON:malaria", "CON:tampered")
        val deltaBytes = tamperedDelta.toByteArray(Charsets.UTF_8)
        val bad = File.createTempFile("db-update-bad", ".zip")
        ZipOutputStream(bad.outputStream()).use { zip ->
            // Manifest still pins the original payload hash/size.
            val original = deltaJson().toByteArray(Charsets.UTF_8)
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifestJson(
                DatabaseUpdatePackage.sha256(original), original.size)
                .toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("delta.json"))
            zip.write(deltaBytes); zip.closeEntry()
        }
        try {
            DatabaseUpdatePackage.readVerified(bad)
            fail("tampered package must be rejected")
        } catch (e: DatabaseUpdateException) {
            assertTrue(e.message!!.contains("SHA-256"))
        }
    }

    @Test fun `non allow-listed table is rejected`() {
        try {
            DatabaseUpdatePackage.readVerified(packageFile(deltaJson("paths_user_data")))
            fail("user-data table must never be touched by a delta")
        } catch (e: DatabaseUpdateException) {
            assertTrue(e.message!!.contains("non-allow-listed"))
        }
    }

    @Test fun `delta cannot promote dose or review`() {
        for (table in listOf("clinical_review", "clinical_review_event", "dose_validation")) {
            assertTrue(table !in DatabaseUpdatePackage.ALLOWED_TABLES)
            try {
                DatabaseUpdatePackage.readVerified(packageFile(deltaJson(table)))
                fail("clinical gate table $table must never be touched by a delta")
            } catch (e: DatabaseUpdateException) {
                assertTrue(e.message!!.contains("non-allow-listed"))
            }
        }
    }
}
