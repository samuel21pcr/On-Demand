package com.example.fitlook

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Model data untuk makanan
data class Food(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val sellerUid: String = "",
    val imageBase64: String = "",
    val source: String = "" // Tambahan untuk filter data dari Firestore
)

class FoodAdapter(
    private val foodList: List<Food>,
    private val onOrderClick: (Food) -> Unit,
    private val onChatClick: (String) -> Unit // UID seller
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    inner class FoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameText: TextView = itemView.findViewById(R.id.foodName)
        val priceText: TextView = itemView.findViewById(R.id.foodPrice)
        val foodImage: ImageView = itemView.findViewById(R.id.foodImage)
        val orderButton: Button = itemView.findViewById(R.id.btnOrder)
        val chatButton: ImageView = itemView.findViewById(R.id.btnChat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.food, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foodList[position]

        holder.nameText.text = food.name
        holder.priceText.text = "Rp ${food.price}"

        // Decode Base64 ke Bitmap
        if (food.imageBase64.isNotEmpty()) {
            try {
                val imageBytes = Base64.decode(food.imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                holder.foodImage.setImageBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
                holder.foodImage.setImageResource(R.drawable.error) // fallback kalau decode gagal
            }
        } else {
            holder.foodImage.setImageResource(R.drawable.placeholder) // placeholder kalau tidak ada gambar
        }

        holder.orderButton.setOnClickListener {
            onOrderClick(food)
        }

        holder.chatButton.setOnClickListener {
            onChatClick(food.sellerUid)
        }
    }

    override fun getItemCount(): Int = foodList.size
}
