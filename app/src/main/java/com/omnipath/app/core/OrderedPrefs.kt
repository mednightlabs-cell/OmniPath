package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.content.SharedPreferences
import org.json.JSONArray

/**
 * Ordered string lists in SharedPreferences. A StringSet does not keep its order across restarts,
 * which scrambled search history and recents, so lists are stored as a JSON array under "<key>_v2".
 * Lists saved by earlier versions as a StringSet under "<key>" are still read (unordered) and replaced on the next save.
 */
private const val SUFFIX = "_v2"

fun SharedPreferences.getOrderedList(key: String): List<String> {
    val json = getString(key + SUFFIX, null)
    if (json != null) {
        val array = JSONArray(json)
        return List(array.length()) { array.getString(it) }
    }
    return getStringSet(key, null)?.toList().orEmpty()
}

fun SharedPreferences.Editor.putOrderedList(key: String, values: Collection<String>): SharedPreferences.Editor =
    remove(key).putString(key + SUFFIX, JSONArray(values.toList()).toString())

fun SharedPreferences.Editor.removeOrderedList(key: String): SharedPreferences.Editor =
    remove(key).remove(key + SUFFIX)
