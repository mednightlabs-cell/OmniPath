package com.pathogenguide.app

import java.io.ByteArrayOutputStream
import java.util.zip.Inflater

/**
 * Reader for the packed text format written by tools/textpack.py (documented there once):
 * one zlib stream per entity, compressed with a shared preset dictionary, holding the
 * entity's section texts separated by U+001E in `pack_idx` order.
 */
internal object TextPack {
    private const val SEP = '\u001e'

    /** The texts of one pack, in pack_idx order. [dictionary] is the preset dictionary the pack was built with. */
    fun unpack(blob: ByteArray, dictionary: ByteArray): List<String> {
        val inflater = Inflater()
        try {
            inflater.setInput(blob)
            val out = ByteArrayOutputStream(blob.size * 4)
            val buffer = ByteArray(8192)
            while (!inflater.finished()) {
                val n = inflater.inflate(buffer)
                when {
                    n > 0 -> out.write(buffer, 0, n)
                    inflater.needsDictionary() -> inflater.setDictionary(dictionary)
                    else -> break   // truncated stream: return what was read
                }
            }
            return out.toString(Charsets.UTF_8.name()).split(SEP)
        } finally {
            inflater.end()
        }
    }
}
