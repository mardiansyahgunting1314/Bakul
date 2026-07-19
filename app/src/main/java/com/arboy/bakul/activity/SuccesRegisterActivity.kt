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
