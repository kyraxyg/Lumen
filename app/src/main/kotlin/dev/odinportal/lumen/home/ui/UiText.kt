package dev.odinportal.lumen.home.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

/**
 * Lumen in the player's language (user, 2026-12-10: Turkish; 2026-12-15: Italian, Spanish, French and German too). The code writes its texts in English; the translations are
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

    /**
     * The language Lumen is shown in, from Android's own record of Lumen's language ([AppLanguage.chosen]) or else the
     * system's: never from the app's resources, whose configuration Android can put back to the system's language when
     * a game or another app changes the screen's size, density or mode (user, 2026-12-14: Turkish in Settings, English on
     * screen after a game). A state, so the texts drawn change with it.
     */
    private val shown = mutableStateOf<Locale?>(null)

    /** Called once at start: the app's resources follow its language (Android's per-app language, Settings > System > Language). */
    fun install(context: Context) {
        this.context = context.applicationContext
        table = null
        refresh()
    }

    /** Reads Lumen's language again (the screen starting or coming back, the configuration changing, Language changed). */
    fun refresh() {
        val context = context ?: return
        val locale = AppLanguage.chosen(context)?.let(Locale::forLanguageTag) ?: systemLocale(context)
        if (shown.value != locale) shown.value = locale
    }

    /** The language the texts are shown in now; null before [install]. */
    val locale: Locale? get() = shown.value

    /** Back to no translations (tests): every text as the code writes it. */
    internal fun reset() {
        context = null
        table = null
        shown.value = null
    }

    /** [text] in the app's language; itself in English or without a translation. */
    fun tr(text: String): String {
        val context = context ?: return text
        val locale = shown.value ?: return text
        if (locale.language == "en" || text.isBlank()) return text
        val current = table?.takeIf { it.tag == locale.toLanguageTag() } ?: build(context, locale).also { table = it }
        return current.translate(text)
    }

    private fun systemLocale(context: Context): Locale =
        Resources.getSystem().configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: context.resources.configuration.locales[0]

    /** [context]'s resources in [locale], whatever the app's own configuration says now. */
    private fun resourcesIn(context: Context, locale: Locale): Resources =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(locale) }).resources

    private fun build(context: Context, locale: Locale): Table {
        val resources = resourcesIn(context, locale)
        val english = resourcesIn(context, Locale.ENGLISH)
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
                    // German writes its nouns with a capital ("Cover aus iiDB wählen")
                    return if (locale.language == "de") found else found.replaceFirstChar { it.lowercase(locale) }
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
