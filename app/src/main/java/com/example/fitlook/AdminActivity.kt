package com.example.fitlook

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class AdminActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        val inputMakanButton = findViewById<ImageButton>(R.id.inputmakan)
        val chatButton = findViewById<ImageButton>(R.id.btnChat)
        val ordersButton = findViewById<ImageButton>(R.id.btnOrderQueue)

        // ➤ Tombol: Navigasi ke halaman input makanan
        inputMakanButton.setOnClickListener {
            startActivity(Intent(this, InputMActivity::class.java))
        }

        // ➤ Tombol: Navigasi ke halaman antrian pesanan (RecyclerView)
        ordersButton.setOnClickListener {
            val sellerUid = auth.currentUser?.uid
            if (sellerUid == null) {
                showToast("Silakan login terlebih dahulu.")
                return@setOnClickListener
            }

            val intent = Intent(this, AdminOrderQueueActivity::class.java)
            startActivity(intent)
        }

        // ➤ Tombol: Navigasi ke halaman chat seller
        chatButton.setOnClickListener {
            val sellerUid = auth.currentUser?.uid
            if (sellerUid == null) {
                showToast("Silakan login terlebih dahulu.")
                return@setOnClickListener
            }

            val chatsRef = database.child("chats")
            val query = chatsRef.orderByChild("participants/$sellerUid").equalTo(true)

            query.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var userUidFound: String? = null

                    for (chatSnapshot in snapshot.children) {
                        val participants = chatSnapshot.child("participants").value as? Map<*, *> ?: continue
                        for ((key, value) in participants) {
                            val uid = key?.toString() ?: continue
                            if (uid != sellerUid && value == true) {
                                userUidFound = uid
                                break
                            }
                        }
                        if (userUidFound != null) break
                    }

                    if (userUidFound != null) {
                        val intent = Intent(this@AdminActivity, ChataActivity::class.java)
                        intent.putExtra("USER_UID", userUidFound)
                        startActivity(intent)
                    } else {
                        showToast("Belum ada user yang mengirim pesan.")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    showToast("Gagal memuat chat: ${error.message}")
                }
            })
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
