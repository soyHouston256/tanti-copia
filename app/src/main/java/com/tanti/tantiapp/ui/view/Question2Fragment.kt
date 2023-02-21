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
import com.tanti.tantiapp.databinding.FragmentQuestion2Binding
import com.tanti.tantiapp.shared.utils.AppPreferences
import com.tanti.tantiapp.shared.utils.onTextChangedFormat
import com.tanti.tantiapp.shared.utils.toCleanDouble
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class Question2Fragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentQuestion2Binding
    private val binding get() = _binding!!
    private val userViewModel : UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuestion2Binding.inflate(inflater, container, false)
        val view = binding.root

        binding.lifecycleOwner = this
        binding.userViewModel = userViewModel

        binding.txtAmount.onTextChangedFormat()
        binding.btnNext.setOnClickListener {
            userViewModel.update(UserModel(amount_monthly = userViewModel.amount.value?.toCleanDouble()))
            AppPreferences(sharedPreferences).setOnBoarding(3)
            findNavController().navigate(R.id.action_question2Fragment_to_question3Fragment)
        }

        return view
    }
}