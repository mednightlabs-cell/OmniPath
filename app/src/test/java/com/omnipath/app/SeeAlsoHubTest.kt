package com.omnipath.app

import com.omnipath.app.data.KnowledgeDb
import com.omnipath.app.features.seeAlsoHubGroups
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v61 6C task 22: related-topic See-also hub aggregation. Pure logic — the
 * hub dedupes mention links across both directions, excludes self / twin /
 * siblings (already linked on the page), groups by topic type in a fixed
 * order, and caps each group while preserving the unique total.
 */
class SeeAlsoHubTest {

    private fun rel(id: String, name: String, type: String, how: String = "mention") =
        KnowledgeDb.Related(id, name, type, how)

    @Test fun `both directions dedupe to one topic with both relations`() {
        val groups = seeAlsoHubGroups(
            selfId = "CON:a",
            excludeIds = emptySet(),
            mentions = listOf(rel("CON:b", "Beta", "CON")),
            mentionedIn = listOf(rel("CON:b", "Beta", "CON"))
        )
        assertEquals(1, groups.size)
        assertEquals(1, groups[0].total)
        assertEquals(listOf("See also", "Mentioned in"), groups[0].topics[0].relations)
    }

    @Test fun `strongest link style wins when deduping`() {
        val groups = seeAlsoHubGroups(
            selfId = "CON:a",
            excludeIds = emptySet(),
            mentions = listOf(rel("DRG:x", "Drug X", "DRG", "mention")),
            mentionedIn = listOf(rel("DRG:x", "Drug X", "DRG", "structured"))
        )
        assertEquals("structured", groups[0].topics[0].related.how)
    }

    @Test fun `self twin and siblings are excluded`() {
        val groups = seeAlsoHubGroups(
            selfId = "CON:a",
            excludeIds = setOf("CON:a-paediatric", "CON:sibling"),
            mentions = listOf(
                rel("CON:a", "Alpha", "CON"),
                rel("CON:a-paediatric", "Alpha", "CON"),
                rel("CON:sibling", "Sibling", "CON"),
                rel("CON:kept", "Kept", "CON")
            ),
            mentionedIn = emptyList()
        )
        assertEquals(listOf("CON:kept"), groups[0].topics.map { it.related.id })
    }

    @Test fun `groups are ordered by type and topics documented-first then A-Z`() {
        val groups = seeAlsoHubGroups(
            selfId = "CLS:c",
            excludeIds = emptySet(),
            mentions = listOf(
                rel("ORG:o", "Organism", "ORG"),
                rel("CON:z", "Zeta", "CON"),
                rel("CON:b", "Beta", "CON", "structured"),
                rel("DRG:d", "Drug", "DRG"),
                rel("CLS:k", "Class", "CLS")
            ),
            mentionedIn = emptyList()
        )
        assertEquals(
            listOf("Conditions", "Drugs", "Drug classes", "Organisms"),
            groups.map { it.label }
        )
        assertEquals(listOf("Beta", "Zeta"), groups[0].topics.map { it.related.name })
    }

    @Test fun `cap limits shown topics but preserves unique total`() {
        val many = (1..30).map { rel("CON:c$it", "Condition $it", "CON") }
        val groups = seeAlsoHubGroups("CON:a", emptySet(), many, emptyList(), capPerGroup = 24)
        assertEquals(24, groups[0].topics.size)
        assertEquals(30, groups[0].total)
    }

    @Test fun `blank rows are skipped and empty input yields no groups`() {
        assertTrue(seeAlsoHubGroups("CON:a", emptySet(), emptyList(), emptyList()).isEmpty())
        val groups = seeAlsoHubGroups(
            "CON:a", emptySet(),
            listOf(rel("", "No id", "CON"), rel("CON:b", "", "CON")),
            emptyList()
        )
        assertTrue(groups.isEmpty())
    }

    @Test fun `unknown types fall into Other topics last`() {
        val groups = seeAlsoHubGroups(
            selfId = "CON:a",
            excludeIds = emptySet(),
            mentions = listOf(rel("XYZ:q", "Odd", "XYZ"), rel("CON:b", "Beta", "CON")),
            mentionedIn = emptyList()
        )
        assertEquals(listOf("Conditions", "Other topics"), groups.map { it.label })
    }
}
