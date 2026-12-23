package com.omnipath.app.ui

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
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
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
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

// Theme engine and the theme studio screen.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.themeToggleRow(): View {
    val row = LinearLayout(this).apply {
        gravity = Gravity.CENTER
        setPadding(dp(12), dp(12), dp(12), dp(12))
        background = rounded(surfaceSoft(), blend(lineColor(), primary(), 0.30f), 15)
    }
    row.addView(TextView(this).apply { text = "☀"; textSize = ts(TypeScale.SP_ITEM_LG); setTextColor(muted()) }, LinearLayout.LayoutParams(dp(36), dp(36)))
    val track = FrameLayout(this).apply { background = rounded(if (dark) primary() else bg(), lineColor(), 99) }
    val thumb = TextView(this).apply {
        text = if (dark) "☾" else "☀"
        textSize = ts(TypeScale.SP_BODY_SM)
        gravity = Gravity.CENTER
        setTextColor(primary())
        background = rounded(Color.WHITE, Color.TRANSPARENT, 99)
        elevation = dp(3).toFloat()
    }
    track.addView(thumb, FrameLayout.LayoutParams(dp(32), dp(32)).apply {
        gravity = if (dark) Gravity.END else Gravity.START
        marginStart = dp(2); marginEnd = dp(2); topMargin = dp(2)
    })
    row.addView(track, LinearLayout.LayoutParams(dp(68), dp(36)).apply { marginStart = dp(8); marginEnd = dp(8) })
    row.addView(TextView(this).apply { text = "☾"; textSize = ts(TypeScale.SP_ITEM_LG); setTextColor(muted()) }, LinearLayout.LayoutParams(dp(36), dp(36)))
    row.setOnClickListener {
        dark = !dark
        getPreferences(0).edit().putBoolean("dark", dark).apply()
        buildUi()
        renderHome(false)
    }
    return row
}

internal fun MainActivity.refreshPalette() {
    val preset = presets.firstOrNull { it.id == palette } ?: presets[0]
    val base = if (dark) preset.dark else preset.light
    val mode = if (dark) "dark." else "light."
    cp = Pal(
        colorOverrides[mode + "bg"] ?: base.bg,
        colorOverrides[mode + "card"] ?: base.card,
        colorOverrides[mode + "fg"] ?: base.fg,
        colorOverrides[mode + "primary"] ?: base.primary,
        colorOverrides[mode + "accent"] ?: base.accent
    )
}

internal fun MainActivity.loadTheme() {
    val t = themePrefs
    palette = t.getString("palette", ThemeDefaults.PALETTE) ?: ThemeDefaults.PALETTE
    uiScalePct = t.getInt("ui", ThemeDefaults.UI_SCALE_PCT)
    textAdjPct = t.getInt("text", ThemeDefaults.TEXT_ADJ_PCT)
    containerCorner = t.getInt("cornerContainer", ThemeDefaults.CONTAINER_CORNER_PCT)
    buttonCorner = t.getInt("cornerButton", ThemeDefaults.BUTTON_CORNER_PCT)
    outlineDp = t.getInt("outline", ThemeDefaults.OUTLINE_DP)
    cardsPerRow = t.getInt("cardsPerRow", ThemeDefaults.CARDS_PER_ROW)
    buttonsPerRow = t.getInt("buttonsPerRow", ThemeDefaults.BUTTONS_PER_ROW)
    containersPerRow = t.getInt("containersPerRow", ThemeDefaults.CONTAINERS_PER_ROW)
    treeCell = t.getInt("treeCell", ThemeDefaults.TREE_CELL)
    treeLineShape = t.getInt("treeLineShape", ThemeDefaults.TREE_LINE_SHAPE)
    treeLineStyle = t.getInt("treeLineStyle", ThemeDefaults.TREE_LINE_STYLE)
    treeLineDp = t.getInt("treeLineDp", ThemeDefaults.TREE_LINE_DP)
    treeColorMode = t.getInt("treeColorMode", ThemeDefaults.TREE_COLOR_MODE)
    treeLineMode = t.getInt("treeLineMode", ThemeDefaults.TREE_LINE_MODE)
    colorOverrides.clear()
    t.all.forEach { (k, v) -> if (k.startsWith("ov_") && v is Int) colorOverrides[k.removePrefix("ov_")] = v }
    refreshPalette()
}

internal fun MainActivity.persistTheme() {
    val e = themePrefs.edit()
    themePrefs.all.keys.filter { it.startsWith("ov_") }.forEach { e.remove(it) }
    colorOverrides.forEach { (k, v) -> e.putInt("ov_$k", v) }
    e.putString("palette", palette)
        .putInt("ui", uiScalePct)
        .putInt("text", textAdjPct)
        .putInt("cornerContainer", containerCorner)
        .putInt("cornerButton", buttonCorner)
        .putInt("outline", outlineDp)
        .putInt("cardsPerRow", cardsPerRow)
        .putInt("buttonsPerRow", buttonsPerRow)
        .putInt("containersPerRow", containersPerRow)
        .putInt("treeCell", treeCell)
        .putInt("treeLineShape", treeLineShape)
        .putInt("treeLineStyle", treeLineStyle)
        .putInt("treeLineDp", treeLineDp)
        .putInt("treeColorMode", treeColorMode)
        .putInt("treeLineMode", treeLineMode)
        .apply()
}

internal fun MainActivity.resetThemeValues() {
    palette = ThemeDefaults.PALETTE; uiScalePct = ThemeDefaults.UI_SCALE_PCT; textAdjPct = ThemeDefaults.TEXT_ADJ_PCT
    containerCorner = ThemeDefaults.CONTAINER_CORNER_PCT; buttonCorner = ThemeDefaults.BUTTON_CORNER_PCT; outlineDp = ThemeDefaults.OUTLINE_DP
    cardsPerRow = ThemeDefaults.CARDS_PER_ROW; buttonsPerRow = ThemeDefaults.BUTTONS_PER_ROW; containersPerRow = ThemeDefaults.CONTAINERS_PER_ROW
    treeCell = ThemeDefaults.TREE_CELL; treeLineShape = ThemeDefaults.TREE_LINE_SHAPE; treeLineStyle = ThemeDefaults.TREE_LINE_STYLE
    treeLineDp = ThemeDefaults.TREE_LINE_DP; treeColorMode = ThemeDefaults.TREE_COLOR_MODE; treeLineMode = ThemeDefaults.TREE_LINE_MODE
    colorOverrides.clear()
    expandedRole = null
    themePrefs.edit().clear().apply()
}

/** Persists, rebuilds the whole UI with the new theme and (optionally) reopens the studio in place. */
internal fun MainActivity.applyThemeChange(reopenStudio: Boolean = true) {
    persistTheme()
    val scrollY = studioScroll?.scrollY ?: 0
    hideKeyboard()
    themeOverlay = null
    comparisonOverlay = null
    entityOverlay = null
    navStack.clear()
    val previousTab = currentTab
    buildUi()
    renderHome(false)
    if (previousTab != TAB_EXPLORE) selectTab(previousTab)
    if (reopenStudio) {
        showThemeStudio()
        studioScroll?.let { sv -> sv.post { sv.scrollTo(0, scrollY) } }
    }
}

/** Next palette in Theme Studio order, wrapping at the end; unknown ids restart at the first preset. */
internal fun nextThemePresetId(ids: List<String>, current: String): String? {
    if (ids.isEmpty()) return null
    val index = ids.indexOf(current)
    return ids[(index + 1).mod(ids.size)]
}

/**
 * Emblem tap: cycle to the next palette preset while preserving the current light/dark mode.
 * Selecting a preset follows the Theme Studio palette-chip rule and clears colour overrides,
 * so the change is always visible; applyThemeChange persists it and restores the current tab.
 */
internal fun MainActivity.cycleThemeFromEmblem() {
    val nextId = nextThemePresetId(presets.map { it.id }, palette) ?: return
    val next = presets.first { it.id == nextId }
    palette = next.id
    colorOverrides.clear()
    applyThemeChange(reopenStudio = false)
    toast("${next.name} · ${if (dark) "Dark" else "Light"}")
}

internal fun MainActivity.refreshStudio() {
    val y = studioScroll?.scrollY ?: 0
    showThemeStudio()
    studioScroll?.let { sv -> sv.post { sv.scrollTo(0, y) } }
}

internal fun MainActivity.closeThemeStudio() {
    themeOverlay?.let { overlay -> (overlay.parent as? ViewGroup)?.removeView(overlay) }
    themeOverlay = null
    studioScroll = null
}

internal fun MainActivity.showThemeStudio() {
    closeThemeStudio()
    closeComparisonOverlay()
    compareDialog?.dismiss()

    val surface = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), Color.TRANSPARENT, 24)
        clipToOutline = true
    }
    val head = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(19), dp(16), dp(14), dp(14))
    }
    val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    titles.addView(eyebrow("THEMES"))
    titles.addView(TextView(this).apply {
        text = "Theme studio"
        textSize = ts(TypeScale.SP_HEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, dp(2), 0, 0)
    })
    head.addView(titles, LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(smallButton("Reset") { resetThemeValues(); applyThemeChange() })
    head.addView(iconAction("×", fg(), false, "Close theme studio") { closeThemeStudio() })
    surface.addView(head, LinearLayout.LayoutParams(-1, -2))
    surface.addView(divider(), LinearLayout.LayoutParams(-1, dp(1)))

    val scroll = ScrollView(this).apply { isFillViewport = false; clipToPadding = false }
    studioScroll = scroll
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(19), dp(16), dp(19), dp(34))
    }

    // Live preview: shows as many real cards as "cards per row" plus sample controls.
    val previewBox = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(12), dp(12), dp(14))
        background = rounded(bg(), blend(lineColor(), primary(), 0.30f), 18)
    }
    val previewRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
    organismsOf(knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("ORG")), homeSpan(), 0).orEmpty()).forEachIndexed { i, o ->
        previewRow.addView(organismCard(o), LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) marginStart = dp(8) })
    }
    previewBox.addView(previewRow, LinearLayout.LayoutParams(-1, -2))
    val samples = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, 0) }
    samples.addView(primaryButton("Primary") {}.apply { layoutParams = LinearLayout.LayoutParams(-2, dp(42)) })
    samples.addView(smallButton("Secondary") {}.apply { layoutParams = LinearLayout.LayoutParams(-2, dp(38)).apply { marginStart = dp(8) } })
    samples.addView(categoryChip("Chip", true) {}.apply { layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(8) } })
    previewBox.addView(samples, LinearLayout.LayoutParams(-1, -2))
    val blocker = BlockTouchFrame(this).apply { addView(previewBox, FrameLayout.LayoutParams(-1, -2)) }
    body.addView(blocker, LinearLayout.LayoutParams(-1, -2))

    // Palette
    body.addView(studioHeading("Palette", "Choose a base palette, then fine-tune individual colours below."))
    body.addView(segmented(listOf("☀  Light", "☾  Dark"), if (dark) 1 else 0) { i ->
        dark = i == 1
        getPreferences(0).edit().putBoolean("dark", dark).apply()
        applyThemeChange()
    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    presets.chunked(3).forEach { chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
        chunk.forEachIndexed { i, preset ->
            row.addView(paletteChip(preset), LinearLayout.LayoutParams(0, -2, 1f).apply {
                if (i > 0) marginStart = dp(8)
                bottomMargin = dp(8)
            })
        }
        for (k in chunk.size until 3) row.addView(View(this@showThemeStudio), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(8) })
        body.addView(row, LinearLayout.LayoutParams(-1, -2))
    }

    // Colours
    body.addView(studioHeading("Colours", "Tap a colour to adjust hue, saturation and brightness, or type a hex value. Edits apply to the current ${if (dark) "dark" else "light"} mode."))
    listOf("primary" to "Accent", "accent" to "Highlight", "bg" to "Background", "card" to "Cards", "fg" to "Text").forEach { (role, label) ->
        body.addView(colorRoleRow(role, label), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    // Shape
    body.addView(studioHeading("Shape", "Corner radius for containers and controls, and outline weight."))
    val shapeIndex = when {
        containerCorner == 0 && buttonCorner == 0 -> 0
        containerCorner == 50 && buttonCorner == 50 -> 1
        containerCorner == 80 && buttonCorner == 70 -> 2
        containerCorner == 70 && buttonCorner == 100 -> 3
        else -> -1
    }
    body.addView(segmented(listOf("Sharp", "Classic", "Soft", "Pill"), shapeIndex) { i ->
        val (c, b) = listOf(0 to 0, 50 to 50, 80 to 70, 70 to 100)[i]
        containerCorner = c; buttonCorner = b
        applyThemeChange()
    })
    body.addView(sliderRow("Containers & cards", 0, 100, containerCorner, { "$it%" }, {}, { containerCorner = it; applyThemeChange() }))
    body.addView(sliderRow("Buttons & chips", 0, 100, buttonCorner, { "$it%" }, {}, { buttonCorner = it; applyThemeChange() }))
    body.addView(sliderRow("Outline weight", 0, 3, outlineDp, { if (it == 0) "None" else "${it}dp" }, {}, { outlineDp = it; applyThemeChange() }))

    // Size
    body.addView(studioHeading("Size", "Interface size scales text and spacing together so proportions stay balanced. Text size fine-tunes type, with spacing following at a lower rate."))
    body.addView(sliderRow("Interface size", 85, 125, uiScalePct, { "$it%" }, {}, { uiScalePct = it; applyThemeChange() }))
    body.addView(sliderRow("Text size", 90, 120, textAdjPct, { "$it%" }, {}, { textAdjPct = it; applyThemeChange() }))

    // Layout
    body.addView(studioHeading("Layout", "Type size stays the same as rows get denser; cards carry less text instead: 2 per row shows a short summary, 3 per row shows name and type only."))
    body.addView(labelled("Cards per row", segmented(listOf("Auto", "1", "2", "3"), cardsPerRow) { cardsPerRow = it; applyThemeChange() }))
    body.addView(labelled("Buttons per row  (menu actions & category chips)", segmented(listOf("Auto", "1", "2", "3", "4"), buttonsPerRow) { buttonsPerRow = it; applyThemeChange() }))
    body.addView(labelled("Sections per row  (organism detail)", segmented(listOf("1", "2", "3"), containersPerRow - 1) { containersPerRow = it + 1; applyThemeChange() }))

    // Omni path tree (v51 vertical top-down tree)
    body.addView(studioHeading("Omni path tree", "Cell and line shape, line style and colours for the vertical mind map: root at the top, blocks down the spine, lanes beneath each block. Rounded and leaf corners follow the Containers & cards radius above."))
    body.addView(labelled("Cell shape", segmented(listOf("Leaf", "Rounded", "Pill", "Sharp", "Diamond"), treeCell.coerceIn(0, 4)) { treeCell = it; applyThemeChange() }))
    body.addView(labelled("Line shape", segmented(listOf("Orthogonal", "Curved", "Straight", "Soft"), treeLineShape.coerceIn(0, 3)) { treeLineShape = it; applyThemeChange() }))
    body.addView(labelled("Line style", segmented(listOf("Solid", "Dashed", "Dotted"), treeLineStyle) { treeLineStyle = it; applyThemeChange() }))
    body.addView(sliderRow("Line weight", 1, 4, treeLineDp, { "${it}dp" }, {}, { treeLineDp = it; applyThemeChange() }))
    body.addView(labelled("Step colours", segmented(listOf("By step", "Unified"), treeColorMode) { treeColorMode = it; applyThemeChange() }))
    if (treeColorMode == 1) {
        body.addView(colorRoleRow("t_uni", "Tree colour"), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    } else {
        MT_KINDS.forEach { (k, label) ->
            body.addView(colorRoleRow("t_$k", label), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
    }
    body.addView(labelled("Line colour", segmented(listOf("Match step", "Custom"), treeLineMode) { treeLineMode = it; applyThemeChange() }))
    if (treeLineMode == 1) body.addView(colorRoleRow("t_line", "Line colour"), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })

    scroll.addView(body, ViewGroup.LayoutParams(-1, -2))
    surface.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
    themeOverlay = presentContentOverlay(surface, 640, 92) { closeThemeStudio() }
}

internal fun MainActivity.studioHeading(title: String, hint: String? = null): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(0, dp(26), 0, dp(12))
    addView(eyebrow(title.uppercase(Locale.US)))
    if (hint != null) addView(TextView(this@studioHeading).apply {
        text = hint
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, dp(5), 0, 0)
    })
}

internal fun MainActivity.labelled(label: String, content: View): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(0, dp(10), 0, dp(5))
    addView(TextView(this@labelled).apply {
        text = label
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(6))
    })
    addView(content)
}

internal fun MainActivity.segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(4), dp(4), dp(4), dp(4))
        background = roundedBtn(surfaceSoft(), blend(lineColor(), primary(), 0.25f), 14)
    }
    options.forEachIndexed { i, label ->
        val active = i == selected
        row.addView(TextView(this).apply {
            text = label
            textSize = ts(TypeScale.SP_LABEL)
            gravity = Gravity.CENTER
            setTypeface(typeface, if (active) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(if (active) onPrimary() else muted())
            minHeight = dp(40)
            setPadding(dp(5), dp(10), dp(5), dp(10))
            if (active) background = roundedBtn(primary(), Color.TRANSPARENT, 11)
            isClickable = true
            setOnClickListener { onSelect(i) }
        }, LinearLayout.LayoutParams(0, -2, 1f))
    }
    return row
}

internal fun MainActivity.sliderRow(
    label: String, lo: Int, hi: Int, value: Int,
    fmt: (Int) -> String, onLive: (Int) -> Unit, onCommit: (Int) -> Unit
): View {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, dp(3)) }
    val head = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    val valueView = TextView(this).apply {
        text = fmt(value)
        textSize = ts(TypeScale.SP_BODY_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
    }
    head.addView(TextView(this).apply { text = label; textSize = ts(TypeScale.SP_BODY_SM); setTextColor(fg()) }, LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(valueView)
    box.addView(head)
    val seek = SeekBar(this).apply {
        this.max = hi - lo
        progress = value - lo
        progressTintList = ColorStateList.valueOf(primary())
        thumbTintList = ColorStateList.valueOf(primary())
        progressBackgroundTintList = ColorStateList.valueOf(lineColor())
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                valueView.text = fmt(p + lo)
                if (fromUser) onLive(p + lo)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) = Unit
            override fun onStopTrackingTouch(sb: SeekBar?) { onCommit((sb?.progress ?: 0) + lo) }
        })
    }
    box.addView(seek, LinearLayout.LayoutParams(-1, -2))
    return box
}

internal fun MainActivity.paletteChip(preset: Preset): View {
    val selected = palette == preset.id && colorOverrides.isEmpty()
    val sample = if (dark) preset.dark else preset.light
    return LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(11), dp(11), dp(11), dp(11))
        background = rounded(sample.bg, if (selected) primary() else lineColor(), 14, if (selected) 2 else 1)
        elevation = if (selected) dp(3).toFloat() else dp(1).toFloat()
        isClickable = true
        setOnClickListener { palette = preset.id; colorOverrides.clear(); applyThemeChange() }
        val dots = LinearLayout(this@paletteChip).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(sample.primary, sample.accent, sample.card, sample.fg).forEachIndexed { i, col ->
            dots.addView(View(this@paletteChip).apply {
                background = GradientDrawable().apply {
                    setShape(GradientDrawable.OVAL)
                    setColor(col)
                    setStroke(dp(1), Color.argb(70, 128, 128, 128))
                }
            }, LinearLayout.LayoutParams(dp(17), dp(17)).apply { if (i > 0) marginStart = dp(4) })
        }
        addView(dots)
        addView(TextView(this@paletteChip).apply {
            text = preset.name
            textSize = ts(TypeScale.SP_CAPTION)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(sample.fg)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(0, dp(9), 0, 0)
        })
    }
}

internal fun MainActivity.roleColor(role: String): Int = when (role) {
    "primary" -> cp.primary
    "accent" -> cp.accent
    "bg" -> cp.bg
    "card" -> cp.card
    else -> if (role.startsWith("t_")) (colorOverrides[overrideKey(role)] ?: treeRoleDefault(role)) else cp.fg
}

internal fun MainActivity.overrideKey(role: String): String = (if (dark) "dark." else "light.") + role

internal fun MainActivity.hexOf(c: Int): String = String.format("#%06X", 0xFFFFFF and c)

internal fun MainActivity.parseHex(text: String): Int? {
    var t = text.trim()
    if (!t.startsWith("#")) t = "#$t"
    return try { Color.parseColor(t) } catch (e: IllegalArgumentException) { null }
}

internal fun MainActivity.colorRoleRow(role: String, label: String): View {
    val current = roleColor(role)
    val expanded = expandedRole == role
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = rounded(surfaceSoft(), Color.TRANSPARENT, 12)
    }
    val swatch = View(this).apply {
        background = GradientDrawable().apply {
            setShape(GradientDrawable.OVAL)
            setColor(current)
            setStroke(dp(2), lineColor())
        }
    }
    val hexView = TextView(this).apply { text = hexOf(current); textSize = ts(TypeScale.SP_LABEL); setTextColor(muted()) }
    val head = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        setOnClickListener { expandedRole = if (expanded) null else role; refreshStudio() }
    }
    head.addView(swatch, LinearLayout.LayoutParams(dp(26), dp(26)))
    head.addView(TextView(this).apply {
        text = label
        textSize = ts(TypeScale.SP_BODY_MD)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(dp(12), 0, 0, 0)
    }, LinearLayout.LayoutParams(0, -2, 1f))
    head.addView(hexView)
    head.addView(TextView(this).apply {
        text = if (expanded) "⌃" else "⌄"
        textSize = ts(TypeScale.SP_BODY_LG)
        setTextColor(muted())
        setPadding(dp(10), 0, 0, 0)
    })
    box.addView(head, LinearLayout.LayoutParams(-1, -2))

    if (expanded) {
        val hsv = FloatArray(3)
        Color.colorToHSV(current, hsv)
        fun live() {
            val col = Color.HSVToColor(hsv)
            (swatch.background as? GradientDrawable)?.setColor(col)
            hexView.text = hexOf(col)
        }
        fun commit() {
            colorOverrides[overrideKey(role)] = Color.HSVToColor(hsv)
            applyThemeChange()
        }
        box.addView(sliderRow("Hue", 0, 360, hsv[0].toInt(), { "$it°" }, { hsv[0] = it.toFloat(); live() }, { hsv[0] = it.toFloat(); commit() }))
        box.addView(sliderRow("Saturation", 0, 100, (hsv[1] * 100).toInt(), { "$it%" }, { hsv[1] = it / 100f; live() }, { hsv[1] = it / 100f; commit() }))
        box.addView(sliderRow("Brightness", 0, 100, (hsv[2] * 100).toInt(), { "$it%" }, { hsv[2] = it / 100f; live() }, { hsv[2] = it / 100f; commit() }))

        val hexRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(12), 0, 0) }
        val input = EditText(this).apply {
            setText(hexOf(current))
            setSingleLine(true)
            textSize = ts(TypeScale.SP_BODY_MD)
            setTextColor(fg())
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            filters = arrayOf<android.text.InputFilter>(android.text.InputFilter.LengthFilter(7))
            background = roundedBtn(cardBg(), lineColor(), 12)
            setPadding(dp(14), 0, dp(14), 0)
        }
        hexRow.addView(input, LinearLayout.LayoutParams(0, dp(48), 1f))
        hexRow.addView(smallButton("Apply") {
            val parsed = parseHex(input.text.toString())
            if (parsed == null) toast("Use a hex colour such as #0D9488")
            else { colorOverrides[overrideKey(role)] = parsed; applyThemeChange() }
        }.apply { layoutParams = LinearLayout.LayoutParams(-2, dp(48)).apply { marginStart = dp(8) } })
        hexRow.addView(smallButton("Default") {
            colorOverrides.remove(overrideKey(role))
            applyThemeChange()
        }.apply { layoutParams = LinearLayout.LayoutParams(-2, dp(48)).apply { marginStart = dp(6) } })
        box.addView(hexRow, LinearLayout.LayoutParams(-1, -2))
    }
    return box
}
