package com.pathogenguide.app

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
class AppData private constructor(val vocab: JSONObject, val knowledge: KnowledgeDb?, val paths: PathStore?) {

    fun close() {
        knowledge?.close()
        paths?.close()
    }

    companion object {
        /** Blocking: run off the main thread. */
        fun load(context: Context): AppData {
            val vocab = JSONObject(context.assets.open("vocabularies.json").bufferedReader().use { it.readText() })
            return AppData(vocab, KnowledgeDb.open(context), PathStore.open(context))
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
