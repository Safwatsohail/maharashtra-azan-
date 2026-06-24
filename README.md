<div align="center">

<img src="app/src/main/res/drawable/logomasjid_3.png" alt="Maharashtra Azan Logo" width="120" />

# 🕌 Maharashtra Azan

### Never Miss a Prayer Again

**Accurate prayer times & Azan notifications for Maharashtra, India**

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-brightgreen)](https://developer.android.com/about/versions/nougat)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Stars](https://img.shields.io/github/stars/Safwatsohail/maharashtra-azan-?style=social)](https://github.com/Safwatsohail/maharashtra-azan-)

</div>

---

## 📱 About

**Maharashtra Azan** is a beautifully designed Android app that delivers real-time, accurate Islamic prayer times specifically tailored for Maharashtra, India. Prayer times are managed live by trusted Imams through Firebase, so you always have the correct times — even when they change.

The app plays the full Azan audio at each prayer time, shows a live countdown to the next prayer, displays the Islamic calendar, and supports both English and Urdu.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🕐 **Live Prayer Times** | Real-time times pushed by Imams via Firebase Firestore |
| 📢 **Azan Audio Playback** | Full Azan plays automatically at prayer time (even in background) |
| 🔔 **Smart Notifications** | Reminders before Azan & Iqamah, survives device reboot |
| 🎙️ **8 Azan Voices** | Choose from Azan1–5, Azanmakki, Mufti Sameed, Badapada |
| 🌙 **Dynamic Backgrounds** | Background changes with each prayer segment (Fajr, Dhuhr, Asr, Maghrib, Isha) |
| 📅 **Islamic Calendar** | Live Hijri date displayed on the home screen |
| 🕌 **Iqamah Times** | Separate Iqamah times shown for each prayer |
| 🇵🇰 **Urdu Support** | Full Urdu translation for prayer names & UI |
| 📴 **Offline Fallback** | Default times load instantly if network is unavailable |
| 🔁 **Boot Persistence** | Alarms automatically reschedule after device restart |
| 🛡️ **Battery Optimised** | Uses `SCHEDULE_EXACT_ALARM` & wake locks for reliability |
| 🔐 **Imam Mode** | Password-protected panel for Imams to update prayer times live |

---

## 🖼️ Screenshots

> *(Add screenshots here by dragging images into `docs/screenshots/` and updating paths below)*

| Home Screen | Settings | Imam Panel |
|:-----------:|:--------:|:----------:|
| *Coming soon* | *Coming soon* | *Coming soon* |

---

## 🏗️ Tech Stack

- **Language:** Kotlin
- **UI:** XML Layouts, ConstraintLayout, Material Design 3
- **Architecture:** MVVM (ViewModel + LiveData)
- **Backend:** Firebase Firestore (real-time prayer time sync)
- **Auth:** Firebase Authentication
- **Audio:** Android MediaPlayer + ForegroundService
- **Notifications:** AlarmManager with exact alarms, NotificationCompat
- **Async:** Kotlin Coroutines + Flow
- **Min Android:** 7.0 (API 24)

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog or later
- Android device / emulator running API 24+
- A Firebase project with Firestore enabled

### Setup

1. **Clone the repo**
   ```bash
   git clone https://github.com/Safwatsohail/maharashtra-azan-.git
   cd maharashtra-azan-
   ```

2. **Add Firebase config**  
   Place your `google-services.json` inside `app/` (already present — replace with your own for a fresh project).

3. **Open in Android Studio**  
   File → Open → select the project root.

4. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or press ▶️ Run in Android Studio.

---

## 🔥 Firebase Firestore Structure

Prayer times are stored in Firestore and updated live by the Imam:

```
prayers/
  fajr     → { prayer_time: "5:30 AM", iqamah_time: "5:45 AM" }
  dhur     → { prayer_time: "12:45 PM", iqamah_time: "1:00 PM" }
  asr      → { prayer_time: "4:15 PM", iqamah_time: "4:30 PM" }
  maghrib  → { prayer_time: "7:15 PM", iqamah_time: "7:25 PM" }
  isha     → { prayer_time: "8:30 PM", iqamah_time: "8:45 PM" }
  jumaa    → { prayer_time: "1:15 PM", iqamah_time: "1:30 PM" }
```

Any change by the Imam is reflected in the app instantly via real-time listeners.

---

## 📂 Project Structure

```
app/src/main/java/com/example/maharshtraazan/
├── MainActivity.kt                  # Home screen, prayer times display
├── SplashActivity.kt                # Launch screen
├── SettingsActivity.kt              # User preferences & Imam login
├── ImamFormActivity.kt              # Imam prayer time management panel
├── AzanForegroundService.kt         # Background Azan audio playback
├── PrayerAlarmReceiver.kt           # BroadcastReceiver for scheduled alarms
├── PrayerNotificationScheduler.kt   # Schedules all prayer alarms
├── RebootReceiver.kt                # Reschedules alarms after device reboot
├── NotificationHelper.kt            # Notification builder & manager
├── FirebaseRepository.kt            # Firestore data layer
├── PrayerTimes.kt                   # Data model
├── IslamicCalendarHelper.kt         # Hijri date calculation
├── UrduTranslationHelper.kt         # English ↔ Urdu translation
├── TimeCalculationHelper.kt         # Prayer time arithmetic
└── SettingsViewModel.kt             # MVVM ViewModel for settings
```

---

## 🎙️ Available Azan Voices

| # | Voice | Description |
|---|-------|-------------|
| 1 | Azan1 | Classic recitation |
| 2 | Azan2 | Traditional style |
| 3 | Azan3 | Melodic call |
| 4 | Azan4 | Standard recitation |
| 5 | Azan5 | Soft tone |
| 6 | Azanmakki | Makkah style |
| 7 | Mufti Sameed | Scholar recitation |
| 8 | Badapada | Regional style |

---

## 🔔 Notification Permissions

The app requests the following permissions for reliable prayer alerts:

| Permission | Purpose |
|---|---|
| `POST_NOTIFICATIONS` | Show Azan & Iqamah notifications |
| `SCHEDULE_EXACT_ALARM` | Precise alarm scheduling |
| `FOREGROUND_SERVICE` | Background Azan audio playback |
| `RECEIVE_BOOT_COMPLETED` | Reschedule alarms after reboot |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Prevent system from killing alarms |
| `WAKE_LOCK` | Wake device for Azan at prayer time |

---

## 🤝 Contributing

Contributions are welcome! Whether it's a bug fix, new Azan voice, or UI improvement:

1. Fork the repository
2. Create a branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

## 🙏 Acknowledgements

- The Muslim community of Maharashtra
- Firebase for real-time backend infrastructure
- All Imams and contributors who keep prayer times accurate

---

<div align="center">

**Made with ❤️ for the Muslim community of Maharashtra**

⭐ Star this repo if you find it useful — it helps others discover it!

</div>
