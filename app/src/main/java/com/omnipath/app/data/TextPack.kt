package com.omnipath.app.data

import com.omnipath.app.core.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.util.Log
import java.io.ByteArrayOutputStream
import java.util.zip.DataFormatException
import java.util.zip.Inflater

/**
 * Reader for the packed text format written by tools/textpack.py (documented there once):
 * one zlib stream per entity, compressed with a shared preset dictionary, holding the
 * entity's section texts separated by U+001E in `pack_idx` order.
 */
internal object TextPack {
    private const val SEP = '\u001e'

    /**
     * The texts of one pack, in pack_idx order. [dictionary] is the preset dictionary the pack was
     * built with. A corrupt or truncated stream yields whatever decoded cleanly, with a single
     * [CONTENT_UNAVAILABLE] entry appended if nothing did — never an exception, because this runs
     * underneath every entity page.
     */
    fun unpack(blob: ByteArray, dictionary: ByteArray): List<String> {
        val inflater = Inflater()
        val out = ByteArrayOutputStream(blob.size * 4)
        try {
            inflater.setInput(blob)
            val buffer = ByteArray(8192)
            while (!inflater.finished()) {
                val n = inflater.inflate(buffer)
                when {
                    n > 0 -> out.write(buffer, 0, n)
                    inflater.needsDictionary() -> inflater.setDictionary(dictionary)
                    else -> break   // truncated stream: return what was read
                }
            }
        } catch (e: DataFormatException) {
            Log.e("TextPack", "corrupt pack (${blob.size} bytes), returning partial text", e)
        } catch (e: IllegalArgumentException) {
            // setDictionary() rejects a dictionary whose Adler-32 does not match the stream.
            Log.e("TextPack", "wrong preset dictionary for pack (${blob.size} bytes)", e)
        } finally {
            inflater.end()
        }
        val text = out.toString(Charsets.UTF_8.name())
        return if (text.isEmpty()) listOf(CONTENT_UNAVAILABLE) else text.split(SEP)
    }
}
