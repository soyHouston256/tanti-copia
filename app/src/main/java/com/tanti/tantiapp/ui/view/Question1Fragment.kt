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
import com.tanti.tantiapp.ui.viewmodel.UserViewModel
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.databinding.FragmentQuestion1Binding
import com.tanti.tantiapp.shared.utils.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class Question1Fragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentQuestion1Binding
    private val binding get() = _binding!!
    private val userViewModel : UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuestion1Binding.inflate(inflater, container, false)
        val view = binding.root

        binding.period = 0

        binding.btnNext.setOnClickListener {
            userViewModel.update(UserModel(recurring_expense = binding.period))
            AppPreferences(sharedPreferences).setOnBoarding(2)
            findNavController().navigate(R.id.action_question1Fragment_to_question2Fragment)
        }

        binding.periodDaily.setOnClickListener {
            binding.period = 1
        }

        binding.periodInterdiary.setOnClickListener {
            binding.period = 2
        }

        binding.periodWeekend.setOnClickListener {
            binding.period = 3
        }

        binding.periodMonthly.setOnClickListener {
            binding.period = 4
        }

        return view
    }
}