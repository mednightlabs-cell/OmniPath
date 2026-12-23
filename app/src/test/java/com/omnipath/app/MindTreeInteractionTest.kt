package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v52 mind-map interaction tests: tap state machine (incl. parent-opened daughter
 * detail), alternating orientation, recursive design width, auto-fit trigger and
 * clear-map state. Pure logic only — no device.
 */
class MindTreeInteractionTest {

    // root → blk0 → lane a (subs a1 leaf, a2 with sub a2i leaf), lane b leaf
    private val a1 = MtNodeRef("0:0s0")
    private val a2i = MtNodeRef("0:0s1s0")
    private val a2 = MtNodeRef("0:0s1", listOf(a2i))
    private val a = MtNodeRef("0:0", listOf(a1, a2))
    private val b = MtNodeRef("0:1")
    private val blk = MtNodeRef("blk0", listOf(a, b))
    private val root = MtNodeRef("root", listOf(blk))

    private fun state(open: Set<String>, node: MtNodeRef) = mtFlagsOf(open, node.key).state()

    // ───────────── orientation ─────────────

    @Test fun `daughter axis alternates by depth`() {
        assertEquals(MtAxis.VERTICAL, mtChildAxis(0))    // root → blocks down the spine
        assertEquals(MtAxis.HORIZONTAL, mtChildAxis(1))  // block → branches in a row
        assertEquals(MtAxis.VERTICAL, mtChildAxis(2))    // branch → sub-branches column
        assertEquals(MtAxis.HORIZONTAL, mtChildAxis(3))  // sub-branch → next level row
        assertEquals(MtAxis.VERTICAL, mtChildAxis(4))
        assertEquals(MtAxis.HORIZONTAL, mtChildAxis(5))
    }

    // ───────────── tap cycle ─────────────

    @Test fun `collapsed tap expands daughters into their detail`() {
        val open = mutableSetOf<String>()
        val next = mtTap(open, a)
        assertEquals(MtTapState.EXPANDED, next.state())
        // Daughters appear with detail opened by the parent.
        assertEquals(MtTapState.DETAIL_BY_PARENT, state(open, a1))
        assertEquals(MtTapState.DETAIL_BY_PARENT, state(open, a2))
        assertFalse(mtFlagsOf(open, a2.key).daughters)
    }

    @Test fun `parent opened daughter expands its daughters instead of closing`() {
        val open = mutableSetOf<String>()
        mtTap(open, a)                       // a expanded, a2 primed
        val next = mtTap(open, a2)           // must expand a2's daughters, not close a2
        assertEquals(MtTapState.EXPANDED, next.state())
        assertTrue(mtFlagsOf(open, a2.key).detail)
        assertEquals(MtTapState.DETAIL_BY_PARENT, state(open, a2i))
    }

    @Test fun `full cycle expanded to detail only to collapsed to expanded`() {
        val open = mutableSetOf<String>()
        mtTap(open, a)
        assertEquals(MtTapState.DETAIL_ONLY, mtTap(open, a).state())
        assertTrue(mtFlagsOf(open, a.key).detail)
        assertFalse(mtFlagsOf(open, a.key).daughters)
        assertEquals(MtTapState.COLLAPSED, mtTap(open, a).state())
        assertEquals(MtTapState.EXPANDED, mtTap(open, a).state())
        // Re-expansion re-primes daughters that were left detail-only/primed.
        assertEquals(MtTapState.DETAIL_BY_PARENT, state(open, a2))
    }

    @Test fun `detail only is not primed so its tap closes`() {
        val open = mutableSetOf<String>()
        mtTap(open, a2)                      // expand a2 directly
        mtTap(open, a2)                      // daughters collapse, detail stays
        assertEquals(MtTapState.DETAIL_ONLY, state(open, a2))
        assertEquals(MtTapState.COLLAPSED, mtTap(open, a2).state())
    }

    @Test fun `leaf is a two state cycle even when parent opened it`() {
        val open = mutableSetOf<String>()
        assertEquals(MtTapState.DETAIL_ONLY, mtTap(open, b).state())
        assertEquals(MtTapState.COLLAPSED, mtTap(open, b).state())
        mtTap(open, blk)                     // parent opens leaf b's detail
        assertTrue(mtFlagsOf(open, b.key).detail)
        assertEquals(MtTapState.COLLAPSED, mtTap(open, b).state())
    }

    @Test fun `collapsing parent preserves opened daughter subtree`() {
        val open = mutableSetOf<String>()
        mtTap(open, a)
        mtTap(open, a2)                      // a2 expanded
        mtTap(open, a)                       // a daughters collapse
        mtTap(open, a)                       // a detail closes
        mtTap(open, a)                       // a re-expands
        // a2 kept its shown daughters, so it is expanded (not re-primed) and its
        // next tap collapses them rather than expanding again.
        assertEquals(MtTapState.EXPANDED, state(open, a2))
        assertEquals(MtTapState.DETAIL_ONLY, mtTap(open, a2).state())
    }

    @Test fun `indicator reflects state and next tap`() {
        assertEquals("+", mtIndicator(MtNodeFlags(), hasDaughters = true))
        assertEquals("\u2212", mtIndicator(MtNodeFlags(detail = true, daughters = true), true))
        assertEquals("\u2212", mtIndicator(MtNodeFlags(daughters = true), true))
        assertEquals("\u2212", mtIndicator(MtNodeFlags(detail = true), true))
        // Primed: detail open but daughters still to expand, so "+".
        assertEquals("+", mtIndicator(MtNodeFlags(detail = true, primed = true), true))
        // Leaf detail open: next tap closes, so "−" even if primed flag lingers.
        assertEquals("\u2212", mtIndicator(MtNodeFlags(detail = true, primed = true), false))
        assertEquals("+", mtIndicator(MtNodeFlags(), hasDaughters = false))
    }

    // ───────────── presets ─────────────

    @Test fun `default shows root and block branches with branch detail collapsed`() {
        val open = mutableSetOf("d:stale")
        mtResetToDefault(open, root)
        assertEquals(MtTapState.EXPANDED, state(open, root))
        assertEquals(MtTapState.DAUGHTERS_ONLY, state(open, blk))
        assertEquals(MtTapState.COLLAPSED, state(open, a))
        assertEquals(MtTapState.COLLAPSED, state(open, b))
        // Tapping a default block hides its branches into detail-only.
        assertEquals(MtTapState.DETAIL_ONLY, mtTap(open, blk).state())
    }

    @Test fun `blocks only hides branches and expand all opens everything unprimed`() {
        val open = mutableSetOf<String>()
        mtBlocksOnly(open, root)
        assertEquals(MtTapState.EXPANDED, state(open, root))
        assertEquals(MtTapState.COLLAPSED, state(open, blk))

        mtExpandAll(open, root)
        for (node in listOf(root, blk, a, a1, a2, a2i, b)) {
            val f = mtFlagsOf(open, node.key)
            assertTrue(node.key, f.detail)
            assertEquals(node.key, node.hasDaughters, f.daughters)
            assertFalse(node.key, f.primed)
        }
    }

    // ───────────── recursive width ─────────────

    @Test fun `unit width follows shown horizontal levels only`() {
        val open = mutableSetOf<String>()
        // Collapsed lane: just its card.
        assertEquals(192, mtBranchUnitWidthDp(open, a, 0, 192, 18))
        // Lane expanded: sub-branches are a vertical column, widest sub card wins.
        mtTap(open, a)
        assertEquals(192, mtBranchUnitWidthDp(open, a, 0, 192, 18))
        // a2 expanded: its daughters form a horizontal row under a2.
        mtTap(open, a2)
        val a2Unit = mtBranchUnitWidthDp(open, a2, 1, 192, 18)
        assertEquals(mtCardWidthDp(192, 1), a2Unit) // single daughter row narrower than a2 card
        // A horizontal level with several daughters sums them plus gaps.
        val wide = MtNodeRef("w", listOf(MtNodeRef("w0"), MtNodeRef("w1"), MtNodeRef("w2")))
        val openWide = mutableSetOf<String>()
        mtTap(openWide, wide)
        // depth 1 branch: daughters horizontal, each card mtCardWidthDp(192, 2) = 180.
        assertEquals(3 * 180 + 2 * 18, mtBranchUnitWidthDp(openWide, wide, 1, 192, 18))
        // Same node at lane depth: daughters vertical, width is the widest card.
        assertEquals(192, mtBranchUnitWidthDp(openWide, wide, 0, 192, 18))
    }

    @Test fun `design width is widest shown block row plus padding`() {
        val open = mutableSetOf<String>()
        mtResetToDefault(open, root)
        // Two lanes of 192 + one gap, wider than root/block floors.
        assertEquals(2 * 192 + 18 + 32, mtDesignWidthDp(open, root, 192, 18, 360, 320, 16))
        // Root collapsed to detail only: only the root cell is drawn.
        mtTap(open, root)
        assertEquals(360 + 32, mtDesignWidthDp(open, root, 192, 18, 360, 320, 16))
    }

    // ───────────── auto-fit ─────────────

    @Test fun `auto fit fires once per render entry and never on internal rebuild`() {
        val gate = MtAutoFitGate()
        assertNull(gate.consume(400, 800))          // no entry yet
        gate.onRenderEntry()
        assertEquals(0.5f, gate.consume(400, 800)!!, 0.0001f)
        assertNull(gate.consume(400, 800))          // once only
        gate.onInternalRebuild()                    // tap/preset while staying on map
        assertNull(gate.consume(400, 800))          // manual zoom preserved
        gate.onRenderEntry()                        // return from settings/another page
        assertEquals(0.5f, gate.consume(400, 800)!!, 0.0001f)
    }

    @Test fun `auto fit waits for a measurable viewport and clamps zoom`() {
        val gate = MtAutoFitGate()
        gate.onRenderEntry()
        assertNull(gate.consume(0, 800))
        assertNull(gate.consume(400, 0))
        // Still armed after unmeasurable attempts; very wide canvas fits at min zoom.
        assertEquals(MT_MIN_ZOOM, gate.consume(400, 100_000)!!, 0.0001f)
        assertTrue(MT_MIN_ZOOM < 0.22f)
        assertEquals(MT_MAX_ZOOM, mtFitZoom(4000, 400), 0.0001f)
    }

    // ───────────── clear map ─────────────

    @Test fun `clear empties map state and blocks fallback until new selection`() {
        val open = mutableSetOf<String>()
        mtExpandAll(open, root)
        mtApplyClear(open)
        assertTrue(open.isEmpty())
        // Cleared + no selection: empty/select state, last-viewed must not resurrect.
        assertNull(mtStartId(omniId = null, mtFor = MT_CLEARED_ID, fallbackId = "CON:x"))
        // Explicit new selection overrides the cleared sentinel.
        assertEquals("CON:y", mtStartId(omniId = "CON:y", mtFor = MT_CLEARED_ID, fallbackId = "CON:x"))
        // Never cleared: fallback loads as before.
        assertEquals("CON:x", mtStartId(omniId = null, mtFor = null, fallbackId = "CON:x"))
        assertEquals("CON:x", mtStartId(omniId = null, mtFor = "CON:z", fallbackId = "CON:x"))
    }

    // ───────────── pinch zoom (problem 8) ─────────────

    @Test fun `pinch keeps the focal content point under the fingers`() {
        // Start: zoom 0.5, scrolled 300, pan 200, fingers at viewport x=250, y=900
        // (scroller coords), span 200. Content point: ((300+250-200)/0.5, 900/0.5).
        val session = MtPinchZoom(0.5f, startScrollX = 300, pan = 200, 250f, 900f, 200f)
        assertEquals(700f, session.contentX, 0.001f)
        assertEquals(1800f, session.contentY, 0.001f)
        // Fingers spread to span 400 (zoom 1.0) and drift to (270, 940).
        val t = session.update(270f, 940f, 400f)
        assertEquals(1.0f, t.zoom, 0.001f)
        // Transient: pan + tx + cx*zoom - startScrollX == focusX (point under fingers).
        assertEquals(270f, 200 + t.translationX + session.contentX * t.zoom - 300, 0.001f)
        assertEquals(940f, t.translationY + session.contentY * t.zoom, 0.001f)
        // Commit reproduces the same position with layout + scroll only:
        // pan + cx*zoom - scrollX == focusX, and page scroll absorbs the y shift.
        assertEquals(270, 200 + Math.round(session.contentX * t.zoom) - t.scrollX)
        assertEquals(Math.round(session.contentY * t.zoom) - 940, t.pageScrollDeltaY)
    }

    @Test fun `pinch zoom clamps and still tracks the focal point at the limit`() {
        val session = MtPinchZoom(1.0f, startScrollX = 0, pan = 100, 300f, 500f, 100f)
        val t = session.update(300f, 500f, 10_000f)   // far past MT_MAX_ZOOM
        assertEquals(MT_MAX_ZOOM, t.zoom, 0.001f)
        assertEquals(300f, 100 + t.translationX + session.contentX * t.zoom, 0.001f)
        val t2 = session.update(300f, 500f, 1f)       // far below MT_MIN_ZOOM
        assertEquals(MT_MIN_ZOOM, t2.zoom, 0.001f)
        assertTrue(t2.scrollX >= 0)
    }

    @Test fun `button zoom session anchors at the viewport centre with no page shift`() {
        val session = MtPinchZoom(0.4f, startScrollX = 500, pan = 200, 200f, 0f, 1f)
        val t = session.update(200f, 0f, 1.25f)       // one +Zoom step
        assertEquals(0.5f, t.zoom, 0.001f)
        assertEquals(0, t.pageScrollDeltaY)
        // Centre content point stays centred after commit.
        assertEquals(200, 200 + Math.round(session.contentX * t.zoom) - t.scrollX)
    }

    // ───────────── connector culling (problem 10) ─────────────

    @Test fun `segments cull against the visible clip plus margin`() {
        // Clip 1000..2000 x 0..1000, margin 100.
        assertTrue(mtSegmentVisible(1500f, 500f, 1600f, 600f, 1000f, 0f, 2000f, 1000f, 100f))
        // Just outside but within margin: kept, so a short scroll still has wires.
        assertTrue(mtSegmentVisible(2050f, 500f, 2100f, 500f, 1000f, 0f, 2000f, 1000f, 100f))
        // Far away on a huge expanded canvas: culled from the recording.
        assertFalse(mtSegmentVisible(9000f, 20000f, 9100f, 20100f, 1000f, 0f, 2000f, 1000f, 100f))
        assertFalse(mtSegmentVisible(1500f, 5000f, 1500f, 5100f, 1000f, 0f, 2000f, 1000f, 100f))
        // Long segment crossing the clip is kept even with both ends outside.
        assertTrue(mtSegmentVisible(0f, 500f, 9000f, 500f, 1000f, 0f, 2000f, 1000f, 0f))
    }

    // ───────────── share formats (problem 9) ─────────────

    private val shareStages = listOf(
        MtStage(
            "def", "Definition", "Definition", "Day 1",
            listOf(
                MtBranch(
                    "Fever <b>high</b>", "Temp {{above 38.5}} see ⟦CON:x|Malaria⟧.", "Needs review",
                    listOf(MtBranch("Rigors", "Shaking chills.", ""))
                ),
                MtBranch("Shock", "", "", warn = true)
            )
        )
    )

    @Test fun `interactive html is self contained expandable and escaped`() {
        val html = mtInteractiveHtml("Acute <Fever>", shareStages)
        assertTrue(html.contains("<details"))
        assertTrue(html.contains("Expand all"))
        assertFalse(html.contains("http://"))
        assertFalse(html.contains("https://"))
        assertFalse(html.contains("<b>high</b>"))            // card markup not injected raw
        assertTrue(html.contains("Acute &lt;Fever&gt;"))     // title escaped
        assertTrue(html.contains("class=\"added\""))         // needs-review dotted marker kept
        assertTrue(html.contains("above 38.5"))
        assertTrue(html.contains("Temp <span"))              // spaces around the span kept
        assertTrue(html.contains("</span> see"))
        assertTrue(html.contains("Malaria"))                 // link rendered as label
        assertFalse(html.contains("⟦"))
        assertFalse(html.contains("{{"))
    }

    @Test fun `outline nests branches and marks needs review`() {
        val outline = mtOutlineText("Fever", shareStages)
        assertTrue(outline.contains("1. Definition [Day 1]"))
        assertTrue(outline.contains("  - Fever high"))
        assertTrue(outline.contains("    - Rigors"))
        assertTrue(outline.contains("[needs review]"))
        assertTrue(outline.contains("[warning]"))
        assertFalse(outline.contains("{{"))
        assertFalse(outline.contains("⟦"))
    }

    @Test fun `share file name and bitmap scale are capped`() {
        assertEquals("Acute-Fever-mind-map.html", mtShareFileName("Acute Fever!", "html"))
        assertEquals("care-path-mind-map.png", mtShareFileName("!!!", "png"))
        // Small canvas: no upscale, no shrink.
        assertEquals(1f, mtBitmapScale(800, 600, 4096, 12_000_000L), 0.001f)
        // Expand-all canvas: long edge and pixel caps both honoured.
        val s = mtBitmapScale(12_000, 29_000, 4096, 12_000_000L)
        assertTrue(29_000 * s <= 4096f)
        assertTrue(12_000.0 * s * 29_000.0 * s <= 12_000_001.0)
        assertEquals(1f, mtBitmapScale(0, 0, 4096, 12_000_000L), 0.001f)
    }

    // ───────────── map loading placeholder (v56 problem 9) ─────────────

    @Test fun `loading skeleton mirrors root and blocks within host width`() {
        assertTrue(MT_LOADING_ROOT_FRACTION in 0.5f..1f)
        assertEquals(3, MT_LOADING_BLOCK_FRACTIONS.size)
        MT_LOADING_BLOCK_FRACTIONS.forEach { fraction ->
            assertTrue(fraction in 0.3f..1f)
            assertTrue(fraction < MT_LOADING_ROOT_FRACTION)
        }
    }

    @Test fun `loading label names the condition when known`() {
        assertEquals("Loading the mind map for Asthma", mtLoadingLabel("Asthma"))
        assertEquals("Loading the mind map for Asthma", mtLoadingLabel("  Asthma  "))
        assertEquals("Loading the mind map", mtLoadingLabel(null))
        assertEquals("Loading the mind map", mtLoadingLabel("  "))
    }
}
