package com.sajjathossansumon.travelnest.view.dashboard

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.sajjathossansumon.travelnest.data.model.Item
import com.sajjathossansumon.travelnest.databinding.FragmentAddItemBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream

@Suppress("DEPRECATION")
@AndroidEntryPoint
class AddItemFragment : Fragment() {

    private lateinit var binding: FragmentAddItemBinding
    private var selectedImageUri: Uri? = null
    private var savedLocalPath: String? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var editItem: Item? = null
    private var itemType: String? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                selectedImageUri = result.data?.data
                selectedImageUri?.let {
                    savedLocalPath = saveImageToInternalStorage(it)
                    binding.imagePreview.setImageURI(Uri.fromFile(File(savedLocalPath!!)))
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddItemBinding.inflate(inflater, container, false)

        editItem = arguments?.getSerializable("item_edit") as? Item
        itemType = arguments?.getString("item_type") ?: editItem?.type

        setupUI(itemType)
        editItem?.let { populateFields(it) }

        binding.btnPickImage.setOnClickListener { openGallery() }
        binding.btnSave.setOnClickListener { saveItemToFirestore() }

        return binding.root
    }

    private fun saveImageToInternalStorage(uri: Uri): String {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val fileName = "img_${System.currentTimeMillis()}.jpg"
        val file = File(requireContext().filesDir, fileName)

        val output = FileOutputStream(file)
        inputStream?.copyTo(output)

        inputStream?.close()
        output.close()

        return file.absolutePath
    }

    private fun setupUI(type: String?) {
        binding.layoutPlace.visibility = if (type == "place") View.VISIBLE else View.GONE
        binding.layoutFood.visibility = if (type == "food") View.VISIBLE else View.GONE
        binding.layoutFestival.visibility = if (type == "festival") View.VISIBLE else View.GONE

        binding.titleText.text = if (editItem != null)
            "Edit ${type?.replaceFirstChar { it.uppercase() }}"
        else
            "Add ${type?.replaceFirstChar { it.uppercase() }}"
    }

    private fun populateFields(item: Item) {
        binding.etName.setText(item.name)
        binding.etLocation.setText(item.location)
        binding.etDescription.setText(item.description)

        binding.etTouristCount.setText(item.touristCount?.toString())
        binding.etSeasonalVisitors.setText(item.seasonalVisitors?.toString())
        binding.etRatingPlace.setText(item.ratingPlace?.toString())

        binding.etPrice.setText(item.price?.toString())
        binding.etSpicy.setText(item.spicyLevel)
        binding.etRatingFood.setText(item.ratingFood?.toString())

        binding.etRegion.setText(item.region)
        binding.etDate.setText(item.date)
        binding.etFestivalType.setText(item.festivalType)
        binding.etVisitorsEstimate.setText(item.visitorsEstimate?.toString())

        if (!item.imageUrl.isNullOrEmpty()) {
            savedLocalPath = item.imageUrl
            binding.imagePreview.setImageURI(Uri.fromFile(File(savedLocalPath!!)))
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    private fun saveItemToFirestore() {

        val userId = auth.currentUser?.uid ?: ""

        val id = editItem?.id ?: db.collection("items").document().id

        val data = mutableMapOf<String, Any>(
            "id" to id,
            "userId" to userId, // stored but not used for filtering
            "type" to (itemType ?: "")
        )

        if (itemType == "place") {
            data["name"] = binding.etName.text.toString()
            data["location"] = binding.etLocation.text.toString()
            data["description"] = binding.etDescription.text.toString()

            binding.etTouristCount.text.toString().toIntOrNull()?.let { data["touristCount"] = it }
            binding.etSeasonalVisitors.text.toString().toIntOrNull()?.let { data["seasonalVisitors"] = it }
            binding.etRatingPlace.text.toString().toDoubleOrNull()?.let { data["ratingPlace"] = it }
        }

        if (itemType == "food") {
            data["name"] = binding.etName.text.toString()
            data["location"] = binding.etLocation.text.toString()
            data["description"] = binding.etDescription.text.toString()

            binding.etPrice.text.toString().toIntOrNull()?.let { data["price"] = it }
            data["spicyLevel"] = binding.etSpicy.text.toString()
            binding.etRatingFood.text.toString().toDoubleOrNull()?.let { data["ratingFood"] = it }
        }

        if (itemType == "festival") {
            data["name"] = binding.etName.text.toString()
            data["location"] = binding.etLocation.text.toString()
            data["description"] = binding.etDescription.text.toString()

            data["region"] = binding.etRegion.text.toString()
            data["date"] = binding.etDate.text.toString()
            data["festivalType"] = binding.etFestivalType.text.toString()
            binding.etVisitorsEstimate.text.toString().toIntOrNull()?.let { data["visitorsEstimate"] = it }
        }

        savedLocalPath?.let { data["imageUrl"] = it }

        db.collection("items").document(id)
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Saved successfully!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }

    }
}
