package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.*
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.domain.CreateNewUserUseCase
import com.tanti.tantiapp.domain.GetUserUseCase
import com.tanti.tantiapp.domain.UpdateNewUserUseCase
import com.tanti.tantiapp.shared.utils.AppPreferences
import com.tanti.tantiapp.shared.utils.print
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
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
    val userUpdateLoading: MutableLiveData<Boolean> = MutableLiveData<Boolean>()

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
        userUpdateLoading.value = true
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val result = updateNewUserUseCase(user)
                }
                job.join()
                userUpdateLoading.value = false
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