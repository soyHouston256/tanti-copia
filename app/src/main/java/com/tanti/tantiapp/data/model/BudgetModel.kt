package com.tanti.tantiapp.data.model

data class BudgetModel (
    val id: String? = null,
    val name: String? = null,
    val amount: Double? = null,
    val budget_type: Int? = null,
) {
    override fun toString(): String {
        return this.name!!
    }
}