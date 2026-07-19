package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySuccesTransactionBinding
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class SuccessTransactionActivity : BaseActivity() {

    private lateinit var binding: ActivitySuccesTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySuccesTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    @SuppressLint("SimpleDateFormat", "SetTextI18n")
    private fun initView(){
        val intent = intent
        if (intent != null){
            val type: String = intent.getStringExtra("type").toString()
            val saldo: String = intent.getStringExtra("saldo").toString()

            binding.ivSuccess.setImageDrawable(getBackground(R.drawable.bg_success_party))

            if (type == "Uang Keluar"){
                binding.tvType.setTextColor(getColor(R.color.red_bg))
                binding.tvValue.setTextColor(getColor(R.color.red_bg))
            }else{
                binding.tvType.setTextColor(getColor(R.color.color_black_text))
                binding.tvValue.setTextColor(getColor(R.color.color_black_text))
            }
            binding.tvType.text = type

            val formatter: NumberFormat = DecimalFormat("#,###")
            val saldoValue: Int? = saldo.toInt()
            binding.tvValue.text = "Rp. " + formatter.format(saldoValue)

            val sdf = SimpleDateFormat("dd MMM yyyy")
            val currentDate = sdf.format(Date())
            binding.tvDate2.text = currentDate
        }

        binding.btnClose.setOnClickListener {
            finish()
        }
    }
}
