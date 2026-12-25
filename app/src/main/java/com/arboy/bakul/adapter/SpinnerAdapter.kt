package com.arboy.bakul.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.arboy.bakul.R
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.util.FinanceUtil

class SpinnerAdapter(context: Context, private val wallets: List<Wallet>) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = (convertView ?: inflater.inflate(R.layout.item_spinner, parent, false)) as TextView
        val wallet = wallets[position]
        view.text =
            if (wallet.saldo.isEmpty()) wallet.title
            else "${wallet.title} · ${FinanceUtil.formatRupiah(wallet.saldo)}"
        return view
    }

    override fun getItem(position: Int): Any = wallets[position]

    override fun getCount(): Int = wallets.size

    override fun getItemId(position: Int): Long = position.toLong()
}
