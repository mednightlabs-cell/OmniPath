package com.pathogenguide.app

import android.graphics.Color

/**
 * v38 Omni path mind tree — model layer. A care path (PathModel) is mapped to a vertical trunk of
 * stages (cause → presentation → diagnosis → treatment → complications → follow-up). Each stage has
 * left/right branches and each branch has sub-branches; every cell carries a short card.
 *
 * Text markup inside a card: "⟦TYPE:id|label⟧" is a link (see linked()), "{{...}}" is text that was
 * added to fill a database gap and is drawn with a dotted underline until a clinician reviews it.
 */
internal data class MtBranch(
    val label: String,
    val body: String,
    val src: String,
    val subs: List<MtBranch> = emptyList(),
    val warn: Boolean = false
)

internal data class MtStage(
    val kind: String,            // exp | pat | dx | tx | cmp  (colour role)
    val typeLabel: String,
    val title: String,
    val time: String,
    val left: List<MtBranch>,
    val right: List<MtBranch>
)

/** Strips the {{added}} markers for the plain-text views (Summary, Full tree, exports). */
internal fun String.noAdded(): String = replace("{{", "").replace("}}", "")

/** v38 bookkeeping attributes that drive the tree but are not shown as step details. */
internal val MT_HIDDEN_ATTRS = setOf("added", "timing_src", "role", "group", "switch", "confidence", "source_quality")

/** Longest card body drawn in a mind-tree cell before it is cut at a word boundary with an ellipsis. */
internal const val MT_CARD_BODY_MAX_CHARS = 520

// ───────────── theme accessors (Theme Studio: "Omni path tree") ─────────────

internal val MT_KINDS = listOf("exp" to "Cause", "pat" to "Presentation", "dx" to "Diagnosis", "tx" to "Treatment", "cmp" to "Complication")

private fun mtDefault(kind: String, dark: Boolean): Int = when (kind) {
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
    var s = PAED.replace(t.trim(), "")
    val open = s.count { it == '(' }
    val close = s.count { it == ')' }
    if (open > close) s += ")"
    return s.trim().removeSuffix("\u2026").trim()
}

internal fun mtShort(s: String, n: Int): String {
    val t = s.trim().replace(Regex("\\s+"), " ")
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
