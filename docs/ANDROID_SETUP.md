# BizAuto360 — Android Companion Application Setup

The Android Companion App transforms staff smartphones into cloud-connected telephony endpoints, enabling automated call tracking and instant follow-ups.

---

## 1. Prerequisites & Environment
- **Android Studio**: Hedgehog (2023.1.1) or newer.
- **JDK**: Java 17+.
- **Android SDK**: Minimum SDK 26 (Android 8.0 Oreo), Target SDK 34 (Android 14).
- **Physical Device**: Required to test real telephony broadcast events (`android.intent.action.PHONE_STATE`).

---

## 2. Project Structure

```
android/
├── build.gradle
├── settings.gradle
└── app/
    ├── build.gradle
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/bizauto360/companion/
        │   ├── MainActivity.java       # User configuration UI
        │   ├── CallReceiver.java       # BroadcastReceiver for phone state
        │   ├── CallSyncService.java    # Foreground service for persistent sync
        │   ├── RetrofitClient.java     # HTTP client configuration
        │   ├── ApiService.java         # API interface definitions
        │   └── CallLogRequest.java     # Call event payload DTO
        └── res/
            ├── layout/activity_main.xml
            └── values/
                ├── colors.xml
                ├── strings.xml
                └── themes.xml
```

---

## 3. Build & Installation Steps

1. Open Android Studio and select **Open Project** > Select the `android/` directory.
2. Allow Gradle to sync dependencies (Retrofit 2, OkHttp 3, Material Components).
3. Connect a physical Android smartphone via USB debugging or install on an emulator with simulated calling.
4. Click **Run 'app'** (`Shift + F10`).

---

## 4. Connecting to the Backend

1. Register the device in the BizAuto360 Web Dashboard under **Devices** > **Register New Device**.
2. Copy the generated **Device API Key** (e.g. `dkey_wh_98a72b163e9f0`).
3. Open the Android Companion App:
   - **Backend Base URL**:
     - Android Emulator: `http://10.0.2.2:8080`
     - Physical Device on local Wi-Fi: `http://192.168.x.x:8080`
     - Production: `https://api.yourdomain.com`
   - **Device API Key**: Paste the generated key.
4. Tap **Save & Connect**.
5. Grant the runtime telephony permissions (`READ_PHONE_STATE`, `READ_CALL_LOG`).
6. The app is now active! Any incoming, outgoing, or missed call will automatically sync to your dashboard.
