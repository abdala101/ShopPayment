package com.abdala.shoppayments.ui

import com.abdala.shoppayments.data.TransactionRecord

object TransactionGrouper {

    fun group(records: List<TransactionRecord>): List<TransactionListItem> {
        val sorted = records.sortedWith(
            compareByDescending<TransactionRecord> { it.timestamp }
                .thenBy { it.simSlot }
                .thenBy { senderPriority(it.sender) }
        )

        val result = mutableListOf<TransactionListItem>()
        val simGroups = sorted.groupBy { normalizeSimSlot(it.simSlot) }

        listOf("SIM 1", "SIM 2").forEach { sim ->
            val simItems = simGroups[sim].orEmpty()
            if (simItems.isEmpty()) return@forEach

            val senderGroups = simItems.groupBy { normalizeSender(it.sender) }

            listOf("222", "898").forEach { sender ->
                val senderItems = senderGroups[sender].orEmpty()
                if (senderItems.isEmpty()) return@forEach

                val key = GroupKey(simSlot = sim, sender = sender)

                result += TransactionListItem.Header(
                    title = "${sim} • ${senderLabel(sender)}",
                    key = key,
                    expanded = true
                )

                senderItems.forEach { record ->
                    result += TransactionListItem.TransactionRow(record)
                }
            }
        }

        return result
    }

    private fun normalizeSimSlot(simSlot: String): String {
        return when {
            simSlot.contains("1") -> "SIM 1"
            simSlot.contains("2") -> "SIM 2"
            else -> "SIM unknown"
        }
    }

    private fun normalizeSender(sender: String): String {
        return when (sender.trim()) {
            "222" -> "222"
            "898" -> "898"
            else -> sender.trim()
        }
    }

    private fun senderLabel(sender: String): String {
        return when (sender.trim()) {
            "222" -> "ZAAD SHILLING"
            "898" -> "ZAAD USD"
            else -> sender.trim()
        }
    }

    private fun senderPriority(sender: String): Int {
        return when (sender.trim()) {
            "222" -> 0
            "898" -> 1
            else -> 2
        }
    }
}