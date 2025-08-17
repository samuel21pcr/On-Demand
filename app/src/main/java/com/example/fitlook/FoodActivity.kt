package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class FoodActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var foodAdapter: FoodAdapter
    private lateinit var searchView: SearchView

    private val foodList = mutableListOf<Food>()

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_food)

        recyclerView = findViewById(R.id.recyclerView)
        searchView = findViewById(R.id.search)

        recyclerView.layoutManager = LinearLayoutManager(this)
        foodAdapter = FoodAdapter(foodList,
            onOrderClick = { food ->
                // Aksi saat tombol "Pesan Sekarang" ditekan
                Toast.makeText(this, "Memesan: ${food.name}", Toast.LENGTH_SHORT).show()
            },
            onChatClick = { sellerUid ->
                // Kirim ke ChatActivity dengan UID penjual
                val currentUser = auth.currentUser
                if (currentUser != null && currentUser.uid != sellerUid) {
                    val intent = Intent(this, ChatActivity::class.java)
                    intent.putExtra("receiverUid", sellerUid)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Tidak dapat mengirim pesan ke diri sendiri", Toast.LENGTH_SHORT).show()
                }
            }
        )
        recyclerView.adapter = foodAdapter

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("foods")

        loadFoods()

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })
    }

    private fun loadFoods() {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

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


    private fun filterList(query: String?) {
        val filteredList = if (!query.isNullOrEmpty()) {
            foodList.filter { it.name.contains(query, ignoreCase = true) }
        } else {
            foodList
        }
        foodAdapter = FoodAdapter(filteredList,
            onOrderClick = { food ->
                Toast.makeText(this, "Memesan: ${food.name}", Toast.LENGTH_SHORT).show()
            },
            onChatClick = { sellerUid ->
                val currentUser = auth.currentUser
                if (currentUser != null && currentUser.uid != sellerUid) {
                    val intent = Intent(this, ChatActivity::class.java)
                    intent.putExtra("receiverUid", sellerUid)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Tidak dapat mengirim pesan ke diri sendiri", Toast.LENGTH_SHORT).show()
                }
            }
        )
        recyclerView.adapter = foodAdapter
    }
}
