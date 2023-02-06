package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.data.network.SourceApi
import com.tanti.tantiapp.data.network.SourceService
import javax.inject.Inject

class SourceRepository @Inject constructor(
    private val api: SourceService
): SourceApi {
    override suspend fun all(): List<SourceModel> {
        return api.all()
    }
}