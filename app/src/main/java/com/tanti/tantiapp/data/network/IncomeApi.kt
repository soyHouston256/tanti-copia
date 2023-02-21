package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.IncomeModel


interface IncomeApi {
    suspend fun all(date: String): List<IncomeModel>
    suspend fun create(income: IncomeModel): IncomeModel
    suspend fun delete(id: String): IncomeModel
}