package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.CreateIncomeUseCase
import com.tanti.tantiapp.domain.DeleteExpenseUseCase
import com.tanti.tantiapp.domain.DeleteIncomeUseCase
import com.tanti.tantiapp.domain.GetIncomesUseCase
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val getIncomesUseCase: GetIncomesUseCase,
    private val createIncomeUseCase: CreateIncomeUseCase,
    private val deleteIncomeUseCase: DeleteIncomeUseCase,
    ): ViewModel() {
    val incomesModel: MutableLiveData<List<IncomeModel>> = MutableLiveData<List<IncomeModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val source: MutableLiveData<SourceModel> = MutableLiveData<SourceModel>()
    val date: MutableLiveData<String> = MutableLiveData<String>("")
    val loading: MutableLiveData<Boolean> = MutableLiveData<Boolean>(false)

    val isEmpty = incomesModel.map { income -> income.isEmpty() }

    fun all(date: String) {
        viewModelScope.launch {
            val result = getIncomesUseCase(date)
            incomesModel.postValue(result!!)
        }
    }

    fun create () {
        loading.postValue(true)
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val income = IncomeModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        source = source.value?.id,
                        date = date.value
                    )
                    createIncomeUseCase(income)
//                    loading.postValue(false)
                }
                job.join()
            }
        }
    }

    fun delete (id: String) {
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    deleteIncomeUseCase(id)
                }
                job.join()
            }
        }
    }
}