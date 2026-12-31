package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

// Iteration problem 2: related scores/calculators inside a condition/drug topic detail.
// The topic → tool mapping itself lives in ClinicalToolEntityLinks.kt (topicToolLinks, the
// single M8.16 source for both directions) so problem 11 (tool → related topics) reuses the
// same table in reverse via topicToolLinksForTool(). This file only renders the quick-link
// chips and opens the tool.
//
// Navigation note: the Tools tab (ClinicalModules.buildClinicalModules) has no deep-link entry
// point for one named score/calculator — selectTab(TAB_TOOLS) always lands on the Scores list —
// so a chip opens the exact existing tool card (addScoreCard/addCalcCard, the same cards the
// Tools tab shows) in an overlay above the topic, keeping the topic underneath. An explicit
// "Open the Tools tab" action is offered inside for the full library.

/**
 * Adds the "Related scores & calculators" quick links for [e] to [body], below the topic title.
 * Adds nothing when the mapping has no suggested tool for this topic.
 */
internal fun MainActivity.addRelatedToolLinks(body: LinearLayout, e: KnowledgeDb.Entity) {
    val links = topicToolsFor(e.type, e.name, e.subtitle)
    if (links.isEmpty()) return
    body.addView(sectionHeading("Related scores & calculators"))
    val flow = FlowLayout(this).apply { horizontalGap = dp(7); verticalGap = dp(7) }
    links.forEach { link ->
        val kindLabel = if (link.kind == TopicToolKind.SCORE) "Score" else "Calculator"
        val chip = categoryChip("${link.toolName} · $kindLabel ›", false) { openTopicTool(link) }
        // Wrap content: a long tool name must wrap inside its chip, never clip at a fixed height.
        chip.layoutParams = ViewGroup.MarginLayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        flow.addView(chip)
    }
    body.addView(flow, LinearLayout.LayoutParams(-1, -2))
    body.addView(TextView(this).apply {
        text = "Suggested links (needs review) — opens the existing Tools score/calculator. " +
            "Check it fits this patient before using its result."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.2f)
        setPadding(0, dp(7), 0, dp(4))
    })
}

/** Opens one existing Tools score/calculator card above the current topic page. */
internal fun MainActivity.openTopicTool(link: TopicToolLink) {
    val score = if (link.kind == TopicToolKind.SCORE) {
        clinicalScoreDefs.firstOrNull { it.name == link.toolName }
    } else null
    val calc = if (link.kind == TopicToolKind.CALCULATOR) {
        clinicalCalcDefs.firstOrNull { it.name == link.toolName }
    } else null
    if (score == null && calc == null) {
        toast("This tool could not be found in the Tools library.")
        return
    }
    hideKeyboard()

    var overlay: FrameLayout? = null
    fun closeOverlay() {
        overlay?.let { (it.parent as? ViewGroup)?.removeView(it) }
        overlay = null
    }

    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        clipToOutline = true
    }
    val header = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16), dp(12), dp(10), dp(8))
    }
    val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    heading.addView(eyebrow(if (link.kind == TopicToolKind.SCORE) "SCORE · TOOLS" else "CALCULATOR · TOOLS"))
    heading.addView(TextView(this).apply {
        text = link.toolName
        textSize = ts(TypeScale.SP_HEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setLineSpacing(0f, 1.1f)
        setPadding(0, dp(3), dp(8), 0)
    })
    header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
    header.addView(iconAction("×", fg(), false, "Close tool") { closeOverlay() })
    surface.addView(header, LinearLayout.LayoutParams(-1, -2))
    surface.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)))

    val content = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(24))
    }
    // The exact card the Tools tab shows (purpose, inputs, calculate, interpretation, caution).
    if (score != null) addScoreCard(content, score) else addCalcCard(content, calc!!)
    // Tool cards start collapsed in the Tools list; a quick link should land ready to use, so
    // expand the card just added (its first child is the tappable header). Guarded: if the card
    // layout ever changes, the card simply stays collapsed and tappable as in Tools.
    val card = content.getChildAt(content.childCount - 1) as? ViewGroup
    (card?.getChildAt(0))?.performClick()
    content.addView(textButton("Open the full Tools tab") {
        closeOverlay()
        closeEntities()
        selectTab(TAB_TOOLS)
    }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    val scroll = ScrollView(this).apply { clipToPadding = false; isFillViewport = false }
    scroll.addView(content, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ))
    surface.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
    overlay = presentContentOverlay(surface, 760, 92) { closeOverlay() }
}
