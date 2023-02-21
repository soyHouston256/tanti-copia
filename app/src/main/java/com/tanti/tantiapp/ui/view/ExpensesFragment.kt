package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.databinding.FragmentExpensesBinding
import com.tanti.tantiapp.shared.ItemClickListener
import com.tanti.tantiapp.ui.view.adapters.ExpensesAdapter
import com.tanti.tantiapp.ui.viewmodel.AppViewModel
import com.tanti.tantiapp.ui.viewmodel.BudgetViewModel
import com.tanti.tantiapp.ui.viewmodel.ExpenseViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.joda.time.DateTime

@AndroidEntryPoint
class ExpensesFragment : Fragment(), ItemClickListener {
    private lateinit var _binding: FragmentExpensesBinding
    private val binding get() = _binding!!
    private val expenseViewModel : ExpenseViewModel by viewModels()
    private var expensesList : List<ExpenseModel> = emptyList()
    private lateinit var expensesAdapter: ExpensesAdapter
    private val budgetViewModel : BudgetViewModel by viewModels()
    private val appViewModel : AppViewModel by activityViewModels()
    private var optionsBottomSheetBehavior: BottomSheetBehavior<*>? = null
    private var EXPENSE_SELECTED_POSITION = 0

    private var currentDate = DateTime()

    private val expenseCreateLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            expenseViewModel.all(date = currentDate.toString("yyyy-MM"))
        }
    }

    private val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
           hideOptionsBottomSheet()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        val view = binding.root

        setBottomSheet()

        binding.lifecycleOwner = this
        binding.expenseViewModel = expenseViewModel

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
            expensesAdapter.itemClickListener = this
            binding.expensesList.adapter = expensesAdapter
        })

        binding.btnNewExpense.setOnClickListener {
            val intent = Intent(context, ExpenseCreateActivity::class.java)
            intent.putExtra("date", currentDate.toString("yyyy-MM"))
            expenseCreateLauncher.launch(intent)
        }

        binding.btnNextMonth.setOnClickListener {
            setDateSelected(1)
        }

        binding.btnPrevMonth.setOnClickListener {
            setDateSelected(-1)
        }

        setDateSelected()

        binding.bottomSheetLayout.optionEdit.visibility = View.GONE
        binding.bottomSheetLayout.optionDelete.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main) {
                deleteExpense()
            }
        }

        return  view
    }

    private fun setDateSelected(periodNumber: Int = 0) {
        currentDate = if (periodNumber != 0) currentDate.plusMonths(periodNumber) else appViewModel.date.value!!
        appViewModel.date.postValue(currentDate)

        binding.monthName.text = "GASTOS DE ${currentDate.toString("MMMM")}"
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
        EXPENSE_SELECTED_POSITION = 0
    }

    suspend fun deleteExpense() {
        runBlocking {
            val job = launch {
                val expense = expensesList[EXPENSE_SELECTED_POSITION]
                expenseViewModel.delete(expense.id!!)
            }
            job.join()
            expenseViewModel.all(date = currentDate.toString("yyyy-MM"))
            hideOptionsBottomSheet()
        }
    }

    override fun onItemClick(view: View, position: Int, name: String) {
        EXPENSE_SELECTED_POSITION = position
        showOptionsBottomSheet()
    }
}