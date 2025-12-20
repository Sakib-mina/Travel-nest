package com.sajjathossansumon.travelnest.view.admin

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.FragmentAdminItemDetailsBinding
import dagger.hilt.android.AndroidEntryPoint


@Suppress("DEPRECATION")
@AndroidEntryPoint
class AdminItemDetailsFragment : Fragment() {

    private lateinit var binding: FragmentAdminItemDetailsBinding
    private lateinit var item: Item
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAdminItemDetailsBinding.inflate(inflater, container, false)

        item = arguments?.getSerializable("item") as? Item
            ?: return binding.root

        bindData()

        binding.btnEdit.setOnClickListener { navigateToEdit() }
        binding.btnDelete.setOnClickListener { confirmDelete() }

        return binding.root
    }

    @SuppressLint("SetTextI18n")
    private fun bindData() {
        binding.tvTitle.text = item.name
        binding.tvDescription.text = item.description ?: ""
        binding.tvLocation.text = item.location ?: ""

        if (!item.imageUrl.isNullOrEmpty()) {
            binding.imagePreview.setImageURI(Uri.parse(item.imageUrl))
        }

        binding.layoutPlaceDetails.visibility = View.GONE
        binding.layoutFoodDetails.visibility = View.GONE
        binding.layoutFestivalDetails.visibility = View.GONE

        when (item.type) {

            "place" -> {
                binding.layoutPlaceDetails.visibility = View.VISIBLE
                binding.tvTouristCount.text = "Tourist Count: ${item.touristCount ?: 0}"
                binding.tvSeasonalVisitors.text = "Seasonal Visitors: ${item.seasonalVisitors ?: 0}"
                binding.tvRatingPlace.text = "Rating: ${item.ratingPlace ?: 0.0}"
            }

            "food" -> {
                binding.layoutFoodDetails.visibility = View.VISIBLE
                binding.tvPrice.text = "Price: ৳${item.price ?: 0}"
                binding.tvSpicyLevel.text = "Spicy Level: ${item.spicyLevel ?: "N/A"}"
                binding.tvRatingFood.text = "Rating: ${item.ratingFood ?: 0.0}"
            }

            "festival" -> {
                binding.layoutFestivalDetails.visibility = View.VISIBLE
                binding.tvFestivalType.text = "Type: ${item.festivalType ?: ""}"
                binding.tvDate.text = "Date: ${item.date ?: ""}"
                binding.tvVisitorsEstimate.text = "Visitors: ${item.visitorsEstimate ?: 0}"
            }
        }
    }

    private fun navigateToEdit() {
        val bundle = Bundle().apply {
            putSerializable("item_edit", item)
        }
        findNavController().navigate(R.id.action_adminItemDetailsFragment_to_adminAddItemFragment, bundle)
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete this item?")
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .setPositiveButton("Delete") { _, _ -> deleteItem() }
            .show()
    }

    private fun deleteItem() {
        db.collection("items").document(item.id).delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Item Deleted", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }

    }
}