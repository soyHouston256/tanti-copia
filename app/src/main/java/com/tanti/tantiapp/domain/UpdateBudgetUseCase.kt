package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.BudgetRepository
import com.tanti.tantiapp.data.model.BudgetModel
import javax.inject.Inject

class UpdateBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository
){
    suspend operator fun invoke(expense: BudgetModel): BudgetModel = repository.update(expense)
}