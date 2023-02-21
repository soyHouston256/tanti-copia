package com.tanti.tantiapp.ui.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.tanti.tantiapp.databinding.ActivityBudgetCreateBinding
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.R
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.data.model.BudgetTypeModel
import com.tanti.tantiapp.shared.utils.*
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

        intent.extras?.let {
            val budgetSelected = it.getSerializable("budget") as BudgetModel
            budgetViewModel.id.postValue(budgetSelected.id)
            budgetViewModel.name.postValue(budgetSelected.name)
            budgetViewModel.amount.postValue(budgetSelected.amount.toRound())

            val budgetType = BUDGET_TYPES_LIST.find { b -> b.id == budgetSelected.budget_type }
            budgetViewModel.budgetType.postValue(BudgetTypeModel(id = budgetType?.id))
            binding.selectType.setText(budgetType?.name, false)
            binding.toolbarBudgetCreate.title = "Editar Categoría"
            binding.btnCreateBudget.text = "Actualizar Categoría"
        }

        binding.selectType.cornerRounded()

        val budgetTypes = BUDGET_TYPES_LIST
        val arrayAdapter: ArrayAdapter<BudgetTypeModel> = ArrayAdapter<BudgetTypeModel>(this, android.R.layout.simple_dropdown_item_1line, budgetTypes)
        (binding.selectType as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
        binding.selectType.setOnItemClickListener { _, _, position, _ ->
            budgetViewModel.budgetType.postValue(arrayAdapter.getItem(position))
        }

        binding.btnCreateBudget.setOnClickListener {
            GlobalScope.launch (Dispatchers.Main){
                binding.txtDescriptionLayout.isErrorEnabled = false
                binding.txtAmountLayout.isErrorEnabled = false
                binding.selectTypeLayout.isErrorEnabled = false

                if (budgetViewModel.name.value.isNullOrEmpty()) {
                    binding.txtDescriptionLayout.error = "Descripción no válida"
                    binding.txtDescriptionLayout.requestFocus()
                }
                else if (budgetViewModel.amount.value?.toCleanDouble()!! <= 0.0) {
                    binding.txtAmountLayout.error = "Monto no válido"
                    binding.txtAmountLayout.requestFocus()
                }
                else if (budgetViewModel.budgetType.value == null) {
                    binding.selectTypeLayout.error = "Tipo no válido"
                    binding.selectTypeLayout.requestFocus()
                }
                else {
                    saveBudget()
                }
            }
        }
    }

    suspend fun saveBudget () {
        runBlocking {
            val job = launch {
                if (budgetViewModel.id.value?.isNotEmpty()!!) budgetViewModel.update()
                else budgetViewModel.create()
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