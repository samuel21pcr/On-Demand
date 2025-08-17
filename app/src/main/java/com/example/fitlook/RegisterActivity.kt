package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val editUsername: EditText = findViewById(R.id.editUsername)
        val editEmail: EditText = findViewById(R.id.editEmail)
        val editPassword: EditText = findViewById(R.id.editPassword)
        val editConfirmPassword: EditText = findViewById(R.id.editConfirmPassword)
        val btnRegister: Button = findViewById(R.id.btnRegister)
        val radioAdmin: RadioButton = findViewById(R.id.radioAdmin)
        val radioUser: RadioButton = findViewById(R.id.radioUser)

        btnRegister.setOnClickListener {
            val username = editUsername.text.toString().trim()
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()
            val confirmPassword = editConfirmPassword.text.toString().trim()

            // Validasi input
            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                showToast("Harap isi semua kolom!")
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showToast("Format email tidak valid")
                return@setOnClickListener
            }
            if (password.length < 6) {
                showToast("Password minimal 6 karakter")
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                showToast("Password tidak cocok!")
                return@setOnClickListener
            }
            if (!radioAdmin.isChecked && !radioUser.isChecked) {
                showToast("Pilih role terlebih dahulu")
                return@setOnClickListener
            }

            val role = if (radioAdmin.isChecked) "admin" else "user"
            registerNow(email, password, username, role)
        }
    }

    private fun registerNow(email: String, password: String, username: String, role: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: return@addOnCompleteListener

                    val userData = mapOf(
                        "uid" to uid,
                        "name" to username,
                        "email" to email,
                        "role" to role
                    )

                    FirebaseDatabase.getInstance().getReference("users")
                        .child(uid)
                        .setValue(userData)
                        .addOnSuccessListener {
                            showToast("Registrasi berhasil!")

                            val intent = when (role) {
                                "admin" -> Intent(this, AdminActivity::class.java)
                                else -> Intent(this, UserActivity::class.java)
                            }

                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener {
                            showToast("Gagal menyimpan data: ${it.message}")
                        }

                } else {
                    val message = task.exception?.message ?: "Terjadi kesalahan"
                    showToast("Registrasi gagal: $message")
                }
            }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
