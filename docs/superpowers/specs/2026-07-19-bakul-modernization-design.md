# Bakul - Full Modernization Design

## Overview

Modernize the Android finance app "Bakul": update dependencies, migrate from deprecated APIs, fix architecture bugs, and add missing resources.

## Phase 1: Build Configuration

| Item | Before | After |
|------|--------|-------|
| Gradle | 9.0-milestone-1 | 8.5 |
| AGP | 4.2.2 | 8.2.2 |
| Kotlin | 1.3.72 | 1.9.22 |
| compileSdk | 30 | 35 |
| targetSdk | 30 | 35 |
| buildTools | 30.0.2 | 35.0.0 |
| jcenter() | present | remove → mavenCentral() |
| Plugin `kotlin-android-extensions` | present | remove |
| ViewBinding | — | enable |
| Room | 2.1.0-alpha04 / 2.3.0-alpha04 | 2.6.1 |
| Lifecycle | 2.0.0 | 2.7.0 |
| Coroutines | 1.0.1 | 1.7.3 |

## Phase 2: Code Migration

### 2a. ViewBinding (replaces synthetics)
- Enable `viewBinding` in app/build.gradle
- Remove every `import kotlinx.android.synthetic.main.*`
- Bind each activity through `DataBindingUtil` or `ViewBinding.inflate`
- Update adapters to take a binding instead of inflating manually

### 2b. ViewModelProviders migration
- Replace `ViewModelProviders.of(this).get(X)` → `ViewModelProvider(this).get(X)`
- Files: SignInActivity, RegisterActivity, WalletActivity, TransactionActivity, ReportActivity, AddWalletActivity

### 2c. Repository coroutine fix
- `WalletRepository`: remove the pattern `runBlocking { launch(Dispatchers.IO) { ... } }` 
- Replace it with `suspend` functions + `viewModelScope.launch` in the ViewModel
- `WalletDao.updateWalletSaldo` and `updateWalletStatus`: change to `suspend` functions

### 2d. SessionManager bug fix
- `getProfile`: `toString()` on a null SharedPreferences value returns the string "null"
- Fix with a safe call and a proper null check

## Phase 3: Missing Resources

Create placeholder vector drawables for:
- `avatar` (person icon)
- `qr_code` (QR icon)
- `send` (send arrow icon)
- `credit_card` (card icon)
- `grafik` (chart icon)
- `ic_jempul` (thumbs-up icon)
- `qrcode2` (alternate QR icon)
- `idea` (light bulb icon)
- `bg_success_party` (success background)

## Phase 4: Verify Build

`./gradlew assembleDebug` → fix errors until the build succeeds.

## Files Changed

### Build files
- `build.gradle` (root)
- `app/build.gradle`
- `gradle/wrapper/gradle-wrapper.properties`

### Kotlin source files
- `app/src/main/java/com/arboy/bakul/activity/*.kt` (11 activity files)
- `app/src/main/java/com/arboy/bakul/adapter/*.kt` (3 adapter files)
- `app/src/main/java/com/arboy/bakul/repository/WalletRepository.kt`
- `app/src/main/java/com/arboy/bakul/util/SessionManager.kt`
- `app/src/main/java/com/arboy/bakul/database/WalletDao.kt` (add suspend)

### New resource files
- `app/src/main/res/drawable/avatar.xml`
- `app/src/main/res/drawable/qr_code.xml`
- `app/src/main/res/drawable/send.xml`
- `app/src/main/res/drawable/credit_card.xml`
- `app/src/main/res/drawable/grafik.xml`
- `app/src/main/res/drawable/ic_jempul.xml`
- `app/src/main/res/drawable/qrcode2.xml`
- `app/src/main/res/drawable/idea.xml`
- `app/src/main/res/drawable/bg_success_party.xml`
