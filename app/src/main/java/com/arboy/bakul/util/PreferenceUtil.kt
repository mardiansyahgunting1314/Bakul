package com.arboy.bakul.util

import android.content.Context

object PreferenceUtil {

    private const val NAME = "app_preference"
    private const val INTRO_SEEN = "intro_seen"

    fun isIntroSeen(context: Context): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).getBoolean(INTRO_SEEN, false)

    fun setIntroSeen(context: Context) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(INTRO_SEEN, true)
            .apply()
    }

    /**
     * Versions before 1.2.0 had a local sign-in that stored the profile, including the
     * password, as plain text. Remove whatever is left of it on updated installs.
     */
    fun clearLegacyAccount(context: Context) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("user")
            .remove("register")
            .remove("login")
            .apply()
    }
}
