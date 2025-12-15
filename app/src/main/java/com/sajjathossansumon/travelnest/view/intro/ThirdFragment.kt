package com.sajjathossansumon.travelnest.view.intro

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.databinding.FragmentThirdBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ThirdFragment : Fragment() {
    private var _binding: FragmentThirdBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentThirdBinding.inflate(inflater, container, false)

        binding.apply {
            skip3.setOnClickListener {
                findNavController().navigate(R.id.action_thirdFragment_to_loginFragment)
            }

            thirdBtn.setOnClickListener {
                findNavController().navigate(R.id.action_thirdFragment_to_loginFragment)
            }
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}