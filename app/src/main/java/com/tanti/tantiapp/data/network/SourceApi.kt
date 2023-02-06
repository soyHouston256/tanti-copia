package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.SourceModel

interface SourceApi {
    suspend fun all(): List<SourceModel>
}