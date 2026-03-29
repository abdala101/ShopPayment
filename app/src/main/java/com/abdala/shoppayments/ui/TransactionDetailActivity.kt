package com.abdala.shoppayments.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.abdala.shoppayments.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_DEVICE_ID = "extra_device_id"
        const val EXTRA_SENDER = "extra_sender"
        const val EXTRA_AMOUNT = "extra_amount"
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_SIM_SLOT = "extra_sim_slot"
        const val EXTRA_RAW_MESSAGE = "extra_raw_message"
        const val EXTRA_TIMESTAMP = "extra_timestamp"
        const val EXTRA_THREAD_ID = "extra_thread_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction_detail)

        val tvTitle = findViewById<TextView>(R.id.tv_detail_title)
        val tvMeta = findViewById<TextView>(R.id.tv_detail_meta)
        val tvMessage = findViewById<TextView>(R.id.tv_detail_message)

        val sender = intent.getStringExtra(EXTRA_SENDER).orEmpty()
        val amount = intent.getDoubleExtra(EXTRA_AMOUNT, -1.0)
        val type = intent.getStringExtra(EXTRA_TYPE).orEmpty()
        val simSlot = intent.getStringExtra(EXTRA_SIM_SLOT).orEmpty()
        val raw = intent.getStringExtra(EXTRA_RAW_MESSAGE).orEmpty()
        val timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, 0L)

        val timeText = if (timestamp > 0L) {
            SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
        } else {
            "unknown time"
        }

        tvTitle.text = "Transaction details"
        tvMeta.text = buildString {
            appendLine("Sender: $sender")
            appendLine("Amount: ${if (amount >= 0) amount else "unknown"}")
            appendLine("Type: $type")
            appendLine("SIM: $simSlot")
            append("Time: $timeText")
        }
        tvMessage.text = raw
    }
}