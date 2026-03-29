package com.abdala.shoppayments.data

data class ShopProfile(
    val deviceId: String = "",
    val customerName: String = "",
    val customerNumber: String = "",
    val createdAt: Long = System.currentTimeMillis()
)