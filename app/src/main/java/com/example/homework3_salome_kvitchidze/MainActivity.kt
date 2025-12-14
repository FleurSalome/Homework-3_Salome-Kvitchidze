package com.example.homework3_salome_kvitchidze

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductAdapter

    private lateinit var progress: CircularProgressIndicator
    private lateinit var tvEmpty: TextView

    private val productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        progress = findViewById(R.id.progress)
        tvEmpty = findViewById(R.id.tvEmpty)

        recyclerView = findViewById(R.id.rvProducts)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ProductAdapter(productList) { product ->
            val name = product.name ?: "No name"
            val price = product.price?.let { "$${String.format("%.2f", it)}" } ?: "N/A"
            val desc = product.description ?: ""

            Toast.makeText(this, "$name\nPrice: $price\n$desc", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = adapter

        progress.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        val dbRef = FirebaseDatabase.getInstance().getReference("products")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tempList = mutableListOf<Product>()

                for (child in snapshot.children) {
                    val map = child.value as? Map<*, *> ?: continue

                    val id = map["id"]?.toString()
                    val name = map["name"]?.toString()
                    val description = map["description"]?.toString()

                    val priceAny = map["price"]
                    val price = when (priceAny) {
                        is Number -> priceAny.toDouble()
                        is String -> priceAny.toDoubleOrNull()
                        else -> null
                    }

                    tempList.add(Product(id, name, price, description))
                }

                adapter.updateData(tempList)

                progress.visibility = View.GONE
                tvEmpty.visibility = if (tempList.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                progress.visibility = View.GONE
                Toast.makeText(this@MainActivity, "Firebase error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
