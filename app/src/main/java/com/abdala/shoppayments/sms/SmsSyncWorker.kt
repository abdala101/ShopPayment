package com.abdala.shoppayments.sms

import android.content.Context
import android.provider.Telephony
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.abdala.shoppayments.data.FirebaseTransactionRepository

class SmsSyncWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val resolver = applicationContext.contentResolver

        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.TextBasedSmsColumns.THREAD_ID,
            Telephony.TextBasedSmsColumns.ADDRESS,
            Telephony.TextBasedSmsColumns.BODY,
            Telephony.TextBasedSmsColumns.DATE,
            Telephony.TextBasedSmsColumns.SUBSCRIPTION_ID
        )

        val selection = "${Telephony.TextBasedSmsColumns.DATE} >= ?"
        val oneDayAgo = (System.currentTimeMillis() - 24 * 60 * 60 * 1000).toString()
        val selectionArgs = arrayOf(oneDayAgo)
        val sortOrder = "${Telephony.TextBasedSmsColumns.DATE} DESC"

        resolver.query(
            Telephony.Sms.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
            val threadIdCol = cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.THREAD_ID)
            val addressCol = cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.ADDRESS)
            val bodyCol = cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.BODY)
            val subIdCol = cursor.getColumnIndexOrThrow(Telephony.TextBasedSmsColumns.SUBSCRIPTION_ID)

            while (cursor.moveToNext()) {
                val sender = cursor.getString(addressCol).orEmpty()
                val body = cursor.getString(bodyCol).orEmpty()
                val threadId = cursor.getLong(threadIdCol)
                val subId = if (cursor.isNull(subIdCol)) -1 else cursor.getInt(subIdCol)

                val record = SmsTransactionParser.parse(
                    context = applicationContext,
                    sender = sender,
                    body = body,
                    threadId = threadId,
                    subscriptionId = subId
                )

                if (record != null) {
                    FirebaseTransactionRepository.saveTransaction(record)
                }
            }
        }

        return Result.success()
    }
}