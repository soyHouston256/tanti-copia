package com.tanti.tantiapp.ui.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.domain.CreateExpenseUseCase
import com.tanti.tantiapp.domain.DeleteExpenseUseCase
import com.tanti.tantiapp.domain.GetExpensesUseCase
import com.tanti.tantiapp.shared.utils.AppPreferences
import com.tanti.tantiapp.shared.utils.print
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val getExpensesUseCase: GetExpensesUseCase,
    private val createExpenseUseCase: CreateExpenseUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase,
    private val sharedPreferences: SharedPreferences
): ViewModel() {
    val expensesModel: MutableLiveData<List<ExpenseModel>> = MutableLiveData<List<ExpenseModel>>()
    val amount: MutableLiveData<String> = MutableLiveData<String>("0")
    val name: MutableLiveData<String> = MutableLiveData<String>("")
    val source: MutableLiveData<SourceModel> = MutableLiveData<SourceModel>()
    val budget: MutableLiveData<BudgetModel> = MutableLiveData<BudgetModel>()
    val date: MutableLiveData<String> = MutableLiveData<String>("")
    val loading: MutableLiveData<Boolean> = MutableLiveData<Boolean>(false)

    val isEmpty = expensesModel.map { expenses -> expenses.isEmpty() }

    fun all(date: String) {
        viewModelScope.launch {
            val result = getExpensesUseCase(date)
            expensesModel.postValue(result!!)
        }
    }

    fun create () {
        loading.postValue(true)
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    val expense = ExpenseModel(
                        id = UUID.randomUUID().toString(),
                        name = name.value,
                        amount = amount.value?.toCleanDouble(),
                        source = source.value?.id,
                        budget = budget.value?.id,
                        date = date.value
                    )
                    createExpenseUseCase(expense)
                    AppPreferences(sharedPreferences).setLastSource(source.value?.id!!)
//                    loading.postValue(true)
                }
                job.join()
            }
        }
    }

    fun delete (id: String) {
        viewModelScope.launch {
            runBlocking {
                val job = launch {
                    deleteExpenseUseCase(id)
                }
                job.join()
            }
        }
    }
}