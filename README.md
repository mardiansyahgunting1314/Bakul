# Bakul

<p align="center">
  <img src="docs/screenshots/01-home.png" alt="Bakul Home Screen" width="320" />
  <img src="docs/screenshots/03-wallet.png" alt="Bakul Wallet Screen" width="320" />
  <img src="docs/screenshots/04-report.png" alt="Bakul Report Screen" width="320" />
</p>

<p align="center">
  <img src="docs/screenshots/05-tablet-home.png" alt="Bakul Home Screen on a Tablet" width="640" />
</p>

<p align="center"><em>Screenshots taken from the Android emulator (API 37) with sample data.</em></p>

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

**Bakul** is a personal money notebook for Android. Create a wallet for each place you keep money, record what comes in and goes out, and see your balance right away. Amounts are in Indonesian Rupiah.

It works fully offline: there is no login, no account, and no internet permission. Everything you enter stays on your device.

## Features

- **Balance first** — the home screen opens with your total balance, money in, money out, and recent transactions.
- **Quick entry** — tap once to record; the amount field is ready to type in.
- **Wallets** — keep several wallets, and turn off the ones you no longer use.
- **Categories** — Food, Transport, Shopping, Bills, Salary, Entertainment, and Other.
- **Edit and delete** — fix or remove a transaction and the wallet balance follows. Deleting asks for confirmation.
- **Report** — totals for income, expense, and the difference, with search and an income/expense filter.
- **Indonesian and English** — follows the phone language at first; switch any time in the intro or About.
- **Phones and tablets** — one APK for portrait and landscape; wide screens use two columns.
- **Light and dark** — follows the system theme.

Bakul has no backup or export yet. Uninstalling the app deletes its data.

## Download

Get the latest installable APK from the **[Releases](https://github.com/mardiansyahgunting1314/Bakul/releases/latest)** page.

1. Download `Bakul-<version>.apk` on your Android phone or tablet (Android 6.0 or newer).
2. Open the file. If Android asks, allow your browser or file manager to install apps.
3. Tap **Install**.

> **Coming from 1.0.0, 1.1.0, or 1.2.0?** Those versions were signed with different keys, so newer versions cannot install over them. Uninstall the old version once, then install the new one. Uninstalling deletes your old data, and the old versions have no export, so write down your balances and any transactions you need first.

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
├── activity/      # Screens (Splash, Intro, Main, Wallet, Transaction, Report, About)
├── adapter/       # RecyclerView adapters
├── database/      # Room database, DAO, entities
├── repository/    # Data repositories
├── util/          # Utilities (currency and date formatting, categories, preferences)
├── view/          # Layout that limits content width on tablets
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

The release APK is signed with a permanent key, so later versions install as updates. The workflow needs two repository secrets and fails if either is missing:

| Secret | Value |
|---|---|
| `BAKUL_KEYSTORE_BASE64` | The release keystore (key alias `bakul`), Base64-encoded |
| `BAKUL_KEYSTORE_PASSWORD` | The keystore password |

Debug builds and the regular CI need no secrets. Never commit the keystore or its password.

## Early Design

These show the original concept; the app has changed since.

- [Prototype (Figma)](https://www.figma.com/file/YpLWvlrG9mjQRzKfp3osRX/220104-Bakul?node-id=0%3A1&t=AgkBDx0Jur7rYFCW-1)
- [Flowchart](https://app.diagrams.net/#G1G5rvFb24kF6Uwm8-VdB2hb-a_uFUVmeX)

## Author

Made by **Mardiansyah Gunting** — [github.com/mardiansyahgunting1314](https://github.com/mardiansyahgunting1314).
Suggestions and issue reports are welcome.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
