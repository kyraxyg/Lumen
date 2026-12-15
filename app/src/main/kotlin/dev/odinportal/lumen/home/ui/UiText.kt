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

    /**
     * A day in the app's language: English as Lumen always wrote it ("Apr 26, 2023", [long]: "April 26, 2023"), any other
     * language in its own order and month names ("26 Nis 2023"; device test 2026-12-15: dates stayed English).
     */
    fun date(day: java.time.LocalDate, long: Boolean = false): String {
        val shown = locale?.takeIf { it.language != "en" }
            ?: return day.format(java.time.format.DateTimeFormatter.ofPattern(if (long) "MMMM d, yyyy" else "MMM d, yyyy", Locale.US))
        val style = if (long) java.time.format.FormatStyle.LONG else java.time.format.FormatStyle.MEDIUM
        return day.format(java.time.format.DateTimeFormatter.ofLocalizedDate(style).withLocale(shown))
    }

    /** [millis]'s day in this device's time zone, as [date]. */
    fun date(millis: Long, long: Boolean = false, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): String =
        date(java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate(), long)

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
            val result = upper[text] ?: sentence(text) ?: joined(text) ?: text
            synchronized(seen) { seen[text] = result }
            return result
        }

        /**
         * Texts joined by " · " ("PSP · INSTALLED", "Last played 4 days ago · 1 session"), each translated on its own; null
         * when there is no such separator or nothing in it has a translation (device test 2026-12-15: they stayed English).
         */
        private fun joined(text: String): String? {
            if (!text.contains(SEPARATOR)) return null
            var changed = false
            val made = StringBuilder()
            var last = 0
            for (match in SEPARATOR.findAll(text)) {
                val piece = text.substring(last, match.range.first)
                val done = one(piece)
                if (done != piece) changed = true
                made.append(done).append(match.value)
                last = match.range.last + 1
            }
            val tail = text.substring(last)
            val done = one(tail)
            if (done != tail) changed = true
            made.append(done)
            return if (changed) made.toString() else null
        }

        /** One text, without looking for separators in it. */
        private fun one(text: String): String = plain[text] ?: upper[text] ?: sentence(text) ?: text

        /**
         * A sentence's part: its translation, a lower-case word ("cover") as its capitalised one's ("Kapak" -> "kapak"),
         * or a count or time that is a sentence of its own ("4 days ago" in "Last played 4 days ago").
         */
        private fun part(text: String): String {
            plain[text]?.let { return it }
            upper[text]?.let { return it }
            // only a count or a time ("4 days ago", "2 h"): a game's name ("Escape from Tarkov") is never rebuilt as one
            if (text.length < MAX_PART_SENTENCE && text.firstOrNull()?.isDigit() == true) sentence(text)?.let { return it }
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
            // Lumen's own sentences are one line with short parts (a game's name, a folder): a longer text or one over
            // several lines is a game's or a site's own and never one of them (device test 2026-12-15: a description
            // containing "from" was rebuilt as "{1} kaynağından {0}")
            if (!mayBeSentence(text)) return null
            val caps = text.any { it.isLetter() } && text == text.uppercase(Locale.ENGLISH)
            for (s in sentences) {
                val match = s.pattern.matchEntire(text) ?: continue
                if (match.groupValues.drop(1).any { it.length > MAX_PART }) continue
                val parts = match.groupValues.drop(1).map(::part)
                val made = runCatching { String.format(locale, s.format, *parts.toTypedArray()) }.getOrNull() ?: continue
                return if (caps) made.uppercase(locale) else made
            }
            if (caps) {
                // a caption drawn in capitals ("NOT INSTALLED"): its sentence is written in mixed case
                for (s in sentences) {
                    val match = Regex(s.pattern.pattern, setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).matchEntire(text) ?: continue
                    val parts = match.groupValues.drop(1)
                    if (parts.any { it.length > MAX_PART }) continue
                    val made = runCatching { String.format(locale, s.format, *parts.toTypedArray()) }.getOrNull() ?: continue
                    return made.uppercase(locale)
                }
            }
            return null
        }
    }

    /** Whether [text] can be one of Lumen's sentences with parts: one line, at most [MAX_SENTENCE] characters. */
    internal fun mayBeSentence(text: String): Boolean = '\n' !in text && '\r' !in text && text.length <= MAX_SENTENCE

    /** The longest sentence of Lumen's own with its parts filled in; a game's description is far longer. */
    private const val MAX_SENTENCE = 300

    /** The longest part of one of Lumen's sentences (a game's name, a folder); longer, it is a game's or a site's own text. */
    private const val MAX_PART = 80

    /** Between joined texts: a middle dot with spaces around it. */
    private val SEPARATOR = Regex("\\s+·\\s+")

    /** A part starting with a number and this short may be a sentence of its own ("4 days ago"). */
    private const val MAX_PART_SENTENCE = 40

    private const val MAX_SEEN = 4000
}
