package com.example.maharshtraazan

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationHelper(private val context: Context) {
    
    companion object {
        const val AZAN_CHANNEL_ID = "azan_notifications"
        const val IQAMAH_CHANNEL_ID = "iqamah_notifications"
        const val REMINDER_CHANNEL_ID = "reminder_notifications"
        const val AZAN_REMINDER_ID = 1001
        const val IQAMAH_REMINDER_ID = 1002
        const val AZAN_NOW_ID = 1003
        const val IQAMAH_NOW_ID = 1004
    }
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Azan notifications channel (high priority)
            val azanChannel = NotificationChannel(
                AZAN_CHANNEL_ID,
                "Azan Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when it's time for prayer (Azan)"
                enableVibration(true)
                setShowBadge(true)
                enableLights(true)
            }

            // Iqamah notifications channel (high priority)
            val iqamahChannel = NotificationChannel(
                IQAMAH_CHANNEL_ID,
                "Iqamah Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for Iqamah (congregation prayer) times"
                enableVibration(true)
                setShowBadge(true)
                enableLights(true)
            }

            // Reminder notifications channel (normal priority)
            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Prayer Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle reminders before prayer times"
                enableVibration(false)
                setShowBadge(true)
            }

            notificationManager.createNotificationChannel(azanChannel)
            notificationManager.createNotificationChannel(iqamahChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }
    
    fun showAzanReminderNotification(prayerName: String, timeUntilAzan: String) {
        // Respect user setting for Azan notifications
        val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enable_azan_notifications", true)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val urduEnabled = prefs.getBoolean("urdu_enabled", false)
        
        val title = if (urduEnabled) "اذان کی یاد دہانی" else "Azan Reminder"
        val prayerDisplayName = UrduTranslationHelper.getPrayerName(prayerName, urduEnabled)
        val message = if (urduEnabled) {
            "$prayerDisplayName کی اذان $timeUntilAzan میں"
        } else {
            "$prayerDisplayName Azan in $timeUntilAzan"
        }
        
        val builder = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setColor(androidx.core.content.ContextCompat.getColor(context, android.R.color.holo_blue_light))
        
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(AZAN_REMINDER_ID, builder.build())
            } catch (e: SecurityException) {
                // Handle notification permission not granted
                e.printStackTrace()
            }
        }
    }
    
    fun showIqamahReminderNotification(prayerName: String, timeUntilIqamah: String) {
        // Respect user setting for Iqamah notifications
        val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enable_iqamah_notifications", true)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val urduEnabled = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
            .getBoolean("urdu_enabled", false)
        
        val title = if (urduEnabled) "اقامت کی یاد دہانی" else "Iqamah Reminder"
        val prayerDisplayName = UrduTranslationHelper.getPrayerName(prayerName, urduEnabled)
        val message = if (urduEnabled) {
            "$prayerDisplayName کی اقامت $timeUntilIqamah میں"
        } else {
            "$prayerDisplayName Iqamah in $timeUntilIqamah"
        }
        
        val builder = NotificationCompat.Builder(context, IQAMAH_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 300, 100, 300, 100, 300))
            .setColor(androidx.core.content.ContextCompat.getColor(context, android.R.color.holo_blue_light))
        
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(IQAMAH_REMINDER_ID, builder.build())
            } catch (e: SecurityException) {
                // Handle notification permission not granted
                e.printStackTrace()
            }
        }
    }

    /**
     * Show notification when it's time for Azan (prayer time)
     */
    fun showAzanNowNotification(prayerName: String) {
        // Respect user setting for Azan notifications
        val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enable_azan_notifications", true)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val urduEnabled = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
            .getBoolean("urdu_enabled", false)

        val title = if (urduEnabled) "اذان کا وقت" else "Azan Time"
        val prayerDisplayName = UrduTranslationHelper.getPrayerName(prayerName, urduEnabled)
        val message = if (urduEnabled) {
            "$prayerDisplayName کی اذان کا وقت ہو گیا"
        } else {
            "It's time for $prayerDisplayName prayer"
        }

        val builder = NotificationCompat.Builder(context, AZAN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 1000, 500, 1000, 500, 1000))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pendingIntent, true)
            .setColor(androidx.core.content.ContextCompat.getColor(context, android.R.color.holo_blue_light))

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(AZAN_NOW_ID, builder.build())
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Show notification when it's time for Iqamah (congregation prayer)
     */
    fun showIqamahNowNotification(prayerName: String) {
        // Respect user setting for Iqamah notifications
        val prefs = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enable_iqamah_notifications", true)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val urduEnabled = context.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
            .getBoolean("urdu_enabled", false)

        val title = if (urduEnabled) "اقامت کا وقت" else "Iqamah Time"
        val prayerDisplayName = UrduTranslationHelper.getPrayerName(prayerName, urduEnabled)
        val message = if (urduEnabled) {
            "$prayerDisplayName کی اقامت کا وقت ہو گیا"
        } else {
            "It's time for $prayerDisplayName Iqamah (congregation)"
        }

        val builder = NotificationCompat.Builder(context, IQAMAH_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500, 200, 500))
            .setColor(androidx.core.content.ContextCompat.getColor(context, android.R.color.holo_blue_light))

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(IQAMAH_NOW_ID, builder.build())
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }
}
