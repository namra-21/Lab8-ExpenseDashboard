package com.example.expensedashboard

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * The two app languages, plus "follow the phone".
 * The strings come from values/strings.xml (English) and values-km/strings.xml (Khmer).
 */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    KHMER("km")
}

/** The language chosen in the app, read from AppCompat (it saves the choice itself). */
fun currentAppLanguage(): AppLanguage {
    val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    return when {
        tags.startsWith("km") -> AppLanguage.KHMER
        tags.startsWith("en") -> AppLanguage.ENGLISH
        else -> AppLanguage.SYSTEM
    }
}

/**
 * Changes the language of the whole app at once. Android redraws the screen in the new
 * language; the ViewModels (expenses, settings) survive, so nothing is lost.
 */
fun setAppLanguage(language: AppLanguage) {
    val locales =
        if (language == AppLanguage.SYSTEM) LocaleListCompat.getEmptyLocaleList()
        else LocaleListCompat.forLanguageTags(language.tag)
    AppCompatDelegate.setApplicationLocales(locales)
}
