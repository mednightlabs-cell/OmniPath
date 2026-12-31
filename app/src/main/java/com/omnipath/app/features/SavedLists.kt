package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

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

// Saved lists for the Search tab (history, bookmarks, recently viewed) and the compare bar.

/** How many history entries show before the user expands the list (6C.2). */
internal const val HISTORY_COLLAPSED_COUNT = 12

/** History entries visible in the Search tab: first [HISTORY_COLLAPSED_COUNT], or all when expanded. */
internal fun visibleHistory(history: List<String>, expanded: Boolean): List<String> =
    if (expanded) history.toList() else history.take(HISTORY_COLLAPSED_COUNT)

/** True when expanding would reveal more history than the collapsed view shows. */
internal fun historyHasMore(history: List<String>): Boolean = history.size > HISTORY_COLLAPSED_COUNT

/** Removes one entry (case-insensitive, matching how history is deduped on write). Returns true if removed. */
internal fun removeHistoryEntry(history: MutableList<String>, item: String): Boolean =
    history.removeAll { it.equals(item, ignoreCase = true) }

// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

/** The three saved lists shown in the Search tab while the search box is empty. */
internal fun MainActivity.buildSavedSections(): LinearLayout {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(6), 0, 0) }
    fun section(title: String, subtitle: String, tagName: String, clear: () -> Unit) {
        box.addView(menuTitleRow(title, subtitle, "Clear", clear), LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        box.addView(LinearLayout(this).apply { tag = tagName; orientation = LinearLayout.VERTICAL },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
    }
    section("Recently viewed", "${recent.size} ${if (recent.size == 1) "page" else "pages"}", "recentList") {
        recent.clear(); persist(); renderSearchBody()
    }
    section("Bookmarks", "${bookmarks.size} saved", "bookmarkList") {
        bookmarks.clear(); persist(); renderSearchBody(); rebindCards()
    }
    section("Search history", "${history.size} ${if (history.size == 1) "search" else "searches"}", "historyList") {
        history.clear(); persist(); renderSearchBody()
    }
    return box
}

internal fun MainActivity.refreshSavedLists() {
    val root = searchBody ?: return
    val historyList = findViewWithTag<LinearLayout>(root, "historyList") ?: return
    val bookmarkList = findViewWithTag<LinearLayout>(root, "bookmarkList")
    val recentList = findViewWithTag<LinearLayout>(root, "recentList")
    historyList.removeAllViews()
    visibleHistory(history, historyExpanded).forEach { item ->
        historyList.addView(savedRow("⌕", item, "Search", primary(), trailing = savedDeleteAction {
            removeHistoryEntry(history, item); persist(); refreshSavedLists()
        }) { runSearchFor(item) })
    }
    if (historyHasMore(history)) {
        historyList.addView(textButton(if (historyExpanded) "Show fewer searches" else "Show all ${history.size} searches") {
            historyExpanded = !historyExpanded; refreshSavedLists()
        })
    }
    if (historyList.childCount == 0) historyList.addView(emptySaved("⌕", "No searches yet", "Your recent searches will appear here."))
    bookmarkList?.removeAllViews()
    bookmarks.toList().take(20).forEach { id ->
        if (id.contains(':')) {
            knowledge()?.entity(id)?.let { e ->
                bookmarkList?.addView(savedRow("★", e.name, typeLabel(e.type) + (if (e.subtitle.isNotBlank()) " · " + e.subtitle.substringBefore(" — ") else ""), accent(), trailing = savedDeleteAction {
                    bookmarks.remove(id); persist(); refreshSavedLists(); rebindCards()
                }) {
                    openEntity(e.id)
                })
            }
            return@forEach
        }
        organism(id)?.let { o ->
            bookmarkList?.addView(savedRow("★", o.optString("name"), "${typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType"))} · ${categoryLabel(o.optString("category"))}", accent(), trailing = savedDeleteAction {
                bookmarks.remove(id); persist(); refreshSavedLists(); rebindCards()
            }) {
                openEntity("ORG:" + id)
            })
        }
    }
    if (bookmarkList?.childCount == 0) bookmarkList?.addView(emptySaved("★", "No bookmarks yet", "Save conditions, organisms and drugs for quick access."))
    recentList?.removeAllViews()
    recent.toList().take(10).forEach { id ->
        if (id.contains(':')) {
            knowledge()?.entity(id)?.let { e ->
                recentList?.addView(savedRow("◷", e.name, typeLabel(e.type), muted(), trailing = savedDeleteAction {
                    recent.remove(id); persist(); refreshSavedLists()
                }) { openEntity(e.id) })
            }
            return@forEach
        }
        organism(id)?.let { o ->
            recentList?.addView(savedRow("◷", o.optString("name"), typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType")), muted(), trailing = savedDeleteAction {
                recent.remove(id); persist(); refreshSavedLists()
            }) {
                openEntity("ORG:" + id)
            })
        }
    }
    if (recentList?.childCount == 0) recentList?.addView(emptySaved("◷", "Nothing viewed yet", "Pages you open will appear here."))
}

internal fun MainActivity.savedRow(icon: String, title: String, subtitle: String, iconColor: Int, trailing: View? = null, onClick: () -> Unit): View {
    val glyph = TextView(this).apply {
        text = icon; textSize = ts(TypeScale.SP_BODY_LG); gravity = Gravity.CENTER; setTextColor(iconColor); background = rounded(surfaceSoft(), blend(lineColor(), iconColor, 0.35f), 11)
    }
    return savedRowShell(glyph, title, subtitle, trailing, onClick)
}

/** The row both [savedRow] variants share: a 32 dp leading box, a two-line title block and an optional trailing view. */
private fun MainActivity.savedRowShell(leading: View, title: String, subtitle: String, trailing: View?, onClick: () -> Unit): View {
    val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; isClickable = true; isFocusable = true; foreground = selectableOverlay(); background = rounded(cardBg(), lineColor(), 13); setPadding(dp(8), dp(6), dp(4), dp(6)); setOnClickListener { onClick() } }
    row.addView(leading, LinearLayout.LayoutParams(dp(38), dp(38)))
    val copy = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
    copy.addView(TextView(this).apply { text = title; textSize = ts(TypeScale.SP_BODY_MD); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()); maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
    copy.addView(TextView(this).apply { text = subtitle; textSize = ts(TypeScale.SP_CAPTION_LG); setTextColor(muted()); maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END; setPadding(0, dp(2), 0, 0) })
    row.addView(copy, LinearLayout.LayoutParams(0, dp(50), 1f))
    trailing?.let { row.addView(it, LinearLayout.LayoutParams(dp(40), dp(50))) }
    row.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
    return row
}

/** The Omni path trident mark as a small tinted row icon (Ui.kt draws it with Canvas). */
internal fun MainActivity.omniPathRowIcon(color: Int): View = TreeNetworkIconView(this).apply { tint = color }

/** Same row as [savedRow], but the leading icon is a drawn View instead of a font glyph — used by
 *  the Omni path tab's selection rows so the tab's mark stays consistent everywhere. */
internal fun MainActivity.savedRow(icon: View, title: String, subtitle: String, trailing: View? = null, onClick: () -> Unit): View {
    val leading = FrameLayout(this).apply {
        background = rounded(surfaceSoft(), blend(lineColor(), primary(), 0.35f), 11)
        addView(icon, FrameLayout.LayoutParams(dp(21), dp(21), Gravity.CENTER))
    }
    return savedRowShell(leading, title, subtitle, trailing, onClick)
}

internal fun MainActivity.savedDeleteAction(onClick: () -> Unit) = TextView(this).apply {
    text = "×"; textSize = ts(TypeScale.SP_SUBHEAD_SM); gravity = Gravity.CENTER; setTextColor(muted()); setOnClickListener { onClick() }
}

internal fun MainActivity.emptySaved(icon: String, title: String, subtitle: String): View = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
    setPadding(dp(14), dp(22), dp(14), dp(22))
    background = dashedRounded(blend(lineColor(), primary(), 0.30f), 14)
    addView(TextView(this@emptySaved).apply { text = icon; textSize = ts(TypeScale.SP_HEAD_SM); setTextColor(primary()) })
    addView(TextView(this@emptySaved).apply { text = title; textSize = ts(TypeScale.SP_LABEL); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()); setPadding(0, dp(2), 0, 0) })
    addView(TextView(this@emptySaved).apply { text = subtitle; textSize = ts(TypeScale.SP_CAPTION); setTextColor(muted()); gravity = Gravity.CENTER; setLineSpacing(0f, 1.2f); setPadding(0, dp(4), 0, 0) })
}

internal fun MainActivity.libraryStats(): View = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    val counts = knowledge()?.counts() ?: emptyMap()
    val values = listOf(
        (counts["CON"] ?: 0).toString() to "Conditions",
        organismCount.toString() to "Organisms",
        (counts["DRG"] ?: 0).toString() to "Drugs"
    )
    values.forEachIndexed { i, (value, label) ->
        val box = LinearLayout(this@libraryStats).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(surfaceSoft(), blend(lineColor(), primary(), 0.30f), 13)
            setPadding(dp(7), dp(12), dp(7), dp(12))
        }
        box.addView(TextView(this@libraryStats).apply { text = value; textSize = ts(TypeScale.SP_UI); setTypeface(typeface, Typeface.BOLD); setTextColor(primary()); gravity = Gravity.CENTER })
        box.addView(TextView(this@libraryStats).apply { text = label; textSize = ts(TypeScale.SP_NANO_LG); setTextColor(muted()); gravity = Gravity.CENTER; setPadding(0, dp(3), 0, 0) })
        addView(box, LinearLayout.LayoutParams(0, dp(66), 1f).apply { if (i > 0) marginStart = dp(8) })
    }
}

internal fun MainActivity.addMenuSection(parent: LinearLayout, title: String, block: LinearLayout.() -> Unit) {
    val section = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(15), 0, dp(4)); block() }
    parent.addView(section)
}

internal fun MainActivity.menuTitleRow(title: String, subtitle: String, actionLabel: String, action: () -> Unit): View = LinearLayout(this).apply {
    gravity = Gravity.CENTER_VERTICAL
    val copy = LinearLayout(this@menuTitleRow).apply { orientation = LinearLayout.VERTICAL }
    copy.addView(TextView(this@menuTitleRow).apply { text = title; textSize = ts(TypeScale.SP_BODY_LG); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()) })
    copy.addView(TextView(this@menuTitleRow).apply { text = subtitle; textSize = ts(TypeScale.SP_CAPTION); setTextColor(muted()); setPadding(0, dp(3), 0, 0) })
    addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    addView(textButton(actionLabel, action))
}

internal fun MainActivity.menuAction(icon: String, title: String, subtitle: String, compact: Boolean = false, action: () -> Unit): View = LinearLayout(this).apply {
    orientation = if (compact) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL or (if (compact) Gravity.CENTER_HORIZONTAL else Gravity.START)
    setPadding(dp(12), dp(11), dp(12), dp(11))
    background = roundedBtn(cardBg(), lineColor(), 15)
    elevation = dp(1).toFloat()
    foreground = selectableOverlay()
    isClickable = true
    setOnClickListener { action() }
    val iconView = TextView(this@menuAction).apply { text = icon; textSize = ts(TypeScale.SP_ITEM_LG); gravity = Gravity.CENTER; setTextColor(primary()); background = roundedBtn(surfaceSoft(), blend(lineColor(), primary(), 0.35f), 12) }
    addView(iconView, LinearLayout.LayoutParams(dp(40), dp(40)))
    val copy = LinearLayout(this@menuAction).apply {
        orientation = LinearLayout.VERTICAL
        if (compact) { gravity = Gravity.CENTER_HORIZONTAL; setPadding(0, dp(6), 0, 0) } else setPadding(dp(10), 0, 0, 0)
    }
    copy.addView(TextView(this@menuAction).apply { text = title; textSize = ts(TypeScale.SP_BODY_SM); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()); if (compact) gravity = Gravity.CENTER })
    if (!compact) copy.addView(TextView(this@menuAction).apply { text = subtitle; textSize = ts(TypeScale.SP_CAPTION); setTextColor(muted()); setLineSpacing(0f, 1.18f); setPadding(0, dp(3), 0, 0) })
    if (compact) addView(copy, LinearLayout.LayoutParams(-2, -2)) else addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
}

internal fun MainActivity.updateCompareBar() {
    val selected = selectedCompare.size
    compareBar.visibility = if (selected == 0) View.GONE else View.VISIBLE
    val label = if (selected == 1 && categoryOfId(selectedCompare.first()) == "CON")
        "1 condition selected — open its care path"
    else "$selected ${selectedCompare.firstOrNull()?.let { categoryPlural(categoryOfId(it)) } ?: "items"} selected for comparison"
    findViewWithTag<TextView>(compareBar, "compareCountLabel")?.text = label
    // A single condition already carries a care path to open; the other categories need two.
    val canRun = selected >= 2 || (selected == 1 && categoryOfId(selectedCompare.first()) == "CON")
    findViewWithTag<View>(compareBar, "compareActionButton")?.visibility = if (canRun) View.VISIBLE else View.GONE
}
