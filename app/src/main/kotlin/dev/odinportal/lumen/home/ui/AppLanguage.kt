package dev.odinportal.lumen.home.ui

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList

/**
 * Lumen's language (Settings > System > Language): Android's per-app language, the one Settings > Apps > Lumen > Language
 * shows too. Empty tag: the system's. Android starts the screen again in the new language.
 */
object AppLanguage {
    /** The choices in Language's order: the system's, then each language Lumen has (res/xml/locales_config.xml). */
    val tags = listOf("", "en", "tr", "it", "es", "fr", "de")

    fun label(tag: String): String = when (tag) {
        "en" -> "English"
        "tr" -> "Türkçe"
        "it" -> "Italiano"
        "es" -> "Español"
        "fr" -> "Français"
        "de" -> "Deutsch"
        else -> "System default"
    }

    /** The language chosen for Lumen, "" when it follows the system's (or the device can't say). */
    fun current(context: Context): String = chosen(context).orEmpty()

    /** The language chosen for Lumen as Android keeps it (it outlives the app's process); null when it follows the system's. */
    fun chosen(context: Context): String? = runCatching {
        context.getSystemService(LocaleManager::class.java)?.applicationLocales?.takeIf { !it.isEmpty }?.get(0)?.language
    }.getOrNull()?.takeIf { it.isNotEmpty() && it in tags }

    /** The choice after the current one, set; false when Android has no per-app language here. */
    fun next(context: Context): Boolean = runCatching {
        val manager = context.getSystemService(LocaleManager::class.java) ?: return false
        val following = tags[(tags.indexOf(current(context)) + 1) % tags.size]
        manager.applicationLocales = if (following.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(following)
        UiText.refresh()
        true
    }.getOrDefault(false)
}
