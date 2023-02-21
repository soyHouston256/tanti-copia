package com.tanti.tantiapp.ui.view

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.NavigationUI
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.tanti.tantiapp.R
import com.tanti.tantiapp.databinding.FragmentMainBinding
import com.tanti.tantiapp.shared.utils.print

class MainFragment : Fragment() {
    private lateinit var _binding: FragmentMainBinding
    private val binding get() = _binding!!


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        val view = binding.root

        setAppbar()

        // setup navigation graph with navigation bottom view
        val bottomNavigationView = binding.bottomNav
        val navHostFragment = childFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navHostFragment.navController.setGraph(R.navigation.main_nav)

        NavigationUI.setupWithNavController(
            bottomNavigationView,
            navHostFragment.navController
        )

        return view
    }

    private fun setAppbar() {
        (activity as AppCompatActivity).setSupportActionBar(binding.mainAppbar.mainToolbar)
//        binding.mainAppbar.mainToolbar.overflowIcon = ContextCompat.getDrawable(
//            requireActivity(),
//            R.drawable.ic_more_options
//        )
//        binding.mainAppbar.mainToolbar.overflowIcon?.setTint(context?.getColorFromAttr(android.R.attr.textColor)!!)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            R.id.logout -> {
                Firebase.auth.signOut()
                findNavController().navigate(R.id.action_mainFragment_to_welcomeFragment)
            }
            else -> super.onOptionsItemSelected(item)
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_main, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }
}