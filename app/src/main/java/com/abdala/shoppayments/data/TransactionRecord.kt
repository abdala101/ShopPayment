package com.abdala.shoppayments.data

data class TransactionRecord(
    val id: String = "",
    val shopId: String = "",
    val deviceUuid: String = "",
    val authUid: String = "",
    val sender: String = "",
    val counterpartyName: String = "",
    val counterpartyNumber: String = "",
    val amount: Double? = null,
    val currency: String = "",
    val type: String = "UNKNOWN",
    val simSlot: String = "SIM unknown",
    val rawMessage: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val threadId: Long = -1L
)