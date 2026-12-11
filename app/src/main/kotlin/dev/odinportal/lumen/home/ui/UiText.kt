package dev.odinportal.lumen.home.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

/**
 * Lumen in the player's language (user, 2026-12-10: Turkish). The code writes its texts in English; the translations are
 * Android string resources (`res/values-<language>/ui_strings.xml`, written by tools/l10n/generate.py), looked up here by
 * that English, so every text drawn through [LText] is shown in the app's language. A sentence with parts filled in at run
 * time ("Yakuza 0 set") is matched against its English format and rebuilt from the translated one, its parts translated
 * too. English, and any text without a translation (a game's name), shows as it is.
 */
object UiText {
    @Volatile
    private var context: Context? = null

    @Volatile
    private var table: Table? = null

    /** Called once at start: the app's resources follow its language (Android's per-app language, Settings > System > Language). */
    fun install(context: Context) {
        this.context = context.applicationContext
        table = null
    }

    /** Back to no translations (tests): every text as the code writes it. */
    internal fun reset() {
        context = null
        table = null
    }

    /** [text] in the app's language; itself in English or without a translation. */
    fun tr(text: String): String {
        val resources = context?.resources ?: return text
        val locale = resources.configuration.locales[0]
        if (locale.language == "en" || text.isBlank()) return text
        val current = table?.takeIf { it.tag == locale.toLanguageTag() } ?: build(resources, locale).also { table = it }
        return current.translate(text)
    }

    private fun build(resources: Resources, locale: Locale): Table {
        val english = context!!.createConfigurationContext(Configuration(resources.configuration).apply { setLocale(Locale.ENGLISH) }).resources
        val plain = HashMap<String, String>(UI_TEXT_IDS.size * 2)
        val upper = HashMap<String, String>(UI_TEXT_IDS.size * 2)
        for (id in UI_TEXT_IDS) {
            val from = english.getString(id)
            val to = resources.getString(id)
            if (from == to) continue
            plain[from] = to
            upper[from.uppercase(Locale.ENGLISH)] = to.uppercase(locale)
        }
        val sentences = UI_SENTENCE_IDS.toList().mapNotNull { id ->
            val from = english.getString(id)
            val to = resources.getString(id)
            sentencePattern(from)?.let { Sentence(it, to, from.replace(Regex("%\\d\\\$s"), "").length) }
        }.sortedByDescending { it.fixed }
        return Table(locale.toLanguageTag(), locale, plain, upper, sentences)
    }

    /** An English format (`%1$s set`) as a pattern whose groups are its parts, in their order; null without any. */
    internal fun sentencePattern(format: String): Regex? {
        val slot = Regex("%(\\d)\\\$s")
        val order = slot.findAll(format).map { it.groupValues[1].toInt() }.toList()
        if (order.isEmpty()) return null
        val pattern = StringBuilder("^")
        var last = 0
        for (match in slot.findAll(format)) {
            pattern.append(Regex.escape(format.substring(last, match.range.first).replace("%%", "%")))
            pattern.append("(.+?)")
            last = match.range.last + 1
        }
        pattern.append(Regex.escape(format.substring(last).replace("%%", "%"))).append("$")
        return Regex(pattern.toString(), RegexOption.DOT_MATCHES_ALL)
    }

    /** [fixed]: the English's own characters; the sentence with the most is tried first ("Choose %1$s from iiDB" before "%1$s from %2$s"). */
    private class Sentence(val pattern: Regex, val format: String, val fixed: Int)

    private class Table(
        val tag: String,
        val locale: Locale,
        val plain: Map<String, String>,
        val upper: Map<String, String>,
        val sentences: List<Sentence>,
    ) {
        /** Texts seen before, translated or not: most are drawn every frame something moves. */
        private val seen = object : LinkedHashMap<String, String>(256, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > MAX_SEEN
        }

        fun translate(text: String): String {
            plain[text]?.let { return it }
            synchronized(seen) { seen[text] }?.let { return it }
            val result = upper[text] ?: sentence(text) ?: text
            synchronized(seen) { seen[text] = result }
            return result
        }

        /** A sentence's part: its translation, a lower-case word ("cover") as its capitalised one's ("Kapak" -> "kapak"). */
        private fun part(text: String): String {
            plain[text]?.let { return it }
            upper[text]?.let { return it }
            val first = text.firstOrNull() ?: return text
            if (first.isLowerCase()) {
                plain[first.titlecase(Locale.ENGLISH) + text.drop(1)]?.let { found ->
                    return found.replaceFirstChar { it.lowercase(locale) }
                }
            }
            return text
        }

        private fun sentence(text: String): String? {
            val caps = text.any { it.isLetter() } && text == text.uppercase(Locale.ENGLISH)
            for (s in sentences) {
                val match = s.pattern.matchEntire(text) ?: continue
                val parts = match.groupValues.drop(1).map(::part)
                val made = runCatching { String.format(locale, s.format, *parts.toTypedArray()) }.getOrNull() ?: continue
                return if (caps) made.uppercase(locale) else made
            }
            if (caps) {
                // a caption drawn in capitals ("NOT INSTALLED"): its sentence is written in mixed case
                for (s in sentences) {
                    val match = Regex(s.pattern.pattern, setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).matchEntire(text) ?: continue
                    val parts = match.groupValues.drop(1)
                    val made = runCatching { String.format(locale, s.format, *parts.toTypedArray()) }.getOrNull() ?: continue
                    return made.uppercase(locale)
                }
            }
            return null
        }
    }

    private const val MAX_SEEN = 4000
}
