package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.databinding.FragmentExpensesBinding
import com.tanti.tantiapp.ui.view.adapters.BudgetAdapter
import com.tanti.tantiapp.ui.view.adapters.ExpensesAdapter
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExpensesFragment : Fragment() {
    private lateinit var _binding: FragmentExpensesBinding
    private val binding get() = _binding!!
    private val expenseViewModel : ExpenseViewModel by viewModels()
    private var expensesList : List<ExpenseModel> = emptyList()
    private lateinit var expensesAdapter: ExpensesAdapter
    private val budgetViewModel : BudgetViewModel by viewModels()

    private val expenseCreateLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            expenseViewModel.all()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.lifecycleOwner = this
        binding.expenseViewModel = expenseViewModel

        expenseViewModel.all()
        budgetViewModel.all()

        budgetViewModel.budgetModel.observe(viewLifecycleOwner, Observer {
            val total = it.sumOf { budget -> budget.amount!! }
            binding.expenseLimit.text = "${total}"
            binding.expensesProgress.max = total.toInt()
        })


        expenseViewModel.expensesModel.observe(viewLifecycleOwner, Observer {
            expensesList = it
            val total = expensesList.sumOf { expense -> expense.amount!! }
            binding.expensesTotal.text = "${total}"
            binding.expensesProgress.progress = total.toInt()
            expensesAdapter = ExpensesAdapter(expensesList)
            binding.expensesList.adapter = expensesAdapter
        })

        binding.btnNewExpense.setOnClickListener {
            val intent = Intent(context, ExpenseCreateActivity::class.java)
            expenseCreateLauncher.launch(intent)
        }

        return  view
    }
}