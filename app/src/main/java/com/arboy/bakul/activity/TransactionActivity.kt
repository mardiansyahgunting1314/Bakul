package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.core.content.IntentCompat
import androidx.lifecycle.ViewModelProvider
import com.arboy.bakul.R
import com.arboy.bakul.adapter.SpinnerAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityTransactionBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.FinanceUtil
import com.arboy.bakul.util.ThousandsTextWatcher
import com.arboy.bakul.viewmodel.WalletViewModel

class TransactionActivity : BaseActivity() {

    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityTransactionBinding
    private var editing: Transaction? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.toolbar.root)

        walletViewModel = ViewModelProvider(this)[WalletViewModel::class.java]
        editing = IntentCompat.getParcelableExtra(
            intent, AppConstant.EXTRA_TRANSACTION, Transaction::class.java
        )

        binding.toolbar.tvTitle.setText(
            if (editing == null) R.string.trx_new else R.string.feature_edit_transaction
        )
        binding.toolbar.ivBack.setOnClickListener { finish() }
        binding.spCategory.adapter = ArrayAdapter(this, R.layout.item_spinner, CATEGORIES)
        ThousandsTextWatcher.attachTo(binding.etAmount)
        binding.btnSendTrans.setOnClickListener { save() }

        // After rotation the views restore what the user had already changed.
        if (savedInstanceState == null) editing?.let(::fillForm)
        observeWallets()
    }

    private fun fillForm(transaction: Transaction) {
        binding.tgType.check(
            if (transaction.type == AppConstant.TYPE_INCOME) R.id.btnIncome else R.id.btnExpense
        )
        binding.etAmount.setText(transaction.nominal)
        binding.etNote.setText(transaction.desc)
        binding.spCategory.setSelection(CATEGORIES.indexOf(transaction.category).coerceAtLeast(0))
    }

    private fun observeWallets() {
        walletViewModel.getAllTodoList().observe(this) { wallets ->
            val original = editing
            val selectedId = (binding.spWallet.selectedItem as? Wallet)?.id ?: original?.wallet_id

            if (original != null && wallets.none { it.id == original.wallet_id }) {
                // Its wallet was deleted: keep the name as a record, without touching other wallets.
                binding.spWallet.adapter = SpinnerAdapter(
                    this, listOf(Wallet(null, original.wallet_type, "", "", 0))
                )
                binding.spWallet.isEnabled = false
                return@observe
            }

            val choices = wallets.filter { it.status == 1 || it.id == original?.wallet_id }
            binding.spWallet.adapter = SpinnerAdapter(this, choices)
            binding.spWallet.setSelection(choices.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
        }
    }

    private fun save() {
        val amount = FinanceUtil.parseAmount(binding.etAmount.text.toString())
        if (amount == 0L) {
            showAmountError(R.string.pleaseEnterSaldo)
            return
        }
        val wallet = binding.spWallet.selectedItem as? Wallet
        if (wallet == null) {
            showToast(getString(R.string.trx_pick_wallet))
            return
        }

        val old = editing
        val transaction = Transaction(
            id = old?.id,
            nominal = amount.toString(),
            type = if (binding.tgType.checkedButtonId == R.id.btnIncome) AppConstant.TYPE_INCOME
            else AppConstant.TYPE_EXPENSE,
            wallet_type = wallet.title,
            desc = binding.etNote.text.toString().trim(),
            category = binding.spCategory.selectedItem as String,
            createdAt = old?.createdAt ?: System.currentTimeMillis(),
            wallet_id = wallet.id
        )

        binding.btnSendTrans.isEnabled = false
        walletViewModel.saveTransaction(old, transaction) { saved ->
            if (saved) {
                showSuccess(transaction)
            } else {
                binding.btnSendTrans.isEnabled = true
                showAmountError(R.string.str_kurang)
            }
        }
    }

    private fun showAmountError(message: Int) {
        binding.etAmount.error = getString(message)
        binding.etAmount.requestFocus()
    }

    private fun showSuccess(transaction: Transaction) {
        startActivity(
            Intent(this, SuccessTransactionActivity::class.java)
                .putExtra(AppConstant.EXTRA_TYPE, transaction.type)
                .putExtra(AppConstant.EXTRA_AMOUNT, transaction.nominal)
                .putExtra(AppConstant.EXTRA_DATE, transaction.createdAt)
        )
        finish()
    }

    private companion object {
        val CATEGORIES =
            listOf("Lainnya", "Makanan", "Transportasi", "Belanja", "Tagihan", "Gaji", "Hiburan")
    }
}
