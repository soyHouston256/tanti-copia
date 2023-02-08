package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.CreateIncomeUseCase
import com.tanti.tantiapp.domain.GetIncomesUseCase
import com.tanti.tantiapp.utils.print
import com.tanti.tantiapp.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val getIncomesUseCase: GetIncomesUseCase,
    private val createIncomeUseCase: CreateIncomeUseCase
): ViewModel() {
    val incomesModel: MutableLiveData<List<IncomeModel>> = MutableLiveData<List<IncomeModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val source: MutableLiveData<SourceModel> = MutableLiveData<SourceModel>()

    val isEmpty = incomesModel.map { income -> income.isEmpty() }

    fun all() {
        viewModelScope.launch {
            val result = getIncomesUseCase()
            incomesModel.postValue(result!!)
            "result: $result".print()
        }
    }

    fun create () {
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val income = IncomeModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        source = source.value?.id,
                    )
                    val result = createIncomeUseCase(income)
                    "income saved: $result".print()
                }
                job.join()
            }
        }
    }
}