package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.arboy.bakul.R
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.databinding.ItemTransactionBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.FinanceUtil

/** The delete button is only shown when [onDelete] is given. */
class TransactionAdapter(
    private val categoryLabel: (String) -> String,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: ((Transaction) -> Unit)? = null
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private var all: List<Transaction> = emptyList()
    private var visible: List<Transaction> = emptyList()
    private var filter: String = AppConstant.FILTER_ALL
    private var query: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(visible[position])

    override fun getItemCount(): Int = visible.size

    inner class ViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(transaction: Transaction) {
            val isIncome = transaction.type == AppConstant.TYPE_INCOME
            val category = categoryLabel(transaction.category)
            val hasNote = transaction.desc.isNotBlank()

            binding.tvTitle.text = if (hasNote) transaction.desc else category
            binding.tvSubtitle.text = listOfNotNull(
                category.takeIf { hasNote },
                transaction.wallet_type,
                FinanceUtil.formatDate(transaction.createdAt)
            ).joinToString(" · ")
            binding.tvAmount.text =
                (if (isIncome) "+" else "-") + FinanceUtil.formatRupiah(transaction.nominal)
            binding.tvAmount.setTextColor(
                ContextCompat.getColor(
                    binding.root.context, if (isIncome) R.color.green_income else R.color.red_bg
                )
            )

            binding.root.setOnClickListener { onEdit(transaction) }
            binding.ivDelete.isVisible = onDelete != null
            binding.ivDelete.setOnClickListener { onDelete?.invoke(transaction) }
        }
    }

    fun setItems(items: List<Transaction>) {
        all = items
        applyFilter()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun applyFilter(typeFilter: String = filter, searchQuery: String = query) {
        filter = typeFilter
        query = searchQuery.trim()
        visible = all.filter { trx ->
            (filter == AppConstant.FILTER_ALL || trx.type == filter) &&
                (query.isEmpty() || "${trx.wallet_type} ${trx.desc} ${categoryLabel(trx.category)} ${trx.nominal}"
                    .contains(query, ignoreCase = true))
        }
        notifyDataSetChanged()
    }
}
