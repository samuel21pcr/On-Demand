package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Menghubungkan elemen XML dengan Kotlin
        val btnRegister: Button = findViewById(R.id.btnRegister)
        val textSignIn: TextView = findViewById(R.id.textSignIn)

        // Handler untuk delay klik
        val handler = Handler(Looper.getMainLooper())

        // Event klik tombol Register
        btnRegister.setOnClickListener {
            btnRegister.isEnabled = false // Mencegah double click
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)


            // Aktifkan kembali tombol setelah 1 detik
            handler.postDelayed({ btnRegister.isEnabled = true }, 1000)
        }

        // Event klik teks Sign In
        textSignIn.setOnClickListener {
            textSignIn.isEnabled = false // Mencegah double click
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // Aktifkan kembali teks setelah 1 detik
            handler.postDelayed({ textSignIn.isEnabled = true }, 1000)
        }
    }
}
