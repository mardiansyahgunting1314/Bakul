package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.TransactionAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ActivityReportBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.Categories
import com.arboy.bakul.util.FinanceUtil
import com.arboy.bakul.viewmodel.WalletViewModel

class ReportActivity : BaseActivity() {

    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityReportBinding
    private var hasTransaction = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.toolbar.root)

        binding.toolbar.tvTitle.setText(R.string.home_report)
        binding.toolbar.ivBack.setOnClickListener { finish() }

        transactionAdapter = TransactionAdapter(
            categoryLabel = { Categories.label(this, it) },
            onEdit = ::openTransaction,
            onDelete = ::confirmDelete
        )
        binding.rvTransaction.layoutManager = LinearLayoutManager(this)
        binding.rvTransaction.adapter = transactionAdapter

        walletViewModel = ViewModelProvider(this)[WalletViewModel::class.java]
        walletViewModel.getAllTransaction().observe(this) { list ->
            hasTransaction = list.isNotEmpty()
            transactionAdapter.setItems(list)
            updateSummary(list)
            applyFilter()
        }

        binding.etSearch.doAfterTextChanged { applyFilter() }
        binding.cgFilter.setOnCheckedStateChangeListener { _, _ -> applyFilter() }
    }

    private fun applyFilter() {
        val type = when (binding.cgFilter.checkedChipId) {
            R.id.chipIncome -> AppConstant.TYPE_INCOME
            R.id.chipExpense -> AppConstant.TYPE_EXPENSE
            else -> AppConstant.FILTER_ALL
        }
        transactionAdapter.applyFilter(type, binding.etSearch.text.toString())
        binding.tvEmptyReport.setText(
            if (hasTransaction) R.string.feature_empty_search else R.string.feature_empty_report
        )
        binding.tvEmptyReport.isVisible = transactionAdapter.itemCount == 0
    }

    private fun updateSummary(list: List<Transaction>) {
        val income = list.filter { it.type == AppConstant.TYPE_INCOME }
            .sumOf { FinanceUtil.parseAmount(it.nominal) }
        val expense = list.filter { it.type == AppConstant.TYPE_EXPENSE }
            .sumOf { FinanceUtil.parseAmount(it.nominal) }
        binding.tvTotalIncome.text = FinanceUtil.formatRupiah(income)
        binding.tvTotalExpense.text = FinanceUtil.formatRupiah(expense)
        binding.tvNetBalance.text = FinanceUtil.formatRupiah(income - expense)
    }

    private fun confirmDelete(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(R.string.feature_delete_title)
            .setMessage(R.string.feature_delete_transaction_msg)
            .setNegativeButton(R.string.feature_cancel, null)
            .setPositiveButton(R.string.feature_delete) { _, _ ->
                walletViewModel.deleteTrans(transaction)
                showToast(getString(R.string.trx_deleted))
            }
            .show()
    }

    private fun openTransaction(transaction: Transaction) {
        startActivity(
            Intent(this, TransactionActivity::class.java)
                .putExtra(AppConstant.EXTRA_TRANSACTION, transaction)
        )
    }
}
