package com.tanti.tantiapp.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.CreateExpenseUseCase
import com.tanti.tantiapp.domain.GetExpensesUseCase
import com.tanti.tantiapp.utils.print
import com.tanti.tantiapp.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase,
    private val createExpenseUseCase: CreateExpenseUseCase
): ViewModel() {
    val expensesModel: MutableLiveData<List<ExpenseModel>> = MutableLiveData<List<ExpenseModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val source: MutableLiveData<SourceModel> = MutableLiveData<SourceModel>()
    val budget: MutableLiveData<BudgetModel> = MutableLiveData<BudgetModel>()

    val isEmpty = expensesModel.map { expenses -> expenses.isEmpty() }

    fun all() {
        viewModelScope.launch {
            val result = getExpensesUseCase()
            expensesModel.postValue(result!!)
            "result: $result".print()
        }
    }

    fun create () {
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val expense = ExpenseModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        source = source.value?.id,
                        budget = budget.value?.id
                    )
                    val result = createExpenseUseCase(expense)
                    "expense saved: $result".print()
                }
                job.join()
            }
        }
    }
}