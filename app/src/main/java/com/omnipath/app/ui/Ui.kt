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
import android.view.ViewConfiguration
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
import androidx.recyclerview.widget.LinearSmoothScroller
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
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

// View factories, shapes, colours and size helpers shared by every screen.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.eyebrow(text: String): TextView = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.14f
    setTextColor(primary())
    maxLines = 1
    ellipsize = android.text.TextUtils.TruncateAt.END
}

internal fun MainActivity.line(): Int = lineColor()

internal fun MainActivity.richTextView(value: Any?, size: Float): TextView = TextView(this).apply {
    text = renderRich(value)
    textSize = ts(size)
    setTextColor(if (value == null) muted() else fg())
    setLineSpacing(0f, 1.5f)
}

internal fun MainActivity.stripHtml(s: String): String = Html.fromHtml(s.replace(Regex("(?is)<script.*?</script>|<style.*?</style>"), ""), Html.FROM_HTML_MODE_LEGACY).toString()

internal fun MainActivity.responsiveHeroSize(): Float {
    return if (resources.configuration.screenWidthDp >= 720) TypeScale.SP_HERO_LG else if (resources.configuration.screenWidthDp >= 480) TypeScale.SP_HERO_MD else TypeScale.SP_HERO_SM
}

internal fun MainActivity.categoryLabelView(text: String): TextView = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    letterSpacing = 0.09f
    setTextColor(muted())
    setPadding(0, 0, 0, dp(7))
}

internal fun MainActivity.categoryChip(text: String, selected: Boolean, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    isSelected = selected
    contentDescription = if (selected) "$text, selected" else text
    textSize = ts(TypeScale.SP_LABEL_LG)
    setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
    setTextColor(if (selected) catAccent() else fg())
    gravity = Gravity.CENTER
    minHeight = dp(38)
    setPadding(dp(14), dp(7), dp(14), dp(7))
    background = roundedBtn(if (selected) blend(surfaceSoft(), catAccent(), 0.12f) else cardBg(), if (selected) catAccent() else lineColor(), 99, if (selected) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
}

internal fun MainActivity.filterTypeButton(text: String, selected: Boolean, action: () -> Unit): View = TextView(this).apply {
    this.text = text + "  ›"
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
    setTextColor(if (selected) catAccent() else fg())
    gravity = Gravity.CENTER
    minimumHeight = dp(37)
    setPadding(dp(11), dp(6), dp(11), dp(6))
    background = roundedBtn(if (selected) blend(surfaceSoft(), catAccent(), 0.12f) else cardBg(), if (selected) catAccent() else lineColor(), 11, if (selected) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
}

internal fun MainActivity.filterOptionButton(text: String, count: Int, selected: Boolean, action: () -> Unit): View = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    minimumHeight = dp(37)
    setPadding(dp(11), dp(7), dp(11), dp(7))
    background = rounded(if (selected) blend(surfaceSoft(), catAccent(), 0.10f) else cardBg(), if (selected) catAccent() else lineColor(), 10, if (selected) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
    addView(TextView(this@filterOptionButton).apply { this.text = text; textSize = ts(TypeScale.SP_CAPTION_LG); setTextColor(if (selected) catAccent() else fg()); setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL); maxLines = 2 })
    addView(TextView(this@filterOptionButton).apply { this.text = count.toString(); textSize = ts(TypeScale.SP_NANO_LG); setTypeface(typeface, Typeface.BOLD); setTextColor(if (selected) catAccent() else muted()); setPadding(dp(7), 0, 0, 0) })
    layoutParams = ViewGroup.MarginLayoutParams(-2, -2)
}

internal fun MainActivity.activeFilter(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = "$text ×"
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(onColor(catAccent()))
    gravity = Gravity.CENTER
    setPadding(dp(12), dp(7), dp(12), dp(7))
    background = roundedBtn(catAccent(), catAccent(), 99)
    isClickable = true
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(-2, dp(34)).apply { marginEnd = dp(6) }
}

internal fun MainActivity.badge(text: String, mutedBadge: Boolean): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_NANO_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(if (mutedBadge) muted() else primary())
    gravity = Gravity.CENTER
    setPadding(dp(10), 0, dp(10), 0)
    background = roundedBtn(if (mutedBadge) surfaceSoft() else blend(surfaceSoft(), primary(), 0.10f), if (mutedBadge) lineColor() else blend(lineColor(), primary(), 0.45f), 99)
    layoutParams = LinearLayout.LayoutParams(-2, dp(30))
}

internal fun MainActivity.tag(text: String): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_NANO_LG)
    setTextColor(muted())
    gravity = Gravity.CENTER
    setPadding(dp(10), dp(5), dp(10), dp(5))
    background = roundedBtn(surfaceSoft(), Color.TRANSPARENT, 8)
    layoutParams = LinearLayout.LayoutParams(-2, dp(29)).apply { marginEnd = dp(6) }
}

internal fun MainActivity.smallButton(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(fg())
    gravity = Gravity.CENTER
    minHeight = dp(38)
    setPadding(dp(13), dp(7), dp(13), dp(7))
    background = roundedBtn(cardBg(), lineColor(), 11)
    foreground = selectableOverlay()
    isClickable = true
    isFocusable = true
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(-2, dp(38)).apply { marginEnd = dp(7) }
}

internal fun MainActivity.detailAction(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(fg())
    gravity = Gravity.CENTER
    minHeight = dp(38)
    setPadding(dp(12), dp(7), dp(12), dp(7))
    background = roundedBtn(surfaceSoft(), blend(lineColor(), primary(), 0.28f), 11)
    foreground = selectableOverlay()
    isClickable = true
    isFocusable = true
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(-2, dp(38)).apply { marginEnd = dp(6) }
}

internal fun MainActivity.primaryButton(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_LABEL)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(onPrimary())
    gravity = Gravity.CENTER
    minHeight = dp(42)
    setPadding(dp(17), dp(8), dp(17), dp(8))
    background = roundedBtn(primary(), primary(), 14)
    elevation = dp(3).toFloat()
    isClickable = true
    isFocusable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(-2, dp(42)).apply { marginStart = dp(5) }
}

internal fun MainActivity.textButton(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(primary())
    gravity = Gravity.CENTER
    minHeight = dp(38)
    setPadding(dp(10), dp(8), dp(10), dp(8))
    background = roundedBtn(Color.TRANSPARENT, Color.TRANSPARENT, 10)
    foreground = selectableOverlay()
    isClickable = true
    isFocusable = true
    setOnClickListener { action() }
}

internal fun MainActivity.iconAction(text: String, color: Int, active: Boolean = false, desc: String? = null, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(if (text.length > 1) TypeScale.SP_LABEL else TypeScale.SP_ITEM)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(color)
    gravity = Gravity.CENTER
    background = roundedBtn(if (active) blend(surfaceSoft(), primary(), 0.12f) else cardBg(), if (active) primary() else lineColor(), 11, if (active) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    if (desc != null) contentDescription = desc   // symbol-only buttons must be named for screen readers
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
}

internal fun MainActivity.selectedChip(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = "$text ×"
    textSize = ts(TypeScale.SP_CAPTION)
    setTextColor(primary())
    setTypeface(typeface, Typeface.BOLD)
    gravity = Gravity.CENTER
    setPadding(dp(12), dp(7), dp(12), dp(7))
    background = roundedBtn(blend(surfaceSoft(), primary(), 0.10f), primary(), 99)
    setOnClickListener { action() }
    layoutParams = LinearLayout.LayoutParams(-2, dp(34)).apply { marginEnd = dp(6); bottomMargin = dp(6) }
}

internal fun MainActivity.comparePickerRow(o: JSONObject, selected: Boolean, action: () -> Unit): View = LinearLayout(this).apply {
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(14), dp(11), dp(14), dp(11))
    background = rounded(if (selected) blend(surfaceSoft(), primary(), 0.10f) else cardBg(), if (selected) primary() else lineColor(), 14, if (selected) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
    val copy = LinearLayout(this@comparePickerRow).apply { orientation = LinearLayout.VERTICAL }
    copy.addView(TextView(this@comparePickerRow).apply { text = o.optString("name"); textSize = ts(TypeScale.SP_BODY_SM); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()) })
    copy.addView(TextView(this@comparePickerRow).apply { text = "${typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType"))} · ${categoryLabel(o.optString("category"))}"; textSize = ts(TypeScale.SP_CAPTION); setTextColor(muted()); setPadding(0, dp(3), 0, 0) })
    addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    addView(TextView(this@comparePickerRow).apply { text = if (selected) "✓" else "+"; textSize = ts(TypeScale.SP_BODY_LG); setTypeface(typeface, Typeface.BOLD); setTextColor(primary()); gravity = Gravity.CENTER })
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
}

internal fun MainActivity.compareEntityRow(r: KnowledgeDb.Row, selected: Boolean, action: () -> Unit): View = LinearLayout(this).apply {
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(14), dp(11), dp(14), dp(11))
    background = rounded(if (selected) blend(surfaceSoft(), typeColor(r.type), 0.10f) else cardBg(), if (selected) typeColor(r.type) else lineColor(), 14, if (selected) 2 else 1)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
    val copy = LinearLayout(this@compareEntityRow).apply { orientation = LinearLayout.VERTICAL }
    copy.addView(TextView(this@compareEntityRow).apply { text = r.name; textSize = ts(TypeScale.SP_BODY_SM); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()) })
    val sub = if (r.type == "CON" && r.system.isNotEmpty()) systemName(r.system) else r.subtitle.substringBefore(" — ")
    copy.addView(TextView(this@compareEntityRow).apply { text = sub.ifBlank { typeLabel(r.type) }; textSize = ts(TypeScale.SP_CAPTION); setTextColor(muted()); setPadding(0, dp(3), 0, 0) })
    addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    addView(TextView(this@compareEntityRow).apply { text = if (selected) "✓" else "+"; textSize = ts(TypeScale.SP_BODY_LG); setTypeface(typeface, Typeface.BOLD); setTextColor(typeColor(r.type)); gravity = Gravity.CENTER })
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
}

internal fun MainActivity.tableCell(text: String, width: Int, header: Boolean): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_LABEL_LG)
    setTypeface(typeface, if (header) Typeface.BOLD else Typeface.NORMAL)
    setTextColor(fg())
    setLineSpacing(0f, 1.18f)
    setPadding(dp(12), dp(11), dp(12), dp(11))
    background = rounded(if (header) blend(surfaceSoft(), primary(), 0.08f) else cardBg(), lineColor(), 0)
    layoutParams = LinearLayout.LayoutParams(dp(width), -2)
}

internal fun MainActivity.emptyCard(title: String, subtitle: String): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
    setPadding(dp(26), dp(38), dp(26), dp(38))
    background = dashedRounded(blend(lineColor(), primary(), 0.35f), 20)
    addView(TextView(this@emptyCard).apply { text = "◇"; textSize = ts(TypeScale.SP_HEAD_SM); setTextColor(primary()); gravity = Gravity.CENTER })
    addView(TextView(this@emptyCard).apply { text = title; textSize = ts(TypeScale.SP_UI); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()); gravity = Gravity.CENTER; setPadding(0, dp(8), 0, 0) })
    addView(TextView(this@emptyCard).apply { text = subtitle; textSize = ts(TypeScale.SP_LABEL_LG); setTextColor(muted()); gravity = Gravity.CENTER; setLineSpacing(0f, 1.2f); setPadding(0, dp(7), 0, 0) })
}

internal fun MainActivity.noTags(text: String): View = TextView(this).apply { this.text = text; textSize = ts(TypeScale.SP_CAPTION_LG); setTextColor(muted()); setLineSpacing(0f, 1.18f); setPadding(dp(2), dp(8), dp(2), dp(8)) }

internal fun MainActivity.wrapRow(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    setHorizontalGravity(Gravity.START)
    setVerticalGravity(Gravity.CENTER_VERTICAL)
}

internal fun MainActivity.horizontalScroll(child: View): HorizontalScrollView = HorizontalScrollView(this).apply {
    isHorizontalScrollBarEnabled = false
    overScrollMode = View.OVER_SCROLL_NEVER
    addView(child, ViewGroup.LayoutParams(-2, -2))
}

internal fun MainActivity.divider(): View = View(this).apply { setBackgroundColor(lineColor()) }

internal fun MainActivity.pill(text: String, action: () -> Unit): View = TextView(this).apply {
    this.text = text
    textSize = ts(TypeScale.SP_CAPTION_LG)
    setTypeface(typeface, Typeface.BOLD)
    setTextColor(fg())
    gravity = Gravity.CENTER
    minHeight = dp(37)
    setPadding(dp(13), dp(7), dp(13), dp(7))
    background = roundedBtn(cardBg(), lineColor(), 99)
    isClickable = true
    foreground = selectableOverlay()
    setOnClickListener { action() }
}

internal fun MainActivity.transparentBackground(): GradientDrawable = GradientDrawable().apply { setColor(Color.TRANSPARENT) }

internal fun MainActivity.rounded(fill: Int, stroke: Int, radius: Int): GradientDrawable = rounded(fill, stroke, radius, 1)

internal fun MainActivity.rounded(fill: Int, stroke: Int, radius: Int, strokeWidthDp: Int): GradientDrawable =
    shape(fill, stroke, radius, strokeWidthDp, containerCorner)

internal fun MainActivity.roundedBtn(fill: Int, stroke: Int, radius: Int, strokeWidthDp: Int = 1): GradientDrawable =
    shape(fill, stroke, radius, strokeWidthDp, buttonCorner)

internal fun MainActivity.shape(fill: Int, stroke: Int, radius: Int, strokeWidthDp: Int, cornerPct: Int): GradientDrawable = GradientDrawable().apply {
    setColor(fill)
    val w = if (strokeWidthDp <= 1) outlineDp else outlineDp + (strokeWidthDp - 1)
    if (stroke != Color.TRANSPARENT && w > 0) setStroke(dp(w), stroke)
    cornerRadius = cornerPx(radius, cornerPct)
}

// 50% = the original look, 0% = square, 100% = double radius (pill-shaped controls reach a full pill).
internal fun MainActivity.cornerPx(radius: Int, pct: Int): Float {
    val f = pct / 50f
    val r = if (radius >= 50) (if (f >= 1f) 99f else 99f * f * f * f) else radius * f
    return dp(r.toInt().coerceAtLeast(0)).toFloat()
}

internal fun MainActivity.roundedBackground(fill: Int, stroke: Int, radius: Int): GradientDrawable = rounded(fill, stroke, radius)

internal fun MainActivity.shadowedRounded(fill: Int, stroke: Int, radius: Int, elevation: Int): GradientDrawable = rounded(fill, stroke, radius)

internal fun MainActivity.dashedRounded(stroke: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
    setColor(blend(cardBg(), bg(), 0.35f))
    setStroke(dp(max(1, outlineDp)), stroke, dp(6).toFloat(), dp(5).toFloat())
    cornerRadius = cornerPx(radius, containerCorner)
}

internal fun MainActivity.selectableOverlay(): StateListDrawable = StateListDrawable().apply {
    addState(intArrayOf(android.R.attr.state_pressed), rounded(Color.argb(if (dark) 42 else 26, Color.red(primary()), Color.green(primary()), Color.blue(primary())), Color.TRANSPARENT, 11))
    addState(intArrayOf(), transparentBackground())
}

internal fun MainActivity.textDrawable(text: String, color: Int, size: Float) = object : android.graphics.drawable.Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; textSize = dp(size.toInt()).toFloat(); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
    override fun draw(canvas: Canvas) { val y = bounds.exactCenterY() - (paint.ascent() + paint.descent()) / 2f; canvas.drawText(text, bounds.exactCenterX(), y, paint) }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) { paint.colorFilter = colorFilter }
    override fun getOpacity(): Int = android.graphics.PixelFormat.TRANSLUCENT
    override fun getIntrinsicWidth(): Int = dp(32)
    override fun getIntrinsicHeight(): Int = dp(32)
}

/**
 * Displays custom detail/comparison content inside the already-measured Activity root.
 * Using an in-activity overlay avoids device-specific floating Dialog measurement failures
 * while preserving modal dimming, outside-tap dismissal, and an explicitly bounded card.
 */
internal fun MainActivity.presentContentOverlay(
    content: View,
    maxWidthDp: Int,
    heightPercent: Int,
    onDismiss: () -> Unit
): FrameLayout {
    val metrics = resources.displayMetrics
    val availableWidth = (root.width.takeIf { it > 0 } ?: metrics.widthPixels)
    val availableHeight = (root.height.takeIf { it > 0 } ?: metrics.heightPixels)
    val width = min(dp(maxWidthDp), max(dp(280), availableWidth - dp(20)))
    val height = min(
        availableHeight,
        max(dp(320), (availableHeight * (heightPercent / 100f)).toInt())
    )

    val overlay = FrameLayout(this).apply {
        setBackgroundColor(Color.argb(if (dark) 198 else 154, 0, 0, 0))
        isClickable = true
        isFocusable = true
        contentDescription = "Modal content. Tap outside to close."
        setOnClickListener { onDismiss() }
    }
    content.isClickable = true
    content.isFocusable = true
    content.setOnClickListener { /* Consume taps on empty card space. */ }
    overlay.addView(content, FrameLayout.LayoutParams(width, height, Gravity.CENTER))
    root.addView(overlay, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    ))
    overlay.bringToFront()
    return overlay
}

internal fun MainActivity.sizeDialog(dialog: Dialog, maxWidthDp: Int, heightPercent: Int) {
    val window = dialog.window ?: return
    val metrics = resources.displayMetrics
    val width = min(dp(maxWidthDp), metrics.widthPixels - dp(20))
    val height = (metrics.heightPixels * (heightPercent / 100f)).toInt()
    window.setLayout(max(width, dp(280)), max(height, dp(420)))
    window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
    window.attributes = window.attributes.apply { dimAmount = if (dark) 0.72f else 0.60f; gravity = Gravity.CENTER }
}

internal fun MainActivity.applySystemBars() {
    window.statusBarColor = bg()
    window.navigationBarColor = bg()
    WindowInsetsControllerCompat(window, main).apply {
        isAppearanceLightStatusBars = lum(bg()) > 0.5f
        isAppearanceLightNavigationBars = lum(bg()) > 0.5f
    }
}

internal fun MainActivity.hideKeyboard() {
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow((currentFocus ?: root).windowToken, 0)
}

internal fun MainActivity.toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

internal fun MainActivity.bg(): Int = cp.bg
internal fun MainActivity.cardBg(): Int = cp.card
internal fun MainActivity.surfaceSoft(): Int = blend(cp.card, cp.primary, if (dark) 0.18f else 0.10f)
internal fun MainActivity.fg(): Int = cp.fg
internal fun MainActivity.muted(): Int = blend(cp.fg, cp.bg, 0.28f)
internal fun MainActivity.primary(): Int = cp.primary
internal fun MainActivity.accent(): Int = cp.accent

/**
 * Text-selection highlight: the theme's Highlight role (the palette accent, labelled
 * "Highlight" in the theme studio), so selection follows the chosen theme instead of the
 * single system grey. Applied by the text-field factories and selectable result text.
 */
internal fun MainActivity.highlight(): Int = accent()
internal fun MainActivity.lineColor(): Int = blend(cp.bg, cp.fg, 0.18f)
internal fun MainActivity.toolbarBg(): Int = blend(cp.bg, cp.card, 0.68f)
internal fun MainActivity.onPrimaryAlt(): Int = Color.rgb(15, 23, 22)
internal fun MainActivity.onPrimary(): Int = if (lum(cp.primary) > 0.6f) onPrimaryAlt() else Color.WHITE
internal fun MainActivity.typeOrgColor(): Int = if (dark) Color.rgb(255, 150, 118) else Color.rgb(196, 66, 36)
internal fun MainActivity.typeDrgColor(): Int = if (dark) Color.rgb(182, 164, 255) else Color.rgb(92, 60, 208)
internal fun MainActivity.typeClsColor(): Int = if (dark) Color.rgb(122, 214, 192) else Color.rgb(14, 116, 104)
internal fun MainActivity.dottedColor(): Int = if (dark) Color.rgb(240, 192, 96) else Color.rgb(150, 96, 10)
internal fun MainActivity.warningColor(): Int = if (dark) Color.rgb(255, 190, 82) else Color.rgb(190, 112, 12)
internal fun MainActivity.compareBlueColor(): Int = if (dark) Color.rgb(110, 184, 255) else Color.rgb(35, 105, 190)
internal fun MainActivity.comparePinkColor(): Int = if (dark) Color.rgb(255, 138, 188) else Color.rgb(190, 45, 105)
internal fun MainActivity.severityColor(severity: String): Int = when (severity) {
    "Life-threatening" -> if (dark) Color.rgb(255, 100, 100) else Color.rgb(200, 48, 48)
    "Severe" -> if (dark) Color.rgb(255, 170, 80) else Color.rgb(214, 110, 28)
    "Moderate" -> if (dark) Color.rgb(255, 215, 80) else Color.rgb(150, 108, 8)
    else -> if (dark) Color.rgb(80, 210, 130) else Color.rgb(35, 125, 78)
}
internal fun MainActivity.lum(c: Int): Float = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f
internal fun MainActivity.blend(a: Int, b: Int, t: Float): Int = Color.rgb(
    (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt().coerceIn(0, 255),
    (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt().coerceIn(0, 255),
    (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt().coerceIn(0, 255)
)

// One scale drives both text and structure so their ratio is preserved:
// text = interface size x text adjustment, spacing = interface size x 60% of the text adjustment.
internal fun MainActivity.dpScale(): Float = (uiScalePct / 100f) * (1f + (textAdjPct / 100f - 1f) * 0.6f)
internal fun MainActivity.ts(v: Float): Float = v * (uiScalePct / 100f) * (textAdjPct / 100f)
internal fun MainActivity.dp(value: Int): Int = (value * resources.displayMetrics.density * dpScale()).toInt()

// ═══════════════════════════ Theme engine & studio ═══════════════════════════

/** Buttons-per-row: equal-width grid when set, otherwise the original horizontally scrolling row. */
internal fun MainActivity.chipFlow(chips: List<View>): View {
    if (buttonsPerRow > 0) return chipGrid(chips, buttonsPerRow)
    val flow = wrapRow()
    chips.forEach { flow.addView(it, LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) }) }
    return horizontalScroll(flow)
}

internal fun MainActivity.chipGrid(chips: List<View>, perRow: Int): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    chips.chunked(perRow).forEach { chunk ->
        val row = LinearLayout(this@chipGrid).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
        chunk.forEachIndexed { i, chip ->
            (chip as? TextView)?.let { tv -> tv.maxLines = 2; tv.ellipsize = android.text.TextUtils.TruncateAt.END }
            row.addView(chip, LinearLayout.LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(8) })
        }
        for (k in chunk.size until perRow) row.addView(View(this@chipGrid), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(8) })
        addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }
}

/** Sections-per-row for the organism detail screen: regroups the cards added after [start]. */
internal fun MainActivity.arrangeSections(body: LinearLayout, start: Int, perRow: Int) {
    val cards = (start until body.childCount).map { body.getChildAt(it) }
    body.removeViews(start, body.childCount - start)
    cards.chunked(perRow).forEach { chunk ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; isBaselineAligned = false }
        chunk.forEachIndexed { i, card ->
            row.addView(card, LinearLayout.LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(10) })
        }
        for (k in chunk.size until perRow) row.addView(View(this@arrangeSections), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(10) })
        body.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    }
}

// ═══════════════════════════ Omni path icon & button ═══════════════════════════

/**
 * The Omni path glyph, drawn with Canvas instead of a font character: a **trident facing down** — a
 * shaft with a pommel circle on top, a rounded crossbar, and three tines pointing down, every tine
 * ending in its own circle. The outer tines lean gently inward along quadratic curves, so the mark
 * carries no square corners anywhere. Drawing it keeps the shape identical on every device and
 * theme; the colour follows the current tint at invalidate time.
 */
internal class TreeNetworkIconView(context: Context) : View(context) {
    var tint: Int = Color.BLACK
        set(value) { field = value; invalidate() }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val s = min(w, h)
        stroke.color = tint
        fill.color = tint
        stroke.strokeWidth = s * 0.085f
        // Vertical skeleton: pommel, shaft, crossbar, tine tips, tip circles.
        val pommelY = h * 0.115f
        val barY = h * 0.53f
        val tipY = h * 0.80f
        val tipCircleY = h * 0.875f
        val leftX = w * 0.18f
        val midX = w * 0.50f
        val rightX = w * 0.82f
        val tipR = s * 0.082f
        val pommelR = s * 0.09f
        // Pommel circle and shaft down to the crossbar.
        canvas.drawCircle(midX, pommelY, pommelR, fill)
        canvas.drawLine(midX, pommelY + pommelR, midX, barY, stroke)
        // Crossbar.
        canvas.drawLine(leftX, barY, rightX, barY, stroke)
        // Three tines facing down; the outer ones curve inward (no square corners).
        val lean = s * 0.05f
        val ctrlY = barY + (tipY - barY) * 0.62f
        val left = android.graphics.Path()
        left.moveTo(leftX, barY)
        left.quadTo(leftX, ctrlY, leftX + lean, tipY)
        canvas.drawPath(left, stroke)
        val right = android.graphics.Path()
        right.moveTo(rightX, barY)
        right.quadTo(rightX, ctrlY, rightX - lean, tipY)
        canvas.drawPath(right, stroke)
        canvas.drawLine(midX, barY, midX, tipY, stroke)
        // A circle on every end of the trident.
        canvas.drawCircle(leftX + lean, tipCircleY, tipR, fill)
        canvas.drawCircle(midX, tipCircleY, tipR, fill)
        canvas.drawCircle(rightX - lean, tipCircleY, tipR, fill)
    }
}

/** The Omni path action button: the drawn trident glyph plus the "Omni path" label, styled
 *  like [primaryButton] (a filled pill) so it can drop into any primary-action slot. */
internal fun MainActivity.omniPathButton(action: () -> Unit): View = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    isClickable = true
    isFocusable = true
    foreground = selectableOverlay()
    background = roundedBtn(primary(), primary(), 14)
    elevation = dp(2).toFloat()
    setPadding(dp(15), dp(8), dp(16), dp(8))
    minimumHeight = dp(42)
    setOnClickListener { action() }
    contentDescription = "Omni path"
    addView(TreeNetworkIconView(this@omniPathButton).apply { tint = onPrimary() },
        LinearLayout.LayoutParams(dp(16), dp(16)))
    addView(TextView(this@omniPathButton).apply {
        text = "Omni path"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(onPrimary())
        setPadding(dp(8), 0, 0, 0)
    })
    layoutParams = LinearLayout.LayoutParams(-2, dp(42)).apply { marginStart = dp(5) }
}

// ═══════════════════════════ Fast-scroll rail ═══════════════════════════

/** Highest scroll offset of a [ScrollView] (content height minus viewport). */
private fun maxScrollOf(scroll: ScrollView): Int {
    val child = scroll.getChildAt(0) ?: return 0
    return max(0, child.height - scroll.height)
}

/**
 * The rail track: a hairline rail with a thumb at [progress] (0..1). One gesture model, two
 * behaviours (v33):
 *   • TAP anywhere on the track (no drag) — the page moves to that position with a quick,
 *     short animated glide ([onJump]); the thumb leads the eye, no hunting for buttons.
 *   • DRAG — the page follows the finger directly ([onScrub]); grabbing anywhere on the track
 *     starts the scrub, the full track is the touch target.
 * The thumb mirrors the real position both ways: scrolling the page by any means (fling,
 * anchor chips, links, a jump) moves the thumb too.
 */
internal class RailTrackView(context: Context) : View(context) {
    var trackColor: Int = Color.GRAY
    var thumbColor: Int = Color.BLACK
    var progress: Float = 0f
        set(value) { field = value.coerceIn(0f, 1f); invalidate() }
    var onScrub: ((Float) -> Unit)? = null
    var onJump: ((Float) -> Unit)? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var downY = 0f
    private var dragging = false
    private val touchSlopPx = ViewConfiguration.get(context).scaledTouchSlop

    private fun fractionAt(y: Float): Float {
        val h = height.toFloat()
        if (h <= 0f) return 0f
        val th = thumbHeight()
        return ((y - th / 2f) / (h - th)).coerceIn(0f, 1f)
    }

    private fun thumbHeight(): Float {
        val density = resources.displayMetrics.density
        return max(density * 36f, height * 0.11f)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val density = resources.displayMetrics.density
        val r = density * 2.5f
        paint.color = trackColor
        canvas.drawRoundRect(w / 2f - r, 0f, w / 2f + r, height.toFloat(), r, r, paint)
        paint.color = thumbColor
        val th = thumbHeight()
        val top = progress * (height - th)
        canvas.drawRoundRect(w / 2f - density * 4.5f, top, w / 2f + density * 4.5f, top + th, density * 4.5f, density * 4.5f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downY = event.y
                dragging = false
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragging && abs(event.y - downY) > touchSlopPx) dragging = true
                if (dragging) onScrub?.invoke(fractionAt(event.y))
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                // A tap (down, no drag) glides the page to the touched position with quick motion.
                if (!dragging && event.actionMasked == MotionEvent.ACTION_UP) onJump?.invoke(fractionAt(event.y))
                dragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}

/** The slim vertical container both fast-scroll rails put their track in. */
private fun MainActivity.railOf(track: View) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER_HORIZONTAL
    setPadding(dp(2), dp(6), dp(2), dp(6))
    addView(track)
}

/**
 * The right-hand fast-scroll rail for long pages (v33): one track, no end buttons — tap any
 * point to glide there with quick motion, or drag to scrub directly. Sync is two-way — the
 * thumb mirrors the page position however the page moved (fling, anchor chips, links, jumps).
 * Place it as a fixed-width column next to the [scroll]. The rail hides itself while the
 * content is shorter than the viewport.
 */
internal fun MainActivity.scrollRail(scroll: ScrollView): View {
    val track = RailTrackView(this).apply {
        trackColor = lineColor()
        thumbColor = blend(primary(), cardBg(), 0.18f)
        onScrub = { p ->
            scroll.scrollTo(0, (p * maxScrollOf(scroll)).toInt())
            progress = p
        }
        onJump = { p -> scroll.smoothScrollTo(0, (p * maxScrollOf(scroll)).toInt()) }
        layoutParams = LinearLayout.LayoutParams(dp(24), 0, 1f)
    }
    val rail = railOf(track)
    fun sync() {
        val scrollable = maxScrollOf(scroll) > 0
        rail.visibility = if (scrollable) View.VISIBLE else View.GONE
        if (scrollable) track.progress = scroll.scrollY.toFloat() / maxScrollOf(scroll)
    }
    scroll.setOnScrollChangeListener { _, _, _, _, _ -> sync() }
    scroll.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> sync() }
    scroll.post { sync() }
    return rail
}

/**
 * Fast-scroll rail for the home list (v33): the same one-track slider for a [RecyclerView].
 * Tap any point — the grid glides to that position with quick motion (a fast smooth scroller);
 * drag — the grid follows the finger directly. The thumb mirrors the scroll position however
 * the list moved. Hides itself when the list fits the viewport.
 */
internal fun MainActivity.scrollRail(recycler: RecyclerView): View {
    val track = RailTrackView(this).apply {
        trackColor = lineColor()
        thumbColor = blend(primary(), cardBg(), 0.18f)
        layoutParams = LinearLayout.LayoutParams(dp(24), 0, 1f)
    }
    val rail = railOf(track)

    fun maxItem(): Int = (recycler.adapter?.itemCount ?: 0) - 1

    fun smoothTo(position: Int) {
        val lm = recycler.layoutManager ?: return
        val scroller = object : LinearSmoothScroller(recycler.context) {
            // Quick motion: cover distance much faster than the default 25 ms/inch glide.
            override fun calculateSpeedPerPixel(displayMetrics: android.util.DisplayMetrics) = 12f
        }
        scroller.targetPosition = position.coerceIn(0, max(0, maxItem()))
        lm.startSmoothScroll(scroller)
    }

    track.onScrub = { p ->
        val last = maxItem()
        if (last > 0) {
            (recycler.layoutManager as? GridLayoutManager)
                ?.scrollToPositionWithOffset(Math.round(p * last), 0)
                ?: recycler.layoutManager?.scrollToPosition(Math.round(p * last))
            track.progress = p
        }
    }
    track.onJump = { p ->
        val last = maxItem()
        if (last > 0) smoothTo(Math.round(p * last))
    }
    fun sync() {
        val last = maxItem()
        val lm = recycler.layoutManager as? GridLayoutManager
        val scrollable = recycler.canScrollVertically(1) || recycler.canScrollVertically(-1)
        rail.visibility = if (scrollable) View.VISIBLE else View.GONE
        if (scrollable && lm != null) {
            val first = max(0, lm.findFirstCompletelyVisibleItemPosition())
            track.progress = if (last <= 0) 0f else first.toFloat() / last
        }
    }
    recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) { sync() }
    })
    recycler.post { sync() }
    return rail
}

// ═══════════════════════════ Knowledge graph UI ═══════════════════════════
// Entity pages (organisms, conditions, drugs, drug classes) with hot links, a back stack and a library browser.
// Data comes from assets/knowledge.db (see KnowledgeDb.kt and tools/build_knowledge.py).
