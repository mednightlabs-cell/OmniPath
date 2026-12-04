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
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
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

// Sharing, file export and PDF printing.
// Screens are extension functions on MainActivity: state lives in the activity, behaviour is grouped by screen.

internal fun MainActivity.hasUsableData(value: Any?): Boolean = when (value) {
    null -> false
    is JSONObject -> value.length() > 0
    is JSONArray -> value.length() > 0
    else -> value.toString().isNotBlank()
}

internal fun MainActivity.plainDetails(o: JSONObject): String {
    val b = StringBuilder()
    b.append(o.optString("name")).append('\n')
    b.append(typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType")))
        .append(" / ").append(categoryLabel(o.optString("category"))).append("\n\n")
    b.append(stripHtml(o.optString("description"))).append("\n\n")
    val keys = o.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        if (setOf("id", "name", "description", "pathogenType", "specialty", "category", "facets", "facetLabels").contains(key)) continue
        b.append("## ").append(pretty(key)).append('\n')
        appendPlain(b, o.opt(key), 0)
        b.append('\n')
    }
    return b.toString()
}

internal fun MainActivity.appendPlain(b: StringBuilder, value: Any?, indent: Int) {
    when (value) {
        is JSONObject -> {
            val keys = value.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                b.append("  ".repeat(indent)).append(pretty(key)).append(": ")
                val child = value.opt(key)
                if (child is JSONObject || child is JSONArray) {
                    b.append('\n')
                    appendPlain(b, child, indent + 1)
                } else b.append(stripHtml(child?.toString().orEmpty())).append('\n')
            }
        }
        is JSONArray -> for (i in 0 until value.length()) appendPlain(b, value.opt(i), indent)
        else -> b.append(stripHtml(value?.toString().orEmpty())).append('\n')
    }
}

internal fun MainActivity.comparisonText(chosen: List<JSONObject>): String = buildString {
    append("Pathogen comparison\n\n")
    chosen.forEach { o ->
        append(o.optString("name")).append(" — ")
            .append(typeLabels[o.optString("pathogenType")] ?: prettyType(o.optString("pathogenType"))).append('\n')
        append(plainDetails(o)).append("\n")
    }
}

internal fun MainActivity.exportComparison(chosen: List<JSONObject>) = printPdf("Pathogen comparison", comparisonText(chosen))


/** Minimal valid OOXML Word document. Text remains editable and Unicode-safe. */
internal fun docxBytes(text: String): ByteArray {
    fun esc(v: String) = v.filter { it == '\t' || it == '\n' || it == '\r' || it.code >= 0x20 }.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    val paragraphs = text.split('\n').joinToString("") { line ->
        "<w:p><w:r><w:t xml:space=\"preserve\">${esc(line)}</w:t></w:r></w:p>"
    }
    val document = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$paragraphs<w:sectPr/></w:body></w:document>"""
    val contentTypes = """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""
    val rels = """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
    val out = ByteArrayOutputStream()
    ZipOutputStream(out).use { zip ->
        listOf("[Content_Types].xml" to contentTypes, "_rels/.rels" to rels, "word/document.xml" to document).forEach { (name, body) ->
            zip.putNextEntry(ZipEntry(name)); zip.write(body.toByteArray(Charsets.UTF_8)); zip.closeEntry()
        }
    }
    return out.toByteArray()
}

/** MIME type of the .docx files the exports write. */
internal const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

internal fun MainActivity.createFile(mime: String, name: String, text: String) {
    pendingExport = text
    pendingExportBytes = null
    launchCreateDocument(mime, name) { pendingExport = null }
}

internal fun MainActivity.createBinaryFile(mime: String, name: String, bytes: ByteArray) {
    pendingExport = null
    pendingExportBytes = bytes
    launchCreateDocument(mime, name) { pendingExportBytes = null }
}

/** Opens the system "save as" picker (result code 9001); [onUnavailable] runs when no app can handle it. */
private fun MainActivity.launchCreateDocument(mime: String, name: String, onUnavailable: () -> Unit) {
    try {
        startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            type = mime
            putExtra(Intent.EXTRA_TITLE, name)
        }, 9001)
    } catch (e: ActivityNotFoundException) {
        onUnavailable()
        toast("No file-saving app is available on this device")
    }
}

internal fun MainActivity.share(title: String, text: String) {
    try {
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }, "Share"))
    } catch (e: ActivityNotFoundException) {
        toast("Sharing is not available on this device")
    }
}

internal fun MainActivity.printPdf(title: String, text: String) {
    val manager = getSystemService(Context.PRINT_SERVICE) as PrintManager
    manager.print(title, TextPrintAdapter(title, text), PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
        .build())
}

/** Prints plain text as a simple paginated PDF. The text size is fixed, so it does not follow the interface size setting. */
internal class TextPrintAdapter(private val title: String, private val text: String) : PrintDocumentAdapter() {
    private val wrappedLines: List<String> = text.split('\n').flatMap { line ->
        if (line.length <= 92) listOf(line) else line.chunked(92)
    }
    private val linesPerPage = 52

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
        }
        val pages = max(1, ceil(wrappedLines.size / linesPerPage.toDouble()).toInt())
        callback?.onLayoutFinished(
            PrintDocumentInfo.Builder(title)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(pages)
                .build(),
            true
        )
    }

    override fun onWrite(
        pages: Array<out android.print.PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        if (destination == null) { callback?.onWriteFailed("No destination"); return }
        try {
            val totalPages = max(1, ceil(wrappedLines.size / linesPerPage.toDouble()).toInt())
            val ranges = pages ?: arrayOf(android.print.PageRange.ALL_PAGES)
            val pdf = PdfDocument()
            for (pageNumber in 0 until totalPages) {
                if (cancellationSignal?.isCanceled == true) {
                    pdf.close(); callback?.onWriteCancelled(); return
                }
                if (!ranges.any { pageNumber in it.start..it.end }) continue
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber + 1).create())
                val canvas = page.canvas
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = PDF_TEXT_SIZE }
                val start = pageNumber * linesPerPage
                val end = min(start + linesPerPage, wrappedLines.size)
                var y = 34f
                for (i in start until end) {
                    canvas.drawText(wrappedLines[i], 24f, y, paint)
                    y += 15f
                }
                pdf.finishPage(page)
            }
            FileOutputStream(destination.fileDescriptor).use { pdf.writeTo(it) }
            pdf.close()
            callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback?.onWriteFailed(e.message ?: "Unable to create PDF")
        } finally {
            try { destination.close() } catch (_: Exception) { }
        }
    }
}

private const val PDF_TEXT_SIZE = 10f
