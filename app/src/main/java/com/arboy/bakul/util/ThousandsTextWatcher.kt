package com.arboy.bakul.util

import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.widget.EditText

/** Shows thousands separators while the user types an amount: 1500000 becomes 1.500.000. */
class ThousandsTextWatcher private constructor(private val input: EditText) : TextWatcher {

    private var isFormatting = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (isFormatting || s.isNullOrEmpty()) return

        val current = s.toString()
        val digitsAfterCursor = current.substring(input.selectionEnd.coerceIn(0, current.length))
            .count { it.isDigit() }
        val formatted =
            if (current.any { it.isDigit() }) FinanceUtil.formatNumber(FinanceUtil.parseAmount(current)) else ""
        if (formatted == current) return

        isFormatting = true
        input.setText(formatted)
        var cursor = formatted.length
        var remaining = digitsAfterCursor
        while (cursor > 0 && remaining > 0) {
            cursor--
            if (formatted[cursor].isDigit()) remaining--
        }
        input.setSelection(cursor)
        isFormatting = false
    }

    companion object {
        /** 12 digits plus 3 separators: up to Rp 999.999.999.999. */
        private const val MAX_LENGTH = 15

        fun attachTo(input: EditText) {
            input.filters = arrayOf(InputFilter.LengthFilter(MAX_LENGTH))
            input.addTextChangedListener(ThousandsTextWatcher(input))
        }
    }
}
