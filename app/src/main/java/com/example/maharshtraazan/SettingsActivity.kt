package com.example.maharshtraazan

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.slider.Slider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class SettingsActivity : AppCompatActivity() {

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var sharedPreferences: SharedPreferences

    // UI Components
    private lateinit var closeIcon: ImageView
    private lateinit var urduToggle: SwitchMaterial
    private lateinit var volumeSlider: Slider
    private lateinit var azanVoiceSpinner: Spinner
    private lateinit var previewAzanButton: MaterialButton
    private lateinit var imamPasswordField: TextInputEditText
    private lateinit var imamSubmitButton: MaterialButton
    private lateinit var azanNotificationsToggle: SwitchMaterial
    private lateinit var iqamahNotificationsToggle: SwitchMaterial
    private lateinit var azanPlayToggle: SwitchMaterial

    // MediaPlayer for Azan preview
    private var previewMediaPlayer: MediaPlayer? = null

    // Azan voices - Added azanmakki and Muftisameed; Azan2->azan17, Azan5->azan15
    private val azanVoices = listOf("Azan1", "Azan2", "Azan3", "Azan4", "Azan5", "Azanmakki", "Muftisameed", "Badapada")
    private var isLoadingSettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_settings)

            // Initialize SharedPreferences
            sharedPreferences = getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)

            // Initialize UI components
            initializeViews()
            setupObservers()
            setupListeners()

            loadSettings()
            setupTapToStopAzan()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupTapToStopAzan() {
        // Add touch listener to the main layout to stop Azan when tapping elsewhere
        findViewById<View>(android.R.id.content).setOnTouchListener { _, _ ->
            stopAzanPreview()
            false // Don't consume the touch event
        }
    }

    private fun initializeViews() {
        closeIcon = findViewById(R.id.close_icon)
        urduToggle = findViewById(R.id.urdu_toggle)
        volumeSlider = findViewById(R.id.volume_slider)
        azanVoiceSpinner = findViewById(R.id.azan_voice_spinner)
        previewAzanButton = findViewById(R.id.preview_azan_button)
        imamPasswordField = findViewById(R.id.imam_password_field)
        imamSubmitButton = findViewById(R.id.imam_submit_button)
        azanNotificationsToggle = findViewById(R.id.azan_notifications_toggle)
        iqamahNotificationsToggle = findViewById(R.id.iqamah_notifications_toggle)
        azanPlayToggle = findViewById(R.id.azan_play_toggle)

        // Setup toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        // Setup Azan Voice Spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, azanVoices)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        azanVoiceSpinner.adapter = adapter
    }

    private fun setupObservers() {
        // Observe ViewModel data
        viewModel.isImamMode.observe(this, Observer { isImamMode ->
            if (isImamMode) {
                showImamForm()
            }
        })

        viewModel.errorMessage.observe(this, Observer { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setupListeners() {
        // Close Icon
        closeIcon.setOnClickListener {
            finish()
        }

        // Urdu Toggle
        urduToggle.setOnCheckedChangeListener { _, isChecked ->
            saveUrduToggle(isChecked)
            applyUrduTranslation(isChecked)
        }

        // Notifications & Playback toggles
        azanNotificationsToggle.setOnCheckedChangeListener { _, isChecked ->
            saveAzanNotificationsEnabled(isChecked)
        }
        iqamahNotificationsToggle.setOnCheckedChangeListener { _, isChecked ->
            saveIqamahNotificationsEnabled(isChecked)
        }
        azanPlayToggle.setOnCheckedChangeListener { _, isChecked ->
            saveAzanPlaybackEnabled(isChecked)
        }

        // Volume Slider
        volumeSlider.addOnChangeListener { _, value, _ ->
            saveAzanVolume(value)
            updateMediaPlayerVolume(value)
        }

        // Azan Voice Spinner - Only play when user manually selects
        azanVoiceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedVoice = azanVoices[position]
                saveAzanVoice(selectedVoice)

                // Don't auto-play - user must tap to hear preview
                // Only save the selection
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Add click listener to spinner for manual preview
        azanVoiceSpinner.setOnTouchListener { _, _ ->
            // Stop any currently playing preview when user touches spinner
            stopAzanPreview()
            false // Don't consume the touch event
        }

        // Preview button - Play/Stop selected Azan voice
        previewAzanButton.setOnClickListener {
            if (previewMediaPlayer?.isPlaying == true) {
                // Stop if currently playing
                stopAzanPreview()
                previewAzanButton.text = "Preview"
            } else {
                // Play selected voice
                val selectedPosition = azanVoiceSpinner.selectedItemPosition
                val selectedVoice = azanVoices[selectedPosition]
                playAzanPreview(selectedVoice)
                previewAzanButton.text = "Stop"
            }
        }

        // Imam Submit Button
        imamSubmitButton.setOnClickListener {
            val password = imamPasswordField.text.toString()

            if (password == "islamistrue") {
                viewModel.setImamMode(true)
            } else {
                Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show()
                imamPasswordField.text?.clear()
            }
        }
    }

    private fun loadSettings() {
        isLoadingSettings = true // Prevent auto-play during loading

        // Load Urdu toggle
        val isUrduEnabled = sharedPreferences.getBoolean("urdu_enabled", false)
        urduToggle.isChecked = isUrduEnabled
        applyUrduTranslation(isUrduEnabled) // Apply translation on load

        // Load volume
        val volume = sharedPreferences.getFloat("azan_volume", 0.8f)
        volumeSlider.value = volume

        // Load Azan voice
        val savedVoice = sharedPreferences.getString("azan_voice", "Azan1") ?: "Azan1"
        val position = azanVoices.indexOf(savedVoice)
        if (position >= 0) {
            azanVoiceSpinner.setSelection(position)
        }

        // Load notifications & playback toggles
        val azanNotifEnabled = sharedPreferences.getBoolean("enable_azan_notifications", true)
        val iqamahNotifEnabled = sharedPreferences.getBoolean("enable_iqamah_notifications", true)
        val azanPlaybackEnabled = sharedPreferences.getBoolean("enable_azan_playback", true)
        azanNotificationsToggle.isChecked = azanNotifEnabled
        iqamahNotificationsToggle.isChecked = iqamahNotifEnabled
        azanPlayToggle.isChecked = azanPlaybackEnabled

        isLoadingSettings = false // Re-enable auto-play
    }

    private fun saveUrduToggle(isEnabled: Boolean) {
        sharedPreferences.edit().putBoolean("urdu_enabled", isEnabled).apply()
    }

    private fun applyUrduTranslation(isEnabled: Boolean) {
        // Apply Urdu translations to UI elements
        supportActionBar?.title = UrduTranslationHelper.getTranslation("Settings", isEnabled)

        // Update all text views in the layout
        findViewById<TextView>(R.id.settings_title)?.text = UrduTranslationHelper.getTranslation("Settings", isEnabled)

        // Urdu Translation Section
        findViewById<TextView>(R.id.urdu_title)?.text = UrduTranslationHelper.getTranslation("Urdu Translation", isEnabled)
        findViewById<TextView>(R.id.urdu_subtitle)?.text = UrduTranslationHelper.getTranslation("Show prayer names in Urdu", isEnabled)

        // Volume Section
        findViewById<TextView>(R.id.volume_title)?.text = UrduTranslationHelper.getTranslation("Azan Volume", isEnabled)
        findViewById<TextView>(R.id.volume_subtitle)?.text = UrduTranslationHelper.getTranslation("Adjust the volume for Azan playback", isEnabled)

        // Voice Section
        findViewById<TextView>(R.id.voice_title)?.text = UrduTranslationHelper.getTranslation("Azan Voice", isEnabled)
        findViewById<TextView>(R.id.voice_subtitle)?.text = UrduTranslationHelper.getTranslation("Select your preferred Azan voice", isEnabled)

        // Notifications & Playback Section
        findViewById<TextView>(R.id.azan_notif_title)?.text = UrduTranslationHelper.getTranslation("Azan Notifications", isEnabled)
        findViewById<TextView>(R.id.azan_notif_subtitle)?.text = UrduTranslationHelper.getTranslation("Show notifications at Azan time and reminders", isEnabled)
        findViewById<TextView>(R.id.iqamah_notif_title)?.text = UrduTranslationHelper.getTranslation("Iqamah Notifications", isEnabled)
        findViewById<TextView>(R.id.iqamah_notif_subtitle)?.text = UrduTranslationHelper.getTranslation("Show notifications at Iqamah time and reminders", isEnabled)
        findViewById<TextView>(R.id.azan_play_title)?.text = UrduTranslationHelper.getTranslation("Play Azan", isEnabled)
        findViewById<TextView>(R.id.azan_play_subtitle)?.text = UrduTranslationHelper.getTranslation("Play Azan audio at prayer time", isEnabled)

        // Imam Section
        findViewById<TextView>(R.id.imam_title)?.text = UrduTranslationHelper.getTranslation("For Imams:", isEnabled)
        findViewById<TextView>(R.id.imam_subtitle)?.text = UrduTranslationHelper.getTranslation("Enter password to access prayer time management", isEnabled)

        // Button text
        imamSubmitButton.text = UrduTranslationHelper.getTranslation("Submit", isEnabled)

        // Show toast to confirm change
        val message = UrduTranslationHelper.getTranslation(
            if (isEnabled) "Urdu translation enabled" else "Urdu translation disabled",
            isEnabled
        )
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun saveAzanVolume(volume: Float) {
        sharedPreferences.edit().putFloat("azan_volume", volume).apply()
    }

    private fun saveAzanVoice(voice: String) {
        sharedPreferences.edit().putString("azan_voice", voice).apply()
    }

    private fun saveAzanNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("enable_azan_notifications", enabled).apply()
    }

    private fun saveIqamahNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("enable_iqamah_notifications", enabled).apply()
    }

    private fun saveAzanPlaybackEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("enable_azan_playback", enabled).apply()
    }

    private fun updateMediaPlayerVolume(volume: Float) {
        previewMediaPlayer?.setVolume(volume, volume)
    }

    private fun playAzanPreview(voice: String) {
        // Stop previous preview
        stopAzanPreview()

        try {
            // Get the appropriate Azan file based on voice selection
            val azanResourceId = getAzanResourceId(voice)

            previewMediaPlayer = MediaPlayer.create(this, azanResourceId)

            // If specific azan file is not found, fallback to azan1.mp3
            if (previewMediaPlayer == null) {
                previewMediaPlayer = MediaPlayer.create(this, R.raw.azan1)
            }

            // If azan1.mp3 is also not found, fallback to notification sound
            if (previewMediaPlayer == null) {
                previewMediaPlayer = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            }

            previewMediaPlayer?.setVolume(volumeSlider.value, volumeSlider.value)
            previewMediaPlayer?.setOnCompletionListener {
                it.release()
                previewMediaPlayer = null
            }
            previewMediaPlayer?.start()

            // Show toast indicating which voice was selected
            Toast.makeText(this, "Playing preview for $voice voice", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error playing preview", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getAzanResourceId(voice: String): Int {
        fun resolveAudioRes(name: String): Int {
            return try {
                val rawId = resources.getIdentifier(name, "raw", packageName)
                if (rawId != 0) rawId else resources.getIdentifier(name, "drawable", packageName)
            } catch (e: Exception) {
                0
            }
        }
        return when (voice) {
            "Azan1" -> {
                try {
                    resources.getIdentifier("azan1", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Azan2" -> {
                try {
                    resources.getIdentifier("azan17", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Azan3" -> {
                try {
                    resources.getIdentifier("azan3", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Azan4" -> {
                try {
                    resources.getIdentifier("azan4", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Azan5" -> {
                try {
                    resources.getIdentifier("azan15", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Azanmakki" -> {
                try {
                    resources.getIdentifier("azanmakki", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Muftisameed" -> {
                try {
                    resources.getIdentifier("muftisameed", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            "Badapada" -> {
                try {
                    resources.getIdentifier("badapada_azan", "raw", packageName).takeIf { it != 0 } ?: R.raw.azan1
                } catch (e: Exception) {
                    R.raw.azan1
                }
            }
            else -> R.raw.azan1
        }
    }

    private fun stopAzanPreview() {
        previewMediaPlayer?.stop()
        previewMediaPlayer?.release()
        previewMediaPlayer = null
        previewAzanButton.text = "Preview" // Reset button text
    }

    private fun showImamForm() {
        val intent = Intent(this, ImamFormActivity::class.java)
        startActivity(intent)
        // Clear the password field
        imamPasswordField.text?.clear()
    }

    override fun onPause() {
        super.onPause()
        stopAzanPreview()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAzanPreview()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
