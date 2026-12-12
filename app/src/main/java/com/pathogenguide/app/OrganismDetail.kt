package com.pathogenguide.app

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
 * Detail section card. Problem 3 (oversized containers / clipped text): the card wraps its
 * content in both dimensions — no fixed or minimum height anywhere — with tighter padding so
 * short sections do not sit in an oversized box, and the title may wrap onto a second line
 * instead of clipping. The accent bar is the only MATCH_PARENT child and stretches to the
 * wrapped content height; clipToOutline keeps it inside the rounded corners.
 */
internal fun MainActivity.detailCardContainer(title: String): DetailCard {
    val outer = DetailCard(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = rounded(cardBg(), lineColor(), 15)
        elevation = dp(1).toFloat()
        clipToOutline = true
        minimumHeight = 0
    }
    outer.addView(View(this).apply { setBackgroundColor(primary()) }, LinearLayout.LayoutParams(dp(4), -1))
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        minimumHeight = 0
        setPadding(dp(14), dp(12), dp(14), dp(12))
    }
    body.addView(TextView(this).apply {
        text = title.uppercase(Locale.US)
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.12f
        setTextColor(primary())
        // Wrap, never clip: long headings take a second line. The small end padding keeps the
        // letter-spaced final character from being cut off at the card edge.
        maxLines = Int.MAX_VALUE
        setPadding(0, 0, dp(4), dp(6))
    })
    outer.addView(body, LinearLayout.LayoutParams(0, -2, 1f))
    outer.content = body
    outer.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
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
