package com.arboy.bakul.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.arboy.bakul.R
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.databinding.ItemSpinnerBinding
import java.text.DecimalFormat
import java.text.NumberFormat

class SpinnerAdapter(val context: Context, var dataSource: List<Wallet>) : BaseAdapter() {

    private val inflater: LayoutInflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    @SuppressLint("SetTextI18n")
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val binding: ItemSpinnerBinding
        if (convertView == null) {
            binding = ItemSpinnerBinding.inflate(inflater, parent, false)
            binding.root.tag = binding
        } else {
            binding = convertView.tag as ItemSpinnerBinding
        }

        try {
            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = dataSource[position].saldo.toInt()
            binding.tvTitle.text = dataSource[position].title + " Rp. " + formatter.format(saldoValue)
        }catch (e: NumberFormatException){
            e.printStackTrace()
        }

        return binding.root
    }

    override fun getItem(position: Int): Any? = dataSource[position]

    override fun getCount(): Int = dataSource.size

    override fun getItemId(position: Int): Long = position.toLong()
}
