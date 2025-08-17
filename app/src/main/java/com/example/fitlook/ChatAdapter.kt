package com.example.fitlook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val currentUid: String) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    private val messages = mutableListOf<ChatMessage>()

    fun submitList(newMessages: List<ChatMessage>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textLeft: TextView = itemView.findViewById(R.id.textMessageLeft)
        val textRight: TextView = itemView.findViewById(R.id.textMessageRight)
        val statusIcon: ImageView = itemView.findViewById(R.id.statusIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = messages[position]

        if (chat.senderId == currentUid) {
            // Chat dari user sendiri (buyer atau seller)
            holder.textRight.visibility = View.VISIBLE
            holder.textRight.text = chat.message

            holder.textLeft.visibility = View.GONE
            holder.textLeft.text = ""

            holder.statusIcon.visibility = View.VISIBLE
            holder.statusIcon.setImageResource(
                if (chat.isRead) R.drawable.ic_double_check
                else R.drawable.ic_single_check
            )

        } else {
            // Chat dari lawan bicara
            holder.textLeft.visibility = View.VISIBLE
            holder.textLeft.text = chat.message

            holder.textRight.visibility = View.GONE
            holder.textRight.text = ""

            holder.statusIcon.visibility = View.GONE // Tidak tampilkan untuk lawan bicara
        }
    }

    override fun getItemCount(): Int = messages.size
}