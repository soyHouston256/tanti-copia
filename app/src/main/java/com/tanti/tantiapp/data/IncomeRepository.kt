package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.data.network.IncomeApi
import com.tanti.tantiapp.data.network.IncomeService
import javax.inject.Inject

class IncomeRepository @Inject constructor(
    private val api: IncomeService
): IncomeApi {
    override suspend fun all(date: String): List<IncomeModel> {
        return api.all(date)
    }

    override suspend fun create(income: IncomeModel): IncomeModel {
        return api.create(income)
    }

    override suspend fun delete(id: String): IncomeModel {
        return api.delete(id)
    }
}