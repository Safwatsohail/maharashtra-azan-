package com.example.maharshtraazan

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar
import java.util.TimeZone

class PrayerNotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleFor(prayerTimes: PrayerTimes) {
        // Clear existing for today
        cancelAll()

        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val today = Calendar.getInstance(tz)
        val now = today.clone() as Calendar

        // Build schedule entries (prayer -> azanTime, iqamahTime)
        // Only schedule Jumaa on Friday. On Friday, replace Dhur with Jumaa.
        val isFriday = today.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val entries = buildList {
            add(Triple("Fajr", prayerTimes.fajr, prayerTimes.fajrIqamah))
            if (isFriday) {
                // On Friday, schedule Jumaa instead of Dhur
                add(Triple("Jumaa", prayerTimes.jumaa, prayerTimes.jumaaIqamah))
            } else {
                // On other days, schedule Dhur (not Jumaa)
                add(Triple("Dhur", prayerTimes.dhur, prayerTimes.dhurIqamah))
            }
            add(Triple("Asr", prayerTimes.asr, prayerTimes.asrIqamah))
            add(Triple("Maghrib", prayerTimes.maghrib, prayerTimes.maghribIqamah))
            add(Triple("Isha", prayerTimes.isha, prayerTimes.ishaIqamah))
        }


        for ((name, azan12, iqamah12) in entries) {
            val azanCal = toCalendarToday(azan12, tz) ?: continue
            val iqamahCal = toCalendarToday(iqamah12, tz) ?: continue

            // Skip past times today
            if (azanCal.after(now)) {
                scheduleAlarm(azanCal, name, PrayerAlarmReceiver.ACTION_AZAN_NOW)
                scheduleReminder(azanCal, name, PrayerAlarmReceiver.ACTION_AZAN_REMINDER, minutesBefore = 5)
            }
            if (iqamahCal.after(now)) {
                scheduleAlarm(iqamahCal, name, PrayerAlarmReceiver.ACTION_IQAMAH_NOW)
                scheduleReminder(iqamahCal, name, PrayerAlarmReceiver.ACTION_IQAMAH_REMINDER, minutesBefore = 5)
            }
        }
    }

    private fun scheduleReminder(time: Calendar, prayer: String, action: String, minutesBefore: Int) {
        val reminderCal = time.clone() as Calendar
        reminderCal.add(Calendar.MINUTE, -minutesBefore)
        if (reminderCal.timeInMillis <= System.currentTimeMillis()) return

        val timeText = String.format("%02d:%02d", reminderCal.get(Calendar.HOUR_OF_DAY), reminderCal.get(Calendar.MINUTE))
        setAlarm(reminderCal, prayer, action, timeText)
    }

    private fun scheduleAlarm(time: Calendar, prayer: String, action: String) {
        setAlarm(time, prayer, action, null)
    }

    private fun setAlarm(time: Calendar, prayer: String, action: String, timeText: String?) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_ACTION, action)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, prayer)
            if (timeText != null) putExtra(PrayerAlarmReceiver.EXTRA_TIME_TEXT, timeText)
        }
        val requestCode = (prayer + action).hashCode()
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pending = PendingIntent.getBroadcast(context, requestCode, intent, flags)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time.timeInMillis, pending)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, time.timeInMillis, pending)
        }
    }

    fun cancelAll() {
        val actions = listOf(
            PrayerAlarmReceiver.ACTION_AZAN_REMINDER,
            PrayerAlarmReceiver.ACTION_AZAN_NOW,
            PrayerAlarmReceiver.ACTION_IQAMAH_REMINDER,
            PrayerAlarmReceiver.ACTION_IQAMAH_NOW
        )
        val prayers = listOf("Fajr", "Dhur", "Asr", "Maghrib", "Isha", "Jumaa")
        for (p in prayers) {
            for (a in actions) {
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra(PrayerAlarmReceiver.EXTRA_ACTION, a)
                    putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, p)
                }
                val requestCode = (p + a).hashCode()
                val flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                val existing = PendingIntent.getBroadcast(context, requestCode, intent, flags)
                if (existing != null) {
                    alarmManager.cancel(existing)
                    existing.cancel()
                }
            }
        }
    }

    private fun toCalendarToday(input: String?, tz: TimeZone): Calendar? {
        if (input.isNullOrBlank()) return null
        return try {
            // Normalize: trim, collapse spaces, remove spaces around colon
            var s = input.trim().replace("\\s+".toRegex(), " ")
            s = s.replace("\\s*:\\s*".toRegex(), ":")

            val cal = Calendar.getInstance(tz)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)

            // Check for AM/PM explicitly
            val lower = s.lowercase()
            val hasAmPm = lower.endsWith(" am") || lower.endsWith(" pm")

            if (hasAmPm) {
                val parts = s.split(" ")
                if (parts.size != 2) return null
                val hm = parts[0].split(":")
                if (hm.size != 2) return null
                var h = hm[0].toInt()
                val m = hm[1].toInt()
                val ampm = parts[1].uppercase()
                if (ampm == "AM" && h == 12) h = 0
                if (ampm == "PM" && h != 12) h += 12
                cal.set(Calendar.HOUR_OF_DAY, h)
                cal.set(Calendar.MINUTE, m)
                return cal
            } else {
                // Try 24-hour HH:mm
                val hm = s.split(":")
                if (hm.size != 2) return null
                val h = hm[0].toInt()
                val m = hm[1].toInt()
                if (h !in 0..23 || m !in 0..59) return null
                cal.set(Calendar.HOUR_OF_DAY, h)
                cal.set(Calendar.MINUTE, m)
                return cal
            }
        } catch (_: Exception) {
            null
        }
    }
}
