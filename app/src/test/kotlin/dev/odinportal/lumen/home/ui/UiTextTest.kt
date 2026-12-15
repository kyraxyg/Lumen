package dev.odinportal.lumen.home.ui

import android.app.Application
import android.app.LocaleManager
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** User, 2026-12-10: Lumen in Turkish, from Android's string resources (values-tr), the code's English as the key. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class UiTextTest {
    @After
    fun tearDown() = UiText.reset()

    @Test
    @Config(qualifiers = "tr")
    fun turkishShowsTheTranslationsAndLeavesTheRestAsItIs() {
        UiText.install(ApplicationProvider.getApplicationContext())
        assertEquals("Oyun seçenekleri", UiText.tr("Game options"))
        assertEquals("YÜKLÜ DEĞİL", UiText.tr("NOT INSTALLED"))
        assertEquals("Kapak ayarlandı", UiText.tr("Cover set"))
        assertEquals("iiDB'den kapak seç", UiText.tr("Choose cover from iiDB"))
        assertEquals("Yakuza 0 kaldırılsın mı?", UiText.tr("Remove Yakuza 0?"))
        assertEquals("Yakuza 0", UiText.tr("Yakuza 0"))
    }

    /** User, 2026-12-15: Italian, Spanish, French and German too; German keeps a noun's capital inside a sentence. */
    @Test
    @Config(qualifiers = "it")
    fun italianShowsItsTranslations() {
        UiText.install(ApplicationProvider.getApplicationContext())
        assertEquals("Opzioni gioco", UiText.tr("Game options"))
        assertEquals("Scegli copertina da iiDB", UiText.tr("Choose cover from iiDB"))
        assertEquals("Rimuovere Yakuza 0?", UiText.tr("Remove Yakuza 0?"))
    }

    @Test
    @Config(qualifiers = "de")
    fun germanKeepsTheNounsCapital() {
        UiText.install(ApplicationProvider.getApplicationContext())
        assertEquals("Spieloptionen", UiText.tr("Game options"))
        assertEquals("Cover aus iiDB wählen", UiText.tr("Choose cover from iiDB"))
    }

    @Test
    @Config(qualifiers = "en")
    fun englishIsTheCodesOwnText() {
        UiText.install(ApplicationProvider.getApplicationContext())
        assertEquals("Game options", UiText.tr("Game options"))
        assertEquals("Cover set", UiText.tr("Cover set"))
    }

    /**
     * User, 2026-12-14: after a game, Settings said Türkçe and the screen was English. Android had put the app's resources
     * back to the system's language; the texts follow the language Android keeps for Lumen, not those resources.
     */
    @Test
    @Config(qualifiers = "en")
    fun turkishChosenForLumenWinsOverResourcesInEnglish() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags("tr")
        UiText.install(context)
        assertEquals("en", context.resources.configuration.locales[0].language)
        assertEquals("Oyun seçenekleri", UiText.tr("Game options"))

        context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.getEmptyLocaleList()
        UiText.refresh()
        assertEquals("Game options", UiText.tr("Game options"))
    }

    /**
     * Device test, 2026-12-15: Mario Kart World's description, which has "from" in it, was matched as "%1${'$'}s from %2${'$'}s"
     * and rebuilt as "{1} kaynağından {0}". A long or multi-line text is a game's own and never one of Lumen's sentences.
     */
    @Test
    @Config(qualifiers = "tr")
    fun aDescriptionIsNeverReadAsOneOfLumensSentences() {
        UiText.install(ApplicationProvider.getApplicationContext())
        val description = "Race across a vast connected world in Mario Kart World. Drivers from across the Mushroom Kingdom " +
            "join the grand prix, and tracks flow from one into the next over land, sea and sky. Knockout Tour takes " +
            "twenty-four racers from start to finish line in one long rally."
        assertEquals(description, UiText.tr(description))
        assertEquals("First line from here\nsecond", UiText.tr("First line from here\nsecond"))
        // Lumen's own sentence is still translated
        assertEquals("iiDB'den kapak seç", UiText.tr("Choose cover from iiDB"))
    }

    @Test
    fun onlyShortSingleLineTextsCanBeSentences() {
        assertEquals(true, UiText.mayBeSentence("Cover from SteamGridDB"))
        assertEquals(false, UiText.mayBeSentence("a\nb from c"))
        assertEquals(false, UiText.mayBeSentence("x".repeat(301)))
    }

    @Test
    fun aSentencesPartsBecomeGroups() {
        assertEquals("Yakuza 0", UiText.sentencePattern("Remove %1\$s?")!!.matchEntire("Remove Yakuza 0?")!!.groupValues[1])
        assertEquals(listOf("3", "10"), UiText.sentencePattern("%1\$s of %2\$s ready")!!.matchEntire("3 of 10 ready")!!.groupValues.drop(1))
        assertNull(UiText.sentencePattern("No parts"))
    }
}
