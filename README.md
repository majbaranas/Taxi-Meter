# 🚕 Taxi Meter Pro - Premium Digital Taxi Solution

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org/)
[![License](https://img.shields.io/badge/License-MIT-orange.svg)](LICENSE)

**Taxi Meter Pro** is a high-performance, professional-grade Android application designed for modern taxi drivers and transportation services. It provides high-precision real-time tracking, dynamic fare calculation, and a premium user experience with advanced animations and multi-language support.

---

## 🌟 Key Features

### 📡 Real-Time GPS Tracking
- **High-Precision Accuracy**: Utilizes advanced GPS algorithms to track distance and speed with minimal error.
- **Live Map Integration**: Integrated Google Maps with real-time car positioning and smooth camera transitions.
- **Background Persistence**: Reliable tracking continues even when the app is minimized, thanks to dedicated Android Foreground Services.

### 💰 Dynamic Fare Engine
- **Fully Customizable Rates**: Configure Base Fare, Price per Kilometer, and Price per Minute directly from settings.
- **Dual Calculation Mode**: Intelligently handles both distance-based and time-based charging.
- **Live Digital Display**: Premium 7-segment digital font display for the current fare, mimicking high-end physical taxi meters.

### 🎨 Premium UI/UX
- **Smooth Animations**: High-end animations for buttons, transitions, and status updates for a "premium" feel.
- **Adaptive Themes**: Full support for Light Mode, Dark Mode, and System Default.
- **Intuitive Metrics Dashboard**: Real-time display of speed, elapsed time, distance, and total fare in an organized, readable layout.

### 📝 Ride Management & History
- **Detailed Logs**: Automatic saving of every trip including date, time, distance, and total cost.
- **Comprehensive History**: Review previous rides with a clean, scrollable interface.
- **Driver Profiles**: Professional profile management with photo upload and driver identification details.

### 🌍 Localization & Accessibility
- **Multilingual Support**: Available in **English**, **French (Français)**, and **Arabic (العربية)**.
- **Right-to-Left (RTL) Support**: Fully optimized layouts for Arabic language users.

---

## 📸 Screenshots

| Dashboard | Ride History | Settings |
| :---: | :---: | :---: |
| ![Main Screen](./Taxi_Meter_Screen_shots/Screenshot_20260203_124612_Taxi%20Meter.jpg) | ![History](./Taxi_Meter_Screen_shots/Screenshot_20260203_125038_Taxi%20Meter.jpg) | ![Settings](./Taxi_Meter_Screen_shots/Screenshot_20260203_125027_Taxi%20Meter.jpg) |

---

## 🛠 Technology Stack

- **Language**: Kotlin
- **UI Framework**: Android XML with Material Design 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database/Storage**: SharedPreferences for settings and local history
- **Maps API**: Google Maps SDK for Android
- **Location Services**: Google Play Services Location API
- **Utilities**: 
  - `ZXing` for QR Code generation
  - `EasyPermissions` for streamlined permission handling
  - Custom `Animator` framework for premium UI effects

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 24+
- Google Maps API Key

### Installation
1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/TaxiMeterApp.git
   ```
2. **Setup API Key**
   - Obtain a Google Maps API key from the [Google Cloud Console](https://console.cloud.google.com/).
   - Add your key to `app/src/main/AndroidManifest.xml` or `local.properties`.
3. **Build and Run**
   - Open the project in Android Studio.
   - Sync Gradle.
   - Run on an emulator or physical device.

---

## ⚙️ Configuration

The app is highly flexible. Navigate to **Settings** to:
- Set your local currency rates.
- Change the app language.
- Toggle between Dark and Light themes.
- Update your Driver Profile information.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 📞 Support & Contact

For any inquiries or professional custom versions, please reach out via the GitHub repository issues.

*Developed with ❤️ for the taxi industry.*
