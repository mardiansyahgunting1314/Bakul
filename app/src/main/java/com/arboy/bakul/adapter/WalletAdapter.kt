package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ItemWalletBinding
import com.arboy.bakul.util.FinanceUtil

class WalletAdapter(private val listener: walletEvents) :
    RecyclerView.Adapter<WalletAdapter.ViewHolder>() {

    private var wallets: List<Wallet> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemWalletBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(wallets[position], listener)

    override fun getItemCount(): Int = wallets.size

    class ViewHolder(private val binding: ItemWalletBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(wallet: Wallet, listener: walletEvents) {
            binding.tvTitleWallet.text = wallet.title
            binding.tvDescWallet.text = wallet.desc
            binding.tvDescWallet.isVisible = wallet.desc.isNotBlank()
            binding.tvSumWallet.text = FinanceUtil.formatRupiah(wallet.saldo)
            binding.ivMenu.setOnClickListener { listener.onMenuClicked(wallet) }

            // Views are reused: detach the previous wallet's listener before changing the switch.
            binding.swWallet.setOnCheckedChangeListener(null)
            binding.swWallet.isChecked = wallet.status == 1
            binding.swWallet.setOnCheckedChangeListener { _, isChecked ->
                listener.onSwitchClicked(wallet, isChecked)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setAllTodoItems(items: List<Wallet>) {
        wallets = items
        notifyDataSetChanged()
    }

    interface walletEvents {
        fun onMenuClicked(wallet: Wallet)
        fun onSwitchClicked(wallet: Wallet, ischeck: Boolean)
    }
}
