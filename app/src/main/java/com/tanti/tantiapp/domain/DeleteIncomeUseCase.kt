package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.IncomeRepository
import com.tanti.tantiapp.data.model.IncomeModel
import javax.inject.Inject

class DeleteIncomeUseCase @Inject constructor(
    private val repository: IncomeRepository
){
    suspend operator fun invoke(id: String): IncomeModel = repository.delete(id)
}