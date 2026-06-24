package com.example.maharshtraazan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra(EXTRA_ACTION) ?: return
        val prayerName = intent.getStringExtra(EXTRA_PRAYER) ?: return

        val notifier = NotificationHelper(context)
        when (action) {
            ACTION_AZAN_REMINDER -> {
                val timeUntil = intent.getStringExtra(EXTRA_TIME_TEXT) ?: "soon"
                notifier.showAzanReminderNotification(prayerName, timeUntil)
            }
            ACTION_AZAN_NOW -> {
                notifier.showAzanNowNotification(prayerName)
                // Start foreground service to play Azan safely in background if enabled
                val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
                val playAzan = prefs.getBoolean("enable_azan_playback", true)
                if (playAzan) {
                    try {
                        val svc = Intent(context, AzanForegroundService::class.java).apply {
                            putExtra(EXTRA_PRAYER, prayerName)
                        }
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            context.startForegroundService(svc)
                        } else {
                            context.startService(svc)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                // Mark prayer background state (active until iqamah)
                context.getSharedPreferences("azan_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("isPrayerTime", true)
                    .putString("active_prayer", prayerName)
                    .apply()
            }
            ACTION_IQAMAH_REMINDER -> {
                val timeUntil = intent.getStringExtra(EXTRA_TIME_TEXT) ?: "soon"
                notifier.showIqamahReminderNotification(prayerName, timeUntil)
            }
            ACTION_IQAMAH_NOW -> {
                notifier.showIqamahNowNotification(prayerName)
                // Clear active prayer background state at iqamah time
                context.getSharedPreferences("azan_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("isPrayerTime", false)
                    .remove("active_prayer")
                    .apply()
            }
        }
    }
    fun resolveAzanResId(context: Context, voice: String): Int {
        val pkg = context.packageName
        val res = context.resources
        fun resId(name: String): Int {
            val rawId = res.getIdentifier(name, "raw", pkg)
            return if (rawId != 0) rawId else res.getIdentifier(name, "drawable", pkg)
        }
        return when (voice) {
            "Azan1" -> resId("azan1")
            "Azan2" -> resId("azan17")
            "Azan3" -> resId("azan3")
            "Azan4" -> resId("azan4")
            "Azan5" -> resId("azan15")
            "Azanmakki" -> resId("azanmakki")
            "Muftisameed" -> resId("muftisameed")
            "Badapada" -> resId("badapada_azan")
            else -> resId("azan1")
        }.takeIf { it != 0 } ?: R.raw.azan1
    }

    companion object {
        const val ACTION_AZAN_REMINDER = "AZAN_REMINDER"
        const val ACTION_AZAN_NOW = "AZAN_NOW"
        const val ACTION_IQAMAH_REMINDER = "IQAMAH_REMINDER"
        const val ACTION_IQAMAH_NOW = "IQAMAH_NOW"

        const val EXTRA_ACTION = "extra_action"
        const val EXTRA_PRAYER = "extra_prayer"
        const val EXTRA_TIME_TEXT = "extra_time_text"
    }
}
