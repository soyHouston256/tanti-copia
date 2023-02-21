package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.firebase.auth.FirebaseAuth
import com.tanti.tantiapp.R
import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.databinding.FragmentIncomesBinding
import com.tanti.tantiapp.shared.ItemClickListener
import com.tanti.tantiapp.shared.utils.toCleanDouble
import com.tanti.tantiapp.shared.utils.toRound
import com.tanti.tantiapp.ui.view.adapters.IncomesAdapter
import com.tanti.tantiapp.ui.viewmodel.AppViewModel
import com.tanti.tantiapp.ui.viewmodel.IncomeViewModel
import com.tanti.tantiapp.ui.viewmodel.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.joda.time.DateTime

@AndroidEntryPoint
class IncomesFragment : Fragment(), ItemClickListener {
    private lateinit var _binding: FragmentIncomesBinding
    private val binding get() = _binding!!
    private val incomeViewModel : IncomeViewModel by viewModels()
    private var incomesList : List<IncomeModel> = emptyList()
    private lateinit var incomesAdapter: IncomesAdapter
    private val userViewModel : UserViewModel by viewModels()
    private val appViewModel : AppViewModel by activityViewModels()
    private var TOTAL_INCOMES = 0.0
    private var PROFILE_INCOMES = 0.0
    private var currentDate = DateTime()
    private var optionsBottomSheetBehavior: BottomSheetBehavior<*>? = null
    private var incomeMonthlyBottomSheetBehavior: BottomSheetBehavior<*>? = null
    private var INCOME_SELECTED_POSITION = 0


    private val incomeCreateLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            incomeViewModel.all(date = currentDate.toString("yyyy-MM"))
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentIncomesBinding.inflate(inflater, container, false)
        val view = binding.root

        setOptionsBottomSheet()
        setIncomeMonthlyBottomSheet()

        binding.lifecycleOwner = this
        binding.incomeViewModel = incomeViewModel
        binding.incomeMonthlyBottomSheetLayout.userViewModel = userViewModel

        val user = FirebaseAuth.getInstance().currentUser
        user?.let {
            userViewModel.find()
        }

        userViewModel.userModel.observe(viewLifecycleOwner, Observer { user ->
            PROFILE_INCOMES = user.amount_monthly!!
            binding.incomesLimit.text = "${PROFILE_INCOMES}"
            binding.incomesProgress.max = PROFILE_INCOMES.toInt()
            userViewModel.amount.postValue(PROFILE_INCOMES.toRound())
        })

        incomeViewModel.incomesModel.observe(viewLifecycleOwner, Observer {
            incomesList = it
            TOTAL_INCOMES = incomesList.sumOf { income -> income.amount!! }

            binding.incomesTotal.text = "${TOTAL_INCOMES}"
            binding.incomesProgress.progress = (TOTAL_INCOMES).toInt()

            binding.incomesLimit.text = "${PROFILE_INCOMES}"
            binding.incomesProgress.max = PROFILE_INCOMES.toInt()

            incomesAdapter = IncomesAdapter(incomesList)
            incomesAdapter.itemClickListener = this
            binding.incomesList.adapter = incomesAdapter
        })

        binding.btnNewExpense.setOnClickListener {
            val intent = Intent(context, IncomeCreateActivity::class.java)
            intent.putExtra("date", currentDate.toString("yyyy-MM"))
            incomeCreateLauncher.launch(intent)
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
                deleteIncome()
            }
        }

        binding.btnEditIncomeMonthly.setOnClickListener {
            showIncomeMonthlyBottomSheet()
        }

        binding.incomeMonthlyBottomSheetLayout.btnUpdateIncomeMonthly.setOnClickListener {
            GlobalScope.launch(Dispatchers.Main){
                editIncomeMonthly()
            }
        }

        return  view
    }

    suspend fun editIncomeMonthly() {
        val amountUpdated = userViewModel.amount.value?.toCleanDouble()
        runBlocking {
            val job = launch {
                userViewModel.update(UserModel(amount_monthly = amountUpdated))
            }
            job.join()

            val user = userViewModel.userModel.value
            user?.amount_monthly = amountUpdated
            userViewModel.userModel.postValue(user)

            hideIncomeMonthlyBottomSheet()
        }
    }

    private fun setDateSelected(periodNumber: Int = 0) {
        currentDate = if (periodNumber != 0) currentDate.plusMonths(periodNumber) else appViewModel.date.value!!
        appViewModel.date.postValue(currentDate)

        binding.monthName.text = "INGRESOS DE ${currentDate.toString("MMMM")}"
        incomeViewModel.all(date = currentDate.toString("yyyy-MM"))
    }

    private fun setIncomeMonthlyBottomSheet() {
        incomeMonthlyBottomSheetBehavior = BottomSheetBehavior.from<View>(binding.incomeMonthlyBottomSheetLayout.bottomSheet)

        incomeMonthlyBottomSheetBehavior?.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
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
            hideIncomeMonthlyBottomSheet()
        }
    }

    private fun showIncomeMonthlyBottomSheet() {
        incomeMonthlyBottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun hideIncomeMonthlyBottomSheet() {
        incomeMonthlyBottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    private fun setOptionsBottomSheet() {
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
            hideOptionsBottomSheet()
        }
    }

    private fun showOptionsBottomSheet() {
        optionsBottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun hideOptionsBottomSheet() {
        optionsBottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
        INCOME_SELECTED_POSITION = 0
    }

    suspend fun deleteIncome() {
        runBlocking {
            val job = launch {
                val income = incomesList[INCOME_SELECTED_POSITION]
                incomeViewModel.delete(income.id!!)
            }
            job.join()
            incomeViewModel.all(date = currentDate.toString("yyyy-MM"))
            hideOptionsBottomSheet()
        }
    }

    override fun onItemClick(view: View, position: Int, name: String) {
        INCOME_SELECTED_POSITION = position
        showOptionsBottomSheet()
    }
}