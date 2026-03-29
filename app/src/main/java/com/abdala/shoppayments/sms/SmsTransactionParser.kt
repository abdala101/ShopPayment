package com.abdala.shoppayments.sms

import android.content.Context
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.util.Log
import com.abdala.shoppayments.data.DeviceRepository
import com.abdala.shoppayments.data.TransactionRecord
import java.util.Locale

object SmsTransactionParser {

    fun parse(
        context: Context,
        sender: String,
        body: String,
        threadId: Long,
        subscriptionId: Int
    ): TransactionRecord? {
        val normalizedSender = sender.trim()
        val normalizedBody = body.trim()

        val currency = detectCurrency(normalizedSender, normalizedBody)
        if (currency.isBlank()) return null

        val type = detectType(normalizedBody)
        if (type == "UNKNOWN") return null

        val amount = extractAmount(normalizedBody, currency)
        val counterpartyName = extractCounterpartyName(normalizedBody, type)
        val counterpartyNumber = extractCounterpartyNumber(normalizedBody)

        val deviceUuid = DeviceRepository.getOrCreateDeviceUuid(context)
        val shopId = DeviceRepository.getShopId(context).orEmpty()

        return TransactionRecord(
            id = buildStableId(threadId, normalizedSender, normalizedBody),
            shopId = shopId,
            deviceUuid = deviceUuid,
            authUid = "",
            sender = normalizedSender,
            counterpartyName = counterpartyName,
            counterpartyNumber = counterpartyNumber,
            amount = amount,
            currency = currency,
            type = type,
            simSlot = resolveSimSlot(context, subscriptionId),
            rawMessage = normalizedBody,
            timestamp = System.currentTimeMillis(),
            threadId = threadId
        )
    }

    private fun detectCurrency(sender: String, body: String): String {
        return when {
            sender == "222" -> "SLSH"
            sender == "898" -> "$"
            body.contains("zaad shilling", ignoreCase = true) -> "SLSH"
            body.contains("zaad services", ignoreCase = true) -> "$"
            else -> ""
        }
    }

    private fun detectType(body: String): String {
        val lower = body.lowercase(Locale.getDefault())
        return when {
            lower.contains("ka heshay") -> "RECEIVED"
            lower.contains("u dirtay") -> "SENT"
            else -> "UNKNOWN"
        }
    }

    private fun extractAmount(body: String, currency: String): Double? {
        val patterns = when (currency) {
            "SLSH" -> listOf(
                Regex("""SLSH\s*([0-9][0-9,]*(?:\.[0-9]+)?)""", RegexOption.IGNORE_CASE),
                Regex("""SLSH2,500""", RegexOption.IGNORE_CASE),
                Regex("""\b([0-9][0-9,]*(?:\.[0-9]+)?)\b""")
            )
            "$" -> listOf(
                Regex("""\$\s*([0-9][0-9,]*(?:\.[0-9]+)?)"""),
                Regex("""\b([0-9][0-9,]*(?:\.[0-9]+)?)\b""")
            )
            else -> emptyList()
        }

        for (pattern in patterns) {
            val match = pattern.find(body)
            if (match != null) {
                val raw = match.groupValues.last().replace(",", "").trim()
                raw.toDoubleOrNull()?.let { return it }
            }
        }
        return null
    }

    private fun extractCounterpartyName(body: String, type: String): String {
        return when (type) {
            "RECEIVED" -> {
                val regex = Regex("""ka heshay\s+(.+?)\s+\(\d+\)""", RegexOption.IGNORE_CASE)
                regex.find(body)?.groupValues?.getOrNull(1)?.trim().orEmpty()
            }
            "SENT" -> {
                val regex = Regex("""u dirtay\s+(.+?)\s*\(\d+\)""", RegexOption.IGNORE_CASE)
                regex.find(body)?.groupValues?.getOrNull(1)?.trim().orEmpty()
            }
            else -> ""
        }
    }

    private fun extractCounterpartyNumber(body: String): String {
        val regex = Regex("""\((\d+)\)""")
        return regex.find(body)?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun resolveSimSlot(context: Context, subId: Int): String {
        if (subId < 0) return "SIM unknown"

        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        Log.d("SmsTransactionParser", "Device Android ID: $androidId")

        val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
        
        // SubscriptionManager.getSlotIndex(int) is static but only available from API 29+
        // For compatibility, we can try to find the subscription info.
        val info = try {
            sm.getActiveSubscriptionInfo(subId)
        } catch (e: SecurityException) {
            null
        }

        val slotIndex = info?.simSlotIndex ?: -1
        Log.d("SmsTransactionParser", "SubID: $subId -> Detected Slot Index: $slotIndex")

        return when (slotIndex) {
            0 -> "SIM 1"
            1 -> "SIM 2"
            else -> "SIM unknown"
        }
    }

    private fun buildStableId(threadId: Long, sender: String, body: String): String {
        return "$threadId|$sender|$body".hashCode().toString()
    }
}