package com.pathogenguide.app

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
}
