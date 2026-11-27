# Smart Parking Management System

A modern Android app (Kotlin + Jetpack Compose + Material 3) for viewing, booking and managing parking slots in a Smart City theme.

> **Demo notice:** Parking slot data is demo data stored locally. Live sensor-based parking detection is **not** implemented. No server, API key or paid API is used.

## Features
- Splash screen and Home dashboard (total / available / occupied slots, status cards)
- 12 parking slots (green = Available, red = Occupied) with price per hour
- Booking with vehicle number, duration selection and automatic amount calculation
- Occupied slots cannot be booked
- Booking confirmation, My Bookings (cancel / check out), Parking History
- Profile and About Us screens
- All data saved locally (SharedPreferences) and kept after app restart

## Technology Used
Kotlin, Jetpack Compose, Material 3, Gradle (Kotlin DSL), SharedPreferences. Min SDK 24, Target SDK 34.

## Installation
1. Install [Android Studio](https://developer.android.com/studio).
2. Clone this repo: `git clone https://github.com/<your-username>/Smart-Parking-Management-System.git`
3. Open the folder in Android Studio, wait for Gradle sync.
4. Press **Run** (emulator or phone), or use **Build > Build APK(s)**.

APK location after build: `app/build/outputs/apk/debug/app-debug.apk`

Without Android Studio: push to GitHub, open the **Actions** tab, run **Build Debug APK** and download the `SmartParking-debug-apk` artifact.

## Screenshots
Add your screenshots in a `screenshots/` folder and link them here.

## Future Improvements
- Live sensor / IoT based slot detection
- Online backend and user login
- Online payments and QR entry
- Maps and navigation to the parking lot
- Booking reminders (notifications)
