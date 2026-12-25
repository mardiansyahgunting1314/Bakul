package com.arboy.bakul.util

import android.content.Context
import com.arboy.bakul.R

/** Categories are stored under their Indonesian names and only translated for display. */
object Categories {

    val KEYS =
        listOf("Lainnya", "Makanan", "Transportasi", "Belanja", "Tagihan", "Gaji", "Hiburan")

    fun labels(context: Context): Array<String> =
        context.resources.getStringArray(R.array.categories)

    fun label(context: Context, key: String): String =
        labels(context).getOrNull(KEYS.indexOf(key)) ?: key
}
