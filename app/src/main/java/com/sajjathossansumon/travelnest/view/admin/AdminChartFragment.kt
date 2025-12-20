package com.sajjathossansumon.travelnest.view.admin

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.R
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.FragmentAdminChartBinding
import com.sajjathossansumon.travelnest.databinding.FragmentChartBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AdminChartFragment : Fragment() {

    private lateinit var binding: FragmentAdminChartBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentAdminChartBinding.inflate(inflater, container, false)

        fetchPlaceCharts()
        fetchFoodCharts()
        fetchFestivalCharts()

        binding.ivBack.setOnClickListener {
            findNavController().navigate(R.id.action_adminChartFragment_to_adminDashboardFragment)
        }
        return binding.root
    }

    private fun fetchPlaceCharts() {
        db.collection("items")
            .whereEqualTo("type", "place")
            .get()
            .addOnSuccessListener { snapshot ->
                val places = snapshot.toObjects(Item::class.java)

                // BarChart Tourist Count
                val entries1 = ArrayList<BarEntry>()
                places.forEachIndexed { index, item ->
                    entries1.add(BarEntry(index.toFloat(), item.touristCount?.toFloat() ?: 0f))
                }
                val dataSet1 = BarDataSet(entries1, "Tourist Count")
                dataSet1.color = Color.parseColor("#4CAF50")
                binding.barChartTourist.data = BarData(dataSet1)
                binding.barChartTourist.invalidate()

                // LineChart Seasonal Visitors
                val entries2 = ArrayList<Entry>()
                places.forEachIndexed { index, item ->
                    entries2.add(Entry(index.toFloat(), item.seasonalVisitors?.toFloat() ?: 0f))
                }
                val dataSet2 = LineDataSet(entries2, "Seasonal Visitors")
                dataSet2.color = Color.BLUE
                dataSet2.setCircleColor(Color.RED)
                binding.lineChartSeasonal.data = LineData(dataSet2)
                binding.lineChartSeasonal.invalidate()
            }
    }

    private fun fetchFoodCharts() {
        db.collection("items")
            .whereEqualTo("type", "food")
            .get()
            .addOnSuccessListener { snapshot ->
                val foods = snapshot.toObjects(Item::class.java)

                // BarChart Price
                val entries1 = ArrayList<BarEntry>()
                foods.forEachIndexed { index, item ->
                    entries1.add(BarEntry(index.toFloat(), item.price?.toFloat() ?: 0f))
                }
                val dataSet1 = BarDataSet(entries1, "Price")
                dataSet1.colors = listOf(Color.parseColor("#FFA726"), Color.parseColor("#FB8C00"))
                binding.barChartFoodPrice.data = BarData(dataSet1)
                binding.barChartFoodPrice.invalidate()

                // PieChart Spicy Level
                val spicyMap = foods.groupingBy { it.spicyLevel ?: "Medium" }.eachCount()
                val entries2 = ArrayList<PieEntry>()
                spicyMap.forEach { (key, value) ->
                    entries2.add(PieEntry(value.toFloat(), key))
                }
                val dataSet2 = PieDataSet(entries2, "Spicy Level")
                dataSet2.colors = listOf(
                    Color.parseColor("#FF7043"),
                    Color.parseColor("#FFCA28"),
                    Color.parseColor("#66BB6A")
                )
                binding.pieChartSpicy.data = PieData(dataSet2)
                binding.pieChartSpicy.invalidate()
            }
    }

    private fun fetchFestivalCharts() {
        db.collection("items")
            .whereEqualTo("type", "festival")
            .get()
            .addOnSuccessListener { snapshot ->
                val festivals = snapshot.toObjects(Item::class.java)

                // BarChart Visitors
                val entries1 = ArrayList<BarEntry>()
                festivals.forEachIndexed { index, item ->
                    entries1.add(BarEntry(index.toFloat(), item.visitorsEstimate?.toFloat() ?: 0f))
                }
                val dataSet1 = BarDataSet(entries1, "Visitors")
                dataSet1.colors = listOf(Color.parseColor("#AB47BC"), Color.parseColor("#7E57C2"))
                binding.barChartFestivalVisitors.data = BarData(dataSet1)
                binding.barChartFestivalVisitors.invalidate()

                // PieChart Festival Type
                val typeMap = festivals.groupingBy { it.festivalType ?: "Other" }.eachCount()
                val entries2 = ArrayList<PieEntry>()
                typeMap.forEach { (key, value) ->
                    entries2.add(PieEntry(value.toFloat(), key))
                }
                val dataSet2 = PieDataSet(entries2, "Festival Type")
                dataSet2.colors = listOf(
                    Color.parseColor("#29B6F6"),
                    Color.parseColor("#66BB6A"),
                    Color.parseColor("#FFCA28"),
                    Color.parseColor("#FF7043")
                )
                binding.pieChartFestivalType.data = PieData(dataSet2)
                binding.pieChartFestivalType.invalidate()
            }

    }
}