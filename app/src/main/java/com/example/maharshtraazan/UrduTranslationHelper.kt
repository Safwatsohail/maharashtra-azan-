package com.example.maharshtraazan

object UrduTranslationHelper {
    
    // Prayer names in English and Urdu
    val prayerNames = mapOf(
        "Fajr" to "فجر",
        "Dhur" to "ظہر", 
        "Asr" to "عصر",
        "Maghrib" to "مغرب",
        "Isha" to "عشاء",
        "Jumaa" to "جمعہ"
    )
    
    // Settings screen translations
    val settingsTranslations = mapOf(
        "Settings" to "ترتیبات",
        "Urdu Translation" to "اردو ترجمہ",
        "Show prayer names in Urdu" to "نماز کے نام اردو میں دکھائیں",
        "Azan Volume" to "اذان کی آواز",
        "Adjust the volume for Azan playback" to "اذان کی آواز کا حجم ایڈجسٹ کریں",
        "Azan Voice" to "اذان کی آواز",
        "Select your preferred Azan voice" to "اپنی پسندیدہ اذان کی آواز منتخب کریں",
        // New controls card labels
        "Azan Notifications" to "اذان کی اطلاعات",
        "Show notifications at Azan time and reminders" to "اذان کے وقت اور یاد دہانیوں پر اطلاعات دکھائیں",
        "Iqamah Notifications" to "اقامت کی اطلاعات",
        "Show notifications at Iqamah time and reminders" to "اقامت کے وقت اور یاد دہانیوں پر اطلاعات دکھائیں",
        "Play Azan" to "اذان چلائیں",
        "Play Azan audio at prayer time" to "نماز کے وقت اذان کی آواز چلائیں",
        "For Imams:" to "اماموں کے لیے:",
        "Enter password to access prayer time management" to "نماز کے اوقات کے انتظام کے لیے پاس ورڈ داخل کریں",
        "Password" to "پاس ورڈ",
        "Submit" to "جمع کریں"
    )
    
    // Imam form translations
    val imamFormTranslations = mapOf(
        "Prayer Times Management" to "نماز کے اوقات کا انتظام",
        "Jumaa Time" to "جمعہ کا وقت",
        "Iqamah Delay (minutes)" to "اقامت کی تاخیر (منٹ)",
        "Daily Prayer Times" to "روزانہ نماز کے اوقات",
        "Time" to "وقت",
        "Pick Time" to "وقت منتخب کریں",
        "Pick" to "منتخب کریں",
        "Minutes" to "منٹ",
        "Save Prayer Times" to "نماز کے اوقات محفوظ کریں",
        "Saving..." to "محفوظ کر رہے ہیں...",
        "Iqamah Time" to "اقامت کا وقت"
    )
    
    // Status messages
    val statusMessages = mapOf(
        "Urdu translation enabled" to "اردو ترجمہ فعال",
        "Urdu translation disabled" to "اردو ترجمہ غیر فعال",
        "Imam mode activated" to "امام موڈ فعال",
        "Incorrect password" to "غلط پاس ورڈ",
        "Prayer times updated successfully!" to "نماز کے اوقات کامیابی سے اپ ڈیٹ ہو گئے!",
        "Please fill in all required fields" to "تمام ضروری فیلڈز بھریں",
        "Error saving prayer times" to "نماز کے اوقات محفوظ کرنے میں خرابی"
    )

    // Notification messages
    val notificationMessages = mapOf(
        "Azan Reminder" to "اذان کی یاد دہانی",
        "Iqamah Reminder" to "اقامت کی یاد دہانی",
        "Now" to "اب",
        "later" to "بعد",
        "in" to "میں"
    )
    
    // Next prayer text
    val nextPrayerText = mapOf(
        "Next Prayer" to "اگلی نماز",
        "Current Prayer" to "موجودہ نماز",
        "Azan is playing..." to "اذان چل رہی ہے...",
        "in" to "میں",
        "Iqamah at" to "اقامت وقت",
        "Islamic Calendar" to "اسلامی کیلنڈر"
    )
    
    fun getTranslation(text: String, isUrdu: Boolean): String {
        if (!isUrdu) return text
        
        return settingsTranslations[text]
            ?: imamFormTranslations[text]
            ?: statusMessages[text]
            ?: nextPrayerText[text]
            ?: notificationMessages[text]
            ?: prayerNames[text]
            ?: text
    }
    
    fun getPrayerName(englishName: String, isUrdu: Boolean): String {
        return if (isUrdu) prayerNames[englishName] ?: englishName else englishName
    }
}
