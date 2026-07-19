package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.R
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ItemTransactionBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class TransactionAdapter(transaction: transactionEvent) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private var todoList: List<Transaction> = arrayListOf()
    private var filteredTodoList: List<Transaction> = arrayListOf()
    private val listener: transactionEvent = transaction

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredTodoList[position], listener)
    }

    override fun getItemCount(): Int = filteredTodoList.size

    class ViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(transaction: Transaction, listener: transactionEvent) {
            binding.tvTitleWallet.text = transaction.wallet_type

            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = transaction.nominal.toInt()
            binding.tvDescWallet.text = transaction.type + " " + formatter.format(saldoValue) + " " + "(" + transaction.desc + ")"

            if (transaction.type.equals("Uang Keluar")){
                binding.tvDescWallet.setTextColor(ContextCompat.getColor(binding.root.context, R.color.red_bg))
            }

            binding.ivDelete.setOnClickListener {
                listener.onDeleteClicked(transaction)
            }
        }
    }

    fun setAllTransItems(transaction: List<Transaction>) {
        this.todoList = transaction
        this.filteredTodoList = transaction
        notifyDataSetChanged()
    }

    interface transactionEvent{
        fun onDeleteClicked(transaction: Transaction)
    }
}
