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
import com.tanti.tantiapp.databinding.ActivityIncomeCreateBinding
import com.tanti.tantiapp.ui.view.adapters.BudgetAdapter
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.IncomeViewModel
import kotlinx.coroutines.*

@AndroidEntryPoint
class IncomeCreateActivity : AppCompatActivity() {
    private lateinit var _binding: ActivityIncomeCreateBinding
    private val binding get() = _binding!!
    private val incomeViewModel: IncomeViewModel by viewModels()
    private val sourceViewModel: SourceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityIncomeCreateBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.lifecycleOwner = this
        binding.incomeViewModel = incomeViewModel
        binding.txtAmount.onTextChangedFormat()

        setSupportActionBar(binding.toolbarIncomeCreate)
        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
            it.setHomeAsUpIndicator(R.drawable.ic_baseline_arrow_back_24)
        }

        sourceViewModel.all()
        sourceViewModel.sourcesModel.observe(this, Observer {
            val arrayAdapter: ArrayAdapter<SourceModel> = ArrayAdapter<SourceModel>(this, android.R.layout.simple_dropdown_item_1line, it)
            (binding.selectAccount as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
            binding.selectAccount.setOnItemClickListener { _, _, position, _ ->
                incomeViewModel.source.postValue(arrayAdapter.getItem(position))
            }
        })

        binding.btnCreateIncome.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main){ // launches coroutine in main thread
                saveIncome()
            }
        }
    }

    suspend fun saveIncome () {
        runBlocking {
            val job = launch {
                incomeViewModel.create()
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