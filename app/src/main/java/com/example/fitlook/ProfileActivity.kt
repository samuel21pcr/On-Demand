package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        // Bind TextViews dari layout
        nameTextView = findViewById(R.id.nameTextView)
        emailTextView = findViewById(R.id.emailTextView)

        // Ambil data user dari Firebase
        val user = auth.currentUser
        if (user != null) {
            val uid = user.uid
            db.collection("users").document(uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        nameTextView.text = document.getString("name") ?: "Nama tidak ditemukan"
                        emailTextView.text = document.getString("email") ?: "Email tidak ditemukan"
                    } else {
                        Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show()
        }

        // === Bottom Navigation ===
        val homeBtn = findViewById<LinearLayout>(R.id.home)
        val ordersBtn = findViewById<LinearLayout>(R.id.orders)
        val profileBtn = findViewById<LinearLayout>(R.id.profile)

        homeBtn.setOnClickListener {
            Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, UserActivity::class.java))
        }

        ordersBtn.setOnClickListener {
            Toast.makeText(this, "Orders Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, RiwayatActivity::class.java))
        }

        profileBtn.setOnClickListener {
            Toast.makeText(this, "Profile Clicked", Toast.LENGTH_SHORT).show()
            // Tetap di ProfileActivity
        }
    }
}
