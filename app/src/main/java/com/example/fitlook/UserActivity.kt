package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class UserActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var foodAdapter: FoodAdapter
    private val foodList = mutableListOf<Food>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        // Inisialisasi RecyclerView
        recyclerView = findViewById(R.id.foodRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Inisialisasi adapter
        foodAdapter = FoodAdapter(
            foodList,
            onOrderClick = { selectedFood ->
                Toast.makeText(this, "Kamu memesan: ${selectedFood.name}", Toast.LENGTH_SHORT).show()
            },
            onChatClick = { sellerUid ->
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra("sellerUid", sellerUid)
                startActivity(intent)
            }
        )
        recyclerView.adapter = foodAdapter

        // Ambil data makanan dari Firestore
        fetchFoodFromFirestore()

        // Tombol chat ke admin
        findViewById<ImageButton>(R.id.searchButton).setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("sellerUid", "admin_uid")
            startActivity(intent)
        }

        // Navigasi bawah
        findViewById<ImageButton>(R.id.food).setOnClickListener {
            startActivity(Intent(this, FoodActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.home).setOnClickListener {
            Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show()
        }
        findViewById<LinearLayout>(R.id.orders).setOnClickListener {
            startActivity(Intent(this, RiwayatActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun fetchFoodFromFirestore() {
        val db = FirebaseFirestore.getInstance()

        db.collection("foods")
            .get()
            .addOnSuccessListener { result ->
                foodList.clear()
                for (document in result) {
                    val food = Food(
                        id = document.getString("id") ?: "",
                        name = document.getString("name") ?: "",
                        description = document.getString("description") ?: "",
                        price = (document.getLong("price") ?: 0).toInt(),
                        sellerUid = document.getString("sellerUid") ?: "",
                        imageBase64 = document.getString("imageBase64") ?: ""
                    )
                    foodList.add(food)
                }
                foodAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal memuat data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

}
