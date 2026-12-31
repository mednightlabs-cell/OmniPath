package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

/**
 * v61 6C task 21: DOCX parity for care-path export. The care-path menu's
 * "Save as DOCX" wraps the same pathPlainText as PDF/TXT/Share in the
 * existing docxBytes writer, so the DOCX must carry exactly that text —
 * including the Krabbe vaccine-warning gate loadPathModel applied to the
 * model (steps, findings, sources, attrs) while unsigned.
 */
class CarePathDocxExportTest {

    // The stored red-flags body, verbatim from
    // data-src/v60/part-b/CON:krabbe-disease.json (needs-review).
    private val storedRedFlags =
        "Antipsychotics of the atypical group and several seizure medicines " +
            "together can oversedate; the source also warns routine vaccines " +
            "can speed progression."

    private fun step(
        id: Long, parent: Long?, kind: String, title: String, detail: String = ""
    ) = PathStep(
        id = id, entityId = KRABBE_ENTITY_ID, parentId = parent, kind = kind, title = title,
        detail = detail, refEntityId = null, refRelation = "", timingLabel = "",
        timingSort = id.toDouble(), line = "", reviewStatus = 0, shipped = true,
        domain = "clinical", category = "", population = "any", onsetMin = null,
        onsetMax = null, timeUnit = "", severity = ""
    )

    /** A Krabbe model gated exactly as loadPathModel gates it. */
    private fun gatedKrabbeModel(): PathModel {
        val steps = listOf(
            step(1, null, "phase", "Clinical assessment"),
            step(2, 1, "step", "Red flags", storedRedFlags)
        )
        val findings = mapOf(2L to listOf(KnowledgeDb.PathFinding(2L, 0, storedRedFlags, null)))
        val sources = mapOf(
            2L to listOf(KnowledgeDb.PathSource(2L, "GeneReviews", "red-flags", storedRedFlags))
        )
        val attrs = mapOf(
            2L to listOf(
                KnowledgeDb.PathAttr(2L, "summary", storedRedFlags),
                KnowledgeDb.PathAttr(2L, "note", storedRedFlags)
            )
        )
        return PathModel(
            e = KnowledgeDb.Entity(
                KRABBE_ENTITY_ID, "CON", "Krabbe disease", "", "clinical-genetics",
                "An inherited neurological disorder from deficiency of GALC."
            ),
            shipped = gateKrabbeShippedSteps(KRABBE_ENTITY_ID, steps),
            local = emptyList(), names = emptyMap(), draftN = 0,
            findings = gateKrabbeFindings(KRABBE_ENTITY_ID, findings),
            sources = gateKrabbeSources(KRABBE_ENTITY_ID, sources),
            attrs = gateKrabbeAttrs(KRABBE_ENTITY_ID, attrs)
        )
    }

    private fun docxDocumentXml(bytes: ByteArray): String {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (entry.name == "word/document.xml") {
                    return zip.readBytes().toString(Charsets.UTF_8)
                }
                entry = zip.nextEntry
            }
        }
        throw AssertionError("word/document.xml missing from DOCX")
    }

    @Test fun `care path DOCX carries the gated export text and no unsigned warning`() {
        val text = pathPlainText(gatedKrabbeModel())
        // The shared export text itself is gated on every channel it prints:
        // step detail, summary, findings, attrs and source quotes.
        assertFalse(text.contains("vaccine", ignoreCase = true))
        assertFalse(text.contains("progression", ignoreCase = true))
        assertTrue(text.contains("Care path — Krabbe disease"))
        assertTrue(text.contains("Red flags"))
        assertTrue(text.contains("oversedate"))
        assertTrue(text.contains("Expected findings:"))
        assertTrue(text.contains("GeneReviews"))

        val xml = docxDocumentXml(docxBytes(text))
        assertFalse(xml.contains("vaccine", ignoreCase = true))
        assertFalse(xml.contains("progression", ignoreCase = true))
        assertTrue(xml.contains("Red flags"))
        assertTrue(xml.contains("oversedate"))
        // Parity: one DOCX paragraph per export-text line, in order.
        val paragraphs = Regex("<w:t[^>]*>(.*?)</w:t>").findAll(xml)
            .map { it.groupValues[1] }.toList()
        assertEquals(text.split('\n').size, paragraphs.size)
        assertEquals("Care path — Krabbe disease", paragraphs.first())
        assertEquals("Exported from Omni Path", paragraphs.last())
    }

    @Test fun `care path DOCX escapes markup in export text`() {
        val xml = docxDocumentXml(docxBytes("A < B & C > D\nSecond line"))
        assertTrue(xml.contains("A &lt; B &amp; C &gt; D"))
        assertTrue(xml.contains("Second line"))
    }
}
