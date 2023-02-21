package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.network.ExpenseApi
import com.tanti.tantiapp.data.network.ExpenseService
import javax.inject.Inject

class ExpenseRepository @Inject constructor(
    private val api: ExpenseService
): ExpenseApi {
    override suspend fun all(date: String): List<ExpenseModel> {
        return api.all(date)
    }

    override suspend fun create(expense: ExpenseModel): ExpenseModel {
        return api.create(expense)
    }

    override suspend fun delete(id: String): ExpenseModel {
        return api.delete(id)
    }
}