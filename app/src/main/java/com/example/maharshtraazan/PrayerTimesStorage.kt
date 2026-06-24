package com.example.maharshtraazan

import android.content.Context

object PrayerTimesStorage {
    private const val PREFS = "prayer_times_store"

    fun save(context: Context, t: PrayerTimes) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putString("fajr", t.fajr)
            .putString("fajrIqamah", t.fajrIqamah)
            .putString("dhur", t.dhur)
            .putString("dhurIqamah", t.dhurIqamah)
            .putString("asr", t.asr)
            .putString("asrIqamah", t.asrIqamah)
            .putString("maghrib", t.maghrib)
            .putString("maghribIqamah", t.maghribIqamah)
            .putString("isha", t.isha)
            .putString("ishaIqamah", t.ishaIqamah)
            .putString("jumaa", t.jumaa)
            .putString("jumaaIqamah", t.jumaaIqamah)
            .apply()
    }

    fun load(context: Context): PrayerTimes? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val fajr = p.getString("fajr", null) ?: return null
        val fajrIqamah = p.getString("fajrIqamah", null) ?: return null
        val dhur = p.getString("dhur", null) ?: return null
        val dhurIqamah = p.getString("dhurIqamah", null) ?: return null
        val asr = p.getString("asr", null) ?: return null
        val asrIqamah = p.getString("asrIqamah", null) ?: return null
        val maghrib = p.getString("maghrib", null) ?: return null
        val maghribIqamah = p.getString("maghribIqamah", null) ?: return null
        val isha = p.getString("isha", null) ?: return null
        val ishaIqamah = p.getString("ishaIqamah", null) ?: return null
        val jumaa = p.getString("jumaa", null) ?: return null
        val jumaaIqamah = p.getString("jumaaIqamah", null) ?: return null
        return PrayerTimes(
            fajr = fajr,
            fajrIqamah = fajrIqamah,
            dhur = dhur,
            dhurIqamah = dhurIqamah,
            asr = asr,
            asrIqamah = asrIqamah,
            maghrib = maghrib,
            maghribIqamah = maghribIqamah,
            isha = isha,
            ishaIqamah = ishaIqamah,
            jumaa = jumaa,
            jumaaIqamah = jumaaIqamah
        )
    }
}
