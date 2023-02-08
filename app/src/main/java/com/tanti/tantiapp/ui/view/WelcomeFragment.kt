package com.tanti.tantiapp.ui.view

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.getInstance
import com.google.firebase.auth.GoogleAuthProvider
import com.tanti.tantiapp.R
import com.tanti.tantiapp.ui.viewmodel.UserViewModel
import com.tanti.tantiapp.databinding.FragmentWelcomeBinding
import dagger.hilt.android.AndroidEntryPoint
import java.lang.Exception
import javax.inject.Inject


@AndroidEntryPoint
class WelcomeFragment : Fragment() {
    @Inject lateinit var sharedPreferences: SharedPreferences
    private lateinit var _binding: FragmentWelcomeBinding
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val userViewModel : UserViewModel by viewModels()

    private val authLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if(it.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(it.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                Log.d("WelcomeFragment", "Sign In With ${account.id}")
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: Exception) {
                Log.w("WelcomeFragment", "Google Sign In Failed")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentWelcomeBinding.inflate(inflater, container, false)
        val view = binding.root

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(requireContext(), gso)
        firebaseAuth = getInstance()

        binding.userViewModel = userViewModel
        binding.lifecycleOwner = this

        val user = getInstance().currentUser
        user?.let {
            userViewModel.find()
        }

        userViewModel.userModel.observe(viewLifecycleOwner, Observer { user ->
            when {
                user.amount_monthly != null -> findNavController().navigate(R.id.action_welcomeFragment_to_doneFragment)
                user.recurring_expense != null -> findNavController().navigate(R.id.action_welcomeFragment_to_question2Fragment)
                user.email != null -> findNavController().navigate(R.id.action_welcomeFragment_to_question1Fragment)
                user.email == null -> findNavController().navigate(R.id.action_welcomeFragment_to_greetingFragment)
            }
        })

        binding.btnLogin.setOnClickListener {
            signIn()
        }

        return view
    }

    private fun firebaseAuthWithGoogle (idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("WelcomeFragment", "Sign In Successfull")
                    goToNext()
                } else {
                    Log.w("WelcomeFragment", "Sign In Failed")
                }
            }
    }

    private fun signIn () {
        val signInIntent = googleSignInClient.signInIntent
        authLauncher.launch(signInIntent)
    }

    private fun goToNext() {
        findNavController().navigate(R.id.action_welcomeFragment_to_greetingFragment)
    }
}
