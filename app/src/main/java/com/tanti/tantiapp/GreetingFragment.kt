package com.tanti.tantiapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.tanti.tantiapp.databinding.FragmentGreetingBinding

class GreetingFragment : Fragment() {


    private lateinit var _binding: FragmentGreetingBinding
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentGreetingBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.btnGetStarted.setOnClickListener {
            findNavController().navigate(R.id.action_greetingFragment_to_question1Fragment)
        }

        return view
    }
}