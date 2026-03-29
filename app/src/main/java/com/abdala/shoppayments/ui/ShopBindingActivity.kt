package com.abdala.shoppayments.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.abdala.shoppayments.R
import com.abdala.shoppayments.data.FirebaseBindingRepository
import com.abdala.shoppayments.data.FirebaseAuthRepository
import com.abdala.shoppayments.data.DeviceRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ShopBindingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop_binding)

        val etShopId = findViewById<TextInputEditText>(R.id.et_shop_id)
        val btnSave = findViewById<MaterialButton>(R.id.btn_save_shop)

        btnSave.setOnClickListener {
            val shopId = etShopId.text?.toString()?.trim().orEmpty()

            if (shopId.isBlank()) {
                Toast.makeText(this, "Enter shop ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!FirebaseAuthRepository.isLoggedIn()) {
                Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            DeviceRepository.saveShopId(this, shopId)
            FirebaseBindingRepository.saveBinding(this, shopId)

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}