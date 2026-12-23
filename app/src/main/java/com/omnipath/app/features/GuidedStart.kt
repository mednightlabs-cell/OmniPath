package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.app.Dialog
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

// Step 1 (Variant A Guided Start): Suggested-first seed ordering, first-run demo,
// and per-page walkthroughs. Seed list approved by Ahmed 2026-12-11 as-is
// (exact entity IDs, curated order; paediatric-only entries keep their place).
// Matching is exact-ID only; ranking happens in KnowledgeDb before paging.

internal const val SORT_SUGGESTED = "suggested"
internal const val SORT_AZ = "az"
internal const val SORT_RECENT = "recent"

internal object SuggestedSeeds {
    val conditions = listOf(
        "CON:malaria", "CON:community-acquired-bacterial-pneumonia", "CON:asthma",
        "CON:hypertension", "CON:type-2-diabetes-mellitus", "CON:urinary-tract-infections",
        "CON:pulmonary-tuberculosis", "CON:acute-gastroenteritis-with-dehydration",
        "CON:anaemia", "CON:sepsis", "CON:acute-bacterial-meningitis", "CON:typhoid-fever",
        "CON:dengue-fever", "CON:schistosomiasis", "CON:sickle-cell-disease",
        "CON:pre-eclampsia", "CON:postpartum-haemorrhage",
        "CON:chronic-obstructive-pulmonary-disease", "CON:chronic-kidney-disease",
        "CON:acute-kidney-injury", "CON:diabetic-ketoacidosis", "CON:acute-appendicitis",
        "CON:epilepsy", "CON:cholera", "CON:visceral-leishmaniasis", "CON:hiv-aids",
        "CON:measles", "CON:acute-otitis-media", "CON:cellulitis-erysipelas",
        "CON:peptic-ulcer-disease", "CON:migraine", "CON:low-back-pain",
        "CON:acute-rheumatic-fever"
    )
    val organisms = listOf(
        "ORG:PAR010", "ORG:BACT030", "ORG:BACT006", "ORG:BACT054", "ORG:BACT001",
        "ORG:BACT065", "ORG:BACT079", "ORG:PAR032", "ORG:PAR033", "ORG:VIR020", "ORG:VIR011"
    )
    val drugs = listOf(
        "DRG:paracetamol", "DRG:amoxicillin", "DRG:artemether-lumefantrine",
        "DRG:metformin-hydrochloride", "DRG:amlodipine", "DRG:salbutamol",
        "DRG:omeprazole", "DRG:ibuprofen", "DRG:metronidazole", "DRG:ceftriaxone",
        "DRG:prednisolone", "DRG:ciprofloxacin"
    )
    private val all: Set<String> = (conditions + organisms + drugs).toSet()
    fun forCategory(cat: String): List<String> = when (cat) {
        "ORG" -> organisms
        "DRG" -> drugs
        else -> conditions
    }
    fun isSuggested(entityId: String): Boolean = entityId in all
}

/** Priority IDs for the current Explore sort; empty means plain A–Z. Emergencies never reorder. */
internal fun MainActivity.exploreSortIds(): List<String> = when {
    emergencyMode -> emptyList()
    exploreSort == SORT_SUGGESTED -> SuggestedSeeds.forCategory(mainCat)
    exploreSort == SORT_RECENT -> recent.toList()
    else -> emptyList()
}

internal fun MainActivity.showSuggestedBadge(entityId: String): Boolean =
    currentTab == TAB_EXPLORE && !emergencyMode && exploreSort == SORT_SUGGESTED &&
        SuggestedSeeds.isSuggested(entityId)

// ── first-run demo + walkthroughs ──

private data class TourCard(val title: String, val body: String, val hint: String = "")

private val DEMO_CARDS = listOf(
    TourCard("Start here", "Browse Conditions, Organisms and Drugs. Suggested starting points come first; use Browse by to narrow by specialty and branch, class or pathogen group.", "Emergency & Toxicology & Trauma stays one tap away under Conditions."),
    TourCard("Find it by name or symptom", "Search by name, switch to Symptoms to enter findings like fever + rash, or use Compare to view entries side by side."),
    TourCard("See the whole path", "Search a condition to draw its map — cause, presentation, diagnosis and treatment as branches. Tap a branch to expand it, tap again to collapse."),
    TourCard("Bedside tools, offline", "Scores, Calculators, Dosing, Interactions and Bedside references, all available without a connection."),
    TourCard("Make it yours", "Bookmarks, recently viewed pages and Theme Studio live here. You can replay this tour anytime from Guided tour.")
)

private val WALKTHROUGHS: Map<String, List<TourCard>> = mapOf(
    TAB_EXPLORE to listOf(
        TourCard("Pick a type", "Conditions, Organisms and Drugs switch the catalogue. Suggested starting points are listed first."),
        TourCard("Browse by", "Tap Browse by to narrow by specialty and branch, class or pathogen group. The row always shows the path you picked, and it remembers if you left it open."),
        TourCard("Filters and sort", "Active filters appear as chips you can clear. Switch sort between Suggested, A–Z and Recently viewed. Emergency & Toxicology & Trauma keeps its own order.")
    ),
    TAB_SEARCH to listOf(
        TourCard("Three ways in", "Search by name, enter Symptoms, or Compare entries. Switch modes at the top."),
        TourCard("Symptoms", "Add findings one at a time, like fever + rash. Clear all removes them and resets the list."),
        TourCard("Compare", "Add entries to the selection, then compare them side by side. Clear selection starts over.")
    ),
    TAB_COMPARE to listOf(
        TourCard("Pick a condition", "Search above to draw its map. Open page jumps to the full reference entry."),
        TourCard("Expand branches", "Tap a branch to expand its details, tap again to collapse. The map refits when you return to this page."),
        TourCard("Clear map", "Clear map empties the canvas for a new condition. Your saved path edits are kept.")
    ),
    TAB_TOOLS to listOf(
        TourCard("Five toolboxes", "Scores, Calculators, Dosing, Interactions and Bedside are separate tabs at the top."),
        TourCard("Scores and calculators", "Enter the findings and the result updates with its meaning, not just a number."),
        TourCard("Dosing and interactions", "Check a drug's dosing reference and its interactions before you prescribe.")
    ),
    TAB_OPTIONS to listOf(
        TourCard("Your saved pages", "Bookmarks and Recently viewed live here. Clear removes a list without touching the reference data."),
        TourCard("Theme Studio", "Change palettes, cell shapes and line styles. The emblem follows your theme."),
        TourCard("Replay the tour", "Guided tour replays the 5-card introduction anytime. Reset local settings clears history, bookmarks and recents on this device.")
    )
)

internal fun MainActivity.guidedPrefs() = getPreferences(0)

/** Fresh installs see the demo once; existing users are never auto-prompted. */
internal fun MainActivity.maybeShowFirstRunDemo() {
    val prefs = guidedPrefs()
    if (prefs.getBoolean("demo_completed", false)) return
    val existingUser = listOf("bookmarks", "history", "recent", "mainCat").any { prefs.contains(it) }
    if (existingUser) {
        prefs.edit().putBoolean("demo_completed", true).apply()
        return
    }
    showFirstRunDemo(force = false)
}

internal fun MainActivity.showFirstRunDemo(force: Boolean) {
    if (!force && guidedPrefs().getBoolean("demo_completed", false)) return
    showTourCards(DEMO_CARDS, lastLabel = "Get started") {
        guidedPrefs().edit().putBoolean("demo_completed", true).apply()
    }
}

internal fun MainActivity.showWalkthrough(tab: String, force: Boolean) {
    val key = "walkthrough_seen_$tab"
    if (!force && guidedPrefs().getBoolean(key, false)) return
    val steps = WALKTHROUGHS[tab] ?: return
    showTourCards(steps, lastLabel = "Done") {
        guidedPrefs().edit().putBoolean(key, true).apply()
    }
}

/** Non-blocking first-visit hint; tapping starts the walkthrough, ✕ dismisses for good. */
internal fun MainActivity.onTabFirstShown(tab: String) {
    removeWalkthroughHint()
    if (!guidedPrefs().getBoolean("demo_completed", false)) return
    if (guidedPrefs().getBoolean("walkthrough_seen_$tab", false)) return
    if (!contentReady) return
    val hint = LinearLayout(this).apply {
        tag = "walkthroughHint"
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16), dp(10), dp(8), dp(10))
        background = rounded(cardBg(), blend(lineColor(), primary(), 0.45f), 16, 1)
        elevation = dp(8).toFloat()
        isClickable = true
        isFocusable = true
        contentDescription = "How this page works. Tap for a short walkthrough."
        setOnClickListener { removeWalkthroughHint(); showWalkthrough(tab, force = true) }
    }
    hint.addView(TextView(this).apply {
        text = "How this page works"
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
    }, LinearLayout.LayoutParams(0, -2, 1f))
    hint.addView(TextView(this).apply {
        text = "✕"
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(muted())
        gravity = Gravity.CENTER
        contentDescription = "Dismiss walkthrough hint"
        isClickable = true
        isFocusable = true
        setPadding(dp(10), dp(6), dp(10), dp(6))
        setOnClickListener {
            guidedPrefs().edit().putBoolean("walkthrough_seen_$tab", true).apply()
            removeWalkthroughHint()
        }
    })
    root.addView(hint, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
        leftMargin = dp(14); rightMargin = dp(14); bottomMargin = dp(84)
    })
}

internal fun MainActivity.removeWalkthroughHint() {
    if (!contentReady) return
    findViewWithTag<View>(root, "walkthroughHint")?.let { root.removeView(it) }
}

// ── page guides in Settings ──
// The permanent per-page "How this page works" button was removed: the first-visit
// hint above already offers the walkthrough in place, so the lasting copy lives in
// Settings as one guide per tab — a drawn mock screenshot of the page, what happens
// on it, and a replay of that page's walkthrough cards.

private data class PageGuide(val tab: String, val name: String, val summary: String)

private val PAGE_GUIDES = listOf(
    PageGuide(TAB_EXPLORE, "Explore", "The catalogue. Pick Conditions, Organisms or Drugs, narrow with Browse by and Filters, then tap a card to open it. Suggested starting points come first."),
    PageGuide(TAB_SEARCH, "Search", "Find an entry by name, enter symptoms to narrow a differential, or add entries to Compare and view them side by side."),
    PageGuide(TAB_COMPARE, "Omni path", "One condition drawn as a map: cause, presentation, diagnosis and treatment as branches you tap to expand or collapse."),
    PageGuide(TAB_TOOLS, "Tools", "Bedside toolboxes — Scores, Calculators, Dosing, Interactions and Bedside references — that work offline."),
    PageGuide(TAB_OPTIONS, "Settings", "Appearance and Theme Studio, your saved searches, bookmarks and recent pages, the guided tour and these page guides.")
)

/** One guide card per tab, for the Settings page. */
internal fun MainActivity.pageGuidesSection(): View {
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    PAGE_GUIDES.forEachIndexed { i, guide ->
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(cardBg(), lineColor(), 18, 1)
            elevation = dp(2).toFloat()
        }
        card.addView(TextView(this).apply {
            text = guide.name
            textSize = ts(TypeScale.SP_ITEM_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        })
        card.addView(mockScreenshot(guide), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(10); bottomMargin = dp(10)
        })
        card.addView(TextView(this).apply {
            text = guide.summary
            textSize = ts(TypeScale.SP_BODY_MD)
            setTextColor(muted())
            setLineSpacing(0f, 1.3f)
        })
        WALKTHROUGHS[guide.tab].orEmpty().forEach { step ->
            card.addView(TextView(this).apply {
                text = "•  ${step.title} — ${step.body}"
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(muted())
                setLineSpacing(0f, 1.25f)
                setPadding(0, dp(7), 0, 0)
            })
        }
        card.addView(smallButton("Replay ${guide.name} walkthrough") {
            showWalkthrough(guide.tab, force = true)
        }, LinearLayout.LayoutParams(-2, dp(38)).apply { topMargin = dp(12) })
        col.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
            if (i > 0) topMargin = dp(12)
        })
    }
    return col
}

/**
 * A drawn, screenshot-like miniature of [guide]'s page: the page's own controls in
 * miniature inside a phone frame, with that tab lit in the bottom bar. Drawn with
 * views (no image assets) so it follows the current theme.
 */
private fun MainActivity.mockScreenshot(guide: PageGuide): View {
    val frame = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(10), dp(12), dp(8))
        background = rounded(bg(), blend(lineColor(), primary(), 0.35f), 16, 1)
        contentDescription = "Picture of the ${guide.name} page"
    }
    frame.addView(mockTitleBar(guide.name))
    when (guide.tab) {
        TAB_EXPLORE -> {
            frame.addView(mockChipRow(listOf("Conditions" to true, "Organisms" to false, "Drugs" to false)))
            frame.addView(mockRow("▸  Browse by: All conditions"))
            frame.addView(mockRow("▸  Filters"))
            frame.addView(mockCard("＋  ☆", "Suggested starting point", "Tap a card to open it"))
            frame.addView(mockCard("＋  ☆", "Next entry", "＋ compares · ☆ bookmarks"))
        }
        TAB_SEARCH -> {
            frame.addView(mockRow("⌕  Search conditions, organisms and drugs…"))
            frame.addView(mockChipRow(listOf("Search" to true, "Symptoms" to false, "Compare" to false)))
            frame.addView(mockCard("", "Matching entry", "Tap to open the full page"))
            frame.addView(mockCard("", "Another match", "History and bookmarks show when empty"))
        }
        TAB_COMPARE -> {
            frame.addView(mockRow("⌕  Search a condition to map…"))
            frame.addView(mockNode("Condition", centered = true, filled = true))
            frame.addView(mockChipRow(listOf("Cause" to false, "Presentation" to true, "Diagnosis" to false)))
            frame.addView(mockNode("Tap a branch to expand it", centered = true, filled = false))
            frame.addView(mockChipRow(listOf("Treatment" to false, "Open page →" to false)))
        }
        TAB_TOOLS -> {
            frame.addView(mockChipRow(listOf("Scores" to true, "Calculators" to false, "Dosing" to false)))
            frame.addView(mockChipRow(listOf("Interactions" to false, "Bedside" to false)))
            frame.addView(mockCard("", "Enter the findings", "The result updates with its meaning"))
            frame.addView(mockRow("Check dosing and interactions before prescribing"))
        }
        else -> {
            frame.addView(mockRow("Appearance · Theme Studio"))
            frame.addView(mockRow("Saved: history · bookmarks · recent"))
            frame.addView(mockRow("Guided tour · Replay"))
            frame.addView(mockRow("Page guides — you are here"))
        }
    }
    frame.addView(mockNavBar(guide.tab), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    return frame
}

private fun MainActivity.mockTitleBar(name: String): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, 0, 0, dp(8))
        addView(TextView(this@mockTitleBar).apply {
            text = "● ● ●"
            textSize = ts(TypeScale.SP_NANO)
            setTextColor(muted())
        })
        addView(TextView(this@mockTitleBar).apply {
            text = name
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(TextView(this@mockTitleBar).apply {
            text = "OmniPath"
            textSize = ts(TypeScale.SP_NANO)
            setTextColor(muted())
        })
    }

private fun MainActivity.mockChipRow(chips: List<Pair<String, Boolean>>): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        chips.forEachIndexed { i, (label, filled) ->
            addView(TextView(this@mockChipRow).apply {
                text = label
                textSize = ts(TypeScale.SP_NANO_LG)
                setTypeface(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(if (filled) onPrimary() else fg())
                setPadding(dp(6), dp(6), dp(6), dp(6))
                background = roundedBtn(if (filled) primary() else cardBg(), if (filled) primary() else lineColor(), 99)
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) marginStart = dp(6) })
        }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) }
    }

private fun MainActivity.mockRow(label: String): View = TextView(this).apply {
    text = label
    textSize = ts(TypeScale.SP_CAPTION)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(fg())
    maxLines = 1
    ellipsize = android.text.TextUtils.TruncateAt.END
    setPadding(dp(10), dp(8), dp(10), dp(8))
    background = roundedBtn(cardBg(), lineColor(), 10)
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) }
}

private fun MainActivity.mockCard(icons: String, title: String, body: String): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(10), dp(8), dp(10), dp(8))
        background = rounded(cardBg(), lineColor(), 12, 1)
        if (icons.isNotBlank()) addView(TextView(this@mockCard).apply {
            text = icons
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            gravity = Gravity.END
        })
        addView(TextView(this@mockCard).apply {
            text = title
            textSize = ts(TypeScale.SP_CAPTION_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        addView(TextView(this@mockCard).apply {
            text = body
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(muted())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) }
    }

private fun MainActivity.mockNode(label: String, centered: Boolean, filled: Boolean): View =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = if (centered) Gravity.CENTER else Gravity.START
        addView(TextView(this@mockNode).apply {
            text = label
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTextColor(if (filled) onPrimary() else primary())
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = roundedBtn(
                if (filled) primary() else blend(cardBg(), primary(), 0.10f),
                blend(lineColor(), primary(), 0.45f), 99
            )
        })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
    }

private fun MainActivity.mockNavBar(current: String): View {
    val tabs = listOf(
        TAB_OPTIONS to "Settings", TAB_TOOLS to "Tools", TAB_COMPARE to "Omni path",
        TAB_SEARCH to "Search", TAB_EXPLORE to "Explore"
    )
    return LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(4), dp(5), dp(4), dp(5))
        background = rounded(cardBg(), lineColor(), 12, 1)
        tabs.forEach { (tab, label) ->
            val selected = tab == current
            addView(TextView(this@mockNavBar).apply {
                text = label
                textSize = ts(TypeScale.SP_NANO)
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(if (selected) primary() else muted())
                setPadding(dp(2), dp(5), dp(2), dp(5))
                if (selected) background = rounded(
                    blend(cardBg(), primary(), 0.14f), blend(lineColor(), primary(), 0.45f), 9
                )
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }
}

/**
 * Card sequence dialog. Skip is visible on every card and persists immediately via
 * [onFinished]; outside-tap and system back count as Skip. The counter is read by
 * TalkBack and the title is a heading.
 */
private fun MainActivity.showTourCards(cards: List<TourCard>, lastLabel: String, onFinished: () -> Unit) {
    var index = 0
    var finished = false
    fun finish() { if (!finished) { finished = true; onFinished() } }
    val dialog = Dialog(this)
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(20), dp(22), dp(18))
        background = rounded(cardBg(), lineColor(), 22, 1)
    }
    val counter = eyebrow("")
    val title = TextView(this).apply {
        textSize = ts(TypeScale.SP_HEAD_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(6), 0, dp(8))
        if (android.os.Build.VERSION.SDK_INT >= 28) isAccessibilityHeading = true
    }
    val body = TextView(this).apply {
        textSize = ts(TypeScale.SP_BODY_LG)
        setTextColor(muted())
        setLineSpacing(0f, 1.3f)
    }
    val hint = TextView(this).apply {
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        setPadding(0, dp(12), 0, 0)
    }
    val buttons = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(18), 0, 0)
    }
    lateinit var render: () -> Unit
    val skip = textButton("Skip tour") { finish(); dialog.dismiss() }
    val next = primaryButton("Next") {
        if (index >= cards.lastIndex) { finish(); dialog.dismiss() } else { index++; render() }
    }
    buttons.addView(skip)
    buttons.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
    buttons.addView(next)
    col.addView(counter); col.addView(title); col.addView(body); col.addView(hint); col.addView(buttons)
    render = {
        val card = cards[index]
        counter.text = "${index + 1} OF ${cards.size}"
        counter.contentDescription = "Card ${index + 1} of ${cards.size}"
        title.text = card.title
        body.text = card.body
        hint.text = card.hint
        hint.visibility = if (card.hint.isBlank()) View.GONE else View.VISIBLE
        (next as TextView).text = if (index >= cards.lastIndex) lastLabel else "Next"
        title.announceForAccessibility("${card.title}. Card ${index + 1} of ${cards.size}.")
    }
    render()
    dialog.setContentView(col, ViewGroup.LayoutParams(dp(340), ViewGroup.LayoutParams.WRAP_CONTENT))
    dialog.setCanceledOnTouchOutside(true)
    dialog.setOnCancelListener { finish() }
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    dialog.show()
}
