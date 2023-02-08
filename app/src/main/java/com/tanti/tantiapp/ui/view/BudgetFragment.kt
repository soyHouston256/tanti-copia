package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.databinding.FragmentBudgetBinding
import com.tanti.tantiapp.ui.view.adapters.BudgetAdapter
import com.tanti.tantiapp.ui.view.adapters.ExpensesAdapter
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import com.tanti.tantiapp.utils.print
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BudgetFragment : Fragment() {
    private lateinit var _binding: FragmentBudgetBinding
    private val binding get() = _binding!!
    private val budgetViewModel : BudgetViewModel by viewModels()
    private var budgetList : List<BudgetModel> = emptyList()
    private lateinit var budgetAdapter: BudgetAdapter
    private val expenseViewModel : ExpenseViewModel by viewModels()
    private var TOTAL_EXPENSES = 0.0
    private var TOTAL_BUDGET = 0.0

    private val budgetCreateLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            budgetViewModel.all()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.lifecycleOwner = this
        binding.budgetViewModel = budgetViewModel

        budgetViewModel.all()
        expenseViewModel.all()

        expenseViewModel.expensesModel.observe(viewLifecycleOwner, Observer {
            TOTAL_EXPENSES = it.sumOf { expense -> expense.amount!! }

            binding.budgetTotal.text = "${TOTAL_BUDGET - TOTAL_EXPENSES}"
            binding.budgetProgress.progress = (TOTAL_BUDGET - TOTAL_EXPENSES).toInt()
        })

        budgetViewModel.budgetModel.observe(viewLifecycleOwner, Observer {
            budgetList = it
            TOTAL_BUDGET = budgetList.sumOf { budget -> budget.amount!! }
            binding.budgetLimit.text = "${TOTAL_BUDGET}"
            binding.budgetProgress.max = TOTAL_BUDGET.toInt()

            binding.budgetTotal.text = "${TOTAL_BUDGET - TOTAL_EXPENSES}"
            binding.budgetProgress.progress = (TOTAL_BUDGET - TOTAL_EXPENSES).toInt()

            budgetAdapter = BudgetAdapter(budgetList)
            binding.budgetList.adapter = budgetAdapter
        })

        binding.btnNewExpense.setOnClickListener {
            val intent = Intent(context, BudgetCreateActivity::class.java)
            budgetCreateLauncher.launch(intent)
        }

        return view
    }
}