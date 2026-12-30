package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Builds the Tools tab (v43) by rendering [ClinicalModulesCatalog]: the
 * clinical layer decides which modules exist and which one opens first,
 * this UI code only draws the shell, tab grid and selected panel.
 * P1.2: plain function taking the activity explicitly, not a
 * MainActivity extension.
 */
internal fun buildClinicalModules(activity: MainActivity): View = with(activity) {
    // No hideKeyboard() here: selectTab already hides it, and the idle pre-warm
    // (Tabs.prewarmTabPanels) builds this panel while the user may be typing.
    val shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg()) }
    val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(18), dp(18), dp(14), dp(12)) }
    val title = TextView(this).apply {
        text = "Clinical decision support"
        textSize = ts(TypeScale.SP_HEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
    }
    header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
    shell.addView(header)

    val tabGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(8), dp(14), dp(10)) }
    shell.addView(tabGrid)

    val scroll = ScrollView(this)
    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(12), dp(18), dp(28)) }
    scroll.addView(body)
    shell.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

    var tabRow: LinearLayout? = null
    var tabCount = 0
    val tabButtons = mutableListOf<View>()

    fun paint(active: Int) {
        tabButtons.forEachIndexed { i, v ->
            v.alpha = if (i == active) 1f else 0.62f
            v.background = roundedBtn(
                if (i == active) surfaceSoft() else Color.TRANSPARENT,
                if (i == active) blend(lineColor(), primary(), 0.45f) else Color.TRANSPARENT, 12
            )
        }
    }

    fun tab(label: String, action: () -> Unit) {
        if (tabCount % 3 == 0) {
            tabRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            tabGrid.addView(tabRow, LinearLayout.LayoutParams(-1, dp(46)).apply { bottomMargin = dp(7) })
        }
        val idx = tabCount
        val btn = textButton(label) { paint(idx); action() }
        tabButtons.add(btn)
        tabRow!!.addView(btn, LinearLayout.LayoutParams(0, -1, 1f).apply { if (tabCount % 3 != 0) marginStart = dp(7) })
        tabCount++
    }

    fun showScores(group: String? = null, query: String = "") {
        body.removeAllViews(); fillScores(body, group, query) { g, q -> showScores(g, q) }
    }
    fun showCalculators(category: String? = null, query: String = "") {
        body.removeAllViews(); fillCalculators(body, category, query) { c, q -> showCalculators(c, q) }
    }
    fun showDosing() { body.removeAllViews(); fillDosingTool(body) }
    fun showInteractions() { body.removeAllViews(); fillInteractionsTool(body) }
    fun showBedside() { body.removeAllViews(); fillBedsideTool(body) }

    val show: Map<ClinicalModule, () -> Unit> = mapOf(
        ClinicalModule.SCORES to { showScores() },
        ClinicalModule.CALCULATORS to { showCalculators() },
        ClinicalModule.DOSING to { showDosing() },
        ClinicalModule.INTERACTIONS to { showInteractions() },
        ClinicalModule.BEDSIDE to { showBedside() },
    )
    ClinicalModulesCatalog.modules.forEachIndexed { index, module ->
        tab(module.label) { paint(index); show.getValue(module)() }
    }

    // v59: opened from a condition's care path — land on Dosing with the drug
    // and condition pre-selected (pendingDoseDrugId/ConditionId are consumed
    // by fillDoseTool when it builds). The rule lives in the clinical layer.
    val initial = ClinicalModulesCatalog.initialModule(pendingDoseDrugId, pendingDoseConditionId)
    paint(ClinicalModulesCatalog.modules.indexOf(initial))
    show.getValue(initial)()
    shell
}
