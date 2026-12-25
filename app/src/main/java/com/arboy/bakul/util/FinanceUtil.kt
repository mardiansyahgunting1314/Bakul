package com.arboy.bakul.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FinanceUtil {

    private val indonesia = Locale("id", "ID")

    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun formatNumber(value: Long): String = DecimalFormat("#,##0", symbols).format(value)

    fun formatRupiah(value: Long): String =
        if (value < 0) "-Rp ${formatNumber(-value)}" else "Rp ${formatNumber(value)}"

    fun formatRupiah(value: String?): String = formatRupiah(parseAmount(value))

    /** Reads an amount typed or stored with or without thousands separators. */
    fun parseAmount(value: String?): Long {
        if (value == null) return 0L
        val digits = value.filter { it.isDigit() }.toLongOrNull() ?: return 0L
        return if (value.trim().startsWith("-")) -digits else digits
    }

    /** How a transaction changes its wallet: positive for income, negative for expense. */
    fun balanceEffect(type: String, nominal: String): Long {
        val amount = parseAmount(nominal)
        return if (type == AppConstant.TYPE_INCOME) amount else -amount
    }

    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0L) return "-"
        return SimpleDateFormat("dd MMM yyyy", indonesia).format(Date(timestamp))
    }
}
