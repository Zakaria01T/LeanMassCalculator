package com.example.leanmasscalculator

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.leanmasscalculator.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)  // initialiser d'abord
        setContentView(binding.root)
        db = FirebaseFirestore.getInstance()
        loadUserName()

        binding.btnCalculate.setOnClickListener {
            calculateLBM()

        }
        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

    }
    private fun calculateLBM(){
        binding.textInputLayoutWeight.error = null
        binding.textInputLayoutHeight.error = null

        val weight = binding.editTextWeight.text.toString().toDoubleOrNull()
        val height = binding.editTextHeight.text.toString().toDoubleOrNull()

        if (weight == null) {
            binding.textInputLayoutWeight.error = "Weight is required"
            return
        }
        if (height == null) {
            binding.textInputLayoutHeight.error = "Height is required"
            return
        }
        if (weight <= 0 || weight > 300) {
            binding.textInputLayoutWeight.error = "Enter a valid weight"
            return
        }
        if (height <= 0 || height > 250) {
            binding.textInputLayoutHeight.error = "Enter a valid height"
            return
        }
        val isMale = binding.radioGroupGender.checkedRadioButtonId == R.id.radioMale
        val lbm = if (isMale)
            (0.407 * weight) + (0.267 * height) - 19.2
        else
            (0.252 * weight) + (0.473 * height) - 48.3

        val norm = if (isMale)
            resources.getInteger(R.integer.lbm_norm_homme)
        else
            resources.getInteger(R.integer.lbm_norm_femme)

        showResult(lbm, norm, weight, height, isMale)

    }

    private fun showResult(lbm: Double, norm: Int, weight: Double, height: Double, isMale: Boolean){
        val isSatisfait = lbm >= norm
        binding.cardResult.visibility = View.VISIBLE
        binding.tvLBMValue.text = String.format(Locale.getDefault(),"%.1f kg", lbm)
        if (isSatisfait) {
            binding.imgResultIcon.text = "✅"
            binding.chipResultStatus.text = "Satisfactory Result"
            binding.chipResultStatus.setChipBackgroundColorResource(R.color.green_light)
        } else {
            binding.imgResultIcon.text = "⚠️"
            binding.chipResultStatus.text = "Result to monitor"
            binding.chipResultStatus.setChipBackgroundColorResource(R.color.orange_light)
        }
        saveLBMHistory(lbm, weight, height, isMale, isSatisfait)
    }

    private fun saveLBMHistory(lbm: Double, weight: Double, height: Double, isMale: Boolean, isSatisfait: Boolean){
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val hist = hashMapOf(
            "weight" to weight,
            "height" to height,
            "lbm" to lbm,
            "gender" to if(isMale) "Male" else "Female",
            "isSatisfait" to isSatisfait,
            "date" to com.google.firebase.Timestamp.now()
        )
        db.collection("users").document(uid).collection("lbmHistory").add(hist)
    }


    private fun loadUserName(){
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if(uid != null){
            db.collection("users").document(uid).get()
                .addOnSuccessListener { document ->
                    if(document.exists()){
                        val fullName = document.getString("fullName")
                        binding.tvWelcome.text = "Welcome, $fullName"
                    }

                }
        }
    }
}
