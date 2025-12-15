package com.sajjathossansumon.travelnest.view.intro

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.databinding.FragmentFirstBinding
import com.sajjathossansumon.travelnest.view.host.DashActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FirstFragment : Fragment() {
    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentFirstBinding.inflate(inflater, container, false)

        binding.apply {
            getStBtn.setOnClickListener {
                findNavController().navigate(R.id.action_firstFragment_to_secondFragment)
            }
            skip1.setOnClickListener {
                findNavController().navigate(R.id.action_firstFragment_to_loginFragment)
            }
        }

        setUpAutoLogin()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setUpAutoLogin() {
        FirebaseAuth.getInstance().currentUser?.let {
            startActivity(Intent(requireContext(), DashActivity::class.java))
            requireActivity().finish()
        }
    }
}