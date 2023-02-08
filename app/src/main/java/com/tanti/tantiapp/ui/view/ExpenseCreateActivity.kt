package com.tanti.tantiapp.ui.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.tanti.tantiapp.R
import com.tanti.tantiapp.databinding.ActivityExpenseCreateBinding
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import com.tanti.tantiapp.ui.viewmodel.SourceViewModel
import com.tanti.tantiapp.utils.onTextChangedFormat
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.Observer
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.ui.view.adapters.BudgetAdapter
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import kotlinx.coroutines.*

@AndroidEntryPoint
class ExpenseCreateActivity : AppCompatActivity() {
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

        sourceViewModel.sourcesModel.observe(this, Observer {
            val arrayAdapter: ArrayAdapter<SourceModel> = ArrayAdapter<SourceModel>(this, android.R.layout.simple_dropdown_item_1line, it)
            (binding.selectAccount as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
            binding.selectAccount.setOnItemClickListener { _, _, position, _ ->
                expenseViewModel.source.postValue(arrayAdapter.getItem(position))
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
            GlobalScope.launch(Dispatchers.Main){ // launches coroutine in main thread
                saveExpense()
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