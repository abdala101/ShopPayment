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
    private val onTransactionClick: (TransactionRecord) -> Unit,
    private val onHeaderClick: (GroupKey) -> Unit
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
        val tvChevron: TextView = itemView.findViewById(R.id.tv_section_chevron)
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
            TYPE_HEADER -> HeaderViewHolder(inflater.inflate(R.layout.item_section_header, parent, false))
            else -> TransactionViewHolder(inflater.inflate(R.layout.item_transaction, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TransactionListItem.Header -> {
                val h = holder as HeaderViewHolder
                h.tvHeader.text = item.title
                h.tvChevron.text = if (item.expanded) "▲" else "▼"
                h.itemView.setOnClickListener { onHeaderClick(item.key) }
            }

            is TransactionListItem.TransactionRow -> {
                val h = holder as TransactionViewHolder
                val record = item.record

                h.tvSender.text = record.sender
                h.tvAmount.text = if (record.amount != null) {
                    "${record.currency} ${record.amount}"
                } else {
                    "Amount: unknown"
                }
                h.tvType.text = record.type
                h.tvSimSlot.text = record.simSlot
                h.tvRaw.text = record.rawMessage
                h.tvTime.text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                    .format(Date(record.timestamp))

                val color = when (record.type) {
                    "RECEIVED" -> h.itemView.context.getColor(R.color.green)
                    "SENT" -> h.itemView.context.getColor(R.color.red)
                    else -> h.itemView.context.getColor(R.color.white)
                }
                h.tvAmount.setTextColor(color)

                h.itemView.setOnClickListener { onTransactionClick(record) }
            }
        }
    }
}
