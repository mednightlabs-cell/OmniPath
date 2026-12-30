package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Iteration problems 2/11: the shared topic ↔ tool mapping must only name real Tools entries. */
class TopicToolLinksTest {

    @Test fun everyMappedToolExistsInTheToolsLibrary() {
        val scoreNames = clinicalScoreDefs.map { it.name }.toSet()
        val calcNames = clinicalCalcDefs.map { it.name }.toSet()
        for (link in topicToolLinks) {
            when (link.kind) {
                TopicToolKind.SCORE ->
                    assertTrue("missing score: ${link.toolName}", link.toolName in scoreNames)
                TopicToolKind.CALCULATOR ->
                    assertTrue("missing calculator: ${link.toolName}", link.toolName in calcNames)
            }
            assertTrue("no keywords: ${link.toolName}", link.topicKeywords.isNotEmpty())
            assertTrue("bad types: ${link.toolName}", link.entityTypes.all { it == "CON" || it == "DRG" })
        }
    }

    @Test fun conditionTopicGetsItsScores() {
        val tools = topicToolsFor("CON", "Community-acquired pneumonia", "").map { it.toolName }
        assertTrue("CURB-65" in tools)
        assertTrue(tools.size <= 8)
    }

    @Test fun drugTopicGetsDrugToolsOnly() {
        val tools = topicToolsFor("DRG", "Warfarin", "Anticoagulant").map { it.toolName }
        assertTrue("HAS-BLED" in tools)
        // Condition-only links must not leak onto drug pages (and vice versa).
        assertTrue(topicToolsFor("CON", "Warfarin", "").isEmpty())
    }

    @Test fun wholePhraseMatchingAvoidsFalsePositives() {
        // "heat stroke" is not a cerebrovascular stroke; "burning" is not a burn.
        assertTrue(topicToolsFor("CON", "Heat stroke", "").none { it.toolName == "NIH Stroke Scale" })
        assertTrue(topicToolsFor("CON", "Burning mouth syndrome", "").none { it.toolName == "Parkland burn formula" })
        assertTrue(topicToolsFor("CON", "Thermal burns", "").any { it.toolName == "Parkland burn formula" })
    }

    @Test fun organismsAndClassesGetNoToolChips() {
        assertTrue(topicToolsFor("ORG", "Streptococcus pneumoniae", "pneumonia").isEmpty())
        assertTrue(topicToolsFor("CLS", "Anticoagulants", "warfarin").isEmpty())
    }

    @Test fun primaryTableDrivesRelatedTopicsBeforeFallback() {
        // CURB-65 is in topicToolLinks (pneumonia): primary chips, no needs-review fallback.
        val primary = relatedTopicChipsForTool(TopicToolKind.SCORE, "CURB-65", "Respiratory")
        assertTrue(primary.topics.any { it.contains("pneumonia", ignoreCase = true) })
        assertTrue(!primary.needsReviewFallback)
        // A tool absent from the primary table falls back, labelled needs-review.
        val fallback = relatedTopicChipsForTool(TopicToolKind.SCORE, "MEOWS", "Obstetrics")
        assertTrue(fallback.topics.isNotEmpty())
        assertTrue(fallback.needsReviewFallback)
        // Unit converters still link nowhere.
        assertTrue(relatedTopicChipsForTool(TopicToolKind.CALCULATOR, "mg to g", "Unit converters").topics.isEmpty())
    }

    @Test fun everyToolHasRelatedTopicsOrExplicitExemption() {
        // M8.16 both directions: no score/calculator silently links nowhere — either the
        // single mapping yields related topics, or its group is explicitly exempt.
        for (def in clinicalScoreDefs + clinicalCalcDefs) {
            val chips = def.relatedTopicChips()
            if (isToolLinkExempt(def.toolGroup)) {
                assertTrue("exempt tool still links: ${def.toolName}", chips.topics.isEmpty())
            } else {
                assertTrue("no related topics: ${def.toolKind} ${def.toolName} (${def.toolGroup})",
                    chips.topics.isNotEmpty())
            }
        }
        assertEquals(setOf("Unit converters"), toolLinkExemptGroups)
    }

    @Test fun bedsideTopicsComeFromSingleMapping() {
        assertTrue(bedsideRelatedTopics.isNotEmpty())
        for ((id, topics) in bedsideRelatedTopics) {
            assertTrue("no bedside topics: $id", topics.isNotEmpty())
            assertEquals("duplicate bedside topics: $id", topics.size, topics.distinct().size)
        }
    }

    @Test fun reverseLookupForToolScreens() {
        val links = topicToolLinksForTool(TopicToolKind.SCORE, "CURB-65")
        assertEquals(1, links.size)
        assertTrue("pneumonia" in links.single().topicKeywords)
        assertTrue(topicToolLinksForTool(TopicToolKind.CALCULATOR, "CURB-65").isEmpty())
    }
}
