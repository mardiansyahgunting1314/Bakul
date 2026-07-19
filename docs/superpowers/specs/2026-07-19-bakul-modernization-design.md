# Bakul - Full Modernization Design

## Overview

Modernisasi aplikasi pencatatan keuangan Android "Bakul" — update dependency, migrasi dari API deprecated, perbaiki bug arsitektur, dan tambah resource yang hilang.

## Phase 1: Build Configuration

| Item | Before | After |
|------|--------|-------|
| Gradle | 9.0-milestone-1 | 8.5 |
| AGP | 4.2.2 | 8.2.2 |
| Kotlin | 1.3.72 | 1.9.22 |
| compileSdk | 30 | 35 |
| targetSdk | 30 | 35 |
| buildTools | 30.0.2 | 35.0.0 |
| jcenter() | ada | hapus → mavenCentral() |
| Plugin `kotlin-android-extensions` | ada | hapus |
| ViewBinding | — | enable |
| Room | 2.1.0-alpha04 / 2.3.0-alpha04 | 2.6.1 |
| Lifecycle | 2.0.0 | 2.7.0 |
| Coroutines | 1.0.1 | 1.7.3 |

## Phase 2: Code Migration

### 2a. ViewBinding (ganti synthetic)
- Enable `viewBinding` di app/build.gradle
- Hapus semua `import kotlinx.android.synthetic.main.*`
- Setiap activity binding via `DataBindingUtil` atau `ViewBinding.inflate`
- Update adapter untuk terima binding, bukan inflate manual

### 2b. ViewModelProviders migration
- Ganti `ViewModelProviders.of(this).get(X)` → `ViewModelProvider(this).get(X)`
- Files: SignInActivity, RegisterActivity, WalletActivity, TransactionActivity, ReportActivity, AddWalletActivity

### 2c. Repository coroutine fix
- `WalletRepository`: hapus pattern `runBlocking { launch(Dispatchers.IO) { ... } }` 
- Ganti dengan `suspend` functions + `viewModelScope.launch` di ViewModel
- `WalletDao.updateWalletSaldo` dan `updateWalletStatus`: ganti return type jadi `suspend`

### 2d. SessionManager bug fix
- `getProfile`: `toString()` pada null SharedPreferences return "null" string
- Fix dengan safe call + null check proper

## Phase 3: Missing Resources

Buat placeholder vector drawables untuk:
- `avatar` (icon orang)
- `qr_code` (icon QR)
- `send` (icon panah kirim)
- `credit_card` (icon kartu)
- `grafik` (icon chart)
- `ic_jempul` (icon thumbs up)
- `qrcode2` (icon QR alternate)
- `idea` (icon lampu ide)
- `bg_success_party` (background sukses)

## Phase 4: Verify Build

`./gradlew assembleDebug` → iterasi fix error sampai build success.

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
