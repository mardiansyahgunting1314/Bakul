# Bakul

<p align="center">
  <img src="docs/screenshots/01-home.png" alt="Bakul Home Screen" width="320" />
  <img src="docs/screenshots/03-wallet.png" alt="Bakul Wallet Screen" width="320" />
  <img src="docs/screenshots/04-report.png" alt="Bakul Report Screen" width="320" />
</p>

<p align="center"><em>Screenshots taken from the Android emulator (API 37, 1080×2400).</em></p>

<p align="center">
  <strong>A simple, offline personal finance tracker for Android.</strong><br/>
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
- **Transaction categories** — tag each transaction (Makanan, Transportasi, Belanja, Tagihan, Gaji, Hiburan, Lainnya).
- **Edit transactions** — tap a transaction in the report to correct its amount, type, wallet, category, or note.
- **Search & filter** — find transactions by keyword and filter by income/expense in the report.
- **Report summary** — instant totals for income, expense, and net balance.
- **Transaction dates** — every transaction records the date it was created.
- **Wallet management** — create, manage, and activate/deactivate multiple wallets/balances.
- **Safe delete** — confirmation dialog before deleting a wallet or transaction.
- **Empty states** — helpful hints when no wallets or transactions exist yet.
- **No account needed** — the app opens straight to your balance, and all data stays on the device.
- **Balances that stay correct** — editing or deleting a transaction updates the wallet balance.
- **Recent transactions** — the latest entries are one tap away on the home screen.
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
├── activity/      # Screens (Splash, Main, Wallet, Transaction, Report)
├── adapter/       # RecyclerView adapters
├── database/      # Room database, DAO, entities
├── repository/    # Data repositories
├── util/          # Utilities (currency formatting, preferences, constants)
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

## Screenshots

All screenshots are captured from the Android emulator with sample data.

| Home | Wallets | Report |
|---|---|---|
| ![Home](docs/screenshots/01-home.png) | ![Wallets](docs/screenshots/03-wallet.png) | ![Report](docs/screenshots/04-report.png) |

## Design & Documentation

- [Prototype (Figma)](https://www.figma.com/file/YpLWvlrG9mjQRzKfp3osRX/220104-Bakul?node-id=0%3A1&t=AgkBDx0Jur7rYFCW-1)
- [Flowchart](https://app.diagrams.net/#G1G5rvFb24kF6Uwm8-VdB2hb-a_uFUVmeX)

## Contributing

This is a personal project maintained by [@mardiansyahgunting1314](https://github.com/mardiansyahgunting1314).  
Suggestions and issue reports are welcome.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
