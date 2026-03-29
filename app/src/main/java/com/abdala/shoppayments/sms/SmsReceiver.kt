package com.abdala.shoppayments.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.abdala.shoppayments.data.FirebaseTransactionRepository
import kotlin.concurrent.thread

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val pendingResult = goAsync()

        thread {
            try {
                val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
                if (messages.isEmpty()) return@thread

                val sender = messages.firstOrNull()?.originatingAddress.orEmpty()
                val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }
                
                // Try multiple keys for subscription ID to support more devices
                val subscriptionId = intent.getIntExtra("subscription",
                    intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", -1))

                Log.d("SmsReceiver", "Received SMS from $sender on SubID: $subscriptionId")

                val eventTimestamp = messages.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()

                val record = SmsTransactionParser.parse(
                    context = context,
                    sender = sender,
                    body = body,
                    threadId = eventTimestamp,
                    subscriptionId = subscriptionId
                )

                if (record != null) {
                    Log.d("SmsReceiver", "Transaction parsed successfully: ${record.amount} ${record.currency}")
                    FirebaseTransactionRepository.saveTransaction(record)
                } else {
                    Log.d("SmsReceiver", "SMS ignored (not a recognized transaction)")
                }
            } catch (e: Exception) {
                Log.e("SmsReceiver", "Error processing SMS", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}