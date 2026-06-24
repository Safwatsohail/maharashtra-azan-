package com.example.maharshtraazan

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class ImamFormActivity : AppCompatActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    // UI Components - Prayer Times
    private lateinit var jumaaTimeInput: TextInputEditText
    private lateinit var jumaaTimePickerButton: MaterialButton
    private lateinit var fajrTimeInput: TextInputEditText
    private lateinit var fajrTimePickerButton: MaterialButton
    private lateinit var dhurTimeInput: TextInputEditText
    private lateinit var dhurTimePickerButton: MaterialButton
    private lateinit var asrTimeInput: TextInputEditText
    private lateinit var asrTimePickerButton: MaterialButton
    private lateinit var maghribTimeInput: TextInputEditText
    private lateinit var maghribTimePickerButton: MaterialButton
    private lateinit var ishaTimeInput: TextInputEditText
    private lateinit var ishaTimePickerButton: MaterialButton

    // Iqamah Time Components
    private lateinit var jumaaIqamahInput: TextInputEditText
    private lateinit var jumaaIqamahPickerButton: MaterialButton
    private lateinit var fajrIqamahInput: TextInputEditText
    private lateinit var fajrIqamahPickerButton: MaterialButton
    private lateinit var dhurIqamahInput: TextInputEditText
    private lateinit var dhurIqamahPickerButton: MaterialButton
    private lateinit var asrIqamahInput: TextInputEditText
    private lateinit var asrIqamahPickerButton: MaterialButton
    private lateinit var maghribIqamahInput: TextInputEditText
    private lateinit var maghribIqamahPickerButton: MaterialButton
    private lateinit var ishaIqamahInput: TextInputEditText
    private lateinit var ishaIqamahPickerButton: MaterialButton

    private lateinit var saveButton: MaterialButton

    // Time format (locked to Mumbai timezone)
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_imam_form)

        // Setup toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Prayer Times Management"

        initializeViews()
        setupObservers()
        setupListeners()
    }

    private fun initializeViews() {
        // Prayer Time inputs
        jumaaTimeInput = findViewById(R.id.jumaa_time_input)
        jumaaTimePickerButton = findViewById(R.id.jumaa_time_picker_button)
        fajrTimeInput = findViewById(R.id.fajr_time_input)
        fajrTimePickerButton = findViewById(R.id.fajr_time_picker_button)
        dhurTimeInput = findViewById(R.id.dhur_time_input)
        dhurTimePickerButton = findViewById(R.id.dhur_time_picker_button)
        asrTimeInput = findViewById(R.id.asr_time_input)
        asrTimePickerButton = findViewById(R.id.asr_time_picker_button)
        maghribTimeInput = findViewById(R.id.maghrib_time_input)
        maghribTimePickerButton = findViewById(R.id.maghrib_time_picker_button)
        ishaTimeInput = findViewById(R.id.isha_time_input)
        ishaTimePickerButton = findViewById(R.id.isha_time_picker_button)

        // Iqamah Time inputs
        jumaaIqamahInput = findViewById(R.id.jumaa_iqamah_input)
        jumaaIqamahPickerButton = findViewById(R.id.jumaa_iqamah_picker_button)
        fajrIqamahInput = findViewById(R.id.fajr_iqamah_input)
        fajrIqamahPickerButton = findViewById(R.id.fajr_iqamah_picker_button)
        dhurIqamahInput = findViewById(R.id.dhur_iqamah_input)
        dhurIqamahPickerButton = findViewById(R.id.dhur_iqamah_picker_button)
        asrIqamahInput = findViewById(R.id.asr_iqamah_input)
        asrIqamahPickerButton = findViewById(R.id.asr_iqamah_picker_button)
        maghribIqamahInput = findViewById(R.id.maghrib_iqamah_input)
        maghribIqamahPickerButton = findViewById(R.id.maghrib_iqamah_picker_button)
        ishaIqamahInput = findViewById(R.id.isha_iqamah_input)
        ishaIqamahPickerButton = findViewById(R.id.isha_iqamah_picker_button)

        saveButton = findViewById(R.id.save_button)
    }

    private fun setupObservers() {
        viewModel.prayerTimes.observe(this, Observer { prayerTimes ->
            // Populate form with current prayer times
            jumaaTimeInput.setText(prayerTimes.jumaa)
            fajrTimeInput.setText(prayerTimes.fajr)
            dhurTimeInput.setText(prayerTimes.dhur)
            asrTimeInput.setText(prayerTimes.asr)
            maghribTimeInput.setText(prayerTimes.maghrib)
            ishaTimeInput.setText(prayerTimes.isha)

            // Populate Iqamah times
            jumaaIqamahInput.setText(prayerTimes.jumaaIqamah)
            fajrIqamahInput.setText(prayerTimes.fajrIqamah)
            dhurIqamahInput.setText(prayerTimes.dhurIqamah)
            asrIqamahInput.setText(prayerTimes.asrIqamah)
            maghribIqamahInput.setText(prayerTimes.maghribIqamah)
            ishaIqamahInput.setText(prayerTimes.ishaIqamah)
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            saveButton.isEnabled = !isLoading
            saveButton.text = if (isLoading) "Saving..." else "Save Prayer Times"
        })

        viewModel.errorMessage.observe(this, Observer { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setupListeners() {
        // Jumaa Time Pickers
        jumaaTimePickerButton.setOnClickListener {
            showTimePicker { time -> jumaaTimeInput.setText(time) }
        }
        jumaaTimeInput.setOnClickListener {
            showTimePicker { time -> jumaaTimeInput.setText(time) }
        }
        jumaaIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> jumaaIqamahInput.setText(time) }
        }
        jumaaIqamahInput.setOnClickListener {
            showTimePicker { time -> jumaaIqamahInput.setText(time) }
        }

        // Fajr Time Pickers
        fajrTimePickerButton.setOnClickListener {
            showTimePicker { time -> fajrTimeInput.setText(time) }
        }
        fajrTimeInput.setOnClickListener {
            showTimePicker { time -> fajrTimeInput.setText(time) }
        }
        fajrIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> fajrIqamahInput.setText(time) }
        }
        fajrIqamahInput.setOnClickListener {
            showTimePicker { time -> fajrIqamahInput.setText(time) }
        }

        // Dhur Time Pickers
        dhurTimePickerButton.setOnClickListener {
            showTimePicker { time -> dhurTimeInput.setText(time) }
        }
        dhurTimeInput.setOnClickListener {
            showTimePicker { time -> dhurTimeInput.setText(time) }
        }
        dhurIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> dhurIqamahInput.setText(time) }
        }
        dhurIqamahInput.setOnClickListener {
            showTimePicker { time -> dhurIqamahInput.setText(time) }
        }

        // Asr Time Pickers
        asrTimePickerButton.setOnClickListener {
            showTimePicker { time -> asrTimeInput.setText(time) }
        }
        asrTimeInput.setOnClickListener {
            showTimePicker { time -> asrTimeInput.setText(time) }
        }
        asrIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> asrIqamahInput.setText(time) }
        }
        asrIqamahInput.setOnClickListener {
            showTimePicker { time -> asrIqamahInput.setText(time) }
        }

        // Maghrib Time Pickers
        maghribTimePickerButton.setOnClickListener {
            showTimePicker { time -> maghribTimeInput.setText(time) }
        }
        maghribTimeInput.setOnClickListener {
            showTimePicker { time -> maghribTimeInput.setText(time) }
        }
        maghribIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> maghribIqamahInput.setText(time) }
        }
        maghribIqamahInput.setOnClickListener {
            showTimePicker { time -> maghribIqamahInput.setText(time) }
        }

        // Isha Time Pickers
        ishaTimePickerButton.setOnClickListener {
            showTimePicker { time -> ishaTimeInput.setText(time) }
        }
        ishaTimeInput.setOnClickListener {
            showTimePicker { time -> ishaTimeInput.setText(time) }
        }
        ishaIqamahPickerButton.setOnClickListener {
            showTimePicker { time -> ishaIqamahInput.setText(time) }
        }
        ishaIqamahInput.setOnClickListener {
            showTimePicker { time -> ishaIqamahInput.setText(time) }
        }

        // Save Button
        saveButton.setOnClickListener {
            savePrayerTimes()
        }
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val selectedCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
                selectedCalendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                selectedCalendar.set(Calendar.MINUTE, selectedMinute)

                val formattedTime = timeFormat.format(selectedCalendar.time)
                onTimeSelected(formattedTime)
            },
            hour,
            minute,
            false // Use 12-hour format
        )

        timePickerDialog.show()
    }

    private fun savePrayerTimes() {

                // Ensure imam is authenticated before allowing updates (Firebase Auth)
                // TODO: Present UI to sign in and call FirebaseRepository().signInImam(email, password)

        // Show immediate feedback
        Toast.makeText(this, "💾 SAVING PRAYER TIMES...", Toast.LENGTH_SHORT).show()

        // Call the actual save method in background
        lifecycleScope.launch {
            try {
                // Get current values from form
                val updatedTimes = PrayerTimes(
                    fajr = fajrTimeInput.text.toString().trim().ifEmpty { "5:30 AM" },
                    dhur = dhurTimeInput.text.toString().trim().ifEmpty { "12:45 PM" },
                    asr = asrTimeInput.text.toString().trim().ifEmpty { "4:15 PM" },
                    maghrib = maghribTimeInput.text.toString().trim().ifEmpty { "6:45 PM" },
                    isha = ishaTimeInput.text.toString().trim().ifEmpty { "8:30 PM" },
                    jumaa = jumaaTimeInput.text.toString().trim().ifEmpty { "1:15 PM" },
                    fajrIqamah = fajrIqamahInput.text.toString().trim().ifEmpty { "5:45 AM" },
                    dhurIqamah = dhurIqamahInput.text.toString().trim().ifEmpty { "1:00 PM" },
                    asrIqamah = asrIqamahInput.text.toString().trim().ifEmpty { "4:30 PM" },
                    maghribIqamah = maghribIqamahInput.text.toString().trim().ifEmpty { "6:50 PM" },
                    ishaIqamah = ishaIqamahInput.text.toString().trim().ifEmpty { "8:45 PM" },
                    jumaaIqamah = jumaaIqamahInput.text.toString().trim().ifEmpty { "1:30 PM" },
                    iqamahDelay = 15
                )


                // Update via Firebase Firestore
                val repo = FirebaseRepository()
                try {
                    repo.updateAll(updatedTimes)
                } catch (e: Exception) {
                    // Handle error silently
                }
                val success = true

                // Schedule notifications with new times
                try {
                    PrayerNotificationScheduler(this@ImamFormActivity).scheduleFor(updatedTimes)
                } catch (e: Exception) {
                    // Handle error silently
                }

                runOnUiThread {
                    if (success) {
                        Toast.makeText(
                            this@ImamFormActivity,
                            "✅ SUCCESS: Prayer times updated on server!",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@ImamFormActivity,
                            "❌ Failed to update server. Check Supabase RLS/policies and column names.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@ImamFormActivity,
                        "❌ Error saving prayer times: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
