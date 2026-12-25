package com.arboy.bakul.activity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityAboutBinding

class AboutActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.toolbar.root)

        binding.toolbar.tvTitle.setText(R.string.about_title)
        binding.toolbar.ivBack.setOnClickListener { finish() }
        binding.tvVersion.text = getString(
            R.string.about_version, packageManager.getPackageInfo(packageName, 0).versionName
        )
        setUpLanguageSwitch(binding.language)
        binding.tvLink.setOnClickListener { openLink() }
    }

    /** The browser opens the page, so Bakul itself needs no internet permission. */
    private fun openLink() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.about_url))))
        } catch (e: ActivityNotFoundException) {
            showToast(getString(R.string.about_no_browser))
        }
    }
}
