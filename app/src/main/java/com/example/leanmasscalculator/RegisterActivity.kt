package com.example.leanmasscalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import com.example.leanmasscalculator.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuth : FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)



        firebaseAuth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if(firebaseAuth.currentUser != null ){
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        binding.btnRegister.setOnClickListener {
            signUp()
        }
        binding.tvAlreadyHaveAccount.setOnClickListener{
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

    }

    private fun signUp(){
        val fullName = binding.fullName.editText?.text.toString().trim()
        val email = binding.textInputLayoutEmail.editText?.text.toString().trim()
        val confirmPass = binding.textInputLayoutConfirmPassword.editText?.text.toString().trim()
        val password = binding.textInputLayoutPassword.editText?.text.toString().trim()

        binding.textInputLayoutConfirmPassword.isErrorEnabled = false
        binding.textInputLayoutPassword.isErrorEnabled = false
        binding.fullName.isErrorEnabled= false
        binding.textInputLayoutEmail.isErrorEnabled = false


        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPass.isEmpty()) {
            binding.fullName.isErrorEnabled = true
            binding.textInputLayoutEmail.isErrorEnabled = true
            binding.textInputLayoutPassword.isErrorEnabled = true
            binding.textInputLayoutConfirmPassword.isErrorEnabled = true
            Toast.makeText(this, "Empty Fields are Not Allowed!", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 8) {
            binding.textInputLayoutPassword.error = "Password must be more than 8 characters"
            binding.textInputLayoutPassword.isErrorEnabled = true
            return
        }

        if (password != confirmPass) {
            binding.textInputLayoutPassword.error = "Passwords do not match"
            binding.textInputLayoutConfirmPassword.error = "Passwords do not match"
            binding.textInputLayoutPassword.isErrorEnabled = true
            binding.textInputLayoutConfirmPassword.isErrorEnabled = true
            return
        }

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {

                    val uid = firebaseAuth.currentUser!!.uid

                    val userData = hashMapOf(
                        "fullName"  to fullName,
                        "email"     to email,
                        "createdAt" to com.google.firebase.Timestamp.now()
                    )

                    db.collection("users")
                        .document(uid)
                        .set(userData)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Compte créé avec succès!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Erreur Firestore: ${e.message}", Toast.LENGTH_SHORT).show()
                        }

                } else {
                    Toast.makeText(this, "Erreur : ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }



}