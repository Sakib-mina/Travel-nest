package com.sajjathossansumon.travelnest.view.admin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.core.Resource
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.BottomSheetAddItemBinding
import com.sajjathossansumon.travelnest.databinding.FragmentAdminDashboardBinding
import com.sajjathossansumon.travelnest.view.adapter.ItemAdapter
import com.sajjathossansumon.travelnest.view.host.MainActivity
import com.sajjathossansumon.travelnest.view.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class AdminDashboardFragment : Fragment() {

    private lateinit var binding: FragmentAdminDashboardBinding
    private lateinit var adapter: ItemAdapter
    private val viewModel: AuthViewModel by viewModels()
    private val db = FirebaseFirestore.getInstance()

    private var currentType = "place"
    private var lastFetchType = ""
    private var allItems: List<Item> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)

        adapter = ItemAdapter(emptyList()) { item ->
            val bundle = Bundle().apply { putSerializable("item", item) }
            findNavController()
                .navigate(R.id.action_adminDashboardFragment_to_adminItemDetailsFragment, bundle)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.ivChart.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_adminChartFragment)
        }

        binding.logOut.setOnClickListener {
            showLogoutDialog()
        }

        observeLogoutState()

        setupTabs()
        setupSearch()
        fetchItems("place")

        binding.fab.setOnClickListener { showAddItemBottomSheet() }

        return binding.root
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setCancelable(false)
            .setPositiveButton("Yes") { _, _ ->
                viewModel.logout()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun observeLogoutState() {
        lifecycleScope.launchWhenStarted {
            viewModel.logoutState.collect { state ->
                when (state) {
                    is Resource.Loading -> {

                    }

                    is Resource.Success -> {
                        val intent = Intent(requireContext(), MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)

                        requireActivity().finish()
                    }

                    is Resource.Error -> {
                        Toast.makeText(
                            requireContext(),
                            state.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> Unit
                }
            }
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> switchType("place", "Search Place")
                    1 -> switchType("food", "Search Food")
                    2 -> switchType("festival", "Search Festival")
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun switchType(type: String, hint: String) {
        currentType = type
        binding.searchEditText.text.clear()
        binding.searchEditText.hint = hint

        adapter.updateList(emptyList())
        binding.recyclerView.visibility = View.GONE
        binding.tvNoItems.visibility = View.GONE
        binding.progressBar.visibility = View.VISIBLE

        fetchItems(type)
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterItems(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun fetchItems(type: String) {
        lastFetchType = type

        db.collection("items")
            .whereEqualTo("type", type)        // <-- NO USER FILTER
            .get()
            .addOnSuccessListener { snapshot ->
                if (lastFetchType != type) return@addOnSuccessListener

                allItems = snapshot.toObjects(Item::class.java)
                updateRecycler(allItems)
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterItems(query: String) {
        val filtered = allItems.filter { it.name.contains(query, ignoreCase = true) }
        updateRecycler(filtered)
    }

    private fun updateRecycler(list: List<Item>) {
        binding.progressBar.visibility = View.GONE

        if (list.isEmpty()) {
            binding.recyclerView.visibility = View.GONE
            binding.tvNoItems.visibility = View.VISIBLE
        } else {
            binding.recyclerView.visibility = View.VISIBLE
            binding.tvNoItems.visibility = View.GONE
            adapter.updateList(list)
        }
    }

    private fun showAddItemBottomSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val sheet = BottomSheetAddItemBinding.inflate(layoutInflater)
        dialog.setContentView(sheet.root)

        sheet.optionPlace.setOnClickListener { navigate("place", dialog) }
        sheet.optionFood.setOnClickListener { navigate("food", dialog) }
        sheet.optionFestival.setOnClickListener { navigate("festival", dialog) }

        dialog.show()
    }

    private fun navigate(type: String, dialog: BottomSheetDialog) {
        val bundle = Bundle().apply { putString("item_type", type) }
        dialog.dismiss()
        findNavController().navigate(R.id.action_adminDashboardFragment_to_adminAddItemFragment, bundle)
    }
}
