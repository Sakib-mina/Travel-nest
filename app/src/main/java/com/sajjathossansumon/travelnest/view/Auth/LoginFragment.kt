package com.sajjathossansumon.travelnest.view.Auth

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.core.Resource
import com.sajjathossansumon.travelnest.databinding.DialogAdminLoginBinding
import com.sajjathossansumon.travelnest.databinding.FragmentLoginBinding
import com.sajjathossansumon.travelnest.view.host.AdminActivity
import com.sajjathossansumon.travelnest.view.host.DashActivity
import com.sajjathossansumon.travelnest.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentLoginBinding.inflate(inflater, container, false)

        binding.apply {
            backBtn.setOnClickListener { findNavController().navigate(R.id.action_loginFragment_to_thirdFragment) }
            doNotAcBtn.setOnClickListener { findNavController().navigate(R.id.action_loginFragment_to_signUpFragment) }
        }

        setupListeners()
        observeViewModel()

        binding.adminMessage.setOnClickListener {
            showAdminLoginDialog()
        }
        return binding.root
    }

    private fun setupListeners() {
        binding.signInBtn.setOnClickListener {
            val email = binding.emailLg.text.toString()
            val password = binding.passwordLg.text.toString()
            viewModel.login(email, password)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBarLg.visibility = View.VISIBLE
                            binding.signInBtn.isEnabled = false
                        }

                        is Resource.Success -> {
                            binding.progressBarLg.visibility = View.GONE
                            binding.signInBtn.isEnabled = true

                            Toast.makeText(
                                requireContext(),
                                "Login Successful!",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(requireContext(), DashActivity::class.java)
                            startActivity(intent)
                            requireActivity().finish()
                        }

                        is Resource.Error -> {
                            binding.progressBarLg.visibility = View.GONE
                            binding.signInBtn.isEnabled = true
                            Toast.makeText(
                                requireContext(),
                                "Error: ${resource.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        is Resource.Idle -> {
                            binding.progressBarLg.visibility = View.GONE
                            binding.signInBtn.isEnabled = true
                        }
                    }
                }
            }
        }
    }

    private fun showAdminLoginDialog() {

        val dialogBinding = DialogAdminLoginBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Admin Login")
            .setView(dialogBinding.root)
            .setCancelable(false)
            .setPositiveButton("Login", null)
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

            val email = dialogBinding.adminEmailEt.text.toString().trim()
            val pass = dialogBinding.adminPassEt.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email == "adminsazzad@gmail.com" && pass == "helloworld") {

                Toast.makeText(requireContext(), "Admin Login Success", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireContext(), AdminActivity::class.java)
                startActivity(intent)
                requireActivity().finish()

                dialog.dismiss()

            } else {
                Toast.makeText(requireContext(), "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}