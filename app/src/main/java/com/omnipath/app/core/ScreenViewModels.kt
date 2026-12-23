package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * v40 (item 3): screen STATE moves off MainActivity into one ViewModel per screen, so it survives
 * configuration changes and MainActivity stops owning mutable screen state. View handles and the
 * search Job stay on the Activity — a ViewModel must never hold Views. The Activity exposes thin
 * get/set delegates (below) so existing readers compile unchanged; the app keeps re-rendering
 * imperatively as before.
 */
class SearchViewModel : ViewModel() {
    /** Scalar UI state as a StateFlow so rotation and any future observer get a single source. */
    data class Ui(
        val text: String = "",
        val mode: Int = 0,          // 0 Search · 1 Symptoms (differential) · 2 Compare
        val scope: String = "ALL",  // ALL | CON | DRG | ORG
        val compareScope: String = "CON",
        val filtersOpen: Boolean = false,
    )
    private val _ui = MutableStateFlow(Ui())
    val ui: StateFlow<Ui> = _ui.asStateFlow()

    fun setText(v: String) { if (v != _ui.value.text) _ui.update { it.copy(text = v) } }
    fun setMode(v: Int) = _ui.update { it.copy(mode = v) }
    fun setScope(v: String) = _ui.update { it.copy(scope = v) }
    fun setCompareScope(v: String) = _ui.update { it.copy(compareScope = v) }
    fun setFiltersOpen(v: Boolean) = _ui.update { it.copy(filtersOpen = v) }

    /**
     * Committed symptom chips. Deliberately a plain owned MutableList, not a StateFlow: excerpt 3
     * mutates it in place (add in commitSymptoms, remove/clear in renderSymptomChips, copy in
     * activeSymptomTerms) and re-renders by hand right after. Owning it here is what makes it
     * survive rotation; the in-place call sites keep compiling untouched.
     */
    val symptomTerms = mutableListOf<String>()
}

class MindTreeViewModel : ViewModel() {
    var forId: String? = null          // was MainActivity.mtFor
    val open = mutableSetOf<String>()  // was MainActivity.mtOpen (add/remove/clear/removeAll/contains)
    var zoom: Float = 0f               // was MainActivity.mtZoom
}

// Explore / Differential / Compare / Tools / Options as in Part 2 — unchanged.
class ExploreViewModel : ViewModel() {
    data class Ui(val mainCat: String = "CON", val system: String? = null, val classId: String? = null)
    private val _ui = MutableStateFlow(Ui())
    val ui: StateFlow<Ui> = _ui.asStateFlow()
    fun setMainCat(v: String) = _ui.update { it.copy(mainCat = v) }
    fun setSystem(v: String?) = _ui.update { it.copy(system = v) }
    fun setClassId(v: String?) = _ui.update { it.copy(classId = v) }
    val activeFilters = linkedMapOf<String, MutableSet<String>>()  // in-place like symptomTerms
}
class CompareViewModel : ViewModel() { val selected = linkedSetOf<String>() }
class ToolsViewModel : ViewModel()
class OptionsViewModel : ViewModel()
