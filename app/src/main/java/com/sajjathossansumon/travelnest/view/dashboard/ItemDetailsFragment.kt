package com.sajjathossansumon.travelnest.view.dashboard

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.FragmentItemDetailsBinding
import dagger.hilt.android.AndroidEntryPoint

@Suppress("DEPRECATION")
@AndroidEntryPoint
class ItemDetailsFragment : Fragment() {

    private lateinit var binding: FragmentItemDetailsBinding
    private lateinit var item: Item
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentItemDetailsBinding.inflate(inflater, container, false)

        item = arguments?.getSerializable("item") as? Item
            ?: return binding.root

        bindData()

        binding.btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_itemDetailsFragment_to_dashboardFragment)
        }

        var isLiked = false

        binding.ivFavorite.setOnClickListener {
            isLiked = !isLiked

            if (isLiked) {
                binding.ivFavorite.setImageResource(R.drawable.baseline_favorite_24)
                binding.ivFavorite.setColorFilter(
                    ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark)
                )
            } else {
                binding.ivFavorite.setImageResource(R.drawable.favorite_ic)
                binding.ivFavorite.setColorFilter(
                    ContextCompat.getColor(requireContext(), android.R.color.white)
                )
            }
            val anim = AnimationUtils.loadAnimation(requireContext(), R.anim.like_scale)
            binding.ivFavorite.startAnimation(anim)
        }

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
}
