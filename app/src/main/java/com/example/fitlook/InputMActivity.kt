package com.example.fitlook

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream
import java.util.*

class InputMActivity : AppCompatActivity() {

    private lateinit var foodName: EditText
    private lateinit var foodDescription: EditText
    private lateinit var foodPrice: EditText
    private lateinit var submitButton: Button
    private lateinit var pickImageButton: Button
    private lateinit var foodImageView: ImageView

    private var imageUri: Uri? = null

    // ActivityResultLauncher
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_mactivity)

        foodName = findViewById(R.id.etFoodName)
        foodDescription = findViewById(R.id.etFoodDescription)
        foodPrice = findViewById(R.id.etFoodPrice)
        submitButton = findViewById(R.id.btnSubmit)
        pickImageButton = findViewById(R.id.PickImage)
        foodImageView = findViewById(R.id.FoodImage)

        // Image picker
        imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data?.data != null) {
                imageUri = result.data?.data
                foodImageView.setImageURI(imageUri)
            }
        }

        pickImageButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
            }
            imagePickerLauncher.launch(Intent.createChooser(intent, "Pilih Gambar"))
        }

        submitButton.setOnClickListener {
            val name = foodName.text.toString().trim()
            val description = foodDescription.text.toString().trim()
            val priceText = foodPrice.text.toString().trim()
            val sellerUid = FirebaseAuth.getInstance().currentUser?.uid

            if (name.isEmpty() || description.isEmpty() || priceText.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Semua kolom dan gambar wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceText.toIntOrNull()
            if (price == null || price <= 0) {
                Toast.makeText(this, "Harga tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (sellerUid.isNullOrEmpty()) {
                Toast.makeText(this, "Gagal membaca UID pengguna", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imageBase64 = convertImageToBase64()
            if (imageBase64 == null) {
                Toast.makeText(this, "Gagal mengonversi gambar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveFoodToFirestore(name, description, price, imageBase64, sellerUid)
        }
    }

    private fun convertImageToBase64(): String? {
        val drawable = foodImageView.drawable as? BitmapDrawable ?: return null
        val bitmap: Bitmap = drawable.bitmap
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val byteArray = baos.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun saveFoodToFirestore(name: String, description: String, price: Int, imageBase64: String, sellerUid: String) {
        val db = FirebaseFirestore.getInstance()
        val foodId = UUID.randomUUID().toString()

        val newFood = hashMapOf(
            "id" to foodId,
            "name" to name,
            "description" to description,
            "price" to price,
            "imageBase64" to imageBase64,
            "sellerUid" to sellerUid
        )

        db.collection("foods")
            .document(foodId)
            .set(newFood)
            .addOnSuccessListener {
                Toast.makeText(this, "Menu berhasil disimpan", Toast.LENGTH_SHORT).show()
                resetForm()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menyimpan data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun resetForm() {
        foodName.text.clear()
        foodDescription.text.clear()
        foodPrice.text.clear()
        foodImageView.setImageResource(android.R.color.darker_gray)
        imageUri = null
    }
}
