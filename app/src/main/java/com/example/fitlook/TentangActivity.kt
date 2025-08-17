package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TentangActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tentang)
        // === Bottom Navigation Buttons ===
        val homeBtn = findViewById<LinearLayout>(R.id.home)
        val ordersBtn = findViewById<LinearLayout>(R.id.orders)
        val profileBtn = findViewById<LinearLayout>(R.id.profile)

        homeBtn.setOnClickListener {
            Toast.makeText(this, "Home Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, UserActivity::class.java))
        }

        ordersBtn.setOnClickListener {
            Toast.makeText(this, "Orders Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, RiwayatActivity::class.java)) // Ganti dengan halaman pesanan
        }

        profileBtn.setOnClickListener {
            Toast.makeText(this, "Profile Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}