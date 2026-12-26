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
 * Omni path panel reuse: the cached panel is only valid for the same condition,
 * at the same local-path revision (a local step edit bumps the revision, so the
 * pre-edit map is never shown again), and only once its async map load actually
 * rendered — a load abandoned by a tab switch leaves a placeholder that must
 * rebuild (and reload) on return instead of being reused by id match.
 */
internal fun omniPanelAction(
    hasCachedPanel: Boolean,
    cachedForId: String?,
    omniId: String?,
    cachedRevision: Long,
    currentRevision: Long,
    loaded: Boolean
): TabPanelAction =
    if (hasCachedPanel && loaded && cachedForId == omniId && cachedRevision == currentRevision) {
        TabPanelAction.REUSE
    } else {
        TabPanelAction.REBUILD
    }

/**
 * Everything the bottom nav's appearance depends on. renderNav() rebuilds five
 * items (plus a selection animation) on every tab switch and selection change;
 * when the signature is unchanged that work is skipped entirely. Theme changes
 * go through buildUi(), which resets the remembered signature.
 */
internal fun navSignature(currentTab: String, compareCount: Int, dark: Boolean, palette: String): String =
    "$currentTab|$compareCount|$dark|$palette"
