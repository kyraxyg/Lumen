package dev.odinportal.lumen.home.ui

import android.app.Application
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

    @Test
    @Config(qualifiers = "en")
    fun englishIsTheCodesOwnText() {
        UiText.install(ApplicationProvider.getApplicationContext())
        assertEquals("Game options", UiText.tr("Game options"))
        assertEquals("Cover set", UiText.tr("Cover set"))
    }

    @Test
    fun aSentencesPartsBecomeGroups() {
        assertEquals("Yakuza 0", UiText.sentencePattern("Remove %1\$s?")!!.matchEntire("Remove Yakuza 0?")!!.groupValues[1])
        assertEquals(listOf("3", "10"), UiText.sentencePattern("%1\$s of %2\$s ready")!!.matchEntire("3 of 10 ready")!!.groupValues.drop(1))
        assertNull(UiText.sentencePattern("No parts"))
    }
}
