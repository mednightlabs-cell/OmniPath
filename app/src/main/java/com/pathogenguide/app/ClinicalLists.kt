package com.pathogenguide.app

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

// Shared building blocks of the Calculators and Scores tabs. Both tabs show the same collapsible
// card and the same search + category-chip list; only the inputs and the arithmetic differ.

/** Bold section label that starts a group of cards (the category name, or a reference block). */
internal fun MainActivity.groupLabel(text: String): TextView = TextView(this).apply {
    this.text = text.uppercase(Locale.ROOT)
    textSize = ts(11f)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.06f
    setTextColor(primary())
    setPadding(0, dp(12), 0, dp(6))
}

/**
 * One collapsible card. The body is built on first open so long lists stay fast: [inputs] adds the
 * input widgets to the body and registers a reader (current value) and a reset action for each one;
 * [calculate] turns the values read on "Calculate" into a result shown on the panel.
 */
internal fun MainActivity.addToolCard(
    parent: LinearLayout,
    name: String,
    purpose: String,
    inputs: (body: LinearLayout, readers: MutableList<() -> Double>, resetters: MutableList<() -> Unit>) -> Unit,
    calculate: (values: List<Double>, panel: ResultPanel) -> Unit
) {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 14)
        setPadding(dp(13), dp(11), dp(13), dp(11))
    }
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        setPadding(0, dp(6), 0, 0)
    }
    val arrow = TextView(this).apply {
        text = "▸"
        textSize = ts(16f)
        setTextColor(primary())
        gravity = Gravity.CENTER
    }
    val header = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        foreground = selectableOverlay()
    }
    val copy = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    copy.addView(TextView(this).apply {
        text = name
        textSize = ts(15f)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    })
    copy.addView(TextView(this).apply {
        text = purpose
        textSize = ts(11f)
        setTextColor(muted())
        setPadding(0, dp(2), 0, 0)
    })
    header.addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    header.addView(arrow, LinearLayout.LayoutParams(dp(28), dp(28)))
    card.addView(header)

    var built = false
    fun buildBody() {
        built = true
        val readers = ArrayList<() -> Double>()
        val resetters = ArrayList<() -> Unit>()
        inputs(body, readers, resetters)
        val panel = resultPanel()
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        actions.addView(primaryButton("Calculate") {
            hideKeyboard()
            calculate(readers.map { it() }, panel)
        }, LinearLayout.LayoutParams(0, dp(42), 1f))
        actions.addView(textButton("Reset") {
            resetters.forEach { it() }
            panel.hide()
        }, LinearLayout.LayoutParams(dp(72), dp(42)).apply { marginStart = dp(8) })
        body.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        body.addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
    }
    header.setOnClickListener {
        val open = body.visibility != View.VISIBLE
        if (open && !built) buildBody()
        body.visibility = if (open) View.VISIBLE else View.GONE
        arrow.text = if (open) "▾" else "▸"
    }
    card.addView(body)
    parent.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
}

/**
 * Search box, category chips and the grouped cards of one tab. [noun] is the singular item name
 * ("calculator", "score"); [footer] may add blocks after the cards (called with `searching`).
 */
internal fun <D> MainActivity.fillToolList(
    body: LinearLayout,
    noun: String,
    intro: String,
    defs: List<D>,
    groups: List<String>,
    groupOf: (D) -> String,
    nameOf: (D) -> String,
    purposeOf: (D) -> String,
    selected: String?,
    query: String,
    reopen: (String?, String) -> Unit,
    addCard: (LinearLayout, D) -> Unit,
    footer: (cards: LinearLayout, searching: Boolean) -> Unit = { _, _ -> }
) {
    body.addView(TextView(this).apply {
        text = intro
        textSize = ts(12f)
        setTextColor(muted())
        setPadding(0, 0, 0, dp(8))
    })
    val search = EditText(this).apply {
        hint = "Search ${noun}s…"
        isSingleLine = true
        setText(query)
        setTextColor(fg())
        setHintTextColor(muted())
        background = roundedBtn(surfaceSoft(), lineColor(), 10)
        setPadding(dp(12), 0, dp(12), 0)
    }
    body.addView(search, LinearLayout.LayoutParams(-1, dp(44)))
    val chips = ArrayList<View>()
    chips.add(categoryChip("All  ${defs.size}", selected == null) { reopen(null, search.text.toString()) })
    groups.forEach { g ->
        val n = defs.count { groupOf(it) == g }
        if (n > 0) chips.add(categoryChip("$g  $n", selected == g) { reopen(g, "") })
    }
    body.addView(chipFlow(chips), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8); bottomMargin = dp(6) })
    val cards = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(cards)

    fun renderCards() {
        cards.removeAllViews()
        val q = search.text.toString().trim().lowercase(Locale.ROOT)
        val searching = q.isNotEmpty()
        var shown = 0
        groups.filter { searching || selected == null || it == selected }.forEach { g ->
            val inGroup = defs.filter { d ->
                groupOf(d) == g && (!searching || nameOf(d).lowercase(Locale.ROOT).contains(q) || purposeOf(d).lowercase(Locale.ROOT).contains(q))
            }
            if (inGroup.isEmpty()) return@forEach
            cards.addView(groupLabel(g))
            inGroup.forEach { addCard(cards, it); shown++ }
        }
        if (shown == 0) cards.addView(TextView(this).apply { text = "No $noun matches your search."; setTextColor(muted()); setPadding(0, dp(12), 0, 0) })
        if (selected == null && !searching) footer(cards, searching)
    }
    search.addTextChangedListener(SimpleTextWatcher { renderCards() })
    renderCards()
}
