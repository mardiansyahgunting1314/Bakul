package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.R
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ItemTransactionBinding
import com.arboy.bakul.util.FinanceUtil

class TransactionAdapter(private val listener: transactionEvent) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private var all: List<Transaction> = emptyList()
    private var visible: List<Transaction> = emptyList()
    private var filter: String = "Semua"
    private var query: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(visible[position], listener)

    override fun getItemCount(): Int = visible.size

    class ViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(transaction: Transaction, listener: transactionEvent) {
            binding.tvTitleWallet.text = transaction.wallet_type
            binding.tvDescWallet.text =
                "${transaction.type} • ${FinanceUtil.formatRupiah(transaction.nominal)} • ${transaction.category}"
            binding.tvDateTransaction.text = FinanceUtil.formatDate(transaction.createdAt)

            val color = if (transaction.type == "Uang Keluar") R.color.red_bg else R.color.blue_bg
            binding.tvDescWallet.setTextColor(ContextCompat.getColor(binding.root.context, color))

            binding.ivDelete.setOnClickListener { listener.onDeleteClicked(transaction) }
            binding.root.setOnClickListener { listener.onEditClicked(transaction) }
        }
    }

    fun setAllTransItems(items: List<Transaction>) {
        all = items
        applyFilter()
    }

    fun applyFilter(typeFilter: String = filter, searchQuery: String = query) {
        filter = typeFilter
        query = searchQuery.trim()
        visible = all.filter { trx ->
            (filter == "Semua" || trx.type == filter) &&
                (query.isEmpty() || "${trx.wallet_type} ${trx.desc} ${trx.category} ${trx.nominal}"
                    .contains(query, ignoreCase = true))
        }
        notifyDataSetChanged()
    }

    interface transactionEvent {
        fun onDeleteClicked(transaction: Transaction)
        fun onEditClicked(transaction: Transaction)
    }
}
