package com.abdala.shoppayments.ui

import com.abdala.shoppayments.data.TransactionRecord

sealed class TransactionListItem {
    data class Header(
        val title: String,
        val key: GroupKey,
        val expanded: Boolean
    ) : TransactionListItem()

    data class TransactionRow(
        val record: TransactionRecord
    ) : TransactionListItem()
}