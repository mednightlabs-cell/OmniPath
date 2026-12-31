package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Interactions tab (v43). Three layers, each labelled with what it is:
//   1. shared class parents            → duplicate therapy / additive effect prompt
//   2. the drug's own section text     → quoted verbatim, never parsed into advice
//   3. name-match cross-reference      → textual match only, direction shown
// Mention-derived INTERACTS_WITH edges are shown as a fourth, explicitly labelled layer.
// No severity grading exists in the data, so none is displayed anywhere on this screen.

/** Loads everything the checker needs for one drug. Call on a background thread. */
private fun MainActivity.loadInteractionDrug(id: String, name: String): InteractionDrug {
    val db = knowledge()
    val sections = db?.allSections(id).orEmpty()
    fun textOf(heading: String): String = sections
        .filter { it.heading.equals(heading, ignoreCase = true) }
        .joinToString("\n") { it.body.trim() }
        .trim()
    val classes = db?.classParents(id).orEmpty()
    return InteractionDrug(
        id = id,
        name = name,
        aliases = db?.aliases(id).orEmpty(),
        classIds = classes.map { it.id },
        classNames = classes.map { it.name },
        interactionText = textOf("Interactions"),
        contraindicationText = textOf("Contraindications"),
        mentionIds = db?.mentionLinkedDrugs(id).orEmpty().map { it.id }
    )
}

internal fun MainActivity.fillInteractionsTool(body: LinearLayout) {
    val selected = mutableListOf<InteractionDrug>()
    var searchJob: Job? = null

    body.addView(TextView(this).apply {
        text = "Interaction and duplicate-therapy check"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(6))
    })

    val coverage = TextView(this).apply {
        text = knowledge()?.interactionCoverage?.let {
            coverageLine(
                CoverageNumbers(
                    it.totalDrugs, it.withClassParent, it.withInteractionText,
                    it.withContraindicationText, it.withMentionLink
                )
            )
        } ?: "Coverage figures are unavailable because the drug list could not be read."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(10))
    }
    body.addView(coverage)

    val search = EditText(this).apply {
        hint = "Add a drug (up to $MAX_INTERACTION_DRUGS)…"
        isSingleLine = true
        setTextColor(fg())
        setHintTextColor(muted())
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        textSize = ts(TypeScale.SP_BODY_MD)
        setPadding(dp(14), 0, dp(14), 0)
    }
    body.addView(search, LinearLayout.LayoutParams(-1, dp(52)))

    val suggestions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(suggestions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })

    val chips = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(chips, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })

    val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    body.addView(results, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

    // ── result rendering ──────────────────────────────────────────────────────

    fun card(fill: Int, stroke: Int, build: LinearLayout.() -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(fill, stroke, 15)
            setPadding(dp(15), dp(13), dp(15), dp(14))
        }
        box.build()
        results.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    fun headLine(parent: LinearLayout, text: String, color: Int) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(color)
        })
    }

    fun labelLine(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = 0.08f
            setTextColor(muted())
            setPadding(0, dp(9), 0, dp(3))
        })
    }

    /** Tappable name chip that opens the entity profile (drug or class). */
    fun profileChips(parent: LinearLayout, chips: List<Pair<String, String>>) {
        val flow = FlowLayout(this).apply { horizontalGap = dp(6); verticalGap = dp(6) }
        chips.forEach { (id, name) ->
            flow.addView(smallButton(name) { openEntity(id) })
        }
        parent.addView(flow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
    }

    fun bodyLine(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.28f)
            setTextIsSelectable(true)
        })
    }

    fun quoteLine(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.3f)
            setTextIsSelectable(true)
            background = rounded(surfaceSoft(), Color.TRANSPARENT, 10)
            setPadding(dp(11), dp(9), dp(11), dp(9))
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5) })
    }

    /** Collapsed card holding one drug's own text, quoted exactly as shipped. */
    fun sourceTextCard(drug: InteractionDrug) {
        card(cardBg(), lineColor()) {
            val head = TextView(this@fillInteractionsTool).apply {
                text = "${drug.name}: own interaction text  ▸"
                textSize = ts(TypeScale.SP_BODY_MD)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(primary())
                minHeight = dp(38)
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
            }
            val panel = LinearLayout(this@fillInteractionsTool).apply {
                orientation = LinearLayout.VERTICAL
                visibility = View.GONE
            }
            listOf("Interactions" to drug.interactionText, "Contraindications" to drug.contraindicationText)
                .forEach { (heading, text) ->
                    labelLine(panel, heading.uppercase())
                    bodyLine(panel, if (text.isBlank()) "No $heading text is shipped for this drug." else text)
                }
            head.setOnClickListener {
                val open = panel.visibility != View.VISIBLE
                panel.visibility = if (open) View.VISIBLE else View.GONE
                head.text = "${drug.name}: own interaction text  " + if (open) "▾" else "▸"
            }
            addView(head)
            addView(smallButton("Open profile") { openEntity(drug.id) })
            addView(panel)
        }
    }

    fun renderResults() {
        results.removeAllViews()
        if (selected.size < 2) {
            results.addView(TextView(this).apply {
                text = if (selected.isEmpty())
                    "Add two or more drugs to compare them."
                else "Add one more drug to compare."
                textSize = ts(TypeScale.SP_BODY_SM)
                setTextColor(muted())
                setPadding(0, dp(6), 0, dp(6))
            })
            selected.forEach { sourceTextCard(it) }
            return
        }

        analyseSelection(selected).forEach { f ->
            val hasFinding = !f.isEmpty
            card(
                if (hasFinding) blend(cardBg(), accent(), 0.07f) else cardBg(),
                if (hasFinding) blend(lineColor(), accent(), 0.5f) else lineColor()
            ) {
                headLine(this, "${f.aName} + ${f.bName}", if (hasFinding) fg() else muted())
                profileChips(this, listOf(f.aId to f.aName, f.bId to f.bName))

                if (f.sharedClasses.isNotEmpty()) {
                    labelLine(this, "SAME CLASS · DUPLICATE THERAPY")
                    bodyLine(
                        this,
                        "Both are members of " +
                            f.sharedClasses.joinToString(", ") { it.className } +
                            ". Check for duplicate therapy and additive effects."
                    )
                    profileChips(this, f.sharedClasses.map { it.classId to it.className })
                }

                if (f.textMatches.isNotEmpty()) {
                    labelLine(this, "NAME MATCH IN SHIPPED TEXT")
                    f.textMatches.take(8).forEach { m ->
                        bodyLine(this, "${m.fromName} · ${m.heading} · matched \"${m.matchedTerm}\"")
                        quoteLine(this, m.sentence)
                    }
                    if (f.textMatches.size > 8) {
                        bodyLine(this, "${f.textMatches.size - 8} further matching sentences are in the drug's own text below.")
                    }
                }

                if (f.mentionLinked) {
                    labelLine(this, "MENTION LINK")
                    bodyLine(
                        this,
                        "These two drugs are joined by a mention link derived from interaction text. " +
                            "A mention link is not a severity-graded interaction record."
                    )
                }

                if (!hasFinding) {
                    labelLine(this, "NO MATCH FOUND")
                    bodyLine(
                        this,
                        "No shared class, no naming sentence and no mention link was found for this pair. " +
                            "That is an absence of text, not evidence of safety."
                    )
                }
            }
        }

        selected.forEach { sourceTextCard(it) }

        results.addView(TextView(this).apply {
            text = INTERACTION_LIMITS_NOTE
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            setLineSpacing(0f, 1.25f)
            setPadding(0, dp(4), 0, dp(10))
        })
    }

    // ── selection chips ───────────────────────────────────────────────────────

    fun renderChips() {
        chips.removeAllViews()
        if (selected.isEmpty()) return
        chips.addView(categoryLabelView("SELECTED  ${selected.size}/$MAX_INTERACTION_DRUGS"))
        val flow = FlowLayout(this).apply { horizontalGap = dp(6); verticalGap = dp(6) }
        selected.toList().forEach { drug ->
            flow.addView(selectedChip(drug.name) {
                selected.removeAll { it.id == drug.id }
                renderChips()
                renderResults()
            })
        }
        if (selected.size > 1) {
            flow.addView(smallButton("Clear all") {
                selected.clear(); renderChips(); renderResults()
            })
        }
        chips.addView(flow)
    }

    fun addDrug(id: String, name: String) {
        if (selected.any { it.id == id }) return
        if (selected.size >= MAX_INTERACTION_DRUGS) {
            toast("Up to $MAX_INTERACTION_DRUGS drugs can be compared at once.")
            return
        }
        lifecycleScope.launch {
            val drug = withContext(Dispatchers.IO) { loadInteractionDrug(id, name) }
            selected.add(drug)
            suggestions.removeAllViews()
            search.setText("")
            hideKeyboard()
            renderChips()
            renderResults()
        }
    }

    fun runSuggest(text: String) {
        searchJob?.cancel()
        if (text.trim().length < 2) { suggestions.removeAllViews(); return }
        searchJob = lifecycleScope.launch {
            delay(180)
            val rows = withContext(Dispatchers.IO) {
                knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("DRG"), text.trim()), 8, 0).orEmpty()
            }
            suggestions.removeAllViews()
            rows.forEach { r ->
                suggestions.addView(TextView(this@fillInteractionsTool).apply {
                    this.text = r.name
                    textSize = ts(TypeScale.SP_BODY_SM)
                    setTextColor(fg())
                    minHeight = dp(42)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(13), dp(8), dp(13), dp(8))
                    background = rounded(cardBg(), lineColor(), 11)
                    foreground = selectableOverlay()
                    isClickable = true
                    setOnClickListener { addDrug(r.id, r.name) }
                }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
            }
        }
    }

    search.addTextChangedListener(SimpleTextWatcher { runSuggest(it.toString()) })

    renderChips()
    renderResults()
}
