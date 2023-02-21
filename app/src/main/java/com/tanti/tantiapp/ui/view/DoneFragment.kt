package com.tanti.tantiapp.ui.view

import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.tanti.tantiapp.R
import com.tanti.tantiapp.databinding.FragmentDoneBinding
import com.tanti.tantiapp.shared.utils.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DoneFragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentDoneBinding
    private val binding get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDoneBinding.inflate(inflater, container, false)
        val view = binding.root

        if (AppPreferences(sharedPreferences).getOnBoarding() == 5) findNavController().navigate(R.id.action_doneFragment_to_mainFragment)

        binding.btnFinish.setOnClickListener {
            AppPreferences(sharedPreferences).setOnBoarding(5)
            findNavController().navigate(R.id.action_doneFragment_to_mainFragment)
        }

        return view
    }
}