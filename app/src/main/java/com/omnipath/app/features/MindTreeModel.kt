package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import android.graphics.Color

/**
 * Omni path mind tree — model layer. A care path (PathModel) is mapped to a vertical trunk of
 * AKI-style stages (Definition → Causes → Pathophysiology → Clinical assessment → Investigations
 * → Management → Complications → Recovery & follow-up → Your path). Each stage's top-level
 * branches are subcategory lanes; each lane has sub-branches and every cell carries a short card.
 * The renderer decides how lanes are laid out around the trunk.
 *
 * Text markup inside a card: "⟦TYPE:id|label⟧" is a link (see linked()), "{{...}}" is text that was
 * added to fill a database gap and is drawn with a dotted underline until a clinician reviews it.
 */
internal data class MtBranch(
    val label: String,
    val body: String,
    val src: String,
    val subs: List<MtBranch> = emptyList(),
    val warn: Boolean = false,
    /**
     * Own-step stored confidence (0..1) when this branch is that step; null for
     * lanes, synthetic/detail branches and steps with no stored score. Never an
     * aggregate of sub-branches (Yamamoto ruling, demo lane slice 1).
     */
    val confidence: Double? = null
)

/** Demo-blind chip format pending demo-match check: whole percent, e.g. "Confidence 90%". */
internal fun mtConfidenceLabel(confidence: Double): String =
    "Confidence " + kotlin.math.round(confidence * 100).toInt() + "%"

internal data class MtStage(
    val kind: String,            // def | exp | pat | dx | tx | cmp  (colour role)
    val typeLabel: String,       // canonical block label, in canonical order
    val title: String,
    val time: String,
    val branches: List<MtBranch>
)

private val DISPLAY_FILLER = Regex(
    "Recorded clinical feature(?: of this condition)?[:.]?|" +
        "Listed in the database as used(?: for this condition)?[;.]?|" +
        "Listed as used for this condition; structured dosing rows are not available in the bundled drug data \\(gap\\)\\.|" +
        "Recorded for this condition\\.|derived from mentions|not established",
    RegexOption.IGNORE_CASE
)

/**
 * v49 display boundary: provenance/review state is structured metadata packed into
 * References, so generated filler and raw review braces never reach clinical text.
 * Link markup is preserved for linked()/mtText() to parse after cleaning.
 */
internal fun cleanDisplayText(raw: String): String =
    DISPLAY_FILLER.replace(raw.replace("{{", "").replace("}}", ""), "")
        .replace(Regex("[ \t]+"), " ")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim(' ', '\n', '·', ';')

/** Strips markers/filler for plain-text views (Summary, Full tree, exports). */
internal fun String.noAdded(): String = cleanDisplayText(this)

/** v38 bookkeeping attributes that drive the tree but are not shown as step details. */
internal val MT_HIDDEN_ATTRS = setOf("added", "timing_src", "role", "group", "switch", "confidence", "source_quality", "rank", "expanded_from_class")

/** Longest card body drawn in a mind-tree cell before it is cut at a word boundary with an ellipsis. */
internal const val MT_CARD_BODY_MAX_CHARS = 300

// ───────────── theme accessors (Theme Studio: "Omni path tree") ─────────────

internal val MT_KINDS = listOf(
    "def" to "Definition", "exp" to "Cause", "pat" to "Assessment",
    "dx" to "Investigations", "tx" to "Management", "cmp" to "Complications"
)

private fun mtDefault(kind: String, dark: Boolean): Int = when (kind) {
    "def" -> if (dark) Color.rgb(255, 209, 102) else Color.rgb(161, 98, 7)
    "exp" -> if (dark) Color.rgb(62, 201, 182) else Color.rgb(11, 133, 119)
    "pat" -> if (dark) Color.rgb(187, 155, 242) else Color.rgb(109, 67, 184)
    "dx" -> if (dark) Color.rgb(130, 178, 255) else Color.rgb(39, 99, 198)
    "tx" -> if (dark) Color.rgb(95, 213, 152) else Color.rgb(23, 122, 75)
    else -> if (dark) Color.rgb(255, 135, 168) else Color.rgb(176, 30, 70)
}

/** Colour of a stage: the per-step colour, or one unified colour when the tree colour mode is "Unified". */
internal fun MainActivity.treeColor(kind: String): Int {
    val mode = if (dark) "dark." else "light."
    if (treeColorMode == 1) return colorOverrides[mode + "t_uni"] ?: cp.primary
    return colorOverrides[mode + "t_" + kind] ?: mtDefault(kind, dark)
}

/** Colour of the connecting lines: follows the stage colour, or one custom line colour. */
internal fun MainActivity.treeLineColor(kind: String): Int {
    if (treeLineMode == 1) return colorOverrides[(if (dark) "dark." else "light.") + "t_line"] ?: muted()
    return treeColor(kind)
}

internal fun MainActivity.treeRoleDefault(role: String): Int = when (role) {
    "t_uni" -> cp.primary
    "t_line" -> muted()
    else -> mtDefault(role.removePrefix("t_"), dark)
}

// ───────────── mapping a care path to stages ─────────────

private val PAED = Regex("\\s*(\u00b7|\\()\\s*paediatric\\)?\\s*$", RegexOption.IGNORE_CASE)

internal fun mtClean(t: String): String {
    var s = PAED.replace(cleanDisplayText(t), "")
    val open = s.count { it == '(' }
    val close = s.count { it == ')' }
    if (open > close) s += ")"
    return s.trim().removeSuffix("\u2026").trim()
}

internal fun mtShort(s: String, n: Int): String {
    val t = cleanDisplayText(s).replace(Regex("\\s+"), " ")
    if (t.length <= n) return t
    val cut = t.take(n).substringBeforeLast(' ', t.take(n))
    return cut.trimEnd(',', ';', ':', '.', ' ') + "\u2026"
}

internal fun popLabel(p: String): String = when (p) {
    "adult" -> "Adult"
    "child" -> "Child"
    "neonate" -> "Neonate"
    "pregnancy" -> "Pregnancy"
    else -> "Dose"
}
