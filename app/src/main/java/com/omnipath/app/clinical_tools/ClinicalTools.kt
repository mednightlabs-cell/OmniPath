package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * This file holds the related-topics link layer (iteration #11): every calculator and score
 * card ends with chips that open the related condition topic in the catalogue, the reverse of the
 * score/calculator chips on condition pages. Topics are named, not hard-coded by entity ID, and
 * resolved against the shipped database at tap time, so a renamed entry degrades to a toast
 * instead of a dead link.
 */
// ── Related topics UI (M8 task 16) ──────────────────────────────────────────────────────
// The mapping itself (topicToolLinks, relatedTopicsForTool, bedsideRelatedTopics) lives in
// ClinicalToolEntityLinks.kt as the single source for both directions; this file only
// resolves a chip name exact-or-toast and renders the chips.

/** Opens the catalogue topic named [topic] through the existing entity navigation. */
internal fun MainActivity.openRelatedTopic(topic: String) {
    lifecycleScope.launch {
        val row = withContext(Dispatchers.IO) {
            val rows = knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("CON"), topic), 12, 0).orEmpty()
            // Exact catalogue name only (M8.4): never silently open a fuzzy first hit.
            rows.firstOrNull { it.name.substringBefore(" (").equals(topic, ignoreCase = true) }
                ?: rows.firstOrNull { it.name.equals(topic, ignoreCase = true) }
        }
        if (row == null) toast("Topic not found in the catalogue: $topic") else openEntity(row.id)
    }
}

/** "RELATED TOPICS" label plus one chip per related condition; hidden when there are none. */
internal fun MainActivity.addRelatedTopics(
    parent: LinearLayout, toolName: String, group: String, kind: TopicToolKind? = null
) {
    val chips = relatedTopicChipsForTool(kind, toolName, group)
    val topics = chips.topics
    if (topics.isEmpty()) return
    parent.addView(TextView(this).apply {
        text = if (chips.needsReviewFallback) "RELATED TOPICS · NEEDS REVIEW" else "RELATED TOPICS"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(primary())
        setPadding(0, dp(14), 0, dp(6))
    })
    parent.addView(chipFlow(topics.map { topic ->
        categoryChip(topic, false) { openRelatedTopic(topic) }
    }))
    if (chips.needsReviewFallback) {
        parent.addView(TextView(this).apply {
            text = "Suggested links (needs review) — check the topic fits this patient."
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            setPadding(0, dp(6), 0, dp(4))
        })
    }
}

/** Related-topic chips for an explicit topic list (Bedside quick-reference cards).
 * Tool-side suggested links, so labelled needs-review like the fallback chips (M8.16). */
internal fun MainActivity.addRelatedTopicChips(parent: LinearLayout, topics: List<String>) {
    if (topics.isEmpty()) return
    parent.addView(TextView(this).apply {
        text = "RELATED TOPICS · NEEDS REVIEW"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(primary())
        setPadding(0, dp(12), 0, dp(6))
    })
    parent.addView(chipFlow(topics.map { topic ->
        categoryChip(topic, false) { openRelatedTopic(topic) }
    }))
    parent.addView(TextView(this).apply {
        text = "Suggested links (needs review) — check the topic fits this patient."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setPadding(0, dp(6), 0, dp(4))
    })
}
