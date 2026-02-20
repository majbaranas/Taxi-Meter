package com.example.taximeterapp.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.*

object LocaleHelper {

    private const val SELECTED_LANGUAGE = "language"

    /**
     * Apply saved language to the app
     */
    fun onAttach(context: Context): Context {
        val lang = getPersistedLanguage(context)
        return setLocale(context, lang)
    }

    /**
     * Set new language and save it
     */
    fun setLanguage(context: Context, language: String): Context {
        persist(context, language)

        // Use AndroidX AppCompat for language switching (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeList = LocaleListCompat.forLanguageTags(language)
            AppCompatDelegate.setApplicationLocales(localeList)
        }

        return setLocale(context, language)
    }

    /**
     * Get saved language
     */
    fun getLanguage(context: Context): String {
        return getPersistedLanguage(context)
    }

    private fun setLocale(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)

        // IMPORTANT: Keep layout direction LTR for Arabic
        config.setLayoutDirection(Locale.ENGLISH) // Force LTR for all languages

        config.setLocale(locale)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
    }

    private fun getPersistedLanguage(context: Context): String {
        val preferences = context.getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        return preferences.getString(SELECTED_LANGUAGE, "en") ?: "en"
    }

    private fun persist(context: Context, language: String) {
        val preferences = context.getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        preferences.edit().putString(SELECTED_LANGUAGE, language).apply()
    }
}