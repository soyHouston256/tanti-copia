package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.databinding.FragmentBudgetBinding
import com.tanti.tantiapp.shared.ItemClickListener
import com.tanti.tantiapp.ui.view.adapters.BudgetAdapter
import com.tanti.tantiapp.ui.viewmodel.AppViewModel
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.joda.time.DateTime
import java.io.Serializable

@AndroidEntryPoint
class BudgetFragment : Fragment(), ItemClickListener {
    private lateinit var _binding: FragmentBudgetBinding
    private val binding get() = _binding!!
    private val budgetViewModel : BudgetViewModel by viewModels()
    private var budgetList : List<BudgetModel> = emptyList()
    private lateinit var budgetAdapter: BudgetAdapter
    private val expenseViewModel : ExpenseViewModel by viewModels()
    private val appViewModel : AppViewModel by activityViewModels()
    private var TOTAL_EXPENSES = 0.0
    private var TOTAL_BUDGET = 0.0
    private var currentDate = DateTime()
    private var optionsBottomSheetBehavior: BottomSheetBehavior<*>? = null
    private var BUDGET_SELECTED_POSITION = 0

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

        setBottomSheet()

        binding.lifecycleOwner = this
        binding.budgetViewModel = budgetViewModel

        budgetViewModel.all()
        expenseViewModel.all(date = appViewModel.date.value?.toString("yyyy-MM")!!)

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
            budgetAdapter.itemClickListener = this
            binding.budgetList.adapter = budgetAdapter
        })

        appViewModel.date.observe(viewLifecycleOwner, Observer {
            binding.monthName.text = "PRESUPUESTO DE ${it?.toString("MMMM")}"
        })

        binding.btnNewBudget.setOnClickListener {
            val intent = Intent(context, BudgetCreateActivity::class.java)
            budgetCreateLauncher.launch(intent)
        }

        binding.btnNextMonth.setOnClickListener {
            setDateSelected(1)
        }

        binding.btnPrevMonth.setOnClickListener {
            setDateSelected(-1)
        }

        binding.bottomSheetLayout.optionDelete.visibility = View.GONE
        binding.bottomSheetLayout.optionEdit.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main) {
                editIncome()
            }
        }

        return view
    }

    private fun setDateSelected(periodNumber: Int = 0) {
        currentDate = if (periodNumber != 0) currentDate.plusMonths(periodNumber) else appViewModel.date.value!!
        appViewModel.date.postValue(currentDate)

        binding.monthName.text = "PRESUPUESTO DE ${currentDate.toString("MMMM")}"
        expenseViewModel.all(date = currentDate.toString("yyyy-MM"))
    }

    private fun setBottomSheet() {
        optionsBottomSheetBehavior = BottomSheetBehavior.from<View>(binding.bottomSheetLayout.bottomSheet)

        optionsBottomSheetBehavior?.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(view: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    binding.bottomSheetOverlay.visibility = View.GONE
                }
                else {
                    binding.bottomSheetOverlay.visibility = View.VISIBLE
                }
            }
            override fun onSlide(view: View, v: Float) {
                if (v < 0.67f) {
                    binding.bottomSheetOverlay.alpha = v
                }
            }
        })

        binding.bottomSheetOverlay.setOnClickListener {
            optionsBottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    private fun showOptionsBottomSheet() {
        optionsBottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun hideOptionsBottomSheet() {
        optionsBottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
        BUDGET_SELECTED_POSITION = 0
    }

    private fun editIncome() {
        val intent = Intent(context, BudgetCreateActivity::class.java)
        intent.putExtra("budget", budgetList[BUDGET_SELECTED_POSITION] as Serializable )
        budgetCreateLauncher.launch(intent)
        hideOptionsBottomSheet()
    }

    override fun onItemClick(view: View, position: Int, name: String) {
        BUDGET_SELECTED_POSITION = position
        showOptionsBottomSheet()
    }
}