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
 * v61 6C task 18: comparison export parity. The entity (drug / drug-class)
 * comparison was Share-only while the organism and care-path comparisons
 * export Print/PDF, TXT, DOCX and Share. All four actions now consume the
 * one [entityComparisonText] built from rows whose section bodies were
 * Krabbe-gated at load, so the DOCX must carry exactly that gated,
 * needs-review-labelled text.
 */
class EntityComparisonExportTest {

    // The stored red-flags body, verbatim from
    // data-src/v60/part-b/CON:krabbe-disease.json (needs-review).
    private val storedRedFlags =
        "Antipsychotics of the atypical group and several seizure medicines " +
            "together can oversedate; the source also warns routine vaccines " +
            "can speed progression."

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

    @Test fun `entity comparison export text is gated and needs-review labelled`() {
        // Rows exactly as showEntityComparison builds them: section bodies
        // pass through the Krabbe gate before becoming cells.
        val gated = suppressUnsignedKrabbeVaccineWarning(KRABBE_ENTITY_ID, storedRedFlags)
        val rows = listOf(
            "Red flags" to listOf(gated, "—"),
            "Linked: Treats" to listOf("Krabbe disease", "—")
        )
        val text = entityComparisonText(
            "conditions", listOf("Krabbe disease", "Other condition"), rows
        )
        assertFalse(text.contains("vaccine", ignoreCase = true))
        assertFalse(text.contains("progression", ignoreCase = true))
        assertTrue(text.startsWith("Omni Path — comparison of conditions"))
        assertTrue(text.contains("RED FLAGS"))
        assertTrue(text.contains("Krabbe disease:"))
        assertTrue(text.contains("oversedate"))
        assertTrue(text.contains("Other condition: —"))
        assertTrue(text.endsWith("Needs-review content — verify before clinical use."))

        // DOCX parity: one paragraph per export-text line, in order, and
        // still no unsigned warning.
        val xml = docxDocumentXml(docxBytes(text))
        assertFalse(xml.contains("vaccine", ignoreCase = true))
        assertFalse(xml.contains("progression", ignoreCase = true))
        val paragraphs = Regex("<w:t[^>]*>(.*?)</w:t>").findAll(xml)
            .map { it.groupValues[1] }.toList()
        assertEquals(text.split('\n').size, paragraphs.size)
        assertEquals("Omni Path — comparison of conditions", paragraphs.first())
        assertEquals(
            "Needs-review content — verify before clinical use.", paragraphs.last()
        )
    }

    @Test fun `entity comparison export text keeps every name and row`() {
        val text = entityComparisonText(
            "drug classes",
            listOf("Beta blockers", "ACE inhibitors"),
            listOf("Mechanism" to listOf("Beta blockade", "ACE inhibition"))
        )
        assertTrue(text.contains("comparison of drug classes"))
        assertTrue(text.contains("MECHANISM"))
        assertTrue(text.contains("  Beta blockers: Beta blockade"))
        assertTrue(text.contains("  ACE inhibitors: ACE inhibition"))
    }
}
