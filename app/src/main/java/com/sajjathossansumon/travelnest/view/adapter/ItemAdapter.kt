package com.sajjathossansumon.travelnest.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.ItemFestivalCardBinding
import com.sajjathossansumon.travelnest.databinding.ItemFoodCardBinding
import com.sajjathossansumon.travelnest.databinding.ItemTravelCardBinding
import java.io.File

class ItemAdapter(
    private var list: List<Item>,
    private val onItemClick: (Item) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_PLACE = 0
        private const val TYPE_FOOD = 1
        private const val TYPE_FESTIVAL = 2
    }

    inner class PlaceVH(val binding: ItemTravelCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class FoodVH(val binding: ItemFoodCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class FestivalVH(val binding: ItemFestivalCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return when (list[position].type) {
            "place" -> TYPE_PLACE
            "food" -> TYPE_FOOD
            "festival" -> TYPE_FESTIVAL
            else -> TYPE_PLACE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            TYPE_PLACE -> PlaceVH(ItemTravelCardBinding.inflate(inflater, parent, false))
            TYPE_FOOD -> FoodVH(ItemFoodCardBinding.inflate(inflater, parent, false))
            else -> FestivalVH(ItemFestivalCardBinding.inflate(inflater, parent, false))
        }
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = list[position]

        when (holder) {
            is PlaceVH -> {
                holder.binding.tvTitle.text = item.name
                holder.binding.tvSubtitle.text = item.location
                holder.binding.tvRating.text = item.ratingPlace?.toString() ?: "0.0"

                Glide.with(holder.itemView.context)
                    .load(File(item.imageUrl ?: ""))
                    .into(holder.binding.ivPlaceImage)

                holder.binding.root.setOnClickListener { onItemClick(item) }
            }

            is FoodVH -> {
                holder.binding.tvFoodName.text = item.name
                holder.binding.tvFoodRegion.text = item.location
                holder.binding.tvSpicyLevel.text = item.spicyLevel ?: "Medium"
                holder.binding.tvPrice.text = "৳${item.price ?: 0}"

                Glide.with(holder.itemView.context)
                    .load(File(item.imageUrl ?: ""))
                    .into(holder.binding.ivFoodImage)

                holder.binding.root.setOnClickListener { onItemClick(item) }
            }

            is FestivalVH -> {
                holder.binding.tvFestivalName.text = item.name
                holder.binding.tvFestivalWhen.text = item.date ?: ""
                holder.binding.tvFestivalRegion.text = item.region ?: ""

                Glide.with(holder.itemView.context)
                    .load(File(item.imageUrl ?: ""))
                    .into(holder.binding.ivFestivalImage)

                holder.binding.root.setOnClickListener { onItemClick(item) }
            }
        }
    }

    fun updateList(newList: List<Item>) {
        list = newList
        notifyDataSetChanged()
    }
}