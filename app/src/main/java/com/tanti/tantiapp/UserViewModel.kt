package com.tanti.tantiapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.domain.CreateNewUserUseCase
import com.tanti.tantiapp.domain.UpdateNewUserUseCase
import com.tanti.tantiapp.utils.print
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val updateNewUserUseCase: UpdateNewUserUseCase,
    private val createNewUserUseCase: CreateNewUserUseCase
): ViewModel(){
    fun update (user: UserModel) {
        viewModelScope.launch {
            val result = updateNewUserUseCase(user)
            result?.let {
                "result: $it".print()
            }
        }
    }

    fun create () {
        viewModelScope.launch {
            val result = createNewUserUseCase()
            result?.let {
                "result: $it".print()
            }
        }
    }
}