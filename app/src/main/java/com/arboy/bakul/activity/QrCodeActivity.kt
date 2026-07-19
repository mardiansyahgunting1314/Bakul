package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.os.Bundle
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityQrCodeBinding
import com.arboy.bakul.pojo.User
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.util.SessionManager
import java.text.DecimalFormat
import java.text.NumberFormat

class QrCodeActivity : BaseActivity() {

    private lateinit var binding: ActivityQrCodeBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQrCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()

        binding.ivAvatar2.setImageDrawable(getBackground(R.drawable.avatar))
        binding.ivBarcode.setImageDrawable(getBackground(R.drawable.ic_barcode))
        binding.ivQrcode.setImageDrawable(getBackground(R.drawable.qrcode2))
        binding.ivIde.setImageDrawable(getBackground(R.drawable.idea))

        val formatter: NumberFormat = DecimalFormat("#,###")
        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        binding.tvIncome.text = "Rp. " + formatter.format(saldoValue)

        if (SessionManager.getProfile(application) == null) return
        val own: User? = SessionManager.getProfile(application)
        if (own != null) {
            binding.tvFullName.text = own.fullname
        }
    }
}
