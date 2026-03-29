package com.abdala.shoppayments.data

data class ShopBinding(
    val shopId: String = "",
    val deviceUuid: String = "",
    val authUid: String = "",
    val deviceLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastSeenAt: Long = System.currentTimeMillis()
)