package com.pathogenguide.app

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
    TourCard("Start here", "Browse Conditions, Organisms and Drugs. Suggested starting points come first; use Browse by to narrow by system, class or age.", "Emergencies stay one tap away under Conditions."),
    TourCard("Find it by name or symptom", "Search by name, switch to Symptoms to enter findings like fever + rash, or use Compare to view entries side by side."),
    TourCard("See the whole path", "Search a condition to draw its map — cause, presentation, diagnosis and treatment as branches. Tap a branch to expand it, tap again to collapse."),
    TourCard("Bedside tools, offline", "Scores, Calculators, Dosing, Interactions and Bedside references, all available without a connection."),
    TourCard("Make it yours", "Bookmarks, recently viewed pages and Theme Studio live here. You can replay this tour anytime from Guided tour.")
)

private val WALKTHROUGHS: Map<String, List<TourCard>> = mapOf(
    TAB_EXPLORE to listOf(
        TourCard("Pick a type", "Conditions, Organisms and Drugs switch the catalogue. Suggested starting points are listed first."),
        TourCard("Browse by", "Tap Browse by to narrow by system, class or age. The row always shows the path you picked, and it remembers if you left it open."),
        TourCard("Filters and sort", "Active filters appear as chips you can clear. Switch sort between Suggested, A–Z and Recently viewed. Emergencies keep their own order.")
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

/** Permanent "How this page works" chip for panel tabs (Explore carries it in its header). */
internal fun MainActivity.updateHowChip(tab: String) {
    if (!contentReady) return
    findViewWithTag<View>(root, "howChip")?.let { root.removeView(it) }
    if (tab == TAB_EXPLORE) return
    val chip = smallButton("How this page works") { showWalkthrough(tab, force = true) }.apply {
        tag = "howChip"
        elevation = dp(6).toFloat()
    }
    root.addView(chip, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply {
        topMargin = dp(76); rightMargin = dp(12)
    })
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
