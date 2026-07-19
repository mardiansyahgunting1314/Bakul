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
