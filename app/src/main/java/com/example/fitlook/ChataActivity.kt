package com.example.fitlook

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChataActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var messageBox: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var headerText: TextView

    private lateinit var adapter: ChatAdapter
    private lateinit var chatRef: DatabaseReference

    private lateinit var sellerUid: String
    private lateinit var buyerId: String
    private lateinit var chatId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chata)

        recyclerView = findViewById(R.id.recyclerViewChat)
        messageBox = findViewById(R.id.editMessage)
        sendButton = findViewById(R.id.buttonSend)
        headerText = findViewById(R.id.header)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            showToast("Pengguna belum login")
            finish(); return
        }
        sellerUid = firebaseUser.uid

        buyerId = intent.getStringExtra("buyerId") ?: run {
            showToast("ID buyer tidak ditemukan")
            finish(); return
        }

        chatId = if (sellerUid < buyerId) "$sellerUid-$buyerId" else "$buyerId-$sellerUid"
        chatRef = FirebaseDatabase.getInstance().getReference("chats").child(chatId)

        adapter = ChatAdapter(currentUid = sellerUid)
        recyclerView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        recyclerView.adapter = adapter

        val userRef = FirebaseDatabase.getInstance().getReference("users").child(buyerId)
        userRef.child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                headerText.text = snapshot.getValue(String::class.java) ?: "Buyer"
            }

            override fun onCancelled(error: DatabaseError) {
                headerText.text = "Buyer"
            }
        })

        // ✅ Tambahkan participants menggunakan setValue
        chatRef.child("participants").setValue(mapOf(
            sellerUid to true,
            buyerId to true
        )).addOnSuccessListener {
            listenForMessages()
            setupTypingStatus(userRef)
        }.addOnFailureListener {
            showToast("Gagal menyimpan participants: ${it.message}")
            finish()
        }

        sendButton.setOnClickListener {
            val text = messageBox.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            val message = ChatMessage(
                senderId = sellerUid,
                message = text,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )

            chatRef.child("messages").push().setValue(message)
                .addOnSuccessListener {
                    messageBox.text.clear()
                    recyclerView.scrollToPosition(adapter.itemCount - 1)
                    chatRef.child("typing").child(sellerUid).setValue(false)
                }
                .addOnFailureListener {
                    showToast("Gagal mengirim pesan: ${it.message}")
                }
        }
    }

    private fun setupTypingStatus(userRef: DatabaseReference) {
        // Seller mengetik
        messageBox.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                chatRef.child("typing").child(sellerUid).setValue(!s.isNullOrEmpty())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Buyer sedang mengetik
        chatRef.child("typing").child(buyerId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isTyping = snapshot.getValue(Boolean::class.java) ?: false
                if (isTyping) {
                    headerText.text = "Sedang mengetik..."
                } else {
                    userRef.child("name").addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            headerText.text = snapshot.getValue(String::class.java) ?: "Buyer"
                        }

                        override fun onCancelled(error: DatabaseError) {
                            headerText.text = "Buyer"
                        }
                    })
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun listenForMessages() {
        chatRef.child("messages").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = mutableListOf<ChatMessage>()
                for (child in snapshot.children) {
                    val msg = child.getValue(ChatMessage::class.java)
                    val key = child.key

                    if (msg != null && msg.senderId == buyerId && !msg.isRead && key != null) {
                        chatRef.child("messages").child(key).child("isRead").setValue(true)
                    }

                    msg?.let { messages.add(it) }
                }
                messages.sortBy { it.timestamp }
                adapter.submitList(messages)
                recyclerView.scrollToPosition(messages.size - 1)
            }

            override fun onCancelled(error: DatabaseError) {
                showToast("Gagal memuat pesan: ${error.message}")
            }
        })
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
