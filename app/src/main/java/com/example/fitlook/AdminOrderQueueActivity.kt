package com.example.fitlook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

data class OrderItem(
    val buyerId: String = "",
    val foodId: String = "",
    var status: String = "pending"
)

class AdminOrderQueueActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: OrderAdapter
    private val orderList = mutableListOf<OrderItem>()
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private lateinit var sellerUid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_order_queue)

        recyclerView = findViewById(R.id.recyclerOrderQueue)
        recyclerView.layoutManager = LinearLayoutManager(this)

        auth = FirebaseAuth.getInstance()
        sellerUid = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Silakan login terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return
        }

        adapter = OrderAdapter(orderList, sellerUid)
        recyclerView.adapter = adapter

        database = FirebaseDatabase.getInstance().reference
        val ordersRef = database.child("orders").child(sellerUid)

        ordersRef.orderByChild("timestamp")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    orderList.clear()
                    if (!snapshot.exists()) {
                        Toast.makeText(this@AdminOrderQueueActivity, "Tidak ada pesanan.", Toast.LENGTH_SHORT).show()
                        adapter.notifyDataSetChanged()
                        return
                    }

                    for (orderSnap in snapshot.children) {
                        val buyerId = orderSnap.child("buyerId").getValue(String::class.java) ?: continue
                        val foodId = orderSnap.child("foodId").getValue(String::class.java) ?: continue
                        val status = orderSnap.child("status").getValue(String::class.java) ?: "pending"
                        orderList.add(OrderItem(buyerId, foodId, status))
                    }

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@AdminOrderQueueActivity, "Gagal memuat pesanan: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    class OrderAdapter(
        private val items: MutableList<OrderItem>,
        private val sellerUid: String
    ) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

        inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val buyerText: TextView = itemView.findViewById(R.id.tvBuyerId)
            val foodText: TextView = itemView.findViewById(R.id.tvFoodId)
            val statusText: TextView = itemView.findViewById(R.id.tvStatus)
            val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
            val btnReject: Button = itemView.findViewById(R.id.btnReject)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
            return OrderViewHolder(view)
        }

        override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
            val order = items[position]
            val context = holder.itemView.context
            holder.buyerText.text = "Buyer: ${order.buyerId}"
            holder.foodText.text = "Makanan: ${order.foodId}"
            holder.statusText.text = "Status: ${order.status}"

            // Tombol Terima
            holder.btnAccept.setOnClickListener {
                val orderRef = FirebaseDatabase.getInstance().getReference("orders")
                    .child(sellerUid)

                orderRef.get().addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        if (child.child("buyerId").value == order.buyerId &&
                            child.child("foodId").value == order.foodId) {

                            child.ref.child("status").setValue("accepted")
                            Toast.makeText(context, "Pesanan diterima", Toast.LENGTH_SHORT).show()
                            order.status = "accepted"
                            notifyItemChanged(position)
                            break
                        }
                    }
                }
            }

            // Tombol Tolak
            holder.btnReject.setOnClickListener {
                val orderRef = FirebaseDatabase.getInstance().getReference("orders")
                    .child(sellerUid)

                orderRef.get().addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        if (child.child("buyerId").value == order.buyerId &&
                            child.child("foodId").value == order.foodId) {

                            child.ref.removeValue()
                            Toast.makeText(context, "Pesanan ditolak", Toast.LENGTH_SHORT).show()
                            items.removeAt(position)
                            notifyItemRemoved(position)
                            break
                        }
                    }
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
