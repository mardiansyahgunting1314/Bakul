package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.arboy.bakul.databinding.ActivitySplashBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.PreferenceUtil

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val openHome = Runnable {
        val next =
            if (PreferenceUtil.isIntroSeen(this)) MainActivity::class.java else IntroActivity::class.java
        startActivity(Intent(this, next))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivitySplashBinding.inflate(layoutInflater).root)
        PreferenceUtil.clearLegacyAccount(this)
    }

    override fun onStart() {
        super.onStart()
        handler.postDelayed(openHome, AppConstant.SPLASH_DURATION_MS)
    }

    override fun onStop() {
        handler.removeCallbacks(openHome)
        super.onStop()
    }
}
