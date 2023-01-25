package com.tanti.tantiapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.tanti.tantiapp.data.model.UserModel
import com.tanti.tantiapp.databinding.FragmentQuestion2Binding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class Question2Fragment : Fragment() {
    private lateinit var _binding: FragmentQuestion2Binding
    private val binding get() = _binding!!
    private val userViewModel : UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQuestion2Binding.inflate(inflater, container, false)
        val view = binding.root

        binding.amount = 0f

        binding.btnNext.setOnClickListener {
            userViewModel.update(UserModel(amount_monthly = binding.amount.toString().toDouble()))
            findNavController().navigate(R.id.action_question2Fragment_to_doneFragment)
        }

        return view
    }
}