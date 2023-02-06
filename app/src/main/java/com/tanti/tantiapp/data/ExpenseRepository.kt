package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.network.ExpenseApi
import com.tanti.tantiapp.data.network.ExpenseService
import javax.inject.Inject

class ExpenseRepository @Inject constructor(
    private val api: ExpenseService
): ExpenseApi {
    override suspend fun all(): List<ExpenseModel> {
        return api.all()
    }

    override suspend fun create(expense: ExpenseModel): ExpenseModel {
        return api.create(expense)
    }
}