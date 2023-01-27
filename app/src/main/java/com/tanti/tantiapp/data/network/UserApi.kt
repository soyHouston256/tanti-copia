package com.tanti.tantiapp.data.network

import com.tanti.tantiapp.data.model.UserModel

interface UserApi {
    suspend fun update(user: UserModel): UserModel
    suspend fun create(): UserModel
    suspend fun find(): UserModel
}