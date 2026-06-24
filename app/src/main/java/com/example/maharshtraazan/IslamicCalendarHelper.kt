package com.example.maharshtraazan

import java.util.*

object IslamicCalendarHelper {
    
    // Islamic months in English and Arabic
    private val islamicMonths = arrayOf(
        "Muharram", "Safar", "Rabi' al-awwal", "Rabi' al-thani",
        "Jumada al-awwal", "Jumada al-thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    
    private val islamicMonthsUrdu = arrayOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
        "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدہ", "ذو الحجہ"
    )
    
    // Days of the week in English and Arabic
    private val daysOfWeek = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )
    
    private val daysOfWeekUrdu = arrayOf(
        "اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"
    )
    
    /**
     * Convert Gregorian date to Islamic (Hijri) date
     * This is a simplified conversion - for production use, consider using a proper Islamic calendar library
     */
    fun getIslamicDate(gregorianCalendar: Calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))): IslamicDate {
        // Simplified Islamic calendar calculation
        // Note: This is an approximation. For precise calculations, use proper Islamic calendar libraries
        
        val gregorianYear = gregorianCalendar.get(Calendar.YEAR)
        val gregorianMonth = gregorianCalendar.get(Calendar.MONTH) + 1
        val gregorianDay = gregorianCalendar.get(Calendar.DAY_OF_MONTH)
        
        // Approximate conversion (Islamic calendar started on July 16, 622 CE)
        val islamicEpoch = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        islamicEpoch.set(622, Calendar.JULY, 16)
        
        val daysSinceEpoch = ((gregorianCalendar.timeInMillis - islamicEpoch.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
        
        // Islamic year is approximately 354.37 days
        val islamicYear = (daysSinceEpoch / 354.37).toInt() + 1
        val remainingDays = (daysSinceEpoch % 354.37).toInt()
        
        // Approximate month and day calculation
        val islamicMonth = (remainingDays / 29.5).toInt() + 1
        val islamicDay = (remainingDays % 29.5).toInt() + 1
        
        // Ensure valid ranges
        val finalIslamicMonth = if (islamicMonth > 12) 12 else if (islamicMonth < 1) 1 else islamicMonth
        val finalIslamicDay = if (islamicDay > 30) 30 else if (islamicDay < 1) 1 else islamicDay
        val finalIslamicYear = if (islamicYear < 1) 1445 else islamicYear // Default to current approximate year
        
        val dayOfWeek = gregorianCalendar.get(Calendar.DAY_OF_WEEK) - 1 // 0-based index
        
        return IslamicDate(
            day = finalIslamicDay,
            month = finalIslamicMonth,
            year = finalIslamicYear,
            monthName = islamicMonths[finalIslamicMonth - 1],
            monthNameUrdu = islamicMonthsUrdu[finalIslamicMonth - 1],
            dayOfWeek = daysOfWeek[dayOfWeek],
            dayOfWeekUrdu = daysOfWeekUrdu[dayOfWeek]
        )
    }
    
    /**
     * Get formatted Islamic date string
     */
    fun getFormattedIslamicDate(urduEnabled: Boolean = false): String {
        val islamicDate = getIslamicDate()
        
        return if (urduEnabled) {
            "${islamicDate.day} ${islamicDate.monthNameUrdu} ${islamicDate.year}"
        } else {
            "${islamicDate.day} ${islamicDate.monthName} ${islamicDate.year}"
        }
    }
    
    /**
     * Get day of week string
     */
    fun getIslamicDayOfWeek(urduEnabled: Boolean = false): String {
        val islamicDate = getIslamicDate()
        
        return if (urduEnabled) {
            islamicDate.dayOfWeekUrdu
        } else {
            islamicDate.dayOfWeek
        }
    }
    
    /**
     * Check if today is Friday (Jumaa day)
     */
    fun isJumaaDay(): Boolean {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        return calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    }
}

/**
 * Data class to hold Islamic date information
 */
data class IslamicDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthName: String,
    val monthNameUrdu: String,
    val dayOfWeek: String,
    val dayOfWeekUrdu: String
)
