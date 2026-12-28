package com.omnipath.app.core

import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import org.json.JSONObject

/**
 * What the screens need from the bundled assets: the filter vocabularies and the knowledge database
 * (which holds every organism, condition and drug). Loaded once on a background thread; immutable afterwards.
 */
class AppData private constructor(
    val vocab: JSONObject,
    val knowledge: KnowledgeRepository?,
    val paths: PathStore?,
    /** The parsed specialty taxonomy (v60 Explore). Empty when the asset is missing or malformed. */
    val specialtyTaxonomy: SpecialtyTaxonomy
) {

    fun close() {
        knowledge?.close()
        paths?.close()
    }

    companion object {
        /** Blocking: run off the main thread. */
        fun load(context: Context): AppData {
            val vocab = try {
                JSONObject(context.assets.open("vocabularies.json").bufferedReader().use { it.readText() })
            } catch (e: Exception) {
                // Like the taxonomy below: a missing or malformed vocabularies asset must
                // degrade (organism filter groups/labels fall back to empty/raw ids via
                // optJSONObject) rather than fail the whole app load.
                android.util.Log.e("AppData", "vocabularies unavailable", e)
                JSONObject()
            }
            val taxonomy = try {
                SpecialtyTaxonomy.fromJsonObject(
                    JSONObject(context.assets.open("specialty_taxonomy.json").bufferedReader().use { it.readText() })
                )
            } catch (e: Exception) {
                // Specialty navigation is data-driven: a missing or malformed taxonomy asset must
                // degrade to "no specialty navigation" rather than fail the whole app load.
                android.util.Log.e("AppData", "specialty taxonomy unavailable", e)
                SpecialtyTaxonomy.empty()
            }
            return AppData(vocab, KnowledgeDb.open(context), PathStore.open(context), taxonomy)
        }
    }
}

/** Owns the [AppData] load so it survives configuration changes and is never repeated. */
class AppDataViewModel(app: Application) : AndroidViewModel(app) {
    val data: Deferred<AppData> = viewModelScope.async(Dispatchers.IO) { AppData.load(app) }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCleared() {
        if (data.isCompleted && !data.isCancelled) data.getCompleted().close()
    }
}
