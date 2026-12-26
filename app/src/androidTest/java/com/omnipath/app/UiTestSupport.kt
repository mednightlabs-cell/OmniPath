package com.omnipath.app

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matcher
import android.view.View

/**
 * Shared helpers for the instrumentation tests (v61 Phase 5).
 *
 * The app builds its views in code with no resource ids, shows a ~3s splash
 * while the knowledge database loads, and on a fresh install shows first-run
 * dialogs over the main UI: first the non-cancelable migration-import prompt
 * ("Not now"), then (on a later launch) the tour ("Skip tour"). The bottom
 * nav's "Explore" content description exists from the first frame of the
 * main UI (Tabs.kt TAB_DEFS), but it is not displayed to Espresso while one
 * of those dialogs is up, so every UI test timed out waiting for it in
 * Emulator Smoke run 51967478306. Espresso has no idling resource for any
 * of that, so tests poll for the view they need instead of assuming it is
 * already on screen.
 */
object UiTestSupport {

    private const val TIMEOUT_MS = 30_000L
    private const val POLL_MS = 250L

    /** Waits until a view matching [matcher] is displayed, then returns. */
    fun waitFor(matcher: Matcher<View>, description: String) {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(allOf(matcher, isDisplayed())).check(matches(isDisplayed()))
                return
            } catch (t: Throwable) {
                // Several displayed matches still prove the content is on
                // screen; uniqueness only matters for clicks, not waits.
                if (t is androidx.test.espresso.AmbiguousViewMatcherException) return
                lastError = t
                Thread.sleep(POLL_MS)
            }
        }
        throw AssertionError("Timed out waiting for $description", lastError)
    }

    fun waitForText(text: String) = waitFor(withText(text), "text \"$text\"")

    fun waitForTextContaining(text: String) =
        waitFor(withText(org.hamcrest.Matchers.containsString(text)), "text containing \"$text\"")

    fun waitForDescription(description: String) =
        waitFor(withContentDescription(description), "content description \"$description\"")

    /** Clicks a displayed view with exactly [text]; false when there is none. */
    private fun clickIfDisplayed(text: String): Boolean = try {
        onView(allOf(withText(text), isDisplayed())).perform(click())
        true
    } catch (t: Throwable) {
        false
    }

    private fun isExploreDisplayed(): Boolean = try {
        onView(allOf(withContentDescription("Explore"), isDisplayed()))
            .check(matches(isDisplayed()))
        true
    } catch (t: Throwable) {
        // Several displayed matches still prove the nav bar is on screen.
        t is androidx.test.espresso.AmbiguousViewMatcherException
    }

    /**
     * Waits for the main UI, dismissing the first-run dialogs that cover it
     * on a fresh install, in the order they appear: the migration-import
     * prompt first ("Not now"; non-cancelable, and shown instead of the
     * tour on that launch), then the tour ("Skip tour"). Blockers are
     * checked before the nav bar on every pass, and once more after a
     * grace period, because a dialog is shown in the same frame as the
     * main UI and "Explore" behind it does not count as displayed. On
     * later runs both are already settled and this only waits for the
     * nav bar.
     */
    fun awaitMainUi() {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (System.currentTimeMillis() < deadline) {
            if (clickIfDisplayed("Not now")) continue
            if (clickIfDisplayed("Skip tour")) continue
            if (isExploreDisplayed()) {
                Thread.sleep(750)
                if (clickIfDisplayed("Not now")) continue
                if (clickIfDisplayed("Skip tour")) continue
                if (isExploreDisplayed()) return
            }
            Thread.sleep(POLL_MS)
        }
        waitForDescription("Explore")
    }

    /** Taps a bottom-navigation tab by its content description (TAB_DEFS labels). */
    fun openTab(label: String) {
        waitForDescription(label)
        onView(allOf(withContentDescription(label), isDisplayed(), isClickable())).perform(click())
    }
}
