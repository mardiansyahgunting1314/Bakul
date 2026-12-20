package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.WalletAdapter
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityWalletBinding
import com.arboy.bakul.viewmodel.WalletViewModel

class WalletActivity : BaseActivity(), WalletAdapter.walletEvents {

    private lateinit var walletAdapter: WalletAdapter
    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    private fun initView() {
        binding.rvWallet.layoutManager = LinearLayoutManager(this)
        walletAdapter = WalletAdapter(this)
        binding.rvWallet.adapter = walletAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTodoList().observe(this, Observer { wallets ->
            walletAdapter.setAllTodoItems(wallets)
            binding.tvEmptyWallet.visibility = if (wallets.isEmpty()) View.VISIBLE else View.GONE
        })

        binding.toolbar.ivBack.setOnClickListener { finish() }
        binding.tvTitleWallet.setOnClickListener { startActivity(Intent(this, AddWalletActivity::class.java)) }
    }

    override fun onMenuClicked(wallet: Wallet) {
        AlertDialog.Builder(this)
            .setTitle(R.string.feature_delete_title)
            .setMessage(R.string.feature_delete_msg)
            .setNegativeButton(R.string.feature_cancel, null)
            .setPositiveButton(R.string.feature_delete) { _, _ -> walletViewModel.deleteTodo(wallet) }
            .show()
    }

    override fun onSwitchClicked(wallet: Wallet, ischeck: Boolean) {
        walletViewModel.udpateWalletStatus(if (ischeck) 1 else 0, wallet)
    }
}
