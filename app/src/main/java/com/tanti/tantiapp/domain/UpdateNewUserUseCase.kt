package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.UserRepository
import com.tanti.tantiapp.data.model.UserModel
import javax.inject.Inject

class UpdateNewUserUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(user: UserModel): UserModel? = repository.update(user)
}