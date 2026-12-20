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
import com.arboy.bakul.adapter.SpinnerAdapter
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
    private var category: String = "Lainnya"
    private var editingTransaction: Transaction? = null
    lateinit var wallet: Wallet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        editingTransaction = intent.getParcelableExtra("transaction")
        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView() {
        binding.ivOut.setImageDrawable(getBackground(R.drawable.send))
        binding.ivWallet.setImageDrawable(getBackground(R.drawable.credit_card))
        binding.ivDesc.setImageDrawable(getBackground(R.drawable.credit_card))
        binding.toolbar.tvTitle.text =
            if (editingTransaction == null) "Transaksi Baru" else getString(R.string.feature_edit_transaction)

        val types = arrayOf("Uang Masuk", "Uang Keluar")
        binding.tvText02.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, types)

        val categories = arrayOf("Lainnya", "Makanan", "Transportasi", "Belanja", "Tagihan", "Gaji", "Hiburan")
        binding.spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, categories)

        binding.tvText02.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(a: AdapterView<*>, v: View?, i: Int, l: Long) {
                type = a.selectedItem as String?
            }
            override fun onNothingSelected(a: AdapterView<*>?) {}
        }

        binding.spCategory.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(a: AdapterView<*>, v: View?, i: Int, l: Long) {
                category = a.selectedItem as String? ?: "Lainnya"
            }
            override fun onNothingSelected(a: AdapterView<*>?) {}
        }

        walletViewModel.getWalletActive().observe(this, Observer { wallets ->
            binding.tvText06.adapter = SpinnerAdapter(this, wallets)
            editingTransaction?.let { trx ->
                binding.tvTitleSuccess.setText(trx.nominal)
                binding.tvText09.setText(trx.desc)
                binding.tvText02.setSelection(types.indexOf(trx.type).coerceAtLeast(0))
                binding.spCategory.setSelection(categories.indexOf(trx.category).coerceAtLeast(0))
                wallets.indexOfFirst { it.title == trx.wallet_type }.takeIf { it >= 0 }?.let {
                    binding.tvText06.setSelection(it)
                }
            }
        })

        binding.tvText06.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(a: AdapterView<*>, v: View?, i: Int, l: Long) {
                wallet = a.selectedItem as Wallet
                wallet_type = wallet.title
                wallet_id = wallet.id
                wallet_saldo = wallet.saldo
            }
            override fun onNothingSelected(a: AdapterView<*>?) {}
        }

        binding.toolbar.ivBack.setOnClickListener { finish() }
        binding.btnSendTrans.setOnClickListener {
            if (editingTransaction == null) saveTransaction() else updateTransaction()
        }
    }

    private fun saveTransaction() {
        if (!validateFields()) return
        saldo = binding.tvTitleSuccess.text.toString()
        val amount = saldo!!.toInt()

        if (type == "Uang Masuk") {
            walletViewModel.udpateWalletSaldo((wallet_saldo!!.toInt() + amount).toString(), wallet)
            addPreference(PreferenceUtil.UANG_MASUK, amount)
            addPreference(PreferenceUtil.SALDO, amount)
        } else {
            if (amount > wallet_saldo!!.toInt()) {
                binding.tvTitleSuccess.error = getString(R.string.str_kurang)
                return
            }
            walletViewModel.udpateWalletSaldo((wallet_saldo!!.toInt() - amount).toString(), wallet)
            addPreference(PreferenceUtil.UANG_KELUAR, amount)
            addPreference(PreferenceUtil.SALDO, -amount)
        }

        walletViewModel.saveTransaction(
            Transaction(
                id = null,
                nominal = saldo!!,
                type = type.toString(),
                wallet_type = wallet_type.toString(),
                desc = binding.tvText09.text.toString(),
                category = category
            )
        )
        goToSuccess()
    }

    private fun updateTransaction() {
        val trx = editingTransaction ?: return
        if (!validateFields()) return
        saldo = binding.tvTitleSuccess.text.toString()
        walletViewModel.updateTransaction(
            trx.copy(
                nominal = saldo!!,
                type = type.toString(),
                wallet_type = wallet_type.toString(),
                desc = binding.tvText09.text.toString(),
                category = category
            )
        )
        goToSuccess()
    }

    private fun addPreference(key: String, delta: Int) {
        val current = PreferenceUtil.getPref(applicationContext)?.getInt(key, 0) ?: 0
        PreferenceUtil.getEditor(applicationContext)?.putInt(key, current + delta)?.commit()
    }

    private fun goToSuccess() {
        val intent = Intent(applicationContext, SuccessTransactionActivity::class.java)
        intent.putExtra("type", type)
        intent.putExtra("saldo", saldo)
        startActivity(intent)
        finish()
    }

    private fun validateFields(): Boolean {
        if (binding.tvTitleSuccess.text.isNullOrEmpty()) {
            binding.tvTitleSuccess.error = getString(R.string.pleaseEnterSaldo)
            binding.tvTitleSuccess.requestFocus()
            return false
        }
        if (binding.tvTitleSuccess.text.toString() == "0") {
            binding.tvTitleSuccess.error = getString(R.string.pleaseEnterSaldo)
            binding.tvTitleSuccess.requestFocus()
            return false
        }
        if (wallet_saldo == null || wallet_type.isNullOrEmpty()) {
            showToast("Pilih dompet terlebih dahulu")
            return false
        }
        return true
    }
}
