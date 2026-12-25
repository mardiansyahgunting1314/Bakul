package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.arboy.bakul.R
import com.arboy.bakul.adapter.WalletAdapter
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ActivityWalletBinding
import com.arboy.bakul.viewmodel.WalletViewModel

class WalletActivity : BaseActivity(), WalletAdapter.walletEvents {

    private lateinit var walletViewModel: WalletViewModel
    private lateinit var binding: ActivityWalletBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.toolbar.root)

        val walletAdapter = WalletAdapter(this)
        binding.rvWallet.layoutManager =
            GridLayoutManager(this, resources.getInteger(R.integer.wallet_columns))
        binding.rvWallet.adapter = walletAdapter

        walletViewModel = ViewModelProvider(this)[WalletViewModel::class.java]
        walletViewModel.getAllTodoList().observe(this) { wallets ->
            walletAdapter.setAllTodoItems(wallets)
            binding.tvEmptyWallet.isVisible = wallets.isEmpty()
        }

        binding.toolbar.tvTitle.setText(R.string.wallet_title)
        binding.toolbar.ivBack.setOnClickListener { finish() }
        binding.btnAddWallet.setOnClickListener {
            startActivity(Intent(this, AddWalletActivity::class.java))
        }
    }

    override fun onMenuClicked(wallet: Wallet) {
        AlertDialog.Builder(this)
            .setTitle(R.string.feature_delete_title)
            .setMessage(R.string.wallet_delete_msg)
            .setNegativeButton(R.string.feature_cancel, null)
            .setPositiveButton(R.string.feature_delete) { _, _ ->
                walletViewModel.deleteTodo(wallet)
                showToast(getString(R.string.wallet_deleted))
            }
            .show()
    }

    override fun onSwitchClicked(wallet: Wallet, ischeck: Boolean) {
        walletViewModel.udpateWalletStatus(if (ischeck) 1 else 0, wallet)
    }
}
