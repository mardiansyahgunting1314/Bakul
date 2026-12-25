package com.arboy.bakul.activity

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.arboy.bakul.R
import com.arboy.bakul.databinding.LanguageViewBinding
import com.arboy.bakul.util.FinanceUtil

open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FinanceUtil.useLanguage(getString(R.string.language_code))
    }

    /** AppCompat stores the choice and recreates the open screens in the new language. */
    protected fun setUpLanguageSwitch(language: LanguageViewBinding) {
        val isIndonesian = getString(R.string.language_code) == FinanceUtil.INDONESIAN
        language.root.check(if (isIndonesian) R.id.btnIndonesian else R.id.btnEnglish)
        language.root.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val code = if (checkedId == R.id.btnIndonesian) FinanceUtil.INDONESIAN else FinanceUtil.ENGLISH
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
        }
    }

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

    /** True for phones in landscape, where the keyboard and a fixed button leave no room to type. */
    protected fun isShortScreen(): Boolean =
        resources.configuration.screenHeightDp < SHORT_SCREEN_DP

    /** Moves the bottom button to the end of the scrolling content when the screen is short. */
    protected fun scrollFooterOnShortScreens(content: ViewGroup, footer: View) {
        if (!isShortScreen()) return
        (footer.parent as ViewGroup).removeView(footer)
        content.addView(footer)
    }

    protected fun showToast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private companion object {
        const val SHORT_SCREEN_DP = 480
    }
}
