package com.arboy.bakul.util

import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FinanceUtil {

    private val formatter: NumberFormat = DecimalFormat("#,###")

    fun formatRupiah(value: Int?): String = "Rp ${formatter.format(value ?: 0)}"

    fun formatRupiah(value: String?): String {
        val parsed = value?.toIntOrNull() ?: 0
        return formatRupiah(parsed)
    }

    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0L) return "-"
        return SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(timestamp))
    }
}
