package com.arboy.bakul.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.arboy.bakul.R
import com.arboy.bakul.databinding.ActivityMainBinding
import com.arboy.bakul.pojo.User
import com.arboy.bakul.util.AppConstant
import com.arboy.bakul.util.PreferenceUtil
import com.arboy.bakul.util.SessionManager
import java.text.DecimalFormat
import java.text.NumberFormat

class MainActivity : BaseActivity(), View.OnClickListener {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transparentStatusBar()
        initView()
    }

    private fun initView(){
        binding.ivAvatar.setImageDrawable(getBackground(R.drawable.avatar))
        binding.ivQrCode.setImageDrawable(getBackground(R.drawable.qr_code))
        binding.ivTrans.setImageDrawable(getBackground(R.drawable.send))
        binding.ivWallet.setImageDrawable(getBackground(R.drawable.credit_card))
        binding.ivReport.setImageDrawable(getBackground(R.drawable.grafik))

        binding.ivQrCode.setOnClickListener(this)
        binding.llTransaction.setOnClickListener(this)
        binding.llWallet.setOnClickListener(this)
        binding.llReport.setOnClickListener(this)
        binding.tvDetailDesc.setOnClickListener(this)

        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        if (saldoValue == 0){
            PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.SALDO, AppConstant.SALDO_MASUK)?.commit()
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onResume() {
        super.onResume()

        val saldoValue: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.SALDO, 0)
        if (saldoValue == 0){
            PreferenceUtil.getEditor(application)?.putInt(PreferenceUtil.SALDO, AppConstant.SALDO_MASUK)?.commit()
        }

        val formatter: NumberFormat = DecimalFormat("#,###")

        val uangMasuk: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.UANG_MASUK, 0)
        val uangKeluar: Int? = PreferenceUtil.getPref(this)?.getInt(PreferenceUtil.UANG_KELUAR, 0)
        binding.tvSumIncome.text = "Rp. " + formatter.format(uangMasuk)
        binding.tvSumOutcome.text = "Rp. " + formatter.format(uangKeluar)

        binding.tvTitleSucces.text = "Rp. " + formatter.format(saldoValue)

        if (SessionManager.getProfile(application) == null) return
        val own: User? = SessionManager.getProfile(application)
        if (own != null) {
            binding.tvDescPengeluaran.text = " Hallo, " + own.fullname + " " + getString(R.string.str_desc_main)
        }
    }

    override fun onClick(p0: View?) {
        when (p0) {
            binding.ivQrCode -> startActivity(Intent(this, QrCodeActivity::class.java))
            binding.llTransaction -> startActivity(Intent(this, TransactionActivity::class.java))
            binding.llWallet -> startActivity(Intent(this, WalletActivity::class.java))
            binding.llReport -> startActivity(Intent(this, ReportActivity::class.java))
            binding.tvDetailDesc -> startActivity(Intent(this, ReportActivity::class.java))
        }
    }
}
