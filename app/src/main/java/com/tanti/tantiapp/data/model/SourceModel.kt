package com.tanti.tantiapp.data.model

data class SourceModel(
    val id: Int? = null,
    val name: String? = null,
) {
    override fun toString(): String {
        return this.name!!
    }
}