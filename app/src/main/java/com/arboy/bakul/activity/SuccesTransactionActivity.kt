package com.arboy.bakul.activity

import android.os.Bundle
import androidx.core.content.ContextCompat
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivitySuccesTransactionBinding
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.FinanceUtil

class SuccessTransactionActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySuccesTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBars(binding.root, binding.root)

        val type = intent.getStringExtra(AppConstant.EXTRA_TYPE).orEmpty()
        val color = if (type == AppConstant.TYPE_EXPENSE) R.color.red_bg else R.color.green_income
        binding.tvType.text = type
        binding.tvValue.text = FinanceUtil.formatRupiah(intent.getStringExtra(AppConstant.EXTRA_AMOUNT))
        binding.tvValue.setTextColor(ContextCompat.getColor(this, color))
        binding.tvDate2.text = FinanceUtil.formatDate(
            intent.getLongExtra(AppConstant.EXTRA_DATE, System.currentTimeMillis())
        )

        binding.btnClose.setOnClickListener { finish() }
    }
}
