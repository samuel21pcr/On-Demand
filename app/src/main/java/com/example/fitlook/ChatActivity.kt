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

class ChatActivity : AppCompatActivity() {

    private lateinit var chatRef: DatabaseReference
    private lateinit var adapter: ChatAdapter

    private lateinit var recyclerView: RecyclerView
    private lateinit var messageBox: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var headerText: TextView

    private lateinit var currentUserId: String
    private lateinit var otherUserId: String
    private lateinit var chatId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        recyclerView = findViewById(R.id.recyclerViewChat)
        messageBox = findViewById(R.id.editMessage)
        sendButton = findViewById(R.id.buttonSend)
        headerText = findViewById(R.id.header)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            Toast.makeText(this, "Pengguna belum login!", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        currentUserId = firebaseUser.uid

        otherUserId = intent.getStringExtra("sellerUid") ?: run {
            Toast.makeText(this, "ID lawan chat tidak ditemukan!", Toast.LENGTH_SHORT).show()
            finish(); return
        }

        chatId = if (currentUserId < otherUserId) "$currentUserId-$otherUserId" else "$otherUserId-$currentUserId"
        chatRef = FirebaseDatabase.getInstance().getReference("chats").child(chatId)

        adapter = ChatAdapter(currentUid = currentUserId)
        recyclerView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        recyclerView.adapter = adapter

        val userRef = FirebaseDatabase.getInstance().getReference("users").child(otherUserId)
        userRef.child("name").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                headerText.text = snapshot.getValue(String::class.java) ?: "Pengguna"
            }

            override fun onCancelled(error: DatabaseError) {
                headerText.text = "Seller"
            }
        })

        // ✅ Tambahkan participants secara eksplisit agar lulus rules Firebase
        chatRef.child("participants").setValue(mapOf(
            currentUserId to true,
            otherUserId to true
        )).addOnSuccessListener {
            setupChatListeners(userRef)
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal inisialisasi chat: ${it.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupChatListeners(userRef: DatabaseReference) {
        listenForMessages()

        messageBox.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                chatRef.child("typing").child(currentUserId).setValue(!s.isNullOrEmpty())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        chatRef.child("typing").child(otherUserId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val isTyping = snapshot.getValue(Boolean::class.java) ?: false
                    if (isTyping) {
                        headerText.text = "Sedang mengetik..."
                    } else {
                        userRef.child("name").addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                headerText.text = snapshot.getValue(String::class.java) ?: "Seller"
                            }

                            override fun onCancelled(error: DatabaseError) {
                                headerText.text = "Seller"
                            }
                        })
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        sendButton.setOnClickListener {
            val msg = messageBox.text.toString().trim()
            if (msg.isEmpty()) return@setOnClickListener

            val message = ChatMessage(
                senderId = currentUserId,
                message = msg,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )

            chatRef.child("messages").push().setValue(message)
                .addOnSuccessListener {
                    messageBox.text.clear()
                    recyclerView.scrollToPosition(adapter.itemCount - 1)
                    chatRef.child("typing").child(currentUserId).setValue(false)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal mengirim pesan: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun listenForMessages() {
        chatRef.child("messages").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = mutableListOf<ChatMessage>()
                for (child in snapshot.children) {
                    val msg = child.getValue(ChatMessage::class.java)
                    val key = child.key

                    if (msg != null && msg.senderId == otherUserId && !msg.isRead && key != null) {
                        chatRef.child("messages").child(key).child("isRead").setValue(true)
                    }

                    msg?.let { messages.add(it) }
                }
                messages.sortBy { it.timestamp }
                adapter.submitList(messages)
                recyclerView.scrollToPosition(messages.size - 1)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ChatActivity, "Gagal memuat pesan: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
