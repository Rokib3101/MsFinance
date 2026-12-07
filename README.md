# MS Finance 📊💵

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

**MS Finance** is a feature-rich, modern Android application designed to help you take absolute control of your personal finances, budgeting, and everyday shopping calculations. Built entirely with **Jetpack Compose** and **Material 3**, MS Finance offers a sleek, fast, and privacy-focused experience with 100% offline data persistence using Room.

---

## 🌟 Key Features

### 💰 1. Personal Finance & Budgeting
- **Income & Expense Tracking:** Log and categorize daily transactions with ease.
- **Wallet Management:** Keep track of multiple accounts and wallets (Cash, Bank, Mobile Financial Services).
- **Interactive Visualizations:** Analyze spending habits with dynamic expense pie charts and monthly financial summaries.
- **Smart Insights:** Receive automated financial insights based on your spending patterns.
- **Category Management:** Customize income and expense categories to fit your lifestyle.
- **Trash & Recovery:** Accidental deletions? Easily restore deleted records from trash management.

### 💵 2. Cash Counter
- Quickly count physical cash notes and coins across all standard currency denominations.
- Get instant totals and breakdown summaries for cash drawer reconciliation.

### ⚖️ 3. Unit Price Comparator
- Compare unit prices of different product brands, weights, and volumes.
- Make smart, economical purchasing decisions while grocery shopping.

### 🛒 4. Shopping List & Market Management
- Plan and organize your market trips with dedicated shopping lists.
- Manage market details, store locations, and checklist items seamlessly.

### 💎 5. Asset Management
- Track your personal assets and net worth.
- Built-in asset calculators and valuation summaries.

### 🔒 6. Security & Privacy
- **App Lock Guard:** Secure your financial data with biometric authentication or secure PIN code protection.
- **Backup & Restore:** Safeguard your data with robust local export/import backup functionality.
- **100% Private:** All your financial data stays securely on your device.

### 🇧🇩 7. Utilities & Localization
- **Bangla Number & Currency Formatting:** Seamless support for regional numerical formatting.
- **Math Evaluator:** Built-in calculation engine for quick math inside input fields.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design guidelines.
- **Architecture:** MVVM (Model-View-ViewModel) architecture pattern with unidirectional data flow.
- **Database:** [Room Database](https://developer.android.com/training/data-storage/room) for reliable offline local persistence.
- **Concurrency:** Kotlin Coroutines & Flow for reactive, non-blocking asynchronous operations.
- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`) targeting Android SDK 37.

---

## 🚀 Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Rokib3101/MsFinance.git
   ```
2. **Open in Android Studio:**
   Open Android Studio, select **Open**, and choose the cloned `MsFinance` directory.
3. **Build & Run:**
   Sync Gradle dependencies and run the app on an Android emulator or physical device (Min SDK 25, Target/Compile SDK 37).
   Release builds are signed only when `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` are configured as Gradle properties (for example, in your user-level `~/.gradle/gradle.properties`). Keep your keystore and signing credentials out of the repository.

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

---

## 👤 Author

**Rokib**
- GitHub: [@rokib3101](https://github.com/rokib3101)
