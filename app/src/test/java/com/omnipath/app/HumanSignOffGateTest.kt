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

/**
 * Krabbe vaccine-warning human sign-off gate (Ahmed's decision, seq 1953):
 * while unsigned, the caution is suppressed on both patient-facing surfaces
 * that showed it — the condition page's collapsible Red flags section and
 * the care-path mind map's Clinical assessment / Red flags lane — while the
 * stored warning text itself is retained untouched.
 */
class HumanSignOffGateTest {

    // The stored red-flags body, verbatim from
    // data-src/v60/part-b/CON:krabbe-disease.json (needs-review).
    private val storedRedFlags =
        "Antipsychotics of the atypical group and several seizure medicines " +
            "together can oversedate; the source also warns routine vaccines " +
            "can speed progression."

    @Test fun `unsigned warning suppressed from condition page section text`() {
        val shown = suppressUnsignedKrabbeVaccineWarning(KRABBE_ENTITY_ID, storedRedFlags)
        assertFalse(shown.contains("vaccine", ignoreCase = true))
        assertFalse(shown.contains("progression", ignoreCase = true))
        // The rest of the red-flags text still shows.
        assertTrue(shown.contains("oversedate"))
        assertTrue(shown.endsWith("."))
    }

    @Test fun `stored warning text is retained, suppression is display only`() {
        // The gate never mutates its input, and a signed-off warning shows
        // exactly as stored — the data keeps the caution for the reviewer.
        val shown = suppressUnsignedKrabbeVaccineWarning(KRABBE_ENTITY_ID, storedRedFlags)
        assertFalse(shown == storedRedFlags)
        assertTrue(storedRedFlags.contains("routine vaccines can speed progression"))
        assertEquals(
            storedRedFlags,
            suppressUnsignedKrabbeVaccineWarning(KRABBE_ENTITY_ID, storedRedFlags, signedOff = true)
        )
        assertFalse("no sign-off owner may be invented", krabbeVaccineWarningSignedOff)
    }

    @Test fun `other entities are never gated`() {
        assertEquals(
            storedRedFlags,
            suppressUnsignedKrabbeVaccineWarning("CON:other-condition", storedRedFlags)
        )
    }

    @Test fun `bare warning title or sentence is fully suppressed`() {
        assertEquals(
            "",
            suppressUnsignedKrabbeVaccineWarning(
                KRABBE_ENTITY_ID, "Routine vaccines can speed progression"
            )
        )
        assertEquals(
            "",
            suppressUnsignedKrabbeVaccineWarning(
                KRABBE_ENTITY_ID, "The source also warns routine vaccines can speed progression."
            )
        )
    }

    private fun step(
        id: Long, parent: Long?, kind: String, title: String, detail: String = ""
    ) = PathStep(
        id = id, entityId = KRABBE_ENTITY_ID, parentId = parent, kind = kind, title = title,
        detail = detail, refEntityId = null, refRelation = "", timingLabel = "",
        timingSort = id.toDouble(), line = "", reviewStatus = 0, shipped = true,
        domain = "clinical", category = "", population = "any", onsetMin = null,
        onsetMax = null, timeUnit = "", severity = ""
    )

    @Test fun `unsigned warning suppressed from mind map red flags lane`() {
        val steps = listOf(
            step(1, null, "phase", "Presentation"),
            step(2, 1, "step", "Red flags", storedRedFlags)
        )
        val attrs = mapOf(2L to listOf(KnowledgeDb.PathAttr(2L, "group", "Red flags")))
        val model = PathModel(
            e = KnowledgeDb.Entity(
                KRABBE_ENTITY_ID, "CON", "Krabbe disease", "", "clinical-genetics",
                "An inherited neurological disorder from deficiency of GALC."
            ),
            shipped = steps, local = emptyList(), names = emptyMap(), draftN = 0,
            attrs = attrs
        )
        // loadPathModel applies gateKrabbeShippedSteps before any surface
        // renders the model; check the mind-map derivation on that gated
        // model carries no warning text.
        val gated = PathModel(
            e = model.e,
            shipped = gateKrabbeShippedSteps(model.e.id, model.shipped),
            local = emptyList(), names = emptyMap(), draftN = 0, attrs = attrs
        )
        fun branchText(b: MtBranch): List<String> =
            listOf(b.label, b.body) + b.subs.flatMap { branchText(it) }
        // Even an ungated model cannot surface it through the mind map:
        // cleanBranches applies the same gate to every branch label/body.
        val ungatedText = buildMindStages(model)
            .flatMap { st -> st.branches.flatMap { branchText(it) } }.joinToString("\n")
        assertFalse(ungatedText.contains("vaccine", ignoreCase = true))
        val stages = buildMindStages(gated)
        val allText = stages.flatMap { st -> st.branches.flatMap { branchText(it) } }
            .joinToString("\n")
        assertFalse(allText.contains("vaccine", ignoreCase = true))
        assertFalse(allText.contains("progression", ignoreCase = true))
        // The lane and the rest of its caution text remain.
        assertTrue(allText.contains("Red flags"))
        assertTrue(allText.contains("oversedate"))
        // Stored step data in the ungated model still holds the warning.
        assertTrue(model.shipped[1].detail.contains("routine vaccines"))
    }

    @Test fun `unsigned warning suppressed from entity export outline summary`() {
        // Leak 1 (Soi Fon re-QA seq 1970): entityPlainText's care-path
        // outline reads pathSteps/pathAttrs directly, and a step's summary
        // attr is the lead sentence of its detail — here the full stored
        // sentence. entityPlainText now runs both through the gate.
        val steps = listOf(
            step(1, null, "phase", "Clinical assessment"),
            step(2, 1, "step", "Red flags", storedRedFlags)
        )
        val attrs = mapOf(
            2L to listOf(
                KnowledgeDb.PathAttr(2L, "summary", storedRedFlags),
                KnowledgeDb.PathAttr(2L, "group", "Red flags")
            )
        )
        val gatedSteps = gateKrabbeShippedSteps(KRABBE_ENTITY_ID, steps)
        val gatedAttrs = gateKrabbeAttrs(KRABBE_ENTITY_ID, attrs)
        // The outline prints step titles plus each summary attr.
        val outline = (gatedSteps.map { it.title } +
            gatedAttrs.values.flatten().map { it.value }).joinToString("\n")
        assertFalse(outline.contains("vaccine", ignoreCase = true))
        assertFalse(outline.contains("progression", ignoreCase = true))
        // The lane title and the rest of the red-flags text remain.
        assertTrue(outline.contains("Red flags"))
        assertTrue(outline.contains("oversedate"))
        // Stored rows are retained untouched.
        assertTrue(attrs.getValue(2L)[0].value.contains("routine vaccines"))
        // Signed off, the outline text shows verbatim; other entities are
        // never gated.
        assertEquals(
            storedRedFlags,
            gateKrabbeAttrs(KRABBE_ENTITY_ID, attrs, signedOff = true)
                .getValue(2L)[0].value
        )
        assertEquals(attrs, gateKrabbeAttrs("CON:other-condition", attrs))
        assertEquals(steps, gateKrabbeShippedSteps("CON:other-condition", steps))
    }

    @Test fun `unsigned warning suppressed from source quotes`() {
        // Leak 2 (Soi Fon re-QA seq 1970): loadPathModel gated steps,
        // findings and attrs but not pathSources, whose verbatim quote for
        // the Red flags step is the full stored sentence — shown in the
        // full-tree/compare full-detail cell (quote.take(160)) and in
        // care-path export (full quote). Quotes are now gated at load.
        val sources = mapOf(
            2L to listOf(
                KnowledgeDb.PathSource(2L, "GeneReviews", "red-flags", storedRedFlags),
                KnowledgeDb.PathSource(
                    2L, "GeneReviews", "red-flags",
                    "The source also warns routine vaccines can speed progression."
                ),
                KnowledgeDb.PathSource(2L, "GeneReviews", null, null)
            )
        )
        val gated = gateKrabbeSources(KRABBE_ENTITY_ID, sources).getValue(2L)
        // Both renderings of the quote: full export text and the 160-char
        // full-detail cell prefix.
        val rendered = gated.mapNotNull { it.quote }.joinToString("\n") { q ->
            q + "\n" + q.take(160)
        }
        assertFalse(rendered.contains("vaccine", ignoreCase = true))
        assertFalse(rendered.contains("progression", ignoreCase = true))
        // The rest of the caution text, source name and locator remain; a
        // quote that was only the caution becomes blank (renderers omit
        // blank quotes) and a null quote stays null.
        assertTrue(gated[0].quote.orEmpty().contains("oversedate"))
        assertEquals("GeneReviews", gated[0].source)
        assertEquals("red-flags", gated[0].locator)
        assertEquals("", gated[1].quote)
        assertEquals(null, gated[2].quote)
        // Stored rows are retained untouched.
        assertTrue(sources.getValue(2L)[0].quote.orEmpty().contains("routine vaccines"))
        // Signed off, quotes show verbatim; other entities are never gated.
        assertEquals(sources, gateKrabbeSources(KRABBE_ENTITY_ID, sources, signedOff = true))
        assertEquals(sources, gateKrabbeSources("CON:other-condition", sources))
    }
}
