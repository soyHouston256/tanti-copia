package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.ExpenseRepository
import com.tanti.tantiapp.data.model.ExpenseModel
import javax.inject.Inject

class CreateExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
){
    suspend operator fun invoke(expense: ExpenseModel): ExpenseModel = repository.create(expense)
}