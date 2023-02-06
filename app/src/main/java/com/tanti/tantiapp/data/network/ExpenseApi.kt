package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.ExpenseModel

interface ExpenseApi {
    suspend fun all(): List<ExpenseModel>
    suspend fun create(expense: ExpenseModel): ExpenseModel
}