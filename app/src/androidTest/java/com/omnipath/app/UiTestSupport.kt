package com.omnipath.app

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.IdlingPolicies
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.IdlingResource
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.NoMatchingRootException
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.omnipath.app.core.AppIdleState
import com.omnipath.app.core.EXTRA_SKIP_SPLASH
import com.omnipath.app.core.MainActivity
import java.util.concurrent.TimeUnit
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf

/**
 * Shared helpers for the instrumentation tests (v61 Phase 5).
 *
 * The app builds its views in code with no resource ids, loads its
 * knowledge database on a background thread behind an animated splash,
 * and on a fresh install shows first-run dialogs over the main UI: first
 * the non-cancelable migration-import prompt ("Not now"), then (on a
 * later launch) the tour ("Skip tour"). The bottom nav's "Explore"
 * content description exists from the first frame of the main UI
 * (Tabs.kt TAB_DEFS), but it is not displayed to Espresso while one of
 * those dialogs is up.
 *
 * Two things kept Espresso from ever reaching that dismissal:
 *  - the splash posts a Choreographer frame callback every frame, so
 *    the main looper never goes idle and onView.perform() waits for
 *    idle (AppNotIdle) before it ever looks for "Not now" — the run
 *    #16 screenshot at 25 s still showed the loading screen;
 *  - the background data load had no IdlingResource, so Espresso had
 *    no signal for when the main UI was actually built.
 *
 * [launchMain] fixes both: it launches with [EXTRA_SKIP_SPLASH] so no
 * frame loop runs, and registers a data-load IdlingResource backed by
 * [AppIdleState]. [awaitMainUi] then dismisses the first-run dialogs
 * after idle, as before.
 */
object UiTestSupport {

    // Generous: the CI emulator is slow enough to skip hundreds of frames
    // and pause seconds in GC while the main UI builds (Smoke run 36).
    private const val TIMEOUT_MS = 60_000L
    private const val POLL_MS = 250L

    /** Busy until MainActivity's start-up data load has built the main UI. */
    private class DataLoadIdlingResource : IdlingResource {
        @Volatile
        private var callback: IdlingResource.ResourceCallback? = null

        override fun getName(): String = "OmniPath data load"

        override fun isIdleNow(): Boolean {
            val idle = AppIdleState.dataLoaded
            if (idle) callback?.onTransitionToIdle()
            return idle
        }

        override fun registerIdleTransitionCallback(callback: IdlingResource.ResourceCallback?) {
            this.callback = callback
        }
    }

    private val dataLoadIdlingResource = DataLoadIdlingResource()

    /**
     * Launches MainActivity the way every UI test should: splash skipped
     * (no per-frame looper work) and the data-load IdlingResource
     * registered, so Espresso waits for the real UI instead of timing
     * out on AppNotIdle. The idling timeout is raised because a fresh
     * install's first data load on a slow emulator can outlast
     * Espresso's 26 s default.
     */
    fun launchMain(): ActivityScenario<MainActivity> {
        AppIdleState.reset()
        IdlingPolicies.setIdlingResourceTimeout(120, TimeUnit.SECONDS)
        IdlingPolicies.setMasterPolicyTimeout(120, TimeUnit.SECONDS)
        if (IdlingRegistry.getInstance().resources.none { it.name == dataLoadIdlingResource.name }) {
            IdlingRegistry.getInstance().register(dataLoadIdlingResource)
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_SKIP_SPLASH, true)
        return ActivityScenario.launch(intent)
    }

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
     * Clicks a displayed view with exactly [text]; false when there is none.
     *
     * The first-run blockers are dialogs (AlertDialog migration prompt,
     * Dialog tour), and a dialog window takes window focus from the
     * activity. Searching the default (activity) root then never finds
     * the button: Espresso waits 10 s for the activity root to regain
     * focus and throws RootViewWithoutFocusException — that is exactly
     * how all 12 UI tests timed out waiting for "Explore" in Emulator
     * Smoke run 36, with the dialog up the whole time. So search the
     * dialog root first. NoMatchingRootException means no dialog is up,
     * and only then is the activity root worth searching; any other
     * failure means a dialog is up without this button, and searching
     * the unfocused activity root would just burn the 10 s focus wait.
     */
    private fun clickIfDisplayed(text: String): Boolean {
        try {
            onView(allOf(withText(text), isDisplayed()))
                .inRoot(isDialog())
                .perform(click())
            return true
        } catch (t: NoMatchingRootException) {
            // No dialog window: fall through to the activity root.
        } catch (t: Throwable) {
            return false
        }
        return try {
            onView(allOf(withText(text), isDisplayed())).perform(click())
            true
        } catch (t: Throwable) {
            false
        }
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
     * tour on that launch), then the tour ("Skip tour"). With the splash
     * skipped and the data-load IdlingResource registered, the first
     * onView here already waits for the load to finish, so the dismissal
     * runs after idle instead of timing out inside it. Blockers are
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
