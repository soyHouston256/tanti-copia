package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.*
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.BudgetTypeModel
import com.tanti.tantiapp.domain.CreateBudgetUseCase
import com.tanti.tantiapp.domain.GetBudgetUseCase
import com.tanti.tantiapp.domain.UpdateBudgetUseCase
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudgetUseCase: GetBudgetUseCase,
    private val createBudgetUseCase: CreateBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase
): ViewModel() {
    val budgetModel: MutableLiveData<List<BudgetModel>> = MutableLiveData<List<BudgetModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val id: MutableLiveData<String> = MutableLiveData<String>("")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val budgetType: MutableLiveData<BudgetTypeModel> = MutableLiveData<BudgetTypeModel>()
    val loading: MutableLiveData<Boolean> = MutableLiveData<Boolean>(false)

    val isEmpty = budgetModel.map { budget -> budget.isEmpty() }
    val IsValidate = Transformations.switchMap(name) { name ->
        Transformations.map(amount) { amount ->
            name.isNotEmpty() && amount.toCleanDouble() > 0.0
        }
    }

    fun all() {
        viewModelScope.launch {
            val result = getBudgetUseCase()
            budgetModel.postValue(result!!)
        }
    }

    fun create () {
        loading.postValue(true)
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val budget = BudgetModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        budget_type = budgetType.value?.id
                    )
                    createBudgetUseCase(budget)
//                    loading.postValue(false)
                }
                job.join()
            }
        }
    }

    fun update () {
        loading.postValue(true)
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val budget = BudgetModel(
                        id = id.value,
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        budget_type = budgetType.value?.id
                    )
                    updateBudgetUseCase(budget)
//                    loading.postValue(false)
                }
                job.join()
            }
        }
    }
}