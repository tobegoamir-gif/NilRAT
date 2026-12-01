package com.nil.rat

import android.content.Context
import android.provider.Settings
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

class OnlineUsers(private val context: Context) {
    private val prefs = context.getSharedPreferences("rat_users", Context.MODE_PRIVATE)
    private val devices = ConcurrentHashMap<String, Long>()

    init {
        load()
    }

    fun getDeviceId(): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
    }

    fun heartbeat() {
        devices[getDeviceId()] = System.currentTimeMillis()
        save()
    }

    fun getOnlineUsers(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { (now - it.value) < 120000 }.keys.toList()
    }

    fun getOfflineUsers(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { val diff = now - it.value; diff in 120000..3600000 }.keys.toList()
    }

    fun getErrorUsers(): List<String> {
        val now = System.currentTimeMillis()
        return devices.filter { (now - it.value) > 3600000 }.keys.toList()
    }

    private fun load() {
        val json = prefs.getString("devices", "{}") ?: "{}"
        try {
            val obj = JSONObject(json)
            for (key in obj.keys()) {
                devices[key] = obj.getLong(key)
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun save() {
        val obj = JSONObject()
        for ((k, v) in devices) obj.put(k, v)
        prefs.edit().putString("devices", obj.toString()).apply()
    }
}