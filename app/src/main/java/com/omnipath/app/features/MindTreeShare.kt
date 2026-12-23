package com.omnipath.app.features

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.ui.*

import kotlin.math.sqrt

/**
 * Shareable mind-map formats (problem 9), pure Kotlin so the builders are JVM-testable:
 * a self-contained interactive HTML page (expandable <details> tree, inline CSS/JS, no
 * external resources), a plain-text outline, the share file name and the bitmap scale
 * cap for the image format. The Android intent/MediaStore side lives in Export.kt.
 *
 * Card markup is preserved, not flattened away: "⟦TYPE:id|label⟧" links render as
 * their label and "{{added}}" segments keep the dotted-underline needs-review marker
 * (HTML) / a "[needs review]" tag (outline) — the same provenance rule as on screen.
 */

private val MT_SHARE_LINK = Regex("\u27e6[^|\u27e7]*\\|([^\u27e7]*)\u27e7")

/**
 * Link markup → label, HTML tags dropped, whitespace collapsed. Braces are kept for
 * the caller, and edge spaces are kept too so HTML segments join without losing the
 * spaces around a needs-review span; [mtShareText] trims for whole-text use.
 */
private fun mtSharePlain(raw: String): String =
    MT_SHARE_LINK.replace(raw, "$1")
        .replace(Regex("<[^>]+>"), "")
        .replace(Regex("[ \t]+"), " ")

/** True when [raw] carries added/needs-review content. */
internal fun mtShareNeedsReview(raw: String): Boolean = raw.contains("{{")

/** [raw] as plain text with the needs-review braces removed. */
internal fun mtShareText(raw: String): String =
    mtSharePlain(raw.replace("{{", "").replace("}}", "")).trim(' ', '\n', '·', ';')

private fun mtHtmlEscape(s: String): String = s
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")

/**
 * [raw] as HTML: text escaped, links as labels, "{{added}}" segments wrapped in a
 * dotted-underline span (nested braces handled like MindTreeSpans.mtText).
 */
internal fun mtShareHtml(raw: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < raw.length) {
        val o = raw.indexOf("{{", i)
        if (o < 0) {
            out.append(mtHtmlEscape(mtSharePlain(raw.substring(i))))
            break
        }
        out.append(mtHtmlEscape(mtSharePlain(raw.substring(i, o))))
        var depth = 1
        var scan = o + 2
        var c = -1
        while (scan < raw.length - 1) {
            when {
                raw.startsWith("{{", scan) -> { depth++; scan += 2 }
                raw.startsWith("}}", scan) -> {
                    depth--
                    if (depth == 0) { c = scan; break }
                    scan += 2
                }
                else -> scan++
            }
        }
        val end = if (c < 0) raw.length else c
        val seg = mtShareText(raw.substring(o + 2, end))
        if (seg.isNotBlank()) {
            out.append("<span class=\"added\" title=\"Added to fill a database gap — needs review\">")
                .append(mtHtmlEscape(seg)).append("</span>")
        }
        i = if (c < 0) raw.length else c + 2
    }
    return out.toString().replace("\n", "<br>")
}

/** Safe share file name: "<title>-mind-map.<ext>", title stripped to word characters. */
internal fun mtShareFileName(title: String, ext: String): String {
    val safe = title.replace(Regex("[^A-Za-z0-9 _-]"), "").trim()
        .replace(Regex("\\s+"), "-").ifBlank { "care-path" }
    return "$safe-mind-map.$ext"
}

/**
 * Scale for rendering the map canvas to a shareable bitmap: never upscale, long edge
 * capped at [maxEdge] px and total pixels at [maxPixels], so an expand-all canvas
 * (tens of thousands of px) cannot allocate a several-hundred-MB bitmap.
 */
internal fun mtBitmapScale(width: Int, height: Int, maxEdge: Int, maxPixels: Long): Float {
    if (width <= 0 || height <= 0) return 1f
    val edgeScale = maxEdge.toFloat() / maxOf(width, height).toFloat()
    val pixelScale = sqrt(maxPixels.toDouble() / (width.toDouble() * height.toDouble())).toFloat()
    return minOf(1f, edgeScale, pixelScale).coerceAtLeast(0.01f)
}

// ───────────── text outline ─────────────

/** Indented outline of the whole map: stages numbered, branches nested, bodies indented. */
internal fun mtOutlineText(title: String, stages: List<MtStage>): String = buildString {
    append(title).append(" — mind map\n")
    append("Exported from Omni Path. Dotted/needs-review content is marked [needs review].\n")
    fun branch(b: MtBranch, depth: Int) {
        val pad = "  ".repeat(depth)
        append(pad).append("- ").append(mtShareText(b.label))
        if (b.warn) append(" [warning]")
        append('\n')
        val body = mtShareText(b.body)
        if (body.isNotBlank()) {
            body.split('\n').forEach { line ->
                if (line.isNotBlank()) append(pad).append("  ").append(line.trim()).append('\n')
            }
            if (mtShareNeedsReview(b.body)) append(pad).append("  [needs review]\n")
        }
        val src = mtShareText(b.src)
        if (src.isNotBlank()) append(pad).append("  (").append(src).append(")\n")
        b.subs.forEach { branch(it, depth + 1) }
    }
    stages.forEachIndexed { i, s ->
        append('\n').append(i + 1).append(". ").append(mtShareText(s.title))
        if (s.typeLabel.isNotBlank() && s.typeLabel != s.title) {
            append(" (").append(mtShareText(s.typeLabel)).append(')')
        }
        if (s.time.isNotBlank()) append(" [").append(mtShareText(s.time)).append(']')
        append('\n')
        s.branches.forEach { branch(it, 1) }
    }
}

// ───────────── interactive HTML ─────────────

/**
 * Self-contained interactive HTML: nested <details> tree (tap a heading to expand),
 * expand/collapse-all buttons and a text filter, inline CSS/JS only — no external
 * requests, so the file works offline in any browser. Stages start open, branches
 * closed, mirroring the map's default view.
 */
internal fun mtInteractiveHtml(title: String, stages: List<MtStage>): String {
    fun branch(b: MtBranch, depth: Int): String = buildString {
        val label = mtShareHtml(b.label)
        val body = mtShareHtml(b.body)
        val src = mtShareHtml(b.src)
        if (b.subs.isEmpty() && body.isBlank()) {
            append("<li class=\"leaf").append(if (b.warn) " warn" else "").append("\">")
                .append(if (b.warn) "⚠ " else "").append(label)
            if (src.isNotBlank()) append(" <span class=\"src\">").append(src).append("</span>")
            append("</li>")
            return@buildString
        }
        append("<li><details data-depth=\"").append(depth).append("\">")
        append("<summary class=\"").append(if (b.warn) "warn" else "branch").append("\">")
            .append(if (b.warn) "⚠ " else "").append(label).append("</summary>")
        if (body.isNotBlank()) append("<p>").append(body).append("</p>")
        if (src.isNotBlank()) append("<p class=\"src\">").append(src).append("</p>")
        if (b.subs.isNotEmpty()) {
            append("<ul>")
            b.subs.forEach { append(branch(it, depth + 1)) }
            append("</ul>")
        }
        append("</details></li>")
    }
    val stageHtml = stages.mapIndexed { i, s ->
        buildString {
            append("<section><details open><summary class=\"stage\">")
                .append(i + 1).append(". ").append(mtShareHtml(s.title))
            if (s.time.isNotBlank()) {
                append(" <span class=\"time\">").append(mtShareHtml(s.time)).append("</span>")
            }
            append("</summary><ul>")
            s.branches.forEach { append(branch(it, 0)) }
            append("</ul></details></section>")
        }
    }.joinToString("\n")
    val safeTitle = mtHtmlEscape(title.trim()) // escape, do not strip: a title is not card markup
    return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>$safeTitle — mind map</title>
<style>
:root{color-scheme:light dark}
body{font-family:system-ui,-apple-system,sans-serif;margin:0 auto;max-width:760px;padding:16px;line-height:1.45}
h1{font-size:1.4rem;margin:0 0 4px}
.note{opacity:.65;font-size:.85rem;margin:0 0 12px}
.bar{display:flex;gap:8px;flex-wrap:wrap;margin:0 0 14px}
.bar button,.bar input{font:inherit;padding:7px 12px;border-radius:999px;border:1px solid #8886;background:transparent;color:inherit}
.bar input{flex:1;min-width:140px}
section{border:1px solid #8885;border-radius:14px;padding:6px 14px;margin:0 0 10px}
summary{cursor:pointer;padding:7px 0}
summary.stage{font-weight:700;font-size:1.05rem}
summary.branch{font-weight:600}
.warn{color:#c0392b}
.time{font-weight:400;opacity:.65;font-size:.85rem}
ul{margin:2px 0 8px;padding-left:20px}
li{margin:2px 0}
p{margin:4px 0 8px 20px}
.src{opacity:.6;font-size:.82rem}
.added{text-decoration:underline dotted;text-underline-offset:3px}
.hidden{display:none}
</style>
</head>
<body>
<h1>$safeTitle</h1>
<p class="note">Omni Path mind map — tap a heading to expand it. <span class="added">Dotted text</span> was added to fill a database gap and needs review.</p>
<div class="bar">
<button type="button" onclick="setAll(true)">Expand all</button>
<button type="button" onclick="setAll(false)">Collapse all</button>
<input type="search" placeholder="Filter…" aria-label="Filter" oninput="filter(this.value)">
</div>
$stageHtml
<script>
function setAll(open){document.querySelectorAll('details').forEach(function(d){d.open=open;});}
function filter(q){
  q=q.trim().toLowerCase();
  document.querySelectorAll('section,li').forEach(function(el){
    var hit=!q||el.textContent.toLowerCase().indexOf(q)>=0;
    el.classList.toggle('hidden',!hit);
    if(hit&&q){var d=el.querySelector(':scope>details');if(d)d.open=true;}
  });
}
</script>
</body>
</html>
"""
}
