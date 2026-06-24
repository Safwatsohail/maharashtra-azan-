package com.example.maharshtraazan

data class PrayerTimes(
    val fajr: String = "5:30 AM",
    val dhur: String = "12:45 PM", 
    val asr: String = "4:15 PM",
    val maghrib: String = "6:45 PM",
    val isha: String = "8:30 PM",
    val jumaa: String = "1:15 PM",
    val fajrIqamah: String = "5:45 AM",
    val dhurIqamah: String = "1:00 PM",
    val asrIqamah: String = "4:30 PM", 
    val maghribIqamah: String = "6:50 PM",
    val ishaIqamah: String = "8:45 PM",
    val jumaaIqamah: String = "1:30 PM",
    val iqamahDelay: Int = 15
)
