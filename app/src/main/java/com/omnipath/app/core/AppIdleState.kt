package com.omnipath.app.core

/**
 * Whether [MainActivity] has finished its start-up data load and built the
 * main UI (or shown the load-error screen).
 *
 * This exists for the instrumentation tests: the data load runs on a
 * background thread, so Espresso cannot tell from the main looper alone
 * when the UI is ready, and the animated splash keeps posting frame
 * callbacks that make the looper look busy (AppNotIdle) while it is up.
 * UiTestSupport wraps this flag in an IdlingResource; production code only
 * flips it. It carries no user data and changes no behaviour.
 */
object AppIdleState {

    @Volatile
    var dataLoaded: Boolean = false
        private set

    /** Called when a fresh start-up load begins (also before a test launch). */
    fun reset() {
        dataLoaded = false
    }

    /** Called once the main UI (or the load-error screen) is on screen. */
    fun markLoaded() {
        dataLoaded = true
    }
}
