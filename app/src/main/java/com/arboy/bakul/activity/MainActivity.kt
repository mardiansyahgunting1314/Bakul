package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.TransactionAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ActivityMainBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.FinanceUtil
import com.arboy.bakul.viewmodel.WalletViewModel

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private var hasWallet = true
    private var hasTransaction = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.header)

        val adapter = TransactionAdapter(onEdit = ::openTransaction)
        binding.rvRecent.layoutManager = LinearLayoutManager(this)
        binding.rvRecent.adapter = adapter

        binding.btnRecord.setOnClickListener {
            open(if (hasWallet) TransactionActivity::class.java else AddWalletActivity::class.java)
        }
        binding.llWallet.setOnClickListener { open(WalletActivity::class.java) }
        binding.llReport.setOnClickListener { open(ReportActivity::class.java) }
        binding.tvSeeAll.setOnClickListener { open(ReportActivity::class.java) }

        val viewModel = ViewModelProvider(this)[WalletViewModel::class.java]
        viewModel.getAllTodoList().observe(this) { wallets ->
            val balance = wallets.sumOf { FinanceUtil.parseAmount(it.saldo) }
            binding.tvBalance.text = FinanceUtil.formatRupiah(balance)
            hasWallet = wallets.isNotEmpty()
            updateEmptyState()
        }
        viewModel.getAllTransaction().observe(this) { transactions ->
            binding.tvSumIncome.text = totalOf(transactions, AppConstant.TYPE_INCOME)
            binding.tvSumOutcome.text = totalOf(transactions, AppConstant.TYPE_EXPENSE)
            adapter.setItems(transactions.take(RECENT_COUNT))
            hasTransaction = transactions.isNotEmpty()
            updateEmptyState()
        }
    }

    private fun totalOf(transactions: List<Transaction>, type: String): String =
        FinanceUtil.formatRupiah(
            transactions.filter { it.type == type }.sumOf { FinanceUtil.parseAmount(it.nominal) }
        )

    private fun updateEmptyState() {
        binding.btnRecord.setText(if (hasWallet) R.string.home_record else R.string.home_create_wallet)
        binding.tvEmptyHome.setText(
            if (hasWallet) R.string.home_empty_transaction else R.string.home_empty_wallet
        )
        binding.tvEmptyHome.isVisible = !hasTransaction
        binding.tvSeeAll.isVisible = hasTransaction
    }

    private fun open(screen: Class<*>) = startActivity(Intent(this, screen))

    private fun openTransaction(transaction: Transaction) {
        startActivity(
            Intent(this, TransactionActivity::class.java)
                .putExtra(AppConstant.EXTRA_TRANSACTION, transaction)
        )
    }

    private companion object {
        const val RECENT_COUNT = 5
    }
}
