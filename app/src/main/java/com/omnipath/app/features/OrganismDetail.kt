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

// Shared detail-card widget and rich-text rendering (used by entity pages and comparisons).
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.closeComparisonOverlay() {
    comparisonOverlay?.let { overlay ->
        (overlay.parent as? ViewGroup)?.removeView(overlay)
    }
    comparisonOverlay = null
}

/**
 * Detail section in the clean form (v60 release, approved HFrEF demo): a flat section, not
 * a card — no container, no border, no accent bar, no elevation; the page's own side padding
 * is the only inset. The title stands in the accent colour with the timing, when the section
 * has one, directly below it. A collapsible section keeps its title and timing visible while
 * its body is hidden; sections start expanded and the caller owns the collapsed state.
 */
internal fun MainActivity.detailCardContainer(
    title: String,
    timing: String? = null,
    collapsible: Boolean = false,
    collapsed: Boolean = false,
    onToggle: (() -> Unit)? = null
): DetailCard {
    val outer = DetailCard(this).apply {
        orientation = LinearLayout.VERTICAL
        minimumHeight = 0
    }
    // The chevron glyph, kept on the card so a tap can flip the already-built body in place.
    var chevron: TextView? = null
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(48)
        setPadding(0, dp(12), 0, dp(6))
        isClickable = collapsible
        isFocusable = collapsible
        if (collapsible) foreground = selectableOverlay()
        if (collapsible) setOnClickListener {
            // Toggle the body in place — no database reload, no page rebuild. onToggle
            // only records the new state; the views have already moved.
            outer.setCollapsed(outer.content.visibility == View.VISIBLE)
            onToggle?.invoke()
        }
    }
    val headText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    headText.addView(TextView(this).apply {
        text = title
        textSize = ts(TypeScale.SP_SUBHEAD_SM)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        maxLines = Int.MAX_VALUE
    })
    timing?.takeIf { it.isNotBlank() }?.let { t ->
        headText.addView(TextView(this).apply {
            text = t
            textSize = ts(TypeScale.SP_BODY_MD)
            setTextColor(muted())
            setPadding(0, dp(3), 0, 0)
            maxLines = Int.MAX_VALUE
        })
    }
    head.addView(headText, LinearLayout.LayoutParams(0, -2, 1f))
    if (collapsible) {
        chevron = TextView(this).apply {
            text = if (collapsed) "▸" else "▾"
            textSize = ts(TypeScale.SP_BODY_LG)
            setTextColor(muted())
            setPadding(dp(8), 0, dp(2), 0)
        }
        head.addView(chevron)
        outer.chevronView = chevron
    }
    outer.addView(head, LinearLayout.LayoutParams(-1, -2))
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        minimumHeight = 0
        setPadding(0, dp(4), 0, 0)
        visibility = if (collapsed) View.GONE else View.VISIBLE
    }
    outer.addView(body, LinearLayout.LayoutParams(-1, -2))
    outer.content = body
    outer.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(0) }
    return outer
}

internal fun MainActivity.renderRich(value: Any?): CharSequence {
    fun readable(item: Any?, depth: Int = 0): String {
        if (item == null || item == JSONObject.NULL) return "No data available."
        return when (item) {
            is JSONObject -> {
                val keys = item.keys().asSequence().toList()
                keys.mapNotNull { key ->
                    val child = item.opt(key)
                    if (child == null || child == JSONObject.NULL || !hasUsableData(child)) null
                    else "${pretty(key)}: ${readable(child, depth + 1)}"
                }.joinToString("\n")
            }
            is JSONArray -> (0 until item.length()).mapNotNull { index ->
                val child = item.opt(index)
                if (child == null || child == JSONObject.NULL) null
                else "• ${readable(child, depth + 1).replace("\n", "\n  ")}"
            }.joinToString("\n")
            else -> {
                val raw = item.toString().replace(Regex("(?is)<script.*?</script>|<style.*?</style>"), "")
                if (raw.contains('<') && raw.contains('>')) {
                    Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().replace("&nbsp;", " ")
                } else raw.replace('_', ' ').replace("&nbsp;", " ")
            }
        }
    }
    return readable(value)
}
