package com.arboy.bakul.view

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout

/** A LinearLayout that stops growing at android:maxWidth, so content does not stretch on tablets. */
class ContentLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val maxWidth: Int

    init {
        val values = context.obtainStyledAttributes(attrs, intArrayOf(android.R.attr.maxWidth))
        maxWidth = values.getDimensionPixelSize(0, Int.MAX_VALUE)
        values.recycle()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val available = MeasureSpec.getSize(widthMeasureSpec)
        val width =
            if (available > maxWidth) {
                MeasureSpec.makeMeasureSpec(maxWidth, MeasureSpec.getMode(widthMeasureSpec))
            } else {
                widthMeasureSpec
            }
        super.onMeasure(width, heightMeasureSpec)
    }
}
