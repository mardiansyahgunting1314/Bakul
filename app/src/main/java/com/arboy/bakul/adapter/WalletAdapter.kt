package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ItemWalletBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class WalletAdapter(walletEvents: walletEvents) : RecyclerView.Adapter<WalletAdapter.ViewHolder>() {

    private var todoList: List<Wallet> = arrayListOf()
    private var filteredTodoList: List<Wallet> = arrayListOf()
    private val listener: walletEvents = walletEvents

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWalletBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredTodoList[position], listener)
    }

    override fun getItemCount(): Int = filteredTodoList.size

    class ViewHolder(private val binding: ItemWalletBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(wallet: Wallet, listener: walletEvents) {
            binding.tvTitleWallet.text = wallet.title
            binding.tvDescWallet.text = wallet.desc

            try {
                val formatter: NumberFormat = DecimalFormat("#,###")
                val saldoValue: Int? = wallet.saldo.toInt()
                binding.tvSumWallet.text = "Rp. " + formatter.format(saldoValue)
            }catch (e: NumberFormatException){
                e.printStackTrace()
            }

            binding.ivMenu.setOnClickListener {
                listener.onMenuClicked(wallet)
            }

            if (wallet.status == 1){
                binding.swWallet.isChecked = true
            }else{
                binding.swWallet.isChecked = false
            }

            binding.swWallet.setOnCheckedChangeListener({ buttonView, isChecked ->
                if (isChecked){
                    binding.swWallet.isChecked = true
                    listener.onSwitchClicked(wallet, true)
                }else{
                    binding.swWallet.isChecked = false
                    listener.onSwitchClicked(wallet, false)
                }
            })
        }
    }

    fun setAllTodoItems(todoItems: List<Wallet>) {
        this.todoList = todoItems
        this.filteredTodoList = todoItems
        notifyDataSetChanged()
    }

    interface walletEvents{
        fun onMenuClicked(wallet: Wallet)
        fun onSwitchClicked(wallet: Wallet, ischeck: Boolean)
    }
}
