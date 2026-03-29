package com.abdala.shoppayments.data

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object FirebaseTransactionRepository {

    private val root: DatabaseReference by lazy {
        FirebaseDatabase.getInstance().reference
    }

    fun deviceRoot(shopId: String): DatabaseReference {
        return root.child("shops").child(shopId)
    }

    fun saveTransaction(record: TransactionRecord) {
        val key = if (record.id.isBlank()) {
            root.push().key ?: System.currentTimeMillis().toString()
        } else {
            record.id
        }

        deviceRoot(record.shopId)
            .child("transactions")
            .child(key)
            .setValue(record.copy(id = key))
    }

    fun deleteTransaction(
        shopId: String,
        transactionId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        root.child("shops")
            .child(shopId)
            .child("transactions")
            .child(transactionId)
            .removeValue()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(e.message ?: "Delete failed")
            }
    }

    fun transactionsRef(shopId: String): DatabaseReference {
        return deviceRoot(shopId).child("transactions")
    }
}