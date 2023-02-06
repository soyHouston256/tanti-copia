package com.tanti.tantiapp.data.network

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.utils.print
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SourceService @Inject constructor() {
    companion object {
        const val TAG = "SourceService"
    }

    suspend fun all(): List<SourceModel> {
        return withContext(Dispatchers.IO) {
            val db = Firebase.firestore
            val sources: List<SourceModel> = db.collection("sources").get().await().documents.mapNotNull { doc ->
                doc.toObject(SourceModel::class.java) }
            sources
        }
    }
}