package com.pathogenguide.app

/** The out-of-the-box look. First launch uses these, and "Reset" in the theme studio restores them. */
internal object ThemeDefaults {
    const val PALETTE = "teal"
    const val UI_SCALE_PCT = 93
    const val TEXT_ADJ_PCT = 100
    const val CONTAINER_CORNER_PCT = 66   // containers & cards
    const val BUTTON_CORNER_PCT = 66      // buttons & chips
    const val OUTLINE_DP = 2
    const val CARDS_PER_ROW = 2           // 0 = automatic
    const val BUTTONS_PER_ROW = 0         // 0 = automatic
    const val CONTAINERS_PER_ROW = 1
    // v38 Omni path mind tree
    const val TREE_CELL = 0               // 0 leaf (one tight corner) · 1 uniformly rounded
    const val TREE_LINE_SHAPE = 0         // 0 curved · 1 straight · 2 elbow
    const val TREE_LINE_STYLE = 0         // 0 solid · 1 dashed · 2 dotted
    const val TREE_LINE_DP = 2
    const val TREE_COLOR_MODE = 0         // 0 one colour per step type · 1 unified
    const val TREE_LINE_MODE = 0          // 0 lines match their step · 1 custom line colour
}
