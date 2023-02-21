package com.tanti.tantiapp.ui.view

import android.content.SharedPreferences
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.tanti.tantiapp.R
import com.tanti.tantiapp.ui.viewmodel.UserViewModel
import com.tanti.tantiapp.databinding.FragmentGreetingBinding
import com.tanti.tantiapp.shared.utils.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class GreetingFragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentGreetingBinding
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth

    private val userViewModel : UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentGreetingBinding.inflate(inflater, container, false)
        val view = binding.root

        firebaseAuth = FirebaseAuth.getInstance()
        val user = firebaseAuth.currentUser
        user?.let {
            binding.greeting = "¡Hola ${it.displayName}!, Soy Tanti"
        }

        binding.btnGetStarted.setOnClickListener {
            userViewModel.create()
            AppPreferences(sharedPreferences).setOnBoarding(1)
            findNavController().navigate(R.id.action_greetingFragment_to_question1Fragment)
        }

        return view
    }
}