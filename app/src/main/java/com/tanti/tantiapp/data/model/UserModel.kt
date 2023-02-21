package com.tanti.tantiapp.data.model

data class UserModel (
    val id: Int? = null,
    val email: String? = null,
    val name: String? = null,
    val recurring_expense: Int? = null,
    var amount_monthly: Double? = null,
)