package com.abdala.shoppayments.data

data class SmsThreadItem(
    val threadId: Long = -1L,
    val address: String = "",
    val lastMessageBody: String = "",
    val lastMessageDateMillis: Long = 0L,
    val messageCount: Int = 0
)