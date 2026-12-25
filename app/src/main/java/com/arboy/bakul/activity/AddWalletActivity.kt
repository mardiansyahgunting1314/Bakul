package com.arboy.bakul.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityAddWalletBinding
import com.arboy.bakul.util.FinanceUtil
import com.arboy.bakul.util.ThousandsTextWatcher
import com.arboy.bakul.viewmodel.WalletViewModel

class AddWalletActivity : BaseActivity() {

    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityAddWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.toolbar.root)
        scrollFooterOnShortScreens(binding.form, binding.footer)

        walletViewModel = ViewModelProvider(this)[WalletViewModel::class.java]

        binding.toolbar.tvTitle.setText(R.string.wallet_add)
        binding.toolbar.ivBack.setOnClickListener { finish() }
        ThousandsTextWatcher.attachTo(binding.etSaldo)
        binding.btnCreate.setOnClickListener { saveWallet() }
    }

    private fun saveWallet() {
        val title = binding.etTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.etTitle.error = getString(R.string.pleaseEnterTitle)
            binding.etTitle.requestFocus()
            return
        }

        binding.btnCreate.isEnabled = false
        walletViewModel.saveTodo(
            Wallet(
                id = null,
                title = title,
                desc = binding.etDesc.text.toString().trim(),
                saldo = FinanceUtil.parseAmount(binding.etSaldo.text.toString()).toString(),
                status = 1
            )
        ) {
            showToast(getString(R.string.wallet_saved))
            finish()
        }
    }
}
