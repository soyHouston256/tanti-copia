package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.IncomeModel


interface IncomeApi {
    suspend fun all(): List<IncomeModel>
    suspend fun create(income: IncomeModel): IncomeModel
}