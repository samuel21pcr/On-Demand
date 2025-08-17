package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        val editEmail: EditText = findViewById(R.id.editEmailOrUsername)
        val editPassword: EditText = findViewById(R.id.editPassword)
        val btnLogin: Button = findViewById(R.id.btnLogin)
        val textForgotPassword: TextView = findViewById(R.id.textForgotPassword)
        val textRegister: TextView = findViewById(R.id.textRegister)

        btnLogin.setOnClickListener {
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid
                        if (uid == null) {
                            Toast.makeText(this, "Gagal mendapatkan UID", Toast.LENGTH_SHORT).show()
                            return@addOnCompleteListener
                        }

                        // Ambil data role dari /users/{uid}/role
                        database.child(uid).child("role")
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(snapshot: DataSnapshot) {
                                    if (snapshot.exists()) {
                                        val role = snapshot.getValue(String::class.java)
                                        when (role) {
                                            "admin" -> {
                                                startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                                                finish()
                                            }
                                            "user" -> {
                                                startActivity(Intent(this@LoginActivity, UserActivity::class.java))
                                                finish()
                                            }
                                            else -> {
                                                Toast.makeText(this@LoginActivity, "Role tidak dikenali", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    } else {
                                        Toast.makeText(this@LoginActivity, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show()
                                    }
                                }

                                override fun onCancelled(error: DatabaseError) {
                                    Toast.makeText(this@LoginActivity, "Gagal membaca data: ${error.message}", Toast.LENGTH_SHORT).show()
                                }
                            })

                    } else {
                        Toast.makeText(this, "Login gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        // Reset Password
        textForgotPassword.setOnClickListener {
            val email = editEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Masukkan email untuk reset password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(this, "Link reset dikirim ke email", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal kirim reset: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }

        // Navigasi ke halaman register
        textRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
