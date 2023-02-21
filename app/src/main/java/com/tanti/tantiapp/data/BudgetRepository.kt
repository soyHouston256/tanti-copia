package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.network.BudgetApi
import com.tanti.tantiapp.data.network.BudgetService
import javax.inject.Inject

class BudgetRepository @Inject constructor(
    private val api: BudgetService
): BudgetApi {
    override suspend fun all(): List<BudgetModel> {
        return api.all()
    }

    override suspend fun create(budget: BudgetModel): BudgetModel {
        return api.create(budget)
    }

    override suspend fun update(budget: BudgetModel): BudgetModel {
        return api.update(budget)
    }
}