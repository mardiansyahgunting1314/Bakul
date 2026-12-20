package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.TransactionAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ActivityReportBinding
import com.arboy.bakul.util.FinanceUtil
import com.arboy.bakul.viewmodel.WalletViewModel

class ReportActivity : BaseActivity(), TransactionAdapter.transactionEvent {

    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityReportBinding
    private var currentTransactions: List<Transaction> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView() {
        binding.toolbar.tvTitle.text = "Laporan"
        binding.rvTransaction.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(this)
        binding.rvTransaction.adapter = transactionAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTransaction().observe(this, Observer { list ->
            currentTransactions = list
            transactionAdapter.setAllTransItems(list)
            binding.tvEmptyReport.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            updateSummary(list)
        })

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                transactionAdapter.applyFilter(
                    binding.spFilter.selectedItem.toString(),
                    s.toString()
                )
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.spFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(a: AdapterView<*>, v: View?, i: Int, l: Long) {
                transactionAdapter.applyFilter(a.selectedItem.toString(), binding.etSearch.text.toString())
            }
            override fun onNothingSelected(a: AdapterView<*>?) {}
        }

        binding.toolbar.ivBack.setOnClickListener { finish() }
    }

    private fun updateSummary(list: List<Transaction>) {
        val income = list.filter { it.type == "Uang Masuk" }.sumOf { it.nominal.toIntOrNull() ?: 0 }
        val expense = list.filter { it.type == "Uang Keluar" }.sumOf { it.nominal.toIntOrNull() ?: 0 }
        binding.tvTotalIncome.text = FinanceUtil.formatRupiah(income)
        binding.tvTotalExpense.text = FinanceUtil.formatRupiah(expense)
        binding.tvNetBalance.text = FinanceUtil.formatRupiah(income - expense)
    }

    override fun onDeleteClicked(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle(R.string.feature_delete_title)
            .setMessage(R.string.feature_delete_msg)
            .setNegativeButton(R.string.feature_cancel, null)
            .setPositiveButton(R.string.feature_delete) { _, _ -> walletViewModel.deleteTrans(transaction) }
            .show()
    }

    override fun onEditClicked(transaction: Transaction) {
        startActivity(Intent(this, TransactionActivity::class.java).apply {
            putExtra("transaction", transaction)
        })
    }
}
