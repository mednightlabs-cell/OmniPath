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
 * while the knowledge database loads, and shows a first-run tour dialog on a
 * fresh install. Espresso has no idling resource for any of that, so tests
 * poll for the view they need instead of assuming it is already on screen.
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

    /**
     * Waits for the main UI: dismisses the first-run tour if it appears
     * (fresh install), then waits for the bottom navigation. On later runs
     * the tour is already completed and this only waits for the nav bar.
     */
    fun awaitMainUi() {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(allOf(withText("Skip tour"), isDisplayed())).check(matches(isDisplayed()))
                onView(allOf(withText("Skip tour"), isDisplayed())).perform(click())
                break
            } catch (t: Throwable) {
                // No tour (yet, or already completed): check for the nav bar.
                // The tour dialog is shown in the same frame as the main UI,
                // so give it a brief grace period before concluding there is
                // no tour to dismiss.
                try {
                    onView(allOf(withContentDescription("Explore"), isDisplayed())).check(matches(isDisplayed()))
                    Thread.sleep(750)
                    onView(allOf(withText("Skip tour"), isDisplayed())).check(matches(isDisplayed()))
                    onView(allOf(withText("Skip tour"), isDisplayed())).perform(click())
                    break
                } catch (t2: Throwable) {
                    try {
                        onView(allOf(withContentDescription("Explore"), isDisplayed()))
                            .check(matches(isDisplayed()))
                        return
                    } catch (t3: Throwable) {
                        Thread.sleep(POLL_MS)
                    }
                }
            }
        }
        waitForDescription("Explore")
    }

    /** Taps a bottom-navigation tab by its content description (TAB_DEFS labels). */
    fun openTab(label: String) {
        waitForDescription(label)
        onView(allOf(withContentDescription(label), isDisplayed(), isClickable())).perform(click())
    }
}
