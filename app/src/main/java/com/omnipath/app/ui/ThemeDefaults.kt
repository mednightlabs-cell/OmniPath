package com.omnipath.app.ui

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*

/** The out-of-the-box look. First launch uses these, and "Reset" in the theme studio restores them. */
internal object ThemeDefaults {
    const val PALETTE = "github"
    const val UI_SCALE_PCT = 93
    const val TEXT_ADJ_PCT = 100
    const val CONTAINER_CORNER_PCT = 66   // containers & cards
    const val BUTTON_CORNER_PCT = 66      // buttons & chips
    const val OUTLINE_DP = 2
    const val CARDS_PER_ROW = 2           // 0 = automatic
    const val BUTTONS_PER_ROW = 0         // 0 = automatic
    const val CONTAINERS_PER_ROW = 1
    // v51 Omni path mind tree (vertical top-down; defaults apply to fresh installs / Reset only —
    // stored prefs keep their numbers, so pre-v51 values remap: line 0 curved→orthogonal,
    // 1 soft→curved, 2 sharp→straight)
    const val TREE_CELL = 1               // 0 leaf (one tight corner) · 1 rounded · 2 pill · 3 sharp · 4 diamond
    const val TREE_LINE_SHAPE = 0         // 0 orthogonal (rail + drops) · 1 curved · 2 straight · 3 soft (rounded orthogonal)
    const val TREE_LINE_STYLE = 0         // 0 solid · 1 dashed · 2 dotted
    const val TREE_LINE_DP = 2
    const val TREE_COLOR_MODE = 0         // 0 one colour per step type · 1 unified
    const val TREE_LINE_MODE = 0          // 0 lines match their step · 1 custom line colour
}
