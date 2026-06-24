package com.example.maharshtraazan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val firebaseRepo = FirebaseRepository()
    
    // LiveData for UI state
    private val _isImamMode = MutableLiveData<Boolean>()
    val isImamMode: LiveData<Boolean> = _isImamMode
    
    private val _prayerTimes = MutableLiveData<PrayerTimes>()
    val prayerTimes: LiveData<PrayerTimes> = _prayerTimes
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    init {
        loadPrayerTimes()
    }

    fun setImamMode(isImamMode: Boolean) {
        _isImamMode.value = isImamMode
    }

    private fun loadPrayerTimes() {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val docs = firebaseRepo.fetchPrayerTimesOnce()
                val azanMap = docs.associate { it.name.lowercase() to it.prayer_time }
                val iqamahMap = docs.associate { it.name.lowercase() to it.iqamah_time }
                val prayerTimes = PrayerTimes(
                    fajr = azanMap["fajr"] ?: "5:30 AM",
                    dhur = azanMap["dhur"] ?: "12:45 PM",
                    asr = azanMap["asr"] ?: "4:15 PM",
                    maghrib = azanMap["maghrib"] ?: "6:45 PM",
                    isha = azanMap["isha"] ?: "8:30 PM",
                    jumaa = azanMap["jumaa"] ?: "1:15 PM",
                    fajrIqamah = iqamahMap["fajr"].takeIf { !it.isNullOrBlank() } ?: "5:45 AM",
                    dhurIqamah = iqamahMap["dhur"].takeIf { !it.isNullOrBlank() } ?: "1:00 PM",
                    asrIqamah = iqamahMap["asr"].takeIf { !it.isNullOrBlank() } ?: "4:30 PM",
                    maghribIqamah = iqamahMap["maghrib"].takeIf { !it.isNullOrBlank() } ?: "6:50 PM",
                    ishaIqamah = iqamahMap["isha"].takeIf { !it.isNullOrBlank() } ?: "8:45 PM",
                    jumaaIqamah = iqamahMap["jumaa"].takeIf { !it.isNullOrBlank() } ?: "1:30 PM",
                    iqamahDelay = 15
                )

                prayerTimes?.let { times ->
                    _prayerTimes.value = times
                    _isLoading.value = false
                } ?: run {
                    _errorMessage.value = "Failed to load prayer times"
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun savePrayerTimes(prayerTimes: PrayerTimes) {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Try Supabase first, fallback to local storage
                var success = false

                try {

                    firebaseRepo.updateAll(prayerTimes)
                    success = true

                } catch (e: Exception) {
                    e.printStackTrace()
                }

                if (success) {
                    // Force immediate sync after successful save
                    try {
                        // Firestore listeners will deliver updates to all clients automatically
                    } catch (e: Exception) {
                    }

                    _isLoading.value = false
                    _isImamMode.value = false // Exit imam mode after successful save
                } else {
                    _errorMessage.value = "Failed to save prayer times"
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error saving: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun updatePrayerTime(prayer: String, time: String) {
        val currentTimes = _prayerTimes.value ?: return
        val updatedTimes = when (prayer.lowercase()) {
            "fajr" -> currentTimes.copy(fajr = time)
            "dhur" -> currentTimes.copy(dhur = time)
            "asr" -> currentTimes.copy(asr = time)
            "maghrib" -> currentTimes.copy(maghrib = time)
            "isha" -> currentTimes.copy(isha = time)
            "jumaa" -> currentTimes.copy(jumaa = time)
            else -> currentTimes
        }
        _prayerTimes.value = updatedTimes
    }
    
    fun updateIqamahDelay(delay: Int) {
        val currentTimes = _prayerTimes.value ?: return
        _prayerTimes.value = currentTimes.copy(iqamahDelay = delay)
    }
}

// PrayerTimes data class is now in PrayerTimes.kt
