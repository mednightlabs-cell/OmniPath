package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.Deflater

class TextPackTest {

    private val dictionary = "clinical features diagnosis treatment ".toByteArray()

    /** Mirrors tools/textpack.py: one zlib stream, preset dictionary, U+001E between sections. */
    private fun pack(sections: List<String>, dict: ByteArray?): ByteArray {
        val deflater = Deflater(Deflater.BEST_COMPRESSION)
        dict?.let { deflater.setDictionary(it) }
        deflater.setInput(sections.joinToString("\u001e").toByteArray(Charsets.UTF_8))
        deflater.finish()
        val out = ByteArrayOutputStream()
        val buf = ByteArray(4096)
        while (!deflater.finished()) out.write(buf, 0, deflater.deflate(buf))
        deflater.end()
        return out.toByteArray()
    }

    @Test
    fun `round trips sections in pack order`() {
        val sections = listOf("Clinical features", "Diagnosis", "Treatment")
        assertEquals(sections, TextPack.unpack(pack(sections, dictionary), dictionary))
    }

    @Test
    fun `preserves empty sections so pack_idx stays aligned`() {
        val sections = listOf("First", "", "Third")
        val unpacked = TextPack.unpack(pack(sections, dictionary), dictionary)
        assertEquals(3, unpacked.size)
        assertEquals("", unpacked[1])
    }

    @Test
    fun `handles unicode content`() {
        val sections = listOf("Fever \u226538\u00b0C", "Plasmodium falciparum \u2014 thick film")
        assertEquals(sections, TextPack.unpack(pack(sections, dictionary), dictionary))
    }

    @Test
    fun `truncated stream does not throw`() {
        val full = pack(listOf("Clinical features", "Diagnosis"), dictionary)
        val truncated = full.copyOf(full.size / 2)
        val unpacked = TextPack.unpack(truncated, dictionary)   // must not raise
        assertTrue(unpacked.isNotEmpty())
    }

    @Test
    fun `garbage blob returns the unavailable notice instead of crashing`() {
        val garbage = byteArrayOf(0x00, 0x7F, 0x42, 0x13, 0x37, 0x00, 0x01)
        assertEquals(listOf(CONTENT_UNAVAILABLE), TextPack.unpack(garbage, dictionary))
    }

    @Test
    fun `empty blob returns the unavailable notice`() {
        assertEquals(listOf(CONTENT_UNAVAILABLE), TextPack.unpack(ByteArray(0), dictionary))
    }
}
