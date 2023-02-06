package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.SourceRepository
import com.tanti.tantiapp.data.model.SourceModel
import javax.inject.Inject

class GetSourcesUseCase @Inject constructor(
    private val repository: SourceRepository
) {
    suspend operator fun invoke(): List<SourceModel>? = repository.all()
}