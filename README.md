# Family Vault (Brankas Arsip Keluarga) 🛡️

**Family Vault** is a secure, offline Android application designed to store and manage important family documents (such as ID cards, certificates, passwords, and miscellaneous files) along with a built-in recurring bills and subscription tracker.

---

## 👨‍💻 Creator / Credit
- **Developer / Creator:** [nopalodon](https://github.com)

---

## 🌟 Key Features

1. **🔐 Secure App Lock (PIN & Biometric)**
   - Protected on startup with a 4-digit PIN (Default: `1234`) and native device **Fingerprint / Biometric authentication**.
   - Easily change your vault PIN anytime inside the app.

2. **📂 100% Offline & Local Storage**
   - All data and document attachments are stored securely and locally on your device (`Brankas Offline • Lokal di Perangkat`). No cloud sync required for maximum privacy.

3. **👥 Family Members Management**
   - Organize documents by family members (e.g., Father, Mother, etc.) with custom initial avatar badges.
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

---

## 🚀 Getting Started & Installation

1. Clone or download this repository.
2. Open the project in **Android Studio**.
3. Build the APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Install `app-debug.apk` on your Android device (minSdk 26+).
