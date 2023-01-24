package com.tanti.tantiapp

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.auth.FirebaseAuth.getInstance
import com.google.firebase.auth.GoogleAuthProvider
import com.tanti.tantiapp.databinding.FragmentWelcomeBinding
import java.lang.Exception


class WelcomeFragment : Fragment() {

    private lateinit var _binding: FragmentWelcomeBinding
    private val binding get() = _binding!!

    companion object {
       private const val RC_SIGN_IN = 120
    }

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firebaseAuthListener: AuthStateListener
    private lateinit var googleSignInClient: GoogleSignInClient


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
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(requireContext(), gso)
        firebaseAuth = getInstance()

        val user = getInstance().currentUser
        user?.let {
            goToNext()
        }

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
