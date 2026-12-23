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

// ── Theme state (persisted in "theme_prefs") ──
internal data class Pal(val bg: Int, val card: Int, val fg: Int, val primary: Int, val accent: Int)

internal data class Preset(val id: String, val name: String, val light: Pal, val dark: Pal)

internal class DetailCard(context: Context) : LinearLayout(context) {
    lateinit var content: LinearLayout
    /** The chevron glyph in the head row, set by detailCardContainer for collapsible sections. */
    internal var chevronView: TextView? = null

    /**
     * Show or hide the already-built body in place, updating the chevron to match — no
     * database reload, no page rebuild. Callers keep their own collapsed-state set in sync;
     * this only moves the views.
     */
    internal fun setCollapsed(collapsed: Boolean) {
        content.visibility = if (collapsed) View.GONE else View.VISIBLE
        chevronView?.text = if (collapsed) "▸" else "▾"
    }
}

// ── shared comparison screen (organisms, conditions, drugs) ──
// Laid out like the detail screens (one vertical scroller, weighted columns). The old table used a
// horizontal scroller nested inside the vertical one and rendered blank.
internal class CmpColumn(val id: String, val name: String, val sub: String, val color: Int, val onOpen: () -> Unit)

internal class HomeHolder(val container: FrameLayout) : RecyclerView.ViewHolder(container)

// ═══════════════ Omni Path: main categories, per-category sections/filters, entity cards, compare ═══════════════
/**
 * One row of the home list. A [section] item is a non-tappable age-group heading inside a
 * specialty branch list ("Adult only" / "Paediatric only"); it carries no entity
 * and is rendered as a heading, never as a card. Search results never carry sections.
 */
internal data class HomeItem(val org: JSONObject?, val row: KnowledgeDb.Row?, val section: String? = null)
