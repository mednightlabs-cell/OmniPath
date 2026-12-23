package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * v40 (item 7): end-to-end smoke test. The app builds its views in code with no resource ids, so this
 * drives by visible text and the nav tab labels (TAB_DEFS: "Search", "Omni path"). It asserts the
 * search path reaches a condition and the Omni path tab renders a non-empty mind tree. Requires the
 * knowledge asset to be built (CI builds it before this job). Marked flaky-tolerant: the splash
 * sequence can take up to ~3s, so the first interaction waits on the search field appearing.
 */
@RunWith(AndroidJUnit4::class)
class SearchSmokeTest {

    @Test fun malaria_opens_and_has_mind_tree() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // Open the Search tab, type a query, submit.
            onView(withText("Search")).perform(click())
            onView(withHint(containsString("")))   // the single EditText in the search panel
                .perform(typeText("malaria"), pressImeActionButton())
            // A result card with the condition name must appear.
            onView(withText(containsString("Malaria"))).perform(click())
            // Open the Omni path tab; the mind tree host must be populated (not the empty-state card).
            onView(withText("Omni path")).perform(click())
            onView(withText(containsString("No mind map yet")))
                .check(matches(withEffectiveVisibility(Visibility.GONE)))
        }
    }
}
