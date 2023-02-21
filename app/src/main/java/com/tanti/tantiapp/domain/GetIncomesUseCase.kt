package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.IncomeRepository
import com.tanti.tantiapp.data.model.IncomeModel
import javax.inject.Inject

class GetIncomesUseCase @Inject constructor(
    private val repository: IncomeRepository
){
    suspend operator fun invoke(date: String): List<IncomeModel>? = repository.all(date)
}