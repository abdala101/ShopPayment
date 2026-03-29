package com.abdala.shoppayments.data

import android.content.Context
import android.os.Build
import android.provider.Settings
import java.util.UUID

object DeviceRepository {

    private const val PREFS = "shop_payments_device_prefs"
    private const val KEY_DEVICE_UUID = "device_uuid"
    private const val KEY_SHOP_ID = "shop_id"

    fun getOrCreateDeviceUuid(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_UUID, null)
        if (!existing.isNullOrBlank()) return existing

        val generated = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_UUID, generated).apply()
        return generated
    }

    fun saveShopId(context: Context, shopId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SHOP_ID, shopId.trim())
            .apply()
    }

    fun getShopId(context: Context): String? {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SHOP_ID, null)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    fun hasLocalBinding(context: Context): Boolean {
        return !getShopId(context).isNullOrBlank()
    }

    fun getDeviceLabel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    fun getAndroidId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown-device"
    }
}