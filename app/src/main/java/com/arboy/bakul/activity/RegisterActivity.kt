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
