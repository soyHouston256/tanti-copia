package com.tanti.tantiapp.ui.view

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.tanti.tantiapp.R
import com.tanti.tantiapp.ui.viewmodel.SourceViewModel
import com.tanti.tantiapp.shared.utils.onTextChangedFormat
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.Observer
import com.tanti.tantiapp.data.model.SourceModel
import com.tanti.tantiapp.databinding.ActivityIncomeCreateBinding
import com.tanti.tantiapp.ui.viewmodel.IncomeViewModel
import com.tanti.tantiapp.shared.utils.cornerRounded
import com.tanti.tantiapp.shared.utils.toCleanDouble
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

        intent.extras?.let {
            incomeViewModel.date.postValue(it.getString("date"))
        }

        binding.lifecycleOwner = this
        binding.incomeViewModel = incomeViewModel
        binding.txtAmount.onTextChangedFormat()

        setSupportActionBar(binding.toolbarIncomeCreate)
        supportActionBar?.let {
            it.setDisplayHomeAsUpEnabled(true)
            it.setHomeAsUpIndicator(R.drawable.ic_baseline_arrow_back_24)
        }

        sourceViewModel.all()

        binding.selectSource.cornerRounded()

        sourceViewModel.sourcesModel.observe(this, Observer {
            val arrayAdapter: ArrayAdapter<SourceModel> = ArrayAdapter<SourceModel>(this, android.R.layout.simple_dropdown_item_1line, it)
            (binding.selectSource as? MaterialAutoCompleteTextView)?.setAdapter(arrayAdapter)
            binding.selectSource.setOnItemClickListener { _, _, position, _ ->
                incomeViewModel.source.postValue(arrayAdapter.getItem(position))
            }
        })

        binding.btnCreateIncome.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main){ // launches coroutine in main thread
                binding.txtDescriptionLayout.isErrorEnabled = false
                binding.txtAmountLayout.isErrorEnabled = false
                binding.selectSourceLayout.isErrorEnabled = false

                if (incomeViewModel.name.value.isNullOrEmpty()) {
                    binding.txtDescriptionLayout.error = "Descripción no válida"
                    binding.txtDescriptionLayout.requestFocus()
                }
                else if (incomeViewModel.amount.value?.toCleanDouble()!! <= 0.0) {
                    binding.txtAmountLayout.error = "Monto no válido"
                    binding.txtAmountLayout.requestFocus()
                }
                else if (incomeViewModel.source.value == null) {
                    binding.selectSourceLayout.error = "Cuenta no válida"
                    binding.selectSourceLayout.requestFocus()
                }
                else {
                    saveIncome()
                }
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