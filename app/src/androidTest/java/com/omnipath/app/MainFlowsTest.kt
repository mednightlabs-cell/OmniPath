package com.omnipath.app

import com.omnipath.app.core.MainActivity

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.pressImeActionButton
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.startsWith
import org.junit.Test
import org.junit.runner.RunWith

/**
 * v61 Phase 5: instrumentation coverage for the main flows, beyond the
 * launch/search smoke test in [SearchSmokeTest]:
 *
 *  - Explore: the three catalogue categories render and switching category
 *    re-renders the hero/results for that category.
 *  - Search: a query reaches a condition detail page with its care path.
 *  - Omni path: searching a condition in the tab loads its mind tree.
 *  - Tools: the five clinical tool tabs render and switch.
 *  - Settings: appearance and saved-data sections render.
 *
 * Views are built in code with no resource ids, so tests drive by visible
 * text and content descriptions (see [UiTestSupport] for splash/first-run
 * handling). Requires the knowledge asset to be built, as in CI.
 */
@RunWith(AndroidJUnit4::class)
class MainFlowsTest {

    @Test fun explore_categories_render_and_switch() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Explore")
            UiTestSupport.waitForTextContaining("Browse")
            // The three main category buttons carry "<label>\n<count> entries".
            UiTestSupport.waitForTextContaining("Conditions")
            UiTestSupport.waitForTextContaining("Organisms")
            UiTestSupport.waitForTextContaining("Drugs")
            onView(allOf(withText(startsWith("Drugs\n")), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForText("Browse drugs.")
            onView(allOf(withText(startsWith("Organisms\n")), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForText("Browse organisms.")
            onView(allOf(withText(startsWith("Conditions\n")), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForText("Browse conditions.")
        }
    }

    @Test fun search_opens_condition_detail_with_care_path() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Search")
            UiTestSupport.waitFor(
                withHint("Search conditions, organisms and drugs..."), "search field")
            onView(allOf(
                withHint("Search conditions, organisms and drugs..."), isDisplayed()))
                .perform(typeText("malaria"), pressImeActionButton(), closeSoftKeyboard())
            UiTestSupport.waitForText("Malaria")
            onView(allOf(withText("Malaria"), isDisplayed()))
                .perform(click())
            // Detail page section navigation proves the entity page opened.
            UiTestSupport.waitForText("Reference details")
        }
    }

    @Test fun omni_path_search_loads_mind_tree() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Omni path")
            UiTestSupport.waitFor(
                withHint("Search a condition to map\u2026"), "omni path search field")
            onView(allOf(withHint("Search a condition to map\u2026"), isDisplayed()))
                .perform(typeText("malaria"), pressImeActionButton(), closeSoftKeyboard())
            UiTestSupport.waitForText("Malaria")
            onView(allOf(withText("Malaria"), isDisplayed()))
                .perform(click())
            // The mind-tree canvas carries this stable content description.
            UiTestSupport.waitForDescription("Omni path mind tree")
        }
    }

    @Test fun tools_tabs_render_and_switch() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Tools")
            UiTestSupport.waitForText("Clinical decision support")
            for (label in listOf("Scores", "Calculators", "Dosing", "Interactions", "Bedside")) {
                UiTestSupport.waitForText(label)
            }
            onView(allOf(withText("Calculators"), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForText("Clinical decision support")
            onView(allOf(withText("Bedside"), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForTextContaining("Emergency quick-reference")
            onView(allOf(withText("Scores"), isDisplayed(), isClickable()))
                .perform(click())
            UiTestSupport.waitForText("Clinical decision support")
        }
    }

    @Test fun settings_sections_render() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Settings")
            UiTestSupport.waitForText("Appearance")
            UiTestSupport.waitForText("Open theme studio")
            UiTestSupport.waitForText("Saved on this device")
            UiTestSupport.waitForText("Bookmarks")
        }
    }

    @Test fun bottom_navigation_reaches_every_tab() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            for (label in listOf("Explore", "Search", "Omni path", "Tools", "Settings")) {
                UiTestSupport.openTab(label)
                UiTestSupport.waitFor(
                    allOf(withContentDescription(label), isDisplayed()),
                    "tab \"$label\" selected")
            }
        }
    }
}
