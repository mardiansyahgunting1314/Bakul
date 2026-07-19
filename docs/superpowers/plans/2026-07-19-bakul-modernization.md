# Bakul Modernization Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Modernize Bakul Android app — update all dependencies, migrate from synthetic/ViewModelsProviders/runBlocking to ViewBinding/ViewModelProvider/coroutines, fix bugs, add missing resources, target SDK 35.

**Architecture:** Single-module Android app (MVVM with Room, ViewModel, LiveData, SharedPreferences auth). All code in `app/src/main/java/com/arboy/bakul/`.

**Tech Stack:** Gradle 8.5, AGP 8.2.2, Kotlin 1.9.22, Room 2.6.1, Lifecycle 2.7.0, Coroutines 1.7.3, ViewBinding, DataBinding, Gson.

## Global Constraints

- compileSdk = 35, targetSdk = 35, minSdk = 23, buildTools = "35.0.0"
- All repositories: mavenCentral() only (no jcenter)
- Remove plugin `kotlin-android-extensions` entirely
- Enable `viewBinding` and `dataBinding` in app/build.gradle
- `kotlinx.android.synthetic.*` imports must be fully removed (use ViewBinding/DataBinding instead)
- `ViewModelProviders.of(this).get()` must be replaced with `ViewModelProvider(this).get()`
- `runBlocking { launch(Dispatchers.IO) { ... } }` pattern in repository must be replaced with suspend + viewModelScope
- All Room @Query functions that write must be `suspend`
- SessionManager.getProfile null-safe bug must be fixed

---
### Task 1: Build Configuration Update

**Files:**
- Modify: `build.gradle` (root)
- Modify: `app/build.gradle`
- Modify: `gradle/wrapper/gradle-wrapper.properties`
- Modify: `gradle.properties`

- [ ] **Step 1: Update gradle-wrapper.properties**

Replace `gradle-9.0-milestone-1` with `gradle-8.5-bin`:

Edit `gradle/wrapper/gradle-wrapper.properties` line 4:
```
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
```

- [ ] **Step 2: Update root build.gradle**

Replace jcenter with mavenCentral, update ext versions:

```groovy
buildscript {
    ext.kotlin_version = "1.9.22"
    ext.lifecycleVersion = "2.7.0"
    ext.roomVersion = "2.6.1"
    ext.coroutineVersion = "1.7.3"
    ext.gsonVersion = "2.10.1"

    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.2.2'
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlin_version"
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

- [ ] **Step 3: Update app/build.gradle**

Remove `kotlin-android-extensions`, add ViewBinding, update SDK versions and all dependencies:

```groovy
plugins {
    id 'com.android.application'
    id 'kotlin-android'
    id 'kotlin-kapt'
}

android {
    compileSdk 35

    defaultConfig {
        applicationId "com.arboy.bakul"
        minSdk 23
        targetSdk 35
        versionCode 1
        versionName "1.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = '1.8'
    }
    buildFeatures {
        viewBinding true
        dataBinding true
    }
}

dependencies {
    implementation "org.jetbrains.kotlin:kotlin-stdlib:$kotlin_version"
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'

    // ViewModel + LiveData
    implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycleVersion"
    implementation "androidx.lifecycle:lifecycle-livedata-ktx:$lifecycleVersion"
    implementation "androidx.lifecycle:lifecycle-common-java8:$lifecycleVersion"

    // Coroutines
    implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutineVersion"

    // Room database
    implementation "androidx.room:room-runtime:$roomVersion"
    implementation "androidx.room:room-ktx:$roomVersion"
    kapt "androidx.room:room-compiler:$roomVersion"

    // Gson
    implementation "com.google.code.gson:gson:${gsonVersion}"
}
```

- [ ] **Step 4: Verify no jcenter references remain**

```bash
rg "jcenter" --type-add 'gradle:*.gradle' -t gradle
```

Expected: no output.

---

### Task 2: Create Missing Drawable Resources

**Files:**
- Create: `app/src/main/res/drawable/avatar.xml`
- Create: `app/src/main/res/drawable/qr_code.xml`
- Create: `app/src/main/res/drawable/send.xml`
- Create: `app/src/main/res/drawable/credit_card.xml`
- Create: `app/src/main/res/drawable/grafik.xml`
- Create: `app/src/main/res/drawable/ic_jempul.xml`
- Create: `app/src/main/res/drawable/qrcode2.xml`
- Create: `app/src/main/res/drawable/idea.xml`
- Create: `app/src/main/res/drawable/bg_success_party.xml`

- [ ] **Step 1: Create avatar.xml** (person icon placeholder)

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z"/>
</vector>
```

- [ ] **Step 2: Create qr_code.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M3,11h8V3H3V11zM5,5h4v4H5V5zM3,21h8v-8H3V21zM5,15h4v4H5V15zM13,3v8h8V3H13zM19,9h-4V5h4V9zM13,13h2v2H13V13zM17,13h2v2H17V13zM13,17h2v2H13V17zM17,17h6v-2h-2.5l0.7,-0.7l-1.4,-1.4L17,15.2V13h-2v2h2v2zM19,21v-2h2v-4h2v6H19z"/>
</vector>
```

- [ ] **Step 3: Create send.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M2.01,21L23,12 2.01,3 2,10l15,2 -15,2z"/>
</vector>
```

- [ ] **Step 4: Create credit_card.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M20,4H4c-1.11,0 -1.99,0.89 -1.99,2L2,18c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V6c0,-1.11 -0.89,-2 -2,-2zM20,18H4v-6h16v6zM20,8H4V6h16v2z"/>
</vector>
```

- [ ] **Step 5: Create grafik.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M5,9.2h3V19H5V9.2zM10.6,5h2.8v14h-2.8V5zM16.2,13H19v6h-2.8V13z"/>
</vector>
```

- [ ] **Step 6: Create ic_jempul.xml** (thumbs up)

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#2279D6">
    <path
        android:fillColor="#2279D6"
        android:pathData="M1,21h4V9H1V21zM23,10c0,-1.1 -0.9,-2 -2,-2h-6.31l0.95,-4.57 0.03,-0.32c0,-0.41 -0.17,-0.79 -0.44,-1.06L14.17,1 7.59,7.59C7.22,7.95 7,8.45 7,9v10c0,1.1 0.9,2 2,2h9c0.83,0 1.54,-0.5 1.84,-1.22l3.02,-7.05C22.95,12.5 23,12.26 23,12v-2z"/>
</vector>
```

- [ ] **Step 7: Create qrcode2.xml**

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M3,3h7.5v2.5h-5v5H3V3zM13.5,3H21v7.5h-2.5v-5h-5V3zM3,13.5H21v7.5H3V13.5zM5.5,16v3h5v-3H5.5zM13.5,16v3H21v-3H13.5z"/>
</vector>
```

- [ ] **Step 8: Create idea.xml** (lightbulb)

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7zM14.85,13.1l-0.85,0.6V16h-4v-2.3l-0.85,-0.6C7.8,12.16 7,10.63 7,9c0,-2.76 2.24,-5 5,-5s5,2.24 5,5c0,1.63 -0.8,3.16 -2.15,4.1z"/>
</vector>
```

- [ ] **Step 9: Create bg_success_party.xml** (success background)

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#2279D6">
    <path
        android:fillColor="#2279D6"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z"/>
</vector>
```

---

### Task 3: Core Fixes — SessionManager, WalletDao, WalletRepository, WalletViewModel

**Files:**
- Modify: `app/src/main/java/com/arboy/bakul/util/SessionManager.kt`
- Modify: `app/src/main/java/com/arboy/bakul/database/WalletDao.kt`
- Modify: `app/src/main/java/com/arboy/bakul/repository/WalletRepository.kt`
- Modify: `app/src/main/java/com/arboy/bakul/viewmodel/WalletViewModel.kt`

- [ ] **Step 1: Fix SessionManager.getProfile null-safe bug**

Edit `SessionManager.kt` — replace the body of `getProfile`:

Old:
```kotlin
fun getProfile(context: Context?): User?{
    val json: String? = context?.let { PreferenceUtil.getPref(it)?.getString("user", null).toString() }
    if (!TextUtils.isEmpty(json))
        return gson.fromJson(json, User::class.java)
    else
        return null
}
```

New:
```kotlin
fun getProfile(context: Context?): User? {
    val json: String? = context?.let { PreferenceUtil.getPref(it)?.getString("user", null) }
    if (!json.isNullOrEmpty())
        return gson.fromJson(json, User::class.java)
    else
        return null
}
```

- [ ] **Step 2: Make WalletDao update queries suspend**

Edit `WalletDao.kt` — add `suspend` to `updateWalletSaldo` and `updateWalletStatus`:

```kotlin
@Query("UPDATE wallet_tb SET saldo=:saldo WHERE id = :id")
suspend fun updateWalletSaldo(saldo: String, id: Long)

@Query("UPDATE wallet_tb SET status=:status WHERE id = :id")
suspend fun updateWalletStatus(status: Int, id: Long)
```

- [ ] **Step 3: Rewrite WalletRepository — remove runBlocking, use suspend**

Full replace `WalletRepository.kt`:

```kotlin
package com.arboy.bakul.repository

import android.app.Application
import androidx.lifecycle.LiveData
import com.arboy.bakul.database.AtomDatabase
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.database.WalletDao

class WalletRepository(application: Application) {

    private val walletDao: WalletDao
    private val allWallets: LiveData<List<Wallet>>
    private val allWalletsWhereStatus: LiveData<List<Wallet>>
    private val allTransaction: LiveData<List<Transaction>>

    init {
        val database = AtomDatabase.getInstance(application.applicationContext)
        walletDao = database!!.walletDao()
        allTransaction = walletDao.getAllTransaction()
        allWallets = walletDao.getAllTodoList()
        allWalletsWhereStatus = walletDao.getWalletActive("1")
    }

    fun getWalletList(): LiveData<List<Wallet>> = allWallets

    fun getWalletActive(): LiveData<List<Wallet>> = allWalletsWhereStatus

    fun getTransactionList(): LiveData<List<Transaction>> = allTransaction

    suspend fun saveWallet(wallet: Wallet) {
        walletDao.saveWallet(wallet)
    }

    suspend fun deleteWallets(wallet: Wallet) {
        walletDao.deleteWallet(wallet)
    }

    suspend fun updateWalletStatus(status: Int, wallet: Wallet) {
        wallet.id?.let { walletDao.updateWalletStatus(status, it) }
    }

    suspend fun updateWalletSaldo(saldo: String, wallet: Wallet) {
        wallet.id?.let { walletDao.updateWalletSaldo(saldo, it) }
    }

    suspend fun saveTransaction(transaction: Transaction) {
        walletDao.saveTransaction(transaction)
    }

    suspend fun deleteTrans(transaction: Transaction) {
        walletDao.deleteTrans(transaction)
    }
}
```

- [ ] **Step 4: Rewrite WalletViewModel — use viewModelScope.launch**

Full replace `WalletViewModel.kt`:

```kotlin
package com.arboy.bakul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.repository.WalletRepository
import kotlinx.coroutines.launch

class WalletViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WalletRepository = WalletRepository(application)
    private val allWalletList: LiveData<List<Wallet>> = repository.getWalletList()
    private val allWalletActive: LiveData<List<Wallet>> = repository.getWalletActive()
    private val allTransactionList: LiveData<List<Transaction>> = repository.getTransactionList()

    fun saveTodo(wallet: Wallet) {
        viewModelScope.launch {
            repository.saveWallet(wallet)
        }
    }

    fun deleteTodo(wallet: Wallet) {
        viewModelScope.launch {
            repository.deleteWallets(wallet)
        }
    }

    fun udpateWalletStatus(status: Int, wallet: Wallet) {
        viewModelScope.launch {
            repository.updateWalletStatus(status, wallet)
        }
    }

    fun udpateWalletSaldo(saldo: String, wallet: Wallet) {
        viewModelScope.launch {
            repository.updateWalletSaldo(saldo, wallet)
        }
    }

    fun getAllTodoList(): LiveData<List<Wallet>> = allWalletList

    fun getWalletActive(): LiveData<List<Wallet>> = allWalletActive

    fun saveTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.saveTransaction(transaction)
        }
    }

    fun getAllTransaction(): LiveData<List<Transaction>> = allTransactionList

    fun deleteTrans(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTrans(transaction)
        }
    }
}
```

---

### Task 4: Migrate SplashActivity to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/activity/SplashActivity.kt`

- [ ] **Step 1: Replace SplashActivity**

Remove synthetic import, use ViewBinding:

```kotlin
package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySplashBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.PreferenceUtil

class SplashActivity : BaseActivity() {

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler().postDelayed({ toActivity() }, AppConstant.LENGTH_SPLASH)
    }

    private fun toActivity(){
        val isRegisterDone: Boolean? = PreferenceUtil.getPref(this)?.getBoolean(PreferenceUtil.SETUP_REGISTER, false)
        val isLoginDone: Boolean? = PreferenceUtil.getPref(this)?.getBoolean(PreferenceUtil.SETUP_LOGIN, false)

        if (isRegisterDone == true && isLoginDone == false){
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }else if (isRegisterDone == false && isLoginDone == true){
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }else if (isRegisterDone == true && isLoginDone == true){
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }else{
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }
    }
}
```

---

### Task 5: Migrate MainActivity to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/activity/MainActivity.kt`

- [ ] **Step 1: Replace MainActivity**

Remove synthetic imports, use ViewBinding:

```kotlin
package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityMainBinding
import com.arboy.bakul.pojo.User
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.util.SessionManager
import java.text.DecimalFormat
import java.text.NumberFormat

class MainActivity : BaseActivity(), View.OnClickListener {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    private fun initView(){
        binding.ivAvatar.setImageDrawable(getBackground(R.drawable.avatar))
        binding.ivQrCode.setImageDrawable(getBackground(R.drawable.qr_code))
        binding.ivTrans.setImageDrawable(getBackground(R.drawable.send))
        binding.ivWallet.setImageDrawable(getBackground(R.drawable.credit_card))
        binding.ivReport.setImageDrawable(getBackground(R.drawable.grafik))

        binding.ivQrCode.setOnClickListener(this)
        binding.llTransaction.setOnClickListener(this)
        binding.llWallet.setOnClickListener(this)
        binding.llReport.setOnClickListener(this)
        binding.tvDetailDesc.setOnClickListener(this)

        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        if (saldoValue == 0){
            PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.SALDO, AppConstant.SALDO_MASUK)?.commit()
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onResume() {
        super.onResume()

        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        if (saldoValue == 0){
            PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.SALDO, AppConstant.SALDO_MASUK)?.commit()
        }

        val formatter: NumberFormat = DecimalFormat("#,###")

        val uangMasuk: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.UANG_MASUK, 0)
        val uangKeluar: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.UANG_KELUAR, 0)
        binding.tvSumIncome.text = "Rp. " + formatter.format(uangMasuk)
        binding.tvSumOutcome.text = "Rp. " + formatter.format(uangKeluar)

        binding.tvTitleSucces.text = "Rp. " + formatter.format(saldoValue)

        if (SessionManager.getProfile(application) == null) return
        val own: User? = SessionManager.getProfile(application)
        if (own != null) {
            binding.tvDescPengeluaran.text = " Hallo, " + own.fullname + " " + getString(R.string.str_desc_main)
        }
    }

    override fun onClick(p0: View?) {
        when (p0) {
            binding.ivQrCode -> startActivity(Intent(this, QrCodeActivity::class.java))
            binding.llTransaction -> startActivity(Intent(this, TransactionActivity::class.java))
            binding.llWallet -> startActivity(Intent(this, WalletActivity::class.java))
            binding.llReport -> startActivity(Intent(this, ReportActivity::class.java))
            binding.tvDetailDesc -> startActivity(Intent(this, ReportActivity::class.java))
        }
    }
}
```

---

### Task 6: Migrate SignInActivity (DataBinding keep + ViewModelProvider)

**File:** `app/src/main/java/com/arboy/bakul/activity/SignInActivity.kt`

- [ ] **Step 1: Replace SignInActivity**

Remove synthetic imports, use DataBinding's binding class (already uses it), replace ViewModelProviders with ViewModelProvider:

```kotlin
package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySignInBinding
import com.arboy.bakul.viewmodel.AuthViewModel

class SignInActivity : BaseActivity(), View.OnClickListener {

    private lateinit var userViewModel: AuthViewModel
    private lateinit var binding: ActivitySignInBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_sign_in)
        userViewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        binding.authViewModel = userViewModel

        transparentStatusBar()
        initView()
    }

    private fun initView(){
        binding.tvForgotPassword.setOnClickListener(this)
        binding.btnSignIn.setOnClickListener(this)
        binding.tvCreateAccount.setOnClickListener(this)
    }

    private val listener = object : AuthViewModel.onSuccessListener{
        override fun onSuccess() {
            navigateToMain()
        }
    }

    private fun navigateToMain(){
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onClick(p0: View?) {
        when (p0) {
            binding.tvForgotPassword -> showToast("Fitur sedang dalam pengembangan")
            binding.btnSignIn -> userViewModel.loginClick(listener)
            binding.tvCreateAccount -> {
                startActivity(Intent(this, RegisterActivity::class.java))
                finish()
            }
        }
    }
}
```

---

### Task 7: Migrate RegisterActivity (DataBinding keep + ViewModelProvider)

**File:** `app/src/main/java/com/arboy/bakul/activity/RegisterActivity.kt`

- [ ] **Step 1: Replace RegisterActivity**

Remove synthetic imports, use DataBinding's binding class, replace ViewModelProviders with ViewModelProvider:

```kotlin
package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CompoundButton
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityRegisterBinding
import com.arboy.bakul.viewmodel.AuthViewModel

class RegisterActivity : BaseActivity(), View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    private lateinit var userViewModel: AuthViewModel
    private lateinit var binding: ActivityRegisterBinding
    private var isCheck: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_register)
        userViewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        binding.authViewModel = userViewModel

        transparentStatusBar()
        initView()
    }

    private fun initView(){
        binding.btnCreateAccount.setOnClickListener(this)
        binding.tvAlreadyAccount.setOnClickListener(this)
        binding.btnCreateAccount.setOnClickListener(this)
        binding.cbTNC.setOnCheckedChangeListener(this)
    }

    override fun onClick(p0: View?) {
        if (p0 == binding.btnCreateAccount){
            userViewModel.registerClick(isCheck, listener)
        }else if (p0 == binding.tvAlreadyAccount){
            startActivity(Intent(this, SignInActivity::class.java))
            finish()
        }
    }

    private val listener = object : AuthViewModel.onSuccessListener{
        override fun onSuccess() {
            navigateToSuccess()
        }
    }

    private fun navigateToSuccess(){
        startActivity(Intent(this, SuccessRegisterActivity::class.java))
        finish()
    }

    override fun onCheckedChanged(p0: CompoundButton?, p1: Boolean) {
        if (p1){
            isCheck = true
            binding.cbTNC.background = getBackground(R.drawable.bg_checkbox_check)
        }else{
            isCheck = false
            binding.cbTNC.background = getBackground(R.drawable.bg_checkbox)
        }
    }
}
```

---

### Task 8: Migrate WalletActivity to ViewBinding + ViewModelProvider

**File:** `app/src/main/java/com/arboy/bakul/activity/WalletActivity.kt`

- [ ] **Step 1: Replace WalletActivity**

```kotlin
package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.WalletAdapter
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityWalletBinding
import com.arboy.bakul.viewmodel.WalletViewModel

class WalletActivity : BaseActivity(), WalletAdapter.walletEvents {

    private lateinit var walletAdapter: WalletAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    private fun initView(){
        binding.rvWallet.layoutManager = LinearLayoutManager(this)
        walletAdapter = WalletAdapter(this)
        binding.rvWallet.adapter = walletAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTodoList().observe(this, Observer {
            walletAdapter.setAllTodoItems(it)
        })

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvTitleWallet.setOnClickListener{
            startActivity(Intent(this, AddWalletActivity::class.java))
        }
    }

    override fun onMenuClicked(wallet: Wallet) {
        walletViewModel.deleteTodo(wallet)
    }

    override fun onSwitchClicked(wallet: Wallet, ischeck: Boolean) {
        if (ischeck){
            walletViewModel.udpateWalletStatus(1, wallet)
        }else{
            walletViewModel.udpateWalletStatus(0, wallet)
        }
    }
}
```

---

### Task 9: Migrate AddWalletActivity to ViewBinding + ViewModelProvider

**File:** `app/src/main/java/com/arboy/bakul/activity/AddWalletActivity.kt`

- [ ] **Step 1: Replace AddWalletActivity**

```kotlin
package com.arboy.bakul.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityAddWalletBinding
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.viewmodel.WalletViewModel

class AddWalletActivity : BaseActivity() {

    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityAddWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)

        transparentStatusBar()

        binding.btnCreate.setOnClickListener {
            saveWallet()
        }
    }

    private fun saveWallet(){
        if (validateFields()){
            val getSaldo: String = binding.etSaldo.text.toString()
            val saldoTotal: Int? = PreferenceUtil.getPref(applicationContext)?.getInt(PreferenceUtil.SALDO, 0)?.plus(getSaldo.toInt())
            if (saldoTotal != null) {
                PreferenceUtil.getEditor(applicationContext)?.putInt(PreferenceUtil.SALDO, saldoTotal)?.commit()
            }
            val wallet = Wallet(id = null, title = binding.etTitle.text.toString(), desc = binding.etDesc.text.toString(), saldo = getSaldo, status = 1)
            walletViewModel.saveTodo(wallet)
            finish()
        }
    }

    private fun validateFields(): Boolean {
        if (binding.etTitle.text.isEmpty()) {
            binding.etTitle.error = getString(R.string.pleaseEnterTitle)
            binding.etTitle.requestFocus()
            return false
        }
        if (binding.etDesc.text.isEmpty()) {
            binding.etDesc.error = getString(R.string.pleaseEnterDesc)
            binding.etDesc.requestFocus()
            return false
        }
        if (binding.etSaldo.text.isEmpty()) {
            binding.etSaldo.error = getString(R.string.pleaseEnterSaldo)
            binding.etSaldo.requestFocus()
            return false
        }
        if (binding.etSaldo.text.toString().equals("0")){
            binding.etSaldo.error = getString(R.string.pleaseEnterSaldo)
            binding.etSaldo.requestFocus()
            return false
        }
        return true
    }
}
```

---

### Task 10: Migrate TransactionActivity to ViewBinding + ViewModelProvider

**File:** `app/src/main/java/com/arboy/bakul/activity/TransactionActivity.kt`

- [ ] **Step 1: Replace TransactionActivity**

```kotlin
package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityTransactionBinding
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.viewmodel.WalletViewModel

class TransactionActivity : BaseActivity() {

    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityTransactionBinding
    private var type: String? = null
    private var wallet_type: String? = null
    private var wallet_id: Long? = null
    private var wallet_saldo: String? = null
    private var saldo: String? = null
    lateinit var wallet: Wallet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)

        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView(){
        binding.ivOut.setImageDrawable(getBackground(R.drawable.send))
        binding.ivWallet.setImageDrawable(getBackground(R.drawable.credit_card))
        binding.ivDesc.setImageDrawable(getBackground(R.drawable.credit_card))

        binding.toolbar.tvTitle.text = "Transaksi Baru"

        val values : Array<String> = arrayOf("Uang Masuk", "Uang Keluar")
        binding.tvText02.adapter = ArrayAdapter<String>(
            applicationContext,
            android.R.layout.simple_list_item_1,
            values
        )

        binding.tvText02.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(adapterView: AdapterView<*>, view: View, i: Int, l: Long) {
                type = adapterView.selectedItem as String?
            }

            override fun onNothingSelected(adapterView: AdapterView<*>?) {}
        }

        walletViewModel.getWalletActive().observe(this, Observer {
            val customDropDownAdapter = com.arboy.bakul.adapter.SpinnerAdapter(this, it)
            binding.tvText06.adapter = customDropDownAdapter
        })

        binding.tvText06.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(adapterView: AdapterView<*>, view: View, i: Int, l: Long) {
                wallet = adapterView.selectedItem as Wallet
                wallet_type = wallet.title
                wallet_id = wallet.id
                wallet_saldo = wallet.saldo
            }

            override fun onNothingSelected(adapterView: AdapterView<*>?) {}
        }

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnSendTrans.setOnClickListener {
            addTransaction()
        }
    }

    private fun addTransaction(){
        if (validateFields()){
            saldo = binding.tvTitleSuccess.text.toString()

            if (type.equals("Uang Masuk")){
                val updateSaldo: String = wallet_saldo?.toInt()?.plus(saldo!!.toInt()).toString()
                walletViewModel.udpateWalletSaldo(updateSaldo, wallet)

                PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.UANG_MASUK, saldo!!.toInt())?.commit()
                val saldoTotal: Int? = PreferenceUtil.getPref(applicationContext)?.getInt(PreferenceUtil.SALDO, 0)?.plus(saldo!!.toInt())
                if (saldoTotal != null) {
                    PreferenceUtil.getEditor(applicationContext)?.putInt(PreferenceUtil.SALDO, saldoTotal)?.commit()
                }

            }else if (type.equals("Uang Keluar")){
                val updateSaldo: String = wallet_saldo?.toInt()?.minus(saldo!!.toInt()).toString()
                walletViewModel.udpateWalletSaldo(updateSaldo, wallet)

                PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.UANG_KELUAR, saldo!!.toInt())?.commit()
                val saldoTotal: Int? = PreferenceUtil.getPref(applicationContext)?.getInt(PreferenceUtil.SALDO, 0)?.minus(saldo!!.toInt())
                if (saldoTotal != null) {
                    PreferenceUtil.getEditor(applicationContext)?.putInt(PreferenceUtil.SALDO, saldoTotal)?.commit()
                }
            }

            val transaction = Transaction(id = null, nominal = saldo!!, type = type.toString(), wallet_type = wallet_type.toString(), desc = binding.tvText09.text.toString())
            walletViewModel.saveTransaction(transaction)
            val intent = Intent(applicationContext, SuccessTransactionActivity::class.java)
            intent.putExtra("type", type)
            intent.putExtra("saldo", saldo)
            startActivity(intent)
            finish()
        }
    }

    private fun validateFields(): Boolean {
        if (binding.tvTitleSuccess.text.isEmpty()) {
            binding.tvTitleSuccess.error = getString(R.string.pleaseEnterSaldo)
            binding.tvTitleSuccess.requestFocus()
            return false
        }
        if (binding.tvTitleSuccess.text.toString() == "0") {
            binding.tvTitleSuccess.error = getString(R.string.pleaseEnterSaldo)
            binding.tvTitleSuccess.requestFocus()
            return false
        }
        if (wallet_saldo.toString() == "0") {
            binding.tvTitleSuccess.error = getString(R.string.str_kurang)
            binding.tvTitleSuccess.requestFocus()
            return false
        }
        if (wallet_type.toString().isEmpty()) {
            binding.tvTitleSuccess.error = getString(R.string.str_kurang)
            return false
        }
        return true
    }
}
```

---

### Task 11: Migrate SuccessTransactionActivity to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/activity/SuccesTransactionActivity.kt`

- [ ] **Step 1: Replace SuccessTransactionActivity**

```kotlin
package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySuccesTransactionBinding
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class SuccessTransactionActivity : BaseActivity() {

    private lateinit var binding: ActivitySuccesTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySuccesTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    @SuppressLint("SimpleDateFormat", "SetTextI18n")
    private fun initView(){
        val intent = intent
        if (intent != null){
            val type: String = intent.getStringExtra("type").toString()
            val saldo: String = intent.getStringExtra("saldo").toString()

            binding.ivSuccess.setImageDrawable(getBackground(R.drawable.bg_success_party))

            if (type == "Uang Keluar"){
                binding.tvType.setTextColor(getColor(R.color.red_bg))
                binding.tvValue.setTextColor(getColor(R.color.red_bg))
            }else{
                binding.tvType.setTextColor(getColor(R.color.color_black_text))
                binding.tvValue.setTextColor(getColor(R.color.color_black_text))
            }
            binding.tvType.text = type

            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = saldo.toInt()
            binding.tvValue.text = "Rp. " + formatter.format(saldoValue)

            val sdf = SimpleDateFormat("dd MMM yyyy")
            val currentDate = sdf.format(Date())
            binding.tvDate2.text = currentDate
        }

        binding.btnClose.setOnClickListener {
            finish()
        }
    }
}
```

---

### Task 12: Migrate SuccessRegisterActivity to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/activity/SuccesRegisterActivity.kt`

- [ ] **Step 1: Replace SuccessRegisterActivity**

```kotlin
package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySuccesRegisterBinding

class SuccessRegisterActivity : BaseActivity() {

    private lateinit var binding: ActivitySuccesRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySuccesRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()

        binding.ivThumbsUp.setImageDrawable(getBackground(R.drawable.ic_jempul))
        binding.btnToMain.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
```

---

### Task 13: Migrate QrCodeActivity to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/activity/QrCodeActivity.kt`

- [ ] **Step 1: Replace QrCodeActivity**

```kotlin
package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityQrCodeBinding
import com.arboy.bakul.pojo.User
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.util.SessionManager
import java.text.DecimalFormat
import java.text.NumberFormat

class QrCodeActivity : BaseActivity() {

    private lateinit var binding: ActivityQrCodeBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()

        binding.ivAvatar2.setImageDrawable(getBackground(R.drawable.avatar))
        binding.ivBarcode.setImageDrawable(getBackground(R.drawable.ic_barcode))
        binding.ivQrcode.setImageDrawable(getBackground(R.drawable.qrcode2))
        binding.ivIde.setImageDrawable(getBackground(R.drawable.idea))

        val formatter: NumberFormat = DecimalFormat("#,###")
        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        binding.tvIncome.text = "Rp. " + formatter.format(saldoValue)

        if (SessionManager.getProfile(application) == null) return
        val own: User? = SessionManager.getProfile(application)
        if (own != null) {
            binding.tvFullName.text = own.fullname
        }
    }
}
```

---

### Task 14: Migrate ReportActivity to ViewBinding + ViewModelProvider

**File:** `app/src/main/java/com/arboy/bakul/activity/ReportActivity.kt`

- [ ] **Step 1: Replace ReportActivity**

```kotlin
package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.TransactionAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ActivityReportBinding
import com.arboy.bakul.viewmodel.WalletViewModel

class ReportActivity : BaseActivity(), TransactionAdapter.transactionEvent {

    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView(){
        binding.toolbar.tvTitle.text = "Laporan"

        binding.rvTransaction.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(this)
        binding.rvTransaction.adapter = transactionAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTransaction().observe(this, Observer {
            transactionAdapter.setAllTransItems(it)
        })

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
    }

    override fun onDeleteClicked(transaction: Transaction) {
        walletViewModel.deleteTrans(transaction)
    }
}
```

---

### Task 15: Migrate WalletAdapter to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/adapter/WalletAdapter.kt`

- [ ] **Step 1: Replace WalletAdapter**

```kotlin
package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ItemWalletBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class WalletAdapter(walletEvents: walletEvents) : RecyclerView.Adapter<WalletAdapter.ViewHolder>() {

    private var todoList: List<Wallet> = arrayListOf()
    private var filteredTodoList: List<Wallet> = arrayListOf()
    private val listener: walletEvents = walletEvents

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWalletBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredTodoList[position], listener)
    }

    override fun getItemCount(): Int = filteredTodoList.size

    class ViewHolder(private val binding: ItemWalletBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(wallet: Wallet, listener: walletEvents) {
            binding.tvTitleWallet.text = wallet.title
            binding.tvDescWallet.text = wallet.desc

            try {
                val formatter: NumberFormat = DecimalFormat("#,###")
                val saldoValue: Int? = wallet.saldo.toInt()
                binding.tvSumWallet.text = "Rp. " + formatter.format(saldoValue)
            }catch (e: NumberFormatException){
                e.printStackTrace()
            }

            binding.ivMenu.setOnClickListener {
                listener.onMenuClicked(wallet)
            }

            if (wallet.status == 1){
                binding.swWallet.isChecked = true
            }else{
                binding.swWallet.isChecked = false
            }

            binding.swWallet.setOnCheckedChangeListener({ buttonView, isChecked ->
                if (isChecked){
                    binding.swWallet.isChecked = true
                    listener.onSwitchClicked(wallet, true)
                }else{
                    binding.swWallet.isChecked = false
                    listener.onSwitchClicked(wallet, false)
                }
            })
        }
    }

    fun setAllTodoItems(todoItems: List<Wallet>) {
        this.todoList = todoItems
        this.filteredTodoList = todoItems
        notifyDataSetChanged()
    }

    interface walletEvents{
        fun onMenuClicked(wallet: Wallet)
        fun onSwitchClicked(wallet: Wallet, ischeck: Boolean)
    }
}
```

---

### Task 16: Migrate TransactionAdapter to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/adapter/TransactionAdapter.kt`

- [ ] **Step 1: Replace TransactionAdapter**

```kotlin
package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.R
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ItemTransactionBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class TransactionAdapter(transaction: transactionEvent) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private var todoList: List<Transaction> = arrayListOf()
    private var filteredTodoList: List<Transaction> = arrayListOf()
    private val listener: transactionEvent = transaction

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredTodoList[position], listener)
    }

    override fun getItemCount(): Int = filteredTodoList.size

    class ViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(transaction: Transaction, listener: transactionEvent) {
            binding.tvTitleWallet.text = transaction.wallet_type

            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = transaction.nominal.toInt()
            binding.tvDescWallet.text = transaction.type + " " + formatter.format(saldoValue) + " " + "(" + transaction.desc + ")"

            if (transaction.type.equals("Uang Keluar")){
                binding.tvDescWallet.setTextColor(ContextCompat.getColor(binding.root.context, R.color.red_bg))
            }

            binding.ivDelete.setOnClickListener {
                listener.onDeleteClicked(transaction)
            }
        }
    }

    fun setAllTransItems(transaction: List<Transaction>) {
        this.todoList = transaction
        this.filteredTodoList = transaction
        notifyDataSetChanged()
    }

    interface transactionEvent{
        fun onDeleteClicked(transaction: Transaction)
    }
}
```

---

### Task 17: Migrate SpinnerAdapter to ViewBinding

**File:** `app/src/main/java/com/arboy/bakul/adapter/SpinnerAdapter.kt`

- [ ] **Step 1: Replace SpinnerAdapter**

```kotlin
package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.arboy.bakul.R
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ItemSpinnerBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class SpinnerAdapter(val context: Context, var dataSource: List<Wallet>) : BaseAdapter() {

    private val inflater: LayoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    @SuppressLint("SetTextI18n")
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val binding: ItemSpinnerBinding
        if (convertView == null) {
            binding = ItemSpinnerBinding.inflate(inflater, parent, false)
            binding.root.tag = binding
        } else {
            binding = convertView.tag as ItemSpinnerBinding
        }

        try {
            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = dataSource[position].saldo.toInt()
            binding.tvTitle.text = dataSource[position].title + " Rp. " + formatter.format(saldoValue)
        }catch (e: NumberFormatException){
            e.printStackTrace()
        }

        return binding.root
    }

    override fun getItem(position: Int): Any? = dataSource[position]

    override fun getCount(): Int = dataSource.size

    override fun getItemId(position: Int): Long = position.toLong()
}
```

---

### Task 18: Build & Verify

**Files:** None (only run commands)

- [ ] **Step 1: Clean and assemble**

```bash
./gradlew clean assembleDebug 2>&1
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Fix any remaining compilation errors**

If build fails, read the error messages and fix the corresponding file.
Common issues to check:
- ViewBinding class not found (run build once to generate them)
- Import statement mismatches
- Typo in binding field names (e.g., `tvSucces` vs `tvSuccess`)

Iterate until BUILD SUCCESSFUL.
