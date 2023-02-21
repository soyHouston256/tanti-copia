package com.tanti.tantiapp.ui.view

import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.tanti.tantiapp.R
import com.tanti.tantiapp.data.model.BudgetTypeModel
import com.tanti.tantiapp.databinding.FragmentQuestion3Binding
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.shared.utils.AppPreferences
import com.tanti.tantiapp.shared.utils.onTextChangedFormat
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class Question3Fragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentQuestion3Binding
    private val binding get() = _binding!!
    private val budgetViewModel : BudgetViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuestion3Binding.inflate(inflater, container, false)
        val view = binding.root

        binding.lifecycleOwner = this
        binding.budgetViewModel = budgetViewModel

        binding.txtAmount.onTextChangedFormat()

        binding.btnNext.setOnClickListener {
            GlobalScope.launch (Dispatchers.Main){
                binding.txtDescriptionLayout.isErrorEnabled = false
                binding.txtAmountLayout.isErrorEnabled = false

                if (budgetViewModel.name.value.isNullOrEmpty()) {
                    binding.txtDescriptionLayout.error = "Descripción no válida"
                    binding.txtDescriptionLayout.requestFocus()
                }
                else if (budgetViewModel.amount.value?.toCleanDouble()!! <= 0.0) {
                    binding.txtAmountLayout.error = "Monto no válido"
                    binding.txtAmountLayout.requestFocus()
                }
                else {
                    budgetViewModel.budgetType.value = BudgetTypeModel(1)
                    saveBudget()
                }
            }
        }

        return view
    }

    suspend fun saveBudget () {
        runBlocking {
            val job = launch {
                budgetViewModel.create()
            }
            job.join()
            AppPreferences(sharedPreferences).setOnBoarding(4)
            findNavController().navigate(R.id.action_question3Fragment_to_doneFragment)
        }
    }
}