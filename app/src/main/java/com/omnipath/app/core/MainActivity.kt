package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Html
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.content.res.ColorStateList
import android.view.MotionEvent
import android.view.ViewOutlineProvider
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileOutputStream
import java.util.ArrayDeque
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Intent extra (Boolean): skip the animated splash and go straight to the
 * loading placeholder. Set by the instrumentation tests (UiTestSupport):
 * the splash's per-frame Choreographer callbacks keep the main looper
 * non-idle, so Espresso's onView waits for idle before it ever looks for
 * a view and the first-run dialogs are never dismissed (AppNotIdle).
 * Normal launches never set it and see the splash as before.
 */
const val EXTRA_SKIP_SPLASH = "com.omnipath.app.extra.SKIP_SPLASH"

class MainActivity : AppCompatActivity() {
    // v40 (item 3): one ViewModel per screen; state lives there, view/Job handles stay below.
    private val searchVm: SearchViewModel by viewModels()
    private val mindTreeVm: MindTreeViewModel by viewModels()
    private val exploreVm: ExploreViewModel by viewModels()
    private val compareVm: CompareViewModel by viewModels()
    private val toolsVm: ToolsViewModel by viewModels()
    private val optionsVm: OptionsViewModel by viewModels()

    internal lateinit var root: FrameLayout
    internal lateinit var main: LinearLayout
    internal lateinit var homeScroll: RecyclerView
    internal lateinit var content: LinearLayout
    internal lateinit var categoryRow: LinearLayout
    internal lateinit var activeFiltersRow: LinearLayout
    internal lateinit var filterBar: LinearLayout
    internal lateinit var compareBar: LinearLayout
    internal lateinit var list: RecyclerView
    internal lateinit var tabHost: FrameLayout
    internal lateinit var panelHolder: FrameLayout
    internal lateinit var navBar: LinearLayout
    /** Fast-scroll rail beside the home list (v33); hidden whenever a tab panel covers the list. */
    internal var homeRail: View? = null
    internal var currentTab = TAB_EXPLORE
    internal var emergencyMode = false
    internal var emergencyAge = "Adult"
    internal var emergencySystem: String? = null
    internal var searchPanel: View? = null
    // v56 problem 12: Tools/Settings panels are cached like Search instead of being
    // rebuilt on every tab switch; Settings is marked dirty by persist() (its
    // saved-data counts), both are cleared by buildUi() on theme changes.
    internal var toolsPanel: View? = null
    internal var omniPanel: View? = null
    internal var omniPanelForId: String? = null
    // Cache key beyond the id: local-path revision the panel rendered, and
    // whether its async load actually rendered (see omniPanelAction).
    internal var omniPanelRevision: Long = -1L
    internal var omniPanelLoaded: Boolean = false
    internal var optionsPanel: View? = null
    internal var optionsPanelDirty = true
    internal var navSignature: String? = null
    internal var searchModeHolder: LinearLayout? = null
    internal var searchBody: LinearLayout? = null
    internal var searchResults: LinearLayout? = null
    internal var searchList: LinearLayout? = null
    internal var searchAdapter: SearchResultsAdapter? = null
    internal var searchRecycler: RecyclerView? = null
    internal var searchItems: List<HomeItem> = emptyList()
    internal var searchInput: EditText? = null
    internal var searchJob: Job? = null
    // Search state — thin delegates; every existing reader/writer compiles unchanged.
    internal var searchText: String
        get() = searchVm.ui.value.text
        set(v) { searchVm.setText(v) }
    internal var searchMode: Int
        get() = searchVm.ui.value.mode
        set(v) { searchVm.setMode(v) }
    // A real MutableList, so symptomTerms.add/remove/clear/contains/size/toList() all work verbatim.
    internal val symptomTerms: MutableList<String> get() = searchVm.symptomTerms
    internal var symptomHolder: LinearLayout? = null
    internal var compareScope: String
        get() = searchVm.ui.value.compareScope
        set(v) { searchVm.setCompareScope(v) }
    internal var searchScope: String
        get() = searchVm.ui.value.scope
        set(v) { searchVm.setScope(v) }
    internal var filtersOpen: Boolean
        get() = searchVm.ui.value.filtersOpen
        set(v) { searchVm.setFiltersOpen(v) }
    internal var filterToggle: TextView? = null

    internal var comparisonOverlay: FrameLayout? = null
    internal var compareDialog: Dialog? = null
    internal var dark = false
    /** Animated splash shown while the data loads; the UI is built once its sequence has finished. */
    internal var splashView: OmniSplashView? = null

    internal var cp = Pal(0, 0, 0, 0, 0)
    internal var palette = ThemeDefaults.PALETTE
    internal var uiScalePct = ThemeDefaults.UI_SCALE_PCT
    internal var textAdjPct = ThemeDefaults.TEXT_ADJ_PCT
    internal var containerCorner = ThemeDefaults.CONTAINER_CORNER_PCT
    internal var buttonCorner = ThemeDefaults.BUTTON_CORNER_PCT
    internal var outlineDp = ThemeDefaults.OUTLINE_DP
    internal var cardsPerRow = ThemeDefaults.CARDS_PER_ROW
    internal var buttonsPerRow = ThemeDefaults.BUTTONS_PER_ROW
    internal var containersPerRow = ThemeDefaults.CONTAINERS_PER_ROW
    internal val colorOverrides = linkedMapOf<String, Int>()
    internal var themeOverlay: FrameLayout? = null
    internal var studioScroll: ScrollView? = null
    internal var expandedRole: String? = null
    internal var filterType: String? = null
    internal var filterQuery = ""
    internal var pathogenType = "All"
    internal var category = "All"

    // Asset data is loaded on a background thread (see AppDataViewModel); the UI is only built once it is ready.
    // An explicit factory is used instead of the reflective default one: R8-obfuscated release builds
    // otherwise fail ViewModel creation ("Cannot create an instance of class v1.a") because the
    // (Application) constructor is only looked up reflectively. Constructing it here directly means
    // the app never depends on reflection for ViewModel creation at all.
    internal val loader: AppDataViewModel by viewModels {
        viewModelFactory { initializer { AppDataViewModel(application) } }
    }
    internal lateinit var appData: AppData
    internal val vocab: JSONObject get() = appData.vocab
    internal val selectedFilters = mutableMapOf<String, MutableSet<String>>()
    internal val selectedCompare = linkedSetOf<String>()
    internal val history = mutableListOf<String>()
    internal var historyExpanded = false  // 6C.2: show all search history vs first 12
    internal val bookmarks = linkedSetOf<String>()
    internal val recent = ArrayDeque<String>()

    // Organism profiles live in the knowledge database and are read on demand.
    internal val organismCount: Int get() = knowledge()?.counts()?.get("ORG") ?: 0
    internal fun organism(id: String): JSONObject? = knowledge()?.organismDoc("ORG:$id")
    internal fun organismsOf(rows: List<KnowledgeDb.Row>): List<JSONObject> {
        val docs = knowledge()?.organismDocs(rows.map { it.id }).orEmpty()
        return rows.mapNotNull { docs[it.id] }
    }
    internal fun searchOrganisms(text: String, limit: Int): List<JSONObject> =
        organismsOf(knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("ORG"), text, deep = true), limit, 0).orEmpty())

    internal val filterTypes = listOf(
        "conditions", "epidemiology", "transmission", "prevalence", "morphology",
        "replication", "pathogenesis", "diagnostic", "treatment", "resistance",
        "infectionControl", "prevention"
    )
    internal val filterLabels = mapOf(
        "conditions" to "Clinical syndromes",
        "transmission" to "Transmission",
        "prevalence" to "Prevalence",
        "morphology" to "Morphology",
        "replication" to "Replication / life cycle",
        "pathogenesis" to "Pathogenesis",
        "diagnostic" to "Diagnosis",
        "treatment" to "Treatment",
        "resistance" to "Resistance",
        "infectionControl" to "Infection control",
        "prevention" to "Prevention",
        "epidemiology" to "Epidemiology"
    )
    internal val typeLabels = mapOf(
        "virology" to "Viruses",
        "mycology" to "Fungi",
        "bacteriology" to "Bacteria",
        "parasitology" to "Parasites"
    )
    internal val categoryLabels = mapOf(
        "envelopedDNAViruses" to "Enveloped DNA Viruses",
        "nakedDNAViruses" to "Naked DNA Viruses",
        "envelopedRNAViruses" to "Enveloped RNA Viruses",
        "nakedRNAViruses" to "Naked RNA Viruses",
        "Systemic" to "Systemic Mycoses",
        "Subcutaneous" to "Subcutaneous Mycoses",
        "Cutaneous" to "Cutaneous Mycoses",
        "Superficial" to "Superficial Mycoses",
        "Opportunistic Yeasts" to "Opportunistic Yeasts",
        "Opportunistic Molds" to "Opportunistic Molds",
        "Gb-Cocci" to "Gram-positive Cocci",
        "Gb-Bacilli" to "Gram-positive Bacilli",
        "Gb-Branching" to "Gram-positive Branching",
        "Mycobacteria" to "Mycobacteria",
        "Gn-Cocci" to "Gram-negative Cocci",
        "Gn-Bacilli" to "Gram-negative Bacilli",
        "Gn-Coccobacilli" to "Gram-negative Coccobacilli",
        "Comma-shaped" to "Comma-shaped Bacteria",
        "Spirochetes" to "Spirochetes",
        "Atypicals" to "Atypical Bacteria"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dark = getPreferences(0).getBoolean("dark", false)
        loadTheme()
        // Recreation (process death, theme/font-scale change, multi-window): restore
        // where the user was instead of replaying the splash and landing on Explore.
        val restoring = savedInstanceState != null
        val skipSplash = restoring || intent?.getBooleanExtra(EXTRA_SKIP_SPLASH, false) == true
        AppIdleState.reset()
        showLoading(skipSplash = skipSplash)
        lifecycleScope.launch {
            try {
                appData = loader.data.await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showLoading("Could not load the reference data (${e.message}).")
                AppIdleState.markLoaded()
                return@launch
            }
            if (appData.knowledge == null) {
                showLoading("Could not open the knowledge database.")
                AppIdleState.markLoaded()
                return@launch
            }
            if (!skipSplash) {
                // Let the splash sequence finish (about 3 s at 1.5×) before the UI replaces it.
                // Bounded wait: if the splash never draws or advances, the app must still open.
                kotlinx.coroutines.withTimeoutOrNull(5000) { splashView?.finished?.await() }
                delay(250)
            }
            splashView = null
            restoreUserState()
            buildUi()
            renderHome()
            if (restoring && savedInstanceState != null) {
                restoreInstanceState(savedInstanceState)
            } else {
                // Migration import prompt first (once, fresh installs only);
                // the first-run demo then shows on a later launch.
                if (!maybeShowMigrationImport()) maybeShowFirstRunDemo()
                onTabFirstShown(TAB_EXPLORE)
            }
            // Main UI (and any first-run dialog over it) is up: Espresso's
            // data-load IdlingResource may now report idle.
            AppIdleState.markLoaded()
        }
    }

    /** Shown while the assets load, so nothing heavy runs before the first frame. */
    internal fun showLoading(message: String? = null, skipSplash: Boolean = false) {
        refreshPalette()
        if (message == null && skipSplash) {
            // Recreation: plain themed placeholder, no splash replay.
            splashView = null
            setContentView(FrameLayout(this).apply { setBackgroundColor(bg()) })
            return
        }
        if (message == null) {
            val splash = OmniSplashView(this, dark)
            splashView = splash
            setContentView(splash)
            val barColor = if (dark) Color.parseColor("#102422") else Color.parseColor("#F5F8F7")
            window.statusBarColor = barColor
            window.navigationBarColor = barColor
            WindowCompat.getInsetsController(window, splash).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
            return
        }
        splashView = null
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(bg())
            setPadding(dp(36), dp(36), dp(36), dp(36))
        }
        column.addView(TextView(this).apply {
            text = "Omni Path"
            textSize = ts(TypeScale.SP_HEAD_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        })
        column.addView(TextView(this).apply {
            text = message
            textSize = ts(TypeScale.SP_BODY_MD)
            gravity = Gravity.CENTER
            setTextColor(muted())
            setLineSpacing(0f, 1.25f)
            setPadding(0, dp(16), 0, 0)
        })
        setContentView(column)
    }

    internal fun restoreUserState() {
        val prefs = getPreferences(0)
        bookmarks.addAll(prefs.getOrderedList("bookmarks"))
        history.addAll(prefs.getOrderedList("history"))
        prefs.getOrderedList("recent").forEach(recent::addLast)
        mainCat = (prefs.getString("mainCat", "CON") ?: "CON").takeIf { it in listOf("CON", "ORG", "DRG") } ?: "CON"
    }

    /**
     * Finding 2: survive activity recreation (process death, theme/font-scale
     * change, multi-window resize). Saves navigation + search + compare state;
     * bookmarks/history/recent/mainCat already persist via restoreUserState().
     * Tool (calculator/dosing) inputs are NOT saved yet: they live in un-id'd
     * EditTexts inside the cached Tools panel across the Clinical* screens, so
     * restoring them needs per-tool state plumbing — tracked as follow-up.
     */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_TAB, currentTab)
        outState.putStringArrayList(STATE_NAV_STACK, ArrayList(navStack))
        outState.putString(STATE_SEARCH_TEXT, searchText)
        outState.putInt(STATE_SEARCH_MODE, searchMode)
        outState.putString(STATE_SEARCH_SCOPE, searchScope)
        outState.putString(STATE_COMPARE_SCOPE, compareScope)
        outState.putStringArrayList(STATE_SYMPTOM_TERMS, ArrayList(symptomTerms))
        outState.putStringArrayList(STATE_SELECTED_COMPARE, ArrayList(selectedCompare))
    }

    /** Applies [onSaveInstanceState] after buildUi()/renderHome() have run. */
    private fun restoreInstanceState(state: Bundle) {
        searchText = state.getString(STATE_SEARCH_TEXT) ?: ""
        searchMode = state.getInt(STATE_SEARCH_MODE, 0).takeIf { it in 0..2 } ?: 0
        searchScope = state.getString(STATE_SEARCH_SCOPE) ?: "ALL"
        compareScope = state.getString(STATE_COMPARE_SCOPE) ?: "CON"
        symptomTerms.clear()
        state.getStringArrayList(STATE_SYMPTOM_TERMS)?.let { symptomTerms.addAll(it) }
        selectedCompare.clear()
        state.getStringArrayList(STATE_SELECTED_COMPARE)?.let { selectedCompare.addAll(it.take(6)) }
        navStack.clear()
        state.getStringArrayList(STATE_NAV_STACK)?.let { navStack.addAll(it.takeLast(60)) }
        val tab = state.getString(STATE_TAB)?.takeIf {
            it in listOf(TAB_EXPLORE, TAB_SEARCH, TAB_COMPARE, TAB_TOOLS, TAB_OPTIONS)
        } ?: TAB_EXPLORE
        if (tab != TAB_EXPLORE) selectTab(tab) else {
            renderNav()
            onTabFirstShown(TAB_EXPLORE)
        }
        // Reopen the entity the user was reading, on top of the restored tab.
        if (navStack.isNotEmpty()) renderEntity(false)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val layers = listOf<Pair<View?, () -> Unit>>(
            themeOverlay to { closeThemeStudio() },
            pathEditorOverlay to { closePathEditor() },
            pathOverlay to { closeCarePath() },
            entityOverlay to { entityBack() },
            comparisonOverlay to { closeComparisonOverlay() }
        )
        val top = layers.filter { it.first != null && it.first?.parent != null }.maxByOrNull { root.indexOfChild(it.first) }
        when {
            top != null -> top.second()
            compareDialog?.isShowing == true -> compareDialog?.dismiss()
            navReady && currentTab != TAB_EXPLORE -> selectTab(TAB_EXPLORE)
            else -> super.onBackPressed()
        }
    }

    internal fun buildUi() {
        refreshPalette()
        currentTab = TAB_EXPLORE
        searchPanel = null
        toolsPanel = null
        omniPanel = null
        omniPanelForId = null
        omniPanelRevision = -1L
        omniPanelLoaded = false
        optionsPanel = null
        optionsPanelDirty = true
        navSignature = null
        searchResults = null
        searchList = null
        searchItems = emptyList()
        root = FrameLayout(this).apply { setBackgroundColor(bg()) }
        main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg())
        }
        root.addView(main, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(main) { v, insets ->
            // System bars plus the keyboard: the Search tab stays usable while typing, and the tab bar steps aside.
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            if (navReady) navBar.visibility = if (insets.isVisible(WindowInsetsCompat.Type.ime())) View.GONE else View.VISIBLE
            insets
        }
        ViewCompat.requestApplyInsets(main)
        applySystemBars()

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(14), 0)
            setBackgroundColor(toolbarBg())
            elevation = dp(4).toFloat()
        }
        // Theme-coloured emblem (not the solid launcher image): background follows the
        // theme background, fins/arcs/hub follow the accent/primary highlights.
        toolbar.addView(EmblemView(
            this,
            initialBackgroundColor = blend(bg(), accent(), 0.10f),
            initialAccentColor = accent(),
            initialPrimaryColor = primary(),
            initialStrokeColor = blend(lineColor(), accent(), 0.35f)
        ).apply {
            contentDescription = "Omni Path logo. Tap to change theme. Long press to open Theme Studio."
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                tooltipText = "Tap to change theme · Long press for Theme Studio"
            }
            isClickable = true
            isFocusable = true
            foreground = selectableOverlay()
            setOnClickListener { cycleThemeFromEmblem() }
            setOnLongClickListener {
                showThemeStudio()
                true
            }
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, dp(13).toFloat())
                }
            }
            clipToOutline = true
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brandText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        brandText.addView(TextView(this).apply {
            text = "Omni Path"
            textSize = ts(TypeScale.SP_ITEM_LG)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        })
        brandText.addView(TextView(this).apply {
            text = "Conditions · Organisms · Drugs"
            textSize = ts(TypeScale.SP_NANO_LG)
            setTextColor(muted())
            setPadding(0, dp(3), 0, 0)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        toolbar.addView(brandText, LinearLayout.LayoutParams(0, -2, 1f))
        main.addView(toolbar, LinearLayout.LayoutParams(-1, dp(68)))

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg())
        }
        val initialSpanCount = homeSpan()
        homeScroll = RecyclerView(this).apply {
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            clipToPadding = false
            setBackgroundColor(bg())
            setPadding(0, 0, 0, dp(16))
            layoutManager = homeLayoutManager(initialSpanCount)
            setHasFixedSize(false)
            itemAnimator = null
            // The rail row below is pinned LTR; the list itself keeps the device locale
            // direction so its content lays out exactly as before.
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
        }
        tabHost = FrameLayout(this).apply { setBackgroundColor(bg()) }
        panelHolder = FrameLayout(this).apply { setBackgroundColor(bg()); visibility = View.GONE }
        // v33: the home list gains the same fast-scroll rail as every long page — tap to glide,
        // drag to scrub, no buttons. It tracks the list's scroll position and hides itself
        // while the content fits the viewport; Tabs.selectTab hides it with the Explore list.
        // Pin the row to LTR so the fast-scroll rail (second child) stays on the right:
        // with supportsRtl an RTL device locale mirrors the row and puts the rail left.
        val homeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_LTR; setBackgroundColor(bg()) }
        homeRow.addView(homeScroll, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        homeRail = scrollRail(homeScroll)
        homeRow.addView(homeRail, LinearLayout.LayoutParams(dp(28), ViewGroup.LayoutParams.MATCH_PARENT))
        tabHost.addView(homeRow, FrameLayout.LayoutParams(-1, -1))
        tabHost.addView(panelHolder, FrameLayout.LayoutParams(-1, -1))
        main.addView(tabHost, LinearLayout.LayoutParams(-1, 0, 1f))
        main.addView(buildNavBar(), LinearLayout.LayoutParams(-1, -2))

        buildHomeHeader()
        buildMainCategories()
        buildCategoryNavigator()
        buildFilterBar()

        compareBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(10), dp(10))
            background = rounded(surfaceSoft(), blend(lineColor(), primary(), 0.35f), 16)
            visibility = View.GONE
        }
        val compareCount = TextView(this).apply {
            tag = "compareCountLabel"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        }
        compareBar.addView(compareCount, LinearLayout.LayoutParams(0, -2, 1f))
        compareBar.addView(smallButton("Clear comparison") {
            selectedCompare.clear()
            onSelectionChanged()
        })
        // The Omni path action button (drawn trident icon): the renamed compare action.
        compareBar.addView(omniPathButton { startCompare() }.apply {
            tag = "compareActionButton"
            visibility = View.GONE
        })
        val resultHeading = LinearLayout(this).apply {
            gravity = Gravity.BOTTOM
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(18), dp(6), dp(18), dp(6))
        }
        val refBlock = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        refBlock.addView(eyebrow("YOUR REFERENCE"))
        refBlock.addView(TextView(this).apply {
            text = "Browse pathogens"
            textSize = ts(TypeScale.SP_TITLE)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = -0.02f
            setTextColor(fg())
            setPadding(0, dp(5), 0, dp(2))
        })
        resultTitle = refBlock.getChildAt(1) as? TextView
        resultHeading.addView(refBlock, LinearLayout.LayoutParams(0, -2, 1f))
        resultHeading.addView(TextView(this).apply { tag = "resultCount"; textSize = ts(TypeScale.SP_BODY_SM); setTextColor(muted()) }, LinearLayout.LayoutParams(-2, -2))
        // Demo-application slice 1: visible version/build stamp on the home screen.
        // The Dec 24 and Jan 2 builds both report 9.23.0/123, so the stamp carries
        // the database build date + build id — the values that tell them apart.
        // buildUi runs only after the database has loaded, so the meta values are
        // readable here; blank parts are omitted rather than shown empty.
        content.addView(TextView(this).apply {
            tag = "buildStamp"
            text = buildString {
                val version = try { packageManager.getPackageInfo(packageName, 0).versionName ?: "" } catch (_: Exception) { "" }
                val code = try {
                    val pi = packageManager.getPackageInfo(packageName, 0)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pi.longVersionCode else pi.versionCode.toLong()
                } catch (_: Exception) { 0L }
                val built = knowledge()?.meta("built").orEmpty()
                val buildId = knowledge()?.meta("build_id").orEmpty()
                if (built.isNotBlank()) append("BUILD ").append(built) else append("BUILD")
                if (version.isNotBlank()) {
                    append(" · v").append(version)
                    if (code > 0) append(" (").append(code).append(")")
                }
                if (buildId.isNotBlank()) append(" · ").append(buildId.take(14))
            }
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            setPadding(dp(18), dp(10), dp(18), 0)
        }, LinearLayout.LayoutParams(-1, -2))
        content.addView(resultHeading, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(2)
        })
        sortRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(2), dp(14), dp(6))
        }
        content.addView(sortRow, LinearLayout.LayoutParams(-1, -2))
        renderSortRow()

        activeFiltersRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val activeFilterScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(activeFiltersRow, ViewGroup.LayoutParams(-2, -2))
        }
        content.addView(activeFilterScroll, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); bottomMargin = dp(5)
        })
        content.addView(compareBar, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); bottomMargin = dp(12)
        })

        // The page itself is one RecyclerView: the reusable header/filter area is item 0,
        // organism cards are lazy items after it. This avoids rendering all 293 cards up front.
        list = homeScroll
        homeScroll.adapter = HomeAdapter(content) { loadMoreCards() }
        // Build Tools/Settings during idle time so even the first switch is fast.
        prewarmTabPanels()

    }

    internal fun buildHomeHeader() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(14), dp(4))
        }
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(eyebrow("EXPLORE"))
        texts.addView(TextView(this).apply {
            text = "Browse the reference."
            textSize = ts(TypeScale.SP_HEAD_MD)
            setTypeface(typeface, Typeface.BOLD)
            letterSpacing = -0.03f
            setTextColor(fg())
            setPadding(0, dp(3), 0, dp(2))
        })
        texts.addView(TextView(this).apply {
            text = "Suggested starting points first."
            textSize = ts(TypeScale.SP_BODY_MD)
            setTextColor(muted())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        hero.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        hero.addView(smallButton("⌕ Search") { selectTab(TAB_SEARCH) }.apply {
            contentDescription = "Search by name or symptom"
        })
        heroEyebrow = texts.getChildAt(0) as? TextView
        heroTitle = texts.getChildAt(1) as? TextView
        heroSub = texts.getChildAt(2) as? TextView
        content.addView(hero)
    }

    internal fun buildCategoryNavigator() {
        browseByRow = TextView(this).apply {
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            gravity = Gravity.CENTER_VERTICAL
            minHeight = dp(48)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = roundedBtn(cardBg(), lineColor(), 14)
            isClickable = true
            isFocusable = true
            foreground = selectableOverlay()
            setOnClickListener {
                browseByExpanded = !browseByExpanded
                updateBrowseBy()
            }
        }
        content.addView(browseByRow, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); topMargin = dp(2); bottomMargin = dp(4)
        })
        categoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(10))
        }
        content.addView(categoryRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        updateBrowseBy()
    }

    /** Selected Browse-by path label; hierarchy grids stay collapsed until opened (remembered). */
    internal fun browseByPath(): String {
        if (emergencyMode) return "$EMERGENCY_FIELD_LABEL · $emergencyAge" +
            (emergencySystem?.takeIf { it != EMERGENCY_SYSTEM_ID }?.let { " · ${systemName(it)}" } ?: "")
        val parts = when (mainCat) {
            "DRG" -> listOfNotNull(kbClassName, kbSubclassName)
            "ORG" -> listOfNotNull(
                pathogenType.takeIf { it != "All" }?.let { typeLabels[it] ?: pretty(it) },
                category.takeIf { it != "All" }?.let { categoryLabel(it) }
            )
            // v60 specialty Explore: the path is the specialty tree, not the body system.
            else -> listOfNotNull(
                kbSpecialty?.let { specialtyTaxonomy().specialty(it)?.label ?: pretty(it) },
                kbSubspecialty?.let {
                    specialtyTaxonomy().subspecialty(it)?.label
                        ?: specialtyTaxonomy().toBuildBySpecialty.values.flatten().firstOrNull { sub -> sub.id == it }?.label
                        ?: pretty(it)
                }
            )
        }
        return if (parts.isEmpty()) when (mainCat) {
            "DRG" -> "All drug classes"
            "ORG" -> "All organisms"
            else -> "All conditions"
        } else parts.joinToString(" · ")
    }

    internal fun updateBrowseBy() {
        val expanded = browseByExpanded
        browseByRow?.text = "Browse by: ${browseByPath()}  ${if (expanded) "▾" else "▸"}"
        browseByRow?.contentDescription =
            "Browse by, ${browseByPath()}. Tap to ${if (expanded) "collapse" else "expand"}."
        if (::categoryRow.isInitialized) categoryRow.visibility = if (expanded) View.VISIBLE else View.GONE
    }

    internal fun renderSortRow() {
        val row = sortRow ?: return
        row.removeAllViews()
        listOf(
            SORT_SUGGESTED to "Suggested first",
            SORT_AZ to "A–Z",
            SORT_RECENT to "Recently viewed"
        ).forEach { (key, label) ->
            val selected = exploreSort == key && !emergencyMode
            row.addView(TextView(this).apply {
                text = label
                textSize = ts(TypeScale.SP_CAPTION_LG)
                setTypeface(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(if (selected) onPrimary() else fg())
                minHeight = dp(38)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                background = roundedBtn(if (selected) primary() else cardBg(), if (selected) primary() else lineColor(), 99)
                isClickable = true
                isFocusable = true
                foreground = selectableOverlay()
                contentDescription = "Sort: $label" + if (selected) ", selected" else ""
                setOnClickListener {
                    if (exploreSort != key) { exploreSort = key; renderHome(false) }
                }
            }, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(7) })
        }
        if (emergencyMode) row.addView(TextView(this).apply {
            text = "$EMERGENCY_FIELD_LABEL keeps its own order"
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            gravity = Gravity.CENTER_VERTICAL
        })
    }

    internal fun buildFilterBar() {
        filterToggle = TextView(this).apply {
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            gravity = Gravity.CENTER_VERTICAL
            minHeight = dp(48)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = roundedBtn(cardBg(), lineColor(), 14)
            isClickable = true
            isFocusable = true
            foreground = selectableOverlay()
            setOnClickListener { filtersOpen = !filtersOpen; renderFilters() }
        }
        content.addView(filterToggle, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); bottomMargin = dp(8)
        })
        filterBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = shadowedRounded(cardBg(), lineColor(), 18, 2)
            elevation = dp(3).toFloat()
        }
        content.addView(filterBar, LinearLayout.LayoutParams(-1, -2).apply {
            leftMargin = dp(10); rightMargin = dp(10); bottomMargin = dp(8)
        })
    }

    internal fun renderHome(focusSearch: Boolean = true) {
        pruneSelections()
        renderMainCategories()
        updateBrowseBy()
        renderSortRow()
        applyCategoryTexts()
        renderCategories()
        renderFilters()
        renderActiveFilters()
        reloadCards()
        if (focusSearch) homeScroll.post { homeScroll.scrollToPosition(0) }
    }

    internal fun homeLayoutManager(spanCount: Int): GridLayoutManager = GridLayoutManager(this, spanCount).apply {
        spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int = if (position == 0) spanCount else 1
        }
    }

    internal fun homeSpan(): Int =
        if (cardsPerRow > 0) cardsPerRow else if (resources.configuration.screenWidthDp >= 760) 2 else 1

    // ── home list: the first page loads off the main thread, further pages load as the user scrolls ──

    internal val homeAdapter: HomeAdapter get() = homeScroll.adapter as HomeAdapter
    internal var homeJob: Job? = null
    internal var homeMoreJob: Job? = null

    // Chip and filter counts come from the database; they are precomputed on Dispatchers.IO while the
    // views stay on the main thread. The generation counters invalidate a pending render when the user
    // has already changed category or filters (see Categories.kt / OrganismFilters.kt).
    internal var chipGen = 0
    internal var chipDataJob: Job? = null
    internal var filterGen = 0
    internal var filterDataJob: Job? = null
    internal var filterDebounceJob: Job? = null
    internal var homeSpec: KnowledgeDb.BrowseSpec? = null
    internal var homeLoaded = 0
    internal var homeTotal = 0

    /** Runs the current search and filters and shows the first page. [debounce] waits for a pause in typing. */
    internal fun reloadCards(debounce: Boolean = false) {
        homeJob?.cancel()
        homeMoreJob?.cancel()
        val spec = browseSpec()
        val db = knowledge()
        homeSpec = spec
        // A to-build branch has no topics: the empty card carries the "coming in a later
        // update" message instead of the generic "no matching results".
        if (isSpecialtyComingBranch()) {
            val label = kbSubspecialty?.let {
                specialtyTaxonomy().subspecialty(it)?.label
                    ?: specialtyTaxonomy().toBuildBySpecialty.values.flatten().firstOrNull { sub -> sub.id == it }?.label
                    ?: pretty(it)
            } ?: ""
            homeEmptyTitle = "Coming in a later update"
            homeEmptySubtitle = "$label is in the plan but has no topics yet. It goes live when its first topics are written and checked — nothing is invented to fill it in the meantime."
        } else {
            homeEmptyTitle = null
            homeEmptySubtitle = null
        }
        homeJob = lifecycleScope.launch {
            if (debounce) delay(SEARCH_DEBOUNCE_MS)
            val (items, total) = withContext(Dispatchers.IO) {
                if (db == null) Pair(emptyList<HomeItem>(), 0)
                else if (isSpecialtyBranchMode()) loadSpecialtyBranchItems(db)
                else loadHomePageWithCount(db, spec)
            }
            homeLoaded = items.size
            homeTotal = total
            showCards(items, total)
        }
    }

    /**
     * Loads a specialty branch's topics as two age lists (Adult only, Paediatric only),
     * Suggested-first inside each list. A branch holds at most a few hundred topics,
     * so the two lists load fully on the first page and there is nothing to page in
     * (see loadMoreCards). A to-build branch has no topics and loads nothing.
     */
    internal fun loadSpecialtyBranchItems(db: KnowledgeRepository): Pair<List<HomeItem>, Int> {
        if (isSpecialtyComingBranch()) return Pair(emptyList(), 0)
        val base = browseSpec()
        val items = ArrayList<HomeItem>()
        var total = 0
        for (group in AGE_GROUPS_IN_ORDER) {
            // One query per age group: page + total together, no count() first.
            // A branch holds at most a few hundred topics; if one ever exceeds the
            // page, fetch the remainder so the list still loads fully.
            val groupSpec = base.copy(ageGroup = group)
            val (firstPage, n) = db.browseWithCount(groupSpec, 1000, 0)
            if (n == 0) continue
            val rows = if (firstPage.size >= n) firstPage
                else firstPage + db.browse(groupSpec, n - firstPage.size, firstPage.size)
            if (rows.isEmpty()) continue
            total += rows.size
            items.add(HomeItem(null, null, group.label))
            rows.forEach { items.add(HomeItem(null, it)) }
        }
        return Pair(items, total)
    }

    internal fun loadMoreCards() {
        if (isSpecialtyBranchMode()) return // branch lists load fully on the first page
        val spec = homeSpec ?: return
        val db = knowledge() ?: return
        if (homeLoaded >= homeTotal || homeJob?.isActive == true || homeMoreJob?.isActive == true) return
        val offset = homeLoaded
        homeMoreJob = lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) { loadHomePage(db, spec, offset) }
            homeLoaded += items.size
            if (items.isEmpty()) homeTotal = homeLoaded
            homeAdapter.append(items)
        }
    }

    internal fun showCards(items: List<HomeItem>, total: Int) {
        findViewWithTag<TextView>(content, "resultCount")?.text = "$total ${resultNoun()}"
        updateCompareBar()
        val spanCount = homeSpan()
        val manager = homeScroll.layoutManager as? GridLayoutManager
        if (manager == null || manager.spanCount != spanCount) {
            homeScroll.layoutManager = homeLayoutManager(spanCount)
        }
        homeAdapter.replace(items)
    }

    /** Redraws the cards already loaded after a selection or bookmark change, without re-running the query. */
    internal fun rebindCards() {
        if (homeReady) homeAdapter.rebind()
        rebindSearchResults()
    }

    internal fun onSelectionChanged() {
        updateCompareBar()
        rebindCards()
        renderNav()
    }

    internal fun browseSpec(): KnowledgeDb.BrowseSpec {
        fun picked(type: String) = kbFilters[type].orEmpty().mapValues { it.value.toSet() }
        return when (mainCat) {
            // v56 problem 10: the merged field lists the deduplicated union of the
            // curated emergencies and every emergency-system condition (subsystem
            // drilldown narrows to one side / one body system; see
            // mergedEmergencyConditionIds). systemEntityIds is cached and warmed
            // by the chip-count pass, so this main-thread build does not re-query.
            // v60: otherwise the Conditions list is the specialty tree — specialty /
            // subspecialty / age-group facets, no body-system level any more.
            "CON" -> if (emergencyMode) {
                val kb = knowledge()
                val systemIds = kb?.systemEntityIds(EMERGENCY_SYSTEM_ID).orEmpty()
                val ids = kb?.emergencyIds(emergencyAge, systemIds, emergencySystem)
                    ?: mergedEmergencyConditionIds(emergencyAge, systemIds, emergencySystem)
                KnowledgeDb.BrowseSpec(listOf("CON"), "", filters = picked("CON") + ("age" to setOf(emergencyAge)), entityIds = ids)
            } else KnowledgeDb.BrowseSpec(listOf("CON"), "", specialty = kbSpecialty, subspecialty = kbSubspecialty, filters = picked("CON"), sortIds = exploreSortIds())
            "DRG" -> KnowledgeDb.BrowseSpec(listOf("DRG"), "", classId = kbSubclass ?: kbClass, filters = picked("DRG"), sortIds = exploreSortIds())
            else -> KnowledgeDb.BrowseSpec(listOf("ORG"), "", filters = organismFilters(), sortIds = exploreSortIds())
        }
    }

    /** One page of home cards; organism rows are paired with their full profile so they keep the classic organism card. */
    internal fun loadHomePage(db: KnowledgeRepository, spec: KnowledgeDb.BrowseSpec, offset: Int): List<HomeItem> {
        val rows = db.browse(spec, HOME_PAGE_SIZE, offset)
        val docs = db.organismDocs(rows.filter { it.type == "ORG" }.map { it.id })
        return rows.map { HomeItem(docs[it.id], it) }
    }

    /** First home/search page plus its total, from one browse query (no separate count). */
    internal fun loadHomePageWithCount(db: KnowledgeRepository, spec: KnowledgeDb.BrowseSpec): Pair<List<HomeItem>, Int> {
        val (rows, total) = db.browseWithCount(spec, HOME_PAGE_SIZE, 0)
        val docs = db.organismDocs(rows.filter { it.type == "ORG" }.map { it.id })
        return rows.map { HomeItem(docs[it.id], it) } to total
    }

    internal var cmpLayoutPref = -1      // -1 auto, 0 side by side, 1 stacked
    // Care-path view mode (Omni path tab, drawn trident icon): 0 = per-step summaries (the main
    // view), 1 = the full structured tree. Shared by the single workbench, the multi comparison
    // and the care-path block embedded on the condition page (v31), so all three stay in step.
    internal var cmpPathView = 0
    internal var omniId: String? = null              // condition shown in the Omni path tab (mind map only)
    // v59: deep link into the Dosing calculator from a condition's care path.
    // Set by openDosingFor(), consumed once by the Dosing tab when it is built.
    internal var pendingDoseDrugId: String? = null
    internal var pendingDoseConditionId: String? = null
    // MindTree state.
    internal val mtOpen: MutableSet<String> get() = mindTreeVm.open   // clear/add/remove/removeAll/contains
    internal var mtFor: String?
        get() = mindTreeVm.forId
        set(v) { mindTreeVm.forId = v }
    internal var mtZoom: Float
        get() = mindTreeVm.zoom
        set(v) { mindTreeVm.zoom = v }
    internal var mtRebuild: () -> Unit = {}
    internal var treeCell = ThemeDefaults.TREE_CELL
    internal var treeLineShape = ThemeDefaults.TREE_LINE_SHAPE
    internal var treeLineStyle = ThemeDefaults.TREE_LINE_STYLE
    internal var treeLineDp = ThemeDefaults.TREE_LINE_DP
    internal var treeColorMode = ThemeDefaults.TREE_COLOR_MODE
    internal var treeLineMode = ThemeDefaults.TREE_LINE_MODE

    internal fun addRecent(id: String) {
        recent.remove(id)
        recent.addFirst(id)
        while (recent.size > 20) recent.removeLast()
        persist()
        refreshSavedLists()
    }

    internal fun toggleBookmark(id: String) {
        if (bookmarks.contains(id)) bookmarks.remove(id) else bookmarks.add(id)
        persist()
        rebindCards()
        refreshSavedLists()
    }

    internal fun renderAllVisible() {
        if (isFinishing) return
        if (contentReady) {
            renderCategories()
            renderFilters()
            renderActiveFilters()
            reloadCards()
        }
        refreshSavedLists()
    }

    internal var pendingExport: String? = null
    internal var pendingExportBytes: ByteArray? = null

    @Deprecated("Use Activity Result APIs in future refactors")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (handleMigrationActivityResult(requestCode, resultCode, data)) return
        if (requestCode == 9001) {
            try {
                if (resultCode == RESULT_OK) {
                    val uri = data?.data ?: error("No destination was selected")
                    val output = contentResolver.openOutputStream(uri) ?: error("Unable to open destination")
                    output.use { it.write(pendingExportBytes ?: (pendingExport ?: "").toByteArray(Charsets.UTF_8)) }
                    toast("File exported")
                }
            } catch (e: Exception) {
                toast("Export failed: ${e.message ?: "unknown error"}")
            } finally {
                pendingExport = null
                pendingExportBytes = null
            }
        }
        if (requestCode == DATABASE_UPDATE_REQUEST && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri == null) {
                toast("No database update package was selected")
            } else {
                lifecycleScope.launch {
                    try {
                        val manifest = withContext(Dispatchers.IO) {
                            DatabaseUpdater.stagePending(this@MainActivity, uri)
                        }
                        toast(
                            "Database update staged: ${manifest.clinicalChangeSummary()} " +
                                "Restart Omni Path to apply it; your saved data is preserved.")
                    } catch (e: Exception) {
                        toast("Database update rejected: ${e.message ?: "invalid package"}")
                    }
                }
            }
        }
    }

    internal inner class HomeAdapter(
        private val header: LinearLayout,
        private val nearEnd: () -> Unit
    ) : RecyclerView.Adapter<HomeHolder>() {
        private var items: MutableList<HomeItem> = mutableListOf()
        private var loaded = false   // stays false until the first results arrive, so the empty card does not flash

        // Card views are expensive to build (a small tree of views and drawables each), so the last built
        // card per item is reused as long as its compare/bookmark state version has not changed. Without
        // this, every scroll fling and every rebind inflated whole card trees on the UI thread.
        private var stateVersion = 0
        private val cardCache = object : LinkedHashMap<String, Pair<Int, View>>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<Int, View>>) = size > 64
        }

        fun replace(newItems: List<HomeItem>) {
            items = newItems.toMutableList()
            loaded = true
            notifyDataSetChanged()
        }

        fun append(more: List<HomeItem>) {
            if (more.isEmpty()) return
            val start = itemCount
            items.addAll(more)
            notifyItemRangeInserted(start, more.size)
        }

        fun rebind() {
            stateVersion++   // compare/bookmark selection changed: cards must be rebuilt once
            if (itemCount > 1) notifyItemRangeChanged(1, itemCount - 1)
        }

        private fun cardKey(item: HomeItem): String =
            (item.row?.id ?: "ORGDOC:" + (item.org?.optString("id") ?: "")) + "|" + homeSpan()

        override fun getItemViewType(position: Int): Int = if (position == 0) 0 else 1

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeHolder {
            return HomeHolder(FrameLayout(parent.context))
        }

        override fun onBindViewHolder(holder: HomeHolder, position: Int) {
            if (position == 0) {
                if (header.parent !== holder.container) {
                    (header.parent as? ViewGroup)?.removeView(header)
                    holder.container.removeAllViews()
                    holder.container.addView(header, FrameLayout.LayoutParams(-1, -2))
                }
                return
            }
            holder.container.removeAllViews()
            if (items.isEmpty()) {
                holder.container.addView(emptyCard(homeEmptyTitle ?: "No matching results", homeEmptySubtitle ?: "Try a broader search or clear filters."),
                    FrameLayout.LayoutParams(-1, -2).apply {
                        setMargins(dp(14), dp(10), dp(14), dp(10))
                    })
            } else {
                val item = items[position - 1]
                if (item.section != null) {
                    // Age-group heading inside a specialty branch list: no card, no cache.
                    holder.container.addView(hierarchyGroupHeading(item.section),
                        FrameLayout.LayoutParams(-1, -2).apply {
                            setMargins(dp(14), dp(12), dp(14), dp(2))
                        })
                    return
                }
                val key = cardKey(item)
                val cached = synchronized(cardCache) { cardCache[key]?.takeIf { it.first == stateVersion }?.second }
                val card = cached ?: (item.org?.let { organismCard(it) } ?: entityCard(item.row!!)).also {
                    synchronized(cardCache) { cardCache[key] = stateVersion to it }
                }
                (card.parent as? ViewGroup)?.removeView(card)
                holder.container.addView(card, FrameLayout.LayoutParams(-1, -2).apply {
                    val margin = dp(7)
                    setMargins(margin, dp(6), margin, dp(6))
                })
                if (position >= itemCount - HOME_LOAD_AHEAD) nearEnd()
            }
        }

        override fun getItemCount(): Int = 1 + when {
            !loaded -> 0
            items.isEmpty() -> 1
            else -> items.size
        }
    }

    internal fun persist() {
        // Saved-data counts on the Settings panel are now stale (v56 problem 12).
        optionsPanelDirty = true
        getPreferences(0).edit()
            .putOrderedList("bookmarks", bookmarks)
            .putOrderedList("history", history)
            .putOrderedList("recent", recent)
            .putString("mainCat", mainCat)
            .apply()
    }

    internal val presets: List<Preset> by lazy {
        fun c(hex: String): Int = Color.parseColor(hex)
        fun pal(bg: String, card: String, fg: String, primary: String, accent: String) =
            Pal(c(bg), c(card), c(fg), c(primary), c(accent))
        listOf(
            Preset("github", "GitHub", pal("#FFFFFF", "#F6F8FA", "#1F2328", "#0969DA", "#DDF4FF"), pal("#0D1117", "#151B23", "#F0F6FC", "#4493F8", "#1A388BFD")),
            Preset("material3", "Material 3", pal("#FEF7FF", "#F3EDF7", "#1D1B20", "#6750A4", "#EADDFF"), pal("#141218", "#211F26", "#E6E0E9", "#D0BCFF", "#4F378B")),
            Preset("nord", "Nord", pal("#ECEFF4", "#E5E9F0", "#2E3440", "#5E81AC", "#D8DEE9"), pal("#2E3440", "#3B4252", "#ECEFF4", "#88C0D0", "#434C5E")),
            Preset("ayu", "Ayu", pal("#FAFAFA", "#FFFFFF", "#5C6773", "#FF6A00", "#F0EEE4"), pal("#0F1419", "#14191F", "#E6E1CF", "#F29718", "#253340")),
            Preset("monokai-pro", "Monokai Pro", pal("#FAF4F2", "#FEFAF9", "#29242A", "#CC7A0A", "#FEFAF9"), pal("#2D2A2E", "#403E41", "#FCFCFA", "#FFD866", "#403E41")),
            Preset("flexoki", "Flexoki", pal("#FFFCF0", "#F2F0E5", "#100F0F", "#AF3029", "#E6E4D9"), pal("#100F0F", "#1C1B1A", "#CECDC3", "#D14D41", "#282726")),
            Preset("kanagawa", "Kanagawa", pal("#F2ECBC", "#E5DDB0", "#545464", "#597B75", "#8A8980"), pal("#1F1F28", "#2A2A37", "#DCD7BA", "#6A9589", "#2D4F67")),
            Preset("horizon", "Horizon", pal("#FDF0ED", "#FADAD1", "#403C3D", "#DA103F", "#F9CBBE"), pal("#1C1E26", "#232530", "#D5D8DA", "#E95378", "#2E303E")),
            Preset("shades-of-purple", "Shades of Purple", pal("#2D2B55", "#1E1E3F", "#A599E9", "#FAD000", "#FF7200"), pal("#2D2B55", "#1E1E3F", "#A599E9", "#FAD000", "#FF7200"))
        )
    }

    internal val themePrefs by lazy { getSharedPreferences("theme_prefs", Context.MODE_PRIVATE) }

    internal var systemCache: Map<String, String>? = null
    internal val navStack = ArrayList<String>()
    internal var entityOverlay: FrameLayout? = null
    // Incremented on every renderEntity request so a slow page load cannot overwrite a newer one.
    internal var entityRenderGen = 0
    internal val perspChoice = HashMap<String, String>()
    internal val expandedRel = HashSet<String>()
    internal val referenceDetailsOpen = HashSet<String>()
    // Detail-page prose sections the user collapsed (clean form, v60 release), keyed
    // "$entityId|$heading". Empty means every section starts expanded.
    internal val collapsedDetailSections = HashSet<String>()

    // Care path / timeline screen (PathScreen.kt): the overlay state and its async render guard.
    // pathCollapsed keys are layer-prefixed row ids ("s<id>" shipped, "l<id>" local) so the two
    // id spaces can never alias each other.
    internal var pathOverlay: FrameLayout? = null
    internal var pathEditorOverlay: FrameLayout? = null
    internal var pathEntityId: String? = null
    internal var pathRenderGen = 0
    internal val pathCollapsed = HashSet<String>()
    // How the current care-path host rebuilds itself after a view switch, a collapse toggle or a
    // step edit. The Omni path tab's workbench reruns renderCarePath(); the condition page's
    // embedded block (v31) reruns renderEntity(true), which preserves the scroll position.
    // Whoever builds a path surface sets this before its rows can trigger a refresh.
    internal var pathRerender: () -> Unit = { renderCarePath() }
    // View-only toggles (Summary|Full, step collapse, summary-row jump) rebuild the
    // care-path content in place from the already-loaded model — no PathModel or
    // page reload. carePathContent points this at its own in-place rebuild;
    // pathRerender above stays the reload path for edits (move/delete/save).
    internal var pathToggleRerender: () -> Unit = { pathRerender() }

    internal fun knowledge(): KnowledgeRepository? = appData.knowledge

    /** The knowledge database, or null after telling the user it is unavailable. */
    internal fun knowledgeOrToast(): KnowledgeRepository? = knowledge() ?: run { toast("The knowledge database is not available."); null }

    /** Writable care-path store (paths.db); opened with the assets on the background thread. */
    internal fun paths(): PathStore? = if (::appData.isInitialized) appData.paths else null

    internal var entityScroll: ScrollView? = null

    private companion object {
        const val STATE_TAB = "state_tab"
        const val STATE_NAV_STACK = "state_nav_stack"
        const val STATE_SEARCH_TEXT = "state_search_text"
        const val STATE_SEARCH_MODE = "state_search_mode"
        const val STATE_SEARCH_SCOPE = "state_search_scope"
        const val STATE_COMPARE_SCOPE = "state_compare_scope"
        const val STATE_SYMPTOM_TERMS = "state_symptom_terms"
        const val STATE_SELECTED_COMPARE = "state_selected_compare"
        const val HOME_PAGE_SIZE = 40
        const val HOME_LOAD_AHEAD = 12
        const val SEARCH_DEBOUNCE_MS = 200L
    }

    internal var mainCat = "CON"            // CON | ORG | DRG
    // v60 specialty Explore: the selected specialty / branch in the taxonomy tree. The old
    // body-system browse field is replaced by the tree and is gone.
    internal var kbSpecialty: String? = null
    internal var kbSubspecialty: String? = null
    /** Overrides the home list's empty card while set (used by to-build "coming" branches). */
    internal var homeEmptyTitle: String? = null
    internal var homeEmptySubtitle: String? = null

    /** The parsed specialty taxonomy, or an empty one when the asset failed to load. */
    internal fun specialtyTaxonomy(): SpecialtyTaxonomy =
        if (::appData.isInitialized) appData.specialtyTaxonomy else SpecialtyTaxonomy.empty()

    /** True when a specialty branch (live or to-build) is open — its topics load as two age lists. */
    internal fun isSpecialtyBranchMode(): Boolean =
        mainCat == "CON" && kbSubspecialty != null && !emergencyMode

    /** True when the open branch is a to-build branch ("coming in a later update"). */
    internal fun isSpecialtyComingBranch(): Boolean =
        kbSubspecialty != null && specialtyTaxonomy().isToBuild(kbSubspecialty!!)
    internal var kbClass: String? = null
    internal var kbSubclass: String? = null
    internal var kbClassesExpanded = false
    internal var kbClassPickerOpen = false
    internal var kbClassName: String? = null
    internal var kbSubclassName: String? = null
    internal var kbClassQuery = ""
    internal var kbClassSearchFocused = false
    internal val kbFilters = HashMap<String, LinkedHashMap<String, LinkedHashSet<String>>>()
    internal var kbFilterKind: String? = null
    internal var kbFilterQuery = ""
    internal var kbShowAll = false
    internal val kbValueCache = HashMap<String, List<KnowledgeDb.Count>>()
    internal var cmpAge = "adult"
    internal lateinit var mainCatRow: LinearLayout
    internal var browseByRow: TextView? = null
    internal var sortRow: LinearLayout? = null
    internal var browseByExpanded: Boolean
        get() = getPreferences(0).getBoolean("browseByExpanded", false)
        set(v) { getPreferences(0).edit().putBoolean("browseByExpanded", v).apply() }
    internal var exploreSort: String
        get() = getPreferences(0).getString("exploreSort", SORT_SUGGESTED) ?: SORT_SUGGESTED
        set(v) { getPreferences(0).edit().putString("exploreSort", v).apply() }
    internal var heroEyebrow: TextView? = null
    internal var heroTitle: TextView? = null
    internal var heroSub: TextView? = null
    internal var resultTitle: TextView? = null

    // `::x.isInitialized` is only legal inside the declaring class, so screens in other files ask through these.
    internal val navReady: Boolean get() = ::navBar.isInitialized
    internal val contentReady: Boolean get() = ::content.isInitialized
    internal val homeReady: Boolean get() = ::homeScroll.isInitialized
}

internal class SimpleTextWatcher(private val changed: (CharSequence) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed(s ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}

internal fun <T : View> findViewWithTag(root: View, tag: String): T? {
    if (root.tag == tag) @Suppress("UNCHECKED_CAST") return root as T
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            findViewWithTag<T>(root.getChildAt(i), tag)?.let { return it }
        }
    }
    return null
}


