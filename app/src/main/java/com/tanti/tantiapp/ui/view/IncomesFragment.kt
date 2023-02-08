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
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.tanti.tantiapp.R
import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.databinding.FragmentIncomesBinding
import com.tanti.tantiapp.ui.view.adapters.IncomesAdapter
import com.tanti.tantiapp.ui.viewmodel.IncomeViewModel
import com.tanti.tantiapp.ui.viewmodel.UserViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IncomesFragment : Fragment() {
    private lateinit var _binding: FragmentIncomesBinding
    private val binding get() = _binding!!
    private val incomeViewModel : IncomeViewModel by viewModels()
    private var incomesList : List<IncomeModel> = emptyList()
    private lateinit var incomesAdapter: IncomesAdapter
    private val userViewModel : UserViewModel by viewModels()
    private var TOTAL_INCOMES = 0.0
    private var PROFILE_INCOMES = 0.0

    private val incomeCreateLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            incomeViewModel.all()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentIncomesBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.lifecycleOwner = this
        binding.incomeViewModel = incomeViewModel

        val user = FirebaseAuth.getInstance().currentUser
        user?.let {
            userViewModel.find()
        }

        userViewModel.userModel.observe(viewLifecycleOwner, Observer { user ->
            PROFILE_INCOMES = user.amount_monthly!!
            binding.incomesLimit.text = "${PROFILE_INCOMES}"
            binding.incomesProgress.max = PROFILE_INCOMES.toInt()
        })

        incomeViewModel.all()
        incomeViewModel.incomesModel.observe(viewLifecycleOwner, Observer {
            incomesList = it
            TOTAL_INCOMES = incomesList.sumOf { income -> income.amount!! }

            binding.incomesTotal.text = "${TOTAL_INCOMES}"
            binding.incomesProgress.progress = (TOTAL_INCOMES).toInt()

            binding.incomesLimit.text = "${PROFILE_INCOMES}"
            binding.incomesProgress.max = PROFILE_INCOMES.toInt()

            incomesAdapter = IncomesAdapter(incomesList)
            binding.incomesList.adapter = incomesAdapter
        })

        binding.btnNewExpense.setOnClickListener {
            val intent = Intent(context, IncomeCreateActivity::class.java)
            incomeCreateLauncher.launch(intent)
        }

        return  view
    }
}