package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import com.arboy.bakul.databinding.ActivityIntroBinding
import com.arboy.bakul.util.PreferenceUtil

/** Shown once, on the first launch. */
class IntroActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.root)
        scrollFooterOnShortScreens(binding.form, binding.footer)

        setUpLanguageSwitch(binding.language)
        binding.btnStart.setOnClickListener {
            PreferenceUtil.setIntroSeen(this)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
