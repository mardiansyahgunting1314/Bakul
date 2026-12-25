package com.arboy.bakul.activity

import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

open class BaseActivity : AppCompatActivity() {

    /**
     * Android 15+ draws the app behind the system bars. Keep [top] clear of the status bar and
     * the whole [root] clear of the navigation bar and the keyboard.
     */
    protected fun applySystemBars(root: View, top: View) {
        val topPadding = top.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            top.updatePadding(top = topPadding + bars.top)
            root.updatePadding(
                left = bars.left,
                right = bars.right,
                bottom = maxOf(bars.bottom, keyboard.bottom)
            )
            WindowInsetsCompat.CONSUMED
        }
    }

    protected fun showToast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
