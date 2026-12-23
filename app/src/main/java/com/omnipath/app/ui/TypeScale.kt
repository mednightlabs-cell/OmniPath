package com.omnipath.app.ui

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*

/**
 * Named type scale for the whole interface (v42).
 *
 * Values are pre-scale sp units: every call site still passes them through [ts], so the
 * Theme Studio interface/text-size controls keep working exactly as before. The scale
 * preserves the sizes already used by dense clinical screens instead of collapsing
 * nearby values and risking clipped or overcrowded layouts.
 */
internal object TypeScale {
    const val SP_MICRO = 8f
    const val SP_NANO = 9f
    const val SP_NANO_LG = 9.5f
    const val SP_CAPTION = 10f
    const val SP_CAPTION_LG = 10.5f
    const val SP_LABEL = 11f
    const val SP_LABEL_LG = 11.5f
    const val SP_BODY_SM = 12f
    const val SP_BODY_SM_LG = 12.5f
    const val SP_BODY_MD = 13f
    const val SP_BODY = 13.5f
    const val SP_BODY_LG = 14f
    const val SP_BODY_XL = 14.5f
    const val SP_UI = 15f
    const val SP_ITEM = 16f
    const val SP_ITEM_LG = 17f
    const val SP_SUBHEAD_SM = 18f
    const val SP_SUBHEAD = 19f
    const val SP_HEAD_SM = 20f
    const val SP_NAV_ICON = 22f
    const val SP_HEAD_MD = 23f
    const val SP_HEAD = 24f
    const val SP_TITLE = 26f
    const val SP_HERO_SM = 36f
    const val SP_HERO_MD = 44f
    const val SP_HERO_LG = 52f
}
