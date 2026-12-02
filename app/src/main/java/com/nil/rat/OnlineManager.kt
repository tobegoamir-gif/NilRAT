package com.nil.rat

import android.content.Context
import android.provider.Settings
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

class OnlineManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("online_users", Context.MODE_PRIVATE)
    private val devices = ConcurrentHashMap<String, Long>()

    init { load() }

    fun getDeviceId(): String =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown_device"

    fun heartbeat() {
        devices[getDeviceId()] = System.currentTimeMillis()
        save()
    }

    fun getOnline(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { (now - it.value) < 180000 }.keys.toList() // 3 دقیقه
    }

    fun getOffline(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { val diff = now - it.value; diff in 180000..3600000 }.keys.toList()
    }

    fun getError(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { (now - it.value) > 3600000 }.keys.toList()
    }

    private fun load() {
        val json = prefs.getString("devices", "{}") ?: "{}"
        try {
            val obj = JSONObject(json)
            for (key in obj.keys()) devices[key] = obj.getLong(key)
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun save() {
        val obj = JSONObject()
        for ((k, v) in devices) obj.put(k, v)
        prefs.edit().putString("devices", obj.toString()).apply()
    }
}