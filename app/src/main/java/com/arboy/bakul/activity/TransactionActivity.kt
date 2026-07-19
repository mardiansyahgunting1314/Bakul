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
