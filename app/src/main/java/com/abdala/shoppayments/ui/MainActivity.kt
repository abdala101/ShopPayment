package com.abdala.shoppayments.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.abdala.shoppayments.R
import com.abdala.shoppayments.data.DeviceRepository
import com.abdala.shoppayments.data.FirebaseAuthRepository
import com.abdala.shoppayments.data.FirebaseBindingRepository
import com.abdala.shoppayments.data.FirebaseTransactionRepository
import com.abdala.shoppayments.data.ShopBinding
import com.abdala.shoppayments.data.TransactionRecord
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var tvDevice: TextView
    private lateinit var tvShop: TextView
    private lateinit var tvStatus: TextView
    private lateinit var rvTransactions: RecyclerView
    private lateinit var adapter: TransactionAdapter

    private var transactionsRef: DatabaseReference? = null
    private var transactionsListener: ValueEventListener? = null

    private var currentRecords: List<TransactionRecord> = emptyList()
    private val expandedGroups = mutableSetOf<GroupKey>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!FirebaseAuthRepository.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        tvDevice = findViewById(R.id.tv_device_id)
        tvShop = findViewById(R.id.tv_customer)
        tvStatus = findViewById(R.id.tv_binding_status)
        rvTransactions = findViewById(R.id.rv_transactions)

        val btnLogout = findViewById<MaterialButton>(R.id.btn_logout)

        adapter = TransactionAdapter(
            onTransactionClick = { record ->
                showTransactionBottomSheet(record)
            },
            onHeaderClick = { key ->
                if (expandedGroups.contains(key)) {
                    expandedGroups.remove(key)
                } else {
                    expandedGroups.add(key)
                }
                adapter.submitList(buildGroupedList(currentRecords.sortedByDescending { it.timestamp }))
            }
        )

        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter

        btnLogout.setOnClickListener {
            stopTransactionListener()
            FirebaseAuthRepository.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        verifyBindingAndStart()
    }

    override fun onStart() {
        super.onStart()
        if (FirebaseAuthRepository.isLoggedIn()) {
            startTransactionListenerIfBound()
        }
    }

    override fun onStop() {
        super.onStop()
        stopTransactionListener()
    }

    private fun verifyBindingAndStart() {
        val shopId = DeviceRepository.getShopId(this).orEmpty()
        val deviceUuid = DeviceRepository.getOrCreateDeviceUuid(this)

        tvDevice.text = "Device UUID: $deviceUuid"
        tvShop.text = "Shop ID: $shopId"

        FirebaseBindingRepository.checkLocalBinding(
            context = this,
            onMatch = {
                tvStatus.text = "Binding OK"
                startTransactionListenerIfBound()
            },
            onMissingRemote = {
                tvStatus.text = "Binding missing or new device detected"
                Toast.makeText(
                    this,
                    "This device is not registered for this shop",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(Intent(this, ShopBindingActivity::class.java))
                finish()
            },
            onMismatch = { remote: ShopBinding? ->
                tvStatus.text = "Binding mismatch"
                Log.d("MainActivity", "Remote binding mismatch: $remote")
                Toast.makeText(this, "Shop/device mismatch detected", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, ShopBindingActivity::class.java))
                finish()
            }
        )
    }

    private fun startTransactionListenerIfBound() {
        val shopId = DeviceRepository.getShopId(this).orEmpty()
        if (shopId.isBlank()) return
        if (transactionsListener != null) return

        transactionsRef = FirebaseDatabase.getInstance()
            .reference
            .child("shops")
            .child(shopId)
            .child("transactions")

        transactionsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { child ->
                    child.getValue(TransactionRecord::class.java)
                }.sortedByDescending { it.timestamp }

                currentRecords = items
                adapter.submitList(buildGroupedList(currentRecords))

                tvStatus.text = if (items.isEmpty()) {
                    "Binding OK. No transactions yet."
                } else {
                    "Binding OK. ${items.size} transaction(s) loaded."
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvStatus.text = "Firebase read failed"
                Toast.makeText(
                    this@MainActivity,
                    "Firebase error: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        transactionsRef?.addValueEventListener(transactionsListener as ValueEventListener)
    }

    private fun stopTransactionListener() {
        val ref = transactionsRef
        val listener = transactionsListener
        if (ref != null && listener != null) {
            ref.removeEventListener(listener)
        }
        transactionsListener = null
        transactionsRef = null
    }

    private fun buildGroupedList(records: List<TransactionRecord>): List<TransactionListItem> {
        val result = mutableListOf<TransactionListItem>()

        val groupedBySim = records.groupBy { normalizeSim(it.simSlot) }

        listOf("SIM 1", "SIM 2").forEach { sim ->
            val simItems = groupedBySim[sim].orEmpty()
            if (simItems.isEmpty()) return@forEach

            val senderGroups = simItems.groupBy { normalizeSender(it.sender) }

            listOf("222", "898").forEach { sender ->
                val senderItems = senderGroups[sender].orEmpty()
                if (senderItems.isEmpty()) return@forEach

                val key = GroupKey(sim, sender)
                val expanded = expandedGroups.contains(key)

                result += TransactionListItem.Header(
                    title = "${sim} • ${senderLabel(sender)}",
                    key = key,
                    expanded = expanded
                )

                if (expanded) {
                    senderItems
                        .sortedByDescending { it.timestamp }
                        .forEach { record ->
                            result += TransactionListItem.TransactionRow(record)
                        }
                }
            }
        }

        return result
    }

    private fun normalizeSim(simSlot: String): String {
        return when {
            simSlot.contains("1") -> "SIM 1"
            simSlot.contains("2") -> "SIM 2"
            else -> "SIM unknown"
        }
    }

    private fun normalizeSender(sender: String): String {
        return sender.trim()
    }

    private fun senderLabel(sender: String): String {
        return when (sender.trim()) {
            "222" -> "ZAAD SHILLING"
            "898" -> "ZAAD USD"
            else -> sender.trim()
        }
    }

    private fun showTransactionBottomSheet(record: TransactionRecord) {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_transaction, null)

        dialog.setContentView(view)

        val tvAmount = view.findViewById<TextView>(R.id.tv_amount_big)
        val tvSource = view.findViewById<TextView>(R.id.tv_detail_source)
        val tvName = view.findViewById<TextView>(R.id.tv_detail_name)
        val tvType = view.findViewById<TextView>(R.id.tv_detail_type)
        val tvSim = view.findViewById<TextView>(R.id.tv_detail_sim)
        val tvRaw = view.findViewById<TextView>(R.id.tv_detail_raw)

        tvAmount.text = "${record.currency} ${record.amount ?: 0}"

        val amountColor = when (record.type) {
            "RECEIVED" -> getColor(R.color.green)
            "SENT" -> getColor(R.color.red)
            else -> getColor(R.color.white)
        }
        tvAmount.setTextColor(amountColor)

        tvSource.text = when (record.sender) {
            "222" -> "ZAAD SHILLING"
            "898" -> "ZAAD USD"
            else -> record.sender
        }
        tvName.text = record.counterpartyName.ifBlank { "Unknown recipient/sender" }
        tvType.text = "Type: ${record.type}"
        tvSim.text = "SIM: ${record.simSlot}"
        tvRaw.text = record.rawMessage

        val btnDelete = view.findViewById<MaterialButton>(R.id.btn_delete_transaction)

        btnDelete.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage("Are you sure you want to delete this transaction?")
                .setPositiveButton("Delete") { _, _ ->
                    FirebaseTransactionRepository.deleteTransaction(
                        shopId = record.shopId,
                        transactionId = record.id,
                        onSuccess = {
                            Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show()
                        },
                        onError = { msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    )
                    dialog.dismiss()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        dialog.show()
    }
}