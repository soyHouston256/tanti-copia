package com.tanti.tantiapp.ui.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.databinding.ActivityBudgetCreateBinding
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.SourceViewModel
import com.tanti.tantiapp.utils.onTextChangedFormat
import androidx.lifecycle.Observer
import com.tanti.tantiapp.R
import com.tanti.tantiapp.data.model.BudgetTypeModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class BudgetCreateActivity : AppCompatActivity() {
    private lateinit var _binding: ActivityBudgetCreateBinding
    private val binding get() = _binding!!
    private val budgetViewModel: BudgetViewModel by viewModels()
    private val sourceViewModel: SourceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityBudgetCreateBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.lifecycleOwner = this
        binding.budgetViewModel = budgetViewModel
        binding.txtAmount.onTextChangedFormat()

        setSupportActionBar(binding.toolbarBudgetCreate)
        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
            it.setHomeAsUpIndicator(R.drawable.ic_baseline_arrow_back_24)
        }


        val budgetTypes = arrayOf(BudgetTypeModel(id = 1, name =  "Gasto Fijo"), BudgetTypeModel(id = 2, name =  "Gasto Variable"))
        val arrayAdapter: ArrayAdapter<BudgetTypeModel> = ArrayAdapter<BudgetTypeModel>(this, android.R.layout.simple_dropdown_item_1line, budgetTypes)
        (binding.selectType as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
        binding.selectType.setOnItemClickListener { _, _, position, _ ->
            budgetViewModel.budgetType.postValue(arrayAdapter.getItem(position))
        }

        binding.btnCreateBudget.setOnClickListener {
            GlobalScope.launch (Dispatchers.Main){ // launches coroutine in main thread
                saveBudget()
            }
        }
    }

    suspend fun saveBudget () {
        runBlocking {
            val job = launch {
                budgetViewModel.create()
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