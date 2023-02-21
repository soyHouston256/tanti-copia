package com.tanti.tantiapp.ui.view

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.tanti.tantiapp.R
import com.tanti.tantiapp.databinding.ActivityExpenseCreateBinding
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import com.tanti.tantiapp.ui.viewmodel.SourceViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.Observer
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.shared.utils.*
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class ExpenseCreateActivity : AppCompatActivity() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: ActivityExpenseCreateBinding
    private val binding get() = _binding!!
    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val sourceViewModel: SourceViewModel by viewModels()
    private val budgetViewModel : BudgetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityExpenseCreateBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        intent.extras?.let {
            expenseViewModel.date.postValue(it.getString("date"))
        }

        binding.lifecycleOwner = this
        binding.expenseViewModel = expenseViewModel
        binding.txtAmount.onTextChangedFormat()

        setSupportActionBar(binding.toolbarExpenseCreate)
        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
            it.setHomeAsUpIndicator(R.drawable.ic_baseline_arrow_back_24)
        }

        sourceViewModel.all()
        budgetViewModel.all()

        binding.selectCategory.cornerRounded()
        binding.selectSource.cornerRounded()

        sourceViewModel.sourcesModel.observe(this, Observer {
            val arrayAdapter: ArrayAdapter<SourceModel> = ArrayAdapter<SourceModel>(this, android.R.layout.simple_dropdown_item_1line, it)
            (binding.selectSource as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
            binding.selectSource.setOnItemClickListener { _, _, position, _ ->
                expenseViewModel.source.postValue(arrayAdapter.getItem(position))
            }

            val lastSourceId = AppPreferences(sharedPreferences).getLastSource()
            if (lastSourceId != 0) {
                val lastSource = it.find { source -> source.id == lastSourceId }
                binding.selectSource.setText(lastSource?.name, false)
                expenseViewModel.source.postValue(lastSource)
            }
        })

        budgetViewModel.budgetModel.observe(this, Observer {
            val arrayAdapter: ArrayAdapter<BudgetModel> = ArrayAdapter<BudgetModel>(this, android.R.layout.simple_dropdown_item_1line, it)
            (binding.selectCategory as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
            binding.selectCategory.setOnItemClickListener { _, _, position, _ ->
                expenseViewModel.budget.postValue(arrayAdapter.getItem(position))
            }
        })

        binding.btnCreateExpense.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main){
                binding.selectCategoryLayout.isErrorEnabled = false
                binding.txtDescriptionLayout.isErrorEnabled = false
                binding.txtAmountLayout.isErrorEnabled = false
                binding.selectSourceLayout.isErrorEnabled = false

                if (expenseViewModel.budget.value == null) {
                    binding.selectCategoryLayout.error = "Categoría no válida"
                    binding.selectCategoryLayout.requestFocus()
                }
                else if (expenseViewModel.name.value.isNullOrEmpty()) {
                    binding.txtDescriptionLayout.error = "Descripción no válida"
                    binding.txtDescriptionLayout.requestFocus()
                }
                else if (expenseViewModel.amount.value?.toCleanDouble()!! <= 0.0) {
                    binding.txtAmountLayout.error = "Monto no válido"
                    binding.txtAmountLayout.requestFocus()
                }
                else if (expenseViewModel.source.value == null) {
                    binding.selectSourceLayout.error = "Cuenta no válida"
                    binding.selectSourceLayout.requestFocus()
                }
                else {
                    saveExpense()
                }
            }
        }
    }

    suspend fun saveExpense () {
        runBlocking {
            val job = launch {
                expenseViewModel.create()
            }
            job.join()
            val intent = Intent()
            setResult(RESULT_OK, intent)
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            android.R.id.home -> finish()
            else -> super.onOptionsItemSelected(item)
        }
        return super.onOptionsItemSelected(item)
    }

}