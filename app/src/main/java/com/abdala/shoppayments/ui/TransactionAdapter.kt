package com.abdala.shoppayments.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.abdala.shoppayments.R
import com.abdala.shoppayments.data.TransactionRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter(
    private val onClick: (TransactionRecord) -> Unit
) : ListAdapter<TransactionListItem, RecyclerView.ViewHolder>(Diff) {

    companion object {
        private const val TYPE_HEADER = 1
        private const val TYPE_TRANSACTION = 2
    }

    object Diff : DiffUtil.ItemCallback<TransactionListItem>() {
        override fun areItemsTheSame(oldItem: TransactionListItem, newItem: TransactionListItem): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: TransactionListItem, newItem: TransactionListItem): Boolean {
            return oldItem == newItem
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TransactionListItem.Header -> TYPE_HEADER
            is TransactionListItem.TransactionRow -> TYPE_TRANSACTION
        }
    }

    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHeader: TextView = itemView.findViewById(R.id.tv_section_header)
    }

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSender: TextView = itemView.findViewById(R.id.tv_sender)
        val tvAmount: TextView = itemView.findViewById(R.id.tv_amount)
        val tvType: TextView = itemView.findViewById(R.id.tv_type)
        val tvSimSlot: TextView = itemView.findViewById(R.id.tv_sim_slot)
        val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        val tvRaw: TextView = itemView.findViewById(R.id.tv_raw)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            TYPE_HEADER -> {
                val view = inflater.inflate(R.layout.item_section_header, parent, false)
                HeaderViewHolder(view)
            }
            else -> {
                val view = inflater.inflate(R.layout.item_transaction, parent, false)
                TransactionViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TransactionListItem.Header -> {
                val headerHolder = holder as HeaderViewHolder
                headerHolder.tvHeader.text = item.title
            }

            is TransactionListItem.TransactionRow -> {
                val rowHolder = holder as TransactionViewHolder
                val record = item.record

                rowHolder.tvSender.text = record.sender
                rowHolder.tvAmount.text = if (record.amount != null) {
                    "${record.currency} ${record.amount}"
                } else {
                    "Amount: unknown"
                }
                if (record.type == "RECEIVED") {
                    rowHolder.tvAmount.setTextColor(rowHolder.itemView.context.getColor(R.color.green))
                } else if (record.type == "SENT") {
                    rowHolder.tvAmount.setTextColor(rowHolder.itemView.context.getColor(R.color.red))
                } else {
                    rowHolder.tvAmount.setTextColor(rowHolder.itemView.context.getColor(R.color.white))
                }
                rowHolder.tvType.text = record.type
                rowHolder.tvSimSlot.text = record.simSlot
                rowHolder.tvRaw.text = record.rawMessage
                rowHolder.tvTime.text = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm",
                    Locale.getDefault()
                ).format(Date(record.timestamp))

                rowHolder.itemView.setOnClickListener { onClick(record) }
            }
        }
    }
}