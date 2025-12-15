package com.sajjathossansumon.travelnest.view.Auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.core.Resource
import com.sajjathossansumon.travelnest.databinding.FragmentSignUpBinding
import com.sajjathossansumon.travelnest.view.host.DashActivity
import com.sajjathossansumon.travelnest.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)

        binding.apply {
            backBtn.setOnClickListener { findNavController().navigate(R.id.action_signUpFragment_to_loginFragment) }
            alreadyHaveAcc.setOnClickListener { findNavController().navigate(R.id.action_signUpFragment_to_loginFragment) }
        }

        setupListeners()
        observeViewModel()

        return binding.root
    }

    private fun setupListeners() {
        binding.signUpBtn.setOnClickListener {
            val name = binding.userName.text.toString()
            val email = binding.emailSp.text.toString()
            val password = binding.passwordSp.text.toString()
            val confirmPassword = binding.confirmPasswordSp.text.toString()

            viewModel.register(email, password, confirmPassword, name)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signupState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressbar.visibility = View.VISIBLE
                            binding.signUpBtn.isEnabled = false
                        }

                        is Resource.Success -> {
                            binding.progressbar.visibility = View.GONE
                            binding.signUpBtn.isEnabled = true

                            Toast.makeText(
                                requireContext(),
                                "Registration Successful!",
                                Toast.LENGTH_SHORT
                            ).show()
                            val intent = Intent(requireContext(), DashActivity::class.java)
                            startActivity(intent)
                            requireActivity().finish()
                        }

                        is Resource.Error -> {
                            binding.progressbar.visibility = View.GONE
                            binding.signUpBtn.isEnabled = true

                            Toast.makeText(
                                requireContext(),
                                "Error: ${resource.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        is Resource.Idle -> {
                            binding.progressbar.visibility = View.GONE
                            binding.signUpBtn.isEnabled = true
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}