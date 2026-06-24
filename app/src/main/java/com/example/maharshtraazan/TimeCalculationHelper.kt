package com.example.maharshtraazan

import java.text.SimpleDateFormat
import java.util.*

object TimeCalculationHelper {
    
    private val timeFormat12h = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val timeFormat24h = SimpleDateFormat("HH:mm", Locale.getDefault())

    init {
        // Force all formatters to Mumbai timezone
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        timeFormat12h.timeZone = tz
        timeFormat24h.timeZone = tz
    }
    
    /**
     * Calculate the difference in minutes between Azan time and Iqamah time
     */
    fun calculateIqamahDelay(azanTime: String, iqamahTime: String): Int {
        return try {

            val azanMinutes = parseTimeToMinutes(azanTime)
            val iqamahMinutes = parseTimeToMinutes(iqamahTime)


            var difference = iqamahMinutes - azanMinutes

            // Handle case where Iqamah is next day (shouldn't happen normally)
            if (difference < 0) {
                difference += 24 * 60 // Add 24 hours in minutes
            }

            difference
        } catch (e: Exception) {
            15 // Default to 15 minutes if parsing fails
        }
    }

    /**
     * Parse time string directly to minutes from midnight
     */
    private fun parseTimeToMinutes(timeString: String): Int {
        return try {
            val cleanTime = timeString.trim()

            // Handle 12-hour format (e.g., "11:39 AM", "11:45 AM")
            if (cleanTime.contains("AM", ignoreCase = true) || cleanTime.contains("PM", ignoreCase = true)) {
                val isAM = cleanTime.contains("AM", ignoreCase = true)
                val timePart = cleanTime.replace("AM", "", ignoreCase = true)
                    .replace("PM", "", ignoreCase = true).trim()

                val parts = timePart.split(":")
                if (parts.size != 2) throw IllegalArgumentException("Invalid time format: $cleanTime")

                val hour = parts[0].toInt()
                val minute = parts[1].toInt()

                val adjustedHour = when {
                    isAM && hour == 12 -> 0 // 12 AM = 0 hours (midnight)
                    !isAM && hour != 12 -> hour + 12 // PM hours except 12 PM
                    else -> hour
                }

                val result = adjustedHour * 60 + minute
                result
            } else {
                // Handle 24-hour format (e.g., "11:39", "23:45")
                val parts = cleanTime.split(":")
                if (parts.size != 2) throw IllegalArgumentException("Invalid time format: $cleanTime")

                val hour = parts[0].toInt()
                val minute = parts[1].toInt()

                if (hour < 0 || hour > 23) throw IllegalArgumentException("Invalid hour: $hour")
                if (minute < 0 || minute > 59) throw IllegalArgumentException("Invalid minute: $minute")

                val result = hour * 60 + minute
                result
            }
        } catch (e: Exception) {
            throw e // Re-throw to be caught by parent method
        }
    }
    
    /**
     * Parse time string (12h or 24h format) to Calendar
     */
    private fun parseTimeToCalendar(timeString: String): Calendar {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        
        return try {
            // Try 12-hour format first
            val date = timeFormat12h.parse(timeString)
            if (date != null) {
                calendar.time = date
                calendar
            } else {
                // Try 24-hour format
                val date24h = timeFormat24h.parse(timeString)
                calendar.time = date24h ?: Date()
                calendar
            }
        } catch (e: Exception) {
            // Return current time if parsing fails
            calendar
        }
    }
    
    /**
     * Get time in minutes from midnight for a given time string
     */
    fun getTimeInMinutes(timeString: String): Int {
        return try {
            val calendar = parseTimeToCalendar(timeString)
            calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Check if current time is within X minutes before the target time
     */
    fun isTimeForNotification(targetTime: String, minutesBefore: Int): Boolean {
        return try {
            val currentTime = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
            val currentMinutes = currentTime.get(Calendar.HOUR_OF_DAY) * 60 + currentTime.get(Calendar.MINUTE)
            
            val targetMinutes = getTimeInMinutes(targetTime)
            val notificationTime = targetMinutes - minutesBefore
            
            // Handle case where notification time is previous day
            val adjustedNotificationTime = if (notificationTime < 0) {
                notificationTime + 24 * 60
            } else {
                notificationTime
            }
            
            currentMinutes == adjustedNotificationTime
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Format minutes into readable time difference
     */
    fun formatTimeDifference(minutes: Int): String {
        return when {
            minutes < 60 -> "$minutes mins"
            minutes == 60 -> "1 hour"
            minutes < 120 -> "1 hour ${minutes - 60} mins"
            else -> {
                val hours = minutes / 60
                val remainingMinutes = minutes % 60
                if (remainingMinutes == 0) {
                    "$hours hours"
                } else {
                    "$hours hours $remainingMinutes mins"
                }
            }
        }
    }
    
    /**
     * Get time remaining until target time
     */
    fun getTimeRemaining(targetTime: String): String {
        return try {
            val currentTime = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
            val currentMinutes = currentTime.get(Calendar.HOUR_OF_DAY) * 60 + currentTime.get(Calendar.MINUTE)
            
            val targetMinutes = getTimeInMinutes(targetTime)
            
            val difference = if (targetMinutes > currentMinutes) {
                targetMinutes - currentMinutes
            } else {
                // Next day
                (24 * 60) - currentMinutes + targetMinutes
            }
            
            formatTimeDifference(difference)
        } catch (e: Exception) {
            "Unknown"
        }
    }
}
