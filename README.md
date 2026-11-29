# Family Vault (Brankas Arsip Keluarga) 🛡️

**Family Vault** is a secure, offline Android application designed to store and manage important family documents (such as ID cards, certificates, passwords, and miscellaneous files) along with a built-in recurring bills and subscription tracker.

---

## 👨‍💻 Creator / Credit
- **Developer / Creator:** [nopalodon](https://github.com/mnopa2020-hash)

---

## 📥 Download & Installation

You can download and install the app directly on your Android device:

1. Go to the [Releases](../../releases) page of this repository.
2. Download the latest **`app-debug.apk`** (or `app-release.apk`) file.
3. Open the downloaded APK on your Android phone and tap **Install** (if Google Play Protect prompts a warning, tap *More details* -> *Install anyway*).
4. **Default PIN:** `1234` (You can change it anytime inside the app).

---

## 🌟 Key Features

1. **🔐 Secure App Lock (PIN & Biometric)**
   - Protected on startup with a 4-digit PIN (Default: `1234`) and native device **Fingerprint / Biometric authentication**.
   - Easily change your vault PIN anytime inside the app.

2. **📂 100% Offline & Local Storage**
   - All data and document attachments are stored securely and locally on your device (`Offline Vault • Local on Device`). No cloud sync required for maximum privacy.

3. **👥 Family Members Management**
   - Organize documents by family members with custom initial avatar badges.
   - Filter documents instantly per family member.

4. **📑 Clean Document Categories**
   - **Identity:** ID cards, driving licenses, passports, family cards.
   - **Certificates (Sijil):** Diplomas, academic transcripts, certificates.
   - **PW (Passwords):** Secure credentials, PINs, accounts.
   - **Others:** Miscellaneous documents.

5. **💳 Bills & Subscriptions Tracker**
   - Track monthly and yearly recurring payments (Wi-Fi, Netflix, Insurance, etc.).
   - Interactive checklist: Mark bills as paid with a single tap, automatically updating your monthly total and highlighting upcoming due dates.

6. **📊 Vault Status & Expiry Alerts**
   - Real-time Donut chart monitoring vault health.
   - Status indicators for Active & Safe, Expiring Soon (<30 days), and Expired documents.

7. **🌙 Dark & Light Mode**
   - Smooth light and dark theme toggle supporting modern Material 3 design.

---

## 📱 Tech Stack
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose & Material 3
- **Architecture:** MVVM (Model-View-ViewModel) + StateFlow
- **Security:** AndroidX BiometricPrompt
- **Image Loading:** Coil Compose
