package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.pressImeActionButton
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withHint
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end smoke test: search reaches a condition detail page, and the
 * Omni path tab then renders that condition's mind tree. Views are built in
 * code with no resource ids, so this drives by visible text, hints and
 * content descriptions; [UiTestSupport] handles the splash sequence and the
 * first-run tour. Requires the knowledge asset to be built (CI builds it
 * before this job). Broader main-flow coverage lives in [MainFlowsTest].
 */
@RunWith(AndroidJUnit4::class)
class SearchSmokeTest {

    @Test fun malaria_opens_and_has_mind_tree() {
        ActivityScenario.launch(MainActivity::class.java).use {
            UiTestSupport.awaitMainUi()
            UiTestSupport.openTab("Search")
            UiTestSupport.waitFor(
                withHint("Search conditions, organisms and drugs..."), "search field")
            onView(allOf(
                withHint("Search conditions, organisms and drugs..."), isDisplayed()))
                .perform(typeText("malaria"), pressImeActionButton(), closeSoftKeyboard())
            UiTestSupport.waitForText("Malaria")
            onView(allOf(withText("Malaria"), isDisplayed())).perform(click())
            UiTestSupport.waitForText("Reference details")
            pressBack()
            UiTestSupport.openTab("Omni path")
            UiTestSupport.waitForDescription("Omni path mind tree")
        }
    }
}
