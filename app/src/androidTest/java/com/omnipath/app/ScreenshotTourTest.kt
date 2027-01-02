package com.omnipath.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.pressImeActionButton
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.omnipath.app.core.MainActivity
import java.io.File
import java.io.FileOutputStream
import org.hamcrest.Matchers.allOf
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Screenshot tour for the demo-application work (Yamamoto solo).
 *
 * One test drives the whole tour so a single emulator boot captures every
 * page, in order, as PNGs in the app's external files dir
 * (screenshots/<name>.png). The screenshot-tour workflow pulls them off
 * the emulator and uploads them as artifacts.
 *
 * Screenshots use the activity's decorView drawn to a bitmap — no new
 * test dependency (uiautomator is not in the test classpath). Views are
 * built in code with no resource ids, so navigation is by text and
 * content description, as in [MainFlowsTest].
 *
 * The tour covers the pages Ahmed named: Explore, paediatric
 * subspecialties (Paediatrics branch), detail pages, Search, the OmniPath
 * action button on Heart Failure (mind tree), Tools and the dosing
 * calculator, Settings, and Theme Studio. Chain and Graph view shots
 * (09-chain, 10-graph) are added when those views land — they do not
 * exist in the app yet.
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTourTest {

    /** Captures the current page to screenshots/<name>.png on the device. */
    private fun shot(scenario: ActivityScenario<MainActivity>, name: String) {
        // Let press/sheet animations settle so the shot shows the resting page.
        Thread.sleep(750)
        scenario.onActivity { activity ->
            val view = activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val dir = File(activity.getExternalFilesDir(null), "screenshots")
            dir.mkdirs()
            FileOutputStream(File(dir, "$name.png")).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
    }

    private fun clickText(text: String) {
        onView(allOf(withText(text), isDisplayed(), isClickable())).perform(click())
    }

    @Test fun tour() {
        UiTestSupport.launchMain().use { scenario ->
            UiTestSupport.awaitMainUi()

            // 01 — Explore (home), with the version/build stamp at the top.
            UiTestSupport.openTab("Explore")
            UiTestSupport.waitForTextContaining("Browse")
            shot(scenario, "01-explore")

            // 02 — Paediatric subspecialties: the Paediatrics branch.
            UiTestSupport.waitForText("EXPLORE BY SPECIALTY")
            clickText("Paediatrics")
            UiTestSupport.waitForText("General Paediatrics")
            shot(scenario, "02-specialty-paediatrics")

            // 03 — Search tab.
            UiTestSupport.openTab("Search")
            UiTestSupport.waitFor(
                withHint("Search conditions, organisms and drugs..."), "search field")
            shot(scenario, "03-search")

            // 04 — Detail page: Heart Failure.
            onView(allOf(
                withHint("Search conditions, organisms and drugs..."), isDisplayed()))
                .perform(typeText("heart failure"), pressImeActionButton(), closeSoftKeyboard())
            UiTestSupport.waitForText("Heart Failure")
            clickText("Heart Failure")
            UiTestSupport.waitForText("Reference details")
            shot(scenario, "04-detail-heart-failure")
            pressBack()
            UiTestSupport.waitForDescription("Omni path")

            // 05 — OmniPath action button on Heart Failure: the mind tree.
            // (Chain and Graph shots follow when those views land.)
            UiTestSupport.openTab("Omni path")
            UiTestSupport.waitFor(
                withHint("Search a condition to map\u2026"), "omni path search field")
            onView(allOf(withHint("Search a condition to map\u2026"), isDisplayed()))
                .perform(typeText("heart failure"), pressImeActionButton(), closeSoftKeyboard())
            UiTestSupport.waitForText("Heart Failure")
            clickText("Heart Failure")
            UiTestSupport.waitForDescription("Omni path mind tree")
            shot(scenario, "05-omnipath-heart-failure")

            // 06 — Tools, especially the dosing calculator.
            UiTestSupport.openTab("Tools")
            UiTestSupport.waitForText("Dosing")
            clickText("Dosing")
            UiTestSupport.waitForText("Dose calculator")
            shot(scenario, "06-tools-dosing")

            // 07 — Settings.
            UiTestSupport.openTab("Settings")
            UiTestSupport.waitForText("Appearance")
            shot(scenario, "07-settings")

            // 08 — Theme Studio.
            UiTestSupport.waitForText("Open theme studio")
            clickText("Open theme studio")
            UiTestSupport.waitForText("Theme studio")
            shot(scenario, "08-theme-studio")
        }
    }
}
