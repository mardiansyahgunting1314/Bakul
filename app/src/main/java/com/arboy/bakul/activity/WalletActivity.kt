package com.arboy.bakul.activity

import android.content.Intent
import android.os.Bundle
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

    private fun initView(){
        binding.rvWallet.layoutManager = LinearLayoutManager(this)
        walletAdapter = WalletAdapter(this)
        binding.rvWallet.adapter = walletAdapter

        walletViewModel = ViewModelProvider(this).get(WalletViewModel::class.java)
        walletViewModel.getAllTodoList().observe(this, Observer {
            walletAdapter.setAllTodoItems(it)
        })

        binding.toolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvTitleWallet.setOnClickListener{
            startActivity(Intent(this, AddWalletActivity::class.java))
        }
    }

    override fun onMenuClicked(wallet: Wallet) {
        walletViewModel.deleteTodo(wallet)
    }

    override fun onSwitchClicked(wallet: Wallet, ischeck: Boolean) {
        if (ischeck){
            walletViewModel.udpateWalletStatus(1, wallet)
        }else{
            walletViewModel.udpateWalletStatus(0, wallet)
        }
    }
}
