package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.*
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.domain.CreateNewUserUseCase
import com.tanti.tantiapp.domain.GetUserUseCase
import com.tanti.tantiapp.domain.UpdateNewUserUseCase
import com.tanti.tantiapp.utils.print
import com.tanti.tantiapp.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val updateNewUserUseCase: UpdateNewUserUseCase,
    private val createNewUserUseCase: CreateNewUserUseCase,
    private val getUserUseCase: GetUserUseCase
): ViewModel(){
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val amountIsValidate = amount.map { it.toCleanDouble() > 0.0 }
    val userModel: MutableLiveData<UserModel> = MutableLiveData<UserModel>()
    val userLoading: MutableLiveData<Boolean> = MutableLiveData<Boolean>()

    fun find () {
        userLoading.value = true
        viewModelScope.launch {
            val result = getUserUseCase()
            result?.let {
                userModel.postValue(it)
            }
        }
    }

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