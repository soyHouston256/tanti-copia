package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.CreateBudgetUseCase
import com.tanti.tantiapp.domain.GetBudgetUseCase
import com.tanti.tantiapp.utils.print
import com.tanti.tantiapp.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudgetUseCase: GetBudgetUseCase,
    private val createBudgetUseCase: CreateBudgetUseCase
): ViewModel() {
    val budgetModel: MutableLiveData<List<BudgetModel>> = MutableLiveData<List<BudgetModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val source: MutableLiveData<SourceModel> = MutableLiveData<SourceModel>()

    fun all() {
        viewModelScope.launch {
            val result = getBudgetUseCase()
            budgetModel.postValue(result!!)
            "result: $result".print()
        }
    }

    fun create () {
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val budget = BudgetModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        source = source.value?.id
                    )
                    val result = createBudgetUseCase(budget)
                    "budget saved: $result".print()
                }
                job.join()
            }
        }
    }
}