package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.ExpenseModel

interface ExpenseApi {
    suspend fun all(date: String): List<ExpenseModel>
    suspend fun create(expense: ExpenseModel): ExpenseModel
    suspend fun delete(id: String): ExpenseModel
}