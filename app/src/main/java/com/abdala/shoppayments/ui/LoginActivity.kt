package com.abdala.shoppayments.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.abdala.shoppayments.R
import com.abdala.shoppayments.data.DeviceRepository
import com.abdala.shoppayments.data.FirebaseAuthRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (FirebaseAuthRepository.isLoggedIn()) {
            routeAfterLogin()
            return
        }

        val etEmail = findViewById<TextInputEditText>(R.id.et_email)
        val etPassword = findViewById<TextInputEditText>(R.id.et_password)
        val btnLogin = findViewById<MaterialButton>(R.id.btn_login)

        btnLogin.setOnClickListener {
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString().orEmpty()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Fill in both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirebaseAuthRepository.signIn(
                email = email,
                password = password,
                onSuccess = { routeAfterLogin() },
                onError = { message ->
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun routeAfterLogin() {
        if (DeviceRepository.hasLocalBinding(this)) {
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, ShopBindingActivity::class.java))
        }
        finish()
    }
}