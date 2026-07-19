package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.TransactionAdapter
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ActivityReportBinding
import com.arboy.bakul.viewmodel.WalletViewModel

class ReportActivity : BaseActivity(), TransactionAdapter.transactionEvent {

    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView(){
        binding.toolbar.tvTitle.text = "Laporan"

        binding.rvTransaction.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(this)
        binding.rvTransaction.adapter = transactionAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTransaction().observe(this, Observer {
            transactionAdapter.setAllTransItems(it)
        })

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }
    }

    override fun onDeleteClicked(transaction: Transaction) {
        walletViewModel.deleteTrans(transaction)
    }
}
