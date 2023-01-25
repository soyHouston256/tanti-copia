package com.tanti.tantiapp.domain

import com.tanti.tantiapp.data.UserRepository
import com.tanti.tantiapp.data.model.UserModel
import javax.inject.Inject

class CreateNewUserUseCase @Inject constructor(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): UserModel? = repository.create()
}