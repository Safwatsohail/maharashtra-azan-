package com.example.maharshtraazan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RebootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val repo = FirebaseRepository()
                    val list = try {
                        repo.fetchPrayerTimesOnce()
                    } catch (e: Exception) {
                        Log.e("RebootReceiver", "Failed to fetch from Firestore on boot: ${e.message}")
                        emptyList()
                    }
                    if (list.isNotEmpty()) {
                        val map = list.associateBy({ it.name.lowercase() }, { it })
                        val pt = PrayerTimes(
                            fajr = map["fajr"]?.prayer_time ?: "",
                            fajrIqamah = map["fajr"]?.iqamah_time ?: "",
                            dhur = map["dhur"]?.prayer_time ?: "",
                            dhurIqamah = map["dhur"]?.iqamah_time ?: "",
                            asr = map["asr"]?.prayer_time ?: "",
                            asrIqamah = map["asr"]?.iqamah_time ?: "",
                            maghrib = map["maghrib"]?.prayer_time ?: "",
                            maghribIqamah = map["maghrib"]?.iqamah_time ?: "",
                            isha = map["isha"]?.prayer_time ?: "",
                            ishaIqamah = map["isha"]?.iqamah_time ?: "",
                            jumaa = map["jumaa"]?.prayer_time ?: "",
                            jumaaIqamah = map["jumaa"]?.iqamah_time ?: "",
                        )
                        val scheduler = PrayerNotificationScheduler(context)
                        scheduler.scheduleFor(pt)
                        Log.i("RebootReceiver", "Rescheduled prayer alarms after boot (from Firebase)")
                    } else {
                        Log.w("RebootReceiver", "No prayer times fetched on boot; alarms not rescheduled")
                    }
                } catch (e: Exception) {
                    Log.e("RebootReceiver", "Error in reboot handling: ${e.message}")
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
