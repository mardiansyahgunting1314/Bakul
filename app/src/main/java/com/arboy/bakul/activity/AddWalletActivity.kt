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
