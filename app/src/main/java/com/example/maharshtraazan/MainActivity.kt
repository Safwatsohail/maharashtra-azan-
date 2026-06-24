package com.example.maharshtraazan

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var backgroundImage: ImageView
    private lateinit var nextPrayerLabel: TextView
    private lateinit var nextPrayerName: TextView
    private lateinit var nextPrayerCountdown: TextView
    private lateinit var fajrTime: TextView
    private lateinit var dhurTime: TextView
    private lateinit var asrTime: TextView
    private lateinit var maghribTime: TextView
    private lateinit var ishaTime: TextView
    private lateinit var jumaaTime: TextView
    private lateinit var settingsIcon: ImageView

    // Islamic Calendar UI Components
    private lateinit var islamicDate: TextView
    private lateinit var islamicDay: TextView

    // Prayer name TextViews for Urdu translation
    private lateinit var fajrName: TextView
    private lateinit var dhurName: TextView
    private lateinit var asrName: TextView
    private lateinit var maghribName: TextView
    private lateinit var ishaName: TextView
    private lateinit var jumaaName: TextView

    // Prayer times for Mumbai (12-hour format with AM/PM)
    private val prayerTimes = mapOf(
        "Fajr" to "5:30 AM",
        "Dhur" to "12:45 PM",
        "Asr" to "4:15 PM",
        "Maghrib" to "7:15 PM",
        "Isha" to "8:30 PM",
        "Jumaa" to "12:30 PM"
    )

    // 24-hour format for calculations
    private val prayerTimes24h = mapOf(
        "Fajr" to "05:30",
        "Dhur" to "12:45",
        "Asr" to "16:15",
        "Maghrib" to "19:15",
        "Isha" to "20:30",
        "Jumaa" to "12:30"
    )

    private var mediaPlayer: MediaPlayer? = null
    private var lastPlayedPrayer: String? = null
    private lateinit var sharedPreferences: SharedPreferences
    private val firebaseRepo = FirebaseRepository()
    private lateinit var notificationHelper: NotificationHelper
    private lateinit var notificationPermissionHelper: NotificationPermissionHelper
    private lateinit var prayerNotificationScheduler: PrayerNotificationScheduler
    private var isUrduEnabled = false
    private var currentPrayerTimes: PrayerTimes? = null

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateNextPrayer()
            updateBackgroundImage()
            updatePrayerColors()
            checkAndPlayAzan()
            handler.postDelayed(this, 60000) // Update every minute
        }
    }

    /**
     * Update background image based on current prayer segment (Asia/Kolkata).
     * Uses drawables: fajr.png, dhur.png, asr.png, maghrib.png, isha.png
     */
    private fun updateBackgroundImage() {
        try {
            val tz = TimeZone.getTimeZone("Asia/Kolkata")
            val now = Calendar.getInstance(tz)
            val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

            // Use Firebase prayer times; fallback to defaults if not available
            val times = currentPrayerTimes ?: getCurrentPrayerTimes()
            val pm: MutableMap<String, Int> = mutableMapOf()
            times?.let {
                parseTimeToMinutes(it.fajr)?.let { m -> pm["Fajr"] = m }
                parseTimeToMinutes(it.dhur)?.let { m -> pm["Dhur"] = m }
                parseTimeToMinutes(it.asr)?.let { m -> pm["Asr"] = m }
                parseTimeToMinutes(it.maghrib)?.let { m -> pm["Maghrib"] = m }
                parseTimeToMinutes(it.isha)?.let { m -> pm["Isha"] = m }
            }
            
            // If Firebase times not available, use defaults
            if (pm.isEmpty()) {
                pm.putAll(prayerTimes24h.mapValues { (_, s) ->
                    val parts = s.split(":"); parts[0].toInt() * 60 + parts[1].toInt()
                })
            }

            // Determine current segment: the latest prayer whose time <= now
            val order = listOf("Fajr", "Dhur", "Asr", "Maghrib", "Isha")
            val orderedWithTimes = order.mapNotNull { name -> pm[name]?.let { name to it } }
            
            val currentIndex = orderedWithTimes.indexOfLast { currentMinutes >= it.second }
            val currentPrayerSegment = when {
                currentIndex >= 0 -> orderedWithTimes[currentIndex].first
                else -> "Isha" // After midnight and before Fajr → treat as night
            }
            
            val resId = when (currentPrayerSegment) {
                "Fajr" -> R.drawable.fajr
                "Dhur" -> R.drawable.dhur
                "Asr" -> R.drawable.asr
                "Maghrib" -> R.drawable.maghrib
                else -> R.drawable.isha
            }
            backgroundImage.setImageResource(resId)
        } catch (e: Exception) {
            // Fallback to default background if error occurs
            backgroundImage.setImageResource(R.drawable.isha)
        }
    }

    /**
     * Check conditions and play Azan if needed. Real playback handled by alarms/services.
     * This is a safe no-op placeholder to satisfy calls without duplicate logic.
     */
    private fun checkAndPlayAzan() {
        try {
            // No direct playback here; scheduling handled elsewhere.
        } catch (_: Exception) { }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_clean)

        println("🚀🚀🚀 APP STARTED - UPDATED VERSION WITH LOGGING! 🚀🚀🚀")
        // Edge-to-edge: draw behind system bars, make nav/status transparent
        try {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }


        // Initialize SharedPreferences and Notifications
        sharedPreferences = getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)
        notificationHelper = NotificationHelper(this)
        notificationPermissionHelper = NotificationPermissionHelper(this)
        prayerNotificationScheduler = PrayerNotificationScheduler(this)
        isUrduEnabled = sharedPreferences.getBoolean("urdu_enabled", false)

        initializeViews()
        loadPrayerTimesFromFirestore()
        setupRealtimeUpdates()
        updateNextPrayer()
        updateBackgroundImage()
        updatePrayerColors()
        updateIslamicCalendar()

        // Request notification permissions (for Android 13+)
        requestNotificationPermissions()

        // Start updating countdown
        handler.post(updateRunnable)

        // Recommend critical permissions/settings for reliable alarms (after UI is up)
        promptForReliabilitySettings()
    }

    private fun initializeViews() {
        backgroundImage = findViewById(R.id.background_image)
        nextPrayerLabel = findViewById(R.id.next_prayer_label)
        nextPrayerName = findViewById(R.id.next_prayer_name)
        nextPrayerCountdown = findViewById(R.id.next_prayer_countdown)
        fajrTime = findViewById(R.id.fajr_time)
        dhurTime = findViewById(R.id.dhur_time)
        asrTime = findViewById(R.id.asr_time)
        maghribTime = findViewById(R.id.maghrib_time)
        ishaTime = findViewById(R.id.isha_time)
        jumaaTime = findViewById(R.id.jumaa_time)
        settingsIcon = findViewById(R.id.settings_icon)

        // Islamic Calendar components
        islamicDate = findViewById(R.id.islamic_date)
        islamicDay = findViewById(R.id.islamic_day)

        // Initialize prayer name TextViews
        fajrName = findViewById(R.id.fajr_name)
        dhurName = findViewById(R.id.dhur_name)
        asrName = findViewById(R.id.asr_name)
        maghribName = findViewById(R.id.maghrib_name)
        ishaName = findViewById(R.id.isha_name)
        jumaaName = findViewById(R.id.jumaa_name)

        // Setup settings icon click listener
        settingsIcon.setOnClickListener {
            try {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Setup settings icon long click to TEST FIRESTORE UPDATE
        settingsIcon.setOnLongClickListener {
            try {
                println("🧪 TESTING: Long press detected - testing Firestore update...")

                // Test direct Firestore update
                lifecycleScope.launch {
                    val testTimes = PrayerTimes(
                        fajr = "6:00 AM", // Changed time to test
                        dhur = "12:50 PM", // Changed time to test
                        asr = "4:20 PM",
                        maghrib = "6:50 PM",
                        isha = "8:35 PM",
                        jumaa = "1:20 PM"
                    )

                    println("🧪 TESTING: Calling FirebaseRepository.updateAll with test data...")
                    try {
                        firebaseRepo.updateAll(testTimes)
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "🧪 TEST: Update completed - check Firestore!", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "🧪 TEST: Update failed - ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }

                true
            } catch (e: Exception) {
                println("Error in test: ${e.message}")
                false
            }
        }

        // Hidden quick test: long-press next prayer name to schedule a test azan in 1 minute
        nextPrayerName.setOnLongClickListener {
            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Kolkata"))
            cal.add(java.util.Calendar.MINUTE, 1)
            try {
                val intent = Intent(this, PrayerAlarmReceiver::class.java).apply {
                    putExtra(PrayerAlarmReceiver.EXTRA_ACTION, PrayerAlarmReceiver.ACTION_AZAN_NOW)
                    putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, "Dhur")
                }
                val pending = PendingIntent.getBroadcast(
                    this,
                    ("Dhur" + PrayerAlarmReceiver.ACTION_AZAN_NOW).hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
                }
                Toast.makeText(this, "Scheduled test Azan in 1 minute", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to schedule test: ${e.message}", Toast.LENGTH_LONG).show()
            }
            true
        }
    }

    private fun loadPrayerTimesFromFirestore() {
        lifecycleScope.launch {
            try {
                println("BACKEND: Loading prayer times from Firestore...")
                val docs = firebaseRepo.fetchPrayerTimesOnce()
                // Normalize keys to lowercase for robust access
                val azanMap = docs.associate { it.name.lowercase() to it.prayer_time }
                val iqamahMap = docs.associate { it.name.lowercase() to it.iqamah_time }
                val maghribFromAzan =
                    azanMap["maghrib"]
                        ?: azanMap["magrib"]
                        ?: azanMap["maghrib time"]
                        ?: azanMap["maghrib_time"]
                        ?: azanMap["maghribtime"]
                        ?: azanMap["maghribazan"]
                        ?: azanMap["maghrib_azan"]
                        ?: azanMap["magribtime"]
                        ?: azanMap["magrib_time"]
                        ?: azanMap["sunset"]
                        ?: "7:15 PM"

                val ishaFromAzan =
                    azanMap["isha"]
                        ?: azanMap["esha"]
                        ?: azanMap["isha time"]
                        ?: azanMap["isha_time"]
                        ?: azanMap["ishatime"]
                        ?: "8:30 PM"

                val updatedTimes = mapOf(
                    "Fajr" to (azanMap["fajr"] ?: "5:30 AM"),
                    "Dhur" to (azanMap["dhur"] ?: "12:45 PM"),
                    "Asr" to (azanMap["asr"] ?: "4:15 PM"),
                    // Fallbacks for common typos/variants
                    "Maghrib" to maghribFromAzan,
                    "Isha" to ishaFromAzan,
                    "Jumaa" to (azanMap["jumaa"] ?: azanMap["jumuah"] ?: azanMap["jummah"] ?: azanMap["juma"] ?: "1:15 PM")
                )

                // Update the PrayerTimes object with fresh values
                currentPrayerTimes = PrayerTimes(
                    fajr = updatedTimes["Fajr"]!!,
                    dhur = updatedTimes["Dhur"]!!,
                    asr = updatedTimes["Asr"]!!,
                    maghrib = updatedTimes["Maghrib"]!!,
                    isha = updatedTimes["Isha"]!!,
                    jumaa = updatedTimes["Jumaa"]!!,
                    fajrIqamah = iqamahMap["fajr"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Fajr"]!!, 15),
                    dhurIqamah = iqamahMap["dhur"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Dhur"]!!, 15),
                    asrIqamah = iqamahMap["asr"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Asr"]!!, 15),
                    maghribIqamah = (iqamahMap["maghrib"] ?: iqamahMap["magrib"] ?: iqamahMap["maghrib time"])?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Maghrib"]!!, 15),
                    ishaIqamah = (iqamahMap["isha"] ?: iqamahMap["esha"])?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Isha"]!!, 15),
                    jumaaIqamah = (iqamahMap["jumaa"] ?: iqamahMap["jumuah"] ?: iqamahMap["jummah"] ?: iqamahMap["juma"])?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(updatedTimes["Jumaa"]!!, 15)
                )
                setupPrayerTimes(updatedTimes)
                // Schedule notifications/alarms for fetched times
                try {
                    prayerNotificationScheduler.scheduleFor(currentPrayerTimes!!)
                } catch (e: Exception) {
                    println("❌ SCHEDULER: Failed to schedule after initial fetch: ${e.message}")
                }
            } catch (e: Exception) {
                println("ERROR: Firestore fetch failed: ${e.message}")
                setupPrayerTimes(getDefaultPrayerTimes())
            }
        }
    }

    private fun setupRealtimeUpdates() {
        // Observe Firestore changes live
        lifecycleScope.launch {
            firebaseRepo.observePrayerTimes().collect { docs ->
                val azanMap = docs.associate { it.name.lowercase() to it.prayer_time }
                val iqamahMap = docs.associate { it.name.lowercase() to it.iqamah_time }
                val maghribRealtime =
                    azanMap["maghrib"]
                        ?: azanMap["magrib"]
                        ?: azanMap["maghrib time"]
                        ?: azanMap["maghrib_time"]
                        ?: azanMap["maghribtime"]
                        ?: azanMap["maghribazan"]
                        ?: azanMap["maghrib_azan"]
                        ?: azanMap["magribtime"]
                        ?: azanMap["magrib_time"]
                        ?: azanMap["sunset"]
                        ?: "7:15 PM"

                val ishaRealtime =
                    azanMap["isha"]
                        ?: azanMap["esha"]
                        ?: azanMap["isha time"]
                        ?: azanMap["isha_time"]
                        ?: azanMap["ishatime"]
                        ?: "8:30 PM"

                val updated = PrayerTimes(
                    fajr = azanMap["fajr"] ?: "5:30 AM",
                    dhur = azanMap["dhur"] ?: "12:45 PM",
                    asr = azanMap["asr"] ?: "4:15 PM",
                    maghrib = maghribRealtime,
                    isha = ishaRealtime,
                    jumaa = azanMap["jumaa"] ?: "1:15 PM",
                    fajrIqamah = iqamahMap["fajr"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(azanMap["fajr"] ?: "5:30 AM", 15),
                    dhurIqamah = iqamahMap["dhur"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(azanMap["dhur"] ?: "12:45 PM", 15),
                    asrIqamah = iqamahMap["asr"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(azanMap["asr"] ?: "4:15 PM", 15),
                    maghribIqamah = (iqamahMap["maghrib"]
                        ?: iqamahMap["magrib"]
                        ?: iqamahMap["maghrib time"]
                        ?: iqamahMap["maghrib_time"]
                        ?: iqamahMap["maghribtime"]
                        ?: iqamahMap["maghrib_azan"]
                        ?: iqamahMap["magribtime"]
                        ?: iqamahMap["magrib_time"])?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(maghribRealtime, 15),
                    ishaIqamah = (iqamahMap["isha"] ?: iqamahMap["esha"])?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(ishaRealtime, 15),
                    jumaaIqamah = iqamahMap["jumaa"]?.takeIf { it.isNotBlank() }
                        ?: calculateIqamahTimeFromAzan(azanMap["jumaa"] ?: "1:15 PM", 15)
                )

                // Update UI on main thread
                runOnUiThread {
                    updatePrayerTimesDisplay(
                        PrayerTimes(
                            fajr = updated.fajr, dhur = updated.dhur, asr = updated.asr,
                            maghrib = updated.maghrib, isha = updated.isha, jumaa = updated.jumaa,
                            fajrIqamah = updated.fajrIqamah, dhurIqamah = updated.dhurIqamah,
                            asrIqamah = updated.asrIqamah, maghribIqamah = updated.maghribIqamah,
                            ishaIqamah = updated.ishaIqamah, jumaaIqamah = updated.jumaaIqamah,
                            iqamahDelay = updated.iqamahDelay
                        )
                    )
                    currentPrayerTimes = updated
                    // Schedule notifications/alarms for new times
                    try {
                        prayerNotificationScheduler.scheduleFor(updated)
                    } catch (e: Exception) {
                        println("❌ SCHEDULER: Failed to schedule after realtime update: ${e.message}")
                    }
                    showRealtimeUpdateFeedback()
                    updateNextPrayer()
                    updatePrayerColors()
                    println("✅ SUCCESS: UI updated with real-time changes!")
                }
            }
        }
    }

    /**
     * Show visual feedback when realtime update is received
     */
    private fun showRealtimeUpdateFeedback() {
        try {
            // Optional: Add a subtle animation or color change to indicate update
            // This helps with user feedback for realtime updates
        } catch (e: Exception) {
            println("ERROR: Failed to show realtime feedback: ${e.message}")
        }
    }



    private fun setupPrayerTimes(times: Map<String, String> = prayerTimes) {
        fajrTime.text = times["Fajr"]
        dhurTime.text = times["Dhur"]
        asrTime.text = times["Asr"]
        maghribTime.text = times["Maghrib"]
        ishaTime.text = times["Isha"]
        jumaaTime.text = times["Jumaa"]

        // Apply Urdu translations if enabled
        applyUrduTranslations()
    }

    private fun applyUrduTranslations() {
        // Update prayer names based on Urdu setting
        fajrName.text = UrduTranslationHelper.getPrayerName("Fajr", isUrduEnabled)
        dhurName.text = UrduTranslationHelper.getPrayerName("Dhur", isUrduEnabled)
        asrName.text = UrduTranslationHelper.getPrayerName("Asr", isUrduEnabled)
        maghribName.text = UrduTranslationHelper.getPrayerName("Maghrib", isUrduEnabled)
        ishaName.text = UrduTranslationHelper.getPrayerName("Isha", isUrduEnabled)
        jumaaName.text = UrduTranslationHelper.getPrayerName("Jumaa", isUrduEnabled)

        // Update next prayer label
        nextPrayerLabel.text = UrduTranslationHelper.getTranslation("Next Prayer", isUrduEnabled)

        // Next prayer text is refreshed separately based on current locale to avoid translating already-translated text.
    }

    private fun updateNextPrayer() {
        try {
            val currentTime = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
            val currentTimeInMinutes = currentTime.get(Calendar.HOUR_OF_DAY) * 60 + currentTime.get(Calendar.MINUTE)

            // Use Firebase prayer times; fallback to defaults if not available
            val latestTimes = currentPrayerTimes ?: getCurrentPrayerTimes()
            if (latestTimes == null) {
                nextPrayerName.text = if (isUrduEnabled) UrduTranslationHelper.getTranslation("Loading...", true) else "Loading..."
                nextPrayerCountdown.text = ""
                return
            }

            val pm = mutableMapOf<String, Int>()
            parseTimeToMinutes(latestTimes.fajr)?.let { pm["Fajr"] = it }
            parseTimeToMinutes(latestTimes.dhur)?.let { pm["Dhur"] = it }
            parseTimeToMinutes(latestTimes.asr)?.let { pm["Asr"] = it }
            parseTimeToMinutes(latestTimes.maghrib)?.let { pm["Maghrib"] = it }
            parseTimeToMinutes(latestTimes.isha)?.let { pm["Isha"] = it }
            parseTimeToMinutes(latestTimes.jumaa)?.let { pm["Jumaa"] = it }

            val isFriday = currentTime.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val order = if (isFriday) listOf("Fajr", "Jumaa", "Dhur", "Asr", "Maghrib", "Isha")
                        else listOf("Fajr", "Dhur", "Asr", "Maghrib", "Isha")
            val orderedWithTimes = order.mapNotNull { name -> pm[name]?.let { name to it } }

            var nextPrayer = ""
            var nextPrayerTime = ""
            
            // Find the next prayer that hasn't happened yet
            for ((name, time) in orderedWithTimes) {
                if (currentTimeInMinutes < time) {
                    nextPrayer = name
                    nextPrayerTime = when (name) {
                        "Fajr" -> latestTimes.fajr
                        "Dhur" -> latestTimes.dhur
                        "Asr" -> latestTimes.asr
                        "Maghrib" -> latestTimes.maghrib
                        "Isha" -> latestTimes.isha
                        "Jumaa" -> latestTimes.jumaa
                        else -> ""
                    }
                    break
                }
            }
            
            // If no prayer found for today, next prayer is tomorrow's Fajr
            if (nextPrayer.isEmpty()) {
                nextPrayer = "Fajr"
                nextPrayerTime = latestTimes.fajr
            }

            val displayName = UrduTranslationHelper.getPrayerName(nextPrayer, isUrduEnabled)
            nextPrayerName.text = displayName

            val iqamahTimeText = getActualIqamahTime(nextPrayer)
            nextPrayerCountdown.text = if (isUrduEnabled) {
                UrduTranslationHelper.getTranslation("Iqamah at", true) + " $iqamahTimeText"
            } else {
                "Iqamah at $iqamahTimeText"
            }


        } catch (e: Exception) {
            nextPrayerName.text = "Error"
            nextPrayerCountdown.text = e.message ?: "Unknown error"
        }
    }

    /**
     * Get the actual iqamah time for display (e.g., "9:55 AM")
     */
    private fun getActualIqamahTime(prayerName: String): String {
        return currentPrayerTimes?.let { times ->
            when (prayerName) {
                "Fajr" -> times.fajrIqamah
                "Dhur" -> times.dhurIqamah
                "Asr" -> times.asrIqamah
                "Maghrib" -> times.maghribIqamah
                "Isha" -> times.ishaIqamah
                "Jumaa" -> times.jumaaIqamah
                else -> null
            }?.takeIf { it.isNotEmpty() }
        } ?: run {
            // Fallback: calculate iqamah time from azan time + default delay
            val azanTime = when (prayerName) {
                "Fajr" -> currentPrayerTimes?.fajr ?: "5:30 AM"
                "Dhur" -> currentPrayerTimes?.dhur ?: "12:45 PM"
                "Asr" -> currentPrayerTimes?.asr ?: "4:15 PM"
                "Maghrib" -> currentPrayerTimes?.maghrib ?: "7:15 PM"
                "Isha" -> currentPrayerTimes?.isha ?: "8:30 PM"
                "Jumaa" -> currentPrayerTimes?.jumaa ?: "2:50 PM"
                else -> "12:00 PM"
            }
            calculateIqamahTimeFromAzan(azanTime, 15) // Default 15 min delay
        }
    }

    /**
     * Calculate iqamah time by adding minutes to azan time
     */
    private fun calculateIqamahTimeFromAzan(azanTime: String, delayMinutes: Int): String {
        try {
            val azanMinutes = convertTo24HourMinutes(azanTime)
            val iqamahMinutes = azanMinutes + delayMinutes

            // Convert back to 12-hour format
            val hours = (iqamahMinutes / 60) % 24
            val minutes = iqamahMinutes % 60

            val displayHour = if (hours == 0) 12 else if (hours > 12) hours - 12 else hours
            val amPm = if (hours < 12) "AM" else "PM"

            return String.format("%d:%02d %s", displayHour, minutes, amPm)
        } catch (e: Exception) {
            println("Error calculating iqamah time: ${e.message}")
            return "Unknown"
        }
    }

    private fun getDynamicIqamahDelay(prayerName: String): String {
        return currentPrayerTimes?.let { times ->
            val azanTime = when (prayerName) {
                "Fajr" -> times.fajr
                "Dhur" -> times.dhur
                "Asr" -> times.asr
                "Maghrib" -> times.maghrib
                "Isha" -> times.isha
                "Jumaa" -> times.jumaa
                else -> null
            }

            val iqamahTime = when (prayerName) {
                "Fajr" -> times.fajrIqamah
                "Dhur" -> times.dhurIqamah
                "Asr" -> times.asrIqamah
                "Maghrib" -> times.maghribIqamah
                "Isha" -> times.ishaIqamah
                "Jumaa" -> times.jumaaIqamah
                else -> null
            }

            println("DEBUG: Prayer: $prayerName, Azan: $azanTime, Iqamah: $iqamahTime")

            if (azanTime != null && iqamahTime != null && azanTime.isNotEmpty() && iqamahTime.isNotEmpty()) {
                val delayMinutes = TimeCalculationHelper.calculateIqamahDelay(azanTime, iqamahTime)
                TimeCalculationHelper.formatTimeDifference(delayMinutes)
            } else {
                println("DEBUG: Missing times - using default 15 mins")
                "15 mins" // Default fallback
            }
        } ?: "15 mins"
    }

    private fun checkForNotifications(nextPrayer: String, nextPrayerTime: String) {
        currentPrayerTimes?.let { times ->
            // 30 minutes before Azan
            if (TimeCalculationHelper.isTimeForNotification(nextPrayerTime, 30)) {
                val timeRemaining = TimeCalculationHelper.getTimeRemaining(nextPrayerTime)
                notificationHelper.showAzanReminderNotification(nextPrayer, timeRemaining)
            }

            // 5 minutes before Iqamah
            val iqamahTime = when (nextPrayer) {
                "Fajr" -> times.fajrIqamah
                "Dhur" -> times.dhurIqamah
                "Asr" -> times.asrIqamah
                "Maghrib" -> times.maghribIqamah
                "Isha" -> times.ishaIqamah
                "Jumaa" -> times.jumaaIqamah
                else -> null
            }

            iqamahTime?.let { iqamah ->
                if (TimeCalculationHelper.isTimeForNotification(iqamah, 5)) {
                    val timeRemaining = TimeCalculationHelper.getTimeRemaining(iqamah)
                    notificationHelper.showIqamahReminderNotification(nextPrayer, timeRemaining)
                }
            }
        }
    }

    // Update the prayer card colors based on current time and prayer windows
    private fun updatePrayerColors() {
        try {
            val tz = TimeZone.getTimeZone("Asia/Kolkata")
            val now = Calendar.getInstance(tz)
            val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

            // Use Firebase prayer times; fallback to defaults if not available
            val times = currentPrayerTimes ?: getCurrentPrayerTimes()
            val pm: MutableMap<String, Int> = mutableMapOf()
            times?.let {
                parseTimeToMinutes(it.fajr)?.let { m -> pm["Fajr"] = m }
                parseTimeToMinutes(it.dhur)?.let { m -> pm["Dhur"] = m }
                parseTimeToMinutes(it.asr)?.let { m -> pm["Asr"] = m }
                parseTimeToMinutes(it.maghrib)?.let { m -> pm["Maghrib"] = m }
                parseTimeToMinutes(it.isha)?.let { m -> pm["Isha"] = m }
                parseTimeToMinutes(it.jumaa)?.let { m -> pm["Jumaa"] = m }
            }
            
            // If Firebase times not available, use defaults
            if (pm.isEmpty()) {
                pm.putAll(prayerTimes24h.mapValues { (_, s) ->
                    val parts = s.split(":"); parts[0].toInt() * 60 + parts[1].toInt()
                })
            }

            // Determine current and next prayer names for color context
            val order = listOf("Fajr", "Dhur", "Asr", "Maghrib", "Isha")
            var currentPrayerName = ""
            var nextPrayerNameLocal = ""
            
            // Handle Friday Jumaa prayer in the order
            val isFriday = now.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val fullOrder = if (isFriday) listOf("Fajr", "Jumaa", "Dhur", "Asr", "Maghrib", "Isha")
                           else listOf("Fajr", "Dhur", "Asr", "Maghrib", "Isha")
            
            // Find current prayer (within 30 minutes of prayer time)
            for (name in fullOrder) {
                val p = pm[name] ?: continue
                if (currentMinutes >= p && currentMinutes <= p + 30) {
                    currentPrayerName = name
                }
            }
            
            // Find next prayer
            for (name in fullOrder) {
                val p = pm[name] ?: continue
                if (currentMinutes < p) {
                    nextPrayerNameLocal = name
                    break
                }
            }
            
            // Update prayer card colors
            updatePrayerCardColor(fajrTime, "Fajr", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)
            updatePrayerCardColor(dhurTime, "Dhur", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)
            updatePrayerCardColor(asrTime, "Asr", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)
            updatePrayerCardColor(maghribTime, "Maghrib", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)
            updatePrayerCardColor(ishaTime, "Isha", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)

            // Update Jumaa card color based on IST time and Friday status
            if (isFriday) {
                updatePrayerCardColor(jumaaTime, "Jumaa", currentPrayerName, nextPrayerNameLocal, currentMinutes, pm)
            } else {
                jumaaTime.setTextColor(ContextCompat.getColor(this, R.color.jumaa_gold))
            }
            
        } catch (e: Exception) {
            // Silent error handling
        }
    }

    private fun updatePrayerCardColor(textView: TextView, prayerName: String, currentPrayer: String, nextPrayer: String, currentTimeInMinutes: Int, prayerTimesInMinutes: Map<String, Int>) {
        val prayerTime = prayerTimesInMinutes[prayerName] ?: 0

        // If time is missing/unparsed, treat as UPCOMING to avoid incorrect RED state
        if (prayerTime == 0) {
            textView.setTextColor(ContextCompat.getColor(this, R.color.prayer_upcoming))
            return
        }

        val color = when {
            // Prayer is currently happening (within 30 minutes after prayer time) - YELLOW
            prayerName == currentPrayer || (currentTimeInMinutes >= prayerTime && currentTimeInMinutes <= prayerTime + 30) -> {
                R.color.prayer_current // Yellow for ongoing prayer
            }
            // Prayer has finished (more than 30 minutes after prayer time) - RED
            currentTimeInMinutes > prayerTime + 30 -> {
                R.color.prayer_completed // Red for finished prayers
            }
            // Prayer is upcoming (not started yet) - GREEN
            else -> {
                R.color.prayer_upcoming // Green for upcoming prayers
            }
        }

        textView.setTextColor(ContextCompat.getColor(this, color))
    }

    private fun updateIslamicCalendar() {
        try {
            val formattedDate = IslamicCalendarHelper.getFormattedIslamicDate(isUrduEnabled)
            val dayOfWeek = IslamicCalendarHelper.getIslamicDayOfWeek(isUrduEnabled)

            islamicDate.text = formattedDate
            islamicDay.text = dayOfWeek

            println("DEBUG: Islamic Calendar updated - Date: $formattedDate, Day: $dayOfWeek")
        } catch (e: Exception) {
            // Fallback to default values
            islamicDate.text = if (isUrduEnabled) "15 رمضان 1445" else "15 Ramadan 1445"
            islamicDay.text = if (isUrduEnabled) "جمعہ" else "Friday"
            println("ERROR: Failed to update Islamic calendar: ${e.message}")
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh Urdu setting when returning from settings
        isUrduEnabled = sharedPreferences.getBoolean("urdu_enabled", false)
        applyUrduTranslations()
        updateNextPrayer() // Refresh next prayer name/countdown for new language
        updateIslamicCalendar() // Update Islamic calendar when resuming
    }

    /**
     * Setup callback for prayer times updates
     */
    private fun setupPrayerTimesCallback() {
        // No-op: Supabase callback removed; Firestore realtime handled in setupRealtimeUpdates()
    }

    /**
     * Start network monitoring for debugging
     */
    private fun startNetworkMonitoring() {
        try {
            println("📶 STARTING NETWORK MONITORING... (no backend-specific checks)")
        } catch (e: Exception) {
            println("❌ NETWORK MONITORING ERROR: ${e.message}")
        }
    }



    /**
     * Update prayer times display in UI
     */
    private fun updatePrayerTimesDisplay(prayerTimes: PrayerTimes) {
        try {
            println("🔄 UI UPDATE: Updating prayer times display...")

            // Update the TextViews directly
            fajrTime.text = prayerTimes.fajr
            dhurTime.text = prayerTimes.dhur
            asrTime.text = prayerTimes.asr
            maghribTime.text = prayerTimes.maghrib
            ishaTime.text = prayerTimes.isha
            jumaaTime.text = prayerTimes.jumaa

            // Update the current prayer times reference
            currentPrayerTimes = prayerTimes

            // No local DB persistence: times come from Firebase; reboot reschedules fetch from Firebase

            // Create updated times map for other functions
            val updatedTimesMap = mapOf(
                "Fajr" to prayerTimes.fajr,
                "Dhur" to prayerTimes.dhur,
                "Asr" to prayerTimes.asr,
                "Maghrib" to prayerTimes.maghrib,
                "Isha" to prayerTimes.isha,
                "Jumaa" to prayerTimes.jumaa
            )

            // Update UI using the existing setupPrayerTimes method
            setupPrayerTimes(updatedTimesMap)

            // Re-schedule alarms with latest times (will cancel and set fresh ones)
            try {
                prayerNotificationScheduler.scheduleFor(prayerTimes)
            } catch (e: Exception) {
                println("⚠️ SCHEDULER: Failed to reschedule with latest times: ${e.message}")
            }

            println("✅ UI UPDATE: Prayer times display updated")
            println("✅ UI UPDATE: Fajr=${prayerTimes.fajr}, Dhur=${prayerTimes.dhur}")

        } catch (e: Exception) {
            println("❌ UI UPDATE: Error updating display: ${e.message}")
        }
    }





    /**
     * (Removed) Local storage path is disabled: always use Supabase
     */
    private fun loadPrayerTimesFromLocal() {
        println("LOCAL LOAD DISABLED: Always fetch from Firestore")

        lifecycleScope.launch {
            try {
                println("🔄 LOADING: Refreshing prayer times from local storage...")

                val localTimes = null // local storage removed
                if (localTimes != null) {
                    println("⚠️ LOADING: Local storage removed; no data to load")

                    println("✅ LOADING: UI updated with new prayer times")
                } else {
                    println("⚠️ LOADING: No local prayer times found")
                }
            } catch (e: Exception) {
                println("❌ LOADING: Error loading local prayer times: ${e.message}")
            }
        }
    }

    /**
     * Initialize Supabase data if needed
     */
    private fun initializeSupabaseData() {
        lifecycleScope.launch {
            try {
                // Supabase initialization removed
            } catch (e: Exception) {
                println("❌ SUPABASE INITIALIZATION ERROR: ${e.message}")
            }
        }
    }



    private fun getDefaultPrayerTimes(): Map<String, String> {
        return mapOf(
            "Fajr" to "5:30 AM",
            "Dhur" to "12:45 PM",
            "Asr" to "4:15 PM",
            "Maghrib" to "7:15 PM",
            "Isha" to "8:30 PM",
            "Jumaa" to "2:50 PM"  // Updated to correct Jumaa time
        )
    }

    /**
     * Get current prayer times from UI or storage
     */
    private fun getCurrentPrayerTimes(): PrayerTimes? {
        return try {
            PrayerTimes(
                fajr = fajrTime.text.toString(),
                dhur = dhurTime.text.toString(),
                asr = asrTime.text.toString(),
                maghrib = maghribTime.text.toString(),
                isha = ishaTime.text.toString(),
                jumaa = jumaaTime.text.toString()
            )
        } catch (e: Exception) {
            println("Error getting current prayer times: ${e.message}")
            null
        }
    }

    /**
     * Convert 12-hour format time (e.g., "2:50 PM") to minutes since midnight
     */
    private fun convertTo24HourMinutes(time12h: String): Int {
        try {
            // Delegate to robust parser; default to 0 on failure for backward compatibility
            return parseTimeToMinutes(time12h) ?: 0
        } catch (e: Exception) {
            println("Error converting time '$time12h': ${e.message}")
            return 0
        }
    }

    /**
     * Parse time string to minutes since midnight. Handles various formats:
     * - "5:30 AM", "12:45 PM", "7:15 PM"
     * - "05:30", "17:15" (24-hour)
     * - "5:30:00 AM" (with seconds)
     */
    private fun parseTimeToMinutes(timeStr: String?): Int? {
        if (timeStr.isNullOrBlank()) return null
        
        return try {
            val cleanTime = timeStr.trim()
            
            // Remove any non-printable characters and extra spaces
            val sanitized = cleanTime.replace(Regex("[^\\x20-\\x7E]"), "").replace(Regex("\\s+"), " ").trim()
            
            // Handle AM/PM format
            if (sanitized.contains("AM", ignoreCase = true) || sanitized.contains("PM", ignoreCase = true)) {
                val isPM = sanitized.contains("PM", ignoreCase = true)
                val timePart = sanitized.replace(Regex("\\s*(AM|PM)\\s*", RegexOption.IGNORE_CASE), "")
                val parts = timePart.split(":")
                
                if (parts.size >= 2) {
                    var hours = parts[0].trim().toInt()
                    val minutes = parts[1].trim().toInt()
                    
                    // Convert to 24-hour format
                    if (isPM && hours != 12) hours += 12
                    else if (!isPM && hours == 12) hours = 0
                    
                    hours * 60 + minutes
                } else null
            } else {
                // Handle 24-hour format
                val parts = sanitized.split(":")
                if (parts.size >= 2) {
                    val hours = parts[0].trim().toInt()
                    val minutes = parts[1].trim().toInt()
                    hours * 60 + minutes
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun promptForReliabilitySettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val pm = getSystemService(POWER_SERVICE) as android.os.PowerManager
                if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                    val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    intent.data = Uri.parse("package:$packageName")
                    startActivity(intent)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (!am.canScheduleExactAlarms()) {
                    val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    startActivity(intent)
                }
            }
            // DND access for STREAM_ALARM reliability
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            if (!nm.isNotificationPolicyAccessGranted) {
                val intent = Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Request notification permissions with user-friendly dialogs
     */
    private fun requestNotificationPermissions() {
        // Show welcome dialog after a short delay to let the UI settle
        handler.postDelayed({
            if (!notificationPermissionHelper.hasNotificationPermission()) {
                notificationPermissionHelper.showWelcomeNotificationDialog()
            }
        }, 2000) // 2 second delay
    }

    /**
     * Handle permission request results
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        notificationPermissionHelper.handlePermissionResult(
            requestCode,
            permissions,
            grantResults,
            onGranted = {
                // Permission granted - notifications are now enabled
                println("✅ NOTIFICATION PERMISSION: Granted!")
            },
            onDenied = {
                // Permission denied - app will work but no notifications
                println("❌ NOTIFICATION PERMISSION: Denied")
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
        mediaPlayer?.release()
        mediaPlayer = null

        // No Supabase realtime polling anymore
    }
}