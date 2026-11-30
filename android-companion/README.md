# BizAuto360 Android Companion Application 📱

The **BizAuto360 Companion** turns any Android smartphone into an automated cloud telephony node. It listens for incoming, outgoing, and missed calls in the background, extracts caller details, and immediately synchronizes with BizAuto360 to trigger CONNECTit-style after-call WhatsApp & SMS messages.

---

## 🌟 Key Capabilities
- **Zero Manual Effort**: Runs silently in the background 24/7 with a persistent foreground service.
- **Instant Call Detection**: Captures caller number, name from contacts, duration, and call type (`MISSED`, `INCOMING`, `OUTGOING`).
- **Post-Call Automation**: Immediately dispatches the tenant's configured WhatsApp/SMS template with digital business card links.
- **Resilient & Battery Optimized**: Survives phone reboots (`RECEIVE_BOOT_COMPLETED`) and handles Doze mode with battery optimization exemption.
- **Offline Queuing**: If cell network or Wi-Fi drops, retries automatically when connection restores.

---

## 🛠 Project Structure
```
android-companion/
├── app/
│   ├── build.gradle                          # Dependencies: OkHttp, Material, AndroidX
│   └── src/main/
│       ├── AndroidManifest.xml               # Telephony & Foreground service permissions
│       ├── java/com/bizauto360/companion/
│       │   ├── MainActivity.java             # Settings UI, live log viewer, test button
│       │   ├── CallReceiver.java             # Intercepts PHONE_STATE broadcasts
│       │   ├── CallSyncService.java          # Reads CallLog & synchronizes via HTTP
│       │   ├── BootReceiver.java             # Auto-starts service on device boot
│       │   ├── ApiClient.java                # High-speed HTTP client with X-Device-Api-Key
│       │   └── AppPreferences.java           # Local storage for keys & event history
│       └── res/                              # Modern dark-mode layouts & drawables
├── build.gradle                              # Root Gradle config
├── gradle.properties                         # Memory & AndroidX flags
└── settings.gradle                           # Module definitions
```

---

## 🚀 How to Build & Install on Your Phone

### Option 1: Open in Android Studio (Recommended)
1. Open **Android Studio** on your computer.
2. Select **File > Open** and choose the `android-companion` folder.
3. Wait for Gradle sync to complete (it will automatically download the Android SDK platform 34 and dependencies).
4. Connect your Android phone via USB (with **USB Debugging** enabled) or start an Android Emulator.
5. Click the green **Run (▶)** button.
6. The app will install and open automatically on your phone!

### Option 2: Build APK via Command Line
Run the standard Gradle assemble command:
```bash
cd android-companion
./gradlew assembleDebug
```
The output APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

Transfer this `.apk` file to your phone via WhatsApp, Google Drive, or USB cable, and tap **Install**.

---

## 📲 Pairing with BizAuto360

1. Go to your **BizAuto360 Web Dashboard** -> **Devices** tab.
2. Click **"Register New Device"** and copy your **Device API Key** (e.g. `dev_abc123...`).
3. Open the **BizAuto360 Companion** app on your phone:
   - **Server URL**: Enter your server address:
     - For testing on the same Wi-Fi: `http://192.168.x.x:8080`
     - For Android Emulator: `http://10.0.2.2:8080`
     - For Live Production: `https://api.bizauto360.com`
   - **Device API Key**: Paste the key copied in Step 2.
4. Tap **"Grant Required Permissions"** and allow:
   - Phone Call state (`READ_PHONE_STATE`)
   - Call logs (`READ_CALL_LOG`)
   - Battery optimization exemption
5. Tap **"Save & Test Cloud Connection"**. You will see:
   `STATUS: ACTIVE & SYNCING` (in green).
6. Tap **"⚡ Send Test Missed Call Event"** to see your first automatic WhatsApp message triggered instantly!
