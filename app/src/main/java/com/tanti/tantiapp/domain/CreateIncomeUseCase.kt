package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.IncomeRepository
import com.tanti.tantiapp.data.model.IncomeModel
import javax.inject.Inject

class CreateIncomeUseCase @Inject constructor(
    private val repository: IncomeRepository
){
    suspend operator fun invoke(income: IncomeModel): IncomeModel = repository.create(income)
}