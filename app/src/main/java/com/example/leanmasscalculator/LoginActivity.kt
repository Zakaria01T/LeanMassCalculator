package com.example.leanmasscalculator

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import android.util.Log
import android.widget.Toast
import com.example.leanmasscalculator.databinding.ActivityLoginBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var firebaseAuth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (FirebaseAuth.getInstance().currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return  // ← important pour ne pas continuer onCreate
        }
        firebaseAuth = FirebaseAuth.getInstance()
        binding.CreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.textInputLayoutEmail.isErrorEnabled = false
        binding.textInputLayoutPassword.isErrorEnabled = false

        binding.btnConnect.setOnClickListener {

            val email = binding.textInputLayoutEmail.editText?.text.toString()
            val password = binding.textInputLayoutPassword.editText?.text.toString()

            if(email.isEmpty() || password.isEmpty()){
                if(email.isEmpty()){
                    binding.textInputLayoutEmail.error = "Email est obligatoir"
                    binding.textInputLayoutEmail.isErrorEnabled = true
                }
                if(password.isEmpty()){
                    binding.textInputLayoutPassword.error = "le mot de passe est obligatoir"
                    binding.textInputLayoutPassword.isErrorEnabled = true
                }
            }else{
                signIn(email, password)
            }

        }

    }

    fun signIn(email: String, password: String) {
        firebaseAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener {task ->
            if(task.isSuccessful){
                Toast.makeText(this, "User Logged in successfuly", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                binding.textInputLayoutEmail.error = " "
                binding.textInputLayoutEmail.isErrorEnabled = true
                binding.textInputLayoutPassword.error = "Email ou mot de passe incorrect"
                binding.textInputLayoutPassword.isErrorEnabled = true
            }
        }

    }
    override fun onResume() {
        super.onResume()

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}