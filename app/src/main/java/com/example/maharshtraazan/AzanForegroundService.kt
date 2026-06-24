package com.example.maharshtraazan

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class AzanForegroundService : Service() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // If the intent requests stop, terminate playback and service immediately
        if (intent?.action == ACTION_STOP) {
            stopForeground(true)
            stopSelf()
            return START_NOT_STICKY
        }

        val prayer = intent?.getStringExtra(PrayerAlarmReceiver.EXTRA_PRAYER) ?: "Prayer"

        // Safety check: respect user setting for Azan playback
        val playAzanEnabled = getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
            .getBoolean("enable_azan_playback", true)

        startForeground(NOTIF_ID, buildNotification(prayer))
        if (playAzanEnabled) {
            playAzan(prayer)
        } else {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun playAzan(prayerName: String) {
        try {
            val prefs = getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
            val voice = prefs.getString("azan_voice", "Azan1") ?: "Azan1"
            val userVolume = prefs.getFloat("azan_volume", 0.8f) // Get user's volume setting
            val resId = PrayerAlarmReceiver().resolveAzanResId(this, voice)

            mediaPlayer = MediaPlayer.create(this, resId).apply {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    val attrs = android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setAudioAttributes(attrs)
                } else {
                    @Suppress("DEPRECATION")
                    setAudioStreamType(AudioManager.STREAM_ALARM)
                }
                
                // Apply user's volume setting to MediaPlayer
                setVolume(userVolume, userVolume)
                
                setOnCompletionListener {
                    stopSelf()
                }
                setOnErrorListener { mp, _, _ ->
                    mp?.release()
                    stopSelf()
                    true
                }
                start()
            }
        } catch (e: Exception) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(prayer: String): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Azan Playback", NotificationManager.IMPORTANCE_HIGH)
            ch.setSound(null, null)
            nm.createNotificationChannel(ch)
        }
        // PendingIntent to stop service
        val stopIntent = Intent(this, AzanForegroundService::class.java).apply { action = ACTION_STOP }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT else 0
        val stopPendingIntent = PendingIntent.getService(this, 0, stopIntent, flags)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Azan is playing")
            .setContentText("$prayer time")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(stopPendingIntent) // Tap to stop
            .setDeleteIntent(stopPendingIntent) // If ever dismissible, also stop
            .addAction(0, "Stop", stopPendingIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "azan_playback_channel"
        private const val NOTIF_ID = 2001
        private const val ACTION_STOP = "com.example.maharshtraazan.action.STOP"
    }
}
