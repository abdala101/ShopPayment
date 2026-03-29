package com.abdala.shoppayments.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object FirebaseBindingRepository {

    private val root by lazy { FirebaseDatabase.getInstance().reference }
    private val auth by lazy { FirebaseAuth.getInstance() }

    fun saveBinding(context: Context, shopId: String) {
        val currentUser = auth.currentUser ?: return
        val deviceUuid = DeviceRepository.getOrCreateDeviceUuid(context)
        val binding = ShopBinding(
            shopId = shopId.trim(),
            deviceUuid = deviceUuid,
            authUid = currentUser.uid,
            deviceLabel = DeviceRepository.getDeviceLabel(),
            createdAt = System.currentTimeMillis(),
            lastSeenAt = System.currentTimeMillis()
        )

        root.child("shops")
            .child(binding.shopId)
            .child("binding")
            .child(binding.deviceUuid)
            .setValue(binding)

        DeviceRepository.saveShopId(context, binding.shopId)
    }

    fun saveTransaction(record: TransactionRecord) {
        val key = if (record.id.isBlank()) {
            root.push().key ?: System.currentTimeMillis().toString()
        } else {
            record.id
        }

        root.child("shops")
            .child(record.shopId)
            .child("transactions")
            .child(key)
            .setValue(record.copy(id = key))
    }

    fun checkLocalBinding(
        context: Context,
        onMatch: () -> Unit,
        onMissingRemote: () -> Unit,
        onMismatch: (ShopBinding?) -> Unit
    ) {
        val shopId = DeviceRepository.getShopId(context)
        val deviceUuid = DeviceRepository.getOrCreateDeviceUuid(context)

        if (shopId.isNullOrBlank()) {
            onMissingRemote()
            return
        }

        root.child("shops")
            .child(shopId)
            .child("binding")
            .child(deviceUuid)
            .get()
            .addOnSuccessListener { snapshot ->
                val remote = snapshot.getValue(ShopBinding::class.java)
                if (remote == null) {
                    onMissingRemote()
                } else if (remote.shopId == shopId && remote.deviceUuid == deviceUuid) {
                    onMatch()
                } else {
                    onMismatch(remote)
                }
            }
            .addOnFailureListener {
                onMissingRemote()
            }
    }
}