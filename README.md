# Bakul

<p align="center">
  <img src="https://user-images.githubusercontent.com/74137303/214002016-8ac63101-b0fd-4d91-8767-02baff154457.png" alt="Bakul App Preview" width="700" />
</p>

<p align="center">
  <strong>A simple personal finance tracker for Android.</strong><br/>
  Record income and expenses, manage wallets, and review your transaction history in one place.
</p>

<p align="center">
  <a href="https://github.com/mardiansyahgunting1314/Bakul/releases/latest">
    <img src="https://img.shields.io/github/v/release/mardiansyahgunting1314/Bakul?label=release&color=2279D6" alt="Latest Release" />
  </a>
  <a href="https://github.com/mardiansyahgunting1314/Bakul/actions/workflows/android-ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/mardiansyahgunting1314/Bakul/android-ci.yml?branch=main&label=build" alt="Build Status" />
  </a>
  <img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/min%20SDK-23-blue" alt="Min SDK" />
  <img src="https://img.shields.io/badge/license-MIT-green" alt="License" />
</p>

---

## About

**Bakul** is an Android application for simple financial record-keeping. It helps you track money in and money out, manage multiple wallets, and view a clear summary of your transactions.

## Features

- **Transaction tracking** — record income and expense transactions quickly.
- **Wallet management** — create and manage multiple wallets/balances.
- **Reports & history** — review transaction history and spending summaries.
- **User session** — simple sign-in/register flow for a personalized experience.
- **Clean native UI** — built with Android Views and Material components.

## Download

Get the latest installable APK from the **[Releases](https://github.com/mardiansyahgunting1314/Bakul/releases/latest)** page.

> Each release includes a ready-to-install `app-debug.apk` asset.

## Tech Stack

| Category | Details |
|---|---|
| Language | Kotlin |
| Min SDK | 23 (Android 6.0) |
| Target / Compile SDK | 35 |
| Architecture | MVVM (ViewModel + LiveData) |
| Database | Room |
| Async | Kotlin Coroutines |
| UI | Android Views, ViewBinding, Material Components |
| Build | Gradle 8.5, AGP 8.2.2 |

## Project Structure

```text
app/src/main/java/com/arboy/bakul/
├── activity/      # Screens (Splash, Auth, Main, Wallet, Transaction, Report)
├── adapter/       # RecyclerView adapters
├── database/      # Room database, DAO, entities
├── model/         # Domain models
├── pojo/          # POJO/data holders
├── repository/    # Data repositories
├── util/          # Utilities (session, preferences, constants)
└── viewmodel/     # ViewModels
```

## Getting Started

### Prerequisites

- Android Studio (latest stable recommended)
- JDK 17
- Android SDK with API 35 platform installed

### Build & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/mardiansyahgunting1314/Bakul.git
   cd Bakul
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync finish.
4. Run on an emulator or a physical Android device.

### Build APK from CLI

```bash
# Debug APK (installable)
JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew assembleDebug

# Output:
# app/build/outputs/apk/debug/app-debug.apk
```

## Release

Releases are published on the [GitHub Releases](https://github.com/mardiansyahgunting1314/Bakul/releases) page.  
Pushing a tag matching `v*` (for example `v1.0.0`) triggers the release workflow, which builds the APK and attaches it to the release automatically.

## Design & Documentation

- [Prototype (Figma)](https://www.figma.com/file/YpLWvlrG9mjQRzKfp3osRX/220104-Bakul?node-id=0%3A1&t=AgkBDx0Jur7rYFCW-1)
- [Flowchart](https://app.diagrams.net/#G1G5rvFb24kF6Uwm8-VdB2hb-a_uFUVmeX)

## Contributing

This is a personal project maintained by [@mardiansyahgunting1314](https://github.com/mardiansyahgunting1314).  
Suggestions and issue reports are welcome.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
