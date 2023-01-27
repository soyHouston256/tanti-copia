package com.tanti.tantiapp.data

import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.data.network.UserApi
import com.tanti.tantiapp.data.network.UserService
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val api: UserService
): UserApi {

    override suspend fun update(user: UserModel): UserModel {
        return api.update(user)
    }

    override suspend fun create(): UserModel {
        return api.create()
    }

    override suspend fun find(): UserModel {
        return api.find()
    }
}