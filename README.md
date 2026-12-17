# SplitEase — Expense & Budget Splitter 💸

**SplitEase** is a modern, offline-first Android application designed to help users log daily expenses by category, track monthly spending against budget limits with visual warnings, analyze spending breakdown via custom Canvas donut charts, and seamlessly split shared bills among friends (equal and custom splits).

Built with **100% Kotlin**, **Jetpack Compose (Material 3)**, **Room Database (KSP)**, and **MVVM Architecture**.

---

## 📱 Features

- 📝 **Daily Expense Tracker**: Log expenses by title, amount, and category (Food, Transport, Bills, Shopping, Entertainment, Other).
- ✏️ **Edit & Undo Delete**: Modify expense details on the fly or delete items with an instant **Snackbar Undo** action.
- 🍕 **Bill Splitter**:
  - **Equal Split**: Calculate per-person shares for $N$ people and save your individual share directly to expense history.
  - **Custom Split**: Assign specific custom amounts per friend with real-time balance and over-assignment indicators.
- 📊 **Spending Breakdown Chart**: Custom Compose `Canvas` donut chart animating total expenses by category alongside percentage breakdowns.
- ⚠️ **Monthly Limit & Budget Warnings**: Set your monthly spending limit; receive visual warnings when approaching (80%+) or exceeding (100%+) your monthly threshold.
- 💱 **Offline Currency Selector**: Support for USD ($), EUR (€), GBP (£), JPY (¥), INR (₹), CAD (CA$), and AUD (A$) with fixed offline conversion rates.
- 💾 **100% Offline Data Persistence**: Powered by Room Database for fast, secure local storage without requiring external backends or cloud logins.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 2.1.10
- **UI Framework**: Jetpack Compose with Material 3 Design System & Dynamic Color Support
- **Architecture**: Model-View-ViewModel (MVVM) + Repository Pattern + StateFlow
- **Database**: Room 2.8.5 with Kotlin Symbol Processing (KSP)
- **Navigation**: Jetpack Navigation Compose
- **Async & Reactive**: Kotlin Coroutines & `StateFlow`
- **Testing**: JUnit 4 & `kotlinx-coroutines-test`

---

## 🖼️ Screenshots

| Expenses & Budget | Bill Splitter | Analytics Breakdown |
|:---:|:---:|:---:|
| *(Add screenshot here)* | *(Add screenshot here)* | *(Add screenshot here)* |

---

## 🚀 Getting Started & Setup

### Prerequisites
- Android Studio Ladybug (2024.2) or newer
- JDK 11 or higher
- Android SDK 26 (Android 8.0 Oreo) minimum

### Building & Running
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/SplitEase.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle project files.
4. Run the app on an Android Emulator or connected physical device running Android 8.0+ (API 26+).

### Running Unit Tests
Execute the unit test suite via Gradle:
```bash
./gradlew testDebugUnitTest
```

---

## 🔮 Future Improvements

- 📅 **Date Range Filtering**: Filter spending breakdown by weekly, monthly, or custom date ranges.
- 📤 **CSV / PDF Export**: Export transaction history for personal auditing.
- 🏷️ **Custom Categories & Tags**: Create custom user categories with personalized icons and colors.
- 🔔 **Push Notifications**: Receive local daily reminder notifications to log expenses.

---

## 📄 License

```text
Copyright 2026 SplitEase

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```
