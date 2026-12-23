package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

/**
 * Pure tab-panel caching decisions (v56 problem 12: lagging transitions to/from
 * Tools and Settings). Those panels used to be rebuilt from scratch on every tab
 * switch — Tools re-inflates the whole scores list, Settings re-draws five page
 * guides with mock screenshots — while Search was already cached and Explore is
 * retained. Tools/Settings now cache like Search: build once, reuse the view
 * (scroll position and entered values survive, as in Search), and rebuild only
 * when marked dirty (Settings' saved-data counts change via persist()) or after
 * buildUi() (theme change) clears the cache. No Android types, JVM-tested.
 */
internal enum class TabPanelAction { REUSE, REBUILD }

internal fun tabPanelAction(hasCachedPanel: Boolean, dirty: Boolean): TabPanelAction =
    if (hasCachedPanel && !dirty) TabPanelAction.REUSE else TabPanelAction.REBUILD

/**
 * Everything the bottom nav's appearance depends on. renderNav() rebuilds five
 * items (plus a selection animation) on every tab switch and selection change;
 * when the signature is unchanged that work is skipped entirely. Theme changes
 * go through buildUi(), which resets the remembered signature.
 */
internal fun navSignature(currentTab: String, compareCount: Int, dark: Boolean, palette: String): String =
    "$currentTab|$compareCount|$dark|$palette"
