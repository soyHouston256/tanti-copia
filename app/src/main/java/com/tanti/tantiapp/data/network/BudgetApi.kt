package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.BudgetModel


interface BudgetApi {
    suspend fun all(): List<BudgetModel>
    suspend fun create(budget: BudgetModel): BudgetModel
    suspend fun update(budget: BudgetModel): BudgetModel
}