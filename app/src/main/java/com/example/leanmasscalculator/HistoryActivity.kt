package com.example.leanmasscalculator


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.leanmasscalculator.databinding.ActivityHistoryBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHistoryBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: HistoryAdapter
    private val entries = mutableListOf<LBMHistory>()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        adapter = HistoryAdapter(entries, { entry -> confirmDelete(entry) })

        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        loadHistory()

        binding.btnDeleteAll.setOnClickListener {
            confirmDeleteAll()
        }
        binding.btnBack.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun loadHistory() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        Log.d("HISTORY", "UID = $uid")
        db.collection("users").document(uid).collection("lbmHistory")
            .orderBy("date",Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener {documents ->
            // Log.d("HISTORY", "Documents found: ${documents.size()}")
            //if (documents.isEmpty) {
                //Toast.makeText(this, "No documents found!", Toast.LENGTH_LONG).show()
                //binding.tvEmpty.visibility = View.VISIBLE
                //return@addOnSuccessListener
            //}
                entries.clear()

                for(doc in documents){
                    val entry = LBMHistory(
                        id = doc.id,
                        weight = doc.getDouble("weight") ?: 0.0,
                        height = doc.getDouble("height") ?: 0.0,
                        lbm         = doc.getDouble("lbm") ?: 0.0,
                        gender      = doc.getString("gender") ?: "",
                        isSatisfait = doc.getBoolean("isSatisfait") ?: false,
                        date        = doc.getTimestamp("date")
                    )
                    entries.add(entry)
                }

                adapter.notifyDataSetChanged()
                binding.tvEmpty.visibility =
                    if (entries.isEmpty()) View.VISIBLE else View.GONE
            }.addOnFailureListener {e ->
                Toast.makeText(this, "Error loading history", Toast.LENGTH_SHORT).show()
                //Log.e("HISTORY", "Error: ${e.message}")
            }
    }
    private fun confirmDelete(entry: LBMHistory) {
        AlertDialog.Builder(this)
            .setTitle("Delete")
            .setMessage("Delete this entry?")
            .setPositiveButton("Yes") { _, _ -> deleteEntry(entry) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteEntry(entry: LBMHistory) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("lbmHistory")
            .document(entry.id)
            .delete()
            .addOnSuccessListener {
                adapter.removeItem(entry)
                binding.tvEmpty.visibility =  if (entries.isEmpty()) View.VISIBLE else View.GONE
                Toast.makeText(this, "Deleted Successfully", Toast.LENGTH_SHORT).show()
            }
    }
    private fun confirmDeleteAll() {
        if (entries.isEmpty()) {
            Toast.makeText(this, "Nothing to delete", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Clear All")
            .setMessage("Delete all history?")
            .setPositiveButton("Yes") { _, _ -> deleteAll() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteAll() {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

            val batch = db.batch()
            for (entry in entries) {
                val ref = db.collection("users")
                    .document(uid)
                    .collection("lbmHistory")
                    .document(entry.id)
                batch.delete(ref)
            }

            batch.commit().addOnSuccessListener {
                adapter.clearAll()
                binding.tvEmpty.visibility = View.VISIBLE
                Toast.makeText(this, "All cleared Successfully", Toast.LENGTH_SHORT).show()
            }
        }

}